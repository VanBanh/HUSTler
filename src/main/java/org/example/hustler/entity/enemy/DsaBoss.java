package org.example.hustler.entity.enemy;

import org.example.hustler.entity.enemy.boss.GuardSquadProfile;
import org.example.hustler.entity.enemy.boss.InfiniteLoopRewindSupportBehavior;
import org.example.hustler.entity.enemy.boss.PointerHealLinkThresholdAction;
import org.example.hustler.entity.enemy.boss.RecursiveCloneSubBossRule;

/**
 * Màn 3 (CTDL &amp; GT — Mã học phần IT3011): Đệ quy &amp; Xử lý đám đông.
 * <ul>
 *   <li><b>Phá bất tử &amp; Boss phụ:</b> <i>Phân thân Đệ quy</i> — khi hạ Boss phụ tách thành 2 bản sao nhỏ hơn, chạy nhanh hơn; diệt sạch mới phá bất tử ({@link RecursiveCloneSubBossRule}).</li>
 *   <li><b>Chiêu hỗ trợ:</b> <i>Vòng lặp vô hạn (Loop)</i> — đứng quá 2 giây bị giật ngược về vị trí vào vùng kèm choáng ngắn ({@link InfiniteLoopRewindSupportBehavior}).</li>
 *   <li><b>Pha độ khó cao:</b> Triệu hồi 2 thực thể <i>Con trỏ</i> nối dây liên kết hồi máu liên tục cho Boss ({@link PointerHealLinkThresholdAction}).</li>
 *   <li><b>Lính gác:</b> Lính cảm tử chạy nhanh áp sát rồi tự phát nổ vùng sau cảnh báo ngắn, không bắn đạn ({@link GuardSquadProfile#dsaSuicideBomber()}).</li>
 * </ul>
 */
public class DsaBoss extends CourseBoss {

    public static final String BOSS_DISPLAY_NAME = "Cấu Trúc Dữ Liệu & Giải Thuật";
    public static final double DEFAULT_MAX_HEALTH = 920.0;
    public static final double DEFAULT_DAMAGE = 14.0;
    public static final double DEFAULT_SPEED = 160.0;

    public DsaBoss(double x, double y) {
        this(x, y, DEFAULT_MAX_HEALTH, DEFAULT_DAMAGE, DEFAULT_SPEED);
    }

    public DsaBoss(double x, double y, double maxHealth, double damage, double speed) {
        super(BOSS_DISPLAY_NAME, 2, "IT3011", "DSA", "while(true)",
                x, y, maxHealth, damage, speed,
                new RecursiveCloneSubBossRule(),
                new InfiniteLoopRewindSupportBehavior(),
                new PointerHealLinkThresholdAction(),
                GuardSquadProfile.dsaSuicideBomber());
        loadSpriteFromResource("/images/enemies/boss_dsa_walk.png");
        configureStoryBarks(
                "Càng vùng vẫy, nỗi lo lại càng đệ quy nhân đôi!",
                "Vòng lặp thất bại sẽ luôn kéo cậu về vạch xuất phát!",
                "while (true) — cậu không thoát khỏi vòng lặp này được đâu!"
        );
    }
}
