package org.example.hustler.entity.enemy;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.hustler.entity.Player;

/**
 * Mục tiêu phá khiên ở Màn 4 (Trùm Cuối — Đồ Án / Tốt Nghiệp): <b>Mục Tiêu Bug ({@code BugTargetEnemy})</b>.
 * <p>
 * Xuất hiện trên các bục nhảy ({@link org.example.hustler.world.Platform}) mỗi khi Boss kích hoạt <i>Khiên Deadline</i>.
 * Không bắn đạn, truyền liên kết năng lượng cho khiên của Boss cho đến khi người chơi nhảy lên bục phá vỡ hết Bug.
 */
public class BugTargetEnemy extends Enemy {

    public static final double DEFAULT_WIDTH = 46.0;
    public static final double DEFAULT_HEIGHT = 44.0;
    public static final double DEFAULT_MAX_HEALTH = 68.0;

    private static final Color BUG_BODY = Color.web("#AD1457");
    private static final Color BUG_GLOW = Color.web("#FF4081");
    private static final Color LINK_COLOR = Color.rgb(255, 64, 129, 0.55);
    private static final Font BUG_FONT = Font.font("Monospaced", FontWeight.EXTRA_BOLD, 12);

    private final Enemy shieldedBoss;
    private final double baseAnchorY;
    private final Image sprite;

    public BugTargetEnemy(double x, double y) {
        this(x, y, null);
    }

    public BugTargetEnemy(double x, double y, Enemy shieldedBoss) {
        super("Bug Deadline", x, y, DEFAULT_WIDTH, DEFAULT_HEIGHT,
                DEFAULT_MAX_HEALTH, 10.0, 0.0, null);
        this.shieldedBoss = shieldedBoss;
        this.baseAnchorY = y;
        this.sprite = loadImageFirstAvailable(getClass(), "/images/enemies/enemy_bug_target.png");
    }

    @Override
    protected void onBeforeStrategyUpdate(double deltaTime, Player player) {
        this.vx = 0.0;
        this.vy = 0.0;
        // Giữ lơ lửng rất nhẹ ngay trên bề mặt bục nhảy
        this.y = baseAnchorY + Math.sin(animTimer * 1.8) * 3.0;
    }

    @Override
    public void render(GraphicsContext gc) {
        if (!active || isDead() || gc == null) {
            return;
        }

        double cx = getCenterX();
        double cy = getCenterY();

        if (shieldedBoss != null && shieldedBoss.isActive() && !shieldedBoss.isDead()) {
            gc.setStroke(LINK_COLOR);
            gc.setLineWidth(2.4);
            gc.setLineDashes(8.0, 6.0);
            gc.strokeLine(cx, cy, shieldedBoss.getCenterX(), shieldedBoss.getCenterY());
            gc.setLineDashes(null);
        }

        renderHealthBar(gc, BUG_GLOW);

        if (sprite != null && !sprite.isError()) {
            drawAnimatedSprite(gc, sprite, false);
            return;
        }

        // Chân bọ điện tử hai bên
        gc.setStroke(BUG_GLOW);
        gc.setLineWidth(2.5);
        for (int i = -1; i <= 1; i++) {
            double legY = cy + i * 8.0;
            gc.strokeLine(x - 6, legY - 3, x + 6, legY);
            gc.strokeLine(x + width - 6, legY, x + width + 6, legY - 3);
        }

        gc.setFill(BUG_BODY);
        gc.fillRoundRect(x + 4, y + 4, width - 8, height - 8, 12, 12);
        gc.setStroke(BUG_GLOW);
        gc.setLineWidth(2.2);
        gc.strokeRoundRect(x + 4, y + 4, width - 8, height - 8, 12, 12);

        gc.setFill(Color.WHITE);
        gc.setFont(BUG_FONT);
        gc.fillText("BUG!", cx - 15, cy + 4);
    }
}
