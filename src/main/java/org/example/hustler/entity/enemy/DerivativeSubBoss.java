package org.example.hustler.entity.enemy;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.hustler.entity.Player;
import org.example.hustler.entity.enemy.boss.GuardSquadProfile;

/**
 * Boss phụ Màn 2 (Giải Tích 1): <b>Boss Phụ Đạo Hàm ({@code DerivativeSubBoss})</b>.
 * <ul>
 *   <li><b>Cơ chế Gia tốc (Đạo hàm {@code f'(x) > 0})</b>: Càng truy đuổi người chơi liên tục trên cùng mặt sàn/tầm nhìn,
 *       tốc độ di chuyển càng tăng dần (tối đa {@code 2.15x} tốc độ gốc).</li>
 *   <li><b>Cắt tầm nhìn / Nhảy bục cao để Reset</b>: Nếu người chơi nhảy lên các bục cao (chênh lệch độ cao {@code >= 135px})
 *       hoặc kéo giãn khoảng cách vượt tầm truy vết ({@code >= 1150px}), gia tốc lập tức reset về {@code 0} (trở lại tốc độ ban đầu).</li>
 * </ul>
 */
public class DerivativeSubBoss extends MidtermSubBoss {

    public static final double ACCEL_GAIN_PER_SECOND = 0.34;
    public static final double MAX_ACCEL_BONUS_MULTIPLIER = 1.15; // Tối đa 2.15x tốc độ gốc
    public static final double ELEVATION_BREAK_THRESHOLD = 135.0;
    public static final double DISTANCE_BREAK_THRESHOLD = 1150.0;

    private static final Color ACCEL_TRAIL_COLOR = Color.rgb(0, 229, 255, 0.28);
    private static final Color ACCEL_TEXT_COLOR = Color.web("#00E5FF");
    private static final Color RESET_TEXT_COLOR = Color.web("#69F0AE");
    private static final Font DERIVATIVE_FONT = Font.font("Monospaced", FontWeight.EXTRA_BOLD, 11);

    private final double initialBaseSpeed;
    private double accelBonus = 0.0;
    private double resetFeedbackTimer = 0.0;
    private int speedResetCount = 0;

    public DerivativeSubBoss(double x, double y) {
        this("Giải Tích 1", "MI1111", x, y, DEFAULT_MAX_HEALTH, DEFAULT_DAMAGE, 142.0);
    }

    public DerivativeSubBoss(String parentCourseName, String courseCode, double x, double y,
                             double maxHealth, double damage, double baseSpeed) {
        super(parentCourseName, courseCode, x, y, DEFAULT_WIDTH, DEFAULT_HEIGHT,
                maxHealth, damage, baseSpeed, GuardSquadProfile.calculusFlyingDive());
        setName("Boss Phụ Đạo Hàm — " + (parentCourseName != null ? parentCourseName : "Giải Tích 1"));
        this.initialBaseSpeed = this.speed;
    }

    @Override
    protected void onBeforeStrategyUpdate(double deltaTime, Player player) {
        super.onBeforeStrategyUpdate(deltaTime, player);
        if (deltaTime <= 0) {
            return;
        }
        if (resetFeedbackTimer > 0) {
            resetFeedbackTimer = Math.max(0.0, resetFeedbackTimer - deltaTime);
        }

        if (player == null || player.isDead() || isStunned()) {
            resetAcceleration(false);
            return;
        }

        double subFootY = this.y + this.height;
        double playerFootY = player.getY() + player.getHeight();
        double elevationDiff = subFootY - playerFootY;
        double dist = distanceTo(player);

        // Nếu người chơi nhảy lên bục cao cắt tầm nhìn hoặc kéo giãn khoảng cách -> Reset tốc độ về ban đầu!
        if (elevationDiff >= ELEVATION_BREAK_THRESHOLD || dist >= DISTANCE_BREAK_THRESHOLD) {
            resetAcceleration(accelBonus > 0.05);
        } else {
            accelBonus = Math.min(MAX_ACCEL_BONUS_MULTIPLIER, accelBonus + ACCEL_GAIN_PER_SECOND * deltaTime);
            setSpeed(initialBaseSpeed * (1.0 + accelBonus));
        }
    }

    public void resetAcceleration(boolean countAsBreak) {
        if (countAsBreak && accelBonus > 0.0) {
            speedResetCount++;
            resetFeedbackTimer = 1.1;
        }
        this.accelBonus = 0.0;
        setSpeed(initialBaseSpeed);
    }

    public double getInitialBaseSpeed() {
        return initialBaseSpeed;
    }

    public double getAccelerationMultiplier() {
        return 1.0 + accelBonus;
    }

    public int getSpeedResetCount() {
        return speedResetCount;
    }

    public boolean isShowingResetFeedback() {
        return resetFeedbackTimer > 0.0;
    }

    @Override
    public void render(GraphicsContext gc) {
        if (!active || isDead() || gc == null) {
            return;
        }
        if (accelBonus > 0.15 && !isStunned()) {
            gc.setFill(ACCEL_TRAIL_COLOR);
            gc.fillRoundRect(x - facingDirection * 26 + 6, y + 18, width - 12, height - 34, 12, 12);
            gc.fillRoundRect(x - facingDirection * 44 + 8, y + 22, width - 16, height - 40, 12, 12);
        }

        super.render(gc);

        gc.setFont(DERIVATIVE_FONT);
        if (resetFeedbackTimer > 0) {
            gc.setFill(RESET_TEXT_COLOR);
            gc.fillText("f'(x)=0 [RESET TỐC ĐỘ!]", getCenterX() - 68, y - 24);
        } else if (accelBonus > 0.05) {
            gc.setFill(ACCEL_TEXT_COLOR);
            gc.fillText(String.format("f'(x) GIA TỐC x%.2f", getAccelerationMultiplier()), getCenterX() - 58, y - 24);
        }
    }
}
