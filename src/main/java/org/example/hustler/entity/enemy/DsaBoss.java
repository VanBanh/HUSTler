package org.example.hustler.entity.enemy;

/**
 * Boss Năm 2: "Cấu Trúc Dữ Liệu & Giải Thuật" ({@code DsaBoss} - Mã học phần IT3011).
 * Tốc độ di chuyển nhanh và nhảy cơ động theo phong cách Bleach vs Naruto.
 */
public class DsaBoss extends CourseBoss {

    public static final String BOSS_DISPLAY_NAME = "Cấu Trúc Dữ Liệu & Giải Thuật";
    public static final double DEFAULT_MAX_HEALTH = 650.0;
    public static final double DEFAULT_DAMAGE = 25.0;
    public static final double DEFAULT_SPEED = 295.0;

    public DsaBoss(double x, double y) {
        this(x, y, DEFAULT_MAX_HEALTH, DEFAULT_DAMAGE, DEFAULT_SPEED);
    }

    public DsaBoss(double x, double y, double maxHealth, double damage, double speed) {
        super(BOSS_DISPLAY_NAME, 2, "IT3011", "DSA", "while(true)",
                x, y, maxHealth, damage, speed);
        loadSpriteFromResource("/images/enemies/dsa_boss.png");
    }
}
