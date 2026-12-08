package org.example.hustler.entity.enemy;

import org.example.hustler.entity.Player;
import org.example.hustler.entity.enemy.boss.GuardSquadProfile;
import org.example.hustler.entity.enemy.boss.MatrixLaserSupportBehavior;
import org.example.hustler.entity.enemy.boss.PointerHealLinkThresholdAction;
import org.example.hustler.entity.enemy.boss.RecursiveCloneSubBossRule;

/**
 * Chương IV-B (Phòng Nghiên Cứu &amp; Khu Triển Lãm Công Nghệ): <b>The Perfectionist — Kẻ Cầu Toàn</b>.
 * <ul>
 *   <li><b>Tạo bản sao thích nghi:</b> Dùng {@link RecursiveCloneSubBossRule} — khi hạ bản thể phụ sẽ tách thành 2 bản sao nhanh hơn.</li>
 *   <li><b>Quét laser chính xác:</b> {@link MatrixLaserSupportBehavior} kết hợp vùng làm chậm và tia laser ngang/dọc qua các bục nhảy.</li>
 *   <li><b>Tự sửa chữa &amp; nâng cấp:</b> Có nhịp tự hồi phục nhẹ mỗi {@value #SELF_REPAIR_INTERVAL_SECONDS}s (bị ngắt nếu đang bị choáng)
 *       và triệu hồi 2 thực thể Con Trỏ nối dây hồi máu ở độ khó cao ({@link PointerHealLinkThresholdAction}).</li>
 *   <li><b>Đội hộ vệ sửa chữa:</b> {@link GuardSquadProfile#thesisSlowAndHealer()} gồm Lính Hộ Vệ hồi máu &amp; Lính Hào Quang làm chậm (0% bắn đạn).</li>
 * </ul>
 */
public class PerfectionistBoss extends CourseBoss {

    public static final String BOSS_DISPLAY_NAME = "Kẻ Cầu Toàn (The Perfectionist)";
    public static final double DEFAULT_MAX_HEALTH = 1120.0;
    public static final double DEFAULT_DAMAGE = 34.0;
    public static final double DEFAULT_SPEED = 162.0;
    public static final double SELF_REPAIR_INTERVAL_SECONDS = 12.0;
    public static final double SELF_REPAIR_HEAL_RATIO = 0.025;

    private double selfRepairTimer = 0.0;
    private int selfRepairPulseCount = 0;

    public PerfectionistBoss(double x, double y) {
        this(x, y, DEFAULT_MAX_HEALTH, DEFAULT_DAMAGE, DEFAULT_SPEED);
    }

    public PerfectionistBoss(double x, double y, double maxHealth, double damage, double speed) {
        super(BOSS_DISPLAY_NAME, 4, "PERF99", "99.9%", "OPTIMIZE!",
                x, y, maxHealth, damage, speed,
                new RecursiveCloneSubBossRule(),
                new MatrixLaserSupportBehavior(),
                new PointerHealLinkThresholdAction(),
                GuardSquadProfile.thesisSlowAndHealer());
        loadSpriteFromResource("/images/enemies/boss_perfectionist_walk.png");
        configureStoryBarks(
                "Chưa tối ưu! Làm lại! 99% vẫn là thất bại!",
                "Phát hiện sai sót! Kích hoạt giao thức tự sửa chữa & bản sao!",
                "Không được phép tồn tại một lỗi nhỏ nào trong hệ thống!"
        );
    }

    @Override
    protected void onBeforeStrategyUpdate(double deltaTime, Player player) {
        super.onBeforeStrategyUpdate(deltaTime, player);
        if (deltaTime <= 0 || isDead() || isStunned() || isInvulnerableUntilMinionsSpawned()) {
            return;
        }
        if (getHealth() < getMaxHealth()) {
            selfRepairTimer += deltaTime;
            if (selfRepairTimer >= SELF_REPAIR_INTERVAL_SECONDS) {
                selfRepairTimer -= SELF_REPAIR_INTERVAL_SECONDS;
                double healAmount = getMaxHealth() * SELF_REPAIR_HEAL_RATIO;
                setHealth(Math.min(getMaxHealth(), getHealth() + healAmount));
                selfRepairPulseCount++;
                sayBark("⚙ Tự sửa chữa hệ thống — chưa đạt 100%!", 2.8);
            }
        }
    }

    public int getSelfRepairPulseCount() {
        return selfRepairPulseCount;
    }
}
