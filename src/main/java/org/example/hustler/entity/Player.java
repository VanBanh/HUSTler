package org.example.hustler.entity;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import org.example.hustler.combat.AttackHitbox;
import org.example.hustler.combat.Combatable;
import org.example.hustler.combat.Hitbox;
import org.example.hustler.item.Inventory;

/**
 * Lớp điều khiển nhân vật chính (Player Controller) trong HUSTler.
 * <p>
 * Đảm bảo trọn vẹn các yêu cầu thiết kế của Thành viên 2:
 * 1. Platformer Game Feel: Coyote Time (0.1s), Jump Buffering (0.1s), Double Jump khi Level >= 2.
 * 2. Đóng gói (Encapsulation) chỉ số nghiêm ngặt: HP, ATK, DEF, SPD, LVL, EXP (không âm, không tràn HP).
 * 3. Combat Phản xạ: Invincibility frames (i-frames), Knockback, Attack Cooldown.
 * 4. Tích hợp Kho đồ (Inventory).
 */
public class Player implements Combatable {

    // --- Các hằng số vật lý & Game Feel ---
    public static final double GRAVITY = 1600.0;             // Gia tốc trọng trường (px/s^2)
    public static final double MAX_FALL_SPEED = 850.0;       // Vận tốc rơi tự do tối đa (px/s)
    public static final double JUMP_VELOCITY = 620.0;        // Vận tốc bật nhảy ban đầu (px/s)
    public static final double COYOTE_TIME_MAX = 0.1;        // Dung sai Coyote Time (0.1 giây)
    public static final double JUMP_BUFFER_MAX = 0.1;        // Dung sai Jump Buffering (0.1 giây)
    public static final double ATTACK_COOLDOWN_MAX = 0.3;    // Hồi chiêu đánh thường (0.3 giây)
    public static final double INVINCIBILITY_DURATION = 0.6; // Thời gian bất tử khi trúng đòn (0.6 giây)

    // --- Tọa độ & Vật lý ---
    private double x;
    private double y;
    private double vx;
    private double vy;
    private final double width;
    private final double height;
    private boolean onGround;
    private boolean facingRight;

    // --- Bộ đếm Game Feel Platformer ---
    private double coyoteTimer;
    private double jumpBufferTimer;
    private boolean canDoubleJump;

    // --- Đóng gói chỉ số nhân vật (Stats) ---
    private double hp;
    private double maxHp;
    private double atk;
    private double def;
    private double spd;
    private int lvl;
    private double exp;
    private double maxExp;

    // --- Trạng thái Combat & Phản xạ ---
    private double invincibilityTimer;
    private double attackCooldownTimer;
    private AttackHitbox currentAttack;

    // --- Kho đồ ---
    private final Inventory inventory;

    public Player(double startX, double startY) {
        this.x = startX;
        this.y = startY;
        this.vx = 0.0;
        this.vy = 0.0;
        this.width = 42.0;
        this.height = 64.0;
        this.onGround = false;
        this.facingRight = true;

        // Khởi tạo Game Feel
        this.coyoteTimer = 0.0;
        this.jumpBufferTimer = 0.0;
        this.canDoubleJump = false;

        // Khởi tạo chỉ số cơ bản cho sinh viên năm nhất Bách Khoa
        this.maxHp = 100.0;
        this.hp = this.maxHp;
        this.atk = 20.0;
        this.def = 5.0;
        this.spd = 260.0;
        this.lvl = 1;
        this.exp = 0.0;
        this.maxExp = 100.0;

        // Combat & Inventory
        this.invincibilityTimer = 0.0;
        this.attackCooldownTimer = 0.0;
        this.currentAttack = null;
        this.inventory = new Inventory();
    }

    /**
     * Vòng lặp cập nhật trạng thái nhân vật theo thời gian thực (Delta-Time).
     */
    public void update(double deltaTime) {
        if (!isAlive()) {
            return;
        }

        // 1. Cập nhật các bộ đếm thời gian
        if (coyoteTimer > 0) {
            coyoteTimer -= deltaTime;
        }
        if (jumpBufferTimer > 0) {
            jumpBufferTimer -= deltaTime;
        }
        if (attackCooldownTimer > 0) {
            attackCooldownTimer -= deltaTime;
        }
        if (invincibilityTimer > 0) {
            invincibilityTimer -= deltaTime;
        }

        // Cập nhật đòn đánh đang kích hoạt
        if (currentAttack != null) {
            currentAttack.update(deltaTime);
            if (!currentAttack.isActive()) {
                currentAttack = null;
            }
        }

        // 2. Trọng lực & Giới hạn tốc độ rơi
        if (!onGround) {
            vy += GRAVITY * deltaTime;
            if (vy > MAX_FALL_SPEED) {
                vy = MAX_FALL_SPEED;
            }
        }

        // 3. Cơ chế Jump Buffering: Tự động nhảy ngay khi tiếp đất nếu trước đó vừa bấm nhảy
        if (onGround && jumpBufferTimer > 0) {
            performGroundJump();
            jumpBufferTimer = 0.0;
        }

        // 4. Cập nhật vị trí tọa độ
        x += vx * deltaTime;
        y += vy * deltaTime;

        // Ma sát làm chậm dần vận tốc ngang nếu không điều khiển di chuyển
        vx *= Math.pow(0.01, deltaTime); // Giảm dần quán tính
        if (Math.abs(vx) < 5.0) {
            vx = 0.0;
        }
    }

    /**
     * Lệnh kích hoạt nhảy từ người chơi.
     * Tận dụng Coyote Time và Jump Buffering.
     */
    public void triggerJump() {
        if (onGround || coyoteTimer > 0) {
            // Nhảy lần 1 hợp lệ từ mặt sàn hoặc trong thời gian Coyote Time
            performGroundJump();
            coyoteTimer = 0.0;
        } else if (lvl >= 2 && canDoubleJump) {
            // Nhảy lần 2 (Double Jump) trên không khi Level >= 2
            performDoubleJump();
        } else {
            // Bấm nhảy khi chưa tiếp đất -> Lưu vào bộ nhớ đệm Jump Buffering
            jumpBufferTimer = JUMP_BUFFER_MAX;
        }
    }

    private void performGroundJump() {
        vy = -JUMP_VELOCITY;
        onGround = false;
        coyoteTimer = 0.0;
        canDoubleJump = true; // Sẵn sàng cho cú Double Jump tiếp theo
    }

    private void performDoubleJump() {
        vy = -JUMP_VELOCITY * 0.92; // Cú nhảy thứ 2 có lực 92% nhảy thường
        canDoubleJump = false;      // Tiêu hao lượt nhảy kép
    }

    /**
     * Cập nhật trạng thái chạm đất (ví dụ sau khi va chạm với sàn/platform).
     */
    public void setOnGround(boolean grounded, double floorY) {
        this.onGround = grounded;
        if (grounded) {
            this.y = floorY - this.height;
            this.vy = 0.0;
            this.coyoteTimer = COYOTE_TIME_MAX; // Nạp lại Coyote Time
            this.canDoubleJump = (lvl >= 2);     // Nạp lại Double Jump nếu level đạt
        } else {
            // Vừa rời khỏi sàn -> coyoteTimer bắt đầu đếm lùi từ COYOTE_TIME_MAX
            if (vy >= 0 && coyoteTimer <= 0) {
                coyoteTimer = COYOTE_TIME_MAX;
            }
        }
    }

    /**
     * Di chuyển ngang theo delta-time.
     *
     * @param direction -1: Sang trái, 1: Sang phải, 0: Đứng yên
     */
    public void moveHorizontal(double direction) {
        if (direction > 0) {
            vx = spd;
            facingRight = true;
        } else if (direction < 0) {
            vx = -spd;
            facingRight = false;
        }
    }

    /**
     * Thực hiện đòn tấn công cơ bản (có hồi chiêu).
     */
    public AttackHitbox performAttack() {
        if (attackCooldownTimer > 0 || !isAlive()) {
            return null; // Đang trong hồi chiêu
        }

        attackCooldownTimer = ATTACK_COOLDOWN_MAX;
        double attackWidth = 48.0;
        double attackHeight = 40.0;
        double attackX = facingRight ? (x + width) : (x - attackWidth);
        double attackY = y + 12.0;

        double knockbackX = facingRight ? 280.0 : -280.0;
        double knockbackY = -180.0;

        currentAttack = new AttackHitbox(
            new Hitbox(attackX, attackY, attackWidth, attackHeight),
            this.atk,
            knockbackX,
            knockbackY,
            0.15 // Kéo dài trong 0.15s
        );

        return currentAttack;
    }

    // --- Cài đặt Interface Combatable ---

    @Override
    public void takeDamage(double incomingDamage, double knockbackX, double knockbackY) {
        if (!isAlive() || isInvincible()) {
            return;
        }

        // Tính toán sát thương sau khi trừ chỉ số phòng thủ (DEF)
        double damageTaken = Math.max(1.0, incomingDamage - def);
        setHp(hp - damageTaken);

        // Kích hoạt khung thời gian bất tử (i-frames)
        this.invincibilityTimer = INVINCIBILITY_DURATION;

        // Phản xạ Knockback: Đẩy văng nhân vật lùi lại
        this.vx = knockbackX;
        this.vy = knockbackY;
        this.onGround = false;
    }

    @Override
    public boolean isInvincible() {
        return invincibilityTimer > 0;
    }

    @Override
    public Hitbox getHitbox() {
        return new Hitbox(x, y, width, height);
    }

    @Override
    public boolean isAlive() {
        return hp > 0;
    }

    // --- Hồi phục & Kinh nghiệm (EXP / Level Up) ---

    public void heal(double amount) {
        if (amount > 0 && isAlive()) {
            setHp(this.hp + amount);
        }
    }

    public void addExp(double amount) {
        if (amount <= 0) {
            return;
        }
        this.exp += amount;
        while (this.exp >= this.maxExp) {
            levelUp();
        }
    }

    private void levelUp() {
        this.exp -= this.maxExp;
        this.lvl++;
        this.maxExp *= 1.4; // Tăng dần ngưỡng lên cấp tiếp theo

        // Tăng chỉ số khi lên cấp
        this.maxHp += 20.0;
        this.atk += 6.0;
        this.def += 3.0;
        this.spd += 10.0;
        this.hp = this.maxHp; // Hồi đầy máu khi thăng cấp
    }

    // --- Hiển thị đồ họa (Canvas Rendering) ---

    public void render(GraphicsContext gc) {
        if (!isAlive()) {
            // Vẽ trạng thái bị gục
            gc.setFill(Color.web("#555566"));
            gc.fillRect(x, y + height - 16, width, 16);
            return;
        }

        // Hiệu ứng nhấp nháy khi trong i-frames
        if (isInvincible() && ((int) (invincibilityTimer * 20) % 2 == 0)) {
            return; // Ẩn hình ở các frame xen kẽ tạo hiệu ứng bất tử
        }

        // 1. Vẽ nhân vật chính (Hình ảnh sinh viên Bách Khoa)
        gc.setFill(Color.web("#2980B9"));
        gc.fillRoundRect(x, y, width, height, 8, 8);

        // Mặt và mắt xác định hướng quay
        gc.setFill(Color.web("#F5CBA7"));
        gc.fillRoundRect(x + 4, y + 4, width - 8, 22, 6, 6);

        gc.setFill(Color.web("#1A252F"));
        double eyeX = facingRight ? (x + width - 12) : (x + 8);
        gc.fillOval(eyeX, y + 10, 4, 4);

        // Áo đồng phục HUST (Đỏ & Trắng)
        gc.setFill(Color.web("#C0392B"));
        gc.fillRect(x + 4, y + 26, width - 8, 24);
        gc.setFill(Color.WHITE);
        gc.fillRect(x + (width / 2) - 2, y + 26, 4, 24);

        // Viền nhân vật
        gc.setStroke(Color.web("#1B4F72"));
        gc.setLineWidth(1.5);
        gc.strokeRoundRect(x, y, width, height, 8, 8);

        // 2. Vẽ thanh máu mini trên đầu
        double barWidth = width + 10.0;
        double barHeight = 6.0;
        double barX = x - 5.0;
        double barY = y - 14.0;

        gc.setFill(Color.web("#333333"));
        gc.fillRect(barX, barY, barWidth, barHeight);

        double healthPercent = Math.max(0.0, hp / maxHp);
        gc.setFill(healthPercent > 0.3 ? Color.web("#2ECC71") : Color.web("#E74C3C"));
        gc.fillRect(barX, barY, barWidth * healthPercent, barHeight);

        gc.setStroke(Color.BLACK);
        gc.setLineWidth(0.8);
        gc.strokeRect(barX, barY, barWidth, barHeight);

        // 3. Vẽ đòn đánh nếu đang hoạt động
        if (currentAttack != null && currentAttack.isActive()) {
            currentAttack.render(gc);
        }
    }

    // --- Getters & Setters có kiểm tra ràng buộc (Encapsulation) ---

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public double getVx() {
        return vx;
    }

    public void setVx(double vx) {
        this.vx = vx;
    }

    public double getVy() {
        return vy;
    }

    public void setVy(double vy) {
        this.vy = vy;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }

    public boolean isOnGround() {
        return onGround;
    }

    public boolean isFacingRight() {
        return facingRight;
    }

    public void setFacingRight(boolean facingRight) {
        this.facingRight = facingRight;
    }

    public double getHp() {
        return hp;
    }

    public void setHp(double hp) {
        // Ràng buộc nghiêm ngặt: 0 <= hp <= maxHp
        this.hp = Math.clamp(hp, 0.0, this.maxHp);
    }

    public double getMaxHp() {
        return maxHp;
    }

    public void setMaxHp(double maxHp) {
        if (maxHp <= 0) {
            throw new IllegalArgumentException("Max HP phải lớn hơn 0");
        }
        this.maxHp = maxHp;
        if (this.hp > this.maxHp) {
            this.hp = this.maxHp;
        }
    }

    public double getAtk() {
        return atk;
    }

    public void setAtk(double atk) {
        this.atk = Math.max(0.0, atk);
    }

    public double getDef() {
        return def;
    }

    public void setDef(double def) {
        this.def = Math.max(0.0, def);
    }

    public double getSpd() {
        return spd;
    }

    public void setSpd(double spd) {
        this.spd = Math.max(0.0, spd);
    }

    public int getLvl() {
        return lvl;
    }

    public void setLvl(int lvl) {
        this.lvl = Math.max(1, lvl);
    }

    public double getExp() {
        return exp;
    }

    public double getMaxExp() {
        return maxExp;
    }

    public boolean canDoubleJump() {
        return canDoubleJump;
    }

    public double getCoyoteTimer() {
        return coyoteTimer;
    }

    public double getJumpBufferTimer() {
        return jumpBufferTimer;
    }

    public Inventory getInventory() {
        return inventory;
    }
}
