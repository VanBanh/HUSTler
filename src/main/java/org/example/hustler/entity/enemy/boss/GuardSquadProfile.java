package org.example.hustler.entity.enemy.boss;

import org.example.hustler.entity.enemy.BomberGuardEnemy;
import org.example.hustler.entity.enemy.CalculusDiveGuardEnemy;
import org.example.hustler.entity.enemy.Enemy;
import org.example.hustler.entity.enemy.GuardMinionEnemy;
import org.example.hustler.entity.enemy.HealerGuardEnemy;
import org.example.hustler.entity.enemy.PlatformEnemy;
import org.example.hustler.entity.enemy.SlowAuraGuardEnemy;

/**
 * Strategy / Factory ({@code GuardSquadProfile}) định nghĩa loại Lính Gác triệu hồi theo từng màn chơi.
 * <p>
 * Tuân thủ ràng buộc toàn cục: <b>100% Lính Gác ở cả 4 màn đều KHÔNG bắn đạn tầm xa</b>
 * (chỉ cận chiến, lao bổ nhào, cảm tử tự nổ hoặc tỏa hào quang/hồi máu).
 */
@FunctionalInterface
public interface GuardSquadProfile {

    Enemy createGuard(PlatformEnemy summoner, int indexInWave, double spawnX, double groundY, double postOffsetX);

    /**
     * Màn 1 (Đại Số Tuyến Tính): Lính gác cận chiến đi bộ cơ bản, áp sát và cản đường.
     */
    static GuardSquadProfile algebraWalkingMelee() {
        return (summoner, indexInWave, spawnX, groundY, postOffsetX) ->
                new GuardMinionEnemy(spawnX, groundY - GuardMinionEnemy.DEFAULT_HEIGHT, summoner, postOffsetX, groundY);
    }

    /**
     * Màn 2 (Giải Tích 1): Lính bay cận chiến lơ lửng trên không, lao bổ nhào vào người chơi trên bục cao (KHÔNG bắn đạn).
     */
    static GuardSquadProfile calculusFlyingDive() {
        return (summoner, indexInWave, spawnX, groundY, postOffsetX) -> {
            double altitudeY = 230.0 + (Math.floorMod(indexInWave, 3) * 55.0);
            return new CalculusDiveGuardEnemy(spawnX, altitudeY, groundY);
        };
    }

    /**
     * Màn 3 (CTDL &amp; GT): Lính cảm tử chạy nhanh áp sát rồi tự phát nổ vùng (có cảnh báo trước khi nổ, KHÔNG bắn đạn).
     */
    static GuardSquadProfile dsaSuicideBomber() {
        return (summoner, indexInWave, spawnX, groundY, postOffsetX) ->
                new BomberGuardEnemy(spawnX, groundY - BomberGuardEnemy.DEFAULT_HEIGHT, groundY);
    }

    /**
     * Màn 4 (Trùm Cuối — Đồ Án / Tốt Nghiệp): Kết hợp Lính cận chiến hào quang làm chậm và Lính hộ vệ tỏa sóng hồi máu (KHÔNG bắn đạn).
     */
    static GuardSquadProfile thesisSlowAndHealer() {
        return (summoner, indexInWave, spawnX, groundY, postOffsetX) -> {
            // Đan xen: vị trí lẻ (hoặc mỗi 3 con có 1-2 Hộ Vệ) đứng gần Boss hồi máu, còn lại áp sát tỏa hào quang làm chậm
            if (Math.floorMod(indexInWave, 3) == 1) {
                double escortOffset = (indexInWave % 2 == 0) ? -85.0 : 85.0;
                return new HealerGuardEnemy(spawnX, groundY - HealerGuardEnemy.DEFAULT_HEIGHT, summoner, escortOffset, groundY);
            }
            return new SlowAuraGuardEnemy(spawnX, groundY - SlowAuraGuardEnemy.DEFAULT_HEIGHT, summoner, postOffsetX, groundY);
        };
    }

    /**
     * Chế độ đấu tay đôi 1-vs-1 (dùng cho {@code DoubtBoss} — Bản Ngã Hoài Nghi): không triệu hồi Lính Gác.
     */
    static GuardSquadProfile none() {
        return (summoner, indexInWave, spawnX, groundY, postOffsetX) -> null;
    }
}
