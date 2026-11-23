package org.example.hustler.entity.enemy;

/**
 * Boss Năm 1 (Kỳ 1): Môn "Đại Số" ({@code AlgebraBoss} - Mã học phần MI1141).
 * Tốc độ di chuyển nhanh và nhảy cơ động theo phong cách Bleach vs Naruto.
 */
public class AlgebraBoss extends CourseBoss {

    public static final String BOSS_DISPLAY_NAME = "Đại Số Tuyến Tính";
    public static final double DEFAULT_MAX_HEALTH = 450.0;
    public static final double DEFAULT_DAMAGE = 20.0;
    public static final double DEFAULT_SPEED = 275.0;

    public AlgebraBoss(double x, double y) {
        this(x, y, DEFAULT_MAX_HEALTH, DEFAULT_DAMAGE, DEFAULT_SPEED);
    }

    public AlgebraBoss(double x, double y, double maxHealth, double damage, double speed) {
        super(BOSS_DISPLAY_NAME, 1, "MI1141", "ĐẠI SỐ", "det(A)=0",
                x, y, maxHealth, damage, speed);
    }
}
