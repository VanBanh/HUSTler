package org.example.hustler.combat;

/**
 * Định nghĩa các loại chiêu thức, đòn đánh và tổ hợp combo trong HUSTler.
 * <p>
 * CẬP NHẬT MỚI:
 * - Chiêu [U] (và combo [W+U], [S+U]) KHÔNG CẦN TIÊU TỐN NỘI NĂNG (sử dụng theo hồi chiêu và giúp sạc năng lượng).
 * - Chỉ duy nhất Siêu Chiêu Cuối [I] (Super Ultimate) mới yêu cầu tích lũy đủ 100% Thanh Năng Lượng.
 */
public enum AttackType {
    // 1. Đòn đánh cơ bản (Phím J)
    NORMAL_J("Đánh thường [J]", 18.0, 10.0, 260.0, -120.0, 48.0, 36.0, 0.18, 0.22),
    UPPERCUT_W_J("Chém hất tung [J+W]", 26.0, 15.0, 150.0, -480.0, 52.0, 64.0, 0.22, 0.32),
    LOW_SWEEP_S_J("Chém quét chân [J+S]", 22.0, 14.0, 340.0, -80.0, 60.0, 26.0, 0.20, 0.28),

    // 2. Đòn đánh mạnh (Phím K)
    HEAVY_K("Đánh mạnh [K]", 38.0, 25.0, 420.0, -220.0, 64.0, 48.0, 0.28, 0.45),
    AERIAL_SLAM_W_K("Bổ củi giáng đòn [K+W]", 48.0, 30.0, 300.0, 400.0, 70.0, 58.0, 0.30, 0.50),
    GROUND_QUAKE_S_K("Địa chấn đập đất [K+S]", 45.0, 28.0, 460.0, -260.0, 80.0, 32.0, 0.32, 0.50),

    // 3. Chiêu thức đặc biệt [U] — KHÔNG CẦN NỘI NĂNG (Sử dụng tự do theo hồi chiêu, giúp sạc thêm năng lượng)
    ULTIMATE_U("Sóng Xung Kích [U]", 55.0, 20.0, 520.0, -240.0, 110.0, 55.0, 0.35, 0.85),
    HEAVEN_PILLAR_W_U("Thiên Trụ Khí [U+W]", 68.0, 24.0, 200.0, -580.0, 65.0, 130.0, 0.40, 0.95),
    GROUND_WAVE_S_U("Hải Triều Địa Chấn [U+S]", 62.0, 22.0, 580.0, -160.0, 130.0, 38.0, 0.40, 0.95),

    // 4. Siêu Chiêu Cuối Tối Thượng [I] — Tiêu tốn trọn vẹn 100% Thanh Năng Lượng
    SUPER_ULTIMATE_I("BÁCH KHOA TỐI THƯỢNG [I]", 160.0, 0.0, 750.0, -380.0, 240.0, 100.0, 0.65, 1.20),
    SUPER_AERIAL_W_I("THIÊN THẠCH TRI THỨC [I+W]", 180.0, 0.0, 400.0, -700.0, 180.0, 180.0, 0.70, 1.30),
    SUPER_BARRIER_S_I("KẾT GIỚI ĐỒ ÁN [I+S]", 170.0, 0.0, 800.0, -300.0, 260.0, 80.0, 0.70, 1.30);

    private final String skillName;
    private final double damage;
    private final double energyGenerated;
    private final double knockbackX;
    private final double knockbackY;
    private final double width;
    private final double height;
    private final double activeDuration;
    private final double cooldown;

    AttackType(String skillName, double damage, double energyGenerated,
               double knockbackX, double knockbackY,
               double width, double height,
               double activeDuration, double cooldown) {
        this.skillName = skillName;
        this.damage = damage;
        this.energyGenerated = energyGenerated;
        this.knockbackX = knockbackX;
        this.knockbackY = knockbackY;
        this.width = width;
        this.height = height;
        this.activeDuration = activeDuration;
        this.cooldown = cooldown;
    }

    public String getSkillName() {
        return skillName;
    }

    public double getDamage() {
        return damage;
    }

    public double getEnergyGenerated() {
        return energyGenerated;
    }

    public double getKnockbackX() {
        return knockbackX;
    }

    public double getKnockbackY() {
        return knockbackY;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }

    public double getActiveDuration() {
        return activeDuration;
    }

    public double getCooldown() {
        return cooldown;
    }

    public boolean isSpecialSkillU() {
        return this == ULTIMATE_U || this == HEAVEN_PILLAR_W_U || this == GROUND_WAVE_S_U;
    }

    public boolean isSuperUltimateI() {
        return this == SUPER_ULTIMATE_I || this == SUPER_AERIAL_W_I || this == SUPER_BARRIER_S_I;
    }

    public boolean isAoE() {
        return isSpecialSkillU() || isSuperUltimateI() || this == GROUND_QUAKE_S_K;
    }
}
