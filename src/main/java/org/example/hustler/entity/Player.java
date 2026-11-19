package org.example.hustler.entity;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.hustler.combat.AttackHitbox;
import org.example.hustler.combat.AttackType;
import org.example.hustler.combat.Combatable;
import org.example.hustler.combat.Hitbox;
import org.example.hustler.item.Inventory;

/**
 * Lớp điều khiển nhân vật chính (Player Controller) trong HUSTler.
 * <p>
 * Nâng cấp toàn diện:
 * 1. Di chuyển tức thời, triệt tiêu hiện tượng trôi quán tính khi dừng phím.
 * 2. Cơ chế Double Jump mượt mà, ổn định khi Level >= 2.
 * 3. Kỹ năng Dash (phím L) lướt nhanh né đòn.
 * 4. Hệ thống Thanh Năng Lượng (Energy Bar) sạc khi nhận đòn hoặc gây sát thương.
 * 5. Hệ thống Combo đa dạng theo tổ hợp phím [W/S] + [J/K/U/I].
 */
public class Player implements Combatable {

    // --- Các hằng số vật lý & Game Feel ---
    public static final double GRAVITY = 1600.0;             // Gia tốc trọng trường (px/s^2)
    public static final double MAX_FALL_SPEED = 850.0;       // Vận tốc rơi tự do tối đa (px/s)
    public static final double JUMP_VELOCITY = 620.0;        // Vận tốc bật nhảy ban đầu (px/s)
    public static final double COYOTE_TIME_MAX = 0.12;       // Dung sai Coyote Time (giây)
    public static final double JUMP_BUFFER_MAX = 0.12;       // Dung sai Jump Buffering (giây)
    public static final double INVINCIBILITY_DURATION = 0.6; // Thời gian bất tử khi trúng đòn (giây)
    public static final double DASH_SPEED = 720.0;           // Tốc độ lướt Dash (px/s)
    public static final double DASH_DURATION = 0.16;         // Thời gian lướt (giây)
    public static final double DASH_COOLDOWN = 0.70;         // Thời gian hồi chiêu Dash (giây)

    // --- Tọa độ & Vật lý ---
    private double x;
    private double y;
    private double vx;
    private double vy;
    private final double width = 42.0;
    private final double height = 64.0;
    private boolean onGround;
    private boolean facingRight;

    // --- Bộ đếm Game Feel Platformer ---
    private double coyoteTimer;
    private double jumpBufferTimer;
    private boolean canDoubleJump;
    private double doubleJumpEffectTimer;

    // --- Kỹ năng Dash (Lướt phím L) ---
    private double dashTimer;
    private double dashCooldownTimer;

    // --- Đóng gói chỉ số nhân vật (Stats) ---
    private double hp;
    private double maxHp;
    private double energy;
    private double maxEnergy;
    private double atk;
    private double def;
    private double spd;
    private int lvl;
    private double exp;
    private double maxExp;

    // --- Combat, Combo & Năng lượng ---
    private double invincibilityTimer;
    private double attackCooldownTimer;
    private AttackHitbox currentAttack;
    private String lastExecutedSkill;
    private double skillBannerTimer;

    // --- Kho đồ ---
    private final Inventory inventory;

    public Player(double startX, double startY) {
        this.x = startX;
        this.y = startY;
        this.vx = 0.0;
        this.vy = 0.0;
        this.onGround = false;
        this.facingRight = true;

        // Khởi tạo Game Feel
        this.coyoteTimer = 0.0;
        this.jumpBufferTimer = 0.0;
        this.canDoubleJump = true;
        this.doubleJumpEffectTimer = 0.0;

        // Dash
        this.dashTimer = 0.0;
        this.dashCooldownTimer = 0.0;

        // Chỉ số khởi tạo: Sinh viên năm 2 Bách Khoa (mở khóa Double Jump)
        this.maxHp = 100.0;
        this.hp = this.maxHp;
        this.maxEnergy = 100.0;
        this.energy = 0.0; // Bắt đầu từ 0 năng lượng, sạc bằng combat
        this.atk = 20.0;
        this.def = 5.0;
        this.spd = 280.0;
        this.lvl = 2; // Level >= 2 đảm bảo kích hoạt Double Jump theo quy tắc
        this.exp = 0.0;
        this.maxExp = 150.0;

        // Combat & Inventory
        this.invincibilityTimer = 0.0;
        this.attackCooldownTimer = 0.0;
        this.currentAttack = null;
        this.lastExecutedSkill = "";
        this.skillBannerTimer = 0.0;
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
        if (coyoteTimer > 0) coyoteTimer -= deltaTime;
        if (jumpBufferTimer > 0) jumpBufferTimer -= deltaTime;
        if (attackCooldownTimer > 0) attackCooldownTimer -= deltaTime;
        if (invincibilityTimer > 0) invincibilityTimer -= deltaTime;
        if (dashCooldownTimer > 0) dashCooldownTimer -= deltaTime;
        if (doubleJumpEffectTimer > 0) doubleJumpEffectTimer -= deltaTime;
        if (skillBannerTimer > 0) skillBannerTimer -= deltaTime;

        // Cập nhật trạng thái Dash
        if (dashTimer > 0) {
            dashTimer -= deltaTime;
            vx = facingRight ? DASH_SPEED : -DASH_SPEED;
            vy = 0.0; // Giữ thăng bằng trên không khi lướt
            invincibilityTimer = Math.max(invincibilityTimer, 0.15); // Bất tử khi đang lướt
        }

        // Cập nhật đòn đánh đang kích hoạt
        if (currentAttack != null) {
            currentAttack.update(deltaTime);
            if (!currentAttack.isActive()) {
                currentAttack = null;
            }
        }

        // 2. Trọng lực & Giới hạn tốc độ rơi (không áp dụng khi đang lướt dash)
        if (!onGround && dashTimer <= 0) {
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

        // Giữ nhân vật trong khung màn hình
        if (x < 15) x = 15;
        if (x + width > 1265) x = 1265 - width;
    }

    /**
     * Di chuyển ngang theo delta-time.
     * Triệt tiêu hoàn toàn độ trôi quán tính khi dừng phím.
     */
    public void moveHorizontal(double direction) {
        if (dashTimer > 0) {
            return; // Khi đang lướt Dash thì không đổi vận tốc ngang thường
        }

        if (direction > 0) {
            vx = spd;
            facingRight = true;
        } else if (direction < 0) {
            vx = -spd;
            facingRight = false;
        } else {
            // Khi người chơi thả phím di chuyển: DỪNG NGAY LẬP TỨC, không trôi trượt
            vx = 0.0;
        }
    }

    /**
     * Kích hoạt cú lướt né đòn (Dash) bằng phím L.
     */
    public boolean triggerDash() {
        if (dashCooldownTimer > 0 || dashTimer > 0 || !isAlive()) {
            return false;
        }
        dashTimer = DASH_DURATION;
        dashCooldownTimer = DASH_COOLDOWN;
        lastExecutedSkill = "Lướt Né Đòn [Dash]";
        skillBannerTimer = 0.6;
        return true;
    }

    /**
     * Lệnh kích hoạt nhảy từ người chơi.
     * Tận dụng Coyote Time và Double Jump ổn định.
     */
    public void triggerJump() {
        if (dashTimer > 0 || !isAlive()) {
            return;
        }

        if (onGround || coyoteTimer > 0) {
            // Nhảy lần 1 hợp lệ từ mặt sàn hoặc trong thời gian Coyote Time
            performGroundJump();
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
        canDoubleJump = true; // Luôn nạp lại Double Jump cho cú nhảy tiếp theo
    }

    private void performDoubleJump() {
        vy = -JUMP_VELOCITY * 0.95; // Cú nhảy thứ 2 có lực 95%
        canDoubleJump = false;      // Tiêu hao lượt nhảy kép
        doubleJumpEffectTimer = 0.25; // Hiển thị vòng sáng nhảy kép
        lastExecutedSkill = "Double Jump!";
        skillBannerTimer = 0.5;
    }

    /**
     * Cập nhật trạng thái chạm đất (sau khi va chạm với sàn/platform).
     */
    public void setOnGround(boolean grounded, double floorY) {
        this.onGround = grounded;
        if (grounded) {
            this.y = floorY - this.height;
            this.vy = 0.0;
            this.coyoteTimer = COYOTE_TIME_MAX; // Nạp lại Coyote Time
            this.canDoubleJump = true;          // Nạp lại Double Jump ngay khi chạm đất
        } else {
            if (vy >= 0 && coyoteTimer <= 0) {
                coyoteTimer = COYOTE_TIME_MAX;
            }
        }
    }

    /**
     * Thực hiện đòn tấn công và tổ hợp combo theo phím chức năng và phím hướng [W/S].
     */
    public AttackHitbox executeComboAttack(boolean upHeld, boolean downHeld, String actionKey) {
        if (attackCooldownTimer > 0 || dashTimer > 0 || !isAlive()) {
            return null;
        }

        AttackType chosenType = null;

        if ("J".equalsIgnoreCase(actionKey)) {
            // Nhóm phím J (Đánh thường & Combo J)
            if (upHeld) {
                chosenType = AttackType.UPPERCUT_W_J;
                vy = -350.0; // Bật nhẹ nhân vật lên theo đòn đánh hất tung
            } else if (downHeld) {
                chosenType = AttackType.LOW_SWEEP_S_J;
            } else {
                chosenType = AttackType.NORMAL_J;
            }
        } else if ("K".equalsIgnoreCase(actionKey)) {
            // Nhóm phím K (Đánh mạnh & Combo K)
            if (upHeld) {
                chosenType = AttackType.AERIAL_SLAM_W_K;
            } else if (downHeld) {
                chosenType = AttackType.GROUND_QUAKE_S_K;
            } else {
                chosenType = AttackType.HEAVY_K;
            }
        } else if ("U".equalsIgnoreCase(actionKey)) {
            // Nhóm phím U (Ultimate thường: Tốn 50 Năng lượng)
            if (energy < 50.0) {
                lastExecutedSkill = "Cần 50 Năng Lượng cho [U]!";
                skillBannerTimer = 0.8;
                return null;
            }
            energy -= 50.0;
            if (upHeld) {
                chosenType = AttackType.HEAVEN_PILLAR_W_U;
            } else if (downHeld) {
                chosenType = AttackType.GROUND_WAVE_S_U;
            } else {
                chosenType = AttackType.ULTIMATE_U;
            }
        } else if ("I".equalsIgnoreCase(actionKey)) {
            // Nhóm phím I (Super Ultimate tối thượng: Tốn 100 Năng lượng)
            if (energy < 100.0) {
                lastExecutedSkill = "Năng lượng chưa đầy 100% cho [I]!";
                skillBannerTimer = 0.8;
                return null;
            }
            energy = 0.0; // Tiêu thụ toàn bộ năng lượng
            if (upHeld) {
                chosenType = AttackType.SUPER_AERIAL_W_I;
            } else if (downHeld) {
                chosenType = AttackType.SUPER_BARRIER_S_I;
            } else {
                chosenType = AttackType.SUPER_ULTIMATE_I;
            }
        }

        if (chosenType == null) {
            return null;
        }

        // Thiết lập thời gian hồi chiêu theo loại chiêu thức
        attackCooldownTimer = chosenType.getCooldown();
        lastExecutedSkill = chosenType.getSkillName();
        skillBannerTimer = 0.8;

        // Tính toán vị trí hitbox theo hướng nhân vật
        double attackW = chosenType.getWidth();
        double attackH = chosenType.getHeight();
        double attackX = facingRight ? (x + width - 6.0) : (x - attackW + 6.0);
        double attackY = y + (height / 2.0) - (attackH / 2.0);

        // Đòn quét thấp hoặc đập đất đặt sát chân
        if (chosenType == AttackType.LOW_SWEEP_S_J || chosenType == AttackType.GROUND_QUAKE_S_K || chosenType == AttackType.GROUND_WAVE_S_U) {
            attackY = y + height - attackH;
        }

        currentAttack = new AttackHitbox(chosenType, new Hitbox(attackX, attackY, attackW, attackH), atk, facingRight);
        return currentAttack;
    }

    // --- Cài đặt Interface Combatable & Tích Lũy Năng Lượng ---

    @Override
    public void takeDamage(double incomingDamage, double knockbackX, double knockbackY) {
        if (!isAlive() || isInvincible()) {
            return;
        }

        double damageTaken = Math.max(1.0, incomingDamage - def);
        setHp(hp - damageTaken);

        // Kích hoạt bất tử tạm thời (i-frames) và bị knockback
        this.invincibilityTimer = INVINCIBILITY_DURATION;
        this.vx = knockbackX;
        this.vy = knockbackY;
        this.onGround = false;

        // SẠC NĂNG LƯỢNG KHI DÍNH ĐÒN: Tích lũy tỉ lệ thuận với sát thương nhận vào
        addEnergy(damageTaken * 0.5 + 4.0);
    }

    /**
     * Nạp năng lượng khi gây sát thương hoặc dính đòn (giới hạn [0, maxEnergy]).
     */
    public void addEnergy(double amount) {
        if (amount <= 0 || !isAlive()) {
            return;
        }
        this.energy = Math.max(0.0, Math.min(this.energy + amount, this.maxEnergy));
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

    // --- Hồi máu & Level Up ---

    public void heal(double amount) {
        if (amount > 0 && isAlive()) {
            setHp(this.hp + amount);
        }
    }

    public void addExp(double amount) {
        if (amount <= 0) return;
        this.exp += amount;
        while (this.exp >= this.maxExp) {
            levelUp();
        }
    }

    private void levelUp() {
        this.exp -= this.maxExp;
        this.lvl++;
        this.maxExp *= 1.4;
        this.maxHp += 20.0;
        this.atk += 6.0;
        this.def += 3.0;
        this.spd += 10.0;
        this.hp = this.maxHp;
        this.lastExecutedSkill = "LEVEL UP! CẤP " + this.lvl;
        this.skillBannerTimer = 1.2;
    }

    // --- Hiển thị đồ họa (Canvas Rendering) ---

    public void render(GraphicsContext gc) {
        if (!isAlive()) {
            gc.setFill(Color.web("#555566"));
            gc.fillRect(x, y + height - 16, width, 16);
            return;
        }

        // Hiệu ứng bóng mờ khi Dash
        if (dashTimer > 0) {
            gc.setFill(Color.color(0.2, 0.8, 1.0, 0.35));
            double shadowX = facingRight ? x - 24 : x + 24;
            gc.fillRoundRect(shadowX, y, width, height, 8, 8);
        }

        // Hiệu ứng vòng sáng Double Jump
        if (doubleJumpEffectTimer > 0) {
            gc.setStroke(Color.web("#50E3C2"));
            gc.setLineWidth(2.5);
            gc.strokeOval(x - 8, y + height - 10, width + 16, 12);
        }

        // Hiệu ứng nhấp nháy i-frames
        if (isInvincible() && dashTimer <= 0 && ((int) (invincibilityTimer * 20) % 2 == 0)) {
            return;
        }

        // 1. Thân nhân vật
        gc.setFill(Color.web("#2980B9"));
        gc.fillRoundRect(x, y, width, height, 8, 8);

        // Mặt và mắt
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

        // Viền
        gc.setStroke(Color.web("#1B4F72"));
        gc.setLineWidth(1.5);
        gc.strokeRoundRect(x, y, width, height, 8, 8);

        // 2. Thanh máu mini trên đầu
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

        // 3. Tên chiêu thức vừa xuất chiêu trên đầu nhân vật
        if (skillBannerTimer > 0 && !lastExecutedSkill.isEmpty()) {
            gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 13));
            gc.setFill(Color.web("#FFEAA7"));
            gc.fillText(lastExecutedSkill, x - 18, y - 24);
        }

        // 4. Vẽ đòn đánh nếu đang hoạt động
        if (currentAttack != null && currentAttack.isActive()) {
            currentAttack.render(gc);
        }
    }

    // --- Getters & Setters ---

    public double getX() { return x; }
    public void setX(double x) { this.x = x; }

    public double getY() { return y; }
    public void setY(double y) { this.y = y; }

    public double getVx() { return vx; }
    public void setVx(double vx) { this.vx = vx; }

    public double getVy() { return vy; }
    public void setVy(double vy) { this.vy = vy; }

    public double getWidth() { return width; }
    public double getHeight() { return height; }

    public boolean isOnGround() { return onGround; }
    public boolean isFacingRight() { return facingRight; }
    public void setFacingRight(boolean facingRight) { this.facingRight = facingRight; }

    public double getHp() { return hp; }
    public void setHp(double hp) { this.hp = Math.max(0.0, Math.min(hp, this.maxHp)); }

    public double getMaxHp() { return maxHp; }
    public void setMaxHp(double maxHp) {
        if (maxHp <= 0) throw new IllegalArgumentException("Max HP phải lớn hơn 0");
        this.maxHp = maxHp;
        if (this.hp > this.maxHp) this.hp = this.maxHp;
    }

    public double getEnergy() { return energy; }
    public double getMaxEnergy() { return maxEnergy; }

    public double getAtk() { return atk; }
    public void setAtk(double atk) { this.atk = Math.max(0.0, atk); }

    public double getDef() { return def; }
    public void setDef(double def) { this.def = Math.max(0.0, def); }

    public double getSpd() { return spd; }
    public void setSpd(double spd) { this.spd = Math.max(0.0, spd); }

    public int getLvl() { return lvl; }
    public void setLvl(int lvl) { this.lvl = Math.max(1, lvl); }

    public double getExp() { return exp; }
    public double getMaxExp() { return maxExp; }

    public boolean canDoubleJump() { return canDoubleJump; }
    public double getCoyoteTimer() { return coyoteTimer; }
    public double getJumpBufferTimer() { return jumpBufferTimer; }

    public boolean isDashing() { return dashTimer > 0; }
    public double getDashCooldownTimer() { return dashCooldownTimer; }

    public Inventory getInventory() { return inventory; }
    public AttackHitbox getCurrentAttack() { return currentAttack; }
    public String getLastExecutedSkill() { return lastExecutedSkill; }
}
