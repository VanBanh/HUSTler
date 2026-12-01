package org.example.hustler.entity.enemy.ai;

import org.example.hustler.entity.Player;
import org.example.hustler.entity.enemy.Enemy;
import org.example.hustler.entity.enemy.FailedCourseEnemy;

import java.util.List;

/**
 * Chiến thuật cho Quái "Trượt Môn" ({@code FailedCourseEnemy}):
 * <ul>
 *   <li>Di chuyển truy đuổi và tấn công cận chiến Player thông thường.</li>
 *   <li>Theo dõi lượng máu của quái: khi máu {@code <= 50%} (tức {@code healthPercentage <= 0.5})
 *       và chưa từng phân thân, kích hoạt phân thân thành 2 quái nhỏ hơn (máu và sát thương giảm một nửa,
 *       không phân thân tiếp).</li>
 * </ul>
 */
public class SplitBehaviorStrategy implements EnemyAIStrategy {

    public static final double SPLIT_HEALTH_THRESHOLD = 0.50;

    private boolean canSplit;
    private boolean hasSplit = false;
    private double attackCooldown = 0.0;
    private static final double MELEE_COOLDOWN_SECONDS = 0.8;

    public SplitBehaviorStrategy() {
        this(true);
    }

    public SplitBehaviorStrategy(boolean canSplit) {
        this.canSplit = canSplit;
    }

    @Override
    public void execute(Enemy enemy, Player target, double deltaTime) {
        if (enemy == null || !enemy.isActive() || enemy.isDead()) {
            return;
        }

        checkAndTriggerSplit(enemy);

        if (deltaTime <= 0) {
            return;
        }

        if (attackCooldown > 0) {
            attackCooldown = Math.max(0.0, attackCooldown - deltaTime);
        }

        if (target != null && !target.isDead()) {
            double dx = target.getCenterX() - enemy.getCenterX();
            double dy = target.getCenterY() - enemy.getCenterY();
            double distance = Math.hypot(dx, dy);

            if (distance > 1e-4) {
                double vx = (dx / distance) * enemy.getSpeed();
                double vy = (dy / distance) * enemy.getSpeed();
                enemy.setVx(vx);
                enemy.setVy(vy);
                enemy.setX(enemy.getX() + vx * deltaTime);
                enemy.setY(enemy.getY() + vy * deltaTime);
            } else {
                enemy.setVx(0);
                enemy.setVy(0);
            }

            if (enemy.intersects(target) && attackCooldown <= 0) {
                enemy.triggerAttackAnimation();
                target.takeDamage(enemy.getDamage());
                attackCooldown = MELEE_COOLDOWN_SECONDS;
            }
        } else {
            enemy.setVx(0);
            enemy.setVy(0);
        }
    }

    public boolean checkAndTriggerSplit(Enemy enemy) {
        if (enemy == null || enemy.isDead() || !canSplit || hasSplit) {
            return false;
        }

        if (enemy.getHealthPercentage() <= SPLIT_HEALTH_THRESHOLD) {
            if (enemy instanceof FailedCourseEnemy failedCourseEnemy) {
                if (!failedCourseEnemy.canSplit()) {
                    this.canSplit = false;
                    return false;
                }
                List<FailedCourseEnemy> clones = failedCourseEnemy.createSplitClones();
                for (FailedCourseEnemy clone : clones) {
                    enemy.spawnMinion(clone);
                }
            } else {
                FailedCourseEnemy leftClone = FailedCourseEnemy.createMiniClone(
                        enemy.getX() - 28, enemy.getY(),
                        enemy.getMaxHealth() * 0.5, enemy.getDamage() * 0.5, enemy.getSpeed() * 1.15);
                FailedCourseEnemy rightClone = FailedCourseEnemy.createMiniClone(
                        enemy.getX() + 28, enemy.getY(),
                        enemy.getMaxHealth() * 0.5, enemy.getDamage() * 0.5, enemy.getSpeed() * 1.15);
                enemy.spawnMinion(leftClone);
                enemy.spawnMinion(rightClone);
            }
            hasSplit = true;
            return true;
        }
        return false;
    }

    public boolean canSplit() {
        return canSplit;
    }

    public void setCanSplit(boolean canSplit) {
        this.canSplit = canSplit;
    }

    public boolean hasSplit() {
        return hasSplit;
    }
}
