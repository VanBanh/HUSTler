package org.example.hustler.combat;

/**
 * Định nghĩa các loại chiêu thức và đòn đánh trong HUSTler:
 * - J trên đất: Chuỗi 3 đòn liên hoàn, đòn thứ 3 là Finisher kết liễu gây sát thương vượt trội.
 * - J trên không: Đá xoáy 360 độ (AERIAL_SPIN_J).
 * - K: Bắn đạn Auto-Aim tự động khóa mục tiêu sống gần nhất, sát thương nhỏ.
 * - S: Khiên chắn 360 độ bán kính 1 người (64px) trên mặt đất, tự ngắt khi tấn công/lướt.
 * - L: Dash hồi chiêu linh hoạt, bất tử khi lướt.
 * - U: Diện rộng AoE bán kính 1/4 khung hình (180px), không tốn nội năng, làm chậm 50% trong 3s.
 * - I: Chưởng lực tầm 2.5 người (160px), tốn 100% nội năng, sát thương lớn + làm choáng 2s.
 */
public enum AttackType {
    // 1. Đòn đánh cơ bản trên mặt đất (Phím J): Chuỗi 3 đòn liên hoàn, đòn thứ 3 là đòn kết liễu cực mạnh
    NORMAL_J("Đánh thường [J-1]", 16.0, 10.0, 240.0, -100.0, 52.0, 36.0, 0.18, 0.18),
    NORMAL_J_2("Đánh thường [J-2]", 18.0, 12.0, 260.0, -120.0, 54.0, 38.0, 0.18, 0.18),
    NORMAL_J_3("ĐÒN KẾT LIỄU [J-3]", 38.0, 24.0, 440.0, -240.0, 72.0, 50.0, 0.25, 0.32),

    // 2. Đòn trên không (Phím J khi đang nhảy): Đá xoáy 360 độ 1 vòng
    AERIAL_SPIN_J("Đá xoáy trên không [J]", 26.0, 15.0, 280.0, -160.0, 96.0, 80.0, 0.25, 0.28),

    // 3. Đòn bắn xa (Phím K): Bắn đạn Auto-Aim tự động khóa mục tiêu, giảm tầm đường đạn còn 1 nửa (activeDuration = 0.55s), không còn đẩy lùi (knockbackX = 0, knockbackY = 0)
    RANGED_THROW_K("Bắn Auto-Aim [K]", 16.0, 8.0, 0.0, 0.0, 24.0, 24.0, 0.55, 0.28),

    // 4. Chiêu thức diện rộng [U]: Hình tròn quanh nhân vật, bán kính 1/4 khung hình (~180px), không cần nội năng, làm chậm 50%, hồi chiêu ngắn 0.65s (nghỉ ngắn như dash)
    ULTIMATE_U("Bão Khí Đóng Băng [U]", 28.0, 20.0, 200.0, -100.0, 360.0, 360.0, 0.40, 0.65),

    // 5. Siêu Chiêu Cuối [I]: Tiêu hao 100% nội năng, chưởng lực dài khoảng 2.5 người (~160px), sát thương lớn + làm choáng 2s, hồi chiêu 0.65s
    SUPER_ULTIMATE_I("BÁCH KHOA TỐI THƯỢNG [I]", 160.0, 0.0, 750.0, -350.0, 160.0, 80.0, 0.65, 0.65);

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
        return this == ULTIMATE_U;
    }

    public boolean isSuperUltimateI() {
        return this == SUPER_ULTIMATE_I;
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
        return isSpecialSkillU() || isSuperUltimateI() || isAerialSpin();
    }
}
