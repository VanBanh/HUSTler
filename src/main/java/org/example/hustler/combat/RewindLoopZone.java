package org.example.hustler.combat;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcType;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.hustler.entity.Player;

/**
 * Chiêu hỗ trợ Màn 3 (CTDL &amp; GT): <b>Vòng Lặp Vô Hạn ({@code RewindLoopZone})</b>.
 * <p>
 * Nếu người chơi đứng liên tục bên trong vùng {@code while(true)} quá {@link #REWIND_THRESHOLD_SECONDS} (2.0 giây),
 * người chơi sẽ bị giật ngược (rewind) về vị trí lúc mới bước vào vùng kèm choáng ngắn ({@code 0.25s}).
 */
public class RewindLoopZone extends InfiniteLoopZone {

    public static final double REWIND_THRESHOLD_SECONDS = 2.0;
    public static final double REWIND_MICRO_STUN_SECONDS = 0.25;

    private static final Color LOOP_FILL = Color.rgb(255, 171, 0, 0.14);
    private static final Color LOOP_STROKE = Color.web("#FFAB00");
    private static final Color PROGRESS_ARC_COLOR = Color.web("#FF1744");
    private static final Color LOOP_TEXT_COLOR = Color.web("#FFE57F");
    private static final Font LOOP_FONT = Font.font("Monospaced", FontWeight.BOLD, 14);

    private final double tickDamage;
    private boolean trackingPlayerInside = false;
    private double stayTimer = 0.0;
    private double savedPlayerX = Double.NaN;
    private double savedPlayerY = Double.NaN;
    private int rewindTriggerCount = 0;
    private String loopLabel = "while(true)";

    public RewindLoopZone(double centerX, double centerY, double radius,
                          double duration, double tickDamage) {
        super(centerX, centerY, radius, duration, 0.78, 0.0, tickDamage);
        this.tickDamage = Math.max(0.0, tickDamage);
        withLabel(loopLabel);
    }

    @Override
    public RewindLoopZone withLabel(String labelText) {
        super.withLabel(labelText);
        if (labelText != null && !labelText.isBlank()) {
            this.loopLabel = labelText;
        }
        return this;
    }

    @Override
    public boolean applyEffectIfInside(Player player, double deltaTime) {
        if (!isAlive() || player == null || !player.isAlive()) {
            resetTracking();
            return false;
        }

        double dist = distanceTo(player);
        boolean inside = dist <= getRadius() + Math.max(player.getWidth(), player.getHeight()) * 0.35;
        if (!inside) {
            resetTracking();
            return false;
        }

        if (!trackingPlayerInside) {
            trackingPlayerInside = true;
            stayTimer = 0.0;
            savedPlayerX = player.getX();
            savedPlayerY = player.getY();
        }

        player.applySlow(0.25, 0.78);
        if (deltaTime > 0) {
            if (tickDamage > 0) {
                player.takeDamage(tickDamage * deltaTime, 0.0, 0.0);
            }
            stayTimer += deltaTime;
            if (stayTimer >= REWIND_THRESHOLD_SECONDS) {
                if (!Double.isNaN(savedPlayerX) && !Double.isNaN(savedPlayerY)) {
                    player.setX(savedPlayerX);
                    player.setY(savedPlayerY);
                }
                player.setVy(0.0);
                player.applyStun(REWIND_MICRO_STUN_SECONDS);
                rewindTriggerCount++;
                // Ghi lại mốc mới nếu người chơi vẫn đứng trong vòng
                savedPlayerX = player.getX();
                savedPlayerY = player.getY();
                stayTimer = 0.0;
            }
        }
        return true;
    }

    private void resetTracking() {
        trackingPlayerInside = false;
        stayTimer = 0.0;
    }

    public double getStayTimer() {
        return stayTimer;
    }

    public int getRewindTriggerCount() {
        return rewindTriggerCount;
    }

    @Override
    public void render(GraphicsContext gc) {
        if (!isActive() || gc == null) {
            return;
        }
        gc.setFill(LOOP_FILL);
        gc.fillOval(x, y, width, height);

        gc.setStroke(LOOP_STROKE);
        gc.setLineWidth(2.8);
        gc.strokeOval(x, y, width, height);

        if (trackingPlayerInside && stayTimer > 0) {
            double progress = Math.clamp(stayTimer / REWIND_THRESHOLD_SECONDS, 0.0, 1.0);
            gc.setStroke(PROGRESS_ARC_COLOR);
            gc.setLineWidth(5.0);
            gc.strokeArc(x + 8, y + 8, width - 16, height - 16, 90.0, -360.0 * progress, ArcType.OPEN);
        }

        gc.setFill(LOOP_TEXT_COLOR);
        gc.setFont(LOOP_FONT);
        String display = trackingPlayerInside
                ? String.format("%s [%.1f/2.0s ⟲]", loopLabel, stayTimer)
                : loopLabel + " [2s -> REWIND]";
        gc.fillText(display, getCenterX() - display.length() * 4.2, getCenterY() + 5);
    }
}
