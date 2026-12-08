package org.example.hustler.entity.enemy;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.hustler.entity.enemy.ai.GuardPatrolStrategy;

/**
 * Đơn vị nhỏ "Lính Gác" ({@code GuardMinionEnemy}) xuất hiện trên mặt đất ngay từ màn khởi đầu
 * ({@code parabol_gate_year1}) và được Boss phụ (tối đa 3 con) / Boss chính (tối đa 5 con) triệu hồi.
 * <ul>
 *   <li>Tốc độ di chuyển ngang vừa phải ({@link #DEFAULT_SPEED}), nhịp nhảy êm và chậm rãi ({@link #GRAVITY}, {@link #JUMP_VELOCITY}).</li>
 *   <li>Chỉ bật nhảy lên các <b>bục thấp lân cận</b> ({@link #MAX_LOW_PLATFORM_STEP_HEIGHT}), tuyệt đối không nhảy trực tiếp
 *       từ mặt đất lên bục cao nhất.</li>
 *   <li>Sử dụng {@link GuardPatrolStrategy} để đi tuần cảnh giới và cản đường người chơi.</li>
 * </ul>
 */
public class GuardMinionEnemy extends PlatformEnemy {

    public static final double DEFAULT_WIDTH = 34.0;
    public static final double DEFAULT_HEIGHT = 42.0;
    public static final double DEFAULT_MAX_HEALTH = 45.0;
    public static final double DEFAULT_DAMAGE = 12.0;
    public static final double DEFAULT_SPEED = 78.0;
    /**
     * Trọng lực và vận tốc nhảy êm (~208px độ cao cực đại): đủ lên bục thấp gần đó (180-190px), không lên thẳng bục cao nhất (320-360px).
     */
    public static final double GRAVITY = 820.0;
    public static final double JUMP_VELOCITY = -585.0;
    public static final double JUMP_COOLDOWN_SECONDS = 2.50;
    public static final double MAX_LOW_PLATFORM_STEP_HEIGHT = 205.0;
    public static final double MAX_LOW_PLATFORM_HORIZONTAL_GAP = 65.0;

    private static final Color ARMOR_ENGAGING = Color.web("#EF6C00");
    private static final Color ARMOR_PATROL = Color.web("#3949AB");
    private static final Color TRIM_ENGAGING = Color.web("#FFD740");
    private static final Color TRIM_PATROL = Color.web("#82B1FF");
    private static final Color LEG_COLOR = Color.web("#37474F");
    private static final Color HELMET_COLOR = Color.web("#263238");
    private static final Color SHIELD_COLOR = Color.web("#546E7A");
    private static final Color SPEAR_COLOR = Color.web("#FFE082");
    private static final Font BADGE_FONT = Font.font("SansSerif", FontWeight.BOLD, 8.5);

    public GuardMinionEnemy(double x, double y) {
        this(x, y, null, 0.0, DEFAULT_GROUND_Y);
    }

    public GuardMinionEnemy(double x, double y, Enemy summoner, double postOffsetX, double groundY) {
        super("Lính Gác", x, y, DEFAULT_WIDTH, DEFAULT_HEIGHT,
                DEFAULT_MAX_HEALTH, DEFAULT_DAMAGE, DEFAULT_SPEED,
                new GuardPatrolStrategy(summoner, postOffsetX),
                GRAVITY, JUMP_VELOCITY, JUMP_COOLDOWN_SECONDS,
                MAX_LOW_PLATFORM_STEP_HEIGHT, MAX_LOW_PLATFORM_HORIZONTAL_GAP,
                40.0, 125.0,
                5.0, 16.0,
                0.28, 0.60, 75.0,
                true);
        this.lastGroundY = groundY > 0 ? groundY : DEFAULT_GROUND_Y;
        this.onGround = (y + DEFAULT_HEIGHT) >= (this.lastGroundY - 2.0);
    }

    public boolean isEngagingTarget() {
        return (strategy instanceof GuardPatrolStrategy guardStrategy) && guardStrategy.isEngagingTarget();
    }

    @Override
    public void render(GraphicsContext gc) {
        if (!active || isDead() || gc == null) {
            return;
        }

        boolean engaging = isEngagingTarget();
        Color armorColor = engaging ? ARMOR_ENGAGING : ARMOR_PATROL;
        Color trimColor = engaging ? TRIM_ENGAGING : TRIM_PATROL;
        renderHealthBar(gc, trimColor);

        double cx = getCenterX();
        double stride = isStunned() ? 0.0 : Math.sin(animTimer * 0.85) * 4.0;
        double spearThrust = isAttackAnimating() ? 14.0 : 0.0;

        // Hai chân bước đi tuần tra / nhảy
        gc.setStroke(LEG_COLOR);
        gc.setLineWidth(4.5);
        gc.strokeLine(cx - 5, y + height - 11, cx - 7 + stride, y + height);
        gc.strokeLine(cx + 5, y + height - 11, cx + 7 - stride, y + height);

        // Thân giáp Lính Gác
        gc.setFill(armorColor);
        gc.fillRoundRect(x + 4, y + 10, width - 8, height - 20, 8, 8);
        gc.setStroke(trimColor);
        gc.setLineWidth(1.6);
        gc.strokeRoundRect(x + 4, y + 10, width - 8, height - 20, 8, 8);

        // Mũ sắt cảnh giới
        gc.setFill(HELMET_COLOR);
        gc.fillOval(cx - 9, y + 1, 18, 13);
        gc.setStroke(trimColor);
        gc.setLineWidth(1.4);
        gc.strokeOval(cx - 9, y + 1, 18, 13);

        // Khiên chắn nhỏ bên hông + Giáo canh gác phía trước
        double shieldX = (facingDirection >= 0) ? (x + 1) : (x + width - 9);
        gc.setFill(SHIELD_COLOR);
        gc.fillRoundRect(shieldX, y + 14, 8, 16, 4, 4);
        gc.setStroke(trimColor);
        gc.strokeRoundRect(shieldX, y + 14, 8, 16, 4, 4);

        double spearTipX = cx + facingDirection * (width * 0.62 + spearThrust);
        gc.setStroke(SPEAR_COLOR);
        gc.setLineWidth(3.2);
        gc.strokeLine(cx, y + 21, spearTipX, y + 19);

        gc.setFill(Color.WHITE);
        gc.setFont(BADGE_FONT);
        gc.fillText("GÁC", cx - 9, y + 25);
    }
}
