package org.example.hustler.entity.enemy;

import org.example.hustler.entity.enemy.boss.AsymptotePullSupportBehavior;
import org.example.hustler.entity.enemy.boss.DerivativeSubBossRule;
import org.example.hustler.entity.enemy.boss.GuardSquadProfile;
import org.example.hustler.entity.enemy.boss.IntegralRainThresholdAction;

/**
 * Màn 2 (Giải Tích 1 — Mã học phần MI1111): Địa hình &amp; Tốc độ.
 * <ul>
 *   <li><b>Phá bất tử &amp; Boss phụ:</b> Boss phụ <i>Đạo Hàm</i> tăng tốc liên tục khi truy đuổi, reset tốc độ khi người chơi nhảy lên bục cao ({@link DerivativeSubBossRule}).</li>
 *   <li><b>Chiêu hỗ trợ:</b> Thay vùng làm chậm bằng <i>Vùng Tiệm Cận</i> hút người chơi vào tâm ({@link AsymptotePullSupportBehavior}).</li>
 *   <li><b>Pha độ khó cao:</b> Dịch chuyển lên bục cao nhất và kích hoạt <i>Mưa Tích Phân</i> bị chắn bởi các bục nhảy ({@link IntegralRainThresholdAction}).</li>
 *   <li><b>Lính gác:</b> Lính bay cận chiến lơ lửng lao xuống bổ nhào vào người chơi trên bục cao, không bắn đạn ({@link GuardSquadProfile#calculusFlyingDive()}).</li>
 * </ul>
 */
public class CalculusBoss extends CourseBoss {

    public static final String BOSS_DISPLAY_NAME = "Giải Tích 1";
    public static final double DEFAULT_MAX_HEALTH = 750.0;
    public static final double DEFAULT_DAMAGE = 22.0;
    public static final double DEFAULT_SPEED = 150.0;

    public CalculusBoss(double x, double y) {
        this(x, y, DEFAULT_MAX_HEALTH, DEFAULT_DAMAGE, DEFAULT_SPEED);
    }

    public CalculusBoss(double x, double y, double maxHealth, double damage, double speed) {
        super(BOSS_DISPLAY_NAME, 1, "MI1111", "∫dx", "lim x->x0",
                x, y, maxHealth, damage, speed,
                new DerivativeSubBossRule(),
                new AsymptotePullSupportBehavior(),
                new IntegralRainThresholdAction(),
                GuardSquadProfile.calculusFlyingDive());
        loadSpriteFromResource("/images/enemies/boss_calculus_walk.png");
        configureStoryBarks(
                "23:59 sắp điểm rồi. Cậu vẫn đang đứng tính toán à?",
                "Bạn cậu đi thực tập hết rồi đấy — cậu vẫn đứng yên sao?",
                "Áp lực thời gian sẽ nghiền nát những kẻ chậm chân!"
        );
    }
}
