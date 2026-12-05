package org.example.hustler.entity.enemy.boss;

import org.example.hustler.entity.enemy.CourseBoss;
import org.example.hustler.entity.enemy.DerivativeSubBoss;
import org.example.hustler.entity.enemy.MidtermSubBoss;

/**
 * Quy tắc Bất tử Màn 2 (Giải Tích 1):
 * Triệu hồi Boss phụ <b>Đạo Hàm ({@link DerivativeSubBoss})</b> có cơ chế Gia tốc khi truy đuổi liên tục
 * và reset tốc độ khi người chơi nhảy lên bục cao cắt tầm nhìn. Hạ Boss phụ để phá bất tử Boss chính.
 */
public class DerivativeSubBossRule extends MidtermSubBossRule {

    @Override
    protected MidtermSubBoss createSubBossInstance(CourseBoss boss, double spawnX, double spawnY,
                                                   double subMaxHp, double subDamage, double subSpeed) {
        return new DerivativeSubBoss(boss.getName(), boss.getCourseCode(),
                spawnX, spawnY, subMaxHp, subDamage, Math.min(subSpeed, 145.0));
    }

    @Override
    public String getShieldStatusText(CourseBoss boss) {
        MidtermSubBoss sub = getPrimaryMidtermSubBoss();
        if (sub instanceof DerivativeSubBoss deriv) {
            return String.format("KHIÊN ĐẠO HÀM — Hạ Boss phụ Gia Tốc [%.0f%% HP | Tốc độ x%.2f — Nhảy bục cao để Reset!]",
                    deriv.getHealthPercentage() * 100.0, deriv.getAccelerationMultiplier());
        }
        return super.getShieldStatusText(boss);
    }
}
