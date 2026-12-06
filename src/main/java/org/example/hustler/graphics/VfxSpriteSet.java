package org.example.hustler.graphics;

/**
 * Danh mục chuẩn toàn bộ hiệu ứng kỹ năng (VFX Sprite Sheets) của nhân vật chính,
 * thiết kế khớp trực tiếp với các chiêu thức của nhánh {@code feature/player-combat-items}:
 * <ul>
 *     <li>{@link Effect#PI_PROJECTILE} — Phím {@code K}: Ném số &pi; auto-aim.</li>
 *     <li>{@link Effect#ENERGY_SHIELD} — Phím {@code S}: Khiên năng lượng 360&deg; bao quanh nhân vật.</li>
 *     <li>{@link Effect#FORCE_FIELD} — Phím {@code U}: Sóng diện rộng làm chậm kẻ địch.</li>
 *     <li>{@link Effect#ENERGY_BEAM} — Phím {@code I}: Chưởng lực tầm 2.5&times; nhân vật.</li>
 *     <li>{@link Effect#STUN_HALO} — Phím {@code I}: Vòng sao làm choáng xoay trên đầu mục tiêu.</li>
 * </ul>
 */
public final class VfxSpriteSet {

    public enum Effect {
        // === VFX kỹ năng Player (TV2) ===
        PI_PROJECTILE("vfx/vfx_pi_projectile.png", 64, 64, 4, 14.0, true),
        ENERGY_SHIELD("vfx/vfx_energy_shield.png", 128, 128, 4, 8.0, true),
        FORCE_FIELD("vfx/vfx_force_field.png", 192, 192, 5, 12.5, false),
        ENERGY_BEAM("vfx/vfx_energy_beam.png", 256, 128, 5, 10.0, false),
        STUN_HALO("vfx/vfx_stun.png", 128, 64, 4, 8.0, true),

        // === VFX Quái vật & Boss môn học (TV3) ===
        ENEMY_BULLET("vfx/vfx_enemy_bullet.png", 64, 64, 4, 12.0, true),
        LOOP_ZONE("vfx/vfx_loop_zone.png", 192, 192, 4, 8.0, true),
        BOSS_SMASH("vfx/vfx_boss_smash.png", 160, 128, 4, 14.0, false),
        SPLIT_POOF("vfx/vfx_split_poof.png", 128, 128, 4, 12.0, false),
        BOSS_ENRAGE("vfx/vfx_boss_enrage.png", 160, 160, 4, 10.0, true),
        LASER_SWEEP("vfx/vfx_laser_sweep.png", 256, 64, 4, 14.0, true),
        INTEGRAL_RAIN("vfx/vfx_integral_rain.png", 64, 128, 4, 12.0, true),
        REWIND_GLITCH("vfx/vfx_rewind_glitch.png", 128, 128, 4, 12.0, false),
        SHOCKWAVE("vfx/vfx_shockwave.png", 192, 192, 5, 12.5, false);

        private final String resourcePath;
        private final int frameWidth;
        private final int frameHeight;
        private final int frameCount;
        private final double fps;
        private final boolean loop;

        Effect(String resourcePath, int frameWidth, int frameHeight, int frameCount, double fps, boolean loop) {
            this.resourcePath = resourcePath;
            this.frameWidth = frameWidth;
            this.frameHeight = frameHeight;
            this.frameCount = frameCount;
            this.fps = fps;
            this.loop = loop;
        }

        public String getResourcePath() { return resourcePath; }
        public int getFrameWidth() { return frameWidth; }
        public int getFrameHeight() { return frameHeight; }
        public int getFrameCount() { return frameCount; }
        public double getFps() { return fps; }
        public boolean isLoop() { return loop; }
    }

    private VfxSpriteSet() {
    }

    /**
     * Tạo một thể hiện {@link SpriteAnimation} độc lập cho từng đạn/hiệu ứng đang tồn tại trên màn hình.
     */
    public static SpriteAnimation createAnimation(Effect effect) {
        if (effect == null) {
            throw new IllegalArgumentException("effect không được null");
        }
        return new SpriteAnimation(
                effect.getResourcePath(),
                effect.getFrameWidth(),
                effect.getFrameHeight(),
                effect.getFrameCount(),
                effect.getFps(),
                effect.isLoop()
        );
    }
}
