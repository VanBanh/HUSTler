package org.example.hustler.combat;

/**
 * Định nghĩa các loại chiêu thức, đòn đánh và tổ hợp combo trong HUSTler.
 * <p>
 * CẬP NHẬT MỚI:
 * - Chiêu [U] (và combo [W+U], [S+U]) KHÔNG CẦN TIÊU TỐN NỘI NĂNG (sử dụng theo hồi chiêu và giúp sạc năng lượng).
 * - Chỉ duy nhất Siêu Chiêu Cuối [I] (Super Ultimate) mới yêu cầu tích lũy đủ 100% Thanh Năng Lượng.
 */
public enum AttackType {
    // 1. Đòn đánh cơ bản trên mặt đất (Phím J): Chuỗi 3 đòn liên hoàn, đòn thứ 3 là đòn kết liễu cực mạnh
    NORMAL_J("Đánh thường [J-1]", 16.0, 10.0, 240.0, -100.0, 52.0, 36.0, 0.18, 0.18),
    NORMAL_J_2("Đánh thường [J-2]", 18.0, 12.0, 260.0, -120.0, 54.0, 38.0, 0.18, 0.18),
    NORMAL_J_3("ĐÒN KẾT LIỄU [J-3]", 38.0, 24.0, 440.0, -240.0, 72.0, 50.0, 0.25, 0.32),

    // 2. Đòn trên không (Phím J khi đang nhảy): Đá xoáy 360 độ 1 vòng
    AERIAL_SPIN_J("Đá xoáy trên không [J]", 26.0, 15.0, 280.0, -160.0, 96.0, 80.0, 0.25, 0.28),

    // 3. Đòn ném xa (Phím K): Tự động khóa mục tiêu auto-aim, sát thương nhỏ, bay xa
    RANGED_THROW_K("Phi tiêu tri thức [K]", 14.0, 8.0, 180.0, -60.0, 24.0, 24.0, 0.75, 0.30),

    // 4. Chiêu thức diện rộng [U]: Hình tròn quanh nhân vật, bán kính 1/4 khung hình (~180px), không cần nội năng, gây sát thương nhỏ + làm chậm
    ULTIMATE_U("Bão Khí Đóng Băng [U]", 28.0, 20.0, 200.0, -100.0, 360.0, 360.0, 0.40, 1.20),

    // 5. Siêu Chiêu Cuối [I]: Tiêu hao 100% nội năng, chưởng lực dài khoảng 2.5 người (~160px), sát thương lớn + làm choáng
    SUPER_ULTIMATE_I("BÁCH KHOA TỐI THƯỢNG [I]", 160.0, 0.0, 750.0, -350.0, 160.0, 80.0, 0.65, 1.20),

    // --- CÁC ĐÒN COMBO ĐỊNH HƯỚNG TẠM BỎ (LƯU TRỮ TƯƠNG THÍCH MÃ NGUỒN) ---
    UPPERCUT_W_J("Chém hất tung [J+W] (Tạm hoãn)", 26.0, 15.0, 150.0, -480.0, 52.0, 64.0, 0.22, 0.32),
    LOW_SWEEP_S_J("Chém quét chân [J+S] (Tạm hoãn)", 22.0, 14.0, 340.0, -80.0, 60.0, 26.0, 0.20, 0.28),
    HEAVY_K("Đánh mạnh [K] (Tạm hoãn)", 38.0, 25.0, 420.0, -220.0, 64.0, 48.0, 0.28, 0.45),
    AERIAL_SLAM_W_K("Bổ củi giáng đòn [K+W] (Tạm hoãn)", 48.0, 30.0, 300.0, 400.0, 70.0, 58.0, 0.30, 0.50),
    GROUND_QUAKE_S_K("Địa chấn đập đất [K+S] (Tạm hoãn)", 45.0, 28.0, 460.0, -260.0, 80.0, 32.0, 0.32, 0.50),
    HEAVEN_PILLAR_W_U("Thiên Trụ Khí [U+W] (Tạm hoãn)", 68.0, 24.0, 200.0, -580.0, 65.0, 130.0, 0.40, 0.95),
    GROUND_WAVE_S_U("Hải Triều Địa Chấn [U+S] (Tạm hoãn)", 62.0, 22.0, 580.0, -160.0, 130.0, 38.0, 0.40, 0.95),
    SUPER_AERIAL_W_I("THIÊN THẠCH TRI THỨC [I+W] (Tạm hoãn)", 180.0, 0.0, 400.0, -700.0, 180.0, 180.0, 0.70, 1.30),
    SUPER_BARRIER_S_I("KẾT GIỚI ĐỒ ÁN [I+S] (Tạm hoãn)", 170.0, 0.0, 800.0, -300.0, 260.0, 80.0, 0.70, 1.30);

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

    public boolean isSlowEffect() {
        return this == ULTIMATE_U;
    }

    public boolean isStunEffect() {
        return this == SUPER_ULTIMATE_I;
    }

    public boolean isRanged() {
        return this == RANGED_THROW_K;
    }

    public boolean isAerialSpin() {
        return this == AERIAL_SPIN_J;
    }

    public boolean isComboFinisher() {
        return this == NORMAL_J_3;
    }

    public boolean isAoE() {
        return isSpecialSkillU() || isSuperUltimateI() || isAerialSpin() || this == GROUND_QUAKE_S_K;
    }
}
