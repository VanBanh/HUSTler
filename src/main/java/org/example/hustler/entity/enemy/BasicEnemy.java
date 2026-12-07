package org.example.hustler.entity.enemy;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.hustler.entity.enemy.ai.ChaseStrategy;
import org.example.hustler.entity.enemy.ai.EnemyAIStrategy;

/**
 * Lớp quái vật cơ bản đi bộ trên mặt đất (ví dụ: Quái Deadline, Quái Thường...).
 * Có trọng lực, bước đi trên mặt đất / bục địa hình và vung tay tung đòn cận chiến.
 */
public class BasicEnemy extends PlatformEnemy {

    public static final double GRAVITY = 1050.0;
    public static final double JUMP_VELOCITY = -640.0;
    public static final double MAX_LOW_PLATFORM_STEP_HEIGHT = 205.0;
    public static final double MAX_LOW_PLATFORM_HORIZONTAL_GAP = 85.0;

    private static final Color DEFAULT_COLOR = Color.web("#7C4DFF");
    private static final Color LEG_COLOR = Color.web("#37474F");
    private static final Font BADGE_FONT = Font.font("SansSerif", FontWeight.BOLD, 12);

    private final Color color;
    private final Color armColor;
    private final String badgeText;

    public BasicEnemy(double x, double y) {
        this("Quái Thường", x, y, 42, 52, 65.0, 12.0, 145.0, DEFAULT_COLOR, "E");
    }

    public BasicEnemy(String name, double x, double y, double width, double height,
                      double maxHealth, double damage, double speed, Color color, String badgeText) {
        this(name, x, y, width, height, maxHealth, damage, speed, new ChaseStrategy(), color, badgeText);
    }

    public BasicEnemy(String name, double x, double y, double width, double height,
                      double maxHealth, double damage, double speed, EnemyAIStrategy strategy,
                      Color color, String badgeText) {
        super(name, x, y, width, height, maxHealth, damage, speed, strategy,
                GRAVITY, JUMP_VELOCITY, 1.80,
                MAX_LOW_PLATFORM_STEP_HEIGHT, MAX_LOW_PLATFORM_HORIZONTAL_GAP,
                45.0, 140.0,
                5.0, 16.0,
                0.28, 0.55, 80.0,
                false);
        this.color = color != null ? color : DEFAULT_COLOR;
        this.armColor = this.color.brighter();
        this.badgeText = badgeText != null ? badgeText : "E";
    }

    @Override
    public void render(GraphicsContext gc) {
        if (!active || isDead() || gc == null) {
            return;
        }
        renderHealthBar(gc, color);

        double cx = getCenterX();
        double stride = isStunned() ? 0.0 : Math.sin(animTimer) * 7.0;
        double slashExtend = isAttackAnimating() ? 14.0 : 0.0;

        // Hai chân bước đi
        gc.setStroke(LEG_COLOR);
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
        gc.setStroke(armColor);
        gc.setLineWidth(4.5);
        gc.strokeLine(cx, y + 22, cx + facingDirection * (width * 0.55 + slashExtend), y + 20 - stride * 0.3);

        gc.setFill(Color.WHITE);
        gc.setFont(BADGE_FONT);
        gc.fillText(badgeText, cx - 8, y + 26);
    }
}
