package org.example.hustler.entity.enemy.boss;

import org.example.hustler.combat.InfiniteLoopZone;
import org.example.hustler.combat.LaserSweepHazard;
import org.example.hustler.entity.Player;
import org.example.hustler.entity.enemy.CourseBoss;

/**
 * Chiêu hỗ trợ Màn 1 (Đại Số Tuyến Tính):
 * Vùng Ma Trận làm chậm ({@code det(A)=0}) kết hợp thêm 1 Tia Laser Ma Trận quét ngang (sát đất / tầng bục)
 * hoặc quét dọc qua các bục nhảy để ép người chơi liên tục di chuyển và tận dụng bục nhảy.
 */
public class MatrixLaserSupportBehavior implements SupportZoneBehavior {

    private int castCount = 0;

    @Override
    public InfiniteLoopZone castSupportSkill(CourseBoss boss, Player target) {
        double zoneX = (target != null) ? target.getCenterX() : boss.getCenterX() - 200.0;
        double zoneY = (target != null) ? target.getCenterY() : boss.getCenterY();

        InfiniteLoopZone matrixSlowZone = new InfiniteLoopZone(
                zoneX, zoneY,
                CourseBoss.SUPPORT_SLOW_ZONE_RADIUS, 3.0, 0.42,
                boss.getDamage() * 0.12
        ).withLabel(boss.getTrapZoneLabel());
        boss.spawnLoopZone(matrixSlowZone);

        if (target != null && !target.isDead()) {
            matrixSlowZone.applyEffectIfInside(target, 0.0);
        }

        // Bổ sung 1 tia laser quét ngang (tầng đất / tầng bục) hoặc quét dọc qua các bục nhảy
        double groundY = boss.getLastGroundY();
        double roomW = boss.getRoomWidth();
        double laserDps = boss.getDamage() * 1.15;
        LaserSweepHazard laser;

        if (castCount % 2 == 1) {
            // Tia laser cột dọc quét ngang qua các bục nhảy
            boolean fromLeft = (target == null) || (target.getCenterX() >= roomW * 0.5);
            double startX = fromLeft ? 120.0 : (roomW - 180.0);
            double sweepVx = fromLeft ? 280.0 : -280.0;
            laser = LaserSweepHazard.createVerticalColumnSweep(
                    startX, groundY, sweepVx, 0.85, 2.2, laserDps, "LASER MA TRẬN"
            );
        } else if (target != null && (target.getY() + target.getHeight()) < groundY - 30.0) {
            // Người chơi đang đứng trên bục -> quét ngang ở tầng trên buộc nhấn [S] tụt bục!
            laser = LaserSweepHazard.createUpperPlatformSweep(
                    roomW, target.getCenterY(), 0.85, 0.95, laserDps, "LASER MA TRẬN"
            );
        } else {
            // Người chơi dưới mặt đất -> quét sát mặt đất buộc nhấn [W/SPACE] nhảy lên bục!
            laser = LaserSweepHazard.createGroundSweep(
                    roomW, groundY, 0.85, 0.95, laserDps, "LASER MA TRẬN"
            );
        }

        boss.spawnHazard(laser);
        castCount++;
        return matrixSlowZone;
    }

    @Override
    public String getSupportSkillName() {
        return "Vùng Ma Trận + Tia Laser Quét Bục";
    }
}
