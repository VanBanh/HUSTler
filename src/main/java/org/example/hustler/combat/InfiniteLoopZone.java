package org.example.hustler.combat;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.hustler.entity.Entity;
import org.example.hustler.entity.Player;

/**
 * Vùng tròn khống chế làm chậm diện rộng ("Vòng lặp làm chậm" / "Trường trọng lực tích phân") của Boss môn học.
 * <p>
 * Vòng tròn đã được mở rộng gấp đôi bán kính và chuyển từ ngắt di chuyển (Root) sang <b>chỉ làm chậm (Slow)</b>
 * tốc độ di chuyển của người chơi khi đứng bên trong.
 */
public class InfiniteLoopZone extends Entity {

    private static final Color ZONE_FILL = Color.rgb(0, 229, 255, 0.14);
    private static final Color ZONE_OUTER_STROKE = Color.web("#00E5FF");
    private static final Color ZONE_INNER_STROKE = Color.rgb(128, 248, 255, 0.45);
    private static final Color ZONE_TEXT_COLOR = Color.web("#80F8FF");
    private static final Font ZONE_FONT = Font.font("Monospaced", FontWeight.BOLD, 15);

    private final double radius;
    private final double duration;
    private double elapsedTime = 0.0;
    private final double slowFactor;
    private final double rootDuration;
    private final double tickDamage;
    private String labelText = "while(true)";

    public InfiniteLoopZone(double centerX, double centerY, double radius,
                            double duration, double slowFactor, double tickDamage) {
        this(centerX, centerY, radius, duration, slowFactor, 0.0, tickDamage);
    }

    public InfiniteLoopZone(double centerX, double centerY, double radius,
                            double duration, double slowFactor, double rootDuration, double tickDamage) {
        super(centerX - radius, centerY - radius, radius * 2.0, radius * 2.0);
        this.radius = radius;
        this.duration = duration;
        this.slowFactor = slowFactor;
        // Giữ 0.0 để đảm bảo vùng khống chế chỉ làm chậm chứ không bao giờ trói chân ngắt di chuyển
        this.rootDuration = rootDuration <= 0.0 ? 0.0 : 0.0;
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
        if (!isAlive() || player == null || !player.isAlive()) {
            return false;
        }
        double dist = distanceTo(player);
        if (dist <= radius + Math.max(player.getWidth(), player.getHeight()) * 0.35) {
            // Chỉ làm chậm người chơi, KHÔNG trói chân / ngắt di chuyển (chuẩn Combatable: duration, slowFactor)
            player.applySlow(0.55, slowFactor);
            if (tickDamage > 0 && deltaTime > 0) {
                player.takeDamage(tickDamage * deltaTime, 0.0, 0.0);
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
        gc.setFill(ZONE_FILL);
        gc.fillOval(x, y, width, height);

        gc.setStroke(ZONE_OUTER_STROKE);
        gc.setLineWidth(2.8);
        gc.strokeOval(x, y, width, height);

        // Vòng gợn sóng bên trong giúp nhận diện rõ vùng làm chậm diện rộng
        double innerRatio = 0.55 + 0.15 * Math.sin(elapsedTime * 5.0);
        double innerDiameter = width * innerRatio;
        double innerOffset = (width - innerDiameter) * 0.5;
        gc.setStroke(ZONE_INNER_STROKE);
        gc.setLineWidth(1.5);
        gc.strokeOval(x + innerOffset, y + innerOffset, innerDiameter, innerDiameter);

        gc.setFill(ZONE_TEXT_COLOR);
        gc.setFont(ZONE_FONT);
        double approxWidth = labelText.length() * 8.5;
        gc.fillText(labelText, getCenterX() - approxWidth * 0.5, getCenterY() + 5);
    }
}
