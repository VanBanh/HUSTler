package org.example.hustler;

import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import org.example.hustler.core.GameSettings;
import org.example.hustler.entity.Player;
import org.example.hustler.entity.enemy.AlgebraBoss;
import org.example.hustler.entity.enemy.CalculusBoss;
import org.example.hustler.entity.enemy.CourseBoss;
import org.example.hustler.entity.enemy.DoubtBoss;
import org.example.hustler.entity.enemy.DsaBoss;
import org.example.hustler.entity.enemy.Enemy;
import org.example.hustler.entity.enemy.PerfectionistBoss;
import org.example.hustler.entity.enemy.ThesisBoss;
import org.example.hustler.graphics.EnemySpriteSet;
import org.example.hustler.graphics.IntegratedSpriteRenderer;
import org.example.hustler.graphics.PlayerSpriteSet;
import org.example.hustler.state.GameStateManager;
import org.example.hustler.state.IntegratedPlayingState;
import org.example.hustler.state.IntroStoryState;
import org.example.hustler.state.MainMenuState;
import org.example.hustler.state.OutroStoryState;
import org.example.hustler.state.PauseMenuState;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Bộ kiểm thử tích hợp Bước 5:
 * Xác minh toàn bộ 4 phân hệ TV2 (Combat/Player/Items/HUD) + TV3 (6 Boss/AI/Difficulty)
 * + TV4 (SpriteSet/VFX/Audio) + TV5 (10 map/Story/Menu/Pause/Outro) vận hành liền mạch.
 */
class IntegratedGameplayTest {

    @AfterEach
    void resetSettings() {
        GameSettings.setDifficulty(GameSettings.Difficulty.NORMAL);
    }

    private static KeyEvent keyPressed(KeyCode code) {
        return new KeyEvent(KeyEvent.KEY_PRESSED, "", "", code, false, false, false, false);
    }

    private static KeyEvent keyReleased(KeyCode code) {
        return new KeyEvent(KeyEvent.KEY_RELEASED, "", "", code, false, false, false, false);
    }

    @Test
    @DisplayName("Tải đủ 10 phòng chiến dịch HUSTler và sinh đủ toàn bộ 6 Boss cốt truyện thực từ TV3")
    void testAllTenCampaignRoomsAndSixRealBosses() {
        GameStateManager gsm = new GameStateManager();
        IntegratedPlayingState state = new IntegratedPlayingState(gsm);

        assertEquals("cong_parabol", state.getCurrentRoomId());
        assertEquals("NĂM 1", state.getGameHud().getStudentYearLabel());
        assertEquals(1, state.getPlayer().getInventory().size(), "Khởi đầu phải có sẵn 1 Bánh Mì D3 trong túi đồ");

        List<String> allRooms = List.of(
                "cong_parabol", "cantin_d3", "thu_vien_tqb", "phong_may_lab",
                "stadium_hust", "ktx_me_cung", "khuon_vien_c1", "phong_nghien_cuu",
                "giang_duong_b1", "hanh_lang_tot_nghiep"
        );

        Set<Class<?>> spawnedBossTypes = new HashSet<>();
        for (String roomId : allRooms) {
            assertTrue(state.loadRoom(roomId), "Phải tải thành công phòng " + roomId);
            assertEquals(roomId, state.getCurrentRoomId());
            for (Enemy enemy : state.getActiveEnemies()) {
                if (enemy instanceof CourseBoss) {
                    spawnedBossTypes.add(enemy.getClass());
                }
            }
        }

        assertTrue(spawnedBossTypes.contains(AlgebraBoss.class), "Thiếu Boss Đại Số (cantin_d3)");
        assertTrue(spawnedBossTypes.contains(CalculusBoss.class), "Thiếu Boss Giải Tích (phong_may_lab)");
        assertTrue(spawnedBossTypes.contains(DsaBoss.class), "Thiếu Boss CTDL&GT (stadium_hust)");
        assertTrue(spawnedBossTypes.contains(DoubtBoss.class), "Thiếu Mirror Boss The Doubt (ktx_me_cung)");
        assertTrue(spawnedBossTypes.contains(PerfectionistBoss.class), "Thiếu Boss The Perfectionist (phong_nghien_cuu)");
        assertTrue(spawnedBossTypes.contains(ThesisBoss.class), "Thiếu Trùm Cuối Đồ Án ThesisBoss (giang_duong_b1)");
        assertEquals("NĂM 5", state.getGameHud().getStudentYearLabel());

        // Xác minh ánh xạ sprite chuẩn kích thước frame TV4 cho 4 Boss môn học
        assertEquals(EnemySpriteSet.EnemyKind.ALGEBRA_BOSS, IntegratedSpriteRenderer.resolveEnemyKind(new AlgebraBoss(0, 0)));
        assertEquals(EnemySpriteSet.EnemyKind.CALCULUS_BOSS, IntegratedSpriteRenderer.resolveEnemyKind(new CalculusBoss(0, 0)));
        assertEquals(EnemySpriteSet.EnemyKind.DSA_BOSS, IntegratedSpriteRenderer.resolveEnemyKind(new DsaBoss(0, 0)));
        assertEquals(EnemySpriteSet.EnemyKind.THESIS_BOSS, IntegratedSpriteRenderer.resolveEnemyKind(new ThesisBoss(0, 0)));
    }

    @Test
    @DisplayName("Combat tích hợp TV2 + TV3: Đánh thường/Kỹ năng hạ quái, cộng EXP, rơi đồ và tự mở cổng phòng")
    void testIntegratedCombatRewardsDropsAndPortalUnlock() {
        GameStateManager gsm = new GameStateManager();
        IntegratedPlayingState state = new IntegratedPlayingState(gsm);

        assertTrue(state.loadRoom("khuon_vien_c1"));
        assertFalse(state.canEnterRoom("phong_nghien_cuu"), "Cổng phải đang khóa khi chưa hạ quái trong Khuôn Viên C1");
        assertTrue(state.canEnterRoom("ktx_me_cung"), "Cổng quay lui phòng trước phải luôn mở");
        assertFalse(state.getActiveEnemies().isEmpty());

        Player player = state.getPlayer();
        double expBefore = player.getExp();
        Enemy target = state.getActiveEnemies().get(0);

        // Di chuyển Player lại gần quái và tung Siêu Chưởng [I] (đã có sẵn 100% MP)
        player.setX(target.getX() - 60.0);
        player.setY(IntegratedPlayingState.GROUND_Y - player.getHeight());
        player.setFacingRight(true);
        player.setOnGround(true, IntegratedPlayingState.GROUND_Y);

        // Bỏ qua banner đầu phòng nếu đang hiện
        state.handleKeyPressed(keyPressed(KeyCode.ENTER));
        state.handleKeyPressed(keyPressed(KeyCode.I));
        state.update(0.05);
        assertEquals(PlayerSpriteSet.Action.CAST_BEAM, state.getSpriteRenderer().getCurrentPlayerSpriteAction(),
                "Khi tung chiêu [I] phải chuyển sang sprite CAST_BEAM");
        assertTrue(target.getHealth() < target.getMaxHealth(), "Đòn đánh TV2 phải gây sát thương thực lên quái TV3");

        // Hạ toàn bộ quái còn lại trong phòng để xác minh thưởng EXP & mở cổng
        for (Enemy enemy : List.copyOf(state.getActiveEnemies())) {
            enemy.takeDamage(99999.0);
        }
        state.update(0.05);
        // Nếu FailedCourseEnemy tách thêm bản thể nhỏ, hạ nốt chúng
        for (Enemy enemy : List.copyOf(state.getActiveEnemies())) {
            enemy.takeDamage(99999.0);
        }
        state.update(0.05);

        assertTrue(state.isRoomCombatCleared("khuon_vien_c1"), "Phòng phải được đánh dấu đã sạch quái");
        assertTrue(state.canEnterRoom("phong_nghien_cuu"), "Cổng tiến sang Phòng Nghiên Cứu phải mở sau khi sạch quái");
        assertTrue(player.getExp() > expBefore || player.getLvl() > 2, "Hạ quái phải thưởng EXP cho Player");
    }

    @Test
    @DisplayName("Đổi độ khó trong PauseMenuState cập nhật ngay chỉ số HP/Damage Boss và tách biệt rõ phím [S] / [DOWN]")
    void testPauseDifficultyRefreshAndShieldVsPlatformDrop() {
        GameStateManager gsm = new GameStateManager();
        gsm.setMainMenuFactory(() -> new MainMenuState(
                gsm,
                () -> new IntroStoryState(gsm, () -> new IntegratedPlayingState(gsm))
        ));

        IntegratedPlayingState state = new IntegratedPlayingState(gsm);
        state.loadRoom("ktx_me_cung"); // Có DoubtBoss (không khiên, dễ kiểm tra máu)
        state.handleKeyPressed(keyPressed(KeyCode.ENTER));
        state.handleKeyPressed(keyPressed(KeyCode.ENTER));

        Enemy doubtBoss = state.getActiveEnemies().stream()
                .filter(e -> e instanceof DoubtBoss)
                .findFirst()
                .orElseThrow();
        double normalHp = doubtBoss.getMaxHealth();

        // Mở Pause Menu và chuyển độ khó sang Ác Mộng (phím 4)
        PauseMenuState pause = new PauseMenuState(gsm, state, state::refreshCurrentRoomDifficulty);
        gsm.setState(pause);
        pause.handleKeyPressed(keyPressed(KeyCode.DIGIT4));

        assertEquals(GameSettings.Difficulty.NIGHTMARE, GameSettings.getCurrentDifficulty());
        assertTrue(doubtBoss.getMaxHealth() > normalHp, "Đổi độ khó sang Ác Mộng phải tăng Max HP Boss ngay lập tức");

        // Kiểm tra giữ [S] bật Khiên 360° trên mặt đất và [DOWN] tụt khỏi bục không xung đột
        Player player = state.getPlayer();
        player.setOnGround(true, IntegratedPlayingState.GROUND_Y);
        state.handleKeyPressed(keyPressed(KeyCode.S));
        assertTrue(player.isBlocking(), "Giữ [S] trên mặt đất phải bật Khiên 360°");
        state.handleKeyReleased(keyReleased(KeyCode.S));
        assertFalse(player.isBlocking(), "Nhả [S] phải tắt Khiên 360°");

        // Đặt Player lên bục cao rồi nhấn [DOWN]
        double platY = state.getElevatedPlatforms().get(0).getY();
        player.setX(state.getElevatedPlatforms().get(0).getX() + 30.0);
        player.setOnGround(true, platY);
        state.handleKeyPressed(keyPressed(KeyCode.DOWN));
        state.update(0.10);
        assertTrue(player.getY() + player.getHeight() > platY + 10.0, "Nhấn [DOWN] phải tụt xuyên qua bục cao xuống dưới");
    }

    @Test
    @DisplayName("Factory quay về Menu chính hoạt động đồng nhất từ PauseMenuState và OutroStoryState")
    void testMainMenuFactoryRoundTrip() {
        GameStateManager gsm = new GameStateManager();
        gsm.setMainMenuFactory(() -> new MainMenuState(
                gsm,
                () -> new IntroStoryState(gsm, () -> new IntegratedPlayingState(gsm))
        ));

        // 1. Từ OutroStoryState nhấn ESC -> quay về MainMenuState dùng factory tích hợp
        OutroStoryState outro = new OutroStoryState(gsm);
        gsm.setState(outro);
        outro.handleKeyPressed(keyPressed(KeyCode.ESCAPE));
        assertInstanceOf(MainMenuState.class, gsm.getCurrentState());

        // 2. Từ MainMenuState nhấn ENTER -> vào IntroStoryState -> nhấn ESC -> vào IntegratedPlayingState
        gsm.handleKeyPressed(keyPressed(KeyCode.ENTER));
        assertInstanceOf(IntroStoryState.class, gsm.getCurrentState());

        gsm.handleKeyPressed(keyPressed(KeyCode.ESCAPE));
        assertInstanceOf(IntegratedPlayingState.class, gsm.getCurrentState());
    }
}
