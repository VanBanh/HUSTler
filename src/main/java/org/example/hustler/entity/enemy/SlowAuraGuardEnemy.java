package org.example.hustler.entity.enemy;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.hustler.entity.Player;
import org.example.hustler.entity.enemy.ai.GuardPatrolStrategy;

/**
 * Lính Gác Màn 4 (Đồ Án / Tốt Nghiệp): <b>Lính Cận Chiến Hào Quang Làm Chậm ({@code SlowAuraGuardEnemy})</b>.
 * <ul>
 *   <li>Áp sát cận chiến và tỏa hào quang áp lực ({@link #SLOW_AURA_RADIUS}) làm chậm tốc độ di chuyển của người chơi.</li>
 *   <li>Đòn đánh cận chiến cũng gia hạn hiệu ứng làm chậm; TUYỆT ĐỐI KHÔNG bắn đạn tầm xa.</li>
 * </ul>
 */
public class SlowAuraGuardEnemy extends GuardMinionEnemy {

    public static final double SLOW_AURA_RADIUS = 115.0;
    public static final double AURA_SLOW_FACTOR = 0.56;

    private static final Color AURA_FILL = Color.rgb(0, 229, 255, 0.10);
    private static final Color AURA_STROKE = Color.rgb(0, 229, 255, 0.55);
    private static final Color ARMOR_COLOR = Color.web("#006064");
    private static final Color TRIM_COLOR = Color.web("#00E5FF");
    private static final Font BADGE_FONT = Font.font("SansSerif", FontWeight.BOLD, 8.5);

    public SlowAuraGuardEnemy(double x, double y) {
        this(x, y, null, 0.0, DEFAULT_GROUND_Y);
    }

    public SlowAuraGuardEnemy(double x, double y, Enemy summoner, double postOffsetX, double groundY) {
        super(x, y, summoner, postOffsetX, groundY);
        setName("Lính Hào Quang Chậm");
        setSpeed(92.0);
        if (strategy instanceof GuardPatrolStrategy) {
            // Giữ hành vi tuần tra + áp sát cận chiến không bắn đạn
        }
    }

    @Override
    protected void onAfterStrategyUpdate(double deltaTime, Player player) {
        super.onAfterStrategyUpdate(deltaTime, player);
        if (isDead() || !isAlive() || isStunned() || player == null || !player.isAlive()) {
            return;
        }
        if (distanceTo(player) <= SLOW_AURA_RADIUS) {
            player.applySlow(0.45, AURA_SLOW_FACTOR);
        }
    }

    /**
     * Vẽ vòng hào quang làm chậm quanh thân (dùng chung cho chế độ sprite TV4).
     */
    public void renderPreSpriteOverlay(GraphicsContext gc) {
        if (!active || isDead() || gc == null) {
            return;
        }
        double cx = getCenterX();
        double cy = getCenterY();
        gc.setFill(AURA_FILL);
        gc.fillOval(cx - SLOW_AURA_RADIUS, cy - SLOW_AURA_RADIUS * 0.55,
                SLOW_AURA_RADIUS * 2.0, SLOW_AURA_RADIUS * 1.1);
        gc.setStroke(AURA_STROKE);
        gc.setLineWidth(1.6);
        gc.strokeOval(cx - SLOW_AURA_RADIUS, cy - SLOW_AURA_RADIUS * 0.55,
                SLOW_AURA_RADIUS * 2.0, SLOW_AURA_RADIUS * 1.1);
    }

    @Override
    public void render(GraphicsContext gc) {
        if (!active || isDead() || gc == null) {
            return;
        }

        double cx = getCenterX();

        // Hào quang làm chậm quanh thân
        renderPreSpriteOverlay(gc);

        renderHealthBar(gc, TRIM_COLOR);

        double stride = isStunned() ? 0.0 : Math.sin(animTimer) * 4.5;
        gc.setStroke(Color.web("#263238"));
        gc.setLineWidth(4.5);
        gc.strokeLine(cx - 5, y + height - 11, cx - 7 + stride, y + height);
        gc.strokeLine(cx + 5, y + height - 11, cx + 7 - stride, y + height);

        gc.setFill(ARMOR_COLOR);
        gc.fillRoundRect(x + 3, y + 8, width - 6, height - 18, 8, 8);
        gc.setStroke(TRIM_COLOR);
        gc.setLineWidth(1.8);
        gc.strokeRoundRect(x + 3, y + 8, width - 6, height - 18, 8, 8);

        gc.setFill(Color.WHITE);
        gc.setFont(BADGE_FONT);
        gc.fillText("❄CHẬM", cx - 14, y + 24);
    }
}
