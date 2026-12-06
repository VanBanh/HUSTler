package org.example.hustler.entity.enemy.boss;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.hustler.combat.IntegralRainHazard;
import org.example.hustler.core.GameSettings;
import org.example.hustler.entity.Player;
import org.example.hustler.entity.enemy.CourseBoss;
import org.example.hustler.world.Platform;

import java.util.Comparator;
import java.util.List;

/**
 * Hành động Pha Độ Khó Cao Màn 2 (Giải Tích 1):
 * Boss dịch chuyển thẳng lên <b>bục cao nhất</b> trong phòng và kích hoạt <b>Mưa Tích Phân ({@link IntegralRainHazard})</b>
 * rơi từ trên xuống. Các bục nhảy sẽ chắn đòn này, buộc người chơi chui xuống dưới bục để né.
 */
public class IntegralRainThresholdAction implements PhaseThresholdAction {

    public static final double BASE_RAIN_TELEGRAPH_SECONDS = 0.85;
    public static final double RAIN_ACTIVE_DURATION_SECONDS = 2.60;
    public static final double BOSS_PERCH_DURATION_SECONDS = 1.45;

    private static final Color PERCH_AURA = Color.rgb(64, 196, 255, 0.24);
    private static final Color PERCH_STROKE = Color.web("#40C4FF");
    private static final Font WARN_FONT = Font.font("SansSerif", FontWeight.EXTRA_BOLD, 14);

    private boolean hardTriggered = false;
    private boolean nightmare1Triggered = false;
    private boolean nightmare2Triggered = false;
    private int triggerCount = 0;
    private double perchChannelTimer = 0.0;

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
                teleportToHighestPlatformAndCastRain(boss);
            }
        } else if (diff == GameSettings.Difficulty.NIGHTMARE) {
            if (!nightmare1Triggered && hpRatio <= CourseBoss.NIGHTMARE_FIRST_TELEPORT_HP_THRESHOLD + 1e-9) {
                nightmare1Triggered = true;
                teleportToHighestPlatformAndCastRain(boss);
            } else if (nightmare1Triggered && !nightmare2Triggered
                    && hpRatio <= CourseBoss.NIGHTMARE_SECOND_TELEPORT_HP_THRESHOLD + 1e-9) {
                nightmare2Triggered = true;
                teleportToHighestPlatformAndCastRain(boss);
            }
        }
    }

    private void teleportToHighestPlatformAndCastRain(CourseBoss boss) {
        List<Platform> platforms = boss.getKnownPlatforms();
        Platform highest = (platforms != null && !platforms.isEmpty())
                ? platforms.stream().min(Comparator.comparingDouble(Platform::getY)).orElse(null)
                : null;

        if (highest != null) {
            double targetX = highest.getX() + (highest.getWidth() - boss.getWidth()) * 0.5;
            double targetY = highest.getY() - boss.getHeight();
            boss.teleportToPosition(targetX, targetY, true);
        } else {
            double fallbackPerchY = Math.max(140.0, boss.getLastGroundY() - 320.0);
            boss.teleportToPosition((boss.getRoomWidth() - boss.getWidth()) * 0.5, fallbackPerchY - boss.getHeight(), true);
        }

        IntegralRainHazard rain = new IntegralRainHazard(
                boss.getRoomWidth(),
                boss.getLastGroundY(),
                BASE_RAIN_TELEGRAPH_SECONDS,
                RAIN_ACTIVE_DURATION_SECONDS,
                boss.getDamage() * 1.45
        );
        boss.spawnHazard(rain);

        triggerCount++;
        perchChannelTimer = BOSS_PERCH_DURATION_SECONDS;
        boss.triggerAttackAnimation();
    }

    @Override
    public boolean updateActiveAction(CourseBoss boss, Player target, double deltaTime) {
        if (perchChannelTimer <= 0 || deltaTime <= 0) {
            return false;
        }
        perchChannelTimer = Math.max(0.0, perchChannelTimer - deltaTime);
        boss.setVx(0.0);
        boss.setVy(0.0);
        return perchChannelTimer > 0;
    }

    @Override
    public boolean isActionActive() {
        return perchChannelTimer > 0;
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
        return "ĐỈNH BỤC CAO — TRIỆU HỒI MƯA TÍCH PHÂN (NẤP DƯỚI BỤC)!";
    }

    @Override
    public void renderOverlay(CourseBoss boss, GraphicsContext gc) {
        if (!isActionActive() || gc == null) {
            return;
        }
        gc.setFill(PERCH_AURA);
        gc.fillOval(boss.getX() - 26, boss.getY() - 18, boss.getWidth() + 52, boss.getHeight() + 34);
        gc.setStroke(PERCH_STROKE);
        gc.setLineWidth(3.0);
        gc.strokeOval(boss.getX() - 26, boss.getY() - 18, boss.getWidth() + 52, boss.getHeight() + 34);

        gc.setFill(PERCH_STROKE);
        gc.setFont(WARN_FONT);
        gc.fillText("∫ MƯA TÍCH PHÂN!", boss.getCenterX() - 62, boss.getY() - 24);
    }
}
