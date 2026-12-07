package org.example.hustler.entity.enemy;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.hustler.entity.enemy.ai.SplitBehaviorStrategy;

import java.io.InputStream;
import java.util.List;

/**
 * Quái "Trượt Môn" ({@code FailedCourseEnemy}):
 * <ul>
 *   <li>Sử dụng {@link SplitBehaviorStrategy}.</li>
 *   <li>Khi lượng máu giảm xuống {@code <= 50%} và chưa từng phân thân, tự động sinh ra 2 bản thể nhỏ hơn
 *       ({@link MiniFailedCourseEnemy} với scale nhỏ hơn, máu và sát thương bằng một nửa
 *       và không phân thân tiếp).</li>
 *   <li>Có hình dạng quái Golem Học Lại đi bộ trên mặt đất / bục địa hình (có trọng lực và nhảy lên bục thấp).</li>
 * </ul>
 */
public class FailedCourseEnemy extends PlatformEnemy {

    public static final double DEFAULT_WIDTH = 54.0;
    public static final double DEFAULT_HEIGHT = 60.0;
    public static final double DEFAULT_MAX_HEALTH = 120.0;
    public static final double DEFAULT_DAMAGE = 20.0;
    public static final double DEFAULT_SPEED = 135.0;
    public static final double GRAVITY = 1050.0;
    public static final double JUMP_VELOCITY = -640.0;
    public static final double MAX_LOW_PLATFORM_STEP_HEIGHT = 205.0;
    public static final double MAX_LOW_PLATFORM_HORIZONTAL_GAP = 85.0;

    private static final Color HP_BAR_COLOR = Color.web("#FF9100");
    private static final Color LEG_COLOR = Color.web("#4E342E");
    private static final Color BODY_SPLIT = Color.web("#8E24AA");
    private static final Color BODY_NORMAL = Color.web("#E65100");
    private static final Color BODY_BORDER = Color.web("#FFD180");
    private static final Color CRACK_COLOR = Color.web("#FFF59D");
    private static final Color EYE_COLOR = Color.web("#FFEA00");

    private final double scale;
    private final Font labelFont;
    private boolean canSplit;
    private boolean hasSplit = false;
    private Image sprite;

    public FailedCourseEnemy(double x, double y) {
        this(x, y, DEFAULT_MAX_HEALTH, DEFAULT_DAMAGE, DEFAULT_SPEED, 1.0, true);
    }

    public FailedCourseEnemy(double x, double y, double maxHealth, double damage,
                             double speed, double scale, boolean canSplit) {
        super(canSplit ? "Trượt Môn" : "Trượt Môn (Nhỏ)",
                x, y,
                DEFAULT_WIDTH * scale,
                DEFAULT_HEIGHT * scale,
                maxHealth, damage, speed,
                new SplitBehaviorStrategy(canSplit),
                GRAVITY, JUMP_VELOCITY, 1.85,
                MAX_LOW_PLATFORM_STEP_HEIGHT, MAX_LOW_PLATFORM_HORIZONTAL_GAP,
                45.0, 140.0,
                5.0, 16.0,
                0.28, 0.55, 80.0,
                false);
        this.scale = scale;
        this.canSplit = canSplit;
        int fontSize = Math.max(9, (int) Math.round(11 * scale));
        this.labelFont = Font.font("SansSerif", FontWeight.BOLD, fontSize);
        loadSpriteIfPresent();
    }

    public static MiniFailedCourseEnemy createMiniClone(double x, double y,
                                                        double halfMaxHealth,
                                                        double halfDamage,
                                                        double cloneSpeed) {
        return new MiniFailedCourseEnemy(x, y, halfMaxHealth, halfDamage, cloneSpeed);
    }

    private Image attackSprite;

    private void loadSpriteIfPresent() {
        this.sprite = loadImageFirstAvailable(getClass(),
                "/images/enemies/enemy_failed_course_walk.png",
                "/images/enemies/failed_course.png");
        this.attackSprite = loadImageFirstAvailable(getClass(),
                "/images/enemies/enemy_failed_course_attack.png");
    }

    @Override
    protected void onDamaged(double amount) {
        super.onDamaged(amount);
        if (strategy instanceof SplitBehaviorStrategy splitStrategy) {
            splitStrategy.checkAndTriggerSplit(this);
        } else if (canSplit && !hasSplit && getHealthPercentage() <= SplitBehaviorStrategy.SPLIT_HEALTH_THRESHOLD) {
            List<FailedCourseEnemy> clones = createSplitClones();
            for (FailedCourseEnemy clone : clones) {
                spawnMinion(clone);
            }
        }
    }

    public List<FailedCourseEnemy> createSplitClones() {
        this.hasSplit = true;
        this.canSplit = false;

        double cloneBaseMaxHealth = this.baseMaxHealth * 0.5;
        double cloneBaseDamage = this.baseDamage * 0.5;
        double cloneSpeed = this.speed * 1.15;
        double offset = Math.max(22.0, this.width * 0.45);
        double cloneY = this.y + (this.height - DEFAULT_HEIGHT * MiniFailedCourseEnemy.MINI_SCALE);

        MiniFailedCourseEnemy cloneLeft = createMiniClone(
                this.x - offset, cloneY, cloneBaseMaxHealth, cloneBaseDamage, cloneSpeed);
        MiniFailedCourseEnemy cloneRight = createMiniClone(
                this.x + offset, cloneY, cloneBaseMaxHealth, cloneBaseDamage, cloneSpeed);

        cloneLeft.setRoomWidth(this.roomWidth);
        cloneRight.setRoomWidth(this.roomWidth);
        cloneLeft.setTarget(this.target);
        cloneRight.setTarget(this.target);
        if (this.knownPlatforms != null) {
            cloneLeft.setKnownPlatforms(this.knownPlatforms);
            cloneRight.setKnownPlatforms(this.knownPlatforms);
        }

        return List.of(cloneLeft, cloneRight);
    }

    public double getScale() {
        return scale;
    }

    public boolean canSplit() {
        return canSplit && !hasSplit;
    }

    public boolean hasSplit() {
        if (strategy instanceof SplitBehaviorStrategy splitStrategy) {
            return hasSplit || splitStrategy.hasSplit();
        }
        return hasSplit;
    }

    @Override
    public void render(GraphicsContext gc) {
        if (!active || isDead() || gc == null) {
            return;
        }

        renderHealthBar(gc, HP_BAR_COLOR);

        Image activeSprite = (isAttackAnimating() && attackSprite != null && !attackSprite.isError())
                ? attackSprite : sprite;
        if (activeSprite != null && !activeSprite.isError()) {
            drawAnimatedSprite(gc, activeSprite, facingDirection < 0);
            renderCrowdControlEffects(gc);
            return;
        }

        double cx = getCenterX();
        double stride = isStunned() ? 0.0 : Math.sin(animTimer) * 8.0 * scale;
        double punchReach = isAttackAnimating() ? 16.0 * scale : 0.0;

        // Hai chân Golem bước đi trên mặt đất
        gc.setStroke(LEG_COLOR);
        gc.setLineWidth(6.0 * scale);
        gc.strokeLine(cx - 8 * scale, y + height * 0.68, cx - 10 * scale + stride, y + height);
        gc.strokeLine(cx + 8 * scale, y + height * 0.68, cx + 10 * scale - stride, y + height);

        // Thân Golem Trượt Môn (có vết nứt ở giữa báo hiệu có thể tách đôi)
        gc.setFill(hasSplit ? BODY_SPLIT : BODY_NORMAL);
        gc.fillRoundRect(x + 4 * scale, y + 8 * scale, width - 8 * scale, height * 0.66, 12 * scale, 12 * scale);
        gc.setStroke(BODY_BORDER);
        gc.setLineWidth(2.0 * scale);
        gc.strokeRoundRect(x + 4 * scale, y + 8 * scale, width - 8 * scale, height * 0.66, 12 * scale, 12 * scale);

        // Đường nứt phân thân ở chính giữa
        if (canSplit && !hasSplit) {
            gc.setStroke(CRACK_COLOR);
            gc.setLineWidth(1.5);
            gc.strokeLine(cx, y + 10 * scale, cx - 4 * scale, y + height * 0.4);
            gc.strokeLine(cx - 4 * scale, y + height * 0.4, cx + 3 * scale, y + height * 0.72);
        }

        // Hai mắt giận dữ
        gc.setFill(EYE_COLOR);
        gc.fillOval(cx - 10 * scale, y + 16 * scale, 6 * scale, 6 * scale);
        gc.fillOval(cx + 4 * scale, y + 16 * scale, 6 * scale, 6 * scale);

        // Cánh tay vung đòn đánh cận chiến
        gc.setStroke(HP_BAR_COLOR);
        gc.setLineWidth(5.0 * scale);
        double armEndX = cx + facingDirection * (width * 0.55 + punchReach);
        gc.strokeLine(cx, y + height * 0.42, armEndX, y + height * 0.42 - stride * 0.4);

        gc.setFill(Color.WHITE);
        gc.setFont(labelFont);
        String label = scale < 1.0 ? "1/2" : "TRƯỢT";
        gc.fillText(label, x + width * 0.16, y + height * 0.56);
    }
}
