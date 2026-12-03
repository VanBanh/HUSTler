package org.example.hustler.core;

/**
 * Hệ thống Cài Đặt Độ Khó (Game Settings &amp; Difficulty) của HUSTler.
 * <p>
 * Bao gồm 1 thanh điều chỉnh duy nhất với 4 mức độ từ Dễ -&gt; Bình Thường -&gt; Khó -&gt; Ác Mộng:
 * <ul>
 *   <li><b>Dễ (EASY)</b>: Tăng thời gian hồi chiêu của Boss (x1.75), giảm sát thương (55%) và giảm máu (60%) của Quái/Boss.</li>
 *   <li><b>Bình Thường (NORMAL)</b>: Thông số chuẩn Bách Khoa (x1.00).</li>
 *   <li><b>Khó (HARD)</b>: Boss hồi chiêu nhanh hơn (x0.80), sát thương (130%), máu (135%); ở ải Năm 3 &amp; Năm 4 khi máu xuống dưới 50%,
 *       Boss chính ngừng gọi Lính Gác, dịch chuyển ra xa người chơi nhất có thể và tung đòn đánh xa diện rộng (không gây choáng).</li>
 *   <li><b>Ác Mộng (NIGHTMARE)</b>: Boss hồi chiêu rất nhanh (x0.65), sát thương (155%), máu (165%); ở ải Năm 3 &amp; Năm 4,
 *       Boss chính ngừng gọi Lính Gác khi máu xuống dưới 50% và dịch chuyển ra xa + tung đòn đánh xa diện rộng 2 lần (mỗi lần mất 1/3 máu).</li>
 * </ul>
 */
public final class GameSettings {

    public enum Difficulty {
        EASY("Dễ", 1.75, 0.55, 0.60),
        NORMAL("Bình Thường", 1.00, 1.00, 1.00),
        HARD("Khó", 0.80, 1.30, 1.35),
        NIGHTMARE("Ác Mộng", 0.65, 1.55, 1.65),
        CUSTOM("Tùy Chỉnh", 1.50, 0.70, 0.70);

        private static final Difficulty[] BAR_LEVELS = {EASY, NORMAL, HARD, NIGHTMARE};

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
        int nextIndex = Math.clamp(currentIndex + step, 0, levels.length - 1);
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
        bossCooldownMultiplier = Math.clamp(multiplier, 0.30, 4.00);
        currentDifficulty = Difficulty.CUSTOM;
    }

    public static double getEnemyDamageMultiplier() {
        return enemyDamageMultiplier;
    }

    public static void setEnemyDamageMultiplier(double multiplier) {
        enemyDamageMultiplier = Math.clamp(multiplier, 0.10, 3.00);
        currentDifficulty = Difficulty.CUSTOM;
    }

    public static double getEnemyHealthMultiplier() {
        return enemyHealthMultiplier;
    }

    public static void setEnemyHealthMultiplier(double multiplier) {
        enemyHealthMultiplier = Math.clamp(multiplier, 0.10, 3.00);
        currentDifficulty = Difficulty.CUSTOM;
    }
}
