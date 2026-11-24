package org.example.hustler.combat;

/**
 * Định nghĩa các loại chiêu thức, đòn đánh và tổ hợp combo trong HUSTler:
 * 1. Đòn cơ bản:
 *    - J trên đất: Chuỗi 3 đòn liên hoàn, đòn thứ 3 là Finisher kết liễu gây sát thương vượt trội.
 *    - J trên không: Đá xoáy 360 độ (AERIAL_SPIN_J).
 *    - K: Bắn đạn Auto-Aim tự động khóa mục tiêu sống gần nhất, sát thương nhỏ.
 *    - S: Khiên chắn 360 độ bán kính 1 người (64px), tự ngắt khi tấn công/lướt.
 *    - L: Dash hồi chiêu linh hoạt, bất tử khi lướt.
 *    - U: Diện rộng AoE bán kính 1/4 khung hình (180px), không tốn nội năng, làm chậm 50% trong 3s.
 *    - I: Chưởng lực tầm 2.5 người (160px), tốn 100% nội năng, sát thương lớn + làm choáng 2s.
 *
 * 2. Tổ hợp Combo hoàn chỉnh:
 *    - J + S: Đá thấp, quẹt chân, gây vừa sát thương (LOW_SWEEP_S_J).
 *    - J + W: Đá cao hất tung, gây vừa sát thương (UPPERCUT_W_J).
 *    - U + S: Phóng ra sóng hình sin bay xa, gây vừa sát thương (SINE_WAVE_S_U).
 *    - U + W: Nhảy lên trời lơ lửng 3s đồng thời phóng tia nhỏ xuống mặt đất góc 45 độ (AIR_BARRAGE_W_U & AIR_DART_45).
 *    - I + W (tiêu hao 50% MP): Tạo vật sát thương trồi từ dưới đất lên cách 2.5 người (GROUND_ERUPTION_W_I).
 *    - I + S (tiêu hao 50% MP): Tạo tích phân mặt tồn tại 3s cách 2.5 người, hút nhẹ kẻ địch và hạn chế di chuyển (SURFACE_INTEGRAL_S_I).
 */
public enum AttackType {
    // 1. Đòn đánh cơ bản trên mặt đất (Phím J): Chuỗi 3 đòn liên hoàn, đòn thứ 3 là đòn kết liễu cực mạnh
    NORMAL_J("Đánh thường [J-1]", 16.0, 10.0, 240.0, -100.0, 52.0, 36.0, 0.18, 0.18),
    NORMAL_J_2("Đánh thường [J-2]", 18.0, 12.0, 260.0, -120.0, 54.0, 38.0, 0.18, 0.18),
    NORMAL_J_3("ĐÒN KẾT LIỄU [J-3]", 38.0, 24.0, 440.0, -240.0, 72.0, 50.0, 0.25, 0.32),

    // 2. Đòn trên không (Phím J khi đang nhảy): Đá xoáy 360 độ 1 vòng
    AERIAL_SPIN_J("Đá xoáy trên không [J]", 26.0, 15.0, 280.0, -160.0, 96.0, 80.0, 0.25, 0.28),

    // 3. Đòn bắn xa (Phím K): Bắn đạn Auto-Aim tự động khóa mục tiêu, sát thương nhỏ, bay nhanh
    RANGED_THROW_K("Bắn Auto-Aim [K]", 16.0, 8.0, 180.0, -60.0, 24.0, 24.0, 1.2, 0.28),

    // 4. Chiêu thức diện rộng [U]: Hình tròn quanh nhân vật, bán kính 1/4 khung hình (~180px), không cần nội năng, làm chậm 50%, hồi chiêu ngắn 0.65s
    ULTIMATE_U("Bão Khí Đóng Băng [U]", 28.0, 20.0, 200.0, -100.0, 360.0, 360.0, 0.40, 0.65),

    // 5. Siêu Chiêu Cuối [I]: Tiêu hao 100% nội năng, chưởng lực dài khoảng 2.5 người (~160px), sát thương lớn + làm choáng 2s, hồi chiêu 1.0s
    SUPER_ULTIMATE_I("BÁCH KHOA TỐI THƯỢNG [I]", 160.0, 0.0, 750.0, -350.0, 160.0, 80.0, 0.65, 1.00),

    // --- CÁC TỔ HỢP COMBO THEO HƯỚNG BỔ SUNG ĐẦY ĐỦ ---
    // J + S: Đá thấp, quẹt chân, gây vừa sát thương
    LOW_SWEEP_S_J("Chém quét chân [J+S]", 25.0, 14.0, 340.0, -80.0, 64.0, 26.0, 0.22, 0.28),

    // J + W: Đá cao hất tung, gây vừa sát thương
    UPPERCUT_W_J("Đá cao hất tung [J+W]", 26.0, 15.0, 150.0, -480.0, 54.0, 68.0, 0.24, 0.30),

    // U + S: Phóng ra sóng hình sin bay xa tốc độ cao, gây vừa sát thương, khoảng nghỉ ngắn 0.65s
    SINE_WAVE_S_U("Sóng hình sin [U+S]", 32.0, 18.0, 320.0, -120.0, 48.0, 48.0, 1.50, 0.65),

    // U + W: Nhảy lên trời lơ lửng trong 1.5s đồng thời phóng tia nhỏ xuống mặt đất theo góc 45 độ, khoảng nghỉ 0.65s
    AIR_BARRAGE_W_U("Thiên Thư Giáng Lâm [U+W]", 20.0, 10.0, 180.0, 180.0, 24.0, 24.0, 1.50, 0.65),
    AIR_DART_45("Tia năng lượng 45°", 14.0, 4.0, 140.0, 140.0, 18.0, 18.0, 0.85, 0.0),

    // I + W (tiêu hao 1/2 nội năng = 50%): Tạo ra vật gây sát thương từ dưới đất lên cách 2.5 người (~160px), hồi chiêu 0.85s
    GROUND_ERUPTION_W_I("Thạch Trụ Tri Thức [I+W]", 95.0, 0.0, 220.0, -560.0, 64.0, 140.0, 0.70, 0.85),

    // I + S (tiêu hao 1/2 nội năng = 50%): Tạo ra tích phân mặt tồn tại 3s cách 2.5 người, hút nhẹ kẻ địch khiến hạn chế di chuyển, hồi chiêu 1.20s
    SURFACE_INTEGRAL_S_I("Tích Phân Mặt Hút Địch [I+S]", 16.0, 0.0, 60.0, -40.0, 120.0, 120.0, 3.0, 1.20);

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
        return this == ULTIMATE_U || this == SINE_WAVE_S_U || this == AIR_BARRAGE_W_U;
    }

    public boolean isSuperUltimateI() {
        return this == SUPER_ULTIMATE_I || this == GROUND_ERUPTION_W_I || this == SURFACE_INTEGRAL_S_I;
    }

    public boolean isSlowEffect() {
        return this == ULTIMATE_U || this == SURFACE_INTEGRAL_S_I;
    }

    public boolean isStunEffect() {
        return this == SUPER_ULTIMATE_I;
    }

    public boolean isRanged() {
        return this == RANGED_THROW_K || this == SINE_WAVE_S_U || this == AIR_DART_45;
    }

    public boolean isSineWave() {
        return this == SINE_WAVE_S_U;
    }

    public boolean isAirDart45() {
        return this == AIR_DART_45;
    }

    public boolean isGroundEruption() {
        return this == GROUND_ERUPTION_W_I;
    }

    public boolean isSurfaceIntegral() {
        return this == SURFACE_INTEGRAL_S_I;
    }

    public boolean isLowSweep() {
        return this == LOW_SWEEP_S_J;
    }

    public boolean isUppercut() {
        return this == UPPERCUT_W_J;
    }

    public boolean isAerialSpin() {
        return this == AERIAL_SPIN_J;
    }

    public boolean isComboFinisher() {
        return this == NORMAL_J_3;
    }

    public boolean isAoE() {
        return isSpecialSkillU() || isSuperUltimateI() || isAerialSpin() || isSurfaceIntegral() || isGroundEruption();
    }
}
