package org.example.hustler.entity.enemy;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcType;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.hustler.entity.Player;
import org.example.hustler.entity.enemy.ai.DsaPhaseStrategy;
import org.example.hustler.world.Platform;

import java.util.List;

/**
 * Boss phụ (Assist Sub-Boss): "Kỳ Thi Giữa Kỳ" ({@code MidtermSubBoss}) theo phong cách Bleach vs Naruto.
 * <ul>
 *   <li>Được Boss chính ({@link CourseBoss}) triệu hồi khi bắt đầu trận đấu để giao chiến trực tiếp với người chơi.</li>
 *   <li>Máu được tăng thêm nhưng vẫn yếu hơn Boss chính (khoảng 45% máu, 65% sát thương của Boss chính).</li>
 *   <li>Tốc độ di chuyển nhanh vừa phải, có khả năng nhảy cao lên các bục địa hình (Platform) để áp sát người chơi.</li>
 *   <li>Đòn đánh thường (cận chiến) không gây choáng; bắn đạn tầm xa theo chu kỳ gây choáng khi khoảng cách đạt tầm ~1/5 màn hình.</li>
 *   <li>Có thể bị người chơi làm choáng (bằng đòn cận chiến) và làm chậm (bằng đòn tầm xa).</li>
 * </ul>
 */
public class MidtermSubBoss extends Enemy {

    public static final double DEFAULT_WIDTH = 64.0;
    public static final double DEFAULT_HEIGHT = 82.0;
    public static final double DEFAULT_MAX_HEALTH = 360.0;
    public static final double DEFAULT_DAMAGE = 16.0;
    public static final double DEFAULT_SPEED = 235.0;

    public static final double GRAVITY = 1450.0;
    public static final double JUMP_VELOCITY = -690.0;

    private final String courseCode;
    private boolean onGround = true;
    private double jumpCooldownTimer = 0.0;
    private double meleeAnimTimer = 0.0;

    public MidtermSubBoss(double x, double y) {
        this("Kỳ Thi Giữa Kỳ", "GIỮA KỲ", x, y, DEFAULT_MAX_HEALTH, DEFAULT_DAMAGE, DEFAULT_SPEED);
    }

    public MidtermSubBoss(String parentCourseName, String courseCode, double x, double y,
                          double maxHealth, double damage, double speed) {
        super("Kỳ Thi Giữa Kỳ — " + (parentCourseName != null ? parentCourseName : "HUST"),
                x, y, DEFAULT_WIDTH, DEFAULT_HEIGHT,
                maxHealth, damage, Math.max(205.0, speed),
                new DsaPhaseStrategy(1, "GIỮA KỲ!"));
        this.courseCode = courseCode != null ? courseCode : "MIDTERM";
    }

    @Override
    protected void onBeforeStrategyUpdate(double deltaTime, Player player) {
        if (meleeAnimTimer > 0) {
            meleeAnimTimer = Math.max(0.0, meleeAnimTimer - deltaTime);
        }
        if (jumpCooldownTimer > 0) {
            jumpCooldownTimer = Math.max(0.0, jumpCooldownTimer - deltaTime);
        }
    }

    /**
     * Thực hiện cú nhảy tốc độ cao kiểu Bleach vs Naruto (không thể nhảy khi đang bị choáng; giảm nhẹ lực nhảy khi bị làm chậm).
     */
    public boolean jump() {
        if (isDead() || !active || isStunned()) {
            return false;
        }
        if (onGround && jumpCooldownTimer <= 0) {
            this.vy = JUMP_VELOCITY * (isSlowed() ? 0.85 : 1.0);
            this.onGround = false;
            this.jumpCooldownTimer = 0.85;
            return true;
        }
        return false;
    }

    /**
     * Cập nhật trọng lực và va chạm mặt đất / bục địa hình (Platform) cho Boss phụ khi nhảy.
     */
    public void updateVerticalPhysics(double deltaTime, List<Platform> platforms, double groundY) {
        if (deltaTime <= 0 || isDead() || !active) {
            return;
        }
        double prevBottom = y + height;
        vy += GRAVITY * deltaTime;
        y += vy * deltaTime;
        onGround = false;

        if (vy >= 0 && platforms != null) {
            for (Platform p : platforms) {
                boolean horizontalOverlap = (x + width - 6 > p.getX()) && (x + 6 < p.getX() + p.getWidth());
                double platformTop = p.getY();
                if (horizontalOverlap && prevBottom <= platformTop + 16.0 && (y + height) >= platformTop) {
                    y = platformTop - height;
                    vy = 0;
                    onGround = true;
                    break;
                }
            }
        }

        if (y + height >= groundY) {
            y = groundY - height;
            vy = 0;
            onGround = true;
        }
    }

    public void triggerMeleeSmashAnimation() {
        this.meleeAnimTimer = 0.28;
        triggerAttackAnimation();
    }

    public boolean isMeleeSmashing() {
        return meleeAnimTimer > 0;
    }

    public boolean isOnGround() {
        return onGround;
    }

    public void setOnGround(boolean onGround) {
        this.onGround = onGround;
    }

    public String getCourseCode() {
        return courseCode;
    }

    @Override
    public void render(GraphicsContext gc) {
        if (!active || isDead() || gc == null) {
            return;
        }

        renderHealthBar(gc, Color.web("#FFAB00"));

        double cx = getCenterX();
        double cy = getCenterY();
        double stride = isStunned() ? 0.0 : Math.sin(animTimer * 1.4) * 10.0;

        // Vệt tàn ảnh (Afterimage) phong cách Bleach vs Naruto khi lướt nhanh
        if (!isStunned() && !isSlowed() && Math.abs(vx) > 150.0) {
            gc.setFill(Color.rgb(255, 171, 0, 0.20));
            gc.fillRoundRect(x - facingDirection * 18 + 6, y + 18, width - 12, height - 34, 12, 12);
        }

        if (isMeleeSmashing()) {
            gc.setStroke(Color.web("#FFD740"));
            gc.setLineWidth(7.0);
            double slashX = (facingDirection >= 0) ? cx : (cx - 105);
            gc.strokeArc(slashX, y + 6, 105, 74, facingDirection >= 0 ? -65 : 115, 130, ArcType.OPEN);
        }

        // Chân lướt nhanh
        gc.setStroke(Color.web("#37474F"));
        gc.setLineWidth(7.5);
        gc.strokeLine(cx - 11, y + height - 22, cx - 14 + stride, y + height);
        gc.strokeLine(cx + 11, y + height - 22, cx + 14 - stride, y + height);

        // Thân võ phục Boss Phụ (Kỳ Thi Giữa Kỳ)
        Color bodyFill = isStunned() ? Color.web("#FF8F00") : Color.web("#E65100");
        Color bodyBorder = isSlowed() ? Color.web("#00E5FF") : Color.web("#FFD740");
        gc.setFill(bodyFill);
        gc.fillRoundRect(x + 6, y + 20, width - 12, height - 38, 12, 12);
        gc.setStroke(bodyBorder);
        gc.setLineWidth(2.5);
        gc.strokeRoundRect(x + 6, y + 20, width - 12, height - 38, 12, 12);

        // Đầu & băng trán chiến đấu
        gc.setFill(Color.web("#263238"));
        gc.fillOval(cx - 14, y + 2, 28, 22);
        gc.setStroke(bodyBorder);
        gc.setLineWidth(2.0);
        gc.strokeOval(cx - 14, y + 2, 28, 22);

        // Thanh đoản kiếm / bút chiến đấu tốc độ cao
        double bladeEndX = cx + facingDirection * (width * 0.60 + (isMeleeSmashing() ? 22.0 : 0.0));
        double bladeEndY = y + 32 + (isMeleeSmashing() ? 10.0 : -8.0);
        gc.setStroke(Color.web("#FFF59D"));
        gc.setLineWidth(4.5);
        gc.strokeLine(cx + facingDirection * 12, y + 38, bladeEndX, bladeEndY);

        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("SansSerif", FontWeight.EXTRA_BOLD, 11));
        gc.fillText("GIỮA KỲ", cx - 22, cy + 2);
        gc.setFont(Font.font("Monospaced", FontWeight.BOLD, 10));
        gc.fillText(courseCode, cx - 18, cy + 16);
    }
}
