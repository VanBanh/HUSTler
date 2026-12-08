package org.example.hustler;

import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import org.example.hustler.core.GameSettings;
import org.example.hustler.combat.LaserSweepHazard;
import org.example.hustler.entity.Player;
import org.example.hustler.item.TheSinhVien;
import org.example.hustler.entity.enemy.AlgebraBoss;
import org.example.hustler.entity.enemy.BomberGuardEnemy;
import org.example.hustler.entity.enemy.BugTargetEnemy;
import org.example.hustler.entity.enemy.CalculusBoss;
import org.example.hustler.entity.enemy.CalculusDiveGuardEnemy;
import org.example.hustler.entity.enemy.CourseBoss;
import org.example.hustler.entity.enemy.DerivativeSubBoss;
import org.example.hustler.entity.enemy.DoubtBoss;
import org.example.hustler.entity.enemy.DsaBoss;
import org.example.hustler.entity.enemy.Enemy;
import org.example.hustler.entity.enemy.FGradeEnemy;
import org.example.hustler.entity.enemy.FailedCourseEnemy;
import org.example.hustler.entity.enemy.GuardMinionEnemy;
import org.example.hustler.entity.enemy.HealerGuardEnemy;
import org.example.hustler.entity.enemy.MidtermSubBoss;
import org.example.hustler.entity.enemy.MiniFailedCourseEnemy;
import org.example.hustler.entity.enemy.PerfectionistBoss;
import org.example.hustler.entity.enemy.PointerNodeEnemy;
import org.example.hustler.entity.enemy.RecursiveSubBoss;
import org.example.hustler.entity.enemy.SlowAuraGuardEnemy;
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
    @DisplayName("Tải đủ 11 phòng chiến dịch HUSTler, Boss 2 đợt Đại Cương tại Giảng Đường D3 và sinh đủ 6 Boss cốt truyện thực")
    void testAllTenCampaignRoomsAndSixRealBosses() {
        GameStateManager gsm = new GameStateManager();
        IntegratedPlayingState state = new IntegratedPlayingState(gsm);

        assertEquals("cong_parabol", state.getCurrentRoomId());
        assertEquals("NĂM 1", state.getGameHud().getStudentYearLabel());
        assertEquals(1, state.getPlayer().getInventory().size(), "Khởi đầu phải có sẵn 1 Bánh Mì D3 trong túi đồ");

        List<String> allRooms = List.of(
                "cong_parabol", "cantin_d3", "giang_duong_d3", "thu_vien_tqb", "phong_may_lab",
                "stadium_hust", "ktx_me_cung", "khuon_vien_c1", "phong_nghien_cuu",
                "giang_duong_b1", "hanh_lang_tot_nghiep"
        );

        Set<Class<?>> spawnedBossTypes = new HashSet<>();
        for (String roomId : allRooms) {
            assertTrue(state.loadRoom(roomId), "Phải tải thành công phòng " + roomId);
            assertEquals(roomId, state.getCurrentRoomId());

            if ("cantin_d3".equals(roomId)) {
                assertTrue(state.getActiveEnemies().isEmpty(), "Căn Tin D3 phải là trạm nghỉ an toàn không có quái");
                assertTrue(state.isRoomCombatCleared("cantin_d3"), "Căn Tin D3 phải mở sẵn cổng sang Giảng Đường D3");
            }

            for (Enemy enemy : state.getActiveEnemies()) {
                if (enemy instanceof CourseBoss) {
                    spawnedBossTypes.add(enemy.getClass());
                }
            }

            if ("giang_duong_d3".equals(roomId)) {
                assertEquals("NĂM 1", state.getGameHud().getStudentYearLabel(), "Giảng Đường D3 thuộc Năm Nhất");
                assertEquals(1, state.getCurrentWaveNumber());
                assertEquals(2, state.getTotalWavesInRoom());
                assertTrue(state.hasPendingEnemyWave(), "Giảng Đường D3 phải có Đợt 2 (Boss Giải Tích 1) đang chờ");

                AlgebraBoss algebraBoss = state.getActiveEnemies().stream()
                        .filter(AlgebraBoss.class::isInstance)
                        .map(AlgebraBoss.class::cast)
                        .findFirst()
                        .orElseThrow(() -> new AssertionError("Đợt 1 Giảng Đường D3 phải có AlgebraBoss"));
                assertTrue(algebraBoss.getMaxHealth() < AlgebraBoss.DEFAULT_MAX_HEALTH,
                        "AlgebraBoss tại Giảng Đường D3 phải được tinh chỉnh hpScale (< 100%) để hợp lý khi đấu 2 đợt");

                // Dọn sạch Đợt 1 (lính/sub-boss trước rồi tới AlgebraBoss) -> kích hoạt Đợt 2 (CalculusBoss)
                state.skipPreBattleStory();
                for (int round = 0; round < 6 && state.getCurrentWaveNumber() == 1; round++) {
                    for (Enemy enemy : List.copyOf(state.getActiveEnemies())) {
                        if (!(enemy instanceof CourseBoss)) {
                            enemy.takeDamage(99999.0);
                        }
                    }
                    state.update(0.05);
                    for (Enemy enemy : List.copyOf(state.getActiveEnemies())) {
                        enemy.takeDamage(99999.0);
                    }
                    state.update(0.05);
                }

                assertEquals(2, state.getCurrentWaveNumber(), "Hạ xong Đợt 1 phải tự động chuyển sang Đợt 2");
                assertFalse(state.hasPendingEnemyWave(), "Sau khi Đợt 2 xuất hiện không còn đợt chờ");
                assertFalse(state.isRoomCombatCleared("giang_duong_d3"), "Phòng chưa được mở cổng khi Đợt 2 chưa bị hạ");
                assertTrue(state.isStoryFrozen(), "Đợt 2 xuất hiện phải hiện BossIntroBanner tạm dừng ngắn");

                CalculusBoss calculusBoss = state.getActiveEnemies().stream()
                        .filter(CalculusBoss.class::isInstance)
                        .map(CalculusBoss.class::cast)
                        .findFirst()
                        .orElseThrow(() -> new AssertionError("Đợt 2 Giảng Đường D3 phải sinh CalculusBoss"));
                assertTrue(calculusBoss.getMaxHealth() < CalculusBoss.DEFAULT_MAX_HEALTH,
                        "CalculusBoss tại Giảng Đường D3 phải được tinh chỉnh hpScale (< 100%)");
                spawnedBossTypes.add(calculusBoss.getClass());

                // Hạ sạch Đợt 2 -> mở cổng sang Năm Hai (Thư Viện TQB)
                state.skipPreBattleStory();
                for (int round = 0; round < 6 && !state.isRoomCombatCleared("giang_duong_d3"); round++) {
                    for (Enemy enemy : List.copyOf(state.getActiveEnemies())) {
                        if (!(enemy instanceof CourseBoss)) {
                            enemy.takeDamage(99999.0);
                        }
                    }
                    state.update(0.05);
                    for (Enemy enemy : List.copyOf(state.getActiveEnemies())) {
                        enemy.takeDamage(99999.0);
                    }
                    state.update(0.05);
                }
                assertTrue(state.isRoomCombatCleared("giang_duong_d3"), "Hạ hết cả 2 đợt Boss Đại Cương phải mở cổng sang Năm Hai");
                assertTrue(state.canEnterRoom("thu_vien_tqb"), "Cổng sang Thư Viện TQB phải mở sau khi vượt Giảng Đường D3");
            }

            if ("phong_may_lab".equals(roomId)) {
                assertTrue(state.getActiveEnemies().stream().anyMatch(DsaBoss.class::isInstance),
                        "Phòng Máy Tính & Lab phải có DsaBoss (CTDL & Giải Thuật)");
            }
            if ("stadium_hust".equals(roomId)) {
                assertFalse(state.getActiveEnemies().isEmpty(), "Sân Vận Động đêm mưa phải có đợt quái thử thách");
                assertTrue(state.getActiveEnemies().stream().noneMatch(CourseBoss.class::isInstance),
                        "Sân Vận Động là màn vượt bão quái, không còn Boss CTDL&GT");
            }
        }

        assertTrue(spawnedBossTypes.contains(AlgebraBoss.class), "Thiếu Boss Đại Số (giang_duong_d3 Đợt 1)");
        assertTrue(spawnedBossTypes.contains(CalculusBoss.class), "Thiếu Boss Giải Tích (giang_duong_d3 Đợt 2)");
        assertTrue(spawnedBossTypes.contains(DsaBoss.class), "Thiếu Boss CTDL&GT (phong_may_lab)");
        assertTrue(spawnedBossTypes.contains(DoubtBoss.class), "Thiếu Mirror Boss The Doubt (ktx_me_cung)");
        assertTrue(spawnedBossTypes.contains(PerfectionistBoss.class), "Thiếu Boss The Perfectionist (phong_nghien_cuu)");
        assertTrue(spawnedBossTypes.contains(ThesisBoss.class), "Thiếu Trùm Cuối Đồ Án ThesisBoss (giang_duong_b1)");
        assertEquals("NĂM 5", state.getGameHud().getStudentYearLabel());

        // Xác minh ánh xạ sprite chuẩn kích thước frame TV4 cho 5 Boss có bộ sprite riêng
        assertEquals(EnemySpriteSet.EnemyKind.ALGEBRA_BOSS, IntegratedSpriteRenderer.resolveEnemyKind(new AlgebraBoss(0, 0)));
        assertEquals(EnemySpriteSet.EnemyKind.CALCULUS_BOSS, IntegratedSpriteRenderer.resolveEnemyKind(new CalculusBoss(0, 0)));
        assertEquals(EnemySpriteSet.EnemyKind.DSA_BOSS, IntegratedSpriteRenderer.resolveEnemyKind(new DsaBoss(0, 0)));
        assertEquals(EnemySpriteSet.EnemyKind.PERFECTIONIST_BOSS, IntegratedSpriteRenderer.resolveEnemyKind(new PerfectionistBoss(0, 0)));
        assertEquals(EnemySpriteSet.EnemyKind.THESIS_BOSS, IntegratedSpriteRenderer.resolveEnemyKind(new ThesisBoss(0, 0)));
        assertEquals(EnemySpriteSet.EnemyKind.MIDTERM_SUB_BOSS, IntegratedSpriteRenderer.resolveEnemyKind(new MidtermSubBoss(0, 0)));
        assertEquals(EnemySpriteSet.EnemyKind.DERIVATIVE_SUB_BOSS, IntegratedSpriteRenderer.resolveEnemyKind(new DerivativeSubBoss(0, 0)));
        RecursiveSubBoss rootRecursive = new RecursiveSubBoss(0, 0);
        RecursiveSubBoss childRecursive = new RecursiveSubBoss("CTDL & GT", "IT3011", 0, 0,
                MidtermSubBoss.DEFAULT_MAX_HEALTH, MidtermSubBoss.DEFAULT_DAMAGE, 155.0, 1, 0);
        assertEquals(EnemySpriteSet.EnemyKind.RECURSIVE_SUB_BOSS, IntegratedSpriteRenderer.resolveEnemyKind(rootRecursive));
        assertEquals(EnemySpriteSet.EnemyKind.RECURSIVE_SUB_BOSS, IntegratedSpriteRenderer.resolveEnemyKind(childRecursive));
        assertTrue(IntegratedSpriteRenderer.resolveEnemyDrawHeight(childRecursive, EnemySpriteSet.EnemyKind.RECURSIVE_SUB_BOSS)
                < IntegratedSpriteRenderer.resolveEnemyDrawHeight(rootRecursive, EnemySpriteSet.EnemyKind.RECURSIVE_SUB_BOSS),
                "Bản sao RecursiveSubBoss đời sau phải vẽ nhỏ hơn bản thể gốc");

        // Xác minh MiniFailedCourseEnemy dùng sprite Môn Nợ bản thu nhỏ (~61% chiều cao bản gốc)
        FailedCourseEnemy fullFailed = new FailedCourseEnemy(0, 0);
        MiniFailedCourseEnemy miniFailed = new MiniFailedCourseEnemy(0, 0);
        assertEquals(EnemySpriteSet.EnemyKind.FAILED_COURSE, IntegratedSpriteRenderer.resolveEnemyKind(miniFailed));
        double fullH = IntegratedSpriteRenderer.resolveEnemyDrawHeight(fullFailed, EnemySpriteSet.EnemyKind.FAILED_COURSE);
        double miniH = IntegratedSpriteRenderer.resolveEnemyDrawHeight(miniFailed, EnemySpriteSet.EnemyKind.FAILED_COURSE);
        assertTrue(miniH < fullH * 0.70, "MiniFailedCourseEnemy phải được vẽ nhỏ hơn rõ rệt so với FailedCourseEnemy gốc");

        // Xác minh toàn bộ 5 loại Lính Gác (Guard Minions) từ TV4 đã được đấu nối đúng sprite & thứ tự kế thừa
        assertEquals(EnemySpriteSet.EnemyKind.GUARD_MINION,
                IntegratedSpriteRenderer.resolveEnemyKind(new GuardMinionEnemy(0, 0)));
        assertEquals(EnemySpriteSet.EnemyKind.SLOW_AURA_GUARD,
                IntegratedSpriteRenderer.resolveEnemyKind(new SlowAuraGuardEnemy(0, 0)),
                "SlowAuraGuardEnemy kế thừa GuardMinionEnemy nhưng phải ánh xạ đúng SLOW_AURA_GUARD");
        assertEquals(EnemySpriteSet.EnemyKind.CALCULUS_DIVE_GUARD,
                IntegratedSpriteRenderer.resolveEnemyKind(new CalculusDiveGuardEnemy(0, 0)));
        assertEquals(EnemySpriteSet.EnemyKind.BOMBER_GUARD,
                IntegratedSpriteRenderer.resolveEnemyKind(new BomberGuardEnemy(0, 0)));
        assertEquals(EnemySpriteSet.EnemyKind.HEALER_GUARD,
                IntegratedSpriteRenderer.resolveEnemyKind(new HealerGuardEnemy(0, 0)));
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

        // Bỏ qua cốt truyện mở màn để kiểm thử trực tiếp cơ chế chiến đấu
        state.skipPreBattleStory();
        assertFalse(state.isStoryFrozen());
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

        // Xác minh tỷ lệ rơi đồ đã được hạ xuống mức thấp theo từng hạng kẻ địch
        assertEquals(0.40, IntegratedPlayingState.resolveDropChance(new AlgebraBoss(0, 0)), 0.001);
        assertEquals(0.20, IntegratedPlayingState.resolveDropChance(new MidtermSubBoss(0, 0)), 0.001);
        assertEquals(0.10, IntegratedPlayingState.resolveDropChance(new FGradeEnemy(0, 0)), 0.001);
        assertEquals(0.10, IntegratedPlayingState.resolveDropChance(new FailedCourseEnemy(0, 0)), 0.001);
        assertEquals(0.05, IntegratedPlayingState.resolveDropChance(new MiniFailedCourseEnemy(0, 0)), 0.001);
        assertEquals(0.05, IntegratedPlayingState.resolveDropChance(new GuardMinionEnemy(0, 0)), 0.001);
        assertEquals(0.0, IntegratedPlayingState.resolveDropChance(new BugTargetEnemy(0, 0)), 0.001);
        assertEquals(0.0, IntegratedPlayingState.resolveDropChance(new PointerNodeEnemy(0, 0)), 0.001);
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
        state.skipPreBattleStory();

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

        // 1. Từ OutroStoryState: ESC không được bỏ qua; đọc hết 5 slide -> quay về MainMenuState dùng factory tích hợp
        OutroStoryState outro = new OutroStoryState(gsm);
        gsm.setState(outro);
        outro.handleKeyPressed(keyPressed(KeyCode.ESCAPE));
        assertInstanceOf(OutroStoryState.class, gsm.getCurrentState(), "ESC không được bỏ qua OutroStoryState");
        for (int i = 0; i < outro.getSlideCount(); i++) {
            outro.update(10.0);
            outro.handleKeyPressed(keyPressed(KeyCode.ENTER));
        }
        assertInstanceOf(MainMenuState.class, gsm.getCurrentState());

        // 2. Từ MainMenuState nhấn ENTER -> vào IntroStoryState -> ESC không bỏ qua; đọc hết 5 slide -> vào IntegratedPlayingState
        gsm.handleKeyPressed(keyPressed(KeyCode.ENTER));
        assertInstanceOf(IntroStoryState.class, gsm.getCurrentState());
        IntroStoryState intro = (IntroStoryState) gsm.getCurrentState();

        gsm.handleKeyPressed(keyPressed(KeyCode.ESCAPE));
        assertInstanceOf(IntroStoryState.class, gsm.getCurrentState(), "ESC không được bỏ qua IntroStoryState");
        for (int i = 0; i < intro.getSlideCount(); i++) {
            gsm.update(10.0);
            gsm.handleKeyPressed(keyPressed(KeyCode.SPACE));
        }
        assertInstanceOf(IntegratedPlayingState.class, gsm.getCurrentState());
    }

    @Test
    @DisplayName("Không tự bật hội thoại NPC khi mới vào màn, mỗi NPC chỉ trò chuyện đúng 1 lần, và ngưng đọng thời gian khi đọc cốt truyện/hội thoại")
    void testPreBattleTimeFreezeAndFullStorySequenceBeforeCombat() {
        GameStateManager gsm = new GameStateManager();
        IntegratedPlayingState state = new IntegratedPlayingState(gsm);

        // 1. Kiểm tra ở Cổng Parabol: đóng StoryBanner KHÔNG được tự mở hội thoại Tuấn trước khi người chơi lại gần bấm [E]
        assertTrue(state.isStoryFrozen(), "Vừa vào Cổng Parabol phải hiện StoryBanner");
        assertFalse(state.isDialogueActive(), "Chưa tương tác NPC thì không được tự mở hộp thoại");
        state.update(6.0);
        state.handleKeyPressed(keyPressed(KeyCode.ENTER));
        assertFalse(state.isDialogueActive(), "Đóng StoryBanner không được tự động bật hội thoại NPC trong phòng");
        assertFalse(state.isStoryFrozen());

        // 2. Vào phòng chiến đấu ktx_me_cung: chỉ chạy StoryBanner -> BossIntroBanner (không tự bật Bức Thư Của Nam)
        assertTrue(state.loadRoom("ktx_me_cung"));
        assertTrue(state.isStoryFrozen(), "Vừa vào màn mới phải ngưng đọng thời gian để đọc cốt truyện");
        assertFalse(state.isDialogueActive(), "Vào màn mới chưa tương tác NPC thì không được bật hội thoại");

        Player player = state.getPlayer();
        Enemy doubtBoss = state.getActiveEnemies().stream()
                .filter(e -> e instanceof DoubtBoss)
                .findFirst()
                .orElseThrow();

        double initialPlayerX = player.getX();
        double initialPlayerEnergy = player.getEnergy();
        double initialBossX = doubtBoss.getX();
        double initialBossHp = doubtBoss.getHealth();

        // Thử bấm phím di chuyển / tấn công & cho trôi thời gian trong khi đang hiện StoryBanner (Pha 1)
        state.handleKeyPressed(keyPressed(KeyCode.D));
        state.handleKeyPressed(keyPressed(KeyCode.I));
        state.update(0.30);
        state.update(0.30);

        assertEquals(initialPlayerX, player.getX(), 0.001, "Player không được di chuyển khi thời gian đang ngưng đọng");
        assertEquals(initialPlayerEnergy, player.getEnergy(), 0.001, "Không được tiêu hao năng lượng chiêu [I] khi đang đọc cốt truyện");
        assertEquals(initialBossX, doubtBoss.getX(), 0.001, "Boss phải đứng yên tuyệt đối khi thời gian đang ngưng đọng");
        assertEquals(initialBossHp, doubtBoss.getHealth(), 0.001, "Boss không được thay đổi máu khi đang ngưng đọng");

        // Khi StoryBanner chưa chạy hết chữ, nhấn ENTER/SPACE không được bỏ qua hay đóng sớm
        state.handleKeyPressed(keyPressed(KeyCode.ENTER));
        state.handleKeyPressed(keyPressed(KeyCode.SPACE));
        assertTrue(state.isStoryFrozen(), "Chưa chạy hết chữ StoryBanner thì ENTER/SPACE không được bỏ qua");

        // Đọc xong StoryBanner -> bấm ENTER -> chuyển thẳng sang BossIntroBanner (KHÔNG tự mở hội thoại NPC)
        state.update(6.0);
        state.handleKeyPressed(keyPressed(KeyCode.ENTER));
        assertFalse(state.isDialogueActive(), "Không được tự bật hội thoại Bức Thư Của Nam khi chưa tương tác NPC");
        assertTrue(state.isStoryFrozen(), "Sau StoryBanner phải chuyển sang BossIntroBanner và vẫn ngưng đọng");
        state.update(0.40);
        assertEquals(initialBossX, doubtBoss.getX(), 0.001, "Boss vẫn phải đứng yên khi BossIntroBanner đang hiện");

        // BossIntroBanner không bị bỏ qua sớm khi nhấn ENTER/SPACE
        state.handleKeyPressed(keyPressed(KeyCode.ENTER));
        state.handleKeyPressed(keyPressed(KeyCode.SPACE));
        assertTrue(state.isStoryFrozen(), "Không được bỏ qua BossIntroBanner sớm bằng ENTER/SPACE");

        // Hết thời lượng BossIntroBanner -> hết ngưng đọng, Boss bắt đầu chiến đấu
        state.update(3.0);
        assertFalse(state.isStoryFrozen(), "Hoàn thành StoryBanner & BossIntroBanner phải mở khóa thời gian chiến đấu");

        state.update(0.25);
        state.update(0.25);
        assertNotEquals(initialBossX, doubtBoss.getX(), "Sau khi hết ngưng đọng thời gian, Boss phải bắt đầu di chuyển chiến đấu");

        // 3. Người chơi chủ động tới gần NPC (Bức Thư Của Nam tại x=292, y=436) và bấm [E] -> mở hội thoại & đóng băng thời gian
        player.setX(292.0);
        player.setY(436.0);
        double bossXBeforeTalk = doubtBoss.getX();
        state.handleKeyPressed(keyPressed(KeyCode.E));
        state.handleKeyReleased(keyReleased(KeyCode.E));
        assertTrue(state.isDialogueActive(), "Nhấn [E] gần NPC lần đầu phải mở hộp thoại");
        assertTrue(state.isStoryFrozen(), "Khi đang trò chuyện với NPC thời gian chiến đấu phải ngưng đọng");
        assertTrue(state.getTalkedNpcs().contains("npc_nam_ktx"));

        // Kiểm tra trong lúc hội thoại chưa chạy hết chữ: Boss đứng yên 100% và ENTER/SPACE/1 không được bỏ qua
        state.update(0.30);
        assertEquals(bossXBeforeTalk, doubtBoss.getX(), 0.001, "Boss phải đứng yên trong suốt cuộc hội thoại");
        state.handleKeyPressed(keyPressed(KeyCode.ENTER));
        state.handleKeyPressed(keyPressed(KeyCode.SPACE));
        state.handleKeyPressed(keyPressed(KeyCode.DIGIT1));
        assertTrue(state.isDialogueActive(), "Chưa chạy hết chữ node 1 thì không được chọn đáp án hay đóng hộp thoại");

        // Đọc hết 2 node của dialogue_nam_ktx rồi hoàn tất
        state.update(6.0);
        state.handleKeyPressed(keyPressed(KeyCode.ENTER));
        assertTrue(state.isDialogueActive(), "Vẫn còn node hội thoại thứ 2");
        state.handleKeyPressed(keyPressed(KeyCode.SPACE));
        assertTrue(state.isDialogueActive(), "Chưa chạy hết chữ node 2 thì SPACE chưa được đóng hội thoại");

        state.update(6.0);
        state.handleKeyPressed(keyPressed(KeyCode.SPACE));
        assertFalse(state.isDialogueActive(), "Đọc xong toàn bộ hội thoại phải đóng DialogueBox");
        assertFalse(state.isStoryFrozen());

        // 4. Bấm [E] lại lần thứ 2 ngay cạnh cùng NPC đó -> KHÔNG được mở lại cuộc hội thoại nữa!
        state.handleKeyPressed(keyPressed(KeyCode.E));
        state.handleKeyReleased(keyReleased(KeyCode.E));
        assertFalse(state.isDialogueActive(), "Mỗi NPC chỉ được trò chuyện 1 lần — bấm [E] lại không được lặp hội thoại");
        assertFalse(state.isStoryFrozen());
    }

    @Test
    @DisplayName("Bộ nút IntegratedPlayingState chuẩn TV2: chỉ Double Jump (không nhảy vô hạn), W+D không ra chiêu I, khóa thao tác khi tung U/I/J và bỏ SHIFT Dash")
    void testIntegratedPlayerControlsDoubleJumpAndNoAccidentalSkillI() {
        GameStateManager gsm = new GameStateManager();
        IntegratedPlayingState state = new IntegratedPlayingState(gsm);
        state.loadRoom("cong_parabol");
        state.skipPreBattleStory();

        Player player = state.getPlayer();
        player.setX(200.0);
        player.setY(IntegratedPlayingState.GROUND_Y - player.getHeight());
        player.setOnGround(true, IntegratedPlayingState.GROUND_Y);
        player.setEnergy(100.0);

        // 1. Nhấn tổ hợp W + D: chỉ nhảy & đi sang phải, tuyệt đối KHÔNG kích hoạt chiêu I
        state.handleKeyPressed(keyPressed(KeyCode.D));
        state.handleKeyPressed(keyPressed(KeyCode.W));
        state.update(0.05);

        assertEquals(100.0, player.getEnergy(), 0.001, "Nhấn W + D không được tiêu hao MP hay kích hoạt chiêu I");
        assertFalse(player.isCastingSkillI(), "Nhấn W + D không được tung chiêu I");
        assertTrue(player.getActiveAttacks().isEmpty(), "Nhấn W + D không được tạo hitbox tấn công");
        assertTrue(player.getX() > 200.0, "Giữ D phải di chuyển sang phải");
        assertTrue(player.getVy() < 0.0, "Nhấn W phải nhảy lên");

        // 2. Kiểm tra cơ chế chỉ Double Jump (không nhảy liên tục khi đang rơi)
        state.handleKeyReleased(keyReleased(KeyCode.W));
        state.handleKeyReleased(keyReleased(KeyCode.D));
        for (int i = 0; i < 25; i++) {
            state.update(0.02); // bay lên đỉnh rồi bắt đầu rơi
        }
        assertFalse(player.isOnGround());
        assertTrue(player.getVy() >= 0.0, "Phải đang rơi xuống trước khi Double Jump");

        // Nhảy lần 2 (Double Jump)
        state.handleKeyPressed(keyPressed(KeyCode.W));
        state.handleKeyReleased(keyReleased(KeyCode.W));
        assertTrue(player.getVy() < 0.0, "Double Jump lần 2 phải hoạt động");
        assertFalse(player.canDoubleJump(), "Đã dùng hết lượt Double Jump");

        // Bay lên đỉnh lần 2 rồi rơi xuống (đủ xa mặt đất)
        for (int i = 0; i < 22; i++) {
            state.update(0.02);
        }
        assertFalse(player.isOnGround());
        double vyFalling = player.getVy();
        assertTrue(vyFalling > 0.0, "Phải đang rơi sau Double Jump");

        // Nhấn W / SPACE lần 3 trên không -> KHÔNG ĐƯỢC NHẢY TIẾP
        state.handleKeyPressed(keyPressed(KeyCode.W));
        state.handleKeyReleased(keyReleased(KeyCode.W));
        state.handleKeyPressed(keyPressed(KeyCode.SPACE));
        state.handleKeyReleased(keyReleased(KeyCode.SPACE));
        assertEquals(vyFalling, player.getVy(), 0.001, "Không được nhảy lần 3/liên tục khi đang rơi giữa không trung");

        // Cho rơi chạm đất lại -> hồi phục Double Jump
        for (int i = 0; i < 60; i++) {
            state.update(0.02);
        }
        assertTrue(player.isOnGround(), "Phải tiếp đất sau khi rơi");
        assertTrue(player.canDoubleJump(), "Chạm đất phải hồi lại lượt Double Jump");

        // 3. Kiểm tra SHIFT không kích hoạt Dash, chỉ phím L mới kích hoạt Dash (chuẩn TV2)
        state.handleKeyPressed(keyPressed(KeyCode.SHIFT));
        state.handleKeyReleased(keyReleased(KeyCode.SHIFT));
        assertFalse(player.isDashing(), "Phím SHIFT không được kích hoạt Dash");

        state.handleKeyPressed(keyPressed(KeyCode.L));
        state.handleKeyReleased(keyReleased(KeyCode.L));
        assertTrue(player.isDashing(), "Phím L phải kích hoạt Dash");
        for (int i = 0; i < 20; i++) {
            state.update(0.02);
        }
        assertFalse(player.isDashing());

        // 4. Kiểm tra khóa thao tác (isActionLocked) trong khi tung chiêu U: không dùng được đồ [1] hay tụt bục [DOWN]
        player.setHp(60.0);
        int itemsBefore = player.getInventory().size();
        state.handleKeyPressed(keyPressed(KeyCode.U));
        state.handleKeyReleased(keyReleased(KeyCode.U));
        assertTrue(player.isActionLocked(), "Đang tung chiêu U phải khóa hành động");

        state.handleKeyPressed(keyPressed(KeyCode.DIGIT1));
        state.handleKeyReleased(keyReleased(KeyCode.DIGIT1));
        state.handleKeyPressed(keyPressed(KeyCode.DIGIT1));
        state.handleKeyReleased(keyReleased(KeyCode.DIGIT1));
        assertEquals(itemsBefore, player.getInventory().size(), "Không được dùng đồ khi đang bị khóa hành động (tung chiêu U)");
        assertEquals(60.0, player.getHp(), 0.001);

        // Chờ hết chiêu U (0.40s) + hồi chiêu (0.65s) rồi kiểm tra KHÔNG thể vừa giữ [S] đỡ đòn vừa ném [K]
        for (int i = 0; i < 40; i++) {
            state.update(0.02);
        }
        assertFalse(player.isActionLocked());

        // 5. Giữ [S] bật khiên -> nhấn [K] ném phi tiêu: phải hủy khiên ngay và KHÔNG tự bật lại khiên khi vẫn giữ [S]
        state.handleKeyPressed(keyPressed(KeyCode.S));
        assertTrue(player.isBlocking(), "Nhấn [S] trên mặt đất phải bật Khiên 360°");

        state.handleKeyPressed(keyPressed(KeyCode.K));
        state.handleKeyReleased(keyReleased(KeyCode.K));
        assertFalse(player.isBlocking(), "Bấm [K] phải hủy ngay trạng thái đỡ đòn [S]");

        // Mô phỏng OS key-repeat phím [S] + nhiều frame update trong khi vẫn đang giữ [S]
        for (int i = 0; i < 10; i++) {
            state.handleKeyPressed(keyPressed(KeyCode.S)); // key repeat của OS khi vẫn giữ S
            state.update(0.02);
            assertFalse(player.isBlocking(), "Không được tự bật lại khiên khi đang giữ [S] sau khi ném [K]");
        }

        // Nhả [S] rồi nhấn [S] lại mới bật khiên lại được
        state.handleKeyReleased(keyReleased(KeyCode.S));
        state.handleKeyPressed(keyPressed(KeyCode.S));
        assertTrue(player.isBlocking(), "Sau khi nhả và nhấn lại [S] trên mặt đất phải bật lại Khiên 360°");
        state.handleKeyReleased(keyReleased(KeyCode.S));
    }

    @Test
    @DisplayName("Gói cân bằng sát thương: Boss mạnh dần qua 5 năm (cao hơn quái thường), giáp không ép về -1, Laser gây sát thương thực và không cộng dồn trang bị trùng")
    void testDamageBalanceBossScalingDefenseFloorAndNoDuplicateEquipStack() {
        // 1. Kiểm tra thang sát thương Boss tăng tiến từ Năm 1 -> Năm 5 và cao hơn quái thường
        assertTrue(AlgebraBoss.DEFAULT_DAMAGE > FailedCourseEnemy.DEFAULT_DAMAGE);
        assertTrue(CalculusBoss.DEFAULT_DAMAGE > AlgebraBoss.DEFAULT_DAMAGE);
        assertTrue(DsaBoss.DEFAULT_DAMAGE > CalculusBoss.DEFAULT_DAMAGE);
        assertTrue(DoubtBoss.DEFAULT_DAMAGE > DsaBoss.DEFAULT_DAMAGE);
        assertTrue(PerfectionistBoss.DEFAULT_DAMAGE > DoubtBoss.DEFAULT_DAMAGE);
        assertTrue(ThesisBoss.DEFAULT_DAMAGE > PerfectionistBoss.DEFAULT_DAMAGE);

        // 2. Ngay cả khi Player lên cấp cao (DEF = 30), trúng đòn không đỡ của Boss vẫn mất tối thiểu 35% sát thương gốc (không bị tụt về -1)
        Player highDefPlayer = new Player(100.0, 540.0);
        highDefPlayer.setDef(30.0);
        double taken = highDefPlayer.takeDamage(ThesisBoss.DEFAULT_DAMAGE);
        assertEquals(ThesisBoss.DEFAULT_DAMAGE * 0.35, taken, 0.001,
                "Giáp cao chỉ giảm tối đa 65% sát thương khi không bật khiên (không bao giờ ép về -1)");
        assertTrue(taken > 10.0);

        // 3. Laser Boss gây sát thương thực (không bị kẹp về -1 ở DEF mặc định 5)
        Player laserTarget = new Player(200.0, 620.0 - 64.0);
        LaserSweepHazard beam = LaserSweepHazard.createGroundSweep(1280.0, 620.0, 0.05, 0.8, AlgebraBoss.DEFAULT_DAMAGE * 1.15, "LASER");
        beam.update(0.10, List.of(), 620.0, 1280.0, null);
        double hpBeforeLaser = laserTarget.getHp();
        beam.update(0.10, List.of(), 620.0, 1280.0, laserTarget);
        assertTrue(hpBeforeLaser - laserTarget.getHp() >= 10.0,
                "Tia Laser của Boss Đại Số phải gây sát thương đáng kể (không bị giảm về -1)");

        // 4. Không thể trang bị cộng dồn 2 Thẻ Sinh Viên HUST cùng lúc trong túi đồ
        Player equipPlayer = new Player(100.0, 540.0);
        double baseDef = equipPlayer.getDef();
        TheSinhVien card1 = new TheSinhVien(0, 0);
        TheSinhVien card2 = new TheSinhVien(0, 0);
        equipPlayer.getInventory().addItem(card1);
        equipPlayer.getInventory().addItem(card2);

        assertTrue(equipPlayer.getInventory().useItem(0, equipPlayer));
        assertTrue(card1.isEquipped());
        assertEquals(baseDef + card1.getBonusDef(), equipPlayer.getDef(), 0.001);

        assertFalse(equipPlayer.getInventory().useItem(1, equipPlayer),
                "Không được phép mặc cộng dồn thêm 1 Thẻ Sinh Viên HUST thứ 2");
        assertFalse(card2.isEquipped());
        assertEquals(baseDef + card1.getBonusDef(), equipPlayer.getDef(), 0.001);
    }

    @Test
    @DisplayName("Khiên [S] trong màn chơi tích hợp đỡ được nhiều đòn liên tiếp, chặn choáng và tự hồi khi nhả [S]")
    void testIntegratedShieldBlocksMultipleHitsStunAndRegenerates() {
        GameStateManager gsm = new GameStateManager();
        IntegratedPlayingState state = new IntegratedPlayingState(gsm);
        state.loadRoom("cong_parabol");
        state.skipPreBattleStory();

        Player player = state.getPlayer();
        player.setX(400.0);
        player.setY(IntegratedPlayingState.GROUND_Y - player.getHeight());
        player.setOnGround(true, IntegratedPlayingState.GROUND_Y);
        double maxShield = player.getMaxShieldHp();
        assertEquals(100.0, maxShield, 0.001);

        // Giữ phím [S] bật khiên trên mặt đất
        state.handleKeyPressed(keyPressed(KeyCode.S));
        assertTrue(player.isBlocking());

        // Đòn 1 (30 dmg + knockback dọc -170): vẫn giữ khiên liên tục sau các frame physics update!
        assertEquals(0.0, player.takeDamage(30.0, -220.0, -170.0), 0.001);
        for (int i = 0; i < 15; i++) {
            state.update(0.02); // 0.30s trôi qua trong khi vẫn giữ [S]
        }
        assertTrue(player.isOnGround(), "Sau khi đỡ đòn nhân vật vẫn phải đứng chắc trên sàn");
        assertTrue(player.isBlocking(), "Giữ [S] sau đòn 1 khiên phải vẫn đang bật (không được tự tắt sau 1 đòn!)");
        assertEquals(70.0, player.getShieldHp(), 0.001);

        // Đòn 2 (30 dmg) + đòn choáng trực tiếp: vẫn đỡ trọn vẹn & không bị choáng!
        assertEquals(0.0, player.takeDamage(30.0, 220.0, -170.0), 0.001);
        player.applyStun(1.0);
        assertFalse(player.isStunned(), "Khiên còn độ bền phải chặn đứng hiệu ứng choáng");
        assertTrue(player.isBlocking());
        assertEquals(30.0, player.getShieldHp(), 0.001);

        // Nhả [S] -> không có delay/cooldown, tự hồi ngay lập tức!
        state.handleKeyReleased(keyReleased(KeyCode.S));
        assertFalse(player.isBlocking());
        for (int i = 0; i < 50; i++) {
            state.update(0.02); // 1.0s
        }
        assertTrue(player.getShieldHp() >= 60.0, "Sau khi nhả [S], độ bền khiên phải tự hồi ngay không cần chờ delay");
    }
}
