package org.example.hustler.entity.enemy.boss;

import org.example.hustler.combat.AsymptoteZone;
import org.example.hustler.combat.InfiniteLoopZone;
import org.example.hustler.combat.LaserSweepHazard;
import org.example.hustler.entity.Player;
import org.example.hustler.entity.enemy.CourseBoss;

/**
 * Chiêu hỗ trợ Màn 2 (Giải Tích 1):
 * Thay thế hoàn toàn vùng làm chậm bằng <b>Vùng Tiệm Cận ({@link AsymptoteZone})</b> hút người chơi về phía tâm,
 * đồng thời phân bổ thêm đường tiếp tuyến quét tầng thấp/tầng cao để phát huy hệ thống bục nhảy.
 */
public class AsymptotePullSupportBehavior implements SupportZoneBehavior {

    public static final double ASYMPTOTE_RADIUS = 205.0;
    public static final double ASYMPTOTE_PULL_SPEED = 205.0;
    private int castCounter = 0;

    @Override
    public InfiniteLoopZone castSupportSkill(CourseBoss boss, Player target) {
        double groundY = boss.getLastGroundY();
        double zoneX = (target != null)
                ? Math.clamp(target.getCenterX() + ((castCounter % 2 == 0) ? 90.0 : -90.0), 220.0, boss.getRoomWidth() - 220.0)
                : boss.getCenterX() - 220.0;
        double zoneY = (target != null) ? target.getCenterY() : (groundY - 60.0);

        AsymptoteZone pullZone = new AsymptoteZone(
                zoneX, zoneY,
                ASYMPTOTE_RADIUS, 3.4,
                ASYMPTOTE_PULL_SPEED,
                boss.getDamage() * 0.14
        ).withLabel("lim x->x0 [TIỆM CẬN]");
        boss.spawnLoopZone(pullZone);

        // Xen kẽ tia tiếp tuyến quét sát đất / tầng bục để thúc đẩy di chuyển trên địa hình
        if (castCounter % 2 == 1) {
            boolean playerOnPlatform = target != null && (target.getY() + target.getHeight()) < groundY - 30.0;
            LaserSweepHazard tangentBeam = playerOnPlatform
                    ? LaserSweepHazard.createUpperPlatformSweep(
                    boss.getRoomWidth(), target.getCenterY(), 0.80, 0.85, boss.getDamage() * 1.1, "TIẾP TUYẾN")
                    : LaserSweepHazard.createGroundSweep(
                    boss.getRoomWidth(), groundY, 0.80, 0.85, boss.getDamage() * 1.1, "TIẾP TUYẾN");
            boss.spawnHazard(tangentBeam);
        }

        castCounter++;
        return pullZone;
    }

    @Override
    public String getSupportSkillName() {
        return "Vùng Tiệm Cận Hút Tâm";
    }
}
