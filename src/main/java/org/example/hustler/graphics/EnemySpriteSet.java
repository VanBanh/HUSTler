package org.example.hustler.graphics;

/**
 * Danh mục chuẩn toàn bộ Sprite Sheet hoạt họa cho Quái vật & Boss môn học (TV3).
 * <p>
 * Mỗi thực thể gồm 2 hoạt họa: di chuyển ({@code movePath}) và tấn công ({@code attackPath}).
 * Các Boss môn học (CTDL&amp;GT, Giải Tích 1, Đại Số) và Trượt Môn đều đi/nhảy trên đất (có 2 chân, không cánh);
 * riêng Điểm F ({@link EnemyKind#F_GRADE}) có cánh bay lượn &amp; lao bổ nhào trên không.
 */
public final class EnemySpriteSet {

    public enum EnemyKind {
        DSA_BOSS(
                "Boss CTDL & GT",
                "enemies/boss_dsa_walk.png", 160, 160, 4, 7.0,
                "enemies/boss_dsa_attack.png", 192, 160, 4, 10.0,
                false
        ),
        CALCULUS_BOSS(
                "Boss Giải Tích 1",
                "enemies/boss_calculus_walk.png", 160, 160, 4, 7.0,
                "enemies/boss_calculus_attack.png", 192, 160, 4, 10.0,
                false
        ),
        ALGEBRA_BOSS(
                "Boss Đại Số",
                "enemies/boss_algebra_walk.png", 160, 160, 4, 7.0,
                "enemies/boss_algebra_attack.png", 192, 160, 4, 10.0,
                false
        ),
        THESIS_BOSS(
                "Trùm Cuối Đồ Án (ĐATN)",
                "enemies/boss_thesis_walk.png", 160, 160, 4, 7.0,
                "enemies/boss_thesis_attack.png", 192, 160, 4, 10.0,
                false
        ),
        PERFECTIONIST_BOSS(
                "Kẻ Cầu Toàn (The Perfectionist)",
                "enemies/boss_perfectionist_walk.png", 160, 160, 4, 7.0,
                "enemies/boss_perfectionist_attack.png", 192, 160, 4, 10.0,
                false
        ),
        MIDTERM_SUB_BOSS(
                "Quái Giữa Kỳ (Sub-Boss)",
                "enemies/subboss_midterm_walk.png", 128, 128, 4, 8.0,
                "enemies/subboss_midterm_attack.png", 160, 128, 4, 12.0,
                false
        ),
        DERIVATIVE_SUB_BOSS(
                "Boss Phụ Đạo Hàm (Giải Tích 1)",
                "enemies/subboss_derivative_walk.png", 128, 128, 4, 9.0,
                "enemies/subboss_derivative_attack.png", 160, 128, 4, 13.0,
                false
        ),
        RECURSIVE_SUB_BOSS(
                "Boss Phụ Đệ Quy (CTDL & Lab)",
                "enemies/subboss_recursive_walk.png", 128, 128, 4, 8.5,
                "enemies/subboss_recursive_attack.png", 160, 128, 4, 12.5,
                false
        ),
        F_GRADE(
                "Điểm F (Bay)",
                "enemies/enemy_f_grade_fly.png", 128, 128, 4, 9.0,
                "enemies/enemy_f_grade_dive.png", 128, 128, 4, 12.0,
                true
        ),
        FAILED_COURSE(
                "Trượt Môn",
                "enemies/enemy_failed_course_walk.png", 128, 128, 4, 8.0,
                "enemies/enemy_failed_course_attack.png", 160, 128, 4, 12.0,
                false
        ),
        BUG_TARGET(
                "Bug Mục Tiêu (Màn 4)",
                "enemies/enemy_bug_target.png", 64, 64, 4, 10.0,
                "enemies/enemy_bug_target.png", 64, 64, 4, 14.0,
                true
        ),
        GUARD_MINION(
                "Lính Gác (Guard Minion)",
                "enemies/enemy_guard_minion_walk.png", 128, 128, 4, 8.0,
                "enemies/enemy_guard_minion_attack.png", 128, 128, 4, 11.0,
                false
        ),
        CALCULUS_DIVE_GUARD(
                "Lính Bay Giải Tích",
                "enemies/enemy_calculus_guard_fly.png", 128, 128, 4, 10.0,
                "enemies/enemy_calculus_guard_dive.png", 128, 128, 4, 13.0,
                true
        ),
        BOMBER_GUARD(
                "Lính Cảm Tử (Bomber Guard)",
                "enemies/enemy_bomber_guard_walk.png", 128, 128, 4, 11.0,
                "enemies/enemy_bomber_guard_attack.png", 128, 128, 4, 7.0,
                false
        ),
        HEALER_GUARD(
                "Lính Hồi Máu (Healer Guard)",
                "enemies/enemy_healer_guard_walk.png", 128, 128, 4, 8.0,
                "enemies/enemy_healer_guard_cast.png", 128, 128, 4, 9.0,
                false
        ),
        SLOW_AURA_GUARD(
                "Lính Làm Chậm (Slow Aura Guard)",
                "enemies/enemy_slow_guard_walk.png", 128, 128, 4, 8.0,
                "enemies/enemy_slow_guard_cast.png", 128, 128, 4, 9.0,
                false
        );

        private final String displayName;
        private final String movePath;
        private final int moveFrameW;
        private final int moveFrameH;
        private final int moveFrames;
        private final double moveFps;

        private final String attackPath;
        private final int attackFrameW;
        private final int attackFrameH;
        private final int attackFrames;
        private final double attackFps;
        private final boolean flying;

        EnemyKind(String displayName,
                  String movePath, int moveFrameW, int moveFrameH, int moveFrames, double moveFps,
                  String attackPath, int attackFrameW, int attackFrameH, int attackFrames, double attackFps,
                  boolean flying) {
            this.displayName = displayName;
            this.movePath = movePath;
            this.moveFrameW = moveFrameW;
            this.moveFrameH = moveFrameH;
            this.moveFrames = moveFrames;
            this.moveFps = moveFps;
            this.attackPath = attackPath;
            this.attackFrameW = attackFrameW;
            this.attackFrameH = attackFrameH;
            this.attackFrames = attackFrames;
            this.attackFps = attackFps;
            this.flying = flying;
        }

        public String getDisplayName() { return displayName; }
        public String getMovePath() { return movePath; }
        public int getMoveFrameW() { return moveFrameW; }
        public int getMoveFrameH() { return moveFrameH; }
        public int getMoveFrames() { return moveFrames; }
        public double getMoveFps() { return moveFps; }

        public String getAttackPath() { return attackPath; }
        public int getAttackFrameW() { return attackFrameW; }
        public int getAttackFrameH() { return attackFrameH; }
        public int getAttackFrames() { return attackFrames; }
        public double getAttackFps() { return attackFps; }
        public boolean isFlying() { return flying; }
    }

    private EnemySpriteSet() {
    }

    public static SpriteAnimation createMoveAnimation(EnemyKind kind) {
        return new SpriteAnimation(
                kind.getMovePath(),
                kind.getMoveFrameW(), kind.getMoveFrameH(),
                kind.getMoveFrames(), kind.getMoveFps(), true
        );
    }

    public static SpriteAnimation createAttackAnimation(EnemyKind kind) {
        return new SpriteAnimation(
                kind.getAttackPath(),
                kind.getAttackFrameW(), kind.getAttackFrameH(),
                kind.getAttackFrames(), kind.getAttackFps(), false
        );
    }
}
