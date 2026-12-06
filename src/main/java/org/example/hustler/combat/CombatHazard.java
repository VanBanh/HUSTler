package org.example.hustler.combat;

import org.example.hustler.core.GameSettings;
import org.example.hustler.entity.Entity;
import org.example.hustler.entity.Player;
import org.example.hustler.world.Platform;

import java.util.List;

/**
 * Lớp cơ sở trừu tượng cho các hiệu ứng kỹ năng / mối nguy hiểm trên bản đồ có trạng thái Cảnh Báo (Telegraph)
 * trước khi phát tác sát thương (tia laser quét bục, mưa tích phân, sóng xung kích...).
 */
public abstract class CombatHazard extends Entity {

    protected final double telegraphDuration;
    protected final double activeDuration;
    protected double elapsed = 0.0;

    protected CombatHazard(double x, double y, double width, double height,
                           double baseTelegraphSeconds, double activeDurationSeconds) {
        super(x, y, width, height);
        double scaledTelegraph = Math.max(0.08, baseTelegraphSeconds * GameSettings.getTelegraphDurationMultiplier());
        this.telegraphDuration = baseTelegraphSeconds <= 0 ? 0.0 : scaledTelegraph;
        this.activeDuration = Math.max(0.10, activeDurationSeconds);
    }

    @Override
    public void update(double deltaTime) {
        update(deltaTime, List.of(), 620.0, 1280.0, null);
    }

    public void update(double deltaTime, List<Platform> platforms, double groundY, double roomWidth, Player player) {
        if (!active || deltaTime <= 0) {
            return;
        }
        elapsed += deltaTime;
        if (elapsed >= telegraphDuration + activeDuration) {
            active = false;
            return;
        }
        if (!isTelegraphing()) {
            onActiveUpdate(deltaTime, platforms, groundY, roomWidth, player);
        } else {
            onTelegraphUpdate(deltaTime, platforms, groundY, roomWidth, player);
        }
    }

    protected void onTelegraphUpdate(double deltaTime, List<Platform> platforms,
                                     double groundY, double roomWidth, Player player) {
    }

    protected abstract void onActiveUpdate(double deltaTime, List<Platform> platforms,
                                           double groundY, double roomWidth, Player player);

    public boolean isTelegraphing() {
        return active && elapsed < telegraphDuration;
    }

    public double getTelegraphDuration() {
        return telegraphDuration;
    }

    public double getTelegraphRemaining() {
        return Math.max(0.0, telegraphDuration - elapsed);
    }

    public double getActiveDuration() {
        return activeDuration;
    }

    public double getElapsed() {
        return elapsed;
    }

    public abstract String getWarningLabel();
}
