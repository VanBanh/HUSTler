package org.example.hustler.entity.enemy;

import org.example.hustler.entity.enemy.boss.GuardSquadProfile;
import org.example.hustler.entity.enemy.boss.KnockbackAoEThresholdAction;
import org.example.hustler.entity.enemy.boss.MatrixLaserSupportBehavior;
import org.example.hustler.entity.enemy.boss.MidtermSubBossRule;

/**
 * Màn 1 (Đại Số Tuyến Tính — Mã học phần MI1141): Làm quen &amp; Kiểm soát vùng.
 * <ul>
 *   <li><b>Phá bất tử &amp; Boss phụ:</b> Miễn sát thương cho tới khi hạ Boss phụ <i>Kỳ Thi Giữa Kỳ</i> ({@link MidtermSubBossRule}).</li>
 *   <li><b>Chiêu hỗ trợ:</b> Vùng Ma Trận làm chậm kèm 1 tia Laser Ma Trận quét ngang/dọc qua các bục nhảy ({@link MatrixLaserSupportBehavior}).</li>
 *   <li><b>Pha độ khó cao:</b> Dịch chuyển ra xa, tung đòn AoE kèm đẩy lùi (knockback) người chơi về rìa màn hình ({@link KnockbackAoEThresholdAction}).</li>
 *   <li><b>Lính gác:</b> Lính cận chiến đi bộ cơ bản áp sát và cản đường ({@link GuardSquadProfile#algebraWalkingMelee()}).</li>
 * </ul>
 */
public class AlgebraBoss extends CourseBoss {

    public static final String BOSS_DISPLAY_NAME = "Đại Số Tuyến Tính";
    public static final double DEFAULT_MAX_HEALTH = 650.0;
    public static final double DEFAULT_DAMAGE = 11.0;
    public static final double DEFAULT_SPEED = 145.0;

    public AlgebraBoss(double x, double y) {
        this(x, y, DEFAULT_MAX_HEALTH, DEFAULT_DAMAGE, DEFAULT_SPEED);
    }

    public AlgebraBoss(double x, double y, double maxHealth, double damage, double speed) {
        super(BOSS_DISPLAY_NAME, 1, "MI1141", "ĐẠI SỐ", "det(A)=0",
                x, y, maxHealth, damage, speed,
                new MidtermSubBossRule(),
                new MatrixLaserSupportBehavior(),
                new KnockbackAoEThresholdAction(),
                GuardSquadProfile.algebraWalkingMelee());
        loadSpriteFromResource("/images/enemies/boss_algebra_walk.png");
        configureStoryBarks(
                "Điểm 10 cấp 3 của cậu ở đây chẳng có nghĩa lý gì!",
                "Qua được Giữa Kỳ rồi sao? Giờ mới là Cuối Kỳ thật sự!",
                "Không theo kịp nhịp độ Bách Khoa thì bị đào thải thôi!"
        );
    }
}
