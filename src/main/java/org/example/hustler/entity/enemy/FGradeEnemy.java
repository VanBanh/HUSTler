package org.example.hustler.entity.enemy;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.hustler.entity.enemy.ai.ZigZagDiveStrategy;

import java.io.InputStream;

/**
 * Quái "Điểm F" ({@code FGradeEnemy}):
 * <ul>
 *   <li>Sử dụng {@link ZigZagDiveStrategy}: Bay lượn theo quỹ đạo hình sin/zig-zag trên không,
 *       khi phát hiện Player trong tầm thì khóa mục tiêu và lao xuống bổ nhào (dive attack),
 *       sau đó bay vọt lên lại.</li>
 *   <li>Có hình dạng quái dơi bài thi Điểm F màu đỏ rực với đôi cánh vỗ liên tục và lao bổ nhào.</li>
 * </ul>
 */
public class FGradeEnemy extends Enemy {

    public static final double DEFAULT_WIDTH = 48.0;
    public static final double DEFAULT_HEIGHT = 48.0;
    public static final double DEFAULT_MAX_HEALTH = 80.0;
    public static final double DEFAULT_DAMAGE = 16.0;
    public static final double DEFAULT_SPEED = 175.0;

    private static final Color HP_BAR_COLOR = Color.web("#FF1744");
    private static final Color DIVE_HIGHLIGHT = Color.web("#FFEA00");
    private static final Color WING_NORMAL = Color.web("#FF5252");
    private static final Color BODY_FILL = Color.web("#D50000");
    private static final Color BODY_STROKE = Color.web("#FF8A80");
    private static final Font GRADE_FONT = Font.font("SansSerif", FontWeight.EXTRA_BOLD, 22);

    private Image sprite;
    private Image diveSprite;

    public FGradeEnemy(double x, double y) {
        this(x, y, DEFAULT_MAX_HEALTH, DEFAULT_DAMAGE, DEFAULT_SPEED);
    }

    public FGradeEnemy(double x, double y, double maxHealth, double damage, double speed) {
        super("Điểm F", x, y, DEFAULT_WIDTH, DEFAULT_HEIGHT,
                maxHealth, damage, speed, new ZigZagDiveStrategy());
        loadSpriteIfPresent();
    }

    private void loadSpriteIfPresent() {
        this.sprite = loadImageFirstAvailable(getClass(),
                "/images/enemies/enemy_f_grade_fly.png",
                "/images/enemies/f_grade.png");
        this.diveSprite = loadImageFirstAvailable(getClass(),
                "/images/enemies/enemy_f_grade_dive.png");
    }

    @Override
    public void render(GraphicsContext gc) {
        if (!active || isDead() || gc == null) {
            return;
        }

        renderHealthBar(gc, HP_BAR_COLOR);

        boolean diving = (strategy instanceof ZigZagDiveStrategy zigZag)
                && zigZag.getState() == ZigZagDiveStrategy.State.LOCK_AND_DIVE;

        Image activeSprite = ((diving || isAttackAnimating()) && diveSprite != null && !diveSprite.isError())
                ? diveSprite : sprite;
        if (activeSprite != null && !activeSprite.isError()) {
            drawAnimatedSprite(gc, activeSprite, vx < 0);
            renderCrowdControlEffects(gc);
            return;
        }

        double cx = getCenterX();
        double cy = getCenterY();
        double wingFlap = isStunned() ? 0.0 : Math.sin(animTimer * 2.2) * 14.0;

        // Vẽ đôi cánh quái Điểm F vỗ trên không
        gc.setStroke(diving ? DIVE_HIGHLIGHT : WING_NORMAL);
        gc.setLineWidth(4.0);
        gc.strokeLine(cx - 10, cy, x - 14, cy - wingFlap);
        gc.strokeLine(x - 14, cy - wingFlap, cx - 18, cy + 10);
        gc.strokeLine(cx + 10, cy, x + width + 14, cy - wingFlap);
        gc.strokeLine(x + width + 14, cy - wingFlap, cx + 18, cy + 10);

        if (diving || isAttackAnimating()) {
            gc.setFill(DIVE_HIGHLIGHT);
            double[] sx = {cx - 12, cx + 12, cx};
            double[] sy = {y + height - 4, y + height - 4, y + height + 16};
            gc.fillPolygon(sx, sy, 3);
        }

        // Thân quái hình khiên tròn góc đỏ thẫm
        gc.setFill(BODY_FILL);
        gc.fillOval(x + 4, y + 4, width - 8, height - 8);
        gc.setStroke(diving ? DIVE_HIGHLIGHT : BODY_STROKE);
        gc.setLineWidth(2.5);
        gc.strokeOval(x + 4, y + 4, width - 8, height - 8);

        // Chữ F nổi bật ở giữa
        gc.setFill(Color.WHITE);
        gc.setFont(GRADE_FONT);
        gc.fillText("F", cx - 7, cy + 8);
    }
}
