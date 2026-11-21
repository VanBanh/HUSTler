package org.example.hustler.entity.enemy;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.hustler.entity.enemy.ai.ChaseStrategy;
import org.example.hustler.entity.enemy.ai.EnemyAIStrategy;

/**
 * Lớp quái vật cơ bản đi bộ trên mặt đất (ví dụ: Quái Deadline, Quái Thường...).
 * Có hình dạng nhân vật quái cụ thể với hai chân bước đi và tay vung đòn cận chiến.
 */
public class BasicEnemy extends Enemy {

    private final Color color;
    private final String badgeText;

    public BasicEnemy(double x, double y) {
        this("Quái Thường", x, y, 42, 52, 65.0, 12.0, 145.0, Color.web("#7C4DFF"), "E");
    }

    public BasicEnemy(String name, double x, double y, double width, double height,
                      double maxHealth, double damage, double speed, Color color, String badgeText) {
        this(name, x, y, width, height, maxHealth, damage, speed, new ChaseStrategy(), color, badgeText);
    }

    public BasicEnemy(String name, double x, double y, double width, double height,
                      double maxHealth, double damage, double speed, EnemyAIStrategy strategy,
                      Color color, String badgeText) {
        super(name, x, y, width, height, maxHealth, damage, speed, strategy);
        this.color = color != null ? color : Color.web("#7C4DFF");
        this.badgeText = badgeText != null ? badgeText : "E";
    }

    @Override
    public void render(GraphicsContext gc) {
        if (!active || isDead() || gc == null) {
            return;
        }
        renderHealthBar(gc, color);

        double cx = getCenterX();
        double stride = Math.sin(animTimer) * 7.0;
        double slashExtend = isAttackAnimating() ? 14.0 : 0.0;

        // Hai chân bước đi
        gc.setStroke(Color.web("#37474F"));
        gc.setLineWidth(5.0);
        gc.strokeLine(cx - 6, y + height - 14, cx - 8 + stride, y + height);
        gc.strokeLine(cx + 6, y + height - 14, cx + 8 - stride, y + height);

        // Thân quái
        gc.setFill(color);
        gc.fillRoundRect(x + 4, y + 6, width - 8, height - 18, 10, 10);
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(1.5);
        gc.strokeRoundRect(x + 4, y + 6, width - 8, height - 18, 10, 10);

        // Cánh tay tung đòn
        gc.setStroke(color.brighter());
        gc.setLineWidth(4.5);
        gc.strokeLine(cx, y + 22, cx + facingDirection * (width * 0.55 + slashExtend), y + 20 - stride * 0.3);

        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 12));
        gc.fillText(badgeText, cx - 8, y + 26);
    }
}
