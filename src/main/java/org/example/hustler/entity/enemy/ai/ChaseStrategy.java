package org.example.hustler.entity.enemy.ai;

import org.example.hustler.entity.Player;
import org.example.hustler.entity.enemy.Enemy;
import org.example.hustler.entity.enemy.PlatformEnemy;

/**
 * Chiến thuật truy đuổi cơ bản (Chase / Melee) dành cho các loại quái thường trong các tòa nhà HUST.
 * Tự động di chuyển ngang kết hợp nhảy lên bục thấp / tụt xuống bục khi thực thể thuộc {@link PlatformEnemy} trong phòng.
 */
public class ChaseStrategy implements EnemyAIStrategy {

    private static final double COOLDOWN_SECONDS = 0.85;
    private double attackCooldown = 0.0;

    @Override
    public void execute(Enemy enemy, Player target, double deltaTime) {
        if (enemy == null || !enemy.isActive() || enemy.isDead() || deltaTime <= 0) {
            return;
        }

        if (attackCooldown > 0) {
            attackCooldown = Math.max(0.0, attackCooldown - deltaTime);
        }

        if (target != null && !target.isDead()) {
            chaseTarget(enemy, target, deltaTime);

            if (enemy.intersects(target) && attackCooldown <= 0) {
                enemy.triggerAttackAnimation();
                target.takeDamage(enemy.getDamage());
                attackCooldown = COOLDOWN_SECONDS;
            }
        } else {
            enemy.setVx(0);
            if (!(enemy instanceof PlatformEnemy)) {
                enemy.setVy(0);
            }
        }
    }

    static void chaseTarget(Enemy enemy, Player target, double deltaTime) {
        double speed = enemy.getSpeed();
        if (speed <= 0) {
            enemy.setVx(0);
            return;
        }

        double dx = target.getCenterX() - enemy.getCenterX();
        double dy = target.getCenterY() - enemy.getCenterY();

        if (enemy instanceof PlatformEnemy platformEnemy
                && (platformEnemy.isManagedByRoomPhysics() || platformEnemy.getKnownPlatforms() != null)) {
            if (Math.abs(dx) > 6.0) {
                double dir = Math.signum(dx);
                double step = Math.min(Math.abs(dx), speed * deltaTime);
                double maxX = Math.max(52.0, enemy.getRoomWidth() - 52.0 - enemy.getWidth());
                enemy.setVx(dir * speed);
                enemy.setX(Math.clamp(enemy.getX() + dir * step, 52.0, maxX));
            } else {
                enemy.setVx(0);
            }

            if (platformEnemy.canJumpToNearbyLowPlatform(target)) {
                platformEnemy.jump();
            } else if (dy > 55.0) {
                platformEnemy.dropDownFromPlatform();
            }
            return;
        }

        double dist = Math.hypot(dx, dy);
        if (dist > 1e-4) {
            double vx = (dx / dist) * speed;
            double vy = (dy / dist) * speed;
            enemy.setVx(vx);
            enemy.setVy(vy);
            enemy.setX(enemy.getX() + vx * deltaTime);
            enemy.setY(enemy.getY() + vy * deltaTime);
        } else {
            enemy.setVx(0);
            enemy.setVy(0);
        }
    }
}
