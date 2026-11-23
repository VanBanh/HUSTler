package org.example.hustler.entity.enemy;

/**
 * Boss Năm 1 (Kỳ 1): Môn "Giải Tích 1" ({@code CalculusBoss} - Mã học phần MI1111).
 * Đã được tăng thêm máu và giảm nhẹ tốc độ chạy để cân bằng trải nghiệm.
 */
public class CalculusBoss extends CourseBoss {

    public static final String BOSS_DISPLAY_NAME = "Giải Tích 1";
    public static final double DEFAULT_MAX_HEALTH = 750.0;
    public static final double DEFAULT_DAMAGE = 22.0;
    public static final double DEFAULT_SPEED = 225.0;

    public CalculusBoss(double x, double y) {
        this(x, y, DEFAULT_MAX_HEALTH, DEFAULT_DAMAGE, DEFAULT_SPEED);
    }

    public CalculusBoss(double x, double y, double maxHealth, double damage, double speed) {
        super(BOSS_DISPLAY_NAME, 1, "MI1111", "∫dx", "lim x->∞",
                x, y, maxHealth, damage, speed);
    }
}
