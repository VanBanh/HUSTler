package org.example.hustler.entity.enemy.boss;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import org.example.hustler.combat.Projectile;
import org.example.hustler.core.GameSettings;
import org.example.hustler.entity.Player;
import org.example.hustler.entity.enemy.CourseBoss;

/**
 * Hành động dịch chuyển &amp; xả đạn hình quạt mặc định (dùng cho các Boss phụ trợ như Hệ Điều Hành khi tạo qua Factory).
 */
public class WideBarrageTeleportThresholdAction implements PhaseThresholdAction {

    private static final Color TELEPORT_AURA_FILL = Color.rgb(224, 64, 251, 0.22);
    private static final Color TELEPORT_AURA_STROKE = Color.web("#E040FB");
    private static final Color BARRAGE_PRIMARY_COLOR = Color.web("#E040FB");
    private static final Color BARRAGE_SECONDARY_COLOR = Color.web("#FF4081");

    private boolean hardTeleportTriggered = false;
    private boolean nightmareTeleport1Triggered = false;
    private boolean nightmareTeleport2Triggered = false;
    private int teleportCount = 0;
    private double teleportBarrageTimer = 0.0;
    private boolean pendingSecondaryBarrageVolley = false;

    @Override
    public void checkAndTrigger(CourseBoss boss, Player target) {
        if (boss == null || boss.isDead() || !boss.isActive() || boss.isInvulnerableUntilMinionsSpawned()) {
            return;
        }
        if (teleportBarrageTimer > 0 || target == null || !GameSettings.isHighDifficulty()) {
            return;
        }

        GameSettings.Difficulty difficulty = GameSettings.getCurrentDifficulty();
        double hpRatio = boss.getHealthPercentage();

        if (difficulty == GameSettings.Difficulty.HARD) {
            if (!hardTeleportTriggered && hpRatio < CourseBoss.HARD_TELEPORT_HP_THRESHOLD) {
                hardTeleportTriggered = true;
                executeTeleportBarrage(boss, target);
            }
        } else if (difficulty == GameSettings.Difficulty.NIGHTMARE) {
            if (!nightmareTeleport1Triggered && hpRatio <= CourseBoss.NIGHTMARE_FIRST_TELEPORT_HP_THRESHOLD + 1e-9) {
                nightmareTeleport1Triggered = true;
                executeTeleportBarrage(boss, target);
            } else if (nightmareTeleport1Triggered && !nightmareTeleport2Triggered
                    && hpRatio <= CourseBoss.NIGHTMARE_SECOND_TELEPORT_HP_THRESHOLD + 1e-9) {
                nightmareTeleport2Triggered = true;
                executeTeleportBarrage(boss, target);
            }
        }
    }

    private void executeTeleportBarrage(CourseBoss boss, Player target) {
        boss.teleportToFarthestGroundEdge(target);
        this.teleportCount++;
        this.teleportBarrageTimer = CourseBoss.TELEPORT_BARRAGE_CHANNEL_DURATION;
        this.pendingSecondaryBarrageVolley = true;
        boss.triggerAttackAnimation();
        fireWideVolley(boss, target, false);
    }

    private void fireWideVolley(CourseBoss boss, Player targetPlayer, boolean secondStaggeredWave) {
        double originX = boss.getCenterX();
        double originY = boss.getCenterY() - 6.0;
        double baseAngle = (targetPlayer != null)
                ? Math.atan2((targetPlayer.getCenterY() - originY) * 0.35,
                Math.abs(targetPlayer.getCenterX() - originX) < 1.0 ? 1.0 : (targetPlayer.getCenterX() - originX))
                : 0.0;

        int count = secondStaggeredWave
                ? CourseBoss.WIDE_BARRAGE_SECONDARY_PROJECTILE_COUNT
                : CourseBoss.WIDE_BARRAGE_PRIMARY_PROJECTILE_COUNT;
        double halfSpreadDeg = secondStaggeredWave ? 42.0 : 48.0;
        double bulletSpeed = secondStaggeredWave ? 420.0 : 390.0;
        Color orbColor = secondStaggeredWave ? BARRAGE_SECONDARY_COLOR : BARRAGE_PRIMARY_COLOR;
        double stepDeg = (2.0 * halfSpreadDeg) / (count - 1);

        for (int i = 0; i < count; i++) {
            double angle = baseAngle + Math.toRadians(-halfSpreadDeg + i * stepDeg);
            Projectile wideShot = new Projectile(
                    originX - 9.0, originY - 9.0, 18.0, 18.0,
                    Math.cos(angle) * bulletSpeed, Math.sin(angle) * bulletSpeed,
                    boss.getDamage() * 0.90, true, 5.5, orbColor
            ).withStunDuration(0.0);
            boss.spawnProjectile(wideShot);
        }
    }

    @Override
    public boolean updateActiveAction(CourseBoss boss, Player target, double deltaTime) {
        if (teleportBarrageTimer <= 0 || deltaTime <= 0) {
            return false;
        }
        teleportBarrageTimer = Math.max(0.0, teleportBarrageTimer - deltaTime);
        boss.setVx(0.0);
        if (pendingSecondaryBarrageVolley && teleportBarrageTimer <= CourseBoss.TELEPORT_BARRAGE_CHANNEL_DURATION * 0.52) {
            pendingSecondaryBarrageVolley = false;
            boss.triggerAttackAnimation();
            fireWideVolley(boss, target, true);
        }
        return teleportBarrageTimer > 0;
    }

    @Override
    public boolean isActionActive() {
        return teleportBarrageTimer > 0;
    }

    @Override
    public boolean shouldHaltGuardSummoning(CourseBoss boss) {
        return GameSettings.isHighDifficulty() && boss.getHealthPercentage() < CourseBoss.STOP_GUARD_SUMMON_HP_THRESHOLD;
    }

    @Override
    public int getTriggerCount() {
        return teleportCount;
    }

    @Override
    public String getActiveStatusText() {
        return "DỊCH CHUYỂN XA + ĐÁNH XA DIỆN RỘNG!";
    }

    @Override
    public void renderOverlay(CourseBoss boss, GraphicsContext gc) {
        if (!isActionActive() || gc == null) {
            return;
        }
        gc.setFill(TELEPORT_AURA_FILL);
        gc.fillOval(boss.getX() - 28, boss.getY() - 20, boss.getWidth() + 56, boss.getHeight() + 36);
        gc.setStroke(TELEPORT_AURA_STROKE);
        gc.setLineWidth(3.5);
        gc.strokeOval(boss.getX() - 28, boss.getY() - 20, boss.getWidth() + 56, boss.getHeight() + 36);
    }
}
