package org.example.hustler.core;

/**
 * Hệ thống Cài Đặt Độ Khó (Game Settings & Difficulty) của HUSTler.
 * <p>
 * Bao gồm 1 thanh điều chỉnh duy nhất với 4 mức độ từ Dễ -> Bình Thường -> Khó -> Ác Mộng:
 * <ul>
 *   <li><b>Dễ (EASY)</b>: Tăng thời gian hồi chiêu của Boss (x1.75), giảm sát thương (55%) và giảm máu (60%) của Quái/Boss.</li>
 *   <li><b>Bình Thường (NORMAL)</b>: Thông số chuẩn Bách Khoa (x1.00).</li>
 *   <li><b>Khó (HARD)</b>: Boss hồi chiêu nhanh hơn (x0.80), sát thương (130%) và máu (135%) cao hơn.</li>
 *   <li><b>Ác Mộng (NIGHTMARE)</b>: Boss hồi chiêu rất nhanh (x0.65), sát thương (155%), máu (165%),
 *       <b>đặc biệt kích hoạt thêm cơ chế Boss định kỳ sinh quái nhỏ (Điểm F, Trượt Môn, Deadline) như ở nhánh cũ</b>.</li>
 * </ul>
 */
public final class GameSettings {

    public enum Difficulty {
        EASY("Dễ", 1.75, 0.55, 0.60, false),
        NORMAL("Bình Thường", 1.00, 1.00, 1.00, false),
        HARD("Khó", 0.80, 1.30, 1.35, false),
        NIGHTMARE("Ác Mộng", 0.65, 1.55, 1.65, true),
        CUSTOM("Tùy Chỉnh", 1.50, 0.70, 0.70, false);

        private static final Difficulty[] BAR_LEVELS = {EASY, NORMAL, HARD, NIGHTMARE};

        private final String displayName;
        private final double defaultBossCooldownMultiplier;
        private final double defaultEnemyDamageMultiplier;
        private final double defaultEnemyHealthMultiplier;
        private final boolean bossMinionSummonEnabled;

        Difficulty(String displayName,
                   double defaultBossCooldownMultiplier,
                   double defaultEnemyDamageMultiplier,
                   double defaultEnemyHealthMultiplier,
                   boolean bossMinionSummonEnabled) {
            this.displayName = displayName;
            this.defaultBossCooldownMultiplier = defaultBossCooldownMultiplier;
            this.defaultEnemyDamageMultiplier = defaultEnemyDamageMultiplier;
            this.defaultEnemyHealthMultiplier = defaultEnemyHealthMultiplier;
            this.bossMinionSummonEnabled = bossMinionSummonEnabled;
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

        public boolean isBossMinionSummonEnabled() {
            return bossMinionSummonEnabled;
        }

        public static Difficulty[] getBarLevels() {
            return BAR_LEVELS.clone();
        }
    }

    private static Difficulty currentDifficulty = Difficulty.NORMAL;
    private static double bossCooldownMultiplier = 1.00;
    private static double enemyDamageMultiplier = 1.00;
    private static double enemyHealthMultiplier = 1.00;

    private GameSettings() {
    }

    /**
     * Áp dụng một mức độ khó (Dễ / Bình Thường / Khó / Ác Mộng), tự động cập nhật các hệ số.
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
     * Điều chỉnh mức độ khó trên thanh 4 mức (EASY <-> NORMAL <-> HARD <-> NIGHTMARE) theo hướng {@code step} (-1 hoặc +1).
     */
    public static Difficulty shiftDifficulty(int step) {
        Difficulty[] levels = Difficulty.getBarLevels();
        int currentIndex = getCurrentBarIndex();
        int nextIndex = Math.max(0, Math.min(levels.length - 1, currentIndex + step));
        setDifficulty(levels[nextIndex]);
        return currentDifficulty;
    }

    public static int getCurrentBarIndex() {
        return switch (currentDifficulty) {
            case EASY -> 0;
            case NORMAL, CUSTOM -> 1;
            case HARD -> 2;
            case NIGHTMARE -> 3;
        };
    }

    /**
     * Chuyển vòng qua 4 mức độ khó trên thanh: EASY -> NORMAL -> HARD -> NIGHTMARE -> EASY.
     */
    public static Difficulty cycleDifficulty() {
        Difficulty[] levels = Difficulty.getBarLevels();
        int nextIdx = (getCurrentBarIndex() + 1) % levels.length;
        setDifficulty(levels[nextIdx]);
        return currentDifficulty;
    }

    public static boolean isNightmareMinionSpawnEnabled() {
        return currentDifficulty == Difficulty.NIGHTMARE || currentDifficulty.isBossMinionSummonEnabled();
    }

    public static void resetToDefault() {
        setDifficulty(Difficulty.NORMAL);
    }

    public static Difficulty getCurrentDifficulty() {
        return currentDifficulty;
    }

    public static double getBossCooldownMultiplier() {
        return bossCooldownMultiplier;
    }

    public static void setBossCooldownMultiplier(double multiplier) {
        bossCooldownMultiplier = Math.max(0.30, Math.min(4.00, multiplier));
        currentDifficulty = Difficulty.CUSTOM;
    }

    public static double getEnemyDamageMultiplier() {
        return enemyDamageMultiplier;
    }

    public static void setEnemyDamageMultiplier(double multiplier) {
        enemyDamageMultiplier = Math.max(0.10, Math.min(3.00, multiplier));
        currentDifficulty = Difficulty.CUSTOM;
    }

    public static double getEnemyHealthMultiplier() {
        return enemyHealthMultiplier;
    }

    public static void setEnemyHealthMultiplier(double multiplier) {
        enemyHealthMultiplier = Math.max(0.10, Math.min(3.00, multiplier));
        currentDifficulty = Difficulty.CUSTOM;
    }
}
