package org.example.hustler.entity.enemy.boss;

import org.example.hustler.combat.InfiniteLoopZone;
import org.example.hustler.combat.LaserSweepHazard;
import org.example.hustler.combat.RewindLoopZone;
import org.example.hustler.entity.Player;
import org.example.hustler.entity.enemy.CourseBoss;

/**
 * Chiêu hỗ trợ Màn 3 (CTDL &amp; GT):
 * <b>Vòng lặp vô hạn ({@link RewindLoopZone})</b> — nếu người chơi đứng bên trong quá 2 giây sẽ bị giật ngược (rewind)
 * về vị trí lúc mới bước vào vùng kèm choáng ngắn ({@code 0.25s}).
 */
public class InfiniteLoopRewindSupportBehavior implements SupportZoneBehavior {

    public static final double REWIND_ZONE_RADIUS = 196.0;
    private int castCounter = 0;

    @Override
    public InfiniteLoopZone castSupportSkill(CourseBoss boss, Player target) {
        double groundY = boss.getLastGroundY();
        double zoneX = (target != null) ? target.getCenterX() : boss.getCenterX() - 200.0;
        double zoneY = (target != null) ? target.getCenterY() : boss.getCenterY();

        RewindLoopZone rewindZone = new RewindLoopZone(
                zoneX, zoneY,
                REWIND_ZONE_RADIUS, 4.2,
                boss.getDamage() * 0.12
        ).withLabel("while(true)");
        boss.spawnLoopZone(rewindZone);

        if (target != null && !target.isDead()) {
            rewindZone.applyEffectIfInside(target, 0.0);
        }

        // Bổ trợ tia quét phân tầng ở các nhịp lẻ để ép người chơi nhảy/tụt bục thoát khỏi vòng lặp
        if (castCounter % 2 == 1) {
            boolean playerOnPlatform = target != null && (target.getY() + target.getHeight()) < groundY - 30.0;
            LaserSweepHazard sweep = playerOnPlatform
                    ? LaserSweepHazard.createUpperPlatformSweep(
                    boss.getRoomWidth(), target.getCenterY(), 0.78, 0.85, boss.getDamage() * 1.15, "STACK SWEEP")
                    : LaserSweepHazard.createGroundSweep(
                    boss.getRoomWidth(), groundY, 0.78, 0.85, boss.getDamage() * 1.15, "HEAP SWEEP");
            boss.spawnHazard(sweep);
        }

        castCounter++;
        return rewindZone;
    }

    @Override
    public String getSupportSkillName() {
        return "Vòng Lặp Vô Hạn (2s Giật Ngược)";
    }
}
