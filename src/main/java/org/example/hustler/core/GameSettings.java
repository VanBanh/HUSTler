package org.example.hustler.core;

/**
 * Hệ thống Cài Đặt Độ Khó (Game Settings & Difficulty) của HUSTler.
 * <p>
 * Cho phép điều chỉnh trực tiếp trong game:
 * <ul>
 *   <li><b>Hệ số thời gian hồi chiêu của Boss</b> ({@code bossCooldownMultiplier}): Tăng thời gian giữa các lần Boss tung chiêu.</li>
 *   <li><b>Hệ số sát thương của Quái & Boss</b> ({@code enemyDamageMultiplier}): Giảm sát thương quái gây ra cho Player.</li>
 *   <li><b>Hệ số máu tối đa của Quái & Boss</b> ({@code enemyHealthMultiplier}): Giảm máu của quái và Boss.</li>
 * </ul>
 */
public final class GameSettings {

    public enum Difficulty {
        EASY("Dễ (Qua Môn Nhẹ Nhàng)", 1.75, 0.55, 0.60),
        NORMAL("Bình Thường (Chuẩn Bách Khoa)", 1.00, 1.00, 1.00),
        HARD("Khó (Đề Thi Ác Mộng)", 0.75, 1.35, 1.40),
        CUSTOM("Tùy Chỉnh", 1.50, 0.70, 0.70);

        private final String displayName;
        private final double defaultBossCooldownMultiplier;
        private final double defaultEnemyDamageMultiplier;
        private final double defaultEnemyHealthMultiplier;

        Difficulty(String displayName,
                   double defaultBossCooldownMultiplier,
                   double defaultEnemyDamageMultiplier,
                   double defaultEnemyHealthMultiplier) {
            this.displayName = displayName;
            this.defaultBossCooldownMultiplier = defaultBossCooldownMultiplier;
            this.defaultEnemyDamageMultiplier = defaultEnemyDamageMultiplier;
            this.defaultEnemyHealthMultiplier = defaultEnemyHealthMultiplier;
        }

        public String getDisplayName() {
            return displayName;
        }

        public double getDefaultBossCooldownMultiplier() {
            return defaultBossCooldownMultiplier;
        }

        public double getDefaultEnemyDamageMultiplier() {
            return defaultEnemyDamageMultiplier;
        }

        public double getDefaultEnemyHealthMultiplier() {
            return defaultEnemyHealthMultiplier;
        }
    }

    private static Difficulty currentDifficulty = Difficulty.NORMAL;
    private static double bossCooldownMultiplier = 1.00;
    private static double enemyDamageMultiplier = 1.00;
    private static double enemyHealthMultiplier = 1.00;

    private GameSettings() {
    }

    /**
     * Áp dụng một mức độ khó (Dễ / Bình Thường / Khó), tự động cập nhật cả 3 hệ số:
     * thời gian hồi chiêu Boss, sát thương quái và máu quái.
     */
    public static void setDifficulty(Difficulty difficulty) {
        if (difficulty == null) {
            return;
        }
        currentDifficulty = difficulty;
        bossCooldownMultiplier = difficulty.getDefaultBossCooldownMultiplier();
        enemyDamageMultiplier = difficulty.getDefaultEnemyDamageMultiplier();
        enemyHealthMultiplier = difficulty.getDefaultEnemyHealthMultiplier();
    }

    /**
     * Chuyển vòng qua các mức độ khó: EASY -> NORMAL -> HARD -> EASY.
     */
    public static Difficulty cycleDifficulty() {
        Difficulty next = switch (currentDifficulty) {
            case EASY -> Difficulty.NORMAL;
            case NORMAL -> Difficulty.HARD;
            case HARD, CUSTOM -> Difficulty.EASY;
        };
        setDifficulty(next);
        return next;
    }

    public static void resetToDefault() {
        setDifficulty(Difficulty.NORMAL);
    }

    public static Difficulty getCurrentDifficulty() {
        return currentDifficulty;
    }

    /**
     * Hệ số nhân thời gian hồi chiêu của Boss (ví dụ: {@code 1.75} nghĩa là Boss hồi chiêu lâu hơn 75%).
     */
    public static double getBossCooldownMultiplier() {
        return bossCooldownMultiplier;
    }

    public static void setBossCooldownMultiplier(double multiplier) {
        bossCooldownMultiplier = Math.max(0.30, Math.min(4.00, multiplier));
        currentDifficulty = Difficulty.CUSTOM;
    }

    /**
     * Hệ số nhân sát thương của Quái & Boss (ví dụ: {@code 0.55} nghĩa là giảm 45% sát thương quái).
     */
    public static double getEnemyDamageMultiplier() {
        return enemyDamageMultiplier;
    }

    public static void setEnemyDamageMultiplier(double multiplier) {
        enemyDamageMultiplier = Math.max(0.10, Math.min(3.00, multiplier));
        currentDifficulty = Difficulty.CUSTOM;
    }

    /**
     * Hệ số nhân máu tối đa của Quái & Boss (ví dụ: {@code 0.60} nghĩa là giảm 40% máu quái).
     */
    public static double getEnemyHealthMultiplier() {
        return enemyHealthMultiplier;
    }

    public static void setEnemyHealthMultiplier(double multiplier) {
        enemyHealthMultiplier = Math.max(0.10, Math.min(3.00, multiplier));
        currentDifficulty = Difficulty.CUSTOM;
    }
}
