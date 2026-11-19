package org.example.hustler.combat;

/**
 * Định nghĩa các loại chiêu thức, đòn đánh và tổ hợp combo trong HUSTler.
 */
public enum AttackType {
    // Đòn đánh đơn
    NORMAL_J("Đánh thường [J]", 18.0, 10.0, 260.0, -120.0, 48.0, 36.0, 0.18, 0.22),
    HEAVY_K("Đánh mạnh [K]", 38.0, 25.0, 420.0, -220.0, 64.0, 48.0, 0.28, 0.45),
    
    // Combo kết hợp W (Hướng lên trên / Trên không)
    UPPERCUT_W_J("Chém hất tung [W+J]", 26.0, 16.0, 150.0, -480.0, 52.0, 64.0, 0.22, 0.35),
    AERIAL_SLAM_W_K("Bổ củi giáng đòn [W+K]", 48.0, 32.0, 300.0, 400.0, 70.0, 58.0, 0.30, 0.50),

    // Combo kết hợp S (Quét thấp / Mặt sàn)
    LOW_SWEEP_S_J("Chém quét chân [S+J]", 22.0, 14.0, 340.0, -80.0, 60.0, 26.0, 0.20, 0.30),
    GROUND_QUAKE_S_K("Địa chấn đập đất [S+K]", 45.0, 30.0, 460.0, -260.0, 80.0, 32.0, 0.32, 0.55),

    // Chiêu cuối (Ultimate) tiêu tốn năng lượng (Yêu cầu >= 50 Năng lượng)
    ULTIMATE_U("Sóng Xung Kích [U]", 75.0, 0.0, 580.0, -280.0, 120.0, 60.0, 0.40, 0.70),
    HEAVEN_PILLAR_W_U("Thiên Trụ Khí [W+U]", 85.0, 0.0, 200.0, -620.0, 70.0, 140.0, 0.45, 0.80),
    GROUND_WAVE_S_U("Hải Triều Địa Chấn [S+U]", 80.0, 0.0, 640.0, -180.0, 140.0, 40.0, 0.45, 0.80),

    // Chiêu cuối cấp cao (Super Ultimate) tiêu tốn 100 Năng lượng
    SUPER_ULTIMATE_I("BÁCH KHOA TỐI THƯỢNG [I]", 160.0, 0.0, 750.0, -380.0, 240.0, 100.0, 0.65, 1.20),
    SUPER_AERIAL_W_I("THIÊN THẠCH TRI THỨC [W+I]", 180.0, 0.0, 400.0, -700.0, 180.0, 180.0, 0.70, 1.30),
    SUPER_BARRIER_S_I("KẾT GIỚI ĐỒ ÁN [S+I]", 170.0, 0.0, 800.0, -300.0, 260.0, 80.0, 0.70, 1.30);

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

    public boolean isUltimate() {
        return this == ULTIMATE_U || this == HEAVEN_PILLAR_W_U || this == GROUND_WAVE_S_U;
    }

    public boolean isSuperUltimate() {
        return this == SUPER_ULTIMATE_I || this == SUPER_AERIAL_W_I || this == SUPER_BARRIER_S_I;
    }
}
