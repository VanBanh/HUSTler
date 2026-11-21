package org.example.hustler.entity.enemy.ai;

import javafx.scene.paint.Color;
import org.example.hustler.combat.InfiniteLoopZone;
import org.example.hustler.combat.Projectile;
import org.example.hustler.core.GameSettings;
import org.example.hustler.entity.Player;
import org.example.hustler.entity.enemy.CourseBoss;
import org.example.hustler.entity.enemy.Enemy;

import java.util.ArrayList;
import java.util.List;

/**
 * Chiến thuật cho Boss môn học ở Phase 1 & Phase 2:
 * <ul>
 *   <li><b>Đánh tầm gần (Melee Smash)</b>: Khi Player tiến vào tầm gần ({@code <= 145px}), Boss vung quyền trượng
 *       đập mạnh gây sát thương cận chiến.</li>
 *   <li><b>Tấn công tầm xa 1 - "Cây nhị phân phân nhánh"</b>: Bắn 1 tia đạn gốc duy nhất hướng về Player,
 *       sau đó tự tách thành 2 nhánh trái/phải vừa phải (tránh quá nhiều tia gây rối mắt).</li>
 *   <li><b>Tấn công tầm xa 2 - "Vòng lặp vô tận"</b>: Tạo vùng khóa chân / làm chậm Player trong vài giây.</li>
 *   <li><b>Thời gian hồi chiêu</b> tự động nhân với {@link GameSettings#getBossCooldownMultiplier()}.</li>
 * </ul>
 */
public class DsaPhaseStrategy implements EnemyAIStrategy {

    public static final double MELEE_ATTACK_RANGE = 145.0;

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
            this.baseBinaryTreeInterval = 2.6;
            this.baseInfiniteLoopInterval = 5.5;
            this.baseMeleeInterval = 1.2;
            this.binaryTreeDepth = 1; // 1 tia gốc -> tách thành 2 tia con (ít tia, rõ ràng)
            this.projectileSpeed = 250.0;
        } else {
            // Phase 2 (30% - 65% máu): nhịp độ nhanh hơn một chút, tách 2 cấp (1 -> 2 -> 4 tia)
            this.baseBinaryTreeInterval = 2.0;
            this.baseInfiniteLoopInterval = 4.2;
            this.baseMeleeInterval = 0.95;
            this.binaryTreeDepth = 2;
            this.projectileSpeed = 285.0;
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

        // 1. Di chuyển chậm rãi áp sát trên mặt đất
        moveSlowlyTowardsPlayer(enemy, target, deltaTime);

        // 2. Đánh tầm gần (Melee Smash) nếu Player ở trong tầm cận chiến
        if (target != null && !target.isDead()) {
            double dist = enemy.distanceTo(target);
            if (dist <= MELEE_ATTACK_RANGE && meleeCooldownTimer <= 0) {
                performMeleeAttack(enemy, target);
                meleeCooldownTimer = getMeleeInterval();
            }
        }

        // 3. Tấn công tầm xa: Chiêu "Cây nhị phân phân nhánh" (ít tia, hồi chiêu theo GameSettings)
        double effectiveBinaryInterval = getBinaryTreeInterval();
        if (binaryTreeCooldownTimer >= effectiveBinaryInterval) {
            binaryTreeCooldownTimer = 0.0;
            castBinaryTreeBranching(enemy, target);
        }

        // 4. Kỹ năng khống chế tầm xa: Chiêu "Vòng lặp vô tận" (hồi chiêu theo GameSettings)
        double effectiveLoopInterval = getInfiniteLoopInterval();
        if (infiniteLoopCooldownTimer >= effectiveLoopInterval) {
            infiniteLoopCooldownTimer = 0.0;
            castInfiniteLoop(enemy, target);
        }
    }

    private void moveSlowlyTowardsPlayer(Enemy enemy, Player target, double deltaTime) {
        double moveSpeed = enemy.getSpeed() * (phase == 2 ? 1.15 : 1.0);
        if (target != null && !target.isDead()) {
            double dx = target.getCenterX() - enemy.getCenterX();
            if (Math.abs(dx) > 75.0) {
                double dirX = Math.signum(dx);
                enemy.setVx(dirX * moveSpeed);
                enemy.setVy(0);
                enemy.setX(enemy.getX() + enemy.getVx() * deltaTime);
            } else {
                enemy.setVx(0);
                enemy.setVy(0);
            }
        }
    }

    public boolean performMeleeAttack(Enemy enemy, Player target) {
        if (enemy == null || target == null || target.isDead()) {
            return false;
        }
        if (enemy instanceof CourseBoss courseBoss) {
            courseBoss.triggerMeleeSmashAnimation();
        } else {
            enemy.triggerAttackAnimation();
        }
        target.takeDamage(enemy.getDamage() * 1.2);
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
        );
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

    /**
     * Thời gian hồi chiêu "Cây nhị phân phân nhánh" thực tế sau khi nhân với {@link GameSettings#getBossCooldownMultiplier()}.
     */
    public double getBinaryTreeInterval() {
        return baseBinaryTreeInterval * GameSettings.getBossCooldownMultiplier();
    }

    /**
     * Thời gian hồi chiêu "Vòng lặp vô tận" thực tế sau khi nhân với {@link GameSettings#getBossCooldownMultiplier()}.
     */
    public double getInfiniteLoopInterval() {
        return baseInfiniteLoopInterval * GameSettings.getBossCooldownMultiplier();
    }

    /**
     * Thời gian hồi chiêu đánh tầm gần thực tế sau khi nhân với {@link GameSettings#getBossCooldownMultiplier()}.
     */
    public double getMeleeInterval() {
        return baseMeleeInterval * GameSettings.getBossCooldownMultiplier();
    }
}
