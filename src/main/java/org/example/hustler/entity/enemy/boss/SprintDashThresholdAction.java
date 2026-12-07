package org.example.hustler.entity.enemy.boss;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.hustler.combat.ShockwaveHazard;
import org.example.hustler.core.GameSettings;
import org.example.hustler.entity.Player;
import org.example.hustler.entity.enemy.CourseBoss;

/**
 * Hành động Pha Độ Khó Cao Màn 4 (Trùm Cuối — Đồ Án / Tốt Nghiệp):
 * Khi máu dưới {@code 30%} (<b>Pha Nước Rút</b>), Boss <b>KHÔNG dịch chuyển ra xa</b> nữa mà chuyển sang
 * lướt cận chiến liên hoàn (3 nhịp Dash tốc độ cao) kèm sóng xung kích mặt đất ({@link ShockwaveHazard}).
 */
public class SprintDashThresholdAction implements PhaseThresholdAction {

    public static final double SPRINT_HP_THRESHOLD = CourseBoss.PHASE_3_THRESHOLD; // 0.30 (30% HP)
    public static final int DASHES_PER_COMBO = 3;
    public static final double BASE_DASH_TELEGRAPH_SECONDS = 0.42;
    public static final double DASH_ACTIVE_SECONDS = 0.24;
    public static final double DASH_SPEED = 740.0;
    public static final double COMBO_COOLDOWN_SECONDS = 2.80;

    private enum DashSubState {
        IDLE_READY,
        TELEGRAPHING,
        DASHING
    }

    private static final Color DASH_LINE_COLOR = Color.web("#FF1744");
    private static final Color DASH_AURA_COLOR = Color.rgb(255, 23, 68, 0.26);
    private static final Font DASH_FONT = Font.font("SansSerif", FontWeight.EXTRA_BOLD, 14);

    private boolean sprintPhaseEntered = false;
    private int triggerCount = 0;
    private int totalDashCount = 0;
    private int remainingDashesInCombo = 0;
    private DashSubState subState = DashSubState.IDLE_READY;
    private double stateTimer = 0.0;
    private double comboCooldownTimer = 0.0;
    private double dashDirection = -1.0;
    private boolean hitPlayerDuringCurrentDash = false;

    @Override
    public void checkAndTrigger(CourseBoss boss, Player target) {
        if (boss == null || boss.isDead() || !boss.isActive()) {
            return;
        }
        if (!GameSettings.isHighDifficulty() || boss.getHealthPercentage() >= SPRINT_HP_THRESHOLD) {
            return;
        }
        if (!sprintPhaseEntered) {
            sprintPhaseEntered = true;
            triggerCount++;
            startDashCombo(boss, target);
        }
    }

    private void startDashCombo(CourseBoss boss, Player target) {
        this.remainingDashesInCombo = DASHES_PER_COMBO;
        prepareNextSingleDash(boss, target);
    }

    private void prepareNextSingleDash(CourseBoss boss, Player target) {
        this.dashDirection = (target != null && target.getCenterX() >= boss.getCenterX()) ? 1.0 : -1.0;
        this.subState = DashSubState.TELEGRAPHING;
        this.stateTimer = Math.max(0.14, BASE_DASH_TELEGRAPH_SECONDS * GameSettings.getTelegraphDurationMultiplier());
        this.hitPlayerDuringCurrentDash = false;
        boss.setVx(0.0);
    }

    @Override
    public boolean updateActiveAction(CourseBoss boss, Player target, double deltaTime) {
        if (!sprintPhaseEntered || deltaTime <= 0 || !GameSettings.isHighDifficulty()) {
            return false;
        }

        if (subState == DashSubState.IDLE_READY) {
            comboCooldownTimer = Math.max(0.0, comboCooldownTimer - deltaTime);
            if (comboCooldownTimer <= 0 && target != null && !target.isDead()) {
                triggerCount++;
                startDashCombo(boss, target);
                return true;
            }
            return false;
        }

        if (subState == DashSubState.TELEGRAPHING) {
            boss.setVx(0.0);
            stateTimer -= deltaTime;
            if (stateTimer <= 0) {
                subState = DashSubState.DASHING;
                stateTimer = DASH_ACTIVE_SECONDS;
                totalDashCount++;
                boss.triggerMeleeSmashAnimation();
            }
            return true;
        }

        if (subState == DashSubState.DASHING) {
            double stepDt = Math.min(deltaTime, stateTimer);
            double moveX = dashDirection * DASH_SPEED * stepDt;
            double maxX = Math.max(60.0, boss.getRoomWidth() - 60.0 - boss.getWidth());
            boss.setVx(dashDirection * DASH_SPEED);
            boss.setX(Math.clamp(boss.getX() + moveX, 60.0, maxX));

            if (!hitPlayerDuringCurrentDash && target != null && !target.isDead() && boss.intersects(target)) {
                hitPlayerDuringCurrentDash = true;
                target.takeDamage(boss.getDamage() * 1.15);
                target.applyKnockback(dashDirection * 420.0, -140.0, 0.25);
            }

            stateTimer -= deltaTime;
            if (stateTimer <= 0) {
                // Kết thúc 1 nhịp lướt -> giải phóng Sóng Xung Kích mặt đất!
                ShockwaveHazard shockwave = new ShockwaveHazard(
                        boss.getCenterX(),
                        boss.getLastGroundY(),
                        0.22,
                        1.35,
                        460.0,
                        boss.getDamage() * 0.90
                );
                boss.spawnHazard(shockwave);

                remainingDashesInCombo--;
                if (remainingDashesInCombo > 0) {
                    prepareNextSingleDash(boss, target);
                } else {
                    subState = DashSubState.IDLE_READY;
                    comboCooldownTimer = COMBO_COOLDOWN_SECONDS * GameSettings.getBossCooldownMultiplier();
                }
            }
            return true;
        }

        return false;
    }

    @Override
    public boolean isActionActive() {
        return sprintPhaseEntered && subState != DashSubState.IDLE_READY;
    }

    @Override
    public boolean shouldHaltGuardSummoning(CourseBoss boss) {
        return GameSettings.isHighDifficulty() && boss.getHealthPercentage() < SPRINT_HP_THRESHOLD;
    }

    @Override
    public int getTriggerCount() {
        return triggerCount;
    }

    public int getTotalDashCount() {
        return totalDashCount;
    }

    public boolean isSprintPhaseEntered() {
        return sprintPhaseEntered;
    }

    @Override
    public String getActiveStatusText() {
        if (subState == DashSubState.TELEGRAPHING) {
            return String.format("⚠ PHA NƯỚC RÚT — SẮP LƯỚT CẬN CHIẾN (%.1fs)!", Math.max(0.0, stateTimer));
        }
        return "⚡ PHA NƯỚC RÚT — LƯỚT LIÊN HOÀN & SÓNG XUNG KÍCH!";
    }

    @Override
    public void renderOverlay(CourseBoss boss, GraphicsContext gc) {
        if (!isActionActive() || gc == null) {
            return;
        }
        double cx = boss.getCenterX();
        double cy = boss.getCenterY();

        if (subState == DashSubState.TELEGRAPHING) {
            double previewEndX = Math.clamp(cx + dashDirection * (DASH_SPEED * DASH_ACTIVE_SECONDS), 60.0, boss.getRoomWidth() - 60.0);
            gc.setStroke(DASH_LINE_COLOR);
            gc.setLineWidth(4.0);
            gc.setLineDashes(12.0, 8.0);
            gc.strokeLine(cx, cy, previewEndX, cy);
            gc.setLineDashes(null);

            gc.setFill(Color.web("#FFEA00"));
            gc.setFont(DASH_FONT);
            gc.fillText("⚠ LƯỚT CẬN CHIẾN!", Math.clamp(cx - 70, 40, 1680), boss.getY() - 26);
        } else if (subState == DashSubState.DASHING) {
            gc.setFill(DASH_AURA_COLOR);
            gc.fillRoundRect(boss.getX() - dashDirection * 48, boss.getY() + 12,
                    boss.getWidth() + 36, boss.getHeight() - 24, 18, 18);
        }
    }
}
