package org.example.hustler.combat;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.hustler.entity.Player;

/**
 * Chiêu hỗ trợ Màn 2 (Giải Tích 1): <b>Vùng Tiệm Cận ({@code AsymptoteZone})</b>.
 * <p>
 * Thay vì làm chậm thông thường, vùng này tạo lực hút kéo liên tục người chơi về phía tâm tiệm cận {@code x -> x0}.
 */
public class AsymptoteZone extends InfiniteLoopZone {

    private static final Color PULL_FILL = Color.rgb(179, 136, 255, 0.16);
    private static final Color PULL_OUTER = Color.web("#B388FF");
    private static final Color PULL_RING = Color.rgb(234, 128, 252, 0.55);
    private static final Color PULL_TEXT = Color.web("#EA80FC");
    private static final Font PULL_FONT = Font.font("Monospaced", FontWeight.BOLD, 14);

    private final double pullStrengthPxPerSec;
    private final double tickDamage;
    private String asymptoteLabel = "lim x->x0 [HÚT]";

    public AsymptoteZone(double centerX, double centerY, double radius,
                         double duration, double pullStrengthPxPerSec, double tickDamage) {
        super(centerX, centerY, radius, duration, 1.0, 0.0, tickDamage);
        this.pullStrengthPxPerSec = Math.max(60.0, pullStrengthPxPerSec);
        this.tickDamage = Math.max(0.0, tickDamage);
        withLabel(asymptoteLabel);
    }

    @Override
    public AsymptoteZone withLabel(String labelText) {
        super.withLabel(labelText);
        if (labelText != null && !labelText.isBlank()) {
            this.asymptoteLabel = labelText;
        }
        return this;
    }

    @Override
    public boolean applyEffectIfInside(Player player, double deltaTime) {
        if (!isAlive() || player == null || !player.isAlive()) {
            return false;
        }
        double dist = distanceTo(player);
        if (dist <= getRadius() + Math.max(player.getWidth(), player.getHeight()) * 0.35) {
            if (deltaTime > 0) {
                double dx = getCenterX() - player.getCenterX();
                if (Math.abs(dx) > 4.0) {
                    double proximityBoost = 1.0 + 0.45 * (1.0 - Math.clamp(Math.abs(dx) / getRadius(), 0.0, 1.0));
                    double pullStep = Math.min(Math.abs(dx), pullStrengthPxPerSec * proximityBoost * deltaTime);
                    player.setX(player.getX() + Math.signum(dx) * pullStep);
                }
                if (tickDamage > 0) {
                    player.takeDamage(tickDamage * deltaTime, 0.0, 0.0);
                }
            }
            return true;
        }
        return false;
    }

    public double getPullStrengthPxPerSec() {
        return pullStrengthPxPerSec;
    }

    @Override
    public void render(GraphicsContext gc) {
        if (!isActive() || gc == null) {
            return;
        }
        gc.setFill(PULL_FILL);
        gc.fillOval(x, y, width, height);

        gc.setStroke(PULL_OUTER);
        gc.setLineWidth(2.8);
        gc.strokeOval(x, y, width, height);

        // Vòng xoáy thu nhỏ dần vào tâm thể hiện lực hút Tiệm Cận
        double inwardPhase = 1.0 - ((getElapsedTime() * 1.4) % 1.0);
        double ringDiameter = Math.max(18.0, width * inwardPhase);
        double offset = (width - ringDiameter) * 0.5;
        gc.setStroke(PULL_RING);
        gc.setLineWidth(2.0);
        gc.strokeOval(x + offset, y + offset, ringDiameter, ringDiameter);

        // Đường trục tiệm cận đứng x = x0
        gc.setLineDashes(6.0, 6.0);
        gc.strokeLine(getCenterX(), y + 10, getCenterX(), y + height - 10);
        gc.setLineDashes(null);

        gc.setFill(PULL_TEXT);
        gc.setFont(PULL_FONT);
        gc.fillText(asymptoteLabel, getCenterX() - asymptoteLabel.length() * 4.2, getCenterY() - 10);
    }
}
