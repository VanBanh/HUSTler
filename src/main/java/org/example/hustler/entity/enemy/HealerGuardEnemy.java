package org.example.hustler.entity.enemy;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.hustler.core.GameSettings;
import org.example.hustler.entity.Player;

/**
 * Lính Gác Hộ Vệ Màn 4 (Đồ Án / Tốt Nghiệp): <b>Lính Hộ Vệ Tỏa Sóng Hồi Máu ({@code HealerGuardEnemy})</b>.
 * <ul>
 *   <li>Bám sát hộ tống quanh Boss chính và định kỳ phát sóng hồi máu cho Boss (có cảnh báo telegraph ngắn).</li>
 *   <li>TUYỆT ĐỐI KHÔNG bắn đạn tầm xa; chỉ tự vệ cận chiến nhẹ nếu người chơi chạm trực tiếp.</li>
 * </ul>
 */
public class HealerGuardEnemy extends PlatformEnemy {

    public static final double DEFAULT_WIDTH = 36.0;
    public static final double DEFAULT_HEIGHT = 44.0;
    public static final double DEFAULT_MAX_HEALTH = 58.0;
    public static final double DEFAULT_DAMAGE = 10.0;
    public static final double DEFAULT_SPEED = 96.0;
    public static final double BASE_HEAL_INTERVAL = 4.5;
    public static final double BASE_HEAL_TELEGRAPH = 0.60;
    public static final double HEAL_AMOUNT = 48.0;

    private static final Color BODY_COLOR = Color.web("#1B5E20");
    private static final Color TRIM_COLOR = Color.web("#69F0AE");
    private static final Color WAVE_FILL = Color.rgb(105, 240, 174, 0.18);
    private static final Font BADGE_FONT = Font.font("SansSerif", FontWeight.EXTRA_BOLD, 11);
    private static final Font WARN_FONT = Font.font("SansSerif", FontWeight.BOLD, 11);

    private final Enemy bossToEscort;
    private final double escortOffsetX;
    private double healCooldownTimer = 2.0;
    private double telegraphTimer = 0.0;
    private double pulseVisualTimer = 0.0;
    private double contactCooldown = 0.0;
    private int healPulseCount = 0;

    public HealerGuardEnemy(double x, double y) {
        this(x, y, null, 85.0, DEFAULT_GROUND_Y);
    }

    public HealerGuardEnemy(double x, double y, Enemy bossToEscort, double escortOffsetX, double groundY) {
        super("Hộ Vệ Hồi Máu", x, y, DEFAULT_WIDTH, DEFAULT_HEIGHT,
                DEFAULT_MAX_HEALTH, DEFAULT_DAMAGE, DEFAULT_SPEED, null,
                880.0, -585.0, 2.2,
                205.0, 70.0,
                45.0, 120.0,
                5.0, 16.0,
                0.28, 0.60, 75.0,
                true);
        this.bossToEscort = bossToEscort;
        this.escortOffsetX = escortOffsetX;
        this.lastGroundY = groundY > 0 ? groundY : DEFAULT_GROUND_Y;
        this.onGround = (y + DEFAULT_HEIGHT) >= (this.lastGroundY - 2.0);
    }

    @Override
    protected void onBeforeStrategyUpdate(double deltaTime, Player player) {
        super.onBeforeStrategyUpdate(deltaTime, player);
        if (deltaTime <= 0 || isDead() || !active) {
            return;
        }
        if (pulseVisualTimer > 0) {
            pulseVisualTimer = Math.max(0.0, pulseVisualTimer - deltaTime);
        }
        if (contactCooldown > 0) {
            contactCooldown = Math.max(0.0, contactCooldown - deltaTime);
        }
        if (isStunned()) {
            return;
        }

        // Di chuyển giữ vị trí gần Boss chính
        if (bossToEscort != null && bossToEscort.isActive() && !bossToEscort.isDead()) {
            double desiredCenterX = Math.clamp(bossToEscort.getCenterX() + escortOffsetX, 75.0, roomWidth - 75.0);
            double dx = desiredCenterX - getCenterX();
            double moveSpeed = getSpeed();
            if (Math.abs(dx) > 12.0) {
                double dir = Math.signum(dx);
                double step = Math.min(Math.abs(dx), moveSpeed * deltaTime);
                vx = dir * moveSpeed;
                x = Math.clamp(x + dir * step, 48.0, Math.max(48.0, roomWidth - 48.0 - width));
            } else {
                vx = 0.0;
            }

            // Chu trình cảnh báo ngắn -> tỏa sóng hồi máu cho Boss
            if (telegraphTimer > 0) {
                telegraphTimer -= deltaTime;
                if (telegraphTimer <= 0) {
                    emitHealPulse();
                }
            } else {
                healCooldownTimer -= deltaTime;
                if (healCooldownTimer <= 0) {
                    telegraphTimer = Math.max(0.20, BASE_HEAL_TELEGRAPH * GameSettings.getTelegraphDurationMultiplier());
                    healCooldownTimer = BASE_HEAL_INTERVAL * GameSettings.getBossCooldownMultiplier();
                }
            }
        } else {
            vx = 0.0;
        }

        if (player != null && !player.isDead() && intersects(player) && contactCooldown <= 0) {
            triggerAttackAnimation();
            player.takeDamage(getDamage());
            contactCooldown = 1.0;
        }
    }

    private void emitHealPulse() {
        if (bossToEscort != null && bossToEscort.isActive() && !bossToEscort.isDead()) {
            bossToEscort.heal(HEAL_AMOUNT * GameSettings.getEnemyHealthMultiplier());
            healPulseCount++;
            pulseVisualTimer = 0.55;
            triggerAttackAnimation();
        }
    }

    public boolean isTelegraphingHeal() {
        return telegraphTimer > 0;
    }

    public boolean isHealingVisualActive() {
        return pulseVisualTimer > 0;
    }

    public int getHealPulseCount() {
        return healPulseCount;
    }

    /**
     * Vẽ sóng/tia hồi máu kết nối tới Boss hoặc vòng cảnh báo sắp hồi máu (dùng chung cho chế độ sprite TV4).
     */
    public void renderPreSpriteOverlay(GraphicsContext gc) {
        if (!active || isDead() || gc == null) {
            return;
        }
        double cx = getCenterX();
        double cy = getCenterY();

        if (pulseVisualTimer > 0 && bossToEscort != null && !bossToEscort.isDead()) {
            gc.setFill(WAVE_FILL);
            gc.fillOval(cx - 110, cy - 55, 220, 110);
            gc.setStroke(TRIM_COLOR);
            gc.setLineWidth(3.0);
            gc.strokeLine(cx, cy, bossToEscort.getCenterX(), bossToEscort.getCenterY());
        } else if (telegraphTimer > 0) {
            gc.setStroke(TRIM_COLOR);
            gc.setLineWidth(2.0);
            gc.setLineDashes(6.0, 5.0);
            gc.strokeOval(cx - 56, cy - 28, 112, 56);
            gc.setLineDashes(null);
            gc.setFill(TRIM_COLOR);
            gc.setFont(WARN_FONT);
            gc.fillText("✚ SẮP HỒI MÁU!", cx - 40, y - 22);
        }
    }

    @Override
    public void render(GraphicsContext gc) {
        if (!active || isDead() || gc == null) {
            return;
        }

        double cx = getCenterX();
        double cy = getCenterY();

        renderPreSpriteOverlay(gc);

        renderHealthBar(gc, TRIM_COLOR);

        gc.setFill(BODY_COLOR);
        gc.fillRoundRect(x + 3, y + 6, width - 6, height - 14, 10, 10);
        gc.setStroke(TRIM_COLOR);
        gc.setLineWidth(2.0);
        gc.strokeRoundRect(x + 3, y + 6, width - 6, height - 14, 10, 10);

        gc.setFill(TRIM_COLOR);
        gc.setFont(BADGE_FONT);
        gc.fillText("✚", cx - 5, cy + 4);
    }
}
