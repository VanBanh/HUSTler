package org.example.hustler.entity.enemy;

import javafx.geometry.Rectangle2D;
import org.example.hustler.combat.InfiniteLoopZone;
import org.example.hustler.combat.Projectile;
import org.example.hustler.core.GameSettings;
import org.example.hustler.data.RoomLoader;
import org.example.hustler.entity.Player;
import org.example.hustler.entity.enemy.ai.DesperateAttackStrategy;
import org.example.hustler.entity.enemy.ai.DsaPhaseStrategy;
import org.example.hustler.entity.enemy.ai.SplitBehaviorStrategy;
import org.example.hustler.entity.enemy.ai.ZigZagDiveStrategy;
import org.example.hustler.world.Platform;
import org.example.hustler.world.Room;
import org.example.hustler.world.WorldGraph;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit Test kiểm thử toàn diện cơ chế Boss theo phong cách Bleach vs Naruto:
 * <ul>
 *   <li>Factory Pattern ({@link EnemyFactory}): Khởi tạo đúng Quái Điểm F, Trượt Môn, Boss phụ Kỳ Thi Giữa Kỳ và Boss các môn học.</li>
 *   <li>Cơ chế Boss kiểu Bleach vs Naruto:
 *     <ul>
 *       <li>Boss chính bất tử khi vào trận, triệu hồi Boss phụ yếu hơn ("Kỳ Thi Giữa Kỳ" - {@link MidtermSubBoss}) để đánh với người chơi.</li>
 *       <li>Trong lúc Boss phụ giao chiến, Boss chính đứng hỗ trợ tung đòn khống chế (khóa chân / làm chậm).</li>
 *       <li>Ngay khi Boss phụ bị đánh bại, Boss chính mất bất tử và trực tiếp lao vào tấn công.</li>
 *       <li>Các Boss có tốc độ di chuyển nhanh, có thể nhảy, ưu tiên áp sát tấn công tầm gần và chỉ tấn công tầm xa khi khoảng cách đủ lớn.</li>
 *     </ul>
 *   </li>
 *   <li>Hệ thống Cài Đặt Độ Khó ({@link GameSettings}): Tăng thời gian hồi chiêu của Boss, giảm sát thương và giảm máu của Quái.</li>
 * </ul>
 */
class EnemyAndAiStrategyTest {

    @BeforeEach
    void setUp() {
        GameSettings.resetToDefault();
    }

    @AfterEach
    void tearDown() {
        GameSettings.resetToDefault();
    }

    @Test
    @DisplayName("EnemyFactory tạo đúng instance cho Quái thường, Boss phụ Kỳ Thi Giữa Kỳ và Boss các môn học 4 năm HUST")
    void testEnemyFactoryCreatesCorrectInstances() {
        Enemy fGrade = EnemyFactory.createEnemy("DIEM_F", 100, 150);
        Enemy failedCourse = EnemyFactory.createEnemy("TRUOT_MON", 200, 250);
        Enemy midtermSubBoss = EnemyFactory.createEnemy("BOSS_GIUA_KY", 600, 400);
        Enemy algebraBoss = EnemyFactory.createEnemy("BOSS_DAI_SO", 900, 400);
        Enemy calculusBoss = EnemyFactory.createEnemy("BOSS_GIAI_TICH_1", 900, 400);
        Enemy dsaBoss = EnemyFactory.createEnemy("BOSS_DSA", 900, 400);
        Enemy osBoss = EnemyFactory.createEnemy("BOSS_HE_DIEU_HANH", 900, 400);
        Enemy thesisBoss = EnemyFactory.createEnemy("BOSS_DO_AN", 900, 400);

        assertInstanceOf(FGradeEnemy.class, fGrade);
        assertInstanceOf(ZigZagDiveStrategy.class, fGrade.getStrategy());

        assertInstanceOf(FailedCourseEnemy.class, failedCourse);
        assertInstanceOf(SplitBehaviorStrategy.class, failedCourse.getStrategy());

        assertInstanceOf(MidtermSubBoss.class, midtermSubBoss);
        assertInstanceOf(AlgebraBoss.class, algebraBoss);
        assertInstanceOf(CalculusBoss.class, calculusBoss);
        assertInstanceOf(DsaBoss.class, dsaBoss);
        assertInstanceOf(CourseBoss.class, osBoss);
        assertInstanceOf(CourseBoss.class, thesisBoss);

        assertInstanceOf(FGradeEnemy.class, EnemyFactory.createEnemy("Điểm F", 0, 0));
        assertInstanceOf(FailedCourseEnemy.class, EnemyFactory.createEnemy("Trượt Môn", 0, 0));
        assertInstanceOf(MidtermSubBoss.class, EnemyFactory.createEnemy("Kỳ Thi Giữa Kỳ", 0, 0));
        assertInstanceOf(AlgebraBoss.class, EnemyFactory.createEnemy("Đại Số", 0, 0));
        assertInstanceOf(CalculusBoss.class, EnemyFactory.createEnemy("Giải Tích 1", 0, 0));
        assertInstanceOf(DsaBoss.class, EnemyFactory.createEnemy("Cấu Trúc Dữ Liệu & Giải Thuật", 0, 0));

        assertThrows(IllegalArgumentException.class, () -> EnemyFactory.createEnemy("UNKNOWN_MONSTER", 0, 0));
    }

    @Test
    @DisplayName("FailedCourseEnemy (Trượt Môn) tự động phân thân thành 2 quái nhỏ khi máu <= 50% và không phân thân tiếp")
    void testFailedCourseEnemySplitAtHalfHealth() {
        FailedCourseEnemy enemy = new FailedCourseEnemy(300, 300, 100.0, 20.0, 110.0, 1.0, true);

        enemy.takeDamage(40.0);
        assertEquals(60.0, enemy.getHealth(), 1e-6);
        assertFalse(enemy.hasSplit());
        assertTrue(enemy.getSpawnedMinions().isEmpty());

        enemy.takeDamage(10.0);
        assertEquals(50.0, enemy.getHealth(), 1e-6);
        assertTrue(enemy.hasSplit());

        List<Enemy> minions = enemy.consumeSpawnedMinions();
        assertEquals(2, minions.size(), "Phải sinh ra đúng 2 bản thể nhỏ khi phân thân");

        for (Enemy minion : minions) {
            assertInstanceOf(FailedCourseEnemy.class, minion);
            FailedCourseEnemy mini = (FailedCourseEnemy) minion;
            assertEquals(50.0, mini.getMaxHealth(), 1e-6);
            assertEquals(10.0, mini.getDamage(), 1e-6);
            assertFalse(mini.canSplit());

            mini.takeDamage(30.0);
            assertTrue(mini.getSpawnedMinions().isEmpty(), "Bản thể nhỏ không được phép phân thân tiếp");
        }
    }

    @Test
    @DisplayName("Boss môn học có tốc độ di chuyển nhanh, chuyển đổi 3 Phase và chỉ bắn tầm xa khi khoảng cách đủ lớn")
    void testCourseBossFastSpeedPhaseTransitionsAndRangedDistanceCheck() {
        DsaBoss boss = new DsaBoss(1200, 400, 1000.0, 25.0, 295.0);
        Player farPlayer = new Player(400, 450); // Khoảng cách ~800px (>= 380px)

        assertTrue(boss.getSpeed() >= CourseBoss.FAST_BOSS_MIN_SPEED,
                "Tốc độ di chuyển của Boss phải nhanh theo phong cách Bleach vs Naruto");

        assertEquals(1, boss.getCurrentPhase());
        assertInstanceOf(DsaPhaseStrategy.class, boss.getStrategy());

        boss.takeDamage(500.0);
        assertEquals(2, boss.getCurrentPhase());
        assertInstanceOf(DsaPhaseStrategy.class, boss.getStrategy());
        assertEquals(2, ((DsaPhaseStrategy) boss.getStrategy()).getPhase());

        boss.takeDamage(250.0);
        assertEquals(3, boss.getCurrentPhase());
        assertInstanceOf(DesperateAttackStrategy.class, boss.getStrategy());

        boss.update(0.7, farPlayer);
        List<Projectile> radialBullets = boss.consumeSpawnedProjectiles();
        assertEquals(6, radialBullets.size(), "Khi khoảng cách đủ lớn, DesperateAttackStrategy bắn 6 tia tỏa tròn");
    }

    @Test
    @DisplayName("Cơ chế Bleach vs Naruto: Boss chính bất tử đầu trận, triệu hồi Boss phụ Kỳ Thi Giữa Kỳ & tung đòn khống chế, trực tiếp tấn công khi Boss phụ bị đánh bại")
    void testBleachVsNarutoSubBossSummonSupportControlAndDirectEngagement() throws IOException {
        RoomLoader loader = new RoomLoader();
        Room d3Room = loader.loadFromResource("/data/rooms/d3_algebra_year1.json");
        Player player = new Player(400, d3Room.getGroundY() - 68);
        d3Room.setPlayer(player);

        // Khi vào trận: Phòng có Boss chính và Boss phụ "Kỳ Thi Giữa Kỳ" vừa được triệu hồi
        CourseBoss mainBoss = d3Room.getEnemies().stream()
                .filter(e -> e instanceof CourseBoss)
                .map(e -> (CourseBoss) e)
                .findFirst()
                .orElseThrow();
        MidtermSubBoss subBoss = mainBoss.getMidtermSubBoss();

        assertNotNull(subBoss, "Boss chính phải triệu hồi Boss phụ Kỳ Thi Giữa Kỳ khi vào trận");
        assertTrue(d3Room.getEnemies().contains(subBoss), "Boss phụ Kỳ Thi Giữa Kỳ phải có mặt trong màn chơi");
        assertTrue(subBoss.getMaxHealth() < mainBoss.getMaxHealth(), "Boss phụ phải yếu hơn Boss chính (ít máu hơn)");
        assertTrue(subBoss.getDamage() < mainBoss.getDamage(), "Boss phụ phải yếu hơn Boss chính (sát thương thấp hơn)");

        // 1. Boss chính bất tử khi Boss phụ còn sống
        assertTrue(mainBoss.isInvulnerableUntilMinionsSpawned(), "Boss chính phải bất tử khi Boss phụ Kỳ Thi Giữa Kỳ còn sống");
        double fullBossHp = mainBoss.getMaxHealth();
        mainBoss.takeDamage(300.0);
        assertEquals(fullBossHp, mainBoss.getHealth(), 1e-6, "Boss chính không mất máu khi Boss phụ chưa bị đánh bại");

        // 2. Trong lúc Boss phụ đang chiến đấu, Boss chính đứng hỗ trợ tung đòn khống chế lên người chơi
        d3Room.update(3.3);
        assertFalse(d3Room.getLoopZones().isEmpty(), "Boss chính phải tung đòn khống chế hỗ trợ trong khi Boss phụ giao chiến");
        assertTrue(player.isRooted() || player.isSlowed(), "Người chơi bị dính hiệu ứng khống chế từ đòn hỗ trợ của Boss chính");

        // 3. Đánh bại Boss phụ "Kỳ Thi Giữa Kỳ"
        subBoss.takeDamage(subBoss.getMaxHealth() + 100.0);
        assertTrue(subBoss.isDead(), "Boss phụ Kỳ Thi Giữa Kỳ đã bị đánh bại");
        assertTrue(mainBoss.isMidtermSubBossDefeated());
        assertFalse(mainBoss.isInvulnerableUntilMinionsSpawned(), "Khi Boss phụ bị đánh bại, Boss chính lập tức hết bất tử");

        // 4. Boss chính trực tiếp lao vào tấn công với tốc độ cao và có thể nhận sát thương
        double bossXBefore = mainBoss.getX();
        mainBoss.update(0.25, player);
        assertNotEquals(bossXBefore, mainBoss.getX(), "Boss chính phải trực tiếp di chuyển lao vào tấn công người chơi");

        mainBoss.takeDamage(150.0);
        assertEquals(fullBossHp - 150.0, mainBoss.getHealth(), 1e-6, "Sau khi Boss phụ bị hạ, Boss chính nhận sát thương bình thường");
    }

    @Test
    @DisplayName("Các Boss có thể nhảy, ưu tiên di chuyển tấn công tầm gần và CHỈ tấn công tầm xa khi khoảng cách đủ lớn")
    void testBossJumpFastMeleePriorityAndRangedOnlyAtLongDistance() {
        DsaBoss boss = new DsaBoss(500, 808);
        MidtermSubBoss subBoss = new MidtermSubBoss(450, 838);

        // 1. Kiểm tra khả năng nhảy của Boss chính và Boss phụ
        assertTrue(boss.jump(), "Boss chính đứng trên mặt đất phải nhảy được");
        assertTrue(boss.getVy() < 0, "Khi Boss chính nhảy, vận tốc vy phải hướng lên trên (< 0)");

        assertTrue(subBoss.jump(), "Boss phụ Kỳ Thi Giữa Kỳ phải nhảy được");
        assertTrue(subBoss.getVy() < 0, "Khi Boss phụ nhảy, vận tốc vy phải hướng lên trên (< 0)");

        // 2. Khi khoảng cách gần / trung bình (< 380px): Ưu tiên di chuyển áp sát đánh tầm gần, KHÔNG bắn tầm xa
        Player midRangePlayer = new Player(720, 840); // Khoảng cách ~220px (< 380px)
        boss.update(3.0, midRangePlayer);
        assertTrue(boss.consumeSpawnedProjectiles().isEmpty(),
                "Khi khoảng cách chưa đủ lớn (< 380px), Boss ưu tiên áp sát cận chiến và KHÔNG bắn đạn tầm xa");

        // Khi đã áp sát trong tầm cận chiến (<= 145px), Boss tung đòn cận chiến gây sát thương
        Player closePlayer = new Player(boss.getX() + 50, 840);
        double initialHp = closePlayer.getHealth();
        boss.update(1.0, closePlayer);
        assertTrue(closePlayer.getHealth() < initialHp, "Boss phải đánh tầm gần gây sát thương khi áp sát người chơi");
        assertTrue(boss.isMeleeSmashing(), "Boss phải kích hoạt hoạt ảnh chém/đập tầm gần");

        // 3. Chỉ khi khoảng cách ĐỦ LỚN (>= 380px): Boss mới tung đòn tấn công tầm xa
        Player farPlayer = new Player(boss.getX() + 650, 840); // Khoảng cách ~650px (>= 380px)
        boss.update(2.6, farPlayer);
        List<Projectile> rangedProjectiles = boss.consumeSpawnedProjectiles();
        assertFalse(rangedProjectiles.isEmpty(),
                "Khi khoảng cách tới người chơi đủ lớn (>= 380px), Boss phải tung chiêu bắn đạn tầm xa");
    }

    @Test
    @DisplayName("Cài đặt độ khó (GameSettings) tăng thời gian hồi chiêu của Boss, giảm sát thương và giảm máu của Quái")
    void testGameDifficultySettingsScaleCooldownDamageAndHealth() {
        DsaBoss boss = new DsaBoss(800, 808, 1000.0, 20.0, 295.0);
        FGradeEnemy fEnemy = new FGradeEnemy(400, 260, 100.0, 18.0, 165.0);
        DsaPhaseStrategy phaseStrategy = (DsaPhaseStrategy) boss.getStrategy();

        double normalBinaryCooldown = phaseStrategy.getBinaryTreeInterval();
        double normalLoopCooldown = phaseStrategy.getInfiniteLoopInterval();

        GameSettings.setDifficulty(GameSettings.Difficulty.EASY);
        boss.applyDifficultySettings();
        fEnemy.applyDifficultySettings();

        assertTrue(phaseStrategy.getBinaryTreeInterval() > normalBinaryCooldown);
        assertTrue(phaseStrategy.getInfiniteLoopInterval() > normalLoopCooldown);
        assertEquals(normalBinaryCooldown * 1.75, phaseStrategy.getBinaryTreeInterval(), 1e-6);

        assertEquals(600.0, boss.getMaxHealth(), 1e-6);
        assertEquals(11.0, boss.getDamage(), 1e-6);

        assertEquals(60.0, fEnemy.getMaxHealth(), 1e-6);
        assertEquals(18.0 * 0.55, fEnemy.getDamage(), 1e-6);
    }

    @Test
    @DisplayName("ZigZagDiveStrategy thực hiện đầy đủ chu trình: Bay Zig-Zag -> Khóa mục tiêu & Bổ nhào -> Bay vọt lên")
    void testZigZagDiveStrategyLifecycle() {
        FGradeEnemy fEnemy = new FGradeEnemy(400, 120);
        ZigZagDiveStrategy strategy = (ZigZagDiveStrategy) fEnemy.getStrategy();

        Player farPlayer = new Player(1600, 900);
        fEnemy.update(0.1, farPlayer);
        assertEquals(ZigZagDiveStrategy.State.PATROL_ZIGZAG, strategy.getState());

        Player nearPlayer = new Player(420, 260);
        fEnemy.update(0.1, nearPlayer);
        assertEquals(ZigZagDiveStrategy.State.LOCK_AND_DIVE, strategy.getState());

        for (int i = 0; i < 20 && strategy.getState() == ZigZagDiveStrategy.State.LOCK_AND_DIVE; i++) {
            fEnemy.update(0.05, nearPlayer);
        }
        assertEquals(ZigZagDiveStrategy.State.ASCEND_RECOVERY, strategy.getState());
    }

    @Test
    @DisplayName("Player nhảy lên bục địa hình (Platform), tung đòn đánh cận chiến và chuyển Map qua WorldGraph")
    void testPlayerPlatformJumpMeleeAndWorldTransition() throws IOException {
        RoomLoader loader = new RoomLoader();
        WorldGraph graph = WorldGraph.loadDefaultHustCampus(loader);
        Player player = new Player(350, Room.DEFAULT_GROUND_Y - 68);
        player.setGravityEnabled(true);
        player.setOnGround(true);

        graph.setCurrentRoom("parabol_gate_year1", player);
        Room parabolRoom = graph.getCurrentRoom();
        assertFalse(parabolRoom.getPlatforms().isEmpty());

        assertTrue(player.jump());
        assertTrue(player.getVy() < 0);

        Platform firstPlatform = parabolRoom.getPlatforms().get(0);
        player.setX(firstPlatform.getX() + 20);
        player.setY(firstPlatform.getY() - player.getHeight() - 4);
        player.setVy(120.0);
        player.update(0.05, parabolRoom.getPlatforms(), parabolRoom.getGroundY());
        assertTrue(player.isOnGround());
        assertEquals(firstPlatform.getY() - player.getHeight(), player.getY(), 1e-4);

        Rectangle2D slashBox = player.triggerAttackAnimation();
        assertTrue(player.isAttacking());
        assertNotNull(slashBox);

        for (Enemy e : parabolRoom.getEnemies()) {
            e.takeDamage(9999.0);
        }
        player.setX(1885);
        player.setY(parabolRoom.getGroundY() - player.getHeight());
        assertTrue(graph.checkAndTransition(player));
        assertEquals("d3_algebra_year1", graph.getCurrentRoom().getId());
    }
}
