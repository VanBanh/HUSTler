package org.example.hustler.core;

/**
 * Hệ thống Cài Đặt Độ Khó (Game Settings &amp; Difficulty) của HUSTler.
 * <p>
 * Bao gồm 1 thanh điều chỉnh duy nhất với 4 mức độ từ Dễ -&gt; Bình Thường -&gt; Khó -&gt; Ác Mộng:
 * <ul>
 *   <li><b>Dễ (EASY)</b>: Tăng thời gian hồi chiêu của Boss (x1.75), cảnh báo chiêu dài hơn (x1.25), giảm sát thương (45%) và máu (60%).</li>
 *   <li><b>Bình Thường (NORMAL)</b>: Thông số chuẩn Bách Khoa (x1.00).</li>
 *   <li><b>Khó (HARD)</b>: Boss hồi chiêu nhanh hơn (x0.80), giảm thời gian cảnh báo telegraph (x0.62), sát thương quái x1.15, cho phép Boss hoán đổi vị trí với Boss phụ khi bị ép dồn, và kích hoạt tuyệt kỹ Pha Độ Khó Cao theo từng màn.</li>
 *   <li><b>Ác Mộng (NIGHTMARE)</b>: Boss hồi chiêu rất nhanh (x0.65), giảm mạnh thời gian cảnh báo telegraph (x0.45), sát thương quái x1.30, hoán đổi vị trí với Boss phụ khi bị dồn ép, và kích hoạt tuyệt kỹ Pha Độ Khó Cao nhiều mốc máu hơn.</li>
 * </ul>
 */
public final class GameSettings {

    public enum Difficulty {
        EASY("Dễ", 1.75, 0.45, 0.60, 1.25),
        NORMAL("Bình Thường", 1.00, 1.00, 1.00, 1.00),
        HARD("Khó", 0.80, 1.15, 1.35, 0.62),
        NIGHTMARE("Ác Mộng", 0.65, 1.30, 1.65, 0.45),
        CUSTOM("Tùy Chỉnh", 1.50, 0.70, 0.70, 1.00);

        private static final Difficulty[] BAR_LEVELS = {EASY, NORMAL, HARD, NIGHTMARE};

        private final String displayName;
        private final double defaultBossCooldownMultiplier;
        private final double defaultEnemyDamageMultiplier;
        private final double defaultEnemyHealthMultiplier;
        private final double defaultTelegraphDurationMultiplier;

        Difficulty(String displayName,
                   double defaultBossCooldownMultiplier,
                   double defaultEnemyDamageMultiplier,
                   double defaultEnemyHealthMultiplier,
                   double defaultTelegraphDurationMultiplier) {
            this.displayName = displayName;
            this.defaultBossCooldownMultiplier = defaultBossCooldownMultiplier;
            this.defaultEnemyDamageMultiplier = defaultEnemyDamageMultiplier;
            this.defaultEnemyHealthMultiplier = defaultEnemyHealthMultiplier;
            this.defaultTelegraphDurationMultiplier = defaultTelegraphDurationMultiplier;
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

        public double getDefaultTelegraphDurationMultiplier() {
            return defaultTelegraphDurationMultiplier;
        }

        public static Difficulty[] getBarLevels() {
            return BAR_LEVELS.clone();
        }
    }

    private static Difficulty currentDifficulty = Difficulty.NORMAL;
    private static double bossCooldownMultiplier = 1.00;
    private static double enemyDamageMultiplier = 1.00;
    private static double enemyHealthMultiplier = 1.00;
    private static double telegraphDurationMultiplier = 1.00;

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
        telegraphDurationMultiplier = difficulty.getDefaultTelegraphDurationMultiplier();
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

    /**
     * Kiểm tra có đang ở 2 mức độ khó cao nhất ({@link Difficulty#HARD} hoặc {@link Difficulty#NIGHTMARE}) hay không.
     */
    public static boolean isHighDifficulty() {
        return currentDifficulty == Difficulty.HARD || currentDifficulty == Difficulty.NIGHTMARE;
    }

    /**
     * Hệ số thời gian cảnh báo trước khi tung chiêu (Telegraph): giảm rõ rệt ở 2 mức độ khó cao nhất.
     */
    public static double getTelegraphDurationMultiplier() {
        return telegraphDurationMultiplier;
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
