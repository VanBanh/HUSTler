package org.example.hustler.entity.enemy.boss;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.hustler.combat.Projectile;
import org.example.hustler.core.GameSettings;
import org.example.hustler.entity.Player;
import org.example.hustler.entity.enemy.CourseBoss;

/**
 * Hành động Pha Độ Khó Cao Màn 1 (Đại Số Tuyến Tính):
 * Dịch chuyển ra xa người chơi nhất có thể, hiển thị cảnh báo (telegraph) rồi tung đòn AoE Ma Trận
 * kèm hiệu ứng <b>đẩy lùi (knockback)</b> người chơi về phía rìa màn hình đối diện.
 */
public class KnockbackAoEThresholdAction implements PhaseThresholdAction {

    public static final double BASE_TELEGRAPH_SECONDS = 0.65;
    public static final double RECOVERY_SECONDS = 0.40;
    public static final double KNOCKBACK_SPEED = 780.0;

    private static final Color AOE_TELEGRAPH_FILL = Color.rgb(0, 229, 255, 0.14);
    private static final Color AOE_TELEGRAPH_STROKE = Color.web("#00E5FF");
    private static final Color AOE_ORB_COLOR = Color.web("#26C6DA");
    private static final Font WARN_FONT = Font.font("SansSerif", FontWeight.EXTRA_BOLD, 15);

    private boolean hardTriggered = false;
    private boolean nightmare1Triggered = false;
    private boolean nightmare2Triggered = false;
    private int triggerCount = 0;

    private double telegraphTimer = 0.0;
    private double recoveryTimer = 0.0;
    private boolean burstReleased = false;

    @Override
    public void checkAndTrigger(CourseBoss boss, Player target) {
        if (boss == null || boss.isDead() || !boss.isActive() || boss.isInvulnerableUntilMinionsSpawned()) {
            return;
        }
        if (isActionActive() || target == null || !GameSettings.isHighDifficulty()) {
            return;
        }

        GameSettings.Difficulty diff = GameSettings.getCurrentDifficulty();
        double hpRatio = boss.getHealthPercentage();

        if (diff == GameSettings.Difficulty.HARD) {
            if (!hardTriggered && hpRatio < CourseBoss.HARD_TELEPORT_HP_THRESHOLD) {
                hardTriggered = true;
                startTeleportKnockbackSequence(boss, target);
            }
        } else if (diff == GameSettings.Difficulty.NIGHTMARE) {
            if (!nightmare1Triggered && hpRatio <= CourseBoss.NIGHTMARE_FIRST_TELEPORT_HP_THRESHOLD + 1e-9) {
                nightmare1Triggered = true;
                startTeleportKnockbackSequence(boss, target);
            } else if (nightmare1Triggered && !nightmare2Triggered
                    && hpRatio <= CourseBoss.NIGHTMARE_SECOND_TELEPORT_HP_THRESHOLD + 1e-9) {
                nightmare2Triggered = true;
                startTeleportKnockbackSequence(boss, target);
            }
        }
    }

    private void startTeleportKnockbackSequence(CourseBoss boss, Player target) {
        boss.teleportToFarthestGroundEdge(target);
        this.triggerCount++;
        this.telegraphTimer = Math.max(0.18, BASE_TELEGRAPH_SECONDS * GameSettings.getTelegraphDurationMultiplier());
        this.recoveryTimer = RECOVERY_SECONDS;
        this.burstReleased = false;
        boss.triggerAttackAnimation();
    }

    @Override
    public boolean updateActiveAction(CourseBoss boss, Player target, double deltaTime) {
        if (!isActionActive() || deltaTime <= 0) {
            return false;
        }
        boss.setVx(0.0);
        if (telegraphTimer > 0) {
            telegraphTimer -= deltaTime;
            if (telegraphTimer <= 0 && !burstReleased) {
                telegraphTimer = 0.0;
                burstReleased = true;
                releaseAoEAndKnockback(boss, target);
            }
            return true;
        }

        recoveryTimer = Math.max(0.0, recoveryTimer - deltaTime);
        return recoveryTimer > 0;
    }

    private void releaseAoEAndKnockback(CourseBoss boss, Player target) {
        boss.triggerAttackAnimation();

        // Đẩy lùi mạnh người chơi về phía rìa màn hình đối diện kèm sát thương AoE
        if (target != null && !target.isDead()) {
            double pushDir = (target.getCenterX() >= boss.getCenterX()) ? 1.0 : -1.0;
            target.takeDamage(boss.getDamage() * 0.95);
            target.applyKnockback(pushDir * KNOCKBACK_SPEED, -190.0, 0.58);
        }

        // Bắn kèm vòng sóng năng lượng Ma Trận tỏa rộng (không gây choáng)
        double originX = boss.getCenterX();
        double originY = boss.getCenterY() - 8.0;
        double baseAngle = (target != null)
                ? Math.atan2((target.getCenterY() - originY) * 0.35, target.getCenterX() - originX)
                : 0.0;
        int orbCount = 7;
        double halfSpreadDeg = 42.0;
        double stepDeg = (2.0 * halfSpreadDeg) / (orbCount - 1);
        for (int i = 0; i < orbCount; i++) {
            double angle = baseAngle + Math.toRadians(-halfSpreadDeg + i * stepDeg);
            Projectile waveOrb = new Projectile(
                    originX - 9.0, originY - 9.0, 18.0, 18.0,
                    Math.cos(angle) * 410.0, Math.sin(angle) * 410.0,
                    boss.getDamage() * 0.85, true, 5.0, AOE_ORB_COLOR
            ).withStunDuration(0.0);
            boss.spawnProjectile(waveOrb);
        }
    }

    @Override
    public boolean isActionActive() {
        return telegraphTimer > 0 || recoveryTimer > 0;
    }

    @Override
    public boolean shouldHaltGuardSummoning(CourseBoss boss) {
        return GameSettings.isHighDifficulty() && boss.getHealthPercentage() < CourseBoss.STOP_GUARD_SUMMON_HP_THRESHOLD;
    }

    @Override
    public int getTriggerCount() {
        return triggerCount;
    }

    @Override
    public String getActiveStatusText() {
        if (telegraphTimer > 0) {
            return String.format("⚠ CẢNH BÁO AOE MA TRẬN & ĐẨY LÙI (%.1fs)!", telegraphTimer);
        }
        return "BÙNG NỔ MA TRẬN ĐẨY LÙI!";
    }

    @Override
    public void renderOverlay(CourseBoss boss, GraphicsContext gc) {
        if (!isActionActive() || gc == null) {
            return;
        }
        double cx = boss.getCenterX();
        double cy = boss.getCenterY();
        if (telegraphTimer > 0) {
            gc.setFill(AOE_TELEGRAPH_FILL);
            gc.fillOval(cx - 210, cy - 110, 420, 220);
            gc.setStroke(AOE_TELEGRAPH_STROKE);
            gc.setLineWidth(3.0);
            gc.setLineDashes(10.0, 7.0);
            gc.strokeOval(cx - 210, cy - 110, 420, 220);
            gc.setLineDashes(null);

            gc.setFill(Color.web("#FFEA00"));
            gc.setFont(WARN_FONT);
            gc.fillText(getActiveStatusText(), Math.clamp(cx - 170, 40, 1480), boss.getY() - 28);
        }
    }
}
