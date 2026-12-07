package org.example.hustler.entity.enemy.boss;

import org.example.hustler.combat.InfiniteLoopZone;
import org.example.hustler.combat.LaserSweepHazard;
import org.example.hustler.entity.Player;
import org.example.hustler.entity.enemy.CourseBoss;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Chiêu hỗ trợ Màn 4 (Trùm Cuối — Đồ Án / Tốt Nghiệp):
 * Luân phiên ngẫu nhiên giữa <b>Vùng Làm Chậm Deadline</b> và <b>Tia Quét Ngang Tốc Độ Cao</b>
 * (phân biệt rõ tầng mặt đất và tầng bục nhảy).
 */
public class DeadlineHybridSupportBehavior implements SupportZoneBehavior {

    private int consecutiveSameChoice = 0;
    private boolean lastWasLaser = false;
    private int slowZoneCount = 0;
    private int highSpeedLaserCount = 0;

    @Override
    public InfiniteLoopZone castSupportSkill(CourseBoss boss, Player target) {
        boolean chooseLaser = pickRandomAlternatingChoice();
        if (chooseLaser) {
            highSpeedLaserCount++;
            double groundY = boss.getLastGroundY();
            boolean targetOnPlatform = target != null && (target.getY() + target.getHeight()) < groundY - 30.0;

            // Tia quét ngang tốc độ cao: cảnh báo ngắn hơn bình thường (0.55s gốc), buộc phản xạ nhảy bục hoặc tụt bục bằng [S]
            LaserSweepHazard fastBeam = targetOnPlatform
                    ? LaserSweepHazard.createUpperPlatformSweep(
                    boss.getRoomWidth(), target.getCenterY(), 0.55, 0.80, boss.getDamage() * 1.35, "TIA PHẢN BIỆN")
                    : LaserSweepHazard.createGroundSweep(
                    boss.getRoomWidth(), groundY, 0.55, 0.80, boss.getDamage() * 1.35, "TIA PHẢN BIỆN");
            boss.spawnHazard(fastBeam);
            return null;
        } else {
            slowZoneCount++;
            double zoneX = (target != null) ? target.getCenterX() : boss.getCenterX() - 180.0;
            double zoneY = (target != null) ? target.getCenterY() : boss.getCenterY();

            InfiniteLoopZone slowZone = new InfiniteLoopZone(
                    zoneX, zoneY,
                    195.0, 3.2, 0.38,
                    boss.getDamage() * 0.15
            ).withLabel("DEADLINE!");
            boss.spawnLoopZone(slowZone);

            if (target != null && !target.isDead()) {
                slowZone.applyEffectIfInside(target, 0.0);
            }
            return slowZone;
        }
    }

    private boolean pickRandomAlternatingChoice() {
        boolean randomPick = ThreadLocalRandom.current().nextBoolean();
        if (consecutiveSameChoice >= 2) {
            randomPick = !lastWasLaser;
        }
        if (randomPick == lastWasLaser) {
            consecutiveSameChoice++;
        } else {
            lastWasLaser = randomPick;
            consecutiveSameChoice = 1;
        }
        return randomPick;
    }

    public int getSlowZoneCount() {
        return slowZoneCount;
    }

    public int getHighSpeedLaserCount() {
        return highSpeedLaserCount;
    }

    @Override
    public String getSupportSkillName() {
        return "Ngẫu Nhiên: Vùng Chậm / Tia Quét Cao Tốc";
    }
}
