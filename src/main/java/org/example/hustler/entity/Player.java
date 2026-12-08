package org.example.hustler.entity;

import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import org.example.hustler.combat.AttackHitbox;
import org.example.hustler.combat.AttackType;
import org.example.hustler.combat.Combatable;
import org.example.hustler.combat.Hitbox;
import org.example.hustler.graphics.PlayerFallbackRenderer;
import org.example.hustler.item.Inventory;
import org.example.hustler.world.Platform;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * Lớp điều khiển nhân vật chính (Player Controller) trong HUSTler.
 * <p>
 * Tính năng nổi bật:
 * 1. Hoạt ảnh Dash bóng mờ (Phantom Afterimages) xé gió tốc độ cao.
 * 2. Chiêu [U] và các combo [W+U] / [U+W] KHÔNG CẦN TIÊU TỐN NỘI NĂNG (sử dụng mượt mà bất kể thứ tự bấm phím).
 * 3. Hỗ trợ đầy đủ tổ hợp chiêu thức đa hướng [W/S] + [J/K/U/I].
 */
public class Player extends Entity implements Combatable {

    // --- Các hằng số vật lý & Game Feel ---
    public static final double GRAVITY = 1600.0;             // Gia tốc trọng trường (px/s^2)
    public static final double MAX_FALL_SPEED = 850.0;       // Vận tốc rơi tự do tối đa (px/s)
    public static final double JUMP_VELOCITY = 620.0;        // Vận tốc bật nhảy ban đầu (px/s)
    public static final double COYOTE_TIME_MAX = 0.12;       // Dung sai Coyote Time (giây)
    public static final double JUMP_BUFFER_MAX = 0.12;       // Dung sai Jump Buffering (giây)
    public static final double INVINCIBILITY_DURATION = 0.6; // Thời gian bất tử khi trúng đòn (giây)
    public static final double DASH_SPEED = 740.0;           // Tốc độ lướt Dash (px/s)
    public static final double DASH_DURATION = 0.18;         // Thời gian lướt (giây)
    public static final double DASH_COOLDOWN = 0.65;         // Hồi chiêu Dash được nâng lên 0.65s (vừa vặn, có nhịp hồi)

    // --- Trạng thái mặt đất & Hướng nhìn ---
    private boolean onGround;
    private boolean facingRight;

    // --- Bộ đếm Game Feel Platformer ---
    private double coyoteTimer;
    private double jumpBufferTimer;
    private boolean canDoubleJump;
    private boolean canAirUppercut;
    private double doubleJumpEffectTimer;

    // --- Kỹ năng Dash & Hoạt ảnh bóng mờ cao cấp ---
    private double dashTimer;
    private double dashCooldownTimer;
    private double dashGhostSpawnTimer;
    private double dashBurstX;
    private double dashBurstY;
    private double dashBurstTimer;
    private final List<DashGhost> dashGhosts = new ArrayList<>();

    // Lớp dữ liệu quản lý bóng mờ ma ảnh khi Dash (render bởi PlayerFallbackRenderer)
    public static class DashGhost {
        final double x, y, width, height;
        final boolean facingRight;
        double life;
        final double maxLife = 0.28;

        DashGhost(double x, double y, double width, double height, boolean facingRight) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.facingRight = facingRight;
            this.life = maxLife;
        }

        void update(double dt) {
            life -= dt;
        }

        public double getX() { return x; }
        public double getY() { return y; }
        public double getWidth() { return width; }
        public double getHeight() { return height; }
        public boolean isFacingRight() { return facingRight; }
        public double getAlpha() { return Math.max(0.0, life / maxLife); }
    }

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
    private final List<AttackHitbox> activeAttacks = new ArrayList<>();
    private String lastExecutedSkill;
    private double skillBannerTimer;

    // Chuỗi combo 3 đòn của phím J trên mặt đất
    private int normalComboStep = 0;
    private double normalComboResetTimer = 0.0;

    // Mục tiêu tự động ngắm (Auto-Aim Target) cho đòn ném xa phím K
    private Combatable nearestTarget = null;

    // --- Cơ chế Đỡ đòn (Guard / Block bằng phím S — Lớp Khiên có Độ Bền cao, không cooldown) ---
    public static final double SHIELD_MAX_HP_RATIO = 1.00;         // Khiên chịu tối đa 100% Max HP (~4-5 đòn Boss / 6-8 đòn quái thường)
    public static final double SHIELD_REGEN_DELAY = 0.0;           // Không độ trễ hồi phục khiên sau khi hạ khiên
    public static final double SHIELD_REGEN_RATE_RATIO = 0.35;     // Hồi nhanh 35% MaxShield/s khi không bật khiên (~2.85s hồi đầy từ 0)
    public static final double SHIELD_BREAK_COOLDOWN = 0.0;        // Bỏ hoàn toàn cooldown khóa phím [S] khi vỡ khiên
    public static final double SHIELD_BREAK_STUN_DURATION = 0.50;  // Khựng ngắn 0.5s khi vỡ khiên (Guard Break)
    public static final double SHIELD_STUN_BLOCK_COST = 10.0;      // Chặn hiệu ứng choáng thuần (VD: vòng while(true)) tốn 10 độ bền khiên
    public static final double BLOCK_INVINCIBILITY_DURATION = 0.22;// i-frame ngắn giữa các hit liên tiếp khi giữ khiên

    private boolean blocking;
    private double blockSparkTimer;
    private double maxShieldHp;
    private double shieldHp;
    private double shieldRegenDelayTimer;
    private double shieldBreakTimer;
    private boolean shieldBroken;
    private double lastShieldAbsorbed;
    private boolean shieldJustBroke;
    private boolean stunJustBlocked;

    // --- Hiệu ứng khống chế (Crowd Control: Làm chậm / Choáng / Khóa chân / Đẩy lùi từ Boss & Hazard) ---
    private double slowTimer = 0.0;
    private double slowFactor = 1.0;
    private double stunTimer = 0.0;
    private double rootTimer = 0.0;
    private double knockbackVx = 0.0;
    private double knockbackTimer = 0.0;

    // --- Tương thích phòng TV3 (trọng lực theo phòng, năm học, tín chỉ, hoạt ảnh cận chiến) ---
    private boolean gravityEnabled = false;
    private double platformDropTimer = 0.0;
    private double attackAnimTimer = 0.0;
    private int studentYear = 1;
    private int creditsEarned = 0;

    // --- Kho đồ ---
    private final Inventory inventory;

    public Player(double startX, double startY) {
        super(startX, startY, 42.0, 64.0);
        this.onGround = false;
        this.facingRight = true;

        // Game Feel
        this.coyoteTimer = 0.0;
        this.jumpBufferTimer = 0.0;
        this.canDoubleJump = true;
        this.canAirUppercut = true;
        this.doubleJumpEffectTimer = 0.0;

        // Dash
        this.dashTimer = 0.0;
        this.dashCooldownTimer = 0.0;
        this.dashGhostSpawnTimer = 0.0;
        this.dashBurstTimer = 0.0;

        // Chỉ số khởi tạo: Sinh viên năm 2 Bách Khoa
        this.maxHp = 100.0;
        this.hp = this.maxHp;
        this.maxEnergy = 100.0;
        this.energy = 100.0; // Khởi tạo 100% năng lượng để người chơi trải nghiệm ngay các chiêu thức [I], [I+W], [I+S]
        this.atk = 20.0;
        this.def = 5.0;
        this.spd = 350.0; // Tăng tốc độ di chuyển nhanh nhạy hơn (350 px/s)
        this.lvl = 2; // Level >= 2 mở khóa Double Jump
        this.exp = 0.0;
        this.maxExp = 150.0;

        // Combat & Inventory
        this.invincibilityTimer = 0.0;
        this.attackCooldownTimer = 0.0;
        this.currentAttack = null;
        this.lastExecutedSkill = "";
        this.skillBannerTimer = 0.0;
        this.maxShieldHp = computeMaxShieldHp(this.maxHp);
        this.shieldHp = this.maxShieldHp;
        this.shieldRegenDelayTimer = 0.0;
        this.shieldBreakTimer = 0.0;
        this.shieldBroken = false;
        this.lastShieldAbsorbed = 0.0;
        this.shieldJustBroke = false;
        this.stunJustBlocked = false;
        this.inventory = new Inventory();
    }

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
        if (dashBurstTimer > 0) dashBurstTimer -= deltaTime;
        if (blockSparkTimer > 0) blockSparkTimer -= deltaTime;
        updateShieldTimers(deltaTime);
        if (slowTimer > 0) {
            slowTimer = Math.max(0.0, slowTimer - deltaTime);
            if (slowTimer <= 0.0) {
                slowFactor = 1.0;
            }
        }
        if (stunTimer > 0) {
            stunTimer = Math.max(0.0, stunTimer - deltaTime);
            blocking = false;
        }
        if (rootTimer > 0) {
            rootTimer = Math.max(0.0, rootTimer - deltaTime);
        }
        if (platformDropTimer > 0) {
            platformDropTimer = Math.max(0.0, platformDropTimer - deltaTime);
        }
        if (knockbackTimer > 0) {
            double kbStepDt = Math.min(deltaTime, knockbackTimer);
            x += knockbackVx * kbStepDt;
            knockbackVx *= Math.max(0.0, 1.0 - 4.0 * kbStepDt);
            knockbackTimer = Math.max(0.0, knockbackTimer - deltaTime);
            if (knockbackTimer <= 0.0) {
                knockbackVx = 0.0;
            }
        }

        // 2. Cập nhật Dash
        if (dashTimer > 0) {
            dashTimer -= deltaTime;
            vx = facingRight ? DASH_SPEED : -DASH_SPEED;
            vy = 0.0;
            invincibilityTimer = Math.max(invincibilityTimer, 0.15);

            dashGhostSpawnTimer -= deltaTime;
            if (dashGhostSpawnTimer <= 0) {
                dashGhosts.add(new DashGhost(x, y, width, height, facingRight));
                dashGhostSpawnTimer = 0.035;
            }
        } else if (isStunned() || isRooted() || isActionLocked()) {
            vx = 0.0; // Khóa hoàn toàn di chuyển ngang khi bị choáng, trói chân hoặc đang tung chiêu U, I, J
        }

        // Cập nhật bóng mờ Dash
        Iterator<DashGhost> ghostIter = dashGhosts.iterator();
        while (ghostIter.hasNext()) {
            DashGhost ghost = ghostIter.next();
            ghost.update(deltaTime);
            if (ghost.life <= 0) {
                ghostIter.remove();
            }
        }

        // Cập nhật tất cả đòn đánh & phi tiêu đang kích hoạt
        Iterator<AttackHitbox> attackIterator = activeAttacks.iterator();
        while (attackIterator.hasNext()) {
            AttackHitbox atk = attackIterator.next();
            atk.update(deltaTime);
            if (!atk.isActive()) {
                attackIterator.remove();
            }
        }
        if (currentAttack != null && !currentAttack.isActive()) {
            currentAttack = null;
        }

        // Cập nhật bộ đếm reset combo J
        if (normalComboResetTimer > 0) {
            normalComboResetTimer -= deltaTime;
            if (normalComboResetTimer <= 0) {
                normalComboStep = 0;
            }
        }

        // 3. Trọng lực & Giới hạn tốc độ rơi
        if (!onGround && dashTimer <= 0) {
            vy += GRAVITY * deltaTime;
            if (vy > MAX_FALL_SPEED) {
                vy = MAX_FALL_SPEED;
            }
        }

        // 4. Jump Buffering
        if (onGround && jumpBufferTimer > 0 && !isStunned() && !isActionLocked()) {
            performGroundJump();
            jumpBufferTimer = 0.0;
        }

        // 5. Cập nhật tọa độ
        x += vx * deltaTime;
        y += vy * deltaTime;

        if (x < 15) x = 15;
        if (x + width > 1265) x = 1265 - width;
        if (y < 12) {
            y = 12;
            if (vy < 0) {
                vy = 0; // Chặn chạm trần phòng, ngăn bay mất khỏi đỉnh màn hình
            }
        }
    }

    public void moveHorizontal(double direction) {
        if (dashTimer > 0 || isStunned() || isActionLocked()) {
            return;
        }

        double effectiveSpeed = isSlowed() ? (spd * slowFactor) : spd;
        if (direction > 0) {
            vx = blocking ? (effectiveSpeed * 0.35) : effectiveSpeed;
            facingRight = true;
        } else if (direction < 0) {
            vx = blocking ? (-effectiveSpeed * 0.35) : -effectiveSpeed;
            facingRight = false;
        } else {
            vx = 0.0; // Dừng ngay lập tức, không trôi trượt
        }
    }

    public boolean triggerDash() {
        if (dashCooldownTimer > 0 || dashTimer > 0 || isStunned() || isActionLocked() || !isAlive()) {
            return false;
        }
        if (this.blocking) {
            this.blocking = false; // Hủy đỡ đòn khi dash
        }
        dashTimer = DASH_DURATION;
        dashCooldownTimer = DASH_COOLDOWN;
        dashGhostSpawnTimer = 0.0;
        vx = facingRight ? DASH_SPEED : -DASH_SPEED;
        vy = 0.0;
        invincibilityTimer = Math.max(invincibilityTimer, 0.15);

        dashBurstX = facingRight ? x : x + width;
        dashBurstY = y + (height / 2.0);
        dashBurstTimer = 0.22;

        lastExecutedSkill = "Lướt Né Đòn [Dash]";
        skillBannerTimer = 0.6;
        return true;
    }

    public void triggerJump() {
        if (dashTimer > 0 || isStunned() || isActionLocked() || !isAlive()) {
            return;
        }

        if (onGround || coyoteTimer > 0) {
            performGroundJump();
        } else if (lvl >= 2 && canDoubleJump) {
            performDoubleJump();
        } else {
            jumpBufferTimer = JUMP_BUFFER_MAX;
        }
    }

    private void performGroundJump() {
        vy = -JUMP_VELOCITY;
        onGround = false;
        coyoteTimer = 0.0;
        canDoubleJump = true;
        canAirUppercut = true;
    }

    private void performDoubleJump() {
        vy = -JUMP_VELOCITY * 0.95;
        canDoubleJump = false;
        canAirUppercut = true;
        doubleJumpEffectTimer = 0.25;
        lastExecutedSkill = "Double Jump!";
        skillBannerTimer = 0.5;
    }

    public void setOnGround(boolean grounded, double floorY) {
        boolean wasOnGround = this.onGround;
        this.onGround = grounded;
        if (grounded) {
            this.y = floorY - this.height;
            this.vy = 0.0;
            this.coyoteTimer = COYOTE_TIME_MAX;
            this.canDoubleJump = true;
            this.canAirUppercut = true;
        } else if (wasOnGround && vy >= 0) {
            // Chỉ cấp Coyote Time ĐÚNG 1 LẦN khi vừa bước hụt khỏi mép sàn/bục,
            // tuyệt đối không nạp lại khi nhân vật đang rơi giữa không trung.
            this.coyoteTimer = COYOTE_TIME_MAX;
        }
    }

    /**
     * Xóa Coyote Time ngay lập tức (dùng khi chủ động tụt khỏi bục hoặc bị hất tung).
     */
    public void clearCoyoteTimer() {
        this.coyoteTimer = 0.0;
    }

    /**
     * Thực hiện đòn tấn công và tổ hợp combo.
     * <p>
     * Hỗ trợ chuẩn xác cơ chế: Bấm phím tấn công (U/I/J/K) TRƯỚC, rồi bấm phím di chuyển (W/S) SAU
     * để biến chuyển (Branch/Morph) chiêu thức thành Combo uy lực ([U+W] Thiên Trụ Khí, [U+S] Hải Triều...).
     * Đồng thời vẫn hỗ trợ giữ sẵn W/S rồi bấm U/I/J/K.
     */
    /**
     * Thực hiện đòn tấn công và kỹ năng của nhân vật.
     * <p>
     * CẬP NHẬT THEO ĐẶC TẢ CHIẾN ĐẤU MỚI:
     * - K: Ném xa (auto-aim khóa mục tiêu gần nhất, sát thương nhỏ).
     * - Trên mặt đất:
     *   + J: Đánh thường chuỗi 3 đòn liên hoàn, đòn thứ 3 (Finisher) gây nhiều sát thương hơn.
     *   + S: Đỡ đòn (khiên tròn 360 độ bao quanh bán kính 1 thằng người ~64px).
     *   + U: Sát thương diện rộng quanh nhân vật (bán kính 1/4 khung hình ~180px, làm chậm 50%).
     *   + I: Chưởng lực dài 2.5 người (~160px), tiêu tốn 100% nội năng, sát thương lớn + làm choáng.
     * - Trên không:
     *   + J: Đá xoáy 1 vòng 360 độ (Aerial Spin Kick).
     * - Khi ra bất kỳ đòn đánh nào sẽ tự động thoát trạng thái đỡ đòn (tránh kẹt khiên).
     */
    public AttackHitbox executeComboAttack(boolean upHeld, boolean downHeld, String actionKey) {
        if (dashTimer > 0 || isStunned() || isActionLocked() || !isAlive()) {
            return null;
        }

        // Khi ở trên không (không đứng trên sàn), CHỈ được phép thi triển phím J (đá xoáy) và phím K (bắn thường auto-aim), chặn tất cả các chiêu khác
        if (!onGround && !"J".equalsIgnoreCase(actionKey) && !"K".equalsIgnoreCase(actionKey)) {
            return null;
        }

        // Bất kỳ khi nào bấm chiêu thức, lập tức hủy trạng thái đỡ đòn
        if (this.blocking) {
            this.blocking = false;
        }

        if (attackCooldownTimer > 0) {
            return null;
        }

        AttackType chosenType = null;
        double attackW = 0.0;
        double attackH = 0.0;
        double attackX = 0.0;
        double attackY = 0.0;
        double projVx = 0.0;
        double projVy = 0.0;

        if ("J".equalsIgnoreCase(actionKey)) {
            if (!onGround) {
                // Trên không: J: đá xoáy 1 vòng 360 độ
                chosenType = AttackType.AERIAL_SPIN_J;
                attackW = 96.0;
                attackH = 80.0;
                attackX = x + (width / 2.0) - (attackW / 2.0);
                attackY = y + (height / 2.0) - (attackH / 2.0);
            } else {
                // Trên mặt đất: J: đánh thường, mỗi đòn thứ 3 sẽ gây nhiều sát thương hơn
                normalComboResetTimer = 0.8;
                if (normalComboStep == 0) {
                    chosenType = AttackType.NORMAL_J;
                    normalComboStep = 1;
                } else if (normalComboStep == 1) {
                    chosenType = AttackType.NORMAL_J_2;
                    normalComboStep = 2;
                } else {
                    chosenType = AttackType.NORMAL_J_3;
                    normalComboStep = 0;
                }
                attackW = chosenType.getWidth();
                attackH = chosenType.getHeight();
                attackX = facingRight ? (x + width - 6.0) : (x - attackW + 6.0);
                attackY = y + (height / 2.0) - (attackH / 2.0);
            }
        } else if ("K".equalsIgnoreCase(actionKey)) {
            // K: Bắn Auto-Aim (khóa mục tiêu, tốc độ cao 750 px/s, đạn homing)
            chosenType = AttackType.RANGED_THROW_K;
            attackW = 24.0;
            attackH = 24.0;
            attackX = x + (width / 2.0) - 12.0;
            attackY = y + (height / 2.0) - 12.0;

            double projSpeed = 750.0;
            if (nearestTarget != null && nearestTarget.isAlive()) {
                double targetCenterX = nearestTarget.getHitbox().x() + (nearestTarget.getHitbox().width() / 2.0);
                double targetCenterY = nearestTarget.getHitbox().y() + (nearestTarget.getHitbox().height() / 2.0);
                double dx = targetCenterX - attackX;
                double dy = targetCenterY - attackY;
                double len = Math.hypot(dx, dy);
                if (len > 1e-4) {
                    projVx = (dx / len) * projSpeed;
                    projVy = (dy / len) * projSpeed;
                    facingRight = (dx >= 0);
                } else {
                    projVx = (facingRight ? 1.0 : -1.0) * projSpeed;
                    projVy = 0.0;
                }
            } else {
                projVx = (facingRight ? 1.0 : -1.0) * projSpeed;
                projVy = 0.0;
            }
        } else if ("U".equalsIgnoreCase(actionKey)) {
            // U: Sát thương diện rộng (hình tròn quanh nhân vật, bán kính 1/4 khung hình ~180px, làm chậm 50%)
            chosenType = AttackType.ULTIMATE_U;
            double radius = 180.0;
            double diameter = radius * 2.0;
            attackW = diameter;
            attackH = diameter;
            attackX = (x + width / 2.0) - radius;
            attackY = (y + height / 2.0) - radius;
        } else if ("I".equalsIgnoreCase(actionKey)) {
            // I (tiêu hao toàn bộ lượng nội năng): Chưởng lực 1 đoạn khoảng 2.5 thằng người (~160px), sát thương lớn + làm choáng
            if (energy < 100.0) {
                lastExecutedSkill = "Cần đủ 100% Năng lượng cho [I]!";
                skillBannerTimer = 0.8;
                return null;
            }
            energy = 0.0;
            chosenType = AttackType.SUPER_ULTIMATE_I;
            attackW = 160.0;
            attackH = 80.0;
            attackX = facingRight ? (x + width - 6.0) : (x - attackW + 6.0);
            attackY = y + (height / 2.0) - (attackH / 2.0);
        }

        if (chosenType == null) {
            return null;
        }

        attackCooldownTimer = chosenType.getCooldown();
        lastExecutedSkill = chosenType.getSkillName();
        skillBannerTimer = 0.85;

        if (chosenType.isRanged()) {
            currentAttack = new AttackHitbox(chosenType, new Hitbox(attackX, attackY, attackW, attackH), atk, facingRight, projVx, projVy, true);
            if (chosenType == AttackType.RANGED_THROW_K && nearestTarget != null && nearestTarget.isAlive()) {
                currentAttack.setHomingTarget(nearestTarget);
            }
        } else {
            this.vx = 0.0; // Khóa đứng yên ngay lập tức khi tung chiêu U, I hoặc đánh thường J
            currentAttack = new AttackHitbox(chosenType, new Hitbox(attackX, attackY, attackW, attackH), atk, facingRight);
        }
        activeAttacks.add(currentAttack);
        return currentAttack;
    }

    public boolean isAttacking() {
        return (currentAttack != null && currentAttack.isActive()) || attackAnimTimer > 0.0;
    }

    public boolean isCastingSkillU() {
        return activeAttacks.stream().anyMatch(a -> a.isActive() && a.getType() == AttackType.ULTIMATE_U);
    }

    public boolean isCastingSkillI() {
        return activeAttacks.stream().anyMatch(a -> a.isActive() && a.getType() == AttackType.SUPER_ULTIMATE_I);
    }

    public boolean isNormalAttacking() {
        return activeAttacks.stream().anyMatch(a -> a.isActive() && (
                a.getType() == AttackType.NORMAL_J
                || a.getType() == AttackType.NORMAL_J_2
                || a.getType() == AttackType.NORMAL_J_3
                || a.getType() == AttackType.AERIAL_SPIN_J
        ));
    }

    /**
     * Trả về true khi nhân vật đang bị khóa hoàn toàn thao tác (đang dùng U, I hoặc đánh thường J).
     */
    public boolean isActionLocked() {
        return isCastingSkillU() || isCastingSkillI() || isNormalAttacking();
    }

    // --- Cài đặt Interface Combatable & Tích Lũy Năng Lượng ---

    /**
     * Quá tải 1 tham số giúp các Boss / Hazard của TV3 gây sát thương trực tiếp (không knockback).
     */
    public double takeDamage(double incomingDamage) {
        return takeDamage(incomingDamage, 0.0, 0.0);
    }

    @Override
    public double takeDamage(double incomingDamage, double knockbackX, double knockbackY) {
        if (!isAlive() || isInvincible() || incomingDamage <= 0.0) {
            return 0.0;
        }

        // ĐỠ ĐÒN [S]: Lớp Khiên năng lượng hấp thụ sát thương theo độ bền (Shield HP) cho đến khi vỡ khiên
        if (isBlocking() && !shieldBroken && shieldHp > 0.0) {
            this.shieldRegenDelayTimer = SHIELD_REGEN_DELAY;
            this.blockSparkTimer = 0.25;

            if (incomingDamage < shieldHp) {
                // Khiên hấp thụ trọn vẹn sát thương: KHÔNG mất HP, KHÔNG rời mặt đất, giữ nguyên trạng thái đỡ đòn!
                this.shieldHp -= incomingDamage;
                this.lastShieldAbsorbed = incomingDamage;
                this.invincibilityTimer = BLOCK_INVINCIBILITY_DURATION;

                // Giảm 80% lực đẩy ngang nhưng giữ chắc chân trên sàn (tuyệt đối không gán onGround = false)
                if (Math.abs(knockbackX) > 1e-3) {
                    this.vx = knockbackX * 0.20;
                    this.knockbackVx = knockbackX * 0.20;
                    this.knockbackTimer = Math.max(this.knockbackTimer, 0.12);
                }

                // Thưởng năng lượng phản đòn khi đỡ đòn thành công
                addEnergy(Math.min(18.0, incomingDamage * 0.45 + 6.0));
                return 0.0;
            } else {
                // VỠ KHIÊN (Guard Break): sát thương vượt quá độ bền khiên còn lại!
                double absorbed = this.shieldHp;
                double overflow = Math.max(0.0, incomingDamage - absorbed);
                this.lastShieldAbsorbed = absorbed;
                triggerShieldBreak();

                // Phần sát thương tràn (nếu dư): giảm 50% và qua 50% giáp (tối thiểu 35% phần giảm)
                double hpDamageTaken = 0.0;
                if (overflow > 0.0) {
                    double reducedOverflow = overflow * 0.50;
                    double minOverflow = Math.max(1.0, reducedOverflow * 0.35);
                    hpDamageTaken = Math.max(minOverflow, reducedOverflow - def * 0.5);
                    setHp(hp - hpDamageTaken);
                }

                this.invincibilityTimer = INVINCIBILITY_DURATION;
                this.vx = knockbackX * 0.55;
                this.vy = knockbackY * 0.45;
                if (knockbackY < -1.0) {
                    this.onGround = false;
                    this.coyoteTimer = 0.0;
                }

                addEnergy(absorbed * 0.25 + hpDamageTaken * 0.5 + 5.0);
                return hpDamageTaken;
            }
        }

        // Không bật khiên: trừ giáp nhưng giữ sàn tối thiểu 35% sát thương gốc (giáp giảm tối đa 65%, không bị ép về -1 ở cuối game)
        this.lastShieldAbsorbed = 0.0;
        double minUnblockedDamage = Math.max(1.0, incomingDamage * 0.35);
        double damageTaken = Math.max(minUnblockedDamage, incomingDamage - def);
        setHp(hp - damageTaken);

        this.invincibilityTimer = INVINCIBILITY_DURATION;
        this.vx = knockbackX;
        this.vy = knockbackY;
        if (knockbackY < -1.0) {
            this.onGround = false;
            this.coyoteTimer = 0.0;
        }

        addEnergy(damageTaken * 0.5 + 5.0);
        return damageTaken;
    }

    public void addEnergy(double amount) {
        if (amount <= 0 || !isAlive()) {
            return;
        }
        this.energy = Math.max(0.0, Math.min(this.energy + amount, this.maxEnergy));
    }

    @Override
    public boolean isInvincible() {
        return invincibilityTimer > 0 || dashTimer > 0;
    }

    @Override
    public Hitbox getHitbox() {
        return new Hitbox(x, y, width, height);
    }

    @Override
    public boolean isAlive() {
        return hp > 0;
    }

    public boolean isDead() {
        return !isAlive();
    }

    public double getCenterX() {
        return x + width * 0.5;
    }

    public double getCenterY() {
        return y + height * 0.5;
    }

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
        this.def += 1.5;
        this.spd += 10.0;
        this.hp = this.maxHp;
        this.maxShieldHp = computeMaxShieldHp(this.maxHp);
        this.shieldHp = this.maxShieldHp;
        this.shieldBroken = false;
        this.shieldBreakTimer = 0.0;
        this.lastExecutedSkill = "LEVEL UP! CẤP " + this.lvl;
        this.skillBannerTimer = 1.2;
    }

    private static double computeMaxShieldHp(double maxHpValue) {
        return Math.max(20.0, Math.round(maxHpValue * SHIELD_MAX_HP_RATIO));
    }

    private void syncMaxShieldHp(boolean refillBonus) {
        double newMax = computeMaxShieldHp(this.maxHp);
        double delta = newMax - this.maxShieldHp;
        this.maxShieldHp = newMax;
        if (refillBonus && delta > 0 && !shieldBroken) {
            this.shieldHp = Math.min(this.maxShieldHp, this.shieldHp + delta);
        } else {
            this.shieldHp = Math.min(this.shieldHp, this.maxShieldHp);
        }
    }

    private void updateShieldTimers(double deltaTime) {
        if (deltaTime <= 0.0) {
            return;
        }
        if (shieldBroken) {
            this.blocking = false;
            this.shieldBreakTimer = Math.max(0.0, this.shieldBreakTimer - deltaTime);
            if (this.shieldBreakTimer <= 0.0) {
                this.shieldBroken = false;
                this.shieldHp = Math.max(1.0, Math.round(this.maxShieldHp * 0.50));
                this.shieldRegenDelayTimer = 0.0;
            }
            return;
        }
        if (blocking) {
            this.shieldRegenDelayTimer = SHIELD_REGEN_DELAY;
            if (this.shieldHp <= 0.0) {
                triggerShieldBreak();
            }
            return;
        }
        if (shieldRegenDelayTimer > 0.0) {
            this.shieldRegenDelayTimer = Math.max(0.0, this.shieldRegenDelayTimer - deltaTime);
        } else if (shieldHp < maxShieldHp) {
            this.shieldHp = Math.min(this.maxShieldHp, this.shieldHp + this.maxShieldHp * SHIELD_REGEN_RATE_RATIO * deltaTime);
        }
    }

    private void triggerShieldBreak() {
        this.shieldHp = 0.0;
        this.shieldBroken = SHIELD_BREAK_COOLDOWN > 0.0;
        this.shieldBreakTimer = SHIELD_BREAK_COOLDOWN;
        this.shieldRegenDelayTimer = 0.0;
        this.blocking = false;
        this.shieldJustBroke = true;
        this.stunTimer = Math.max(this.stunTimer, SHIELD_BREAK_STUN_DURATION);
        this.vx = 0.0;
        this.lastExecutedSkill = "💥 VỠ KHIÊN!";
        this.skillBannerTimer = 1.0;
    }

    // --- Hiển thị đồ họa (ủy quyền cho tầng graphics/ theo SRP) ---

    @Override
    public void render(GraphicsContext gc) {
        PlayerFallbackRenderer.render(gc, this);
    }

    public boolean isBlocking() { return blocking && !shieldBroken && shieldHp > 0.0; }
    public void setBlocking(boolean blocking) {
        if (blocking) {
            if (!isAlive() || dashTimer > 0 || !onGround || isStunned() || isActionLocked()
                    || shieldBroken || shieldHp <= 0.0) {
                return; // Không thể bật khiên khi ở trên không, bị choáng, đang tung chiêu hoặc khiên đang vỡ!
            }
            this.blocking = true;
            this.shieldRegenDelayTimer = SHIELD_REGEN_DELAY;
        } else {
            if (this.blocking) {
                this.shieldRegenDelayTimer = Math.max(this.shieldRegenDelayTimer, SHIELD_REGEN_DELAY);
            }
            this.blocking = false;
        }
    }

    @Override
    public void applySlow(double duration, double slowFactor) {
        if (!isAlive() || duration <= 0) {
            return;
        }
        // Khi đang bật khiên (khiên chưa vỡ): miễn nhiễm làm chậm!
        if (isBlocking()) {
            return;
        }
        double clampedFactor = Math.max(0.1, Math.min(1.0, slowFactor));
        boolean wasSlowed = isSlowed();
        this.slowTimer = Math.max(this.slowTimer, duration);
        this.slowFactor = wasSlowed ? Math.min(this.slowFactor, clampedFactor) : clampedFactor;
    }

    @Override
    public void applyStun(double duration) {
        if (!isAlive() || duration <= 0) {
            return;
        }
        // Khi đang bật khiên (khiên chưa vỡ): ĐỠ ĐƯỢC CHOÁNG! Tiêu hao một phần độ bền khiên.
        if (isBlocking()) {
            this.shieldRegenDelayTimer = SHIELD_REGEN_DELAY;
            this.blockSparkTimer = 0.25;
            if (this.shieldHp > SHIELD_STUN_BLOCK_COST) {
                this.shieldHp -= SHIELD_STUN_BLOCK_COST;
                this.stunJustBlocked = true;
                return;
            } else {
                // Không đủ độ bền chịu xung lực choáng -> Vỡ khiên & bị choáng!
                triggerShieldBreak();
                this.stunTimer = Math.max(this.stunTimer, duration);
                return;
            }
        }
        this.stunTimer = Math.max(this.stunTimer, duration);
        this.blocking = false;
        this.vx = 0.0;
    }

    public double getShieldHp() { return shieldHp; }
    public double getMaxShieldHp() { return maxShieldHp; }
    public double getShieldRatio() { return maxShieldHp > 0.0 ? Math.max(0.0, Math.min(1.0, shieldHp / maxShieldHp)) : 0.0; }
    public boolean isShieldBroken() { return shieldBroken; }
    public boolean isShieldJustBroke() { return shieldJustBroke; }
    public double getShieldBreakTimer() { return shieldBreakTimer; }
    public double getLastShieldAbsorbed() { return lastShieldAbsorbed; }

    public boolean consumeShieldJustBroke() {
        boolean broke = this.shieldJustBroke;
        this.shieldJustBroke = false;
        return broke;
    }

    public boolean consumeStunJustBlocked() {
        boolean blocked = this.stunJustBlocked;
        this.stunJustBlocked = false;
        return blocked;
    }

    public void resetShieldFull() {
        this.maxShieldHp = computeMaxShieldHp(this.maxHp);
        this.shieldHp = this.maxShieldHp;
        this.shieldBroken = false;
        this.shieldBreakTimer = 0.0;
        this.shieldRegenDelayTimer = 0.0;
        this.shieldJustBroke = false;
        this.stunJustBlocked = false;
        this.lastShieldAbsorbed = 0.0;
    }

    @Override
    public boolean isSlowed() { return slowTimer > 0; }

    @Override
    public boolean isStunned() { return stunTimer > 0; }

    public double getSlowTimer() { return slowTimer; }
    public double getSlowFactor() { return slowFactor; }
    public double getStunTimer() { return stunTimer; }
    public double getBlockSparkTimer() { return blockSparkTimer; }

    public Combatable getNearestTarget() { return nearestTarget; }
    public void setNearestTarget(Combatable target) { this.nearestTarget = target; }
    public List<AttackHitbox> getActiveAttacks() { return java.util.Collections.unmodifiableList(activeAttacks); }
    public int getNormalComboStep() { return normalComboStep; }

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

    @Override
    public double getHp() { return hp; }
    public void setHp(double hp) { this.hp = Math.max(0.0, Math.min(hp, this.maxHp)); }

    @Override
    public double getMaxHp() { return maxHp; }
    public void setMaxHp(double maxHp) {
        if (maxHp <= 0) throw new IllegalArgumentException("Max HP phải lớn hơn 0");
        this.maxHp = maxHp;
        if (this.hp > this.maxHp) this.hp = this.maxHp;
        syncMaxShieldHp(false);
    }

    public double getEnergy() { return energy; }
    public void setEnergy(double energy) { this.energy = Math.max(0.0, Math.min(energy, this.maxEnergy)); }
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
    public boolean canAirUppercut() { return canAirUppercut; }
    public double getCoyoteTimer() { return coyoteTimer; }
    public double getJumpBufferTimer() { return jumpBufferTimer; }

    public boolean isDashing() { return dashTimer > 0; }
    public double getDashTimer() { return dashTimer; }
    public double getDashCooldownTimer() { return dashCooldownTimer; }
    public double getDashBurstTimer() { return dashBurstTimer; }
    public double getDashBurstX() { return dashBurstX; }
    public double getDashBurstY() { return dashBurstY; }
    public double getDoubleJumpEffectTimer() { return doubleJumpEffectTimer; }
    public double getInvincibilityTimer() { return invincibilityTimer; }
    public double getSkillBannerTimer() { return skillBannerTimer; }
    public List<DashGhost> getDashGhosts() { return Collections.unmodifiableList(dashGhosts); }

    public Inventory getInventory() { return inventory; }
    public AttackHitbox getCurrentAttack() { return currentAttack; }
    public String getLastExecutedSkill() { return lastExecutedSkill; }

    // =========================================================================
    // CẦU NỐI TƯƠNG THÍCH CHO PHÒNG / BOSS / TEST TV3 (không ảnh hưởng vật lý TV2)
    // =========================================================================

    /**
     * Cập nhật chuyển động nhân vật theo hệ tọa độ bục địa hình {@link Platform} và mặt đất {@code groundY} (TV3 Room).
     */
    public void update(double deltaTime, List<Platform> platforms, double groundY) {
        if (!isAlive() || deltaTime <= 0.0) {
            return;
        }
        if (invincibilityTimer > 0) invincibilityTimer = Math.max(0.0, invincibilityTimer - deltaTime);
        if (attackAnimTimer > 0) attackAnimTimer = Math.max(0.0, attackAnimTimer - deltaTime);
        if (platformDropTimer > 0) platformDropTimer = Math.max(0.0, platformDropTimer - deltaTime);
        if (blockSparkTimer > 0) blockSparkTimer = Math.max(0.0, blockSparkTimer - deltaTime);
        updateShieldTimers(deltaTime);
        if (stunTimer > 0) {
            stunTimer = Math.max(0.0, stunTimer - deltaTime);
            blocking = false;
        }
        if (rootTimer > 0) rootTimer = Math.max(0.0, rootTimer - deltaTime);
        if (slowTimer > 0) {
            slowTimer = Math.max(0.0, slowTimer - deltaTime);
            if (slowTimer <= 0.0) {
                slowFactor = 1.0;
            }
        }

        double prevBottom = y + height;

        if (knockbackTimer > 0) {
            double kbStepDt = Math.min(deltaTime, knockbackTimer);
            x += knockbackVx * kbStepDt;
            knockbackVx *= Math.max(0.0, 1.0 - 4.0 * kbStepDt);
            knockbackTimer = Math.max(0.0, knockbackTimer - deltaTime);
            if (knockbackTimer <= 0.0) {
                knockbackVx = 0.0;
            }
        }

        if (!isRooted() && !isStunned()) {
            double speedScale = isSlowed() ? slowFactor : 1.0;
            x += vx * speedScale * deltaTime;
            if (Math.abs(vx) > 5.0) {
                facingRight = vx > 0;
            }
        }

        if (gravityEnabled) {
            if (!isRooted()) {
                vy += GRAVITY * deltaTime;
                y += vy * deltaTime;
            } else {
                vy = 0.0;
            }

            onGround = false;
            if (vy >= 0 && platformDropTimer <= 0.0 && platforms != null) {
                for (Platform p : platforms) {
                    boolean horizontalOverlap = (x + width - 6 > p.getX()) && (x + 6 < p.getX() + p.getWidth());
                    double platformTop = p.getY();
                    if (horizontalOverlap && prevBottom <= platformTop + 14.0 && (y + height) >= platformTop) {
                        y = platformTop - height;
                        vy = 0.0;
                        onGround = true;
                        break;
                    }
                }
            }

            if (y + height >= groundY) {
                y = groundY - height;
                vy = 0.0;
                onGround = true;
            }
        } else if (!isRooted() && !isStunned()) {
            double speedScale = isSlowed() ? slowFactor : 1.0;
            y += vy * speedScale * deltaTime;
        }
    }

    public boolean jump() {
        if (isRooted() || isStunned() || isDead()) {
            return false;
        }
        if (onGround || !gravityEnabled) {
            vy = -JUMP_VELOCITY * (isSlowed() ? 0.85 : 1.0);
            onGround = false;
            return true;
        }
        return false;
    }

    public void dropDownFromPlatform(double groundY) {
        if (!isStunned() && onGround && (y + height) < groundY - 10.0) {
            y += 18.0;
            onGround = false;
            platformDropTimer = 0.22;
        }
    }

    public void applyKnockback(double impulseVx, double impulseVy, double durationSeconds) {
        if (isDead() || durationSeconds <= 0) {
            return;
        }
        // Khi đang bật khiên: giữ trụ trên mặt đất, giảm 75% đẩy ngang & không bị hất tung khỏi sàn!
        if (isBlocking()) {
            this.knockbackVx = impulseVx * 0.25;
            this.knockbackTimer = Math.max(this.knockbackTimer, durationSeconds * 0.45);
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

    public void applyRoot(double durationSeconds) {
        if (durationSeconds > 0 && !isDead() && !isBlocking()) {
            this.rootTimer = Math.max(this.rootTimer, durationSeconds);
        }
    }

    public boolean isRooted() {
        return rootTimer > 0.0;
    }

    public double getRootTimer() {
        return rootTimer;
    }

    public Rectangle2D triggerAttackAnimation() {
        this.attackAnimTimer = 0.24;
        double reach = 74.0;
        double hitX = facingRight ? (x + width - 4.0) : (x - reach + 4.0);
        return new Rectangle2D(hitX, y - 6.0, reach, height + 12.0);
    }

    public void clampToRoom(double roomWidth, double roomHeight, double margin) {
        double maxX = Math.max(margin, roomWidth - margin - width);
        double maxY = Math.max(margin, roomHeight - margin - height);
        x = Math.clamp(x, margin, maxX);
        y = Math.clamp(y, margin, maxY);
    }

    public void healFull() {
        this.hp = this.maxHp;
        setAlive(true);
        this.stunTimer = 0.0;
        this.rootTimer = 0.0;
        this.slowTimer = 0.0;
        this.slowFactor = 1.0;
        this.knockbackVx = 0.0;
        this.knockbackTimer = 0.0;
        this.invincibilityTimer = 0.0;
        resetShieldFull();
    }

    public double getHealth() { return hp; }
    public double getMaxHealth() { return maxHp; }
    public double getBaseSpeed() { return spd; }
    public double getSpeedMultiplier() { return isSlowed() ? slowFactor : 1.0; }
    public void setOnGround(boolean onGround) { this.onGround = onGround; }
    public boolean isGravityEnabled() { return gravityEnabled; }
    public void setGravityEnabled(boolean gravityEnabled) { this.gravityEnabled = gravityEnabled; }
    public int getFacingDirection() { return facingRight ? 1 : -1; }
    public void setFacingDirection(int dir) { this.facingRight = dir >= 0; }
    public int getStudentYear() { return studentYear; }
    public void setStudentYear(int year) { this.studentYear = Math.clamp(year, 1, 5); }
    public int getCreditsEarned() { return creditsEarned; }

    public void addCredits(int credits) {
        if (credits > 0) {
            this.creditsEarned += credits;
            this.maxHp += credits * 8.0;
            this.hp = Math.min(this.maxHp, this.hp + credits * 20.0);
            syncMaxShieldHp(true);
        }
    }
}
