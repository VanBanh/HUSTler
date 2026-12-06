package org.example.hustler;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Kiểm thử khói (Smoke Test) xác minh môi trường biên dịch,
 * thư viện JUnit 5 và Jackson Databind hoạt động đồng bộ.
 */
class SmokeTest {

    @Test
    @DisplayName("Kiểm tra môi trường kiểm thử JUnit 5")
    void testJunitEnvironment() {
        assertTrue(true, "Môi trường JUnit 5 hoạt động bình thường.");
    }

    @Test
    @DisplayName("Kiểm tra thư viện Jackson Databind khả dụng")
    void testJacksonAvailability() {
        ObjectMapper mapper = new ObjectMapper();
        assertNotNull(mapper, "Jackson ObjectMapper được khởi tạo thành công.");
    }

    @Test
    @DisplayName("Kiểm tra cấu hình phân giải chuẩn và tỷ lệ 16:9 của GameWindow")
    void testGameWindowTargetResolution() {
        assertEquals(1280.0, org.example.hustler.core.GameWindow.TARGET_WIDTH);
        assertEquals(720.0, org.example.hustler.core.GameWindow.TARGET_HEIGHT);
        assertEquals(16.0 / 9.0, org.example.hustler.core.GameWindow.ASPECT_RATIO, 0.0001);
        assertNotNull(org.example.hustler.core.GameWindow.DEFAULT_TITLE);
    }

    @Test
    @DisplayName("Kiểm tra InputManager quản lý hướng di chuyển ngang")
    void testInputManagerHorizontalAxis() {
        org.example.hustler.core.InputManager input = new org.example.hustler.core.InputManager();
        assertEquals(0.0, input.getHorizontalAxis(), "Mặc định không bấm phím hướng trục ngang bằng 0.0");
    }

    @Test
    @DisplayName("Kiểm tra khởi tạo GameHUD trong package ui")
    void testGameHUDPackageInitialization() {
        org.example.hustler.ui.GameHUD hud = new org.example.hustler.ui.GameHUD();
        assertNotNull(hud, "GameHUD phải khởi tạo thành công trong package ui");
        assertEquals(1280.0, org.example.hustler.ui.GameHUD.LOGIC_WIDTH);
        assertEquals(720.0, org.example.hustler.ui.GameHUD.LOGIC_HEIGHT);
    }

    @Test
    @DisplayName("Kiểm tra tính Đa hình: Player, TrainingDummy, NPC đều kế thừa Entity")
    void testEntityPolymorphismHierarchy() {
        org.example.hustler.entity.Player p = new org.example.hustler.entity.Player(100, 500);
        org.example.hustler.entity.enemy.TrainingDummy d = new org.example.hustler.entity.enemy.TrainingDummy(200, 500);
        org.example.hustler.entity.npc.GiangVienHuongDan t = new org.example.hustler.entity.npc.GiangVienHuongDan(300, 500);

        assertTrue(p instanceof org.example.hustler.entity.Entity, "Player phải kế thừa Entity");
        assertTrue(d instanceof org.example.hustler.entity.Entity, "TrainingDummy phải kế thừa Entity");
        assertTrue(t instanceof org.example.hustler.entity.Entity, "GiangVienHuongDan phải kế thừa Entity");
        assertTrue(t instanceof org.example.hustler.entity.Interactable, "GiangVienHuongDan phải implement Interactable");
    }
}
