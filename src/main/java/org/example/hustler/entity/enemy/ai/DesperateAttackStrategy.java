package org.example.hustler.entity.enemy.ai;

import javafx.scene.paint.Color;
import org.example.hustler.combat.Projectile;
import org.example.hustler.core.GameSettings;
import org.example.hustler.entity.Player;
import org.example.hustler.entity.enemy.CourseBoss;
import org.example.hustler.entity.enemy.Enemy;
import org.example.hustler.entity.enemy.MidtermSubBoss;

import java.util.ArrayList;
import java.util.List;

/**
 * Chiến thuật Phase 3 ({@code DesperateAttackStrategy}) theo phong cách Bleach vs Naruto khi máu Boss xuống dưới 30%:
 * <ul>
 *   <li>Tự động được kích hoạt thông qua {@code setStrategy(new DesperateAttackStrategy())} khi máu {@code < 30%}.</li>
 *   <li>Tốc độ di chuyển bùng nổ, nhảy truy đuổi người chơi liên tục và ưu tiên áp sát chém cận chiến gây choáng nhẹ.</li>
 *   <li>Chỉ xả đạn tầm xa tỏa tròn 360 độ (cũng gây choáng nhẹ khi trúng) khi khoảng cách tới người chơi đủ lớn
 *       ({@code >= DsaPhaseStrategy.RANGED_ATTACK_MIN_DISTANCE}) hoặc khi không có mục tiêu ở gần.</li>
 *   <li>Thời gian hồi chiêu tự động nhân với {@link GameSettings#getBossCooldownMultiplier()}.</li>
 * </ul>
 */
public class DesperateAttackStrategy implements EnemyAIStrategy {

    private final int bulletsPerWave;
    private final double baseFireInterval;
    private final double bulletSpeed;
    private final double angularStepRad;

    private double fireTimer = 0.0;
    private double meleeCooldownTimer = 0.0;
    private double spiralOffsetAngle = 0.0;
    private int waveCount = 0;

    public DesperateAttackStrategy() {
        this(6, 0.65, 310.0, Math.toRadians(18.0));
    }

    public DesperateAttackStrategy(int bulletsPerWave, double baseFireInterval,
                                   double bulletSpeed, double angularStepRad) {
        this.bulletsPerWave = Math.max(4, bulletsPerWave);
        this.baseFireInterval = Math.max(0.15, baseFireInterval);
        this.bulletSpeed = bulletSpeed;
        this.angularStepRad = angularStepRad;
    }

    @Override
    public void execute(Enemy enemy, Player target, double deltaTime) {
        if (enemy == null || !enemy.isActive() || enemy.isDead() || deltaTime <= 0) {
            return;
        }

        if (meleeCooldownTimer > 0) {
            meleeCooldownTimer = Math.max(0.0, meleeCooldownTimer - deltaTime);
        }

        double initialDist = Double.MAX_VALUE;
        double distAfterMove = Double.MAX_VALUE;

        // Di chuyển tốc độ cao, nhảy truy đuổi và ưu tiên đánh tầm gần gây choáng nhẹ (không đi lố qua vị trí Player)
        if (target != null && !target.isDead()) {
            initialDist = enemy.distanceTo(target);
            double dx = target.getCenterX() - enemy.getCenterX();
            double dy = target.getCenterY() - enemy.getCenterY();
            double absDx = Math.abs(dx);

            if (absDx > 48.0) {
                double moveSpeed = enemy.getSpeed() * 1.20;
                double dirX = Math.signum(dx);
                double maxStep = Math.max(0.0, absDx - 48.0);
                double actualStep = Math.min(moveSpeed * deltaTime, maxStep);
                enemy.setVx(dirX * moveSpeed);
                enemy.setX(enemy.getX() + dirX * actualStep);
            } else {
                enemy.setVx(0);
            }

            if (dy < -DsaPhaseStrategy.JUMP_HEIGHT_DIFFERENCE_TRIGGER) {
                if (enemy instanceof CourseBoss courseBoss) {
                    courseBoss.jump();
                } else if (enemy instanceof MidtermSubBoss subBoss) {
                    subBoss.jump();
                }
            }

            distAfterMove = enemy.distanceTo(target);
            if ((distAfterMove <= DsaPhaseStrategy.MELEE_ATTACK_RANGE || initialDist <= DsaPhaseStrategy.MELEE_ATTACK_RANGE)
                    && meleeCooldownTimer <= 0) {
                if (enemy instanceof CourseBoss courseBoss) {
                    courseBoss.triggerMeleeSmashAnimation();
                } else if (enemy instanceof MidtermSubBoss subBoss) {
                    subBoss.triggerMeleeSmashAnimation();
                } else {
                    enemy.triggerAttackAnimation();
                }
                target.takeDamage(enemy.getDamage() * 1.30);
                target.applyStun(CourseBoss.BOSS_HIT_STUN_DURATION);
                meleeCooldownTimer = 0.65 * GameSettings.getBossCooldownMultiplier();
            }
        }

        // Chỉ bắn đạn tầm xa khi khoảng cách đủ lớn (hoặc khi người chơi không ở tầm áp sát cận chiến)
        if (target == null || target.isDead() || initialDist >= DsaPhaseStrategy.RANGED_ATTACK_MIN_DISTANCE) {
            fireTimer += deltaTime;
            double effectiveInterval = getFireInterval();
            while (fireTimer >= effectiveInterval) {
                fireTimer -= effectiveInterval;
                fire360RadialBurst(enemy);
            }
        }
    }

    public List<Projectile> fire360RadialBurst(Enemy enemy) {
        List<Projectile> wave = new ArrayList<>(bulletsPerWave);
        double startX = enemy.getCenterX() - 6;
        double startY = enemy.getCenterY() - 6;
        double angleStep = (2.0 * Math.PI) / bulletsPerWave;

        for (int i = 0; i < bulletsPerWave; i++) {
            double angle = spiralOffsetAngle + i * angleStep;
            double vx = Math.cos(angle) * bulletSpeed;
            double vy = Math.sin(angle) * bulletSpeed;

            Projectile bullet = new Projectile(
                    startX, startY, 12, 12,
                    vx, vy,
                    enemy.getDamage() * 0.85,
                    true,
                    4.0,
                    Color.web("#FF1744")
            ).withStunDuration(DsaPhaseStrategy.BOSS_PROJECTILE_STUN_DURATION);
            enemy.spawnProjectile(bullet);
            wave.add(bullet);
        }

        spiralOffsetAngle = (spiralOffsetAngle + angularStepRad) % (2.0 * Math.PI);
        waveCount++;
        return wave;
    }

    public int getBulletsPerWave() {
        return bulletsPerWave;
    }

    public double getFireInterval() {
        return baseFireInterval * GameSettings.getBossCooldownMultiplier();
    }

    public int getWaveCount() {
        return waveCount;
    }
}
