package org.example.hustler.entity.enemy.boss;

import javafx.scene.canvas.GraphicsContext;
import org.example.hustler.entity.Player;
import org.example.hustler.entity.enemy.CourseBoss;

/**
 * Strategy Pattern ({@code PhaseThresholdAction}): Tách bạch hành động đặc biệt khi Boss tụt qua mốc máu ở độ khó cao:
 * <ul>
 *   <li>Màn 1 ({@link KnockbackAoEThresholdAction}): Dịch chuyển ra xa, tung đòn AoE kèm đẩy lùi (knockback) người chơi về rìa màn hình.</li>
 *   <li>Màn 2 ({@link IntegralRainThresholdAction}): Dịch chuyển lên bục cao nhất và kích hoạt <i>Mưa Tích Phân</i> (các bục nhảy chắn mưa).</li>
 *   <li>Màn 3 ({@link PointerHealLinkThresholdAction}): Triệu hồi 2 thực thể <i>Con trỏ</i> nối dây hồi máu liên tục &amp; giảm sát thương cho Boss.</li>
 *   <li>Màn 4 ({@link SprintDashThresholdAction}): Dưới 30% HP chuyển sang <i>Pha Nước Rút</i> — lướt cận chiến liên hoàn kèm sóng xung kích.</li>
 * </ul>
 */
public interface PhaseThresholdAction {

    void checkAndTrigger(CourseBoss boss, Player target);

    /**
     * Cập nhật hành động đang diễn ra. Trả về {@code true} nếu hành động này đang chiếm quyền điều khiển chuyển động của Boss.
     */
    boolean updateActiveAction(CourseBoss boss, Player target, double deltaTime);

    boolean isActionActive();

    /**
     * Trả về {@code true} khi Boss đang trong nhịp gồng chiêu / lướt không thể bị ngắt quãng bởi AI di chuyển thường hoặc Choáng.
     */
    default boolean blocksStandardMovement() {
        return isActionActive();
    }

    default boolean shouldHaltGuardSummoning(CourseBoss boss) {
        return false;
    }

    default double modifyIncomingDamage(CourseBoss boss, double rawDamage) {
        return rawDamage;
    }

    int getTriggerCount();

    String getActiveStatusText();

    default void renderOverlay(CourseBoss boss, GraphicsContext gc) {
    }
}
