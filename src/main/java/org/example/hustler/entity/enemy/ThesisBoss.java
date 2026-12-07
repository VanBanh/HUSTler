package org.example.hustler.entity.enemy;

import org.example.hustler.entity.Player;
import org.example.hustler.entity.enemy.boss.DeadlineHybridSupportBehavior;
import org.example.hustler.entity.enemy.boss.GuardSquadProfile;
import org.example.hustler.entity.enemy.boss.PeriodicDeadlineShieldRule;
import org.example.hustler.entity.enemy.boss.SprintDashThresholdAction;

/**
 * Màn 4 (Trùm Cuối — Đồ Án / Tốt Nghiệp, Mã học phần IT4995): Áp lực &amp; Đa giai đoạn.
 * <ul>
 *   <li><b>Phá bất tử &amp; Boss phụ:</b> <i>Khiên Deadline</i> — KHÔNG bất tử ngay từ đầu, tự bật khiên định kỳ mỗi 15 giây
 *       kèm các mục tiêu <i>Bug</i> trên bục nhảy; phá hết Bug để tắt khiên ({@link PeriodicDeadlineShieldRule}).</li>
 *   <li><b>Chiêu hỗ trợ:</b> Luân phiên ngẫu nhiên giữa vùng làm chậm và tia quét ngang tốc độ cao ({@link DeadlineHybridSupportBehavior}).</li>
 *   <li><b>Pha độ khó cao (&lt; 30% HP — Pha Nước rút):</b> Không dịch chuyển ra xa nữa mà lướt cận chiến liên hoàn kèm sóng xung kích ({@link SprintDashThresholdAction}).</li>
 *   <li><b>Lính gác:</b> Kết hợp Lính cận chiến hào quang làm chậm và Lính hộ vệ tỏa sóng hồi máu định kỳ quanh Boss, không bắn đạn ({@link GuardSquadProfile#thesisSlowAndHealer()}).</li>
 * </ul>
 */
public class ThesisBoss extends CourseBoss {

    public static final String BOSS_DISPLAY_NAME = "Hội Đồng Đồ Án Tốt Nghiệp";
    public static final double DEFAULT_MAX_HEALTH = 1350.0;
    public static final double DEFAULT_DAMAGE = 17.0;
    public static final double DEFAULT_SPEED = 175.0;

    private double closeCombatSupportTimer = 0.0;

    public ThesisBoss(double x, double y) {
        this(x, y, DEFAULT_MAX_HEALTH, DEFAULT_DAMAGE, DEFAULT_SPEED);
    }

    public ThesisBoss(double x, double y, double maxHealth, double damage, double speed) {
        super(BOSS_DISPLAY_NAME, 4, "IT4995", "ĐATN", "DEADLINE!",
                x, y, maxHealth, damage, speed,
                new PeriodicDeadlineShieldRule(),
                new DeadlineHybridSupportBehavior(),
                new SprintDashThresholdAction(),
                GuardSquadProfile.thesisSlowAndHealer());
        loadSpriteFromResource("/images/enemies/boss_thesis_walk.png");
        configureStoryBarks(
                "Năm năm trước, cậu đã hứa điều gì trước Cổng Parabol?",
                "Khiên Deadline bật lên rồi — hãy chứng minh bản lĩnh kỹ sư!",
                "Pha nước rút cuối cùng! Cậu có dám đi hết con đường này không?"
        );
    }

    @Override
    protected void onBeforeStrategyUpdate(double deltaTime, Player player) {
        super.onBeforeStrategyUpdate(deltaTime, player);
        // Đảm bảo Trùm Cuối vẫn tung đều đặn chiêu hỗ trợ luân phiên (Vùng Chậm / Tia Quét Ngang Tốc Độ Cao)
        // ngay cả khi người chơi áp sát tầm gần hoặc khi bước sang Phase 3!
        if (deltaTime > 0 && player != null && !player.isDead()
                && (distanceTo(player) < 280.0 || getCurrentPhase() == 3)) {
            closeCombatSupportTimer += deltaTime;
            double interval = getEffectiveSupportControlInterval() * 0.70;
            if (closeCombatSupportTimer >= interval) {
                closeCombatSupportTimer -= interval;
                castSupportCrowdControl(player);
            }
        }
    }
}
