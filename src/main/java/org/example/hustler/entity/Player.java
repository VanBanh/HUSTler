package org.example.hustler.entity;

import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcType;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.hustler.combat.Combatable;
import org.example.hustler.world.Platform;

import java.util.List;

/**
 * Thực thể nhân vật người chơi: Sinh viên Đại học Bách Khoa Hà Nội (HUST).
 * <ul>
 *   <li>Di chuyển Side-Scrolling trên mặt đất và nhảy lên các địa hình ({@link Platform}).</li>
 *   <li>Có hình dạng nhân vật cụ thể (đầu, thân áo Bách Khoa, tay chân chuyển động khi bước đi, vung vũ khí khi đánh).</li>
 *   <li>Hỗ trợ đòn chém cận chiến (Chuột trái / J) và bắn đạn tầm xa (Chuột phải / K).</li>
 *   <li>Hỗ trợ hiệu ứng bị choáng nhẹ (Stun), làm chậm (Slow) và bị đẩy lùi (Knockback) không phá vỡ va chạm bản đồ.</li>
 * </ul>
 */
public class Player extends Entity implements Combatable {

    public static final double GRAVITY = 1450.0;
    public static final double JUMP_VELOCITY = -720.0;
    public static final double DEFAULT_GROUND_Y = 620.0;
    private static final double ATTACK_ANIM_DURATION = 0.24;

    private static final Color STUN_RING_COLOR = Color.web("#FFD740");
    private static final Color STUN_TEXT_COLOR = Color.web("#FFEA00");
    private static final Color SLOW_RING_COLOR = Color.web("#00E5FF");
    private static final Color LEG_COLOR = Color.web("#37474F");
    private static final Color BACKPACK_COLOR = Color.web("#455A64");
    private static final Color SHIRT_STUNNED_COLOR = Color.web("#FF8F00");
    private static final Color SHIRT_NORMAL_COLOR = Color.web("#D32F2F");
    private static final Color SKIN_COLOR = Color.web("#FFE0B2");
    private static final Color HAIR_COLOR = Color.web("#263238");
    private static final Color BLADE_COLOR = Color.web("#50E3C2");
    private static final Color SLASH_ARC_COLOR = Color.rgb(80, 227, 194, 0.55);

    private static final Font STUN_FONT = Font.font("SansSerif", FontWeight.BOLD, 11);
    private static final Font BADGE_FONT = Font.font("SansSerif", FontWeight.BOLD, 9);

    private double health;
    private double maxHealth;
    private final double baseSpeed;
    private double speedMultiplier = 1.0;
    private double slowTimer = 0.0;
    private boolean rooted = false;
    private double rootTimer = 0.0;
    private boolean stunned = false;
    private double stunTimer = 0.0;
    private double invulnerableTimer = 0.0;

    // Xung lực đẩy lùi (Knockback) độc lập với vận tốc phím bấm vx
    private double knockbackVx = 0.0;
    private double knockbackTimer = 0.0;

    private boolean onGround = false;
    private boolean gravityEnabled = false;
    private int facingDirection = 1; // 1: Phải, -1: Trái
    private double walkAnimTimer = 0.0;
    private double attackAnimTimer = 0.0;

    private int studentYear = 1;
    private int creditsEarned = 0;

    public Player(double x, double y) {
        this(x, y, 44, 68, 250.0, 360.0);
    }

    public Player(double x, double y, double width, double height, double maxHealth, double baseSpeed) {
        super(x, y, width, height);
        this.maxHealth = maxHealth;
        this.health = maxHealth;
        this.baseSpeed = baseSpeed;
    }

    @Override
    public void update(double deltaTime) {
        update(deltaTime, null, DEFAULT_GROUND_Y);
    }

    /**
     * Cập nhật chuyển động nhân vật kết hợp trọng lực, mặt đất và các bục địa hình (Platforms).
     */
    public void update(double deltaTime, List<Platform> platforms, double groundY) {
        if (!active || isDead()) {
            return;
        }

        if (invulnerableTimer > 0) {
            invulnerableTimer = Math.max(0.0, invulnerableTimer - deltaTime);
        }

        if (attackAnimTimer > 0) {
            attackAnimTimer = Math.max(0.0, attackAnimTimer - deltaTime);
        }

        if (stunTimer > 0) {
            stunTimer -= deltaTime;
            if (stunTimer <= 0) {
                stunTimer = 0;
                stunned = false;
            }
        }

        if (rootTimer > 0) {
            rootTimer -= deltaTime;
            if (rootTimer <= 0) {
                rootTimer = 0;
                rooted = false;
            }
        }

        if (slowTimer > 0) {
            slowTimer -= deltaTime;
            if (slowTimer <= 0) {
                slowTimer = 0;
                speedMultiplier = 1.0;
            }
        }

        double prevBottom = y + height;

        if (knockbackTimer > 0) {
            double kbStepDt = Math.min(deltaTime, knockbackTimer);
            x += knockbackVx * kbStepDt;
            knockbackVx *= Math.max(0.0, 1.0 - 4.0 * kbStepDt);
            knockbackTimer = Math.max(0.0, knockbackTimer - deltaTime);
            if (knockbackTimer <= 0) {
                knockbackVx = 0.0;
            }
        }

        if (!rooted && !stunned) {
            x += vx * speedMultiplier * deltaTime;
            if (Math.abs(vx) > 5.0) {
                facingDirection = vx > 0 ? 1 : -1;
                walkAnimTimer += deltaTime * 11.0 * speedMultiplier;
            } else {
                walkAnimTimer = 0.0;
            }
        }

        if (gravityEnabled) {
            if (!rooted) {
                vy += GRAVITY * deltaTime;
                y += vy * deltaTime;
            } else {
                vy = 0;
            }

            onGround = false;

            // Kiểm tra đáp lên các bục địa hình (Platform) khi đang rơi xuống
            if (vy >= 0 && platforms != null) {
                for (Platform p : platforms) {
                    boolean horizontalOverlap = (x + width - 6 > p.getX()) && (x + 6 < p.getX() + p.getWidth());
                    double platformTop = p.getY();
                    if (horizontalOverlap && prevBottom <= platformTop + 14.0 && (y + height) >= platformTop) {
                        y = platformTop - height;
                        vy = 0;
                        onGround = true;
                        break;
                    }
                }
            }

            // Kiểm tra chạm mặt đất chính của phòng
            if (y + height >= groundY) {
                y = groundY - height;
                vy = 0;
                onGround = true;
            }
        } else if (!rooted && !stunned) {
            y += vy * speedMultiplier * deltaTime;
        }
    }

    /**
     * Thực hiện cú nhảy từ mặt đất hoặc từ bục địa hình (không thể nhảy khi đang bị khóa chân hoặc bị choáng).
     */
    public boolean jump() {
        if (rooted || stunned || isDead()) {
            return false;
        }
        if (onGround || !gravityEnabled) {
            vy = JUMP_VELOCITY * (isSlowed() ? 0.85 : 1.0);
            onGround = false;
            return true;
        }
        return false;
    }

    /**
     * Cho phép nhân vật tụt xuống khỏi bục Platform hiện tại.
     */
    public void dropDownFromPlatform(double groundY) {
        if (!stunned && onGround && (y + height) < groundY - 10.0) {
            y += 16.0;
            onGround = false;
        }
    }

    /**
     * Áp dụng hiệu ứng đẩy lùi (Knockback) mượt về phía rìa màn hình mà không làm hỏng giới hạn bản đồ.
     */
    public void applyKnockback(double impulseVx, double impulseVy, double durationSeconds) {
        if (isDead() || durationSeconds <= 0) {
            return;
        }
        this.knockbackVx = impulseVx;
        this.knockbackTimer = Math.max(this.knockbackTimer, durationSeconds);
        if (impulseVy < 0 && gravityEnabled) {
            this.vy = Math.min(this.vy, impulseVy);
            this.onGround = false;
        }
    }

    public boolean isKnockedBack() {
        return knockbackTimer > 0 && Math.abs(knockbackVx) > 5.0;
    }

    public double getKnockbackVx() {
        return knockbackTimer > 0 ? knockbackVx : 0.0;
    }

    /**
     * Kích hoạt hoạt ảnh vung vũ khí tấn công và trả về vùng hitbox cận chiến phía trước mặt nhân vật.
     */
    public Rectangle2D triggerAttackAnimation() {
        this.attackAnimTimer = ATTACK_ANIM_DURATION;
        double reach = 74.0;
        double hitX = (facingDirection >= 0) ? (x + width - 4) : (x - reach + 4);
        return new Rectangle2D(hitX, y - 6, reach, height + 12);
    }

    public boolean isAttacking() {
        return attackAnimTimer > 0;
    }

    public void clampToRoom(double roomWidth, double roomHeight, double margin) {
        double maxX = Math.max(margin, roomWidth - margin - width);
        double maxY = Math.max(margin, roomHeight - margin - height);
        x = Math.clamp(x, margin, maxX);
        y = Math.clamp(y, margin, maxY);
    }

    @Override
    public void applySlow(double durationSeconds, double slowFactor) {
        double clamped = Math.clamp(slowFactor, 0.0, 1.0);
        if (durationSeconds > 0) {
            this.speedMultiplier = Math.min(this.speedMultiplier, clamped);
            this.slowTimer = Math.max(this.slowTimer, durationSeconds);
        }
    }

    public void applyRoot(double durationSeconds) {
        if (durationSeconds > 0) {
            this.rooted = true;
            this.rootTimer = Math.max(this.rootTimer, durationSeconds);
        }
    }

    /**
     * Gây choáng nhẹ (Light Stun / Hit-stun) cho người chơi khi bị Boss đánh trúng.
     */
    @Override
    public void applyStun(double durationSeconds) {
        if (durationSeconds > 0 && !isDead()) {
            this.stunned = true;
            this.stunTimer = Math.max(this.stunTimer, durationSeconds);
            this.vx = 0;
        }
    }

    public void healFull() {
        this.health = this.maxHealth;
        this.active = true;
        this.stunned = false;
        this.stunTimer = 0.0;
        this.rooted = false;
        this.rootTimer = 0.0;
        this.slowTimer = 0.0;
        this.speedMultiplier = 1.0;
        this.knockbackVx = 0.0;
        this.knockbackTimer = 0.0;
    }

    public void addCredits(int credits) {
        if (credits > 0) {
            this.creditsEarned += credits;
            this.maxHealth += credits * 8.0;
            this.health = Math.min(this.maxHealth, this.health + credits * 20.0);
        }
    }

    @Override
    public double takeDamage(double incomingDamage, double knockbackX, double knockbackY) {
        if (incomingDamage <= 0 || isDead() || invulnerableTimer > 0) {
            return 0.0;
        }
        double before = this.health;
        this.health = Math.max(0.0, this.health - incomingDamage);
        if (Math.abs(knockbackX) > 1.0 || knockbackY < 0.0) {
            applyKnockback(knockbackX, knockbackY, 0.25);
        }
        if (this.health <= 0) {
            setAlive(false);
        }
        return before - this.health;
    }

    public void takeDamage(double amount) {
        takeDamage(amount, 0.0, 0.0);
    }

    @Override
    public boolean isInvincible() {
        return invulnerableTimer > 0;
    }

    @Override
    public boolean isAlive() {
        return !isDead() && super.isAlive();
    }

    @Override
    public double getHp() {
        return health;
    }

    @Override
    public double getMaxHp() {
        return maxHealth;
    }

    public boolean isDead() {
        return health <= 0;
    }

    public double getHealth() {
        return health;
    }

    public void setHealth(double health) {
        this.health = Math.clamp(health, 0.0, Math.max(0.0, maxHealth));
        setAlive(this.health > 0);
    }

    public double getMaxHealth() {
        return maxHealth;
    }

    public double getBaseSpeed() {
        return baseSpeed;
    }

    public double getEffectiveSpeed() {
        return (rooted || stunned) ? 0.0 : baseSpeed * speedMultiplier;
    }

    public double getSpeedMultiplier() {
        return speedMultiplier;
    }

    public boolean isRooted() {
        return rooted && rootTimer > 0;
    }

    @Override
    public boolean isStunned() {
        return stunned && stunTimer > 0;
    }

    public double getStunTimer() {
        return stunTimer;
    }

    @Override
    public boolean isSlowed() {
        return slowTimer > 0 && speedMultiplier < 1.0;
    }

    public double getSlowTimer() {
        return slowTimer;
    }

    public double getRootTimer() {
        return rootTimer;
    }

    public boolean isOnGround() {
        return onGround;
    }

    public void setOnGround(boolean onGround) {
        this.onGround = onGround;
    }

    public boolean isGravityEnabled() {
        return gravityEnabled;
    }

    public void setGravityEnabled(boolean gravityEnabled) {
        this.gravityEnabled = gravityEnabled;
    }

    public int getFacingDirection() {
        return facingDirection;
    }

    public void setFacingDirection(int facingDirection) {
        this.facingDirection = facingDirection >= 0 ? 1 : -1;
    }

    public int getStudentYear() {
        return studentYear;
    }

    public void setStudentYear(int studentYear) {
        this.studentYear = Math.clamp(studentYear, 1, 4);
    }

    public int getCreditsEarned() {
        return creditsEarned;
    }

    @Override
    public void render(GraphicsContext gc) {
        if (!active || gc == null) {
            return;
        }

        double cx = getCenterX();
        double legSwing = Math.sin(walkAnimTimer) * 9.0;
        double armSwing = -legSwing * 0.7;

        // Vòng sao choáng trên đầu nếu bị Boss đánh choáng nhẹ
        if (isStunned()) {
            gc.setStroke(STUN_RING_COLOR);
            gc.setLineWidth(2.5);
            gc.strokeOval(cx - 16, y - 14, 32, 10);
            gc.setFill(STUN_TEXT_COLOR);
            gc.setFont(STUN_FONT);
            gc.fillText("★ CHOÁNG!", cx - 28, y - 18);
        }

        // Vòng xiềng xích dưới chân nếu đang bị khóa chân / làm chậm
        if (isRooted() || isSlowed()) {
            gc.setStroke(SLOW_RING_COLOR);
            gc.setLineWidth(3.0);
            gc.strokeOval(x - 10, y + height - 10, width + 20, 14);
        }

        // Hai chân bước đi (Walk cycle)
        gc.setStroke(LEG_COLOR);
        gc.setLineWidth(6.0);
        gc.strokeLine(cx - 6, y + 44, cx - 8 + legSwing, y + height);
        gc.strokeLine(cx + 6, y + 44, cx + 8 - legSwing, y + height);

        // Thân áo đồng phục đỏ Bách Khoa + Balo
        double backpackX = (facingDirection >= 0) ? (cx - 17) : (cx + 9);
        gc.setFill(BACKPACK_COLOR);
        gc.fillRoundRect(backpackX, y + 22, 8, 22, 4, 4);

        gc.setFill(isStunned() ? SHIRT_STUNNED_COLOR : SHIRT_NORMAL_COLOR);
        gc.fillRoundRect(cx - 12, y + 20, 24, 26, 6, 6);
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(1.5);
        gc.strokeRoundRect(cx - 12, y + 20, 24, 26, 6, 6);

        // Đầu nhân vật + Mắt nhìn theo hướng di chuyển
        gc.setFill(SKIN_COLOR);
        gc.fillOval(cx - 11, y + 1, 22, 21);
        gc.setFill(HAIR_COLOR);
        gc.fillArc(cx - 12, y, 24, 12, 0, 180, ArcType.ROUND);
        double eyeX = (facingDirection >= 0) ? (cx + 3) : (cx - 7);
        gc.fillOval(eyeX, y + 9, 4, 4);

        // Cánh tay và hoạt ảnh tung đòn đánh (vung bút/thước kiếm ánh sáng)
        gc.setStroke(SKIN_COLOR);
        gc.setLineWidth(5.0);
        if (attackAnimTimer > 0) {
            double progress = 1.0 - (attackAnimTimer / ATTACK_ANIM_DURATION);
            double slashAngle = (facingDirection >= 0)
                    ? (-Math.PI / 3.0 + progress * (2.0 * Math.PI / 3.0))
                    : (Math.PI + Math.PI / 3.0 - progress * (2.0 * Math.PI / 3.0));
            double handX = cx + Math.cos(slashAngle) * 18.0;
            double handY = (y + 28) + Math.sin(slashAngle) * 18.0;
            double tipX = cx + Math.cos(slashAngle) * 56.0;
            double tipY = (y + 28) + Math.sin(slashAngle) * 56.0;

            gc.strokeLine(cx, y + 28, handX, handY);

            // Lưỡi đòn đánh và vệt chém bán nguyệt
            gc.setStroke(BLADE_COLOR);
            gc.setLineWidth(4.5);
            gc.strokeLine(handX, handY, tipX, tipY);

            gc.setStroke(SLASH_ARC_COLOR);
            gc.setLineWidth(8.0);
            double arcX = (facingDirection >= 0) ? (cx - 10) : (cx - 56);
            gc.strokeArc(arcX, y - 4, 66, 64, facingDirection >= 0 ? -55 : 125, 110, ArcType.OPEN);
        } else {
            gc.strokeLine(cx, y + 26, cx + facingDirection * 10 + armSwing * 0.5, y + 38);
        }

        // Nhãn SV nhỏ trên ngực
        gc.setFill(Color.WHITE);
        gc.setFont(BADGE_FONT);
        gc.fillText("SV", cx - 7, y + 36);
    }
}
