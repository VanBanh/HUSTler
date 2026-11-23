package org.example.hustler.entity.enemy.ai;

import javafx.scene.paint.Color;
import org.example.hustler.combat.InfiniteLoopZone;
import org.example.hustler.combat.Projectile;
import org.example.hustler.core.GameSettings;
import org.example.hustler.entity.Player;
import org.example.hustler.entity.enemy.CourseBoss;
import org.example.hustler.entity.enemy.Enemy;
import org.example.hustler.entity.enemy.MidtermSubBoss;

import java.util.ArrayList;
import java.util.List;

/**
 * Chiến thuật hành động tốc độ cao theo phong cách <b>Bleach vs Naruto</b> cho Boss chính & Boss phụ (Phase 1 & Phase 2):
 * <ul>
 *   <li><b>Ưu tiên di chuyển tốc độ cao & nhảy áp sát tấn công tầm gần</b>: Boss liên tục lao nhanh về phía người chơi,
 *       tự động nhảy lên nếu người chơi đứng ở bục cao hơn hoặc nhảy áp sát trong lúc truy đuổi.</li>
 *   <li><b>Đánh tầm gần (Melee Smash) gây choáng nhẹ</b>: Khi khoảng cách {@code <= 145px}, Boss lập tức tung đòn cận chiến
 *       mạnh mẽ và gây choáng nhẹ ({@link CourseBoss#BOSS_HIT_STUN_DURATION}) cho người chơi.</li>
 *   <li><b>Chỉ tấn công tầm xa khi khoảng cách đủ lớn</b> ({@code distance >= RANGED_ATTACK_MIN_DISTANCE = 380px}):
 *       Khi người chơi giữ khoảng cách xa, Boss mới phóng đạn phân nhánh (cũng gây choáng nhẹ khi trúng) hoặc thả vùng khống chế tầm xa.</li>
 *   <li><b>Thời gian hồi chiêu</b> tự động nhân với {@link GameSettings#getBossCooldownMultiplier()}.</li>
 * </ul>
 */
public class DsaPhaseStrategy implements EnemyAIStrategy {

    public static final double MELEE_ATTACK_RANGE = 145.0;
    public static final double RANGED_ATTACK_MIN_DISTANCE = 380.0;
    public static final double JUMP_HEIGHT_DIFFERENCE_TRIGGER = 65.0;
    public static final double BOSS_PROJECTILE_STUN_DURATION = 0.25;

    private int phase;
    private double binaryTreeCooldownTimer = 0.0;
    private double infiniteLoopCooldownTimer = 0.0;
    private double meleeCooldownTimer = 0.0;

    private double baseBinaryTreeInterval;
    private double baseInfiniteLoopInterval;
    private double baseMeleeInterval;
    private int binaryTreeDepth;
    private double projectileSpeed;
    private String zoneLabel = "while(true)";

    public DsaPhaseStrategy() {
        this(1);
    }

    public DsaPhaseStrategy(int phase) {
        setPhase(phase);
    }

    public DsaPhaseStrategy(int phase, String zoneLabel) {
        this.zoneLabel = (zoneLabel != null && !zoneLabel.isBlank()) ? zoneLabel : "while(true)";
        setPhase(phase);
    }

    public void setPhase(int phase) {
        this.phase = Math.max(1, Math.min(2, phase));
        if (this.phase == 1) {
            this.baseBinaryTreeInterval = 2.4;
            this.baseInfiniteLoopInterval = 5.0;
            this.baseMeleeInterval = 0.85;
            this.binaryTreeDepth = 1;
            this.projectileSpeed = 320.0;
        } else {
            // Phase 2 (30% - 65% máu): tốc độ áp sát và nhịp độ ra đòn nhanh hơn
            this.baseBinaryTreeInterval = 1.85;
            this.baseInfiniteLoopInterval = 3.9;
            this.baseMeleeInterval = 0.68;
            this.binaryTreeDepth = 2;
            this.projectileSpeed = 360.0;
        }
    }

    @Override
    public void execute(Enemy enemy, Player target, double deltaTime) {
        if (enemy == null || !enemy.isActive() || enemy.isDead() || deltaTime <= 0) {
            return;
        }

        binaryTreeCooldownTimer += deltaTime;
        infiniteLoopCooldownTimer += deltaTime;
        if (meleeCooldownTimer > 0) {
            meleeCooldownTimer = Math.max(0.0, meleeCooldownTimer - deltaTime);
        }

        if (target == null || target.isDead()) {
            enemy.setVx(0);
            return;
        }

        double initialDist = enemy.distanceTo(target);

        // 1. CHỈ tấn công tầm xa khi khoảng cách tới người chơi ĐỦ LỚN (>= RANGED_ATTACK_MIN_DISTANCE)
        if (initialDist >= RANGED_ATTACK_MIN_DISTANCE) {
            double effectiveBinaryInterval = getBinaryTreeInterval();
            if (binaryTreeCooldownTimer >= effectiveBinaryInterval) {
                binaryTreeCooldownTimer = 0.0;
                castBinaryTreeBranching(enemy, target);
            }

            double effectiveLoopInterval = getInfiniteLoopInterval();
            if (infiniteLoopCooldownTimer >= effectiveLoopInterval) {
                infiniteLoopCooldownTimer = 0.0;
                castInfiniteLoop(enemy, target);
            }
        }

        // 2. Luôn ưu tiên di chuyển tốc độ cao và nhảy áp sát Player để đánh tầm gần (không đi vượt quá vị trí Player)
        rushAndJumpTowardsPlayer(enemy, target, deltaTime);

        // 3. Nếu khoảng cách ban đầu nằm trong vùng truy đuổi cận chiến (< RANGED_ATTACK_MIN_DISTANCE) và đã áp sát, tung đòn cận chiến gây choáng nhẹ
        double distAfterMove = enemy.distanceTo(target);
        if (initialDist < RANGED_ATTACK_MIN_DISTANCE
                && (distAfterMove <= MELEE_ATTACK_RANGE || initialDist <= MELEE_ATTACK_RANGE)) {
            if (meleeCooldownTimer <= 0) {
                performMeleeAttack(enemy, target);
                meleeCooldownTimer = getMeleeInterval();
            }
        }
    }

    private void rushAndJumpTowardsPlayer(Enemy enemy, Player target, double deltaTime) {
        double moveSpeed = enemy.getSpeed() * (phase == 2 ? 1.15 : 1.0);
        double dx = target.getCenterX() - enemy.getCenterX();
        double dy = target.getCenterY() - enemy.getCenterY();

        // Lao nhanh áp sát theo phương ngang nhưng không vượt quá vị trí đứng cận chiến của Player
        double absDx = Math.abs(dx);
        if (absDx > 48.0) {
            double dirX = Math.signum(dx);
            double maxStep = Math.max(0.0, absDx - 48.0);
            double actualStep = Math.min(moveSpeed * deltaTime, maxStep);
            enemy.setVx(dirX * moveSpeed);
            enemy.setX(enemy.getX() + dirX * actualStep);
        } else {
            enemy.setVx(0);
        }

        // Tự động nhảy lên nếu người chơi đứng cao hơn (trên bục Platform) hoặc nhảy lao vào khi đang truy đuổi
        boolean targetIsHigher = dy < -JUMP_HEIGHT_DIFFERENCE_TRIGGER;
        boolean gapJumpChase = absDx > 160.0 && absDx < 340.0 && dy < -20.0;
        if (targetIsHigher || gapJumpChase) {
            triggerBossJump(enemy);
        }
    }

    private void triggerBossJump(Enemy enemy) {
        if (enemy instanceof CourseBoss courseBoss) {
            courseBoss.jump();
        } else if (enemy instanceof MidtermSubBoss subBoss) {
            subBoss.jump();
        }
    }

    public boolean performMeleeAttack(Enemy enemy, Player target) {
        if (enemy == null || target == null || target.isDead()) {
            return false;
        }
        if (enemy instanceof CourseBoss courseBoss) {
            courseBoss.triggerMeleeSmashAnimation();
        } else if (enemy instanceof MidtermSubBoss subBoss) {
            subBoss.triggerMeleeSmashAnimation();
        } else {
            enemy.triggerAttackAnimation();
        }
        target.takeDamage(enemy.getDamage() * 1.2);
        // Gây choáng nhẹ cho người chơi khi bị Boss đánh trúng
        target.applyStun(CourseBoss.BOSS_HIT_STUN_DURATION);
        return true;
    }

    public List<Projectile> castBinaryTreeBranching(Enemy enemy, Player target) {
        List<Projectile> created = new ArrayList<>();
        double baseAngle = Math.PI;
        if (target != null) {
            baseAngle = Math.atan2(
                    target.getCenterY() - enemy.getCenterY(),
                    target.getCenterX() - enemy.getCenterX()
            );
        }

        double spreadAngleRad = Math.toRadians(22.0);
        double startX = enemy.getCenterX() - 7;
        double startY = enemy.getCenterY() - 7;

        Projectile rootProjectile = new Projectile(
                startX, startY, 14, 14,
                Math.cos(baseAngle) * projectileSpeed,
                Math.sin(baseAngle) * projectileSpeed,
                enemy.getDamage(),
                true,
                4.0,
                Color.web("#50E3C2")
        ).withStunDuration(BOSS_PROJECTILE_STUN_DURATION);
        rootProjectile.configureBinaryBranching(binaryTreeDepth, 0.34, spreadAngleRad);
        enemy.spawnProjectile(rootProjectile);
        created.add(rootProjectile);

        return created;
    }

    public InfiniteLoopZone castInfiniteLoop(Enemy enemy, Player target) {
        double zoneCenterX = (target != null) ? target.getCenterX() : enemy.getCenterX();
        double zoneCenterY = (target != null) ? target.getCenterY() : enemy.getCenterY();

        double radius = (phase == 2) ? 105.0 : 85.0;
        double duration = (phase == 2) ? 3.2 : 2.4;
        double slowFactor = (phase == 2) ? 0.30 : 0.45;
        double rootDuration = (phase == 2) ? 1.3 : 0.9;

        InfiniteLoopZone zone = new InfiniteLoopZone(
                zoneCenterX, zoneCenterY,
                radius, duration, slowFactor, rootDuration,
                enemy.getDamage() * 0.15
        ).withLabel(zoneLabel);
        enemy.spawnLoopZone(zone);

        if (target != null && !target.isDead()) {
            zone.applyEffectIfInside(target, 0.0);
        }
        return zone;
    }

    public int getPhase() {
        return phase;
    }

    public int getBinaryTreeDepth() {
        return binaryTreeDepth;
    }

    public double getBinaryTreeInterval() {
        return baseBinaryTreeInterval * GameSettings.getBossCooldownMultiplier();
    }

    public double getInfiniteLoopInterval() {
        return baseInfiniteLoopInterval * GameSettings.getBossCooldownMultiplier();
    }

    public double getMeleeInterval() {
        return baseMeleeInterval * GameSettings.getBossCooldownMultiplier();
    }
}
