package org.example.hustler.entity.enemy.ai;

import javafx.scene.paint.Color;
import org.example.hustler.combat.InfiniteLoopZone;
import org.example.hustler.combat.Projectile;
import org.example.hustler.core.GameSettings;
import org.example.hustler.entity.Player;
import org.example.hustler.entity.enemy.CourseBoss;
import org.example.hustler.entity.enemy.Enemy;
import org.example.hustler.entity.enemy.PlatformEnemy;

import java.util.ArrayList;
import java.util.List;

/**
 * Chiến thuật hành động cho Boss chính &amp; Boss phụ (Phase 1 &amp; Phase 2):
 * <ul>
 *   <li><b>Liên tục di chuyển &amp; lên/xuống bục thấp linh hoạt</b>: Boss không bao giờ đứng khựng tại chỗ
 *       khi áp sát người chơi mà liên tục đảo cánh qua lại quanh mục tiêu; chỉ tự động nhảy lên các <b>bục thấp gần nó</b>
 *       (không nhảy trực tiếp từ mặt đất lên bục cao nhất) và <b>tự động tụt xuống khỏi bục ({@code dropDownFromPlatform()})</b>
 *       nếu người chơi đứng bên dưới.</li>
 *   <li><b>Đánh thường cận chiến (Melee Smash) KHÔNG gây choáng</b>: Khi khoảng cách {@code <= 145px}, Boss tung đòn cận chiến
 *       gây sát thương trực tiếp nhưng không làm choáng người chơi.</li>
 *   <li><b>Đòn đánh xa theo chu kỳ 3.0s &amp; gây choáng</b>: Kích hoạt khi khoảng cách {@code >= 280px}.</li>
 *   <li><b>Vùng tròn làm chậm rộng gấp đôi</b> ({@link #PHASE_1_SLOW_ZONE_RADIUS} = {@code 170px},
 *       {@link #PHASE_2_SLOW_ZONE_RADIUS} = {@code 210px}): chỉ làm chậm tốc độ di chuyển, không trói chân người chơi.</li>
 * </ul>
 */
public class DsaPhaseStrategy implements EnemyAIStrategy {

    public static final double MELEE_ATTACK_RANGE = 145.0;
    /**
     * Khoảng cách kích hoạt đánh xa: tầm ~1/5 màn hình hiển thị (~280px).
     */
    public static final double RANGED_ATTACK_MIN_DISTANCE = 280.0;
    public static final double DEFAULT_RANGED_ATTACK_INTERVAL = 3.0;
    public static final double JUMP_HEIGHT_DIFFERENCE_TRIGGER = 65.0;
    public static final double DROP_HEIGHT_DIFFERENCE_TRIGGER = 55.0;
    public static final double WEAVE_OFFSET_X = 95.0;
    public static final double PHASE_1_SLOW_ZONE_RADIUS = 170.0;
    public static final double PHASE_2_SLOW_ZONE_RADIUS = 210.0;
    public static final double BOSS_PROJECTILE_STUN_DURATION = CourseBoss.BOSS_RANGED_STUN_DURATION;

    private static final Color BINARY_TREE_ORB_COLOR = Color.web("#50E3C2");

    private int phase;
    private double binaryTreeCooldownTimer = 0.0;
    private double infiniteLoopCooldownTimer = 0.0;
    private double meleeCooldownTimer = 0.0;
    private int rangedCycleCount = 0;
    private double weaveSide = -1.0;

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
        this.phase = Math.clamp(phase, 1, 2);
        if (this.phase == 1) {
            this.baseBinaryTreeInterval = DEFAULT_RANGED_ATTACK_INTERVAL;
            this.baseInfiniteLoopInterval = 4.50;
            this.baseMeleeInterval = 0.85;
            this.binaryTreeDepth = 1;
            this.projectileSpeed = 330.0;
        } else {
            // Phase 2 (30% - 65% máu): nhịp độ nhỉnh hơn nhẹ, đạn phân nhánh sâu hơn; chu kỳ đánh xa giữ 3.0s
            this.baseBinaryTreeInterval = DEFAULT_RANGED_ATTACK_INTERVAL;
            this.baseInfiniteLoopInterval = 3.60;
            this.baseMeleeInterval = 0.68;
            this.binaryTreeDepth = 2;
            this.projectileSpeed = 370.0;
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
            patrolRoomContinuously(enemy, deltaTime);
            return;
        }

        double initialDist = enemy.distanceTo(target);
        boolean firedRangedThisTick = false;

        // 1. Đòn đánh xa theo chu kỳ đều đặn (3.0s): cứ mỗi chu kỳ hoàn tất, nếu khoảng cách >= ~1/5 màn hình thì phóng đạn gây choáng
        double effectiveBinaryInterval = Math.max(0.05, getBinaryTreeInterval());
        while (binaryTreeCooldownTimer >= effectiveBinaryInterval) {
            binaryTreeCooldownTimer -= effectiveBinaryInterval;
            rangedCycleCount++;
            if (initialDist >= RANGED_ATTACK_MIN_DISTANCE) {
                castBinaryTreeBranching(enemy, target);
                firedRangedThisTick = true;
            }
        }

        double effectiveLoopInterval = Math.max(0.05, getInfiniteLoopInterval());
        while (infiniteLoopCooldownTimer >= effectiveLoopInterval) {
            infiniteLoopCooldownTimer -= effectiveLoopInterval;
            if (initialDist >= RANGED_ATTACK_MIN_DISTANCE) {
                castInfiniteLoop(enemy, target);
            }
        }

        // 2. Liên tục di chuyển qua lại quanh người chơi, kết hợp tự động nhảy lên bục thấp gần đó hoặc tụt xuống bục
        moveAndNavigatePlatformsContinuously(enemy, target, deltaTime);

        // 3. Đánh thường cận chiến (KHÔNG gây choáng) khi ở trong tầm cận chiến
        double distAfterMove = enemy.distanceTo(target);
        if (!firedRangedThisTick
                && (distAfterMove <= MELEE_ATTACK_RANGE || initialDist <= MELEE_ATTACK_RANGE)
                && meleeCooldownTimer <= 0) {
            performMeleeAttack(enemy, target);
            meleeCooldownTimer = getMeleeInterval();
        }
    }

    private void moveAndNavigatePlatformsContinuously(Enemy enemy, Player target, double deltaTime) {
        double moveSpeed = enemy.getSpeed() * (phase == 2 ? 1.10 : 1.0);
        if (moveSpeed <= 0) {
            enemy.setVx(0);
            return;
        }

        navigatePlatformsTowardTarget(enemy, target);
        this.weaveSide = moveHorizontallyAroundTarget(enemy, target.getCenterX(), moveSpeed, deltaTime, this.weaveSide);
    }

    static void navigatePlatformsTowardTarget(Enemy enemy, Player target) {
        if (!(enemy instanceof PlatformEnemy platformEnemy)) {
            return;
        }
        double dy = target.getCenterY() - enemy.getCenterY();
        if (dy > DROP_HEIGHT_DIFFERENCE_TRIGGER) {
            platformEnemy.dropDownFromPlatform();
        } else if (dy < -JUMP_HEIGHT_DIFFERENCE_TRIGGER && platformEnemy.canJumpToNearbyLowPlatform(target)) {
            platformEnemy.jump();
        }
    }

    static double moveHorizontallyAroundTarget(Enemy enemy, double targetCenterX, double moveSpeed,
                                               double deltaTime, double currentWeaveSide) {
        double roomW = enemy.getRoomWidth();
        double minCenter = 70.0 + enemy.getWidth() * 0.5;
        double maxCenter = Math.max(minCenter, roomW - 70.0 - enemy.getWidth() * 0.5);

        double leftBound = Math.max(minCenter, targetCenterX - WEAVE_OFFSET_X);
        double rightBound = Math.min(maxCenter, targetCenterX + WEAVE_OFFSET_X);
        if (rightBound - leftBound < 120.0) {
            if (leftBound <= minCenter + 1.0) {
                rightBound = Math.min(maxCenter, leftBound + 140.0);
            } else {
                leftBound = Math.max(minCenter, rightBound - 140.0);
            }
        }

        double centerX = enemy.getCenterX();
        double weaveSide = currentWeaveSide >= 0 ? 1.0 : -1.0;
        if (centerX > rightBound) {
            weaveSide = -1.0;
        } else if (centerX < leftBound) {
            weaveSide = 1.0;
        }

        double remaining = moveSpeed * deltaTime;
        double span = rightBound - leftBound;

        // Nếu đang ở ngoài vùng đảo cánh, trước tiên tiến thẳng vào biên gần nhất
        if (centerX > rightBound) {
            double step = Math.min(remaining, centerX - rightBound);
            centerX -= step;
            remaining -= step;
            enemy.setVx(-moveSpeed);
        } else if (centerX < leftBound) {
            double step = Math.min(remaining, leftBound - centerX);
            centerX += step;
            remaining -= step;
            enemy.setVx(moveSpeed);
        }

        if (remaining > 1e-6 && span > 1.0) {
            remaining = remaining % (2.0 * span);
            int safety = 0;
            while (remaining > 1e-6 && safety++ < 4) {
                double goal = (weaveSide > 0) ? rightBound : leftBound;
                double diff = goal - centerX;
                if (Math.abs(diff) <= 1e-6) {
                    weaveSide = -weaveSide;
                    continue;
                }
                double dir = Math.signum(diff);
                double step = Math.min(remaining, Math.abs(diff));
                centerX += dir * step;
                remaining -= step;
                enemy.setVx(dir * moveSpeed);
                if (Math.abs(goal - centerX) <= 1e-6) {
                    weaveSide = -weaveSide;
                }
            }
        } else if (Math.abs(enemy.getVx()) < 1e-6) {
            enemy.setVx(weaveSide * moveSpeed);
        }

        enemy.setX(centerX - enemy.getWidth() * 0.5);
        return weaveSide;
    }

    private void patrolRoomContinuously(Enemy enemy, double deltaTime) {
        double moveSpeed = enemy.getSpeed();
        if (moveSpeed <= 0) {
            enemy.setVx(0);
            return;
        }
        double minX = 70.0;
        double maxX = Math.max(minX, enemy.getRoomWidth() - 70.0 - enemy.getWidth());
        double dir = (weaveSide >= 0) ? 1.0 : -1.0;
        double nextX = enemy.getX() + dir * moveSpeed * deltaTime;
        if (nextX <= minX) {
            nextX = minX;
            weaveSide = 1.0;
            dir = 1.0;
        } else if (nextX >= maxX) {
            nextX = maxX;
            weaveSide = -1.0;
            dir = -1.0;
        }
        enemy.setVx(dir * moveSpeed);
        enemy.setX(nextX);
    }

    static void triggerMeleeAnimationOnEnemy(Enemy enemy) {
        if (enemy instanceof PlatformEnemy platformEnemy) {
            platformEnemy.triggerMeleeSmashAnimation();
        } else {
            enemy.triggerAttackAnimation();
        }
    }

    /**
     * Đòn đánh thường (cận chiến) của Boss: chỉ gây sát thương cận chiến, KHÔNG gây choáng lên người chơi.
     */
    public boolean performMeleeAttack(Enemy enemy, Player target) {
        if (enemy == null || target == null || target.isDead()) {
            return false;
        }
        triggerMeleeAnimationOnEnemy(enemy);
        target.takeDamage(enemy.getDamage() * 1.2);
        return true;
    }

    /**
     * Đòn đánh xa theo chu kỳ của Boss: phóng đạn phân nhánh mang hiệu ứng GÂY CHOÁNG khi trúng người chơi.
     */
    public List<Projectile> castBinaryTreeBranching(Enemy enemy, Player target) {
        List<Projectile> created = new ArrayList<>(1);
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
                BINARY_TREE_ORB_COLOR
        ).withStunDuration(BOSS_PROJECTILE_STUN_DURATION)
                .configureBinaryBranching(binaryTreeDepth, 0.34, spreadAngleRad);
        enemy.spawnProjectile(rootProjectile);
        created.add(rootProjectile);

        return created;
    }

    /**
     * Tung vùng tròn làm chậm diện rộng (bán kính mở rộng gấp đôi: Phase 1 = 170px, Phase 2 = 210px),
     * chỉ làm chậm người chơi chứ không trói chân ngắt di chuyển.
     */
    public InfiniteLoopZone castInfiniteLoop(Enemy enemy, Player target) {
        double zoneCenterX = (target != null) ? target.getCenterX() : enemy.getCenterX();
        double zoneCenterY = (target != null) ? target.getCenterY() : enemy.getCenterY();

        double radius = (phase == 2) ? PHASE_2_SLOW_ZONE_RADIUS : PHASE_1_SLOW_ZONE_RADIUS;
        double duration = (phase == 2) ? 3.2 : 2.6;
        double slowFactor = (phase == 2) ? 0.35 : 0.45;

        InfiniteLoopZone zone = new InfiniteLoopZone(
                zoneCenterX, zoneCenterY,
                radius, duration, slowFactor,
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

    public int getRangedCycleCount() {
        return rangedCycleCount;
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
