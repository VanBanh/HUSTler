package org.example.hustler.entity.enemy.boss;

import org.example.hustler.combat.InfiniteLoopZone;
import org.example.hustler.entity.Player;
import org.example.hustler.entity.enemy.CourseBoss;

/**
 * Strategy Pattern ({@code SupportZoneBehavior}): Tách bạch kỹ năng Vùng Hỗ Trợ &amp; Tia Quét Địa Hình của Boss ở 4 màn chơi:
 * <ul>
 *   <li>Màn 1 ({@link MatrixLaserSupportBehavior}): Vùng Ma Trận làm chậm + 1 Tia Laser quét ngang/dọc qua các bục nhảy.</li>
 *   <li>Màn 2 ({@link AsymptotePullSupportBehavior}): Vùng Tiệm Cận hút người chơi vào tâm + sóng quét phân tầng.</li>
 *   <li>Màn 3 ({@link InfiniteLoopRewindSupportBehavior}): Vòng lặp vô hạn {@code while(true)} giật ngược sau 2s + choáng ngắn.</li>
 *   <li>Màn 4 ({@link DeadlineHybridSupportBehavior}): Luân phiên ngẫu nhiên giữa Vùng làm chậm và Tia quét ngang tốc độ cao.</li>
 * </ul>
 */
public interface SupportZoneBehavior {

    InfiniteLoopZone castSupportSkill(CourseBoss boss, Player target);

    String getSupportSkillName();
}
