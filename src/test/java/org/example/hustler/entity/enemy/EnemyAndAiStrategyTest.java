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
 * Unit Test kiểm thử toàn diện:
 * <ul>
 *   <li>Factory Pattern ({@link EnemyFactory}): Khởi tạo đúng Quái Điểm F, Trượt Môn, Deadline và Boss các môn học.</li>
 *   <li>Strategy Pattern ({@link ZigZagDiveStrategy}, {@link SplitBehaviorStrategy}, {@link DsaPhaseStrategy},
 *       {@link DesperateAttackStrategy}).</li>
 *   <li>Logic phân thân ở {@code <= 50%} máu của Quái "Trượt Môn" ({@link FailedCourseEnemy}).</li>
 *   <li>Logic Boss môn học: Khiên Bất Tử cho đến khi tạo trên 5 quái nhỏ, kết hợp đánh gần & tầm xa, chuyển 3 Phase.</li>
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
    @DisplayName("EnemyFactory tạo đúng instance cho Quái thường và Boss các môn học 4 năm HUST")
    void testEnemyFactoryCreatesCorrectInstances() {
        Enemy fGrade = EnemyFactory.createEnemy("DIEM_F", 100, 150);
        Enemy failedCourse = EnemyFactory.createEnemy("TRUOT_MON", 200, 250);
        Enemy algebraBoss = EnemyFactory.createEnemy("BOSS_DAI_SO", 900, 400);
        Enemy calculusBoss = EnemyFactory.createEnemy("BOSS_GIAI_TICH_1", 900, 400);
        Enemy dsaBoss = EnemyFactory.createEnemy("BOSS_DSA", 900, 400);
        Enemy osBoss = EnemyFactory.createEnemy("BOSS_HE_DIEU_HANH", 900, 400);
        Enemy thesisBoss = EnemyFactory.createEnemy("BOSS_DO_AN", 900, 400);

        assertInstanceOf(FGradeEnemy.class, fGrade);
        assertInstanceOf(ZigZagDiveStrategy.class, fGrade.getStrategy());

        assertInstanceOf(FailedCourseEnemy.class, failedCourse);
        assertInstanceOf(SplitBehaviorStrategy.class, failedCourse.getStrategy());

        assertInstanceOf(AlgebraBoss.class, algebraBoss);
        assertInstanceOf(CalculusBoss.class, calculusBoss);
        assertInstanceOf(DsaBoss.class, dsaBoss);
        assertInstanceOf(CourseBoss.class, osBoss);
        assertInstanceOf(CourseBoss.class, thesisBoss);

        assertInstanceOf(FGradeEnemy.class, EnemyFactory.createEnemy("Điểm F", 0, 0));
        assertInstanceOf(FailedCourseEnemy.class, EnemyFactory.createEnemy("Trượt Môn", 0, 0));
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
    @DisplayName("Boss môn học chuyển đổi 3 Phase, tự động sang DesperateAttackStrategy khi máu < 30% và bắn ít tia")
    void testCourseBossPhaseTransitionsAndDesperateStrategy() {
        DsaBoss boss = new DsaBoss(900, 400, 1000.0, 25.0, 52.0);
        Player player = new Player(600, 450);

        assertTrue(boss.getSpeed() <= 60.0, "Tốc độ di chuyển của Boss phải chậm lại");

        assertEquals(1, boss.getCurrentPhase());
        assertInstanceOf(DsaPhaseStrategy.class, boss.getStrategy());

        boss.takeDamage(500.0);
        assertEquals(2, boss.getCurrentPhase());
        assertInstanceOf(DsaPhaseStrategy.class, boss.getStrategy());
        assertEquals(2, ((DsaPhaseStrategy) boss.getStrategy()).getPhase());

        boss.takeDamage(250.0);
        assertEquals(3, boss.getCurrentPhase());
        assertInstanceOf(DesperateAttackStrategy.class, boss.getStrategy());

        boss.update(0.7, player);
        List<Projectile> radialBullets = boss.consumeSpawnedProjectiles();
        assertEquals(6, radialBullets.size(), "DesperateAttackStrategy bắn 6 tia tỏa tròn mỗi đợt để ít tia hơn");
    }

    @Test
    @DisplayName("Boss đầu màn chơi không thể mất máu cho đến khi tự tạo ra trên 5 quái nhỏ (>= 6 quái)")
    void testBossInvulnerableUntilMoreThanFiveMinionsSpawned() throws IOException {
        RoomLoader loader = new RoomLoader();
        Room d3Room = loader.loadFromResource("/data/rooms/d3_algebra_year1.json");
        Player player = new Player(400, d3Room.getGroundY() - 68);
        d3Room.setPlayer(player);

        assertEquals(1, d3Room.getEnemies().size());
        CourseBoss boss = (CourseBoss) d3Room.getEnemies().get(0);
        assertTrue(boss.isInvulnerableUntilMinionsSpawned(), "Khi mới vào màn chơi Boss phải bật Khiên Bất Tử");

        double fullHp = boss.getMaxHealth();
        boss.takeDamage(200.0);
        assertEquals(fullHp, boss.getHealth(), 1e-6, "Boss không thể mất máu khi chưa tạo trên 5 quái nhỏ");

        for (int i = 0; i < 5; i++) {
            boss.summonOneMinion();
        }
        assertEquals(5, boss.getSummonedMinionCount());
        assertTrue(boss.isInvulnerableUntilMinionsSpawned(), "Mới tạo 5 quái nhỏ thì khiên vẫn chưa vỡ");
        boss.takeDamage(200.0);
        assertEquals(fullHp, boss.getHealth(), 1e-6);

        boss.summonOneMinion();
        assertEquals(6, boss.getSummonedMinionCount());
        assertFalse(boss.isInvulnerableUntilMinionsSpawned(), "Tạo trên 5 quái (6 quái) thì Boss phải mở khóa nhận sát thương");

        boss.takeDamage(150.0);
        assertEquals(fullHp - 150.0, boss.getHealth(), 1e-6, "Sau khi tạo trên 5 quái, Boss phải mất máu khi bị tấn công");
    }

    @Test
    @DisplayName("Cài đặt độ khó (GameSettings) tăng thời gian hồi chiêu của Boss, giảm sát thương và giảm máu của Quái")
    void testGameDifficultySettingsScaleCooldownDamageAndHealth() {
        DsaBoss boss = new DsaBoss(800, 808, 1000.0, 20.0, 50.0);
        FGradeEnemy fEnemy = new FGradeEnemy(400, 260, 100.0, 18.0, 165.0);
        DsaPhaseStrategy phaseStrategy = (DsaPhaseStrategy) boss.getStrategy();

        double normalBinaryCooldown = phaseStrategy.getBinaryTreeInterval();
        double normalLoopCooldown = phaseStrategy.getInfiniteLoopInterval();

        // Chuyển sang chế độ Dễ (EASY: hồi chiêu Boss x1.75, sát thương x0.55, máu x0.60)
        GameSettings.setDifficulty(GameSettings.Difficulty.EASY);
        boss.applyDifficultySettings();
        fEnemy.applyDifficultySettings();

        assertTrue(phaseStrategy.getBinaryTreeInterval() > normalBinaryCooldown,
                "Ở chế độ Dễ, thời gian hồi chiêu Cây nhị phân của Boss phải tăng lên");
        assertTrue(phaseStrategy.getInfiniteLoopInterval() > normalLoopCooldown,
                "Ở chế độ Dễ, thời gian hồi chiêu Vòng lặp vô tận của Boss phải tăng lên");
        assertEquals(normalBinaryCooldown * 1.75, phaseStrategy.getBinaryTreeInterval(), 1e-6);

        assertEquals(600.0, boss.getMaxHealth(), 1e-6, "Máu tối đa của Boss phải giảm xuống 60%");
        assertEquals(11.0, boss.getDamage(), 1e-6, "Sát thương của Boss phải giảm xuống 55%");

        assertEquals(60.0, fEnemy.getMaxHealth(), 1e-6, "Máu của Quái Điểm F phải giảm xuống 60%");
        assertEquals(18.0 * 0.55, fEnemy.getDamage(), 1e-6, "Sát thương của Quái Điểm F phải giảm xuống 55%");
    }

    @Test
    @DisplayName("Boss kết hợp cả đánh tầm gần (Melee Smash) và tấn công tầm xa (Cây nhị phân & Vòng lặp vô tận)")
    void testBossMeleeAndRangedSkills() {
        DsaBoss boss = new DsaBoss(500, 808);
        Player nearPlayer = new Player(560, 840);
        DsaPhaseStrategy phaseStrategy = (DsaPhaseStrategy) boss.getStrategy();

        double initialPlayerHp = nearPlayer.getHealth();
        boss.update(0.1, nearPlayer);
        assertTrue(nearPlayer.getHealth() < initialPlayerHp, "Boss phải đánh tầm gần gây sát thương khi Player đứng gần");
        assertTrue(boss.isMeleeSmashing(), "Boss phải kích hoạt hoạt ảnh đập quyền trượng tầm gần");

        List<Projectile> initialBranches = phaseStrategy.castBinaryTreeBranching(boss, nearPlayer);
        assertEquals(1, initialBranches.size(), "Mỗi lần bắn Cây nhị phân chỉ phóng 1 tia gốc để tránh quá nhiều tia");
        Projectile rootBullet = initialBranches.get(0);
        rootBullet.update(0.40);
        List<Projectile> childNodes = rootBullet.consumeChildProjectiles();
        assertEquals(2, childNodes.size(), "Tia gốc tách thành đúng 2 nhánh con trái/phải");

        InfiniteLoopZone zone = phaseStrategy.castInfiniteLoop(boss, nearPlayer);
        assertNotNull(zone);
        assertTrue(nearPlayer.isRooted(), "Player trong vùng lặp phải bị khóa chân");
        assertTrue(nearPlayer.isSlowed(), "Player trong vùng lặp phải bị làm chậm");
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
        assertFalse(parabolRoom.getPlatforms().isEmpty(), "Map phải có các bục địa hình (Platform) để nhảy lên");

        assertTrue(player.jump(), "Player đứng trên mặt đất phải nhảy được");
        assertTrue(player.getVy() < 0, "Khi nhảy vận tốc vy phải hướng lên trên (< 0)");

        Platform firstPlatform = parabolRoom.getPlatforms().get(0);
        player.setX(firstPlatform.getX() + 20);
        player.setY(firstPlatform.getY() - player.getHeight() - 4);
        player.setVy(120.0);
        player.update(0.05, parabolRoom.getPlatforms(), parabolRoom.getGroundY());
        assertTrue(player.isOnGround(), "Player rơi xuống mặt trên của Platform phải đứng được trên Platform");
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
