package org.example.hustler;

import org.example.hustler.audio.SoundManager;
import org.example.hustler.graphics.AssetManager;
import org.example.hustler.graphics.EnemySpriteSet;
import org.example.hustler.graphics.PlayerSpriteSet;
import org.example.hustler.graphics.SpriteAnimation;
import org.example.hustler.graphics.VfxSpriteSet;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Bộ kiểm thử tự động cho Thành viên 4:
 * SoundManager (Singleton & Defensive Programming), AssetManager (Fallback & Classpath),
 * SpriteAnimation và tính toàn vẹn tài nguyên đồ họa / âm thanh.
 */
class AudioAndAssetsTest {

    @AfterEach
    void cleanup() {
        SoundManager sm = SoundManager.getInstance();
        sm.setMuted(false);
        sm.setBgmMuted(false);
        sm.setMasterVolume(0.8);
        sm.setBgmVolume(1.0);
        sm.setSfxVolume(1.0);
        sm.dispose();
        AssetManager.getInstance().clearCache();
    }

    @Test
    @DisplayName("SoundManager áp dụng Singleton Pattern và giới hạn âm lượng an toàn")
    void testSoundManagerSingletonAndVolumeClamp() {
        SoundManager s1 = SoundManager.getInstance();
        SoundManager s2 = SoundManager.getInstance();
        assertSame(s1, s2, "SoundManager phải trả về cùng một thể hiện Singleton");

        s1.setMasterVolume(1.5);
        assertEquals(1.0, s1.getMasterVolume(), 0.0001);
        s1.setMasterVolume(-0.4);
        assertEquals(0.0, s1.getMasterVolume(), 0.0001);

        s1.setVolumePercent(140);
        assertEquals(100, s1.getVolumePercent());
        s1.setVolumePercent(-20);
        assertEquals(0, s1.getVolumePercent());
        s1.setVolumePercent(60);
        assertEquals(60, s1.getVolumePercent());

        s1.setBgmMuted(true);
        assertEquals(0.0, s1.getEffectiveBgmVolume(), 0.0001, "Mute BGM chỉ tắt BGM");
        assertTrue(s1.getEffectiveSfxVolume() > 0.0, "Mute BGM phải giữ nguyên SFX");
        s1.setBgmMuted(false);

        s1.setMuted(true);
        assertEquals(0.0, s1.getEffectiveBgmVolume(), 0.0001);
        assertEquals(0.0, s1.getEffectiveSfxVolume(), 0.0001);
    }

    @Test
    @DisplayName("SoundManager xử lý an toàn khi thiếu file âm thanh (Defensive Programming)")
    void testSoundManagerMissingFilesDoNotCrash() {
        SoundManager sm = SoundManager.getInstance();
        assertFalse(sm.hasBgmResource("non_existent_bgm"));
        assertFalse(sm.hasSfxResource("non_existent_sfx"));

        assertDoesNotThrow(() -> {
            assertFalse(sm.playBgm("non_existent_bgm"));
            assertFalse(sm.playSfx("non_existent_sfx"));
            assertFalse(sm.playSfxForDuration("non_existent_sfx", 0.3));
            assertFalse(sm.playSfxLoop("non_existent_sfx"));
            assertFalse(sm.playBgm(null));
            assertFalse(sm.playSfx("   "));
            sm.stopSfx("non_existent_sfx");
            sm.stopAllSfx();
            sm.update(0.1);
        });
    }

    @Test
    @DisplayName("Tất cả tài nguyên âm thanh đã chuẩn bị tồn tại đúng classpath")
    void testBundledAudioResourcesExist() {
        SoundManager sm = SoundManager.getInstance();
        assertTrue(sm.hasBgmResource("bgm_menu"), "Phải có /audio/bgm/bgm_menu.mp3");
        assertTrue(sm.hasBgmResource("bgm_boss"), "Phải có /audio/bgm/bgm_boss.mp3");
        assertTrue(sm.hasSfxResource("sfx_punch_normal"), "Phải có /audio/sfx/sfx_punch_normal.mp3");
        assertTrue(sm.hasSfxResource("sfx_punch_hard"), "Phải có /audio/sfx/sfx_punch_hard.mp3");
        assertTrue(sm.hasSfxResource("sfx_kick"), "Phải có /audio/sfx/sfx_kick.mp3");
        assertTrue(sm.hasSfxResource("sfx_whoosh"), "Phải có /audio/sfx/sfx_whoosh.mp3");
        assertTrue(sm.hasSfxResource("sfx_energy_shield"), "Phải có /audio/sfx/sfx_energy_shield.mp3");
        assertTrue(sm.hasSfxResource("sfx_force_field"), "Phải có /audio/sfx/sfx_force_field.mp3");
        assertTrue(sm.hasSfxResource("sfx_energyblast"), "Phải có /audio/sfx/sfx_energyblast.mp3");
        assertTrue(sm.hasSfxResource("sfx_collectable"), "Phải có /audio/sfx/sfx_collectable.mp3");
        assertTrue(sm.hasSfxResource("sfx_pick_up"), "Phải có /audio/sfx/sfx_pick_up.mp3");
        assertTrue(sm.hasSfxResource("sfx_explosion"), "Phải có /audio/sfx/sfx_explosion.wav");
        assertTrue(sm.hasSfxResource("sfx_laserbeam"), "Phải có /audio/sfx/sfx_laserbeam.wav");
        assertTrue(sm.hasSfxResource("sfx_rewind"), "Phải có /audio/sfx/sfx_rewind.wav");
        assertTrue(sm.hasSfxResource("sfx_shieldbreak"), "Phải có /audio/sfx/sfx_shieldbreak.wav");
    }

    @Test
    @DisplayName("AssetManager áp dụng Singleton, chuẩn hóa đường dẫn và Fallback an toàn")
    void testAssetManagerSingletonAndDefensiveFallback() {
        AssetManager a1 = AssetManager.getInstance();
        AssetManager a2 = AssetManager.getInstance();
        assertSame(a1, a2, "AssetManager phải là Singleton");

        assertEquals("/images/characters/player_idle.png",
                AssetManager.normalizeResourcePath("characters/player_idle.png"));
        assertEquals("/images/characters/player_idle.png",
                AssetManager.normalizeResourcePath("images\\characters\\player_idle.png"));
        assertEquals("/images/items/book_algebra.png",
                AssetManager.normalizeResourcePath("/images/items/book_algebra.png"));

        assertFalse(a1.hasResource("characters/file_khong_ton_tai.png"));
        assertTrue(a1.getImage("characters/file_khong_ton_tai.png").isEmpty(),
                "Ảnh không tồn tại phải trả về Optional.empty() thay vì ném ngoại lệ");

        // Khi GraphicsContext == null vẫn không được ném NPE
        AtomicBoolean fallbackCalled = new AtomicBoolean(false);
        assertDoesNotThrow(() -> a1.drawImageOrFallback(
                null, "characters/file_khong_ton_tai.png", 0, 0, 64, 64, false,
                () -> fallbackCalled.set(true)));
    }

    @Test
    @DisplayName("Tất cả Sprite Sheet nhân vật và sách giáo trình tồn tại và đúng kích thước lưới")
    void testBundledSpritesAndItemsIntegrity() throws Exception {
        AssetManager assets = AssetManager.getInstance();

        for (PlayerSpriteSet.Action action : PlayerSpriteSet.Action.values()) {
            String path = AssetManager.normalizeResourcePath(action.getResourcePath());
            assertTrue(assets.hasResource(action.getResourcePath()),
                    "Thiếu sprite sheet: " + path);

            try (InputStream is = getClass().getResourceAsStream(path)) {
                assertNotNull(is);
                BufferedImage img = ImageIO.read(is);
                assertNotNull(img, "Không đọc được file PNG: " + path);
                int expectedW = action.getFrameWidth() * action.getFrameCount();
                assertEquals(expectedW, img.getWidth(),
                        "Chiều rộng strip " + path + " phải bằng frameWidth * frameCount");
                assertEquals(action.getFrameHeight(), img.getHeight(),
                        "Chiều cao strip " + path + " phải khớp frameHeight");
            }
        }

        String[] extraImages = {
                "characters/player_portrait.png",
                "characters/npc_teacher_idle.png",
                "characters/npc_tuan_idle.png",
                "characters/npc_nam_idle.png",
                "characters/npc_nam_letter.png",
                "characters/npc_linh_idle.png",
                "characters/npc_teacher_pe_idle.png",
                "characters/npc_co_ban_com_idle.png",
                "items/book_algebra.png",
                "items/book_calculus.png",
                "items/item_banh_mi_d3.png",
                "items/item_lon_bo_huc.png",
                "items/item_but_chi_2b.png",
                "items/item_the_sinh_vien.png"
        };
        for (String rel : extraImages) {
            assertTrue(assets.hasResource(rel), "Thiếu ảnh: " + rel);
        }
        for (String npcStrip : new String[]{
                "/images/characters/npc_tuan_idle.png",
                "/images/characters/npc_nam_idle.png",
                "/images/characters/npc_nam_letter.png",
                "/images/characters/npc_linh_idle.png",
                "/images/characters/npc_teacher_pe_idle.png",
                "/images/characters/npc_co_ban_com_idle.png"
        }) {
            try (InputStream is = getClass().getResourceAsStream(npcStrip)) {
                assertNotNull(is, "Thiếu sprite strip: " + npcStrip);
                BufferedImage npcImg = ImageIO.read(is);
                assertNotNull(npcImg);
                assertEquals(512, npcImg.getWidth(), npcStrip + " phải rộng 512px (4 frame 128px)");
                assertEquals(128, npcImg.getHeight(), npcStrip + " phải cao 128px");
            }
        }
        for (String itemIcon : new String[]{
                "/images/items/item_banh_mi_d3.png",
                "/images/items/item_lon_bo_huc.png",
                "/images/items/item_but_chi_2b.png",
                "/images/items/item_the_sinh_vien.png"
        }) {
            try (InputStream is = getClass().getResourceAsStream(itemIcon)) {
                assertNotNull(is, "Thiếu icon vật phẩm: " + itemIcon);
                BufferedImage iconImg = ImageIO.read(is);
                assertNotNull(iconImg);
                assertEquals(64, iconImg.getWidth(), itemIcon + " phải rộng 64px");
                assertEquals(64, iconImg.getHeight(), itemIcon + " phải cao 64px");
            }
        }

        // Kiểm tra toàn bộ 5 hiệu ứng VFX kỹ năng (Pi, Shield, Force-field, Beam, Stun)
        for (VfxSpriteSet.Effect effect : VfxSpriteSet.Effect.values()) {
            String path = AssetManager.normalizeResourcePath(effect.getResourcePath());
            assertTrue(assets.hasResource(effect.getResourcePath()), "Thiếu VFX sprite: " + path);
            try (InputStream is = getClass().getResourceAsStream(path)) {
                assertNotNull(is);
                BufferedImage img = ImageIO.read(is);
                assertNotNull(img, "Không đọc được VFX PNG: " + path);
                assertEquals(effect.getFrameWidth() * effect.getFrameCount(), img.getWidth(),
                        "Chiều rộng VFX " + path + " phải bằng frameWidth * frameCount");
                assertEquals(effect.getFrameHeight(), img.getHeight(),
                        "Chiều cao VFX " + path + " phải khớp frameHeight");
            }
            SpriteAnimation anim = VfxSpriteSet.createAnimation(effect);
            assertEquals(effect.getFrameCount(), anim.getFrameCount());
        }

        // Kiểm tra toàn bộ 16 Sprite Sheet Quái vật, Lính Hộ Vệ, Sub-Boss & Boss (TV3 + TV4)
        for (EnemySpriteSet.EnemyKind kind : EnemySpriteSet.EnemyKind.values()) {
            String movePath = AssetManager.normalizeResourcePath(kind.getMovePath());
            String atkPath = AssetManager.normalizeResourcePath(kind.getAttackPath());
            assertTrue(assets.hasResource(kind.getMovePath()), "Thiếu enemy move sprite: " + movePath);
            assertTrue(assets.hasResource(kind.getAttackPath()), "Thiếu enemy attack sprite: " + atkPath);

            try (InputStream is = getClass().getResourceAsStream(movePath)) {
                BufferedImage img = ImageIO.read(is);
                assertNotNull(img);
                assertEquals(kind.getMoveFrameW() * kind.getMoveFrames(), img.getWidth());
                assertEquals(kind.getMoveFrameH(), img.getHeight());
            }
            try (InputStream is = getClass().getResourceAsStream(atkPath)) {
                BufferedImage img = ImageIO.read(is);
                assertNotNull(img);
                assertEquals(kind.getAttackFrameW() * kind.getAttackFrames(), img.getWidth());
                assertEquals(kind.getAttackFrameH(), img.getHeight());
            }
        }
    }

    @Test
    @DisplayName("SpriteAnimation cập nhật đúng chỉ số frame cho cả chế độ loop và one-shot")
    void testSpriteAnimationFrameProgression() {
        // Loop animation: 4 frames @ 10 FPS (0.1s / frame)
        SpriteAnimation loopAnim = new SpriteAnimation("characters/player_idle.png", 128, 128, 4, 10.0, true);
        assertEquals(0.4, loopAnim.getTotalDuration(), 0.0001);
        assertEquals(0, loopAnim.getCurrentFrameIndex());
        loopAnim.update(0.11);
        assertEquals(1, loopAnim.getCurrentFrameIndex());
        loopAnim.update(0.30);
        assertEquals(0, loopAnim.getCurrentFrameIndex(), "Loop animation phải quay lại frame 0");
        assertFalse(loopAnim.isFinished());

        // One-shot animation: 3 frames @ 10 FPS
        SpriteAnimation onceAnim = new SpriteAnimation("characters/player_punch1.png", 160, 128, 3, 10.0, false);
        onceAnim.update(0.50);
        assertEquals(2, onceAnim.getCurrentFrameIndex(), "One-shot phải dừng ở frame cuối");
        assertTrue(onceAnim.isFinished());

        onceAnim.reset();
        assertEquals(0, onceAnim.getCurrentFrameIndex());
        assertFalse(onceAnim.isFinished());
    }

    @Test
    @DisplayName("PlayerSpriteSet chuyển đổi trạng thái hoạt họa và reset frame đúng")
    void testPlayerSpriteSetTransitions() {
        PlayerSpriteSet spriteSet = new PlayerSpriteSet();
        assertEquals(PlayerSpriteSet.Action.IDLE, spriteSet.getCurrentAction());

        spriteSet.update(0.20);
        spriteSet.setAction(PlayerSpriteSet.Action.PUNCH_1);
        assertEquals(PlayerSpriteSet.Action.PUNCH_1, spriteSet.getCurrentAction());
        assertEquals(0, spriteSet.getCurrentAnimation().getCurrentFrameIndex());
    }
}
