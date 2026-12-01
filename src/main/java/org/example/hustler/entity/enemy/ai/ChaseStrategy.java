package org.example.hustler.entity.enemy.ai;

import org.example.hustler.entity.Player;
import org.example.hustler.entity.enemy.Enemy;

/**
 * Chiến thuật truy đuổi cơ bản (Chase / Melee) dành cho các loại quái thường trong các tòa nhà HUST.
 */
public class ChaseStrategy implements EnemyAIStrategy {

    private double attackCooldown = 0.0;
    private static final double COOLDOWN_SECONDS = 0.85;

    @Override
    public void execute(Enemy enemy, Player target, double deltaTime) {
        if (enemy == null || !enemy.isActive() || enemy.isDead() || deltaTime <= 0) {
            return;
        }

        if (attackCooldown > 0) {
            attackCooldown = Math.max(0.0, attackCooldown - deltaTime);
        }

        if (target != null && !target.isDead()) {
            double dx = target.getCenterX() - enemy.getCenterX();
            double dy = target.getCenterY() - enemy.getCenterY();
            double dist = Math.hypot(dx, dy);

            if (dist > 1e-4) {
                double vx = (dx / dist) * enemy.getSpeed();
                double vy = (dy / dist) * enemy.getSpeed();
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
                attackCooldown = COOLDOWN_SECONDS;
            }
        } else {
            enemy.setVx(0);
            enemy.setVy(0);
        }
    }
}
