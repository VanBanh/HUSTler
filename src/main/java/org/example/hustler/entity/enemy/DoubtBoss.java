package org.example.hustler.entity.enemy;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcType;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.hustler.entity.Player;
import org.example.hustler.entity.enemy.boss.GuardSquadProfile;
import org.example.hustler.entity.enemy.boss.InfiniteLoopRewindSupportBehavior;
import org.example.hustler.entity.enemy.boss.InvulnerabilityRule;
import org.example.hustler.entity.enemy.boss.SprintDashThresholdAction;

/**
 * Chương III-B (Phòng KTX U Ám &amp; Mê Cung Code): <b>The Doubt — Bản Ngã Hoài Nghi</b>.
 * <ul>
 *   <li><b>Đấu tay đôi 1-vs-1 (Mirror Fight):</b> Không bật khiên đầu trận ({@link InvulnerabilityRule#none()})
 *       và không triệu hồi lính gác ({@link GuardSquadProfile#none()}).</li>
 *   <li><b>Càng ít máu càng hung hãn:</b> Hệ số tốc độ tăng dần lên tối đa {@value #MAX_AGGRESSION_SPEED_MULTIPLIER}x
 *       khi lượng HP giảm xuống, kết hợp lướt liên hoàn ({@link SprintDashThresholdAction}) và
 *       vòng lặp kéo ngược ({@link InfiniteLoopRewindSupportBehavior}).</li>
 *   <li><b>Tạo hình:</b> Bóng đen tím mang hình hài giống hệt Minh Khôi với đôi mắt đỏ rực.</li>
 * </ul>
 */
public class DoubtBoss extends CourseBoss {

    public static final String BOSS_DISPLAY_NAME = "Bản Ngã Hoài Nghi (The Doubt)";
    public static final double DEFAULT_MAX_HEALTH = 860.0;
    public static final double DEFAULT_DAMAGE = 15.0;
    public static final double DEFAULT_SPEED = 172.0;
    public static final double MAX_AGGRESSION_SPEED_MULTIPLIER = 1.32;

    private static final Color SHADOW_AURA = Color.rgb(168, 85, 247, 0.24);
    private static final Color SHADOW_BODY = Color.web("#1E1B4B");
    private static final Color SHADOW_OUTLINE = Color.web("#A855F7");
    private static final Color CRIMSON_EYE = Color.web("#EF4444");
    private static final Color CRIMSON_SLASH = Color.web("#F43F5E");
    private static final Font TAG_FONT = Font.font("Monospaced", FontWeight.EXTRA_BOLD, 12);

    private double mirrorSupportTimer = 0.0;

    public DoubtBoss(double x, double y) {
        this(x, y, DEFAULT_MAX_HEALTH, DEFAULT_DAMAGE, DEFAULT_SPEED);
    }

    public DoubtBoss(double x, double y, double maxHealth, double damage, double speed) {
        super(BOSS_DISPLAY_NAME, 3, "DOUBT", "THE DOUBT", "self.doubt()",
                x, y, maxHealth, damage, speed,
                InvulnerabilityRule.none(),
                new InfiniteLoopRewindSupportBehavior(),
                new SprintDashThresholdAction(),
                GuardSquadProfile.none());
        loadSpriteFromResource("/images/enemies/boss_doubt_walk.png");
        configureStoryBarks(
                "Nhìn lại mày xem. Bạn bè bỏ đi hết rồi. Dự án cũng hỏng rồi.",
                "Mày thực sự nghĩ mình có thể tốt nghiệp sao?",
                "Từ bỏ đi! Quay về làm một người bình thường không sướng hơn à?!"
        );
    }

    @Override
    public boolean isGuardSummoningHalted() {
        return true;
    }

    /**
     * Hệ số tăng tốc theo lượng máu đã mất (1.0x lúc đầy máu -> tối đa 1.32x lúc gần cạn máu).
     */
    public double getAggressionSpeedMultiplier() {
        double missingRatio = Math.clamp(1.0 - getHealthPercentage(), 0.0, 1.0);
        return 1.0 + missingRatio * (MAX_AGGRESSION_SPEED_MULTIPLIER - 1.0);
    }

    @Override
    public double getSpeed() {
        return super.getSpeed() * getAggressionSpeedMultiplier();
    }

    @Override
    protected void onBeforeStrategyUpdate(double deltaTime, Player player) {
        super.onBeforeStrategyUpdate(deltaTime, player);
        if (deltaTime > 0 && player != null && !player.isDead() && !isStunned()) {
            mirrorSupportTimer += deltaTime;
            double interval = getEffectiveSupportControlInterval() * 0.90;
            if (mirrorSupportTimer >= interval) {
                mirrorSupportTimer -= interval;
                castSupportCrowdControl(player);
            }
        }
    }

    @Override
    public void render(GraphicsContext gc) {
        if (!active || isDead() || gc == null) {
            return;
        }
        if (getPhaseThresholdAction() != null) {
            getPhaseThresholdAction().renderOverlay(this, gc);
        }

        double cx = getCenterX();
        double stride = isStunned() ? 0.0 : Math.sin(animTimer * 1.55) * 9.0;

        // Hào quang tím-đỏ bất ổn bao quanh bản ngã bóng tối
        double pulse = 1.0 + 0.07 * Math.sin(animTimer * 4.2);
        gc.setFill(SHADOW_AURA);
        gc.fillOval(cx - (width * 0.72) * pulse, y - 10, width * 1.44 * pulse, height + 20);

        if (isMeleeSmashing()) {
            gc.setStroke(CRIMSON_SLASH);
            gc.setLineWidth(8.5);
            double slashX = (facingDirection >= 0) ? cx : (cx - 125);
            gc.strokeArc(slashX, y + 10, 125, 92, facingDirection >= 0 ? -65 : 115, 130, ArcType.OPEN);
        }

        // Tạo hình bóng đen giống hệt sinh viên Minh Khôi
        gc.setStroke(Color.web("#0F172A"));
        gc.setLineWidth(9.0);
        gc.strokeLine(cx - 13, y + height - 28, cx - 15 + stride, y + height);
        gc.strokeLine(cx + 13, y + height - 28, cx + 15 - stride, y + height);

        gc.setFill(SHADOW_BODY);
        gc.fillRoundRect(x + 14, y + 32, width - 28, height - 56, 14, 14);
        gc.setStroke(isSlowed() ? Color.web("#00E5FF") : SHADOW_OUTLINE);
        gc.setLineWidth(2.8);
        gc.strokeRoundRect(x + 14, y + 32, width - 28, height - 56, 14, 14);

        gc.setFill(SHADOW_BODY);
        gc.fillOval(cx - 18, y + 4, 36, 30);
        gc.setStroke(SHADOW_OUTLINE);
        gc.setLineWidth(2.2);
        gc.strokeOval(cx - 18, y + 4, 36, 30);

        // Đôi mắt đỏ rực của Bản Ngã Hoài Nghi
        double eyeOffset = facingDirection >= 0 ? 3.0 : -3.0;
        gc.setFill(CRIMSON_EYE);
        gc.fillOval(cx - 9 + eyeOffset, y + 15, 6.5, 6.5);
        gc.fillOval(cx + 3 + eyeOffset, y + 15, 6.5, 6.5);

        gc.setFill(Color.web("#E9D5FF"));
        gc.setFont(TAG_FONT);
        gc.fillText("THE DOUBT", cx - 32, y + 66);

        renderCrowdControlEffects(gc);
        renderBarkBubble(gc);
        renderBossHud(gc);
    }
}
