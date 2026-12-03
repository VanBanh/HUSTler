package org.example.hustler.entity.enemy.ai;

import org.example.hustler.entity.Player;
import org.example.hustler.entity.enemy.Enemy;
import org.example.hustler.entity.enemy.GuardMinionEnemy;

/**
 * Chiến thuật "Lính Gác" ({@code GuardPatrolStrategy}) dành cho các đơn vị nhỏ trên mặt đất ở màn khởi đầu
 * cũng như đội lính gác do Boss chính / Boss phụ triệu hồi:
 * <ul>
 *   <li><b>Tuần tra điềm tĩnh (Calm Patrol)</b>: Khi người chơi ở ngoài tầm cảnh giới ({@link #AGGRO_RANGE}),
 *       lính gác đi bộ tuần tra đều đặn ({@link #PATROL_SPEED_MULTIPLIER}) quanh chốt gác / Boss mà không nhảy loạn xạ
 *       và không bị giật/kéo tức thời khi Boss di chuyển hay dịch chuyển.</li>
 *   <li><b>Truy kích &amp; Nhảy lên bục thấp gần đó</b>: Khi người chơi tiến vào tầm cảnh giới, lính gác tiến ra cản đường;
 *       chỉ bật nhảy khi ngay cạnh nó có một <b>bục thấp</b> để leo lên tiếp cận người chơi, tuyệt đối không nhảy liên tục
 *       trên mặt đất phẳng và không nhảy trực tiếp từ mặt đất lên bục cao nhất.</li>
 * </ul>
 */
public class GuardPatrolStrategy implements EnemyAIStrategy {

    public static final double PATROL_RADIUS = 110.0;
    public static final double AGGRO_RANGE = 400.0;
    public static final double LEASH_RANGE = 560.0;
    public static final double ATTACK_COOLDOWN_SECONDS = 0.85;
    public static final double PATROL_SPEED_MULTIPLIER = 0.85;
    public static final double CHASE_SPEED_MULTIPLIER = 1.05;

    private final Enemy summoner;
    private final double postOffsetX;
    private double fallbackAnchorX = Double.NaN;
    private double patrolDirection;
    private double attackCooldown = 0.0;
    private boolean engagingTarget = false;

    public GuardPatrolStrategy() {
        this(null, 0.0);
    }

    public GuardPatrolStrategy(Enemy summoner, double postOffsetX) {
        this.summoner = summoner;
        this.postOffsetX = postOffsetX;
        this.patrolDirection = (postOffsetX >= 0) ? 1.0 : -1.0;
    }

    @Override
    public void execute(Enemy enemy, Player target, double deltaTime) {
        if (enemy == null || !enemy.isActive() || enemy.isDead() || deltaTime <= 0) {
            return;
        }

        if (Double.isNaN(fallbackAnchorX)) {
            fallbackAnchorX = enemy.getCenterX();
        }

        if (attackCooldown > 0) {
            attackCooldown = Math.max(0.0, attackCooldown - deltaTime);
        }

        double roomW = enemy.getRoomWidth();
        double anchorX = resolveGuardAnchorX(roomW);
        double baseSpeed = enemy.getSpeed();
        if (baseSpeed <= 0) {
            enemy.setVx(0);
            return;
        }

        boolean shouldEngage = false;
        if (target != null && !target.isDead()) {
            double distToTarget = enemy.distanceTo(target);
            boolean withinLeash = (summoner != null) || (Math.abs(target.getCenterX() - anchorX) <= LEASH_RANGE);
            if (distToTarget <= AGGRO_RANGE && withinLeash) {
                shouldEngage = true;
            } else if (engagingTarget && distToTarget <= AGGRO_RANGE * 1.25 && withinLeash) {
                shouldEngage = true;
            }
        }
        this.engagingTarget = shouldEngage;

        if (shouldEngage) {
            double chaseSpeed = baseSpeed * CHASE_SPEED_MULTIPLIER;
            double dx = target.getCenterX() - enemy.getCenterX();
            double dy = target.getCenterY() - enemy.getCenterY();

            if (Math.abs(dx) > 10.0) {
                double dir = Math.signum(dx);
                double step = Math.min(Math.abs(dx), chaseSpeed * deltaTime);
                enemy.setVx(dir * chaseSpeed);
                enemy.setX(clampRoomX(enemy, enemy.getX() + dir * step, roomW));
            } else {
                enemy.setVx(patrolDirection * baseSpeed * 0.5);
            }

            if (enemy instanceof GuardMinionEnemy guard) {
                if (guard.canJumpToNearbyLowPlatform(target)) {
                    guard.jump();
                } else if (dy > 55.0) {
                    guard.dropDownFromPlatform();
                }
            }

            if (enemy.intersects(target) && attackCooldown <= 0) {
                enemy.triggerAttackAnimation();
                target.takeDamage(enemy.getDamage());
                attackCooldown = ATTACK_COOLDOWN_SECONDS;
            }
        } else {
            // Đi bộ tuần tra điềm tĩnh quanh chốt gác / quanh Boss (không nhảy liên tục trên mặt phẳng)
            double patrolSpeed = baseSpeed * PATROL_SPEED_MULTIPLIER;
            double rightLimit = Math.max(140.0, roomW - 70.0);
            double minCenter = Math.max(70.0 + enemy.getWidth() * 0.5, anchorX - PATROL_RADIUS);
            double maxCenter = Math.min(rightLimit - enemy.getWidth() * 0.5, anchorX + PATROL_RADIUS);
            if (maxCenter - minCenter < 60.0) {
                minCenter = Math.max(70.0, anchorX - 60.0);
                maxCenter = Math.min(rightLimit, minCenter + 120.0);
            }

            double centerX = enemy.getCenterX();
            double step = patrolSpeed * deltaTime;
            double nextCenter;

            if (centerX > maxCenter) {
                patrolDirection = -1.0;
                nextCenter = Math.max(maxCenter, centerX - step);
            } else if (centerX < minCenter) {
                patrolDirection = 1.0;
                nextCenter = Math.min(minCenter, centerX + step);
            } else {
                nextCenter = centerX + patrolDirection * step;
                if (nextCenter >= maxCenter) {
                    nextCenter = maxCenter;
                    patrolDirection = -1.0;
                } else if (nextCenter <= minCenter) {
                    nextCenter = minCenter;
                    patrolDirection = 1.0;
                }
            }

            enemy.setVx(patrolDirection * patrolSpeed);
            enemy.setX(clampRoomX(enemy, nextCenter - enemy.getWidth() * 0.5, roomW));

            if (target != null && !target.isDead() && enemy.intersects(target) && attackCooldown <= 0) {
                enemy.triggerAttackAnimation();
                target.takeDamage(enemy.getDamage());
                attackCooldown = ATTACK_COOLDOWN_SECONDS;
            }
        }
    }

    private double resolveGuardAnchorX(double roomW) {
        if (summoner != null && summoner.isActive() && !summoner.isDead()) {
            double maxAnchor = Math.max(90.0, roomW - 90.0);
            double anchored = Math.clamp(summoner.getCenterX() + postOffsetX, 90.0, maxAnchor);
            fallbackAnchorX = anchored;
            return anchored;
        }
        return fallbackAnchorX;
    }

    private double clampRoomX(Enemy enemy, double candidateX, double roomW) {
        double maxX = Math.max(52.0, roomW - 52.0 - enemy.getWidth());
        return Math.clamp(candidateX, 52.0, maxX);
    }

    public boolean isEngagingTarget() {
        return engagingTarget;
    }

    public double getPostOffsetX() {
        return postOffsetX;
    }
}
