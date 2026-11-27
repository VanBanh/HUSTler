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

import java.util.ArrayList;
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

    // Lớp nội bộ quản lý bóng mờ ma ảnh khi Dash
    private static class DashGhost {
        double x, y, width, height;
        boolean facingRight;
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

        void render(GraphicsContext gc) {
            if (life <= 0) return;
            double alpha = Math.max(0.0, life / maxLife);

            gc.setFill(Color.color(0.0, 0.85, 1.0, alpha * 0.40));
            gc.fillRoundRect(x, y, width, height, 8, 8);

            gc.setStroke(Color.color(1.0, 1.0, 1.0, alpha * 0.60));
            gc.setLineWidth(1.2);
            gc.strokeRoundRect(x, y, width, height, 8, 8);
        }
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
    private double comboBranchTimer;
    private String lastBaseActionKey = "";

    // Chuỗi combo 3 đòn của phím J trên mặt đất
    private int normalComboStep = 0;
    private double normalComboResetTimer = 0.0;

    // Trạng thái kỹ năng U+W: Bay lơ lửng 1.5s và phóng tia 45 độ xuống mặt đất, khóa vị trí và đáp đất lại điểm nhảy
    private double airBarrageTimer = 0.0;
    private double airBarrageDartTimer = 0.0;
    private double airBarrageOriginX = 0.0;
    private double airBarrageOriginFloorY = 560.0;
    private double currentFloorY = 560.0;

    // Mục tiêu tự động ngắm (Auto-Aim Target) cho đòn ném xa phím K
    private Combatable nearestTarget = null;

    // Trạng thái khựng vận chiêu cho kỹ năng I+S (1 nhịp khựng lại 0.22s để vận chiêu rồi tự do di chuyển)
    private double castPauseTimer = 0.0;
    private double surfaceIntegralCooldownTimer = 0.0;

    // --- Cơ chế Đỡ đòn (Guard / Block bằng phím S) ---
    private boolean blocking;
    private double blockSparkTimer;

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
        if (comboBranchTimer > 0) comboBranchTimer -= deltaTime;
        if (blockSparkTimer > 0) blockSparkTimer -= deltaTime;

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
        } else if (isCastingSkillU()) {
            vx = 0.0; // Khóa hoàn toàn di chuyển ngang khi vòng tròn bão khí U đang tồn tại
        }

        // Cập nhật bộ đếm khựng vận chiêu cho I+S và hồi chiêu riêng của Tích phân mặt
        if (castPauseTimer > 0) {
            castPauseTimer -= deltaTime;
            if (castPauseTimer < 0) castPauseTimer = 0.0;
            vx = 0.0;
        }
        if (surfaceIntegralCooldownTimer > 0) {
            surfaceIntegralCooldownTimer -= deltaTime;
            if (surfaceIntegralCooldownTimer < 0) surfaceIntegralCooldownTimer = 0.0;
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

        // Cập nhật chiêu U+W: Lơ lửng trên không 1.5s và phóng tia 45 độ xuống mặt đất; khóa vị trí X và đáp đất lại vị trí cũ khi hết giờ
        if (airBarrageTimer > 0) {
            airBarrageTimer -= deltaTime;
            this.x = airBarrageOriginX;
            this.vx = 0.0;
            this.vy = 0.0;
            this.onGround = false;

            airBarrageDartTimer -= deltaTime;
            if (airBarrageDartTimer <= 0) {
                airBarrageDartTimer = 0.16;
                double dartSpeed = 540.0;
                double dartVx = (facingRight ? 1.0 : -1.0) * (dartSpeed * 0.7071);
                double dartVy = dartSpeed * 0.7071; // 45 độ xuống đất
                double dartX = x + (width / 2.0) - 8.0;
                double dartY = y + (height / 2.0);
                AttackHitbox dart = new AttackHitbox(AttackType.AIR_DART_45,
                        new Hitbox(dartX, dartY, 18.0, 18.0), atk * 0.5, facingRight, dartVx, dartVy, true);
                activeAttacks.add(dart);
            }

            if (airBarrageTimer <= 0) {
                // Hết 1.5s: Tự động đáp đất chuẩn xác tại đúng vị trí mặt sàn ban đầu
                this.x = airBarrageOriginX;
                this.y = airBarrageOriginFloorY - height;
                this.vy = 0.0;
                this.onGround = true;
                this.coyoteTimer = COYOTE_TIME_MAX;
                this.canDoubleJump = true;
            }
        }

        // 3. Trọng lực & Giới hạn tốc độ rơi
        if (!onGround && dashTimer <= 0 && airBarrageTimer <= 0) {
            vy += GRAVITY * deltaTime;
            if (vy > MAX_FALL_SPEED) {
                vy = MAX_FALL_SPEED;
            }
        }

        // 4. Jump Buffering
        if (onGround && jumpBufferTimer > 0) {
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
        if (dashTimer > 0 || airBarrageTimer > 0 || isCastingSkillU() || castPauseTimer > 0) {
            return;
        }

        if (direction > 0) {
            vx = blocking ? (spd * 0.35) : spd;
            facingRight = true;
        } else if (direction < 0) {
            vx = blocking ? (-spd * 0.35) : -spd;
            facingRight = false;
        } else {
            vx = 0.0; // Dừng ngay lập tức, không trôi trượt
        }
    }

    public boolean triggerDash() {
        if (dashCooldownTimer > 0 || dashTimer > 0 || castPauseTimer > 0 || !isAlive()) {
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
        if (dashTimer > 0 || castPauseTimer > 0 || !isAlive()) {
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
        this.onGround = grounded;
        if (grounded) {
            this.currentFloorY = floorY;
            this.y = floorY - this.height;
            this.vy = 0.0;
            this.coyoteTimer = COYOTE_TIME_MAX;
            this.canDoubleJump = true;
            this.canAirUppercut = true;
        } else {
            if (vy >= 0 && coyoteTimer <= 0) {
                coyoteTimer = COYOTE_TIME_MAX;
            }
        }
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
        if (dashTimer > 0 || castPauseTimer > 0 || !isAlive()) {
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

        boolean isComboMorph = (upHeld || downHeld) && canBranchCombo();
        if (attackCooldownTimer > 0 && !isComboMorph) {
            return null;
        }

        // Nếu có đòn U cơ bản đang tồn tại thì hủy trước khi kích hoạt tổ hợp
        if ((upHeld || downHeld) && currentAttack != null && currentAttack.isActive()
                && currentAttack.getType() == AttackType.ULTIMATE_U) {
            currentAttack.deactivate();
            activeAttacks.remove(currentAttack);
            currentAttack = null;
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
                // Trên mặt đất: J: đánh thường, mỗi đòn thứ 3 sẽ gây nhiều sát thương hơn (đã xóa J+S và J+W)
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
            if (upHeld) {
                // U+W: nhảy lên trời lơ lửng trong 1.5s đồng thời phóng tia nhỏ xuống mặt đất theo góc 45 độ
                chosenType = AttackType.AIR_BARRAGE_W_U;
                onGround = false;
                airBarrageTimer = 1.5;
                airBarrageDartTimer = 0.08;
                airBarrageOriginX = this.x;
                airBarrageOriginFloorY = (this.currentFloorY > 0) ? this.currentFloorY : (this.y + this.height);
                this.y = airBarrageOriginFloorY - height - 90.0; // Vọt lên lơ lửng cách mặt đất độ cao khoảng 1.5 thân người
                this.vy = 0.0;
                this.vx = 0.0;
                attackW = 32.0;
                attackH = 32.0;
                attackX = x + (width / 2.0) - 16.0;
                attackY = y + (height / 2.0) - 16.0;
            } else if (downHeld) {
                // U+S: phóng ra sóng hình sin, gây vừa sát thương, tốc độ đạn bay nhanh (760 px/s)
                chosenType = AttackType.SINE_WAVE_S_U;
                attackW = 48.0;
                attackH = 48.0;
                attackX = facingRight ? (x + width - 4.0) : (x - 44.0);
                attackY = y + (height / 2.0) - 24.0;
                projVx = (facingRight ? 1.0 : -1.0) * 760.0;
                projVy = 0.0;
            } else {
                // U: Sát thương diện rộng (hình tròn quanh nhân vật, bán kính 1/4 khung hình ~180px, làm chậm 50%)
                chosenType = AttackType.ULTIMATE_U;
                double radius = 180.0;
                double diameter = radius * 2.0;
                attackW = diameter;
                attackH = diameter;
                attackX = (x + width / 2.0) - radius;
                attackY = (y + height / 2.0) - radius;
            }
        } else if ("I".equalsIgnoreCase(actionKey)) {
            if (upHeld) {
                // I+W (tiêu hao 1 nửa lượng nội năng tổng): tạo ra vật gây sát thương từ dưới đất lên với khoảng cách tầm 2.5 thằng người
                if (energy < 50.0) {
                    lastExecutedSkill = "Cần ít nhất 50% Năng lượng cho [I+W]!";
                    skillBannerTimer = 0.8;
                    return null;
                }
                energy -= 50.0;
                chosenType = AttackType.GROUND_ERUPTION_W_I;
                attackW = 70.0;
                attackH = 150.0;
                double reach = 160.0; // Khoảng 2.5 thân người
                attackX = facingRight ? (x + reach) : (x - reach - attackW);
                // Neo chân cọc địa trụ cắm thẳng từ mặt sàn phòng trồi lên
                double floorAnchorY = (this.currentFloorY > 0) ? this.currentFloorY : (this.y + this.height);
                attackY = floorAnchorY - attackH;
            } else if (downHeld) {
                // I+S (tiêu hao 1 nửa lượng nội năng tổng): tạo ra tích phân mặt tồn tại 3s cách nhân vật 1 khoảng 2.5 thằng người, hút nhẹ kẻ địch
                if (surfaceIntegralCooldownTimer > 0) {
                    lastExecutedSkill = "Tích phân mặt [I+S] đang hồi (" + String.format("%.1fs", surfaceIntegralCooldownTimer) + ")!";
                    skillBannerTimer = 0.8;
                    return null;
                }
                if (energy < 50.0) {
                    lastExecutedSkill = "Cần ít nhất 50% Năng lượng cho [I+S]!";
                    skillBannerTimer = 0.8;
                    return null;
                }
                energy -= 50.0;
                chosenType = AttackType.SURFACE_INTEGRAL_S_I;
                attackW = 120.0;
                attackH = 120.0;
                double reach = 160.0;
                attackX = facingRight ? (x + reach) : (x - reach - attackW);
                attackY = y + (height / 2.0) - (attackH / 2.0);
                this.castPauseTimer = 0.22; // 1 nhịp khựng lại ngắn để vận chiêu (sau đó người chơi hoạt động bình thường)
                this.vx = 0.0;
                this.surfaceIntegralCooldownTimer = chosenType.getCooldown(); // Hồi chiêu riêng của I+S
            } else {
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
        }

        if (chosenType == null) {
            return null;
        }

        if (chosenType == AttackType.SURFACE_INTEGRAL_S_I) {
            attackCooldownTimer = 0.22; // Chỉ khóa đòn đánh cơ bản trong 1 nhịp khựng vận chiêu, sau đó người chơi hoạt động bình thường!
        } else {
            attackCooldownTimer = chosenType.getCooldown();
        }
        lastExecutedSkill = chosenType.getSkillName();
        skillBannerTimer = 0.85;
        lastBaseActionKey = actionKey;
        // Nếu vừa tung chiêu đơn lẻ (không giữ hướng), mở cửa sổ 0.40s cho phép bấm phím hướng để morph combo
        comboBranchTimer = (!upHeld && !downHeld) ? 0.40 : 0.0;

        if (chosenType.isRanged()) {
            currentAttack = new AttackHitbox(chosenType, new Hitbox(attackX, attackY, attackW, attackH), atk, facingRight, projVx, projVy, true);
            if (chosenType == AttackType.RANGED_THROW_K && nearestTarget != null && nearestTarget.isAlive()) {
                currentAttack.setHomingTarget(nearestTarget);
            }
        } else {
            currentAttack = new AttackHitbox(chosenType, new Hitbox(attackX, attackY, attackW, attackH), atk, facingRight);
        }
        activeAttacks.add(currentAttack);
        return currentAttack;
    }

    public boolean canBranchCombo() {
        return (comboBranchTimer > 0 || (currentAttack != null && currentAttack.isActive()))
                && lastBaseActionKey != null && !lastBaseActionKey.isEmpty();
    }

    public String getLastBaseActionKey() {
        return lastBaseActionKey;
    }

    public boolean isAttacking() {
        return currentAttack != null && currentAttack.isActive();
    }

    public boolean isCastingSkillU() {
        return activeAttacks.stream().anyMatch(a -> a.isActive() && a.getType() == AttackType.ULTIMATE_U);
    }

    // --- Cài đặt Interface Combatable & Tích Lũy Năng Lượng ---

    @Override
    public double takeDamage(double incomingDamage, double knockbackX, double knockbackY) {
        if (!isAlive() || isInvincible()) {
            return 0.0;
        }

        // ĐỠ ĐÒN [S]: Giảm mạnh 75% sát thương gốc và 80% knockback
        if (isBlocking()) {
            double blockedIncoming = incomingDamage * 0.25; // Chỉ nhận 25% sát thương gốc
            double effectiveDef = def * 1.5;                 // Tăng cường 50% phòng thủ khi thủ thế
            double damageTaken = Math.max(1.0, blockedIncoming - effectiveDef);
            setHp(hp - damageTaken);

            this.invincibilityTimer = 0.15;
            this.vx = knockbackX * 0.20; // Giảm 80% lực đẩy lùi
            this.vy = knockbackY * 0.20;
            this.onGround = false;
            this.blockSparkTimer = 0.25; // Kích hoạt hiệu ứng tia lửa phòng thủ

            // Thưởng lớn năng lượng phản đòn khi đỡ đòn thành công
            addEnergy(damageTaken * 1.5 + 8.0);
            return damageTaken;
        }

        double damageTaken = Math.max(1.0, incomingDamage - def);
        setHp(hp - damageTaken);

        this.invincibilityTimer = INVINCIBILITY_DURATION;
        this.vx = knockbackX;
        this.vy = knockbackY;
        this.onGround = false;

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
        for (DashGhost ghost : dashGhosts) {
            ghost.render(gc);
        }

        if (dashBurstTimer > 0) {
            double ringRadius = (0.22 - dashBurstTimer) * 160.0;
            double alpha = Math.max(0.0, dashBurstTimer / 0.22);
            gc.setStroke(Color.color(0.0, 0.9, 1.0, alpha));
            gc.setLineWidth(3.0 * alpha);
            gc.strokeOval(dashBurstX - ringRadius, dashBurstY - ringRadius, ringRadius * 2, ringRadius * 2);
        }

        if (!isAlive()) {
            gc.setFill(Color.web("#555566"));
            gc.fillRect(x, y + height - 16, width, 16);
            return;
        }

        if (dashTimer > 0) {
            double streakAlpha = Math.max(0.2, dashTimer / DASH_DURATION);
            gc.setStroke(Color.color(0.4, 0.9, 1.0, streakAlpha * 0.8));
            gc.setLineWidth(2.5);

            double tailX = facingRight ? x - 40 : x + width + 40;
            double frontX = facingRight ? x + 10 : x + width - 10;

            gc.strokeLine(tailX, y + 14, frontX, y + 14);
            gc.strokeLine(tailX - (facingRight ? 15 : -15), y + 28, frontX, y + 28);
            gc.strokeLine(tailX, y + 44, frontX, y + 44);
            gc.strokeLine(tailX - (facingRight ? 10 : -10), y + 54, frontX, y + 54);
        }

        if (doubleJumpEffectTimer > 0) {
            gc.setStroke(Color.web("#50E3C2"));
            gc.setLineWidth(2.5);
            gc.strokeOval(x - 8, y + height - 10, width + 16, 12);
        }

        if (isInvincible() && dashTimer <= 0 && ((int) (invincibilityTimer * 20) % 2 == 0)) {
            return;
        }

        double renderW = width;
        double renderH = height;
        double renderX = x;
        double renderY = y;

        if (dashTimer > 0) {
            renderW = width * 1.25;
            renderH = height * 0.88;
            renderY = y + (height - renderH);
            if (!facingRight) {
                renderX = x - (renderW - width);
            }
        }

        // Thân nhân vật
        gc.setFill(Color.web("#2980B9"));
        gc.fillRoundRect(renderX, renderY, renderW, renderH, 8, 8);

        // Mặt và mắt
        gc.setFill(Color.web("#F5CBA7"));
        gc.fillRoundRect(renderX + 4, renderY + 4, renderW - 8, 22, 6, 6);

        gc.setFill(Color.web("#1A252F"));
        double eyeX = facingRight ? (renderX + renderW - 12) : (renderX + 8);
        gc.fillOval(eyeX, renderY + 10, 4, 4);

        // Áo đồng phục HUST (Đỏ & Trắng)
        gc.setFill(Color.web("#C0392B"));
        gc.fillRect(renderX + 4, renderY + 26, renderW - 8, renderH - 28);
        gc.setFill(Color.WHITE);
        gc.fillRect(renderX + (renderW / 2) - 2, renderY + 26, 4, renderH - 28);

        if (dashTimer > 0) {
            gc.setStroke(Color.web("#00E5FF"));
            gc.setLineWidth(2.5);
        } else {
            gc.setStroke(Color.web("#1B4F72"));
            gc.setLineWidth(1.5);
        }
        gc.strokeRoundRect(renderX, renderY, renderW, renderH, 8, 8);

        // Thanh máu mini trên đầu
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

        // Banner tên chiêu thức
        if (skillBannerTimer > 0 && !lastExecutedSkill.isEmpty()) {
            gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 13));
            gc.setFill(Color.web("#FFEAA7"));
            gc.fillText(lastExecutedSkill, x - 18, y - 24);
        }

        // Hiệu ứng Đỡ đòn (Guard Shield & Block Sparks): Khiên bao quanh bán kính 1 thằng người (~64px) tính từ nhân vật
        if (blocking) {
            double shieldRadius = 64.0; // Bán kính 1 thằng người tính từ tâm nhân vật
            double shieldCenterX = x + (width / 2.0);
            double shieldCenterY = y + (height / 2.0);

            // Màng bảo hộ năng lượng tròn 360 độ bao quanh toàn thân
            gc.setFill(Color.color(0.0, 0.85, 1.0, 0.20));
            gc.fillOval(shieldCenterX - shieldRadius, shieldCenterY - shieldRadius, shieldRadius * 2, shieldRadius * 2);

            // Viền năng lượng phát sáng rực rỡ
            gc.setStroke(Color.color(0.0, 0.9, 1.0, 0.85));
            gc.setLineWidth(3.5);
            gc.strokeOval(shieldCenterX - shieldRadius, shieldCenterY - shieldRadius, shieldRadius * 2, shieldRadius * 2);

            // Hào quang tỏa sáng của khiên bảo hộ
            gc.setStroke(Color.color(0.95, 0.77, 0.06, 0.40));
            gc.setLineWidth(6.0);
            gc.strokeOval(shieldCenterX - shieldRadius - 2, shieldCenterY - shieldRadius - 2,
                    (shieldRadius + 2) * 2, (shieldRadius + 2) * 2);

            // Tia lửa phản chấn khi đỡ trúng đòn
            if (blockSparkTimer > 0) {
                gc.setStroke(Color.WHITE);
                gc.setLineWidth(2.0);
                gc.strokeLine(shieldCenterX - 20, shieldCenterY - 14, shieldCenterX - 35, shieldCenterY - 24);
                gc.strokeLine(shieldCenterX + 20, shieldCenterY, shieldCenterX + 35, shieldCenterY);
                gc.strokeLine(shieldCenterX, shieldCenterY + 20, shieldCenterX, shieldCenterY + 35);
            }

            // Nhãn trạng thái trên đầu
            gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 11));
            gc.setFill(Color.web("#F1C40F"));
            gc.fillText("[ĐỠ ĐÒN]", x - 2, y - 26);
        }

        // Hiệu ứng khựng vận chiêu cho kỹ năng I+S (Channeling Cast Pulse)
        if (castPauseTimer > 0) {
            gc.setStroke(Color.color(0.7, 0.2, 0.95, 0.8));
            gc.setLineWidth(2.5);
            gc.strokeOval(x - 8, y + height - 8, width + 16, 14);
        }

        // Vẽ toàn bộ các đòn đánh & phi tiêu đang hoạt động
        for (AttackHitbox atk : activeAttacks) {
            atk.render(gc);
        }
    }

    public boolean isBlocking() { return blocking; }
    public void setBlocking(boolean blocking) {
        if (blocking && (!isAlive() || dashTimer > 0 || !onGround)) {
            return; // Tuyệt đối không thể thủ S khi ở trên không!
        }
        this.blocking = blocking;
    }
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

    public double getHp() { return hp; }
    public void setHp(double hp) { this.hp = Math.max(0.0, Math.min(hp, this.maxHp)); }

    public double getMaxHp() { return maxHp; }
    public void setMaxHp(double maxHp) {
        if (maxHp <= 0) throw new IllegalArgumentException("Max HP phải lớn hơn 0");
        this.maxHp = maxHp;
        if (this.hp > this.maxHp) this.hp = this.maxHp;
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
    public double getDashCooldownTimer() { return dashCooldownTimer; }

    public Inventory getInventory() { return inventory; }
    public AttackHitbox getCurrentAttack() { return currentAttack; }
    public String getLastExecutedSkill() { return lastExecutedSkill; }

    public double getCastPauseTimer() { return castPauseTimer; }
    public double getSurfaceIntegralCooldownTimer() { return surfaceIntegralCooldownTimer; }
}
