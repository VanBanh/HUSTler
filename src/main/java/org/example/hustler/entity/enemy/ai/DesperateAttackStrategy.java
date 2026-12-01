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
 *   <li>Tốc độ di chuyển bùng nổ, nhảy truy đuổi người chơi liên tục; đòn chém thường cận chiến gây sát thương lớn
 *       nhưng <b>không gây choáng</b>.</li>
 *   <li>Đòn đánh xa tỏa tròn 360 độ hoạt động <b>theo chu kỳ đều đặn 3.0s</b> ({@link #DEFAULT_FIRE_INTERVAL}) và mang hiệu ứng
 *       <b>gây choáng</b> lên người chơi, kích hoạt khi khoảng cách đạt từ tầm ~1/5 màn hình ({@link DsaPhaseStrategy#RANGED_ATTACK_MIN_DISTANCE} = {@code 280px}).</li>
 *   <li>Thời gian chu kỳ tự động nhân với {@link GameSettings#getBossCooldownMultiplier()}.</li>
 * </ul>
 */
public class DesperateAttackStrategy implements EnemyAIStrategy {

    public static final double DEFAULT_FIRE_INTERVAL = 3.0;

    private final int bulletsPerWave;
    private final double baseFireInterval;
    private final double bulletSpeed;
    private final double angularStepRad;

    private double fireTimer = 0.0;
    private double meleeCooldownTimer = 0.0;
    private double spiralOffsetAngle = 0.0;
    private int waveCount = 0;

    public DesperateAttackStrategy() {
        this(6, DEFAULT_FIRE_INTERVAL, 310.0, Math.toRadians(18.0));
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

        if (target != null && target.isDead()) {
            enemy.setVx(0);
            return;
        }

        double initialDist = Double.MAX_VALUE;
        if (target != null) {
            initialDist = enemy.distanceTo(target);
        }

        // 1. Đòn đánh xa theo chu kỳ cố định (3.0s): cứ mỗi chu kỳ hoàn tất, nếu khoảng cách >= ~1/5 màn hình thì bắn loạt đạn gây choáng
        fireTimer += deltaTime;
        double effectiveInterval = Math.max(0.05, getFireInterval());
        while (fireTimer >= effectiveInterval) {
            fireTimer -= effectiveInterval;
            if (target == null || initialDist >= DsaPhaseStrategy.RANGED_ATTACK_MIN_DISTANCE) {
                fire360RadialBurst(enemy);
            }
        }

        // 2. Di chuyển tốc độ cao, nhảy truy đuổi và đánh thường cận chiến (KHÔNG gây choáng)
        if (target != null) {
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

            boolean targetIsHigher = dy < -DsaPhaseStrategy.JUMP_HEIGHT_DIFFERENCE_TRIGGER;
            boolean gapJumpChase = absDx > 160.0 && absDx < 340.0 && dy < -20.0;
            if (targetIsHigher || gapJumpChase) {
                if (enemy instanceof CourseBoss courseBoss) {
                    courseBoss.jump();
                } else if (enemy instanceof MidtermSubBoss subBoss) {
                    subBoss.jump();
                }
            }

            double distAfterMove = enemy.distanceTo(target);
            if (initialDist < DsaPhaseStrategy.RANGED_ATTACK_MIN_DISTANCE
                    && (distAfterMove <= DsaPhaseStrategy.MELEE_ATTACK_RANGE || initialDist <= DsaPhaseStrategy.MELEE_ATTACK_RANGE)
                    && meleeCooldownTimer <= 0) {
                if (enemy instanceof CourseBoss courseBoss) {
                    courseBoss.triggerMeleeSmashAnimation();
                } else if (enemy instanceof MidtermSubBoss subBoss) {
                    subBoss.triggerMeleeSmashAnimation();
                } else {
                    enemy.triggerAttackAnimation();
                }
                target.takeDamage(enemy.getDamage() * 1.30);
                meleeCooldownTimer = 0.65 * GameSettings.getBossCooldownMultiplier();
            }
        } else {
            enemy.setVx(0);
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
