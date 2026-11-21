package org.example.hustler.combat;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.hustler.entity.Entity;
import org.example.hustler.entity.Player;

/**
 * Vùng hiệu ứng kỹ năng "Vòng lặp vô tận" / "Hố đen tích phân" / "Ma trận khóa chân" của các Boss môn học.
 * Khi Player đứng trong bán kính vùng này, sẽ bị khóa chân (Root) hoặc làm chậm mạnh (Slow).
 */
public class InfiniteLoopZone extends Entity {

    private final double radius;
    private double duration;
    private double elapsedTime = 0.0;
    private final double slowFactor;
    private final double rootDuration;
    private final double tickDamage;
    private boolean hasRootedPlayer = false;
    private String labelText = "while(true)";

    public InfiniteLoopZone(double centerX, double centerY, double radius,
                            double duration, double slowFactor, double rootDuration, double tickDamage) {
        super(centerX - radius, centerY - radius, radius * 2.0, radius * 2.0);
        this.radius = radius;
        this.duration = duration;
        this.slowFactor = slowFactor;
        this.rootDuration = rootDuration;
        this.tickDamage = tickDamage;
    }

    public InfiniteLoopZone withLabel(String labelText) {
        if (labelText != null && !labelText.isBlank()) {
            this.labelText = labelText;
        }
        return this;
    }

    @Override
    public void update(double deltaTime) {
        if (!active) {
            return;
        }
        elapsedTime += deltaTime;
        if (elapsedTime >= duration) {
            active = false;
        }
    }

    public boolean applyEffectIfInside(Player player, double deltaTime) {
        if (!active || player == null || player.isDead()) {
            return false;
        }
        double dist = distanceTo(player);
        if (dist <= radius + Math.max(player.getWidth(), player.getHeight()) * 0.35) {
            if (!hasRootedPlayer && rootDuration > 0) {
                player.applyRoot(rootDuration);
                hasRootedPlayer = true;
            }
            player.applySlow(slowFactor, 0.5);
            if (tickDamage > 0 && deltaTime > 0) {
                player.takeDamage(tickDamage * deltaTime);
            }
            return true;
        }
        return false;
    }

    public double getRadius() {
        return radius;
    }

    public double getDuration() {
        return duration;
    }

    public double getElapsedTime() {
        return elapsedTime;
    }

    public double getSlowFactor() {
        return slowFactor;
    }

    public double getRootDuration() {
        return rootDuration;
    }

    @Override
    public void render(GraphicsContext gc) {
        if (!active || gc == null) {
            return;
        }
        gc.setFill(Color.rgb(0, 229, 255, 0.18));
        gc.fillOval(x, y, width, height);

        gc.setStroke(Color.web("#00E5FF"));
        gc.setLineWidth(2.5);
        gc.strokeOval(x, y, width, height);

        gc.setFill(Color.web("#80F8FF"));
        gc.setFont(Font.font("Monospaced", FontWeight.BOLD, 14));
        gc.fillText(labelText, getCenterX() - 45, getCenterY() + 5);
    }
}
