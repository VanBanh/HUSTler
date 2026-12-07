package org.example.hustler.entity.enemy;

import org.example.hustler.combat.AsymptoteZone;
import org.example.hustler.combat.CombatHazard;
import org.example.hustler.combat.InfiniteLoopZone;
import org.example.hustler.combat.IntegralRainHazard;
import org.example.hustler.combat.LaserSweepHazard;
import org.example.hustler.combat.RewindLoopZone;
import org.example.hustler.combat.ShockwaveHazard;
import org.example.hustler.core.GameSettings;
import org.example.hustler.data.RoomLoader;
import org.example.hustler.entity.Player;
import org.example.hustler.entity.enemy.boss.DeadlineHybridSupportBehavior;
import org.example.hustler.entity.enemy.boss.IntegralRainThresholdAction;
import org.example.hustler.entity.enemy.boss.KnockbackAoEThresholdAction;
import org.example.hustler.entity.enemy.boss.PeriodicDeadlineShieldRule;
import org.example.hustler.entity.enemy.boss.PointerHealLinkThresholdAction;
import org.example.hustler.entity.enemy.boss.RecursiveCloneSubBossRule;
import org.example.hustler.entity.enemy.boss.SprintDashThresholdAction;
import org.example.hustler.world.Platform;
import org.example.hustler.world.Room;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Kiểm thử toàn diện việc phân hóa cơ chế Boss chính, Boss phụ, Chiêu hỗ trợ, Pha độ khó cao,
 * Lính gác không bắn đạn, tương tác bục nhảy và kiến trúc Strategy Pattern cho cả 4 màn chơi.
 */
class StageBossDifferentiationTest {

    @BeforeEach
    void setUp() {
        GameSettings.resetToDefault();
    }

    @AfterEach
    void tearDown() {
        GameSettings.resetToDefault();
    }

    @Test
    @DisplayName("Màn 1 (Đại Số Tuyến Tính): Khiên Boss phụ Giữa Kỳ, Vùng Ma Trận + Laser quét, AoE Knockback độ khó cao và Lính đi bộ cận chiến")
    void testStage1AlgebraBossMechanics() throws IOException {
        GameSettings.setDifficulty(GameSettings.Difficulty.HARD);
        Room room = new RoomLoader().loadFromResource("/data/rooms/d3_algebra_year1.json");
        Player player = new Player(420.0, room.getGroundY() - 68.0);
        player.setGravityEnabled(true);
        player.setOnGround(true);
        room.setPlayer(player);

        AlgebraBoss boss = room.getEnemies().stream()
                .filter(e -> e instanceof AlgebraBoss).map(e -> (AlgebraBoss) e).findFirst().orElseThrow();
        assertInstanceOf(KnockbackAoEThresholdAction.class, boss.getPhaseThresholdAction());
        assertTrue(boss.isInvulnerableUntilMinionsSpawned(), "Boss Màn 1 phải miễn sát thương khi Boss phụ Giữa Kỳ còn sống");

        // Chiêu hỗ trợ: Vùng Ma Trận làm chậm + 1 tia Laser quét (ngang hoặc dọc)
        InfiniteLoopZone matrixZone = boss.castSupportCrowdControl(player);
        assertNotNull(matrixZone);
        List<CombatHazard> hazards1 = boss.consumeSpawnedHazards();
        assertEquals(1, hazards1.size(), "Chiêu hỗ trợ Màn 1 phải sinh kèm 1 tia Laser Ma Trận");
        LaserSweepHazard sweep1 = assertInstanceOf(LaserSweepHazard.class, hazards1.getFirst());
        assertEquals(LaserSweepHazard.SweepMode.GROUND_LOW, sweep1.getMode(),
                "Khi người chơi đứng dưới mặt đất, Laser Ma Trận quét sát mặt đất ép người chơi nhảy lên bục");

        // Lần gọi thứ 2: quét cột dọc qua các bục nhảy
        boss.castSupportCrowdControl(player);
        LaserSweepHazard sweep2 = assertInstanceOf(LaserSweepHazard.class, boss.consumeSpawnedHazards().getFirst());
        assertEquals(LaserSweepHazard.SweepMode.VERTICAL_COLUMN, sweep2.getMode(),
                "Nhịp xen kẽ sinh tia Laser cột dọc quét ngang qua các bục nhảy");

        // Hạ Boss phụ -> phá bất tử Boss chính
        MidtermSubBoss midterm = boss.getMidtermSubBoss();
        assertNotNull(midterm);
        midterm.takeDamage(midterm.getMaxHealth() + 500.0);
        assertFalse(boss.isInvulnerableUntilMinionsSpawned());

        // Pha độ khó cao (< 50% HP ở HARD): dịch chuyển ra xa + sau cảnh báo tung AoE đẩy lùi (knockback) người chơi về rìa màn hình
        double playerStartX = player.getX();
        boss.takeDamage(boss.getMaxHealth() * 0.55);
        assertEquals(1, boss.getTeleportCount());
        double expectedRightEdgeX = room.getWidth() - CourseBoss.TELEPORT_EDGE_MARGIN - boss.getWidth();
        assertEquals(expectedRightEdgeX, boss.getX(), 1e-6, "Player ở bên trái -> Boss dịch chuyển ra mép phải xa nhất");

        // Qua hết nhịp telegraph ngắn ở độ khó cao -> giải phóng sóng đẩy lùi Player sang phía rìa trái màn hình!
        for (int i = 0; i < 35; i++) {
            room.update(1.0 / 60.0);
        }
        assertTrue(player.getX() < playerStartX - 80.0,
                "Đòn AoE độ khó cao của Boss Đại Số phải đẩy lùi (knockback) người chơi về phía rìa màn hình đối diện");
    }

    @Test
    @DisplayName("Màn 2 (Giải Tích 1): Boss phụ Đạo Hàm tăng tốc & reset khi nhảy bục cao, Vùng Tiệm Cận hút tâm, Mưa Tích Phân bị bục chắn và Lính bay bổ nhào")
    void testStage2CalculusBossMechanics() throws IOException {
        GameSettings.setDifficulty(GameSettings.Difficulty.HARD);
        Room room = new RoomLoader().loadFromResource("/data/rooms/d5_calculus_year1.json");
        Player player = new Player(450.0, room.getGroundY() - 68.0);
        player.setGravityEnabled(true);
        player.setOnGround(true);
        room.setPlayer(player);

        CalculusBoss boss = room.getEnemies().stream()
                .filter(e -> e instanceof CalculusBoss).map(e -> (CalculusBoss) e).findFirst().orElseThrow();
        DerivativeSubBoss derivSub = assertInstanceOf(DerivativeSubBoss.class, boss.getMidtermSubBoss());
        double initialSpeed = derivSub.getInitialBaseSpeed();
        assertEquals(1.0, derivSub.getAccelerationMultiplier(), 1e-6);

        // 1. Boss phụ Đạo Hàm truy đuổi liên tục trên mặt đất -> tốc độ tăng dần rõ rệt
        for (int i = 0; i < 120; i++) {
            derivSub.update(1.0 / 60.0, player);
        }
        assertTrue(derivSub.getAccelerationMultiplier() > 1.40,
                "Boss phụ Đạo Hàm càng đuổi liên tục thì hệ số gia tốc càng phải tăng cao");
        assertTrue(derivSub.getSpeed() > initialSpeed * 1.35);

        // Người chơi nhảy lên bục cao (Đỉnh Chuỗi Taylor y = 580) -> cắt tầm nhìn theo chiều cao -> tốc độ Boss phụ reset ngay về ban đầu!
        Platform highestPlatform = room.getPlatforms().get(1); // y = 580
        player.setX(highestPlatform.getX() + 100.0);
        player.setY(highestPlatform.getY() - player.getHeight());
        derivSub.update(0.05, player);
        assertEquals(1.0, derivSub.getAccelerationMultiplier(), 1e-6,
                "Khi người chơi nhảy lên bục cao cắt tầm nhìn, tốc độ của Boss phụ Đạo Hàm phải reset ngay về ban đầu");
        assertTrue(derivSub.getSpeedResetCount() >= 1);

        // 2. Chiêu hỗ trợ: Vùng Tiệm Cận hút người chơi vào tâm (KHÔNG phải vùng làm chậm thường)
        player.setX(500.0);
        player.setY(room.getGroundY() - player.getHeight());
        InfiniteLoopZone zone = boss.castSupportCrowdControl(player);
        AsymptoteZone asymptote = assertInstanceOf(AsymptoteZone.class, zone);
        double distBeforePull = Math.hypot(player.getCenterX() - asymptote.getCenterX(), player.getCenterY() - asymptote.getCenterY());
        asymptote.applyEffectIfInside(player, 0.25);
        double distAfterPull = Math.hypot(player.getCenterX() - asymptote.getCenterX(), player.getCenterY() - asymptote.getCenterY());
        assertTrue(distAfterPull < distBeforePull - 20.0, "Vùng Tiệm Cận phải hút người chơi về phía tâm vùng");
        assertFalse(player.isSlowed(), "Vùng Tiệm Cận thay thế vùng làm chậm bằng lực hút vào tâm");

        // 3. Pha độ khó cao: Hạ Boss phụ -> Boss tụt máu < 50% -> dịch chuyển lên BỤC CAO NHẤT và gọi Mưa Tích Phân bị chắn bởi bục nhảy!
        derivSub.takeDamage(derivSub.getMaxHealth() + 999.0);
        assertFalse(boss.isInvulnerableUntilMinionsSpawned());

        boss.takeDamage(boss.getMaxHealth() * 0.55);
        assertInstanceOf(IntegralRainThresholdAction.class, boss.getPhaseThresholdAction());
        assertEquals(1, boss.getTeleportCount());
        assertEquals(highestPlatform.getY() - boss.getHeight(), boss.getY(), 1e-4,
                "Boss Giải Tích 1 phải dịch chuyển thẳng lên bục cao nhất trong phòng");

        // Lấy Mưa Tích Phân và kiểm chứng: đứng DƯỚI bục nhảy KHÔNG mất máu, đứng NGOÀI khoảng trống BỊ TRÚNG mưa!
        room.update(0.05);
        IntegralRainHazard rain = room.getHazards().stream()
                .filter(h -> h instanceof IntegralRainHazard)
                .map(h -> (IntegralRainHazard) h)
                .findFirst()
                .orElseThrow();

        // Qua giai đoạn telegraph để mưa bắt đầu rơi
        rain.update(1.0, room.getPlatforms(), room.getGroundY(), room.getWidth(), null);
        assertFalse(rain.isTelegraphing());

        Player shelteredUnderPlatform = new Player(highestPlatform.getX() + 120.0, room.getGroundY() - 68.0);
        double shelteredHpBefore = shelteredUnderPlatform.getHealth();
        assertTrue(IntegralRainHazard.isShelteredUnderPlatform(shelteredUnderPlatform, room.getPlatforms()),
                "Người chơi đứng dưới gầm bục nhảy phải được bục nhảy che chắn Mưa Tích Phân");
        rain.update(0.5, room.getPlatforms(), room.getGroundY(), room.getWidth(), shelteredUnderPlatform);
        assertEquals(shelteredHpBefore, shelteredUnderPlatform.getHealth(), 1e-6,
                "Nấp dưới bục nhảy hoàn toàn không nhận sát thương Mưa Tích Phân");

        Player exposedPlayer = new Player(120.0, room.getGroundY() - 68.0); // Ngoài mọi bục nhảy
        double exposedHpBefore = exposedPlayer.getHealth();
        assertFalse(IntegralRainHazard.isShelteredUnderPlatform(exposedPlayer, room.getPlatforms()));
        rain.update(0.5, room.getPlatforms(), room.getGroundY(), room.getWidth(), exposedPlayer);
        assertTrue(exposedPlayer.getHealth() < exposedHpBefore,
                "Đứng lộ thiên ngoài bục nhảy sẽ trúng sát thương Mưa Tích Phân rơi từ trên xuống");
    }

    @Test
    @DisplayName("Màn 3 (CTDL & GT): Phân thân Đệ quy tách 2 bản sao nhanh hơn, Vòng lặp Rewind >2s, 2 Con trỏ hồi máu và Lính cảm tử tự nổ")
    void testStage3DsaBossMechanics() throws IOException {
        GameSettings.setDifficulty(GameSettings.Difficulty.HARD);
        Room room = new RoomLoader().loadFromResource("/data/rooms/d9_dsa_year2.json");
        Player player = new Player(460.0, room.getGroundY() - 68.0);
        player.setGravityEnabled(true);
        player.setOnGround(true);
        room.setPlayer(player);

        DsaBoss boss = room.getEnemies().stream()
                .filter(e -> e instanceof DsaBoss).map(e -> (DsaBoss) e).findFirst().orElseThrow();
        RecursiveCloneSubBossRule recRule = assertInstanceOf(RecursiveCloneSubBossRule.class, boss.getInvulnerabilityRule());
        RecursiveSubBoss rootSub = assertInstanceOf(RecursiveSubBoss.class, recRule.getPrimaryMidtermSubBoss());
        double rootSpeed = rootSub.getBaseSpeed();
        double rootMaxHp = rootSub.getMaxHealth();

        // 1. Hạ Boss phụ gốc -> tách thành 2 bản sao nhỏ hơn, ít máu hơn nhưng chạy nhanh hơn; Boss chính VẪN BẤT TỬ!
        rootSub.takeDamage(rootSub.getMaxHealth() + 500.0);
        room.update(0.02);
        List<RecursiveSubBoss> clones = rootSub.getChildClones();
        assertEquals(2, clones.size(), "Khi hạ Boss phụ Đệ Quy, nó phải tách thành đúng 2 bản sao");
        for (RecursiveSubBoss clone : clones) {
            assertTrue(clone.getWidth() < rootSub.getWidth(), "Bản sao đệ quy phải nhỏ hơn bản gốc");
            assertTrue(clone.getMaxHealth() < rootMaxHp, "Bản sao đệ quy phải ít máu hơn bản gốc");
            assertTrue(clone.getBaseSpeed() > rootSpeed * 1.25, "Bản sao đệ quy phải chạy nhanh hơn bản gốc");
        }
        assertTrue(boss.isInvulnerableUntilMinionsSpawned(),
                "Khi còn bản sao đệ quy sống sót, Boss chính vẫn phải giữ trạng thái bất tử");

        // Hạ 1 bản sao -> vẫn còn 1 bản sao nên Boss chính VẪN bất tử
        clones.get(0).takeDamage(clones.get(0).getMaxHealth() + 200.0);
        assertTrue(boss.isInvulnerableUntilMinionsSpawned());

        // Hạ nốt bản sao cuối cùng -> Boss chính MẤT bất tử!
        clones.get(1).takeDamage(clones.get(1).getMaxHealth() + 200.0);
        assertFalse(boss.isInvulnerableUntilMinionsSpawned(),
                "Khi toàn bộ bản sao đệ quy bị tiêu diệt, Boss chính mới mất bất tử");

        // 2. Chiêu hỗ trợ: Vòng lặp vô hạn (RewindLoopZone) — đứng quá 2.0s bị giật ngược về vị trí lúc vào vùng + choáng ngắn
        double initialEntryX = player.getX(); // 460.0 (ghi nhận ngay khi vùng tạo ra bao lấy Player)
        RewindLoopZone loopZone = assertInstanceOf(RewindLoopZone.class, boss.castSupportCrowdControl(player));

        // Người chơi di chuyển sang phải nhưng vẫn chưa ra khỏi bán kính Vòng lặp (x = 460 + 100 = 560)
        player.setX(initialEntryX + 100.0);
        loopZone.applyEffectIfInside(player, 1.2); // 1.2s < 2.0s -> chưa bị giật ngược
        assertEquals(0, loopZone.getRewindTriggerCount());
        assertEquals(initialEntryX + 100.0, player.getX(), 1e-4);

        loopZone.applyEffectIfInside(player, 0.9); // tổng 2.1s >= 2.0s -> GIẬT NGƯỢC về vị trí 460.0 + choáng ngắn!
        assertEquals(1, loopZone.getRewindTriggerCount());
        assertEquals(initialEntryX, player.getX(), 1e-4, "Đứng trong Vòng lặp vô hạn quá 2s phải bị giật ngược về vị trí trước đó");
        assertTrue(player.isStunned(), "Sau khi giật ngược phải chịu hiệu ứng choáng ngắn");

        // 3. Pha độ khó cao (< 50% HP): Triệu hồi 2 thực thể Con Trỏ nối dây hồi máu liên tục cho Boss
        PointerHealLinkThresholdAction ptrAction = assertInstanceOf(PointerHealLinkThresholdAction.class, boss.getPhaseThresholdAction());
        boss.setHealth(boss.getMaxHealth() * 0.42);
        room.update(0.05);
        List<PointerNodeEnemy> pointers = ptrAction.getActivePointers();
        assertEquals(2, pointers.size(), "Pha độ khó cao Màn 3 phải triệu hồi đúng 2 thực thể Con Trỏ (*ptr)");

        double bossHpBeforeHeal = boss.getHealth();
        for (PointerNodeEnemy ptr : pointers) {
            ptr.update(1.0, player);
            assertTrue(ptr.getSpawnedProjectiles().isEmpty(), "Thực thể Con Trỏ tuyệt đối không bắn đạn");
        }
        assertTrue(boss.getHealth() > bossHpBeforeHeal + 20.0,
                "2 thực thể Con Trỏ phải nối dây hồi máu liên tục cho Boss chính");
    }

    @Test
    @DisplayName("Màn 4 (Trùm Cuối Đồ Án): Không bất tử đầu trận, Khiên Deadline mỗi 15s + phá Bug trên bục, hỗ trợ luân phiên và Pha Nước Rút <30% HP lướt liên hoàn + Sóng Xung Kích")
    void testStage4ThesisFinalBossMechanics() throws IOException {
        GameSettings.setDifficulty(GameSettings.Difficulty.HARD);
        Room room = new RoomLoader().loadFromResource("/data/rooms/c1_thesis_year4.json");
        Player player = new Player(480.0, room.getGroundY() - 68.0);
        player.setGravityEnabled(true);
        player.setOnGround(true);
        room.setPlayer(player);

        ThesisBoss boss = room.getEnemies().stream()
                .filter(e -> e instanceof ThesisBoss).map(e -> (ThesisBoss) e).findFirst().orElseThrow();
        PeriodicDeadlineShieldRule shieldRule = assertInstanceOf(PeriodicDeadlineShieldRule.class, boss.getInvulnerabilityRule());
        DeadlineHybridSupportBehavior support = assertInstanceOf(DeadlineHybridSupportBehavior.class, boss.getSupportZoneBehavior());
        SprintDashThresholdAction sprintAction = assertInstanceOf(SprintDashThresholdAction.class, boss.getPhaseThresholdAction());

        // 1. Không bất tử từ đầu -> nhận sát thương ngay đầu trận
        assertFalse(boss.isInvulnerableUntilMinionsSpawned());
        double initialMaxHp = boss.getHealth();
        boss.takeDamage(50.0);
        assertTrue(boss.getHealth() < initialMaxHp, "Boss Màn 4 phải nhận sát thương ngay từ đầu trận");

        // Đủ 15 giây -> Tự động bật Khiên Deadline và sinh các mục tiêu Bug nằm trên các bục nhảy!
        shieldRule.update(boss, player, 15.1);
        for (Enemy m : boss.consumeSpawnedMinions()) {
            room.addEnemy(m);
        }
        assertTrue(boss.isInvulnerableUntilMinionsSpawned(), "Sau 15s, Boss Màn 4 phải tự kích hoạt Khiên Deadline miễn sát thương");
        List<BugTargetEnemy> bugs = shieldRule.getActiveBugs();
        assertEquals(3, bugs.size(), "Khi bật Khiên Deadline phải xuất hiện các mục tiêu Bug trên các bục nhảy");

        // Kiểm tra Bug nằm trên độ cao của bục nhảy (cao hơn mặt đất)
        for (BugTargetEnemy bug : bugs) {
            assertTrue(bug.getY() + bug.getHeight() < room.getGroundY() - 140.0,
                    "Mục tiêu Bug phải xuất hiện trên các bục nhảy phía trên mặt đất");
            assertTrue(bug.getSpawnedProjectiles().isEmpty());
        }

        double shieldedHp = boss.getHealth();
        boss.takeDamage(200.0);
        assertEquals(shieldedHp, boss.getHealth(), 1e-6, "Khi còn Bug chưa phá, Khiên Deadline miễn 100% sát thương");

        // Người chơi nhảy lên phá hết Bug -> Khiên tắt ngay lập tức!
        for (BugTargetEnemy bug : bugs) {
            bug.takeDamage(bug.getMaxHealth() + 100.0);
        }
        assertFalse(boss.isInvulnerableUntilMinionsSpawned(), "Phá vỡ hết Bug trên bục nhảy phải tắt ngay Khiên Deadline");

        // 2. Chiêu hỗ trợ: Luân phiên ngẫu nhiên giữa vùng làm chậm và tia quét ngang tốc độ cao
        for (int i = 0; i < 6; i++) {
            boss.castSupportCrowdControl(player);
        }
        assertTrue(support.getSlowZoneCount() >= 1 && support.getHighSpeedLaserCount() >= 1,
                "Chiêu hỗ trợ Màn 4 phải luân phiên cả Vùng Làm Chậm lẫn Tia Quét Ngang Tốc Độ Cao");

        // 3. Pha độ khó cao (< 30% HP — Pha Nước Rút): KHÔNG dịch chuyển ra xa rìa màn hình, mà lướt cận chiến liên hoàn + sóng xung kích!
        boss.setX(920.0);
        boss.setHealth(boss.getMaxHealth() * 0.25); // 25% HP < 30%
        assertTrue(sprintAction.isSprintPhaseEntered());
        double expectedFarEdgeX = room.getWidth() - CourseBoss.TELEPORT_EDGE_MARGIN - boss.getWidth();
        assertNotEquals(expectedFarEdgeX, boss.getX(), 1.0,
                "Ở Pha Nước Rút (<30% HP), Trùm Cuối KHÔNG dịch chuyển ra xa nữa");

        // Mô phỏng hết chuỗi lướt cận chiến liên hoàn -> phải tung đủ các nhịp Dash và sinh Sóng Xung Kích (ShockwaveHazard)
        for (int frame = 0; frame < 120; frame++) {
            room.update(1.0 / 60.0);
        }
        assertTrue(sprintAction.getTotalDashCount() >= SprintDashThresholdAction.DASHES_PER_COMBO,
                "Pha Nước Rút phải thực hiện chuỗi lướt cận chiến liên hoàn");
        boolean spawnedShockwave = room.getHazards().stream().anyMatch(h -> h instanceof ShockwaveHazard);
        assertTrue(spawnedShockwave, "Chuỗi lướt Pha Nước Rút phải giải phóng Sóng Xung Kích mặt đất");
    }

    @Test
    @DisplayName("Ràng buộc toàn cục: 100% Lính Gác ở cả 4 màn KHÔNG BẮN ĐẠN; hoạt động đúng cơ chế cận chiến / lao / tự nổ / làm chậm / hồi máu")
    void testZeroRangedProjectilesAcrossAllFourStageGuardsAndDistinctBehaviors() {
        Player target = new Player(520.0, 730.0 - 68.0); // Đứng trên bục

        // Màn 1: Lính đi bộ cận chiến
        GuardMinionEnemy stage1Guard = new GuardMinionEnemy(480.0, 878.0);
        // Màn 2: Lính bay bổ nhào
        CalculusDiveGuardEnemy stage2DiveGuard = new CalculusDiveGuardEnemy(500.0, 250.0, 920.0);
        // Màn 3: Lính cảm tử tự nổ
        BomberGuardEnemy stage3Bomber = new BomberGuardEnemy(500.0, 730.0 - BomberGuardEnemy.DEFAULT_HEIGHT, 920.0);
        // Màn 4: Lính hào quang làm chậm + Lính hộ vệ hồi máu
        ThesisBoss injuredBoss = new ThesisBoss(800.0, 808.0);
        injuredBoss.takeDamage(200.0);
        double bossHpBeforeGuardHeal = injuredBoss.getHealth();
        SlowAuraGuardEnemy stage4SlowGuard = new SlowAuraGuardEnemy(505.0, 730.0 - SlowAuraGuardEnemy.DEFAULT_HEIGHT, injuredBoss, 0.0, 920.0);
        HealerGuardEnemy stage4HealerGuard = new HealerGuardEnemy(790.0, 876.0, injuredBoss, -60.0, 920.0);

        List<Enemy> allGuards = List.of(stage1Guard, stage2DiveGuard, stage3Bomber, stage4SlowGuard, stage4HealerGuard);

        boolean diveTriggered = false;
        double targetHpBeforeBomber = target.getHealth();

        for (int frame = 0; frame < 360; frame++) {
            double dt = 1.0 / 60.0;
            for (Enemy g : allGuards) {
                if (!g.isDead()) {
                    g.update(dt, target);
                }
                assertTrue(g.consumeSpawnedProjectiles().isEmpty(),
                        "Lính gác " + g.getClass().getSimpleName() + " TUYỆT ĐỐI KHÔNG được bắn bất kỳ viên đạn nào!");
            }
            if (stage2DiveGuard.getFlightState() == CalculusDiveGuardEnemy.FlightState.DIVING_STRIKE) {
                diveTriggered = true;
            }
        }

        assertTrue(diveTriggered, "Lính bay Màn 2 phải lao xuống bổ nhào vào người chơi trên bục cao");
        assertTrue(stage3Bomber.hasExploded() && stage3Bomber.isDead(), "Lính cảm tử Màn 3 phải tự phát nổ sau cảnh báo ngắn");
        assertTrue(target.getHealth() < targetHpBeforeBomber, "Vụ nổ của Lính cảm tử Màn 3 và đòn lao phải gây sát thương");
        assertTrue(target.isSlowed(), "Lính hào quang Màn 4 phải làm chậm người chơi khi áp sát");
        assertTrue(stage4HealerGuard.getHealPulseCount() >= 1 && injuredBoss.getHealth() > bossHpBeforeGuardHeal,
                "Lính hộ vệ Màn 4 phải đứng gần Boss và tỏa sóng hồi máu định kỳ cho Boss");
    }

    @Test
    @DisplayName("Tinh chỉnh 2 mức khó cao nhất (HARD / NIGHTMARE) & Tương tác Bục Nhảy: Giảm thời gian cảnh báo, Boss đổi chỗ với Boss phụ khi bị dồn, và né đòn quét tầng trên bằng tụt bục [S]")
    void testHighDifficultyShortenedTelegraphBossSubBossSwapAndPlatformSweepDodge() {
        // 1. Giảm thời gian cảnh báo (telegraph) ở HARD và NIGHTMARE so với NORMAL
        GameSettings.setDifficulty(GameSettings.Difficulty.NORMAL);
        LaserSweepHazard normalLaser = LaserSweepHazard.createGroundSweep(1920.0, 920.0, 1.0, 0.8, 20.0, "TEST");

        GameSettings.setDifficulty(GameSettings.Difficulty.HARD);
        LaserSweepHazard hardLaser = LaserSweepHazard.createGroundSweep(1920.0, 920.0, 1.0, 0.8, 20.0, "TEST");

        GameSettings.setDifficulty(GameSettings.Difficulty.NIGHTMARE);
        LaserSweepHazard nightmareLaser = LaserSweepHazard.createGroundSweep(1920.0, 920.0, 1.0, 0.8, 20.0, "TEST");

        assertTrue(hardLaser.getTelegraphDuration() < normalLaser.getTelegraphDuration());
        assertTrue(nightmareLaser.getTelegraphDuration() < hardLaser.getTelegraphDuration(),
                "Thời gian cảnh báo (telegraph) phải giảm dần ở HARD và ngắn nhất ở NIGHTMARE");

        // 2. Ở 2 mức khó cao nhất: Boss chính hoán đổi vị trí với Boss phụ ngay khi bị người chơi đánh dồn!
        AlgebraBoss boss = new AlgebraBoss(980.0, 508.0);
        boss.enableSpawnProtectionShield();
        MidtermSubBoss subBoss = boss.getMidtermSubBoss();
        assertNotNull(subBoss);
        subBoss.setX(320.0);

        double bossInitialCenter = boss.getCenterX();
        double subInitialCenter = subBoss.getCenterX();

        // Người chơi áp sát đánh dồn 2 đòn liên tiếp vào Boss chính ở độ khó NIGHTMARE -> Boss đổi chỗ ngay với Boss phụ!
        boss.takeDamage(56.0);
        boss.takeDamage(56.0);

        assertEquals(1, boss.getSubBossSwapCount(), "Khi bị đánh dồn ở độ khó cao, Boss chính phải đổi vị trí với Boss phụ");
        assertEquals(subInitialCenter, boss.getCenterX(), 2.0, "Boss chính chuyển sang vị trí cũ của Boss phụ");
        assertEquals(bossInitialCenter, subBoss.getCenterX(), 2.0, "Boss phụ chuyển sang thế chỗ tại vị trí cũ của Boss chính");

        // 3. Phân bổ đòn quét sát mặt đất (nhảy lên bục né) và đòn quét tầng trên (tụt bục bằng [S] để né)
        Platform tier1Platform = new Platform(300.0, 730.0, 280.0, 22.0, "Bục Tầng 1");
        List<Platform> platforms = List.of(tier1Platform);

        // 3a. Đòn quét sát đất: người chơi nhảy đứng trên bục y=730 sẽ KHÔNG trúng
        LaserSweepHazard groundSweep = LaserSweepHazard.createGroundSweep(1920.0, 920.0, 0.05, 0.5, 30.0, "QUÉT ĐẤT");
        groundSweep.update(0.10, platforms, 920.0, 1920.0, null); // kích hoạt tia

        Player jumpedPlayer = new Player(380.0, tier1Platform.getY() - 68.0);
        double jumpedHp = jumpedPlayer.getHealth();
        groundSweep.update(0.20, platforms, 920.0, 1920.0, jumpedPlayer);
        assertEquals(jumpedHp, jumpedPlayer.getHealth(), 1e-6, "Nhảy lên bục phải né hoàn toàn đòn quét sát mặt đất");

        // 3b. Đòn quét tầng trên (ngang bục y=730): người chơi nhấn [S] (dropDownFromPlatform) rơi xuống đất sẽ né được!
        Player platformPlayer = new Player(380.0, tier1Platform.getY() - 68.0);
        platformPlayer.setGravityEnabled(true);
        platformPlayer.setOnGround(true);
        LaserSweepHazard upperSweep = LaserSweepHazard.createUpperPlatformSweep(
                1920.0, platformPlayer.getCenterY(), 0.55, 0.6, 30.0, "QUÉT BỤC TRÊN");

        // Trong thời gian cảnh báo, người chơi bấm [S] để tụt khỏi bục xuống mặt đất
        platformPlayer.dropDownFromPlatform(920.0);
        for (int i = 0; i < 30; i++) {
            platformPlayer.update(1.0 / 60.0, platforms, 920.0);
            upperSweep.update(1.0 / 60.0, platforms, 920.0, 1920.0, platformPlayer);
        }
        assertEquals(platformPlayer.getMaxHealth(), platformPlayer.getHealth(), 1e-6,
                "Tụt khỏi bục bằng phím [S] trong nhịp cảnh báo phải né hoàn toàn đòn quét ở tầng trên");
    }

    @Test
    @DisplayName("Cốt truyện The Last Semester: DoubtBoss (1-vs-1 tăng tốc theo máu mất + thoại kinh điển) và PerfectionistBoss (bản sao + tự sửa chữa + laser)")
    void testLastSemesterDoubtBossPerfectionistBossAndStoryBarks() {
        GameSettings.setDifficulty(GameSettings.Difficulty.HARD);

        // 1. EnemyFactory nhận đầy đủ các alias JSON của nhánh cốt truyện mới
        DoubtBoss doubt = assertInstanceOf(DoubtBoss.class, EnemyFactory.createEnemy("DoubtBoss", 780.0, 508.0));
        assertInstanceOf(DoubtBoss.class, EnemyFactory.createEnemy("THE_DOUBT", 780.0, 508.0));
        PerfectionistBoss perf = assertInstanceOf(PerfectionistBoss.class, EnemyFactory.createEnemy("PerfectionistBoss", 820.0, 508.0));
        assertInstanceOf(PerfectionistBoss.class, EnemyFactory.createEnemy("KE_CAU_TOAN", 820.0, 508.0));

        // 2. Kiểm thử DoubtBoss: đấu 1-vs-1 (không khiên, không gọi lính), tăng tốc khi tụt máu & bật thoại đặc trưng
        Player player = new Player(300.0, 552.0);
        doubt.enableSpawnProtectionShield();
        assertFalse(doubt.isInvulnerableUntilMinionsSpawned(), "DoubtBoss đấu tay đôi trực diện, không bật khiên đầu trận");
        assertTrue(doubt.isGuardSummoningHalted(), "DoubtBoss không triệu hồi lính gác tạp nham");

        double fullHpSpeed = doubt.getSpeed();
        doubt.update(0.1, player);
        assertTrue(doubt.isBarkActive(), "DoubtBoss phải bật câu thoại mở đầu khi giáp mặt Minh Khôi");
        assertTrue(doubt.consumeSpawnedMinions().isEmpty(), "DoubtBoss tuyệt đối không gọi lính gác");

        // Tụt xuống <= 60% HP -> bật câu thoại kinh điển & tốc độ tăng rõ rệt
        doubt.takeDamage(doubt.getMaxHealth() * 0.45);
        assertTrue(doubt.getSpeed() > fullHpSpeed * 1.10, "Càng ít máu, DoubtBoss phải càng nhanh và hung hãn");
        assertNotNull(doubt.getActiveBarkText());
        assertTrue(doubt.getActiveBarkText().contains("tốt nghiệp"),
                "Khi tụt xuống <= 60% HP, DoubtBoss phải nói câu thoại đặc trưng về việc tốt nghiệp");

        assertInstanceOf(RewindLoopZone.class, doubt.castSupportCrowdControl(player));
        assertInstanceOf(SprintDashThresholdAction.class, doubt.getPhaseThresholdAction());

        // Chờ hết thời lượng bark -> tự ẩn sạch
        doubt.update(CourseBoss.DEFAULT_BARK_DURATION + 0.5, player);
        assertFalse(doubt.isBarkActive());

        // 3. Kiểm thử PerfectionistBoss: Bản sao đệ quy + Laser quét + Con trỏ hồi máu + Tự sửa chữa định kỳ
        assertInstanceOf(RecursiveCloneSubBossRule.class, perf.getInvulnerabilityRule());
        assertInstanceOf(PointerHealLinkThresholdAction.class, perf.getPhaseThresholdAction());

        perf.castSupportCrowdControl(player);
        List<CombatHazard> perfHazards = perf.consumeSpawnedHazards();
        assertEquals(1, perfHazards.size());
        assertInstanceOf(LaserSweepHazard.class, perfHazards.getFirst(), "PerfectionistBoss phải tung tia Laser quét chính xác");

        // Khi mất máu và không bị choáng -> sau 12s tự kích hoạt nhịp sửa chữa (+2.5% HP)
        perf.takeDamage(200.0);
        double hpBeforeRepair = perf.getHealth();
        perf.update(PerfectionistBoss.SELF_REPAIR_INTERVAL_SECONDS + 0.1, player);
        assertEquals(1, perf.getSelfRepairPulseCount(), "PerfectionistBoss phải tự kích hoạt nhịp sửa chữa sau 12 giây");
        assertTrue(perf.getHealth() > hpBeforeRepair, "Nhịp tự sửa chữa phải hồi lại một phần HP cho PerfectionistBoss");

        // Toàn bộ đội hộ vệ của PerfectionistBoss cũng tuân thủ 0% bắn đạn
        for (Enemy g : perf.consumeSpawnedMinions()) {
            g.update(0.2, player);
            assertTrue(g.consumeSpawnedProjectiles().isEmpty());
        }

        // 4. Xác minh thanh máu Boss gọn gàng trên khung 1280x720 (không đè lên bảng HUD Player x=18..390)
        double barW = doubt.computeBossHudBarWidth(1280.0);
        double panelLeftX = (1280.0 - barW) * 0.5 - 16.0;
        assertTrue(barW <= CourseBoss.COMPACT_HUD_MAX_WIDTH,
                "Thanh máu Boss không được rộng hơn COMPACT_HUD_MAX_WIDTH (460px)");
        assertTrue(panelLeftX >= 390.0,
                "Khung thanh máu Boss phải nằm bên phải HUD Player TV2 (x >= 390)");
    }
}
