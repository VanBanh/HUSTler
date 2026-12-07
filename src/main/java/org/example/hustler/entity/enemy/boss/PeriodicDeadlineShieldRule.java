package org.example.hustler.entity.enemy.boss;

import org.example.hustler.entity.Player;
import org.example.hustler.entity.enemy.BugTargetEnemy;
import org.example.hustler.entity.enemy.CourseBoss;
import org.example.hustler.entity.enemy.Enemy;
import org.example.hustler.world.Platform;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Quy tắc Bất tử Màn 4 (Trùm Cuối — Đồ Án / Tốt Nghiệp): <b>Khiên Deadline ({@code PeriodicDeadlineShieldRule})</b>.
 * <ul>
 *   <li>Boss chính <b>KHÔNG bất tử ngay từ đầu</b> mà tự động kích hoạt khiên miễn sát thương định kỳ mỗi {@link #SHIELD_CYCLE_INTERVAL_SECONDS} (15 giây).</li>
 *   <li>Mỗi lần bật khiên, các mục tiêu <b>Bug ({@link BugTargetEnemy})</b> xuất hiện trên các bục nhảy ({@link Platform});
 *       người chơi phải nhảy lên các bục và phá vỡ toàn bộ Bug để tắt khiên.</li>
 * </ul>
 */
public class PeriodicDeadlineShieldRule implements InvulnerabilityRule {

    public static final double SHIELD_CYCLE_INTERVAL_SECONDS = 15.0;

    private final double cycleIntervalSeconds;
    private boolean periodicSystemEnabled = true;
    private boolean shieldCurrentlyUp = false;
    private double cycleTimer = 0.0;
    private int totalBugsSpawned = 0;
    private int currentWaveBugTotal = 0;
    private final List<BugTargetEnemy> activeBugs = new ArrayList<>();

    public PeriodicDeadlineShieldRule() {
        this(SHIELD_CYCLE_INTERVAL_SECONDS);
    }

    public PeriodicDeadlineShieldRule(double cycleIntervalSeconds) {
        this.cycleIntervalSeconds = Math.max(3.0, cycleIntervalSeconds);
    }

    @Override
    public void enableProtection(CourseBoss boss) {
        // Boss Màn 4 KHÔNG bất tử ngay đầu trận; chỉ kích hoạt bộ đếm 15s cho Khiên Deadline!
        this.periodicSystemEnabled = true;
        this.shieldCurrentlyUp = false;
        this.cycleTimer = 0.0;
    }

    @Override
    public void setForcedShieldState(boolean active) {
        this.shieldCurrentlyUp = active;
        if (!active) {
            this.cycleTimer = 0.0;
        }
    }

    @Override
    public void update(CourseBoss boss, Player player, double deltaTime) {
        if (!periodicSystemEnabled || boss == null || boss.isDead() || deltaTime <= 0) {
            return;
        }

        pruneDeadBugs();
        if (shieldCurrentlyUp) {
            if (activeBugs.isEmpty()) {
                shieldCurrentlyUp = false;
                cycleTimer = 0.0;
            }
            return;
        }

        cycleTimer += deltaTime;
        if (cycleTimer >= cycleIntervalSeconds) {
            cycleTimer = 0.0;
            activateDeadlineShieldWithBugs(boss);
        }
    }

    public List<BugTargetEnemy> activateDeadlineShieldWithBugs(CourseBoss boss) {
        pruneDeadBugs();
        activeBugs.clear();

        List<Platform> platforms = boss.getKnownPlatforms();
        if (platforms != null && !platforms.isEmpty()) {
            int maxBugs = Math.min(3, platforms.size());
            for (int i = 0; i < maxBugs; i++) {
                Platform p = platforms.get(i);
                double bugX = p.getX() + (p.getWidth() - BugTargetEnemy.DEFAULT_WIDTH) * 0.5;
                double bugY = p.getY() - BugTargetEnemy.DEFAULT_HEIGHT - 2.0;
                BugTargetEnemy bug = new BugTargetEnemy(bugX, bugY, boss);
                bug.setRoomWidth(boss.getRoomWidth());
                bug.setTarget(boss.getTarget());
                activeBugs.add(bug);
                boss.spawnMinion(bug);
                totalBugsSpawned++;
            }
        } else {
            // Dự phòng nếu phòng không khai báo Platform: đặt 3 Bug tỷ lệ theo kích thước phòng & mặt sàn hiện tại
            double rw = boss.getRoomWidth();
            double gy = boss.getLastGroundY();
            double[] fallbackXs = {rw * 0.22, rw * 0.50, rw * 0.78};
            double[] fallbackYs = {gy - 140.0, gy - 260.0, gy - 140.0};
            for (int i = 0; i < fallbackXs.length; i++) {
                BugTargetEnemy bug = new BugTargetEnemy(
                        fallbackXs[i], fallbackYs[i] - BugTargetEnemy.DEFAULT_HEIGHT - 2.0, boss);
                bug.setRoomWidth(rw);
                bug.setTarget(boss.getTarget());
                activeBugs.add(bug);
                boss.spawnMinion(bug);
                totalBugsSpawned++;
            }
        }

        currentWaveBugTotal = Math.max(1, activeBugs.size());
        shieldCurrentlyUp = true;
        return Collections.unmodifiableList(activeBugs);
    }

    private void pruneDeadBugs() {
        activeBugs.removeIf(b -> b == null || b.isDead() || !b.isActive());
    }

    @Override
    public boolean isInvulnerable(CourseBoss boss) {
        if (!shieldCurrentlyUp) {
            return false;
        }
        pruneDeadBugs();
        if (activeBugs.isEmpty()) {
            shieldCurrentlyUp = false;
            return false;
        }
        return true;
    }

    @Override
    public boolean shouldStandByAsSupport(CourseBoss boss) {
        // Trùm cuối vẫn trực tiếp di chuyển giao chiến ngay cả khi đang bật Khiên Deadline!
        return false;
    }

    @Override
    public Enemy getActiveSwapPartner() {
        pruneDeadBugs();
        return activeBugs.isEmpty() ? null : activeBugs.getFirst();
    }

    public List<BugTargetEnemy> getActiveBugs() {
        pruneDeadBugs();
        return Collections.unmodifiableList(activeBugs);
    }

    public double getSecondsUntilNextShield() {
        return shieldCurrentlyUp ? 0.0 : Math.max(0.0, cycleIntervalSeconds - cycleTimer);
    }

    @Override
    public int getSummonedSubEntityCount() {
        return totalBugsSpawned;
    }

    @Override
    public String getShieldStatusText(CourseBoss boss) {
        pruneDeadBugs();
        return String.format("KHIÊN DEADLINE ĐANG BẬT — Nhảy lên các bục phá hết BUG (%d/%d) để tắt khiên!",
                activeBugs.size(), Math.max(1, currentWaveBugTotal));
    }

    @Override
    public double getShieldBarRatio(CourseBoss boss) {
        if (!isInvulnerable(boss)) {
            return 0.0;
        }
        return Math.clamp((double) activeBugs.size() / Math.max(1, currentWaveBugTotal), 0.0, 1.0);
    }
}
