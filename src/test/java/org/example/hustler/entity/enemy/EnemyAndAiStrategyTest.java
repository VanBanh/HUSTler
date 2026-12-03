package org.example.hustler.entity.enemy;

import javafx.geometry.Rectangle2D;
import org.example.hustler.combat.InfiniteLoopZone;
import org.example.hustler.combat.Projectile;
import org.example.hustler.core.GameLoop;
import org.example.hustler.core.GameSettings;
import org.example.hustler.data.RoomLoader;
import org.example.hustler.entity.Npc;
import org.example.hustler.entity.Player;
import org.example.hustler.entity.enemy.ai.DesperateAttackStrategy;
import org.example.hustler.entity.enemy.ai.DsaPhaseStrategy;
import org.example.hustler.entity.enemy.ai.GuardPatrolStrategy;
import org.example.hustler.entity.enemy.ai.SplitBehaviorStrategy;
import org.example.hustler.entity.enemy.ai.ZigZagDiveStrategy;
import org.example.hustler.world.EdgeDirection;
import org.example.hustler.world.Platform;
import org.example.hustler.world.Room;
import org.example.hustler.world.WorldGraph;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit Test kiểm thử toàn diện cơ chế Boss, Lính Gác và AI trên nhánh {@code feature/enemy-ai-bosses2}:
 * <ul>
 *   <li>Màn khởi đầu ({@code parabol_gate_year1}): Quái trên mặt đất là Lính Gác ({@link GuardMinionEnemy}) có trọng lực và nhảy vừa phải.</li>
 *   <li>Chiêu triệu hồi đội Lính Gác kích hoạt ngay khi Boss vào trận, giới hạn chặt số lượng đang sống
 *       (Boss phụ tối đa 3 con, Boss chính tối đa 5 con, không triệu hồi vô hạn, chỉ bù quân bị thiếu sau 18s hồi chiêu,
 *       và tuyệt đối không nhân bản Lính Gác khi đạn của người chơi đang bay trong phòng).</li>
 *   <li>Lính Gác có tốc độ chạy và tốc độ nhảy vừa phải, không nhảy liên hồi trên mặt đất bằng phẳng, không bị giật theo Boss.</li>
 *   <li>Quái và Boss chỉ nhảy lên các bục thấp gần nó ({@code y = 730..740}), tuyệt đối không nhảy trực tiếp từ mặt đất lên bục cao nhất ({@code y <= 600}).</li>
 *   <li>Đã xóa bỏ cơ chế triệu hồi quái nhỏ riêng của độ khó Ác Mộng cũ.</li>
 *   <li>Ải Năm 3 &amp; Năm 4 ở độ khó Khó (1 lần khi &lt; 50% HP) và Ác Mộng (2 lần mỗi mốc mất 1/3 HP): Boss chính dịch chuyển ra xa
 *       người chơi nhất có thể (cách rìa màn hình 1 khoảng), ngừng gọi Lính Gác khi máu &lt; 50%, và tung đòn đánh xa diện rộng (không gây choáng).</li>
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
    @DisplayName("EnemyFactory tạo đúng instance cho Quái thường, Lính Gác, Boss phụ và Boss các môn học với tốc độ đã giảm cân bằng")
    void testEnemyFactoryCreatesCorrectInstances() {
        Enemy fGrade = EnemyFactory.createEnemy("DIEM_F", 100, 150);
        Enemy failedCourse = EnemyFactory.createEnemy("TRUOT_MON", 200, 250);
        Enemy guardMinion = EnemyFactory.createEnemy("LINH_GAC", 300, 350);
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

        assertInstanceOf(GuardMinionEnemy.class, guardMinion);
        assertInstanceOf(GuardPatrolStrategy.class, guardMinion.getStrategy());

        assertInstanceOf(MidtermSubBoss.class, midtermSubBoss);
        assertInstanceOf(AlgebraBoss.class, algebraBoss);
        assertInstanceOf(CalculusBoss.class, calculusBoss);
        assertInstanceOf(DsaBoss.class, dsaBoss);
        assertInstanceOf(CourseBoss.class, osBoss);
        assertInstanceOf(CourseBoss.class, thesisBoss);

        // Kiểm tra tốc độ di chuyển của Lính Gác nhỏ hơn rõ rệt so với Boss (tránh chạy quá nhanh)
        assertTrue(guardMinion.getSpeed() <= 90.0 && guardMinion.getSpeed() < CourseBoss.FAST_BOSS_MIN_SPEED,
                "Tốc độ di chuyển của Lính Gác phải vừa phải và nhỏ hơn tốc độ Boss");

        // Kiểm tra tốc độ di chuyển của Boss đã được giảm xuống mức cân bằng (135 - 180 px/s)
        assertTrue(algebraBoss.getMaxHealth() >= 650.0);
        assertTrue(dsaBoss.getMaxHealth() >= 900.0);
        assertTrue(algebraBoss.getSpeed() >= CourseBoss.FAST_BOSS_MIN_SPEED && algebraBoss.getSpeed() <= 180.0);
        assertTrue(dsaBoss.getSpeed() >= CourseBoss.FAST_BOSS_MIN_SPEED && dsaBoss.getSpeed() <= 180.0);
        assertTrue(midtermSubBoss.getSpeed() >= CourseBoss.FAST_BOSS_MIN_SPEED && midtermSubBoss.getSpeed() <= 180.0);

        assertThrows(IllegalArgumentException.class, () -> EnemyFactory.createEnemy("UNKNOWN_MONSTER", 0, 0));
    }

    @Test
    @DisplayName("Màn khởi đầu (parabol_gate_year1): Quái trên mặt đất là Lính Gác có đầy đủ trọng lực, đáp bục và nhảy vừa phải")
    void testStartingStageGroundEnemiesAreGuardsWithGravityAndJump() throws IOException {
        RoomLoader loader = new RoomLoader();
        Room startRoom = loader.loadFromResource("/data/rooms/parabol_gate_year1.json");

        List<GuardMinionEnemy> groundGuards = startRoom.getEnemies().stream()
                .filter(e -> e instanceof GuardMinionEnemy)
                .map(e -> (GuardMinionEnemy) e)
                .toList();
        long flyingFGrades = startRoom.getEnemies().stream()
                .filter(e -> e instanceof FGradeEnemy)
                .count();

        assertEquals(2, groundGuards.size(), "Các quái trên mặt đất ở màn khởi đầu phải là Lính Gác (GuardMinionEnemy)");
        assertEquals(1, flyingFGrades, "Quái bay Điểm F ở màn khởi đầu được giữ nguyên");

        GuardMinionEnemy firstGuard = groundGuards.getFirst();
        assertTrue(firstGuard.isOnGround());
        assertTrue(firstGuard.jump(), "Lính Gác đứng trên mặt đất phải nhảy được");
        assertTrue(firstGuard.getVy() < 0 && Math.abs(firstGuard.getVy()) <= 650.0,
                "Vận tốc nhảy của Lính Gác phải vừa phải (không vọt quá nhanh)");
        assertFalse(firstGuard.isOnGround());

        // Thả 1 Lính Gác lơ lửng trên cao phía trên bục -> Trọng lực kéo Lính Gác rơi xuống đáp chuẩn lên bục địa hình
        Platform firstPlatform = startRoom.getPlatforms().getFirst();
        GuardMinionEnemy airGuard = new GuardMinionEnemy(firstPlatform.getX() + 40, firstPlatform.getY() - 120);
        startRoom.addEnemy(airGuard);
        assertFalse(airGuard.isOnGround());

        for (int i = 0; i < 60; i++) {
            startRoom.update(1.0 / 60.0);
        }
        assertTrue(airGuard.isOnGround(), "Trọng lực phải kéo Lính Gác rơi xuống đáp vững lên bục/mặt đất");
        assertEquals(firstPlatform.getY() - airGuard.getHeight(), airGuard.getY(), 1.0,
                "Lính Gác rơi từ trên cao xuống phải đáp chính xác lên bục địa hình");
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
    @DisplayName("Boss môn học chuyển đổi 3 Phase, đánh xa theo chu kỳ 3.0s ở khoảng cách ~1/5 màn hình và đánh thường Phase 3 không gây choáng")
    void testCourseBossFastSpeedPhaseTransitionsAndPeriodicRangedCheck() {
        DsaBoss boss = new DsaBoss(1200, 400, 1000.0, 25.0, 160.0);
        Player rangedPlayer = new Player(200, 450);

        assertTrue(boss.getSpeed() >= CourseBoss.FAST_BOSS_MIN_SPEED);

        assertEquals(1, boss.getCurrentPhase());
        assertInstanceOf(DsaPhaseStrategy.class, boss.getStrategy());
        assertEquals(3.0, ((DsaPhaseStrategy) boss.getStrategy()).getBinaryTreeInterval(), 1e-6);

        boss.takeDamage(500.0);
        assertEquals(2, boss.getCurrentPhase());
        assertInstanceOf(DsaPhaseStrategy.class, boss.getStrategy());
        assertEquals(2, ((DsaPhaseStrategy) boss.getStrategy()).getPhase());
        assertEquals(3.0, ((DsaPhaseStrategy) boss.getStrategy()).getBinaryTreeInterval(), 1e-6);

        boss.takeDamage(250.0);
        assertEquals(3, boss.getCurrentPhase());
        assertInstanceOf(DesperateAttackStrategy.class, boss.getStrategy());
        assertEquals(3.0, ((DesperateAttackStrategy) boss.getStrategy()).getFireInterval(), 1e-6);

        // Bắn theo chu kỳ (3.0s): trước 3.0s chưa bắn, đủ 3.0s (khi khoảng cách vẫn >= 280px) bắn đúng 1 chu kỳ 6 viên gây choáng
        boss.update(2.5, rangedPlayer);
        assertTrue(boss.consumeSpawnedProjectiles().isEmpty(),
                "Chưa đủ 3.0 giây giãn cách đánh xa thì DesperateAttackStrategy chưa bắn");

        boss.update(0.6, rangedPlayer);
        List<Projectile> radialBullets = boss.consumeSpawnedProjectiles();
        assertEquals(6, radialBullets.size(), "Khi đủ 3.0s và khoảng cách >= ~1/5 màn hình (280px), DesperateAttackStrategy bắn đúng 1 chu kỳ 6 tia");
        assertTrue(radialBullets.getFirst().getStunDuration() > 0, "Đạn đánh xa của Boss Phase 3 phải gây choáng khi trúng");

        // Đánh thường cận chiến ở Phase 3 chỉ gây sát thương, KHÔNG gây choáng lên người chơi
        Player meleeTarget = new Player(boss.getX() + 50, 450);
        double hpBefore = meleeTarget.getHealth();
        boss.update(0.2, meleeTarget);
        assertTrue(meleeTarget.getHealth() < hpBefore, "Đòn cận chiến Phase 3 phải gây sát thương");
        assertFalse(meleeTarget.isStunned(), "Đòn đánh thường cận chiến của Boss KHÔNG được gây choáng lên người chơi");
    }

    @Test
    @DisplayName("Boss liên tục di chuyển không ngừng nghỉ và tự động tụt xuống khỏi bục địa hình khi người chơi đứng ngay bên dưới")
    void testBossContinuousMovementAndDropDownFromPlatformWhenPlayerBelow() {
        Room room = new Room("platform_drop_test", "Phòng Test Boss Liên Tục Di Chuyển & Xuống Bục");
        Platform centerPlatform = new Platform(740, 650, 360, 22, "Bục Giảng Trung Tâm");
        room.addPlatform(centerPlatform);

        // Đặt người chơi đứng ngay bên dưới bục (cùng hoành độ tâm x = 920)
        Player playerBelow = new Player(920 - 22, room.getGroundY() - 68);
        playerBelow.setGravityEnabled(true);
        playerBelow.setOnGround(true);
        room.setPlayer(playerBelow);

        // Đặt Boss đứng ngay trên bục phía trên đầu người chơi (tình huống trước đây gây kẹt cứng vx = 0 và không đánh được)
        DsaBoss bossOnPlatform = new DsaBoss(920 - CourseBoss.DEFAULT_WIDTH * 0.5,
                centerPlatform.getY() - CourseBoss.DEFAULT_HEIGHT);
        room.addEnemy(bossOnPlatform);

        // Đồng bộ trạng thái đứng trên bục
        room.update(0.016);
        double initialPlayerHp = playerBelow.getHealth();

        // Mô phỏng 1.5s ở 60 FPS: Boss phải liên tục di chuyển (vx luôn != 0), tự động tụt khỏi bục xuống đất và chém trúng Player
        for (int frame = 0; frame < 90; frame++) {
            room.update(1.0 / 60.0);
            assertTrue(Math.abs(bossOnPlatform.getVx()) > 1.0,
                    "Boss phải luôn di chuyển liên tục, không bao giờ bị kẹt đứng yên vx = 0");
        }

        assertEquals(room.getGroundY() - bossOnPlatform.getHeight(), bossOnPlatform.getY(), 1.0,
                "Boss phải tự động tụt từ trên bục xuống mặt đất khi người chơi đứng ngay bên dưới");
        assertTrue(playerBelow.getHealth() < initialPlayerHp,
                "Sau khi tụt xuống khỏi bục, Boss phải tiếp cận và tung đòn tấn công người chơi bình thường");
    }

    @Test
    @DisplayName("Quái và Boss chỉ nhảy lên bục thấp gần nó (y=730..740), tuyệt đối KHÔNG nhảy trực tiếp từ mặt đất lên bục cao nhất (y=560) và Lính Gác không nhảy liên hồi trên mặt đất phẳng")
    void testEnemiesOnlyJumpOntoNearbyLowPlatformsAndNotDirectlyOntoHighestPlatform() {
        // 1. Lính Gác đi tuần / truy kích trên mặt đất bằng phẳng KHÔNG nhảy loạn xạ
        Room flatRoom = new Room("flat_ground_guard_test", "Phòng Test Mặt Đất Phẳng");
        Player groundPlayer = new Player(520, flatRoom.getGroundY() - 68);
        groundPlayer.setGravityEnabled(true);
        groundPlayer.setOnGround(true);
        flatRoom.setPlayer(groundPlayer);

        GuardMinionEnemy flatGuard = new GuardMinionEnemy(360, flatRoom.getGroundY() - GuardMinionEnemy.DEFAULT_HEIGHT);
        flatRoom.addEnemy(flatGuard);
        for (int frame = 0; frame < 180; frame++) {
            flatRoom.update(1.0 / 60.0);
            assertTrue(flatGuard.isOnGround(), "Trên mặt đất bằng phẳng không có bục thấp phía trên, Lính Gác không được tự nhảy liên hồi");
        }

        // 2. Khi có bục thấp lân cận (y = 730, cao 190px so với mặt đất y = 920): Lính Gác, Boss phụ và Boss chính đều nhảy lên được
        Room lowPlatformRoom = new Room("low_platform_jump_test", "Phòng Test Nhảy Bục Thấp Gần");
        Platform lowPlatform = new Platform(300, 730, 340, 22, "Bục Tầng 1 Thấp");
        lowPlatformRoom.addPlatform(lowPlatform);

        Player playerOnLowPlatform = new Player(450, lowPlatform.getY() - 68);
        playerOnLowPlatform.setGravityEnabled(true);
        playerOnLowPlatform.setOnGround(true);
        lowPlatformRoom.setPlayer(playerOnLowPlatform);

        GuardMinionEnemy lowGuard = new GuardMinionEnemy(340, lowPlatformRoom.getGroundY() - GuardMinionEnemy.DEFAULT_HEIGHT);
        MidtermSubBoss lowSubBoss = new MidtermSubBoss(360, lowPlatformRoom.getGroundY() - MidtermSubBoss.DEFAULT_HEIGHT);
        DsaBoss lowMainBoss = new DsaBoss(380, lowPlatformRoom.getGroundY() - CourseBoss.DEFAULT_HEIGHT);
        lowPlatformRoom.addEnemy(lowGuard);
        lowPlatformRoom.addEnemy(lowSubBoss);
        lowPlatformRoom.addEnemy(lowMainBoss);

        boolean guardLandedLow = false;
        boolean subBossLandedLow = false;
        boolean mainBossLandedLow = false;
        for (int frame = 0; frame < 120; frame++) {
            lowPlatformRoom.update(1.0 / 60.0);
            if (lowGuard.isOnPlatform() && Math.abs(lowGuard.getY() - (lowPlatform.getY() - lowGuard.getHeight())) < 1.0) {
                guardLandedLow = true;
            }
            if (lowSubBoss.isOnPlatform() && Math.abs(lowSubBoss.getY() - (lowPlatform.getY() - lowSubBoss.getHeight())) < 1.0) {
                subBossLandedLow = true;
            }
            if (lowMainBoss.isOnPlatform() && Math.abs(lowMainBoss.getY() - (lowPlatform.getY() - lowMainBoss.getHeight())) < 1.0) {
                mainBossLandedLow = true;
            }
        }
        assertTrue(guardLandedLow, "Lính Gác phải nhảy lên được bục thấp gần nó (y = 730)");
        assertTrue(subBossLandedLow, "Boss phụ phải nhảy lên được bục thấp gần nó (y = 730)");
        assertTrue(mainBossLandedLow, "Boss chính phải nhảy lên được bục thấp gần nó (y = 730)");

        // 3. Khi chỉ có bục cao nhất (y = 560, cách mặt đất 360px) và đứng dưới đất: KHÔNG tự nhảy và cũng không thể nhảy vọt trực tiếp từ đất lên bục cao nhất
        Room highOnlyRoom = new Room("high_platform_no_direct_jump_test", "Phòng Test Không Nhảy Thẳng Lên Bục Cao Nhất");
        Platform highestPlatform = new Platform(760, 560, 360, 22, "Bục Trung Tâm Cao Nhất");
        highOnlyRoom.addPlatform(highestPlatform);

        Player playerOnHighest = new Player(920, highestPlatform.getY() - 68);
        playerOnHighest.setGravityEnabled(true);
        playerOnHighest.setOnGround(true);
        highOnlyRoom.setPlayer(playerOnHighest);

        GuardMinionEnemy groundGuardUnderHigh = new GuardMinionEnemy(860, highOnlyRoom.getGroundY() - GuardMinionEnemy.DEFAULT_HEIGHT);
        MidtermSubBoss groundSubBossUnderHigh = new MidtermSubBoss(840, highOnlyRoom.getGroundY() - MidtermSubBoss.DEFAULT_HEIGHT);
        DsaBoss groundBossUnderHigh = new DsaBoss(820, highOnlyRoom.getGroundY() - CourseBoss.DEFAULT_HEIGHT);
        highOnlyRoom.addEnemy(groundGuardUnderHigh);
        highOnlyRoom.addEnemy(groundSubBossUnderHigh);
        highOnlyRoom.addEnemy(groundBossUnderHigh);

        for (int frame = 0; frame < 120; frame++) {
            highOnlyRoom.update(1.0 / 60.0);
            assertFalse(groundGuardUnderHigh.isOnPlatform(),
                    "Lính Gác đứng dưới mặt đất tuyệt đối không được nhảy trực tiếp lên bục cao nhất (y = 560)");
            assertFalse(groundSubBossUnderHigh.isOnPlatform(),
                    "Boss phụ đứng dưới mặt đất tuyệt đối không được nhảy trực tiếp lên bục cao nhất (y = 560)");
            assertFalse(groundBossUnderHigh.isOnPlatform(),
                    "Boss chính đứng dưới mặt đất tuyệt đối không được nhảy trực tiếp lên bục cao nhất (y = 560)");
        }
    }

    @Test
    @DisplayName("Vùng tròn khống chế mở rộng gấp đôi bán kính và chỉ làm chậm người chơi (KHÔNG trói chân / ngắt di chuyển)")
    void testBossSlowZoneDoubledRadiusAndNoMovementInterruption() throws IOException {
        assertEquals(184.0, CourseBoss.SUPPORT_SLOW_ZONE_RADIUS, 1e-6, "Vòng tròn hỗ trợ phải rộng gấp đôi (92 -> 184)");
        assertEquals(170.0, DsaPhaseStrategy.PHASE_1_SLOW_ZONE_RADIUS, 1e-6, "Vòng tròn Phase 1 phải rộng gấp đôi (85 -> 170)");
        assertEquals(210.0, DsaPhaseStrategy.PHASE_2_SLOW_ZONE_RADIUS, 1e-6, "Vòng tròn Phase 2 phải rộng gấp đôi (105 -> 210)");

        RoomLoader loader = new RoomLoader();
        Room d3Room = loader.loadFromResource("/data/rooms/d3_algebra_year1.json");
        Player player = new Player(400, d3Room.getGroundY() - 68);
        player.setGravityEnabled(true);
        player.setOnGround(true);
        d3Room.setPlayer(player);

        CourseBoss mainBoss = d3Room.getEnemies().stream()
                .filter(e -> e instanceof CourseBoss)
                .map(e -> (CourseBoss) e)
                .findFirst()
                .orElseThrow();
        MidtermSubBoss subBoss = mainBoss.getMidtermSubBoss();
        assertNotNull(subBoss);

        // Chưa đủ 8 giây hồi chiêu -> chưa có vòng làm chậm
        for (int i = 0; i < 7; i++) {
            d3Room.update(1.0);
        }
        assertTrue(d3Room.getLoopZones().isEmpty());

        // Đủ 8 giây -> Boss chính tung vòng làm chậm bán kính gấp đôi (184px)
        d3Room.update(1.1);
        assertFalse(d3Room.getLoopZones().isEmpty());
        InfiniteLoopZone supportZone = d3Room.getLoopZones().getFirst();
        assertEquals(184.0, supportZone.getRadius(), 1e-6);
        assertEquals(0.0, supportZone.getRootDuration(), 1e-6, "Vòng khống chế không được gây Root ngắt di chuyển");

        // Người chơi đứng cách tâm 160px (nằm ngoài bán kính 92px cũ nhưng nằm TRONG bán kính 184px mới) vẫn bị làm chậm và VẪN DI CHUYỂN ĐƯỢC
        Player edgePlayer = new Player(supportZone.getCenterX() + 140.0, d3Room.getGroundY() - 68);
        edgePlayer.setGravityEnabled(true);
        edgePlayer.setOnGround(true);
        d3Room.setPlayer(edgePlayer);
        d3Room.update(0.05);

        assertTrue(edgePlayer.isSlowed(), "Người chơi trong vòng tròn rộng gấp đôi phải bị làm chậm");
        assertFalse(edgePlayer.isRooted(), "Người chơi KHÔNG bị trói chân ngắt di chuyển");

        double xBefore = edgePlayer.getX();
        edgePlayer.setVx(edgePlayer.getBaseSpeed());
        edgePlayer.update(0.1, d3Room.getPlatforms(), d3Room.getGroundY());
        assertTrue(edgePlayer.getX() > xBefore, "Người chơi bị làm chậm vẫn phải di chuyển được liên tục");

        // Hạ Boss phụ -> Boss chính mất bất tử, tiếp quản 3 Lính Gác còn sống từ Boss phụ và gọi bù thêm cho đủ tối đa 5 con (không vượt quá 5)
        subBoss.takeDamage(subBoss.getMaxHealth() + 100.0);
        assertFalse(mainBoss.isInvulnerableUntilMinionsSpawned());
        d3Room.update(0.05);
        assertEquals(1, mainBoss.getSummonedGuardCount(),
                "Ngay khi Boss phụ bị hạ và Boss chính vào trận, Boss chính gọi bổ sung Lính Gác còn thiếu");
        for (int i = 0; i < 30; i++) {
            d3Room.update(1.0);
        }
        long aliveGuardsInRoom = d3Room.getEnemies().stream()
                .filter(e -> e instanceof GuardMinionEnemy && !e.isDead() && e.isActive())
                .count();
        assertTrue(aliveGuardsInRoom <= CourseBoss.MAX_ACTIVE_GUARDS,
                "Tổng số Lính Gác đang sống trong phòng tuyệt đối không bao giờ vượt quá 5 con");
    }

    @Test
    @DisplayName("Chiêu triệu hồi Lính Gác kích hoạt ngay khi vào trận, giới hạn tối đa 3/5 con đang sống (không triệu hồi vô hạn), chỉ bù quân sau 18s hồi chiêu và không nhân bản khi người chơi bắn đạn")
    void testBossAndSubBossSummonGuardSquadCappedNoUnlimitedSpawnAndNoProjectileDuplication() {
        Player farPlayer = new Player(1700, 852);
        MidtermSubBoss subBoss = new MidtermSubBoss(600, 838);
        DsaBoss mainBoss = new DsaBoss(600, 808);

        assertEquals(18.0, MidtermSubBoss.BASE_GUARD_SUMMON_COOLDOWN, 1e-6);
        assertEquals(3, MidtermSubBoss.GUARD_SQUAD_SIZE);
        assertEquals(3, MidtermSubBoss.MAX_ACTIVE_GUARDS);
        assertEquals(18.0, CourseBoss.BASE_GUARD_SUMMON_COOLDOWN, 1e-6);
        assertEquals(5, CourseBoss.GUARD_SQUAD_SIZE);
        assertEquals(5, CourseBoss.MAX_ACTIVE_GUARDS);

        // 1. Boss phụ (MidtermSubBoss): kích hoạt NGAY khi vào trận (t = 0.1s có con 1), cách 1s ra con 2 & 3 -> đủ 3 con đang sống thì DỪNG, không sinh vô hạn
        subBoss.update(0.1, farPlayer);
        assertEquals(1, subBoss.getSummonedGuardCount(), "Ngay khi vào trận, Boss phụ kích hoạt ngay Lính Gác thứ 1");
        List<Enemy> subWave = new ArrayList<>(subBoss.consumeSpawnedMinions());

        subBoss.update(0.8, farPlayer);
        assertEquals(1, subBoss.getSummonedGuardCount());

        subBoss.update(0.1, farPlayer); // t = 1.0s -> con thứ 2
        assertEquals(2, subBoss.getSummonedGuardCount());
        subWave.addAll(subBoss.consumeSpawnedMinions());

        subBoss.update(1.0, farPlayer); // t = 2.0s -> con thứ 3 (đủ trần 3 con)
        assertEquals(3, subBoss.getSummonedGuardCount());
        subWave.addAll(subBoss.consumeSpawnedMinions());
        assertEquals(3, subBoss.getActiveGuardCount());

        // Dù trôi qua thêm 40 giây (quá nhiều lần 18s), khi cả 3 Lính Gác còn sống thì Boss phụ TUYỆT ĐỐI KHÔNG triệu hồi thêm
        for (int sec = 0; sec < 40; sec++) {
            subBoss.update(1.0, farPlayer);
        }
        assertEquals(3, subBoss.getSummonedGuardCount(), "Khi 3 Lính Gác còn sống, Boss phụ không được triệu hồi tràn lan vô hạn");
        assertTrue(subBoss.consumeSpawnedMinions().isEmpty());

        // Hạ 1 Lính Gác của Boss phụ -> vì hồi chiêu 18s đã tích đầy, nhịp tiếp theo Boss phụ chỉ gọi bù ĐÚNG 1 con thiếu để về lại trần 3 con
        subWave.getFirst().takeDamage(999.0);
        assertEquals(2, subBoss.getActiveGuardCount());
        subBoss.update(0.2, farPlayer);
        assertEquals(4, subBoss.getSummonedGuardCount(), "Khi thiếu 1 Lính Gác và đã hồi chiêu xong, Boss phụ gọi bù đúng 1 con");
        assertEquals(3, subBoss.getActiveGuardCount());
        subBoss.update(5.0, farPlayer);
        assertEquals(4, subBoss.getSummonedGuardCount(), "Sau khi bù đủ 3 con đang sống, Boss phụ không gọi dư thêm con nào");

        // 2. Boss chính (CourseBoss): kích hoạt NGAY khi vào trận, gọi đủ 5 Lính Gác với giãn cách 1s/con và giữ trần tối đa 5 con
        mainBoss.update(0.1, farPlayer);
        assertEquals(1, mainBoss.getSummonedGuardCount());
        mainBoss.update(0.9, farPlayer);
        assertEquals(2, mainBoss.getSummonedGuardCount());
        mainBoss.update(1.0, farPlayer);
        assertEquals(3, mainBoss.getSummonedGuardCount());
        mainBoss.update(1.0, farPlayer);
        assertEquals(4, mainBoss.getSummonedGuardCount());
        mainBoss.update(1.0, farPlayer);
        assertEquals(5, mainBoss.getSummonedGuardCount(), "Boss chính triệu hồi đủ 5 Lính Gác ngay đợt đầu");
        List<Enemy> spawnedGuards = mainBoss.consumeSpawnedMinions();
        assertEquals(5, spawnedGuards.size());
        assertInstanceOf(GuardMinionEnemy.class, spawnedGuards.getFirst());

        // Nếu 2 Lính Gác bị hạ sớm ở t = 5.0s (chưa hết 18s hồi chiêu), Boss chính phải chờ đủ đúng 18.0s kể từ đầu đợt 1 mới gọi bù 2 con
        spawnedGuards.get(0).takeDamage(999.0);
        spawnedGuards.get(1).takeDamage(999.0);
        assertEquals(3, mainBoss.getActiveGuardCount());

        mainBoss.update(13.8, farPlayer); // t = 17.8s -> chưa đủ 18s hồi chiêu
        assertEquals(5, mainBoss.getSummonedGuardCount(), "Chưa đủ 18s hồi chiêu thì chưa gọi bù Lính Gác");

        mainBoss.update(0.2, farPlayer); // t = 18.0s -> hồi chiêu xong, gọi con bù thứ 1 (lên 4 con sống)
        assertEquals(6, mainBoss.getSummonedGuardCount());
        assertEquals(4, mainBoss.getActiveGuardCount());

        mainBoss.update(1.0, farPlayer); // t = 19.0s -> cách 1s gọi con bù thứ 2 (đủ 5 con sống)
        assertEquals(7, mainBoss.getSummonedGuardCount());
        assertEquals(5, mainBoss.getActiveGuardCount());

        mainBoss.update(5.0, farPlayer); // Đã đủ 5 con sống -> ngừng ngay, không gọi con thứ 3 của đợt bù
        assertEquals(7, mainBoss.getSummonedGuardCount());

        // 3. Kiểm thử hồi quy trong Room: Người chơi xả đạn liên tục khi Boss đang triệu hồi Lính Gác -> KHÔNG bao giờ nhân bản Enemy trong Room
        Room combatRoom = new Room("projectile_no_dup_test", "Phòng Test Không Nhân Bản Lính Gác Khi Bắn Đạn");
        Player shooter = new Player(150, combatRoom.getGroundY() - 68);
        combatRoom.setPlayer(shooter);
        DsaBoss roomBoss = new DsaBoss(1200, combatRoom.getGroundY() - CourseBoss.DEFAULT_HEIGHT);
        combatRoom.addEnemy(roomBoss);

        for (int frame = 0; frame < 360; frame++) {
            if (frame % 8 == 0) {
                // Đạn của người chơi bay hướng lên trời (không trúng Boss) - kịch bản trước đây gây nhân bản newlySpawnedMinions trong Room
                combatRoom.addProjectile(new Projectile(shooter.getCenterX(), shooter.getY() - 20, 0.0, -300.0, 15.0, false));
            }
            combatRoom.update(1.0 / 60.0);
        }
        List<Enemy> roomEnemies = combatRoom.getEnemies();
        Set<Enemy> uniqueRefs = new HashSet<>(roomEnemies);
        assertEquals(uniqueRefs.size(), roomEnemies.size(), "Mỗi thực thể quái/Lính Gác trong Room chỉ được xuất hiện đúng 1 lần duy nhất");
        long roomGuardCount = roomEnemies.stream().filter(e -> e instanceof GuardMinionEnemy).count();
        assertEquals(CourseBoss.MAX_ACTIVE_GUARDS, roomGuardCount, "Số Lính Gác trong Room khi bắn đạn liên tục phải đúng bằng 5, không bị nhân bản");

        // 4. Kiểm tra hành vi Lính Gác: đi tuần khi Player ở ngoài tầm cảnh giới, lao vào tấn công khi Player lại gần
        GuardMinionEnemy activeSampleGuard = assertInstanceOf(GuardMinionEnemy.class, spawnedGuards.get(2));
        double distantX = (activeSampleGuard.getCenterX() > 960.0) ? 100.0 : 1800.0;
        Player distantPlayer = new Player(distantX, 852);
        activeSampleGuard.update(0.2, distantPlayer);
        assertFalse(activeSampleGuard.isEngagingTarget(), "Khi người chơi ở ngoài tầm cảnh giới, Lính Gác đi tuần quanh chốt/Boss");
        assertTrue(Math.abs(activeSampleGuard.getVx()) > 0, "Lính Gác đi tuần liên tục");

        Player intruder = new Player(activeSampleGuard.getX() + 80, activeSampleGuard.getY() - 20);
        activeSampleGuard.update(0.2, intruder);
        assertTrue(activeSampleGuard.isEngagingTarget(), "Khi người chơi tiến vào tầm cảnh giới, Lính Gác lập tức lao ra truy kích");
    }

    @Test
    @DisplayName("Lính Gác di chuyển mượt với tốc độ vừa phải, tuyệt đối KHÔNG bị giật/kéo tức thời theo Boss khi Boss di chuyển hoặc dịch chuyển")
    void testGuardMinionModerateSpeedAndNoInstantSnapWhenBossMovesOrTeleports() {
        DsaBoss summonerBoss = new DsaBoss(420.0, 808.0);
        GuardMinionEnemy guard = new GuardMinionEnemy(320.0, 878.0, summonerBoss, -90.0, 920.0);
        Player distantPlayer = new Player(1820.0, 852.0);

        double dt = 1.0 / 60.0;
        double maxPatrolStep = guard.getSpeed() * GuardPatrolStrategy.PATROL_SPEED_MULTIPLIER * dt + 1e-6;
        double maxChaseStep = guard.getSpeed() * GuardPatrolStrategy.CHASE_SPEED_MULTIPLIER * dt + 1e-6;

        // Giả lập Boss dịch chuyển tức thời sang tận mép phải màn hình (x = 1730) -> chốt tuần tra lệch xa hơn 1200px!
        summonerBoss.setX(1730.0);

        double prevX = guard.getX();
        for (int frame = 0; frame < 60; frame++) {
            guard.update(dt, distantPlayer);
            double stepMoved = Math.abs(guard.getX() - prevX);
            assertTrue(stepMoved <= maxPatrolStep,
                    "Lính Gác đang đi tuần chỉ được di chuyển tối đa patrolSpeed * dt mỗi frame, tuyệt đối không giật/dịch chuyển tức thời theo Boss");
            prevX = guard.getX();
        }

        // Sau 1.0s đi tuần về phía Boss mới, quãng đường đi được đúng bằng patrolSpeed * 1.0s (~66.3px), không bị kéo vọt sang x = 1730
        assertEquals(320.0 + guard.getSpeed() * GuardPatrolStrategy.PATROL_SPEED_MULTIPLIER, guard.getX(), 1.0,
                "Sau 1 giây, Lính Gác bước đi đều đặn đúng theo tốc độ tuần tra đã giảm");

        // Khi truy kích người chơi ở gần, tốc độ mỗi frame cũng bị giới hạn chặt chẽ bởi chaseSpeed * dt (~81.9 px/s)
        Player nearbyPlayer = new Player(guard.getX() + 180.0, 852.0);
        summonerBoss.setX(guard.getX() + 60.0);
        prevX = guard.getX();
        for (int frame = 0; frame < 30; frame++) {
            guard.update(dt, nearbyPlayer);
            double stepMoved = Math.abs(guard.getX() - prevX);
            assertTrue(stepMoved <= maxChaseStep,
                    "Khi truy kích, Lính Gác cũng di chuyển mượt với tốc độ vừa phải, không vượt quá chaseSpeed * dt");
            prevX = guard.getX();
        }
        assertTrue(Math.abs(guard.getVx()) < 95.0, "Vận tốc ngang tối đa của Lính Gác phải nhỏ hơn 95 px/s");
    }

    @Test
    @DisplayName("Ải Năm 3 & Năm 4 ở độ khó Khó (1 lần khi < 50% HP) và Ác Mộng (2 lần mỗi mốc mất 1/3 HP): dịch chuyển xa người chơi nhất, ngừng gọi Lính Gác khi < 50% HP và bắn đạn diện rộng không gây choáng")
    void testStage3And4BossHardAndNightmareTeleportStopGuardsAndWideNonStunningBarrage() {
        // 1. Mức KHÓ (HARD) tại Ải Năm 3 (Hệ Điều Hành - IT3070)
        GameSettings.setDifficulty(GameSettings.Difficulty.HARD);
        Room osRoom = new Room("b1_os_year3", "Tòa Nhà B1 — Năm 3: Hệ Điều Hành", 3, 1920.0, 1080.0);
        Player leftPlayer = new Player(260.0, osRoom.getGroundY() - 68.0);
        osRoom.setPlayer(leftPlayer);

        CourseBoss osBoss = (CourseBoss) EnemyFactory.createEnemy("BOSS_HE_DIEU_HANH", 680.0, osRoom.getGroundY() - CourseBoss.DEFAULT_HEIGHT);
        osRoom.addEnemy(osBoss);

        // Mất 40% máu (còn 60% >= 50%) -> chưa dịch chuyển, vẫn còn khả năng gọi Lính Gác
        osBoss.takeDamage(osBoss.getMaxHealth() * 0.40);
        assertEquals(0, osBoss.getTeleportCount());
        assertFalse(osBoss.isGuardSummoningHalted());

        // Xuống dưới 50% máu (còn 45% < 50%) khi Player đang đứng bên trái (x = 260)
        osBoss.takeDamage(osBoss.getMaxHealth() * 0.15);
        assertEquals(1, osBoss.getTeleportCount(), "Ở độ khó Khó, Boss Năm 3 phải dịch chuyển đúng 1 lần khi máu xuống dưới 50%");
        assertTrue(osBoss.isGuardSummoningHalted(), "Khi máu < 50%, Boss chính phải ngừng triệu hồi Lính Gác");

        double expectedRightEdgeX = 1920.0 - CourseBoss.TELEPORT_EDGE_MARGIN - osBoss.getWidth();
        assertEquals(expectedRightEdgeX, osBoss.getX(), 1e-6,
                "Player ở bên trái -> Boss dịch chuyển sang bên phải xa nhất có thể và cách rìa màn hình 110px");

        // Xả đòn đánh xa diện rộng (2 đợt quạt đạn lớn) và TUYỆT ĐỐI KHÔNG gây choáng
        osRoom.update(0.60);
        List<Projectile> hardBarrageShots = osRoom.getProjectiles();
        assertTrue(hardBarrageShots.size() >= CourseBoss.WIDE_BARRAGE_PRIMARY_PROJECTILE_COUNT,
                "Boss phải tung loạt đạn đánh xa diện rộng nhiều tia phủ khắp màn hình");
        for (Projectile shot : hardBarrageShots) {
            assertEquals(0.0, shot.getStunDuration(), 1e-6, "Đòn đánh xa diện rộng sau dịch chuyển KHÔNG được gây choáng");
        }

        // Kiểm chứng trúng đạn diện rộng chỉ gây sát thương, KHÔNG làm choáng người chơi
        Projectile sampleWideOrb = hardBarrageShots.getFirst();
        Player hitTestPlayer = new Player(sampleWideOrb.getX() - 2, sampleWideOrb.getY() - 10);
        osRoom.setPlayer(hitTestPlayer);
        double hpBeforeOrb = hitTestPlayer.getHealth();
        osRoom.update(0.01);
        assertTrue(hitTestPlayer.getHealth() < hpBeforeOrb, "Đạn diện rộng phải gây sát thương khi trúng");
        assertFalse(hitTestPlayer.isStunned(), "Đạn diện rộng tuyệt đối KHÔNG gây choáng lên người chơi");

        // Sau nhịp dừng ngắn (~1.05s), Boss tiếp tục di chuyển chiến đấu, không dịch chuyển lần 2 ở mức Khó và không gọi thêm Lính Gác
        osRoom.setPlayer(leftPlayer);
        osBoss.takeDamage(osBoss.getMaxHealth() * 0.25); // xuống 20% HP
        osRoom.update(1.0);
        assertEquals(1, osBoss.getTeleportCount(), "Ở mức Khó, Boss chỉ dịch chuyển 1 lần duy nhất");
        assertTrue(Math.abs(osBoss.getVx()) > 1.0, "Sau khi tung đòn diện rộng, Boss tiếp tục di chuyển liên tục");

        for (int i = 0; i < 20; i++) {
            osBoss.update(1.0, leftPlayer);
        }
        assertEquals(0, osBoss.getSummonedGuardCount(), "Dưới 50% máu, Boss chính ngừng hoàn toàn việc triệu hồi Lính Gác");

        // Boss Năm 1 / Năm 2 KHÔNG kích hoạt cơ chế dịch chuyển riêng của Ải 3 & 4
        DsaBoss year2Boss = new DsaBoss(700.0, 808.0);
        year2Boss.update(0.1, leftPlayer);
        year2Boss.takeDamage(year2Boss.getMaxHealth() * 0.60);
        assertEquals(0, year2Boss.getTeleportCount(), "Boss Năm 2 không có tuyệt kỹ dịch chuyển của Ải 3 & 4");

        // 2. Mức ÁC MỘNG (NIGHTMARE) tại Ải Năm 4 (Đồ Án Tốt Nghiệp - IT4995): Dịch chuyển 2 lần (mỗi lần mất 1/3 máu)
        GameSettings.setDifficulty(GameSettings.Difficulty.NIGHTMARE);
        CourseBoss thesisBoss = (CourseBoss) EnemyFactory.createEnemy("BOSS_DO_AN", 800.0, 808.0);
        Player rightPlayer = new Player(1620.0, 852.0);
        thesisBoss.update(0.05, rightPlayer);
        assertEquals(1, thesisBoss.getSummonedGuardCount(), "Ngay khi vào trận (> 50% HP), Boss Năm 4 kích hoạt ngay con Lính Gác đầu tiên");
        assertEquals(4, thesisBoss.getPendingGuardsToSummon());

        // Lần mất 1/3 máu đầu tiên (còn ~65% <= 66.67% HP, Player ở bên phải x = 1620) -> Dịch chuyển lần 1 sang mép trái (x = 110)
        thesisBoss.takeDamage(thesisBoss.getMaxHealth() * 0.35);
        assertEquals(1, thesisBoss.getTeleportCount(), "Mất 1/3 máu đầu tiên ở Ác Mộng -> Dịch chuyển lần 1");
        assertEquals(CourseBoss.TELEPORT_EDGE_MARGIN, thesisBoss.getX(), 1e-6,
                "Player ở bên phải -> Boss dịch chuyển sang bên trái cách rìa màn hình 110px");
        assertFalse(thesisBoss.isGuardSummoningHalted(), "Ở mốc ~65% HP (> 50%), Boss chưa ngừng triệu hồi Lính Gác");
        List<Projectile> wave1Nightmare = thesisBoss.consumeSpawnedProjectiles();
        assertEquals(CourseBoss.WIDE_BARRAGE_PRIMARY_PROJECTILE_COUNT, wave1Nightmare.size());
        assertTrue(wave1Nightmare.stream().allMatch(p -> p.getStunDuration() == 0.0));

        // Hoàn tất nhịp bắn lần 1
        thesisBoss.update(1.2, rightPlayer);
        thesisBoss.consumeSpawnedProjectiles();
        assertFalse(thesisBoss.isTeleportBarraging());

        // Khi máu xuống dưới 50% (ví dụ còn 45%, chưa mất tới 2/3 máu) -> Ngừng gọi Lính Gác ngay lập tức nhưng chưa dịch chuyển lần 2
        thesisBoss.takeDamage(thesisBoss.getMaxHealth() * 0.20);
        assertTrue(thesisBoss.isGuardSummoningHalted(), "Máu < 50% ở Ác Mộng -> Boss ngừng gọi Lính Gác");
        assertEquals(0, thesisBoss.getPendingGuardsToSummon(), "Ngắt ngay các Lính Gác còn đang chờ triệu hồi khi máu xuống dưới 50%");
        assertEquals(1, thesisBoss.getTeleportCount(), "Chưa mất đủ 2/3 máu thì chưa dịch chuyển lần 2");

        // Lần mất 1/3 máu thứ hai (tổng mất >= 2/3 máu, còn ~30% <= 33.33% HP, Player chuyển sang trái x = 220) -> Dịch chuyển lần 2 sang mép phải!
        thesisBoss.update(0.05, leftPlayer);
        thesisBoss.takeDamage(thesisBoss.getMaxHealth() * 0.15);
        assertEquals(2, thesisBoss.getTeleportCount(), "Mất thêm 1/3 máu (còn <= 1/3 máu) ở Ác Mộng -> Dịch chuyển lần 2");
        assertEquals(expectedRightEdgeX, thesisBoss.getX(), 1e-6,
                "Dịch chuyển lần 2 ra mép phải xa người chơi nhất có thể");
        List<Projectile> wave2Nightmare = thesisBoss.consumeSpawnedProjectiles();
        assertEquals(CourseBoss.WIDE_BARRAGE_PRIMARY_PROJECTILE_COUNT, wave2Nightmare.size());
        assertTrue(wave2Nightmare.stream().allMatch(p -> p.getStunDuration() == 0.0));
    }

    @Test
    @DisplayName("Đánh thường của Boss KHÔNG gây choáng; đòn đánh xa của Boss bắn theo chu kỳ 3.0s ở khoảng cách ngắn hơn (~1/5 màn hình) và GÂY CHOÁNG khi trúng người chơi")
    void testBossMeleeNoStunAndPeriodicRangedStunAtOneFifthScreenDistance() {
        Room room = new Room("boss_ranged_stun_test", "Phòng Test Đánh Xa Theo Chu Kỳ & Choáng");
        DsaBoss boss = new DsaBoss(500, room.getGroundY() - CourseBoss.DEFAULT_HEIGHT);
        MidtermSubBoss subBoss = new MidtermSubBoss(450, room.getGroundY() - MidtermSubBoss.DEFAULT_HEIGHT);

        assertEquals(280.0, DsaPhaseStrategy.RANGED_ATTACK_MIN_DISTANCE, 1e-6);
        assertEquals(3.0, DsaPhaseStrategy.DEFAULT_RANGED_ATTACK_INTERVAL, 1e-6);
        assertEquals(3.0, DesperateAttackStrategy.DEFAULT_FIRE_INTERVAL, 1e-6);
        assertTrue(boss.jump(), "Boss chính đứng trên mặt đất phải nhảy được");
        assertTrue(boss.getVy() < 0);
        assertTrue(subBoss.jump(), "Boss phụ Kỳ Thi Giữa Kỳ phải nhảy được");
        assertTrue(subBoss.getVy() < 0);

        // Khi khoảng cách ngắn hơn 1/5 màn hình (< 280px): Boss KHÔNG bắn đạn đánh xa dù qua nhiều chu kỳ 3.0s
        Player nearMidPlayer = new Player(710, room.getGroundY() - 68);
        boss.update(6.2, nearMidPlayer);
        assertTrue(boss.consumeSpawnedProjectiles().isEmpty(),
                "Khi khoảng cách chưa đạt 1/5 màn hình (< 280px), Boss không bắn xa");

        // Khi áp sát cận chiến (<= 145px), đòn đánh thường của Boss gây sát thương nhưng KHÔNG gây choáng lên người chơi
        Player closePlayer = new Player(boss.getX() + 50, room.getGroundY() - 68);
        double initialHp = closePlayer.getHealth();
        boss.update(1.0, closePlayer);
        assertTrue(closePlayer.getHealth() < initialHp, "Boss phải đánh thường tầm gần gây sát thương");
        assertTrue(boss.isMeleeSmashing(), "Boss kích hoạt hoạt ảnh chém/đập tầm gần");
        assertFalse(closePlayer.isStunned(), "Đòn đánh thường (cận chiến) của Boss KHÔNG được gây choáng lên người chơi");
        assertTrue(closePlayer.jump(), "Vì không bị choáng bởi đánh thường, người chơi vẫn nhảy phản đòn bình thường");

        // Đòn đánh xa theo chu kỳ 3.0s ở khoảng cách ~1/5 màn hình (~311px >= 280px)
        DsaBoss periodicBoss = new DsaBoss(500, room.getGroundY() - CourseBoss.DEFAULT_HEIGHT, 1000.0, 24.0, 160.0);
        Player oneFifthScreenPlayer = new Player(835, room.getGroundY() - 68);

        periodicBoss.setSpeed(0.0);
        periodicBoss.update(2.5, oneFifthScreenPlayer);
        assertTrue(periodicBoss.consumeSpawnedProjectiles().isEmpty(), "Chưa đủ 1 chu kỳ đánh xa (3.0s) thì Boss chưa bắn");

        periodicBoss.update(0.6, oneFifthScreenPlayer);
        List<Projectile> cycle1Shots = periodicBoss.consumeSpawnedProjectiles();
        assertEquals(1, cycle1Shots.size(), "Hoàn tất chu kỳ 1 (3.0s) ở khoảng cách ~1/5 màn hình, Boss bắn đúng 1 viên đạn gốc");

        periodicBoss.update(3.0, oneFifthScreenPlayer);
        assertEquals(1, periodicBoss.consumeSpawnedProjectiles().size(), "Chu kỳ 2 bắn đúng 1 đợt");
        periodicBoss.update(3.0, oneFifthScreenPlayer);
        List<Projectile> cycle3Shots = periodicBoss.consumeSpawnedProjectiles();
        assertEquals(1, cycle3Shots.size(), "Chu kỳ 3 bắn đúng 1 đợt");

        // Khi đạn đánh xa của Boss bay trúng người chơi trong Room -> người chơi BỊ CHOÁNG
        Projectile bossRangedShot = cycle3Shots.getFirst();
        assertEquals(CourseBoss.BOSS_RANGED_STUN_DURATION, bossRangedShot.getStunDuration(), 1e-6);

        Player hitPlayer = new Player(bossRangedShot.getX() - 4, bossRangedShot.getY() - 10);
        room.setPlayer(hitPlayer);
        room.addProjectile(bossRangedShot);
        assertFalse(hitPlayer.isStunned());
        room.update(0.01);
        assertTrue(hitPlayer.isStunned(), "Người chơi phải bị CHOÁNG khi trúng đòn đánh xa của Boss");
        assertFalse(hitPlayer.jump());
    }

    @Test
    @DisplayName("Cơ chế Boss bị Choáng (Stun) và Làm Chậm (Slow): miễn nhiễm khi đang bật khiên đầu trận, nhận đầy đủ hiệu ứng từ đòn Cận Chiến & Tầm Xa khi mất khiên")
    void testBossStunAndSlowMechanismsInCombat() {
        Room room = new Room("boss_cc_test", "Phòng Test Choáng & Làm Chậm Boss");
        Player player = new Player(300, room.getGroundY() - 68);
        room.setPlayer(player);

        DsaBoss mainBoss = new DsaBoss(1100, room.getGroundY() - CourseBoss.DEFAULT_HEIGHT, 1000.0, 24.0, 160.0);
        mainBoss.enableSpawnProtectionShield();
        room.addEnemy(mainBoss);
        MidtermSubBoss subBoss = mainBoss.getMidtermSubBoss();
        assertNotNull(subBoss);

        mainBoss.applyStun(0.6);
        mainBoss.applySlow(0.5, 1.5);
        assertFalse(mainBoss.isStunned(), "Boss chính đang bật khiên bất tử phải miễn nhiễm Choáng");
        assertFalse(mainBoss.isSlowed(), "Boss chính đang bật khiên bất tử phải miễn nhiễm Làm Chậm");

        double subBaseSpeed = subBoss.getBaseSpeed();
        subBoss.applySlow(0.5, 1.2);
        assertTrue(subBoss.isSlowed(), "Boss phụ Kỳ Thi Giữa Kỳ phải bị Làm Chậm");
        assertEquals(subBaseSpeed * 0.5, subBoss.getSpeed(), 1e-6);

        subBoss.applyStun(0.5);
        assertTrue(subBoss.isStunned(), "Boss phụ Kỳ Thi Giữa Kỳ phải bị Choáng");
        assertEquals(0.0, subBoss.getSpeed(), 1e-6);
        assertFalse(subBoss.jump(), "Boss phụ đang bị Choáng không thể nhảy");

        subBoss.takeDamage(subBoss.getMaxHealth() + 100.0);
        assertFalse(mainBoss.isInvulnerableUntilMinionsSpawned());

        double baseSpeed = mainBoss.getBaseSpeed();
        Projectile playerBullet = new Projectile(
                mainBoss.getCenterX() - 4, mainBoss.getCenterY() - 4,
                400.0, 0.0,
                GameLoop.PLAYER_BULLET_DAMAGE, false
        ).withSlowEffect(GameLoop.PLAYER_BULLET_SLOW_FACTOR, GameLoop.PLAYER_BULLET_SLOW_DURATION);
        room.addProjectile(playerBullet);
        room.update(0.02);

        assertTrue(mainBoss.isSlowed(), "Boss chính phải bị Làm Chậm khi trúng đạn tầm xa của người chơi");
        assertEquals(baseSpeed * GameLoop.PLAYER_BULLET_SLOW_FACTOR, mainBoss.getSpeed(), 1e-6);
        assertTrue(mainBoss.getPhaseStatusText().contains("BỊ LÀM CHẬM"));

        mainBoss.setOnGround(true);
        assertTrue(mainBoss.jump());
        assertEquals(CourseBoss.JUMP_VELOCITY * 0.85, mainBoss.getVy(), 1e-6);

        Rectangle2D meleeHitbox = mainBoss.getBounds();
        room.applyPlayerMeleeHitbox(meleeHitbox, GameLoop.PLAYER_MELEE_DAMAGE, GameLoop.PLAYER_MELEE_BOSS_STUN_DURATION);

        assertTrue(mainBoss.isStunned(), "Boss chính phải bị Choáng khi trúng đòn cận chiến của người chơi");
        assertEquals(0.0, mainBoss.getSpeed(), 1e-6);
        assertTrue(mainBoss.getPhaseStatusText().contains("BỊ CHOÁNG"));

        Player farPlayer = new Player(250, room.getGroundY() - 68);
        double stunnedX = mainBoss.getX();
        mainBoss.setOnGround(true);
        assertFalse(mainBoss.jump());
        mainBoss.update(0.20, farPlayer);
        assertEquals(stunnedX, mainBoss.getX(), 1e-6);
        assertTrue(mainBoss.consumeSpawnedProjectiles().isEmpty());

        mainBoss.update(0.35, farPlayer);
        assertFalse(mainBoss.isStunned());
        assertFalse(mainBoss.tryApplyHitStun(0.42, Room.DEFAULT_BOSS_STUN_RESISTANCE_COOLDOWN));

        mainBoss.update(1.5, farPlayer);
        assertFalse(mainBoss.isSlowed());
        assertEquals(baseSpeed, mainBoss.getSpeed(), 1e-6);
        assertTrue(mainBoss.tryApplyHitStun(0.42, Room.DEFAULT_BOSS_STUN_RESISTANCE_COOLDOWN));
    }

    @Test
    @DisplayName("Thanh cài đặt độ khó 4 mức (Dễ - Bình Thường - Khó - Ác Mộng), đã xóa cơ chế sinh quái nhỏ riêng của Ác Mộng cũ, và tách sát thương Cận Chiến / Tầm Xa")
    void testFourLevelDifficultyBarRemovedLegacyNightmareSpawnAndPlayerAttackDamages() {
        GameSettings.Difficulty[] barLevels = GameSettings.Difficulty.getBarLevels();
        assertEquals(4, barLevels.length);
        assertEquals(GameSettings.Difficulty.EASY, barLevels[0]);
        assertEquals(GameSettings.Difficulty.NORMAL, barLevels[1]);
        assertEquals(GameSettings.Difficulty.HARD, barLevels[2]);
        assertEquals(GameSettings.Difficulty.NIGHTMARE, barLevels[3]);

        DsaBoss boss = new DsaBoss(800, 808, 1000.0, 20.0, 160.0);
        Player player = new Player(400, 840);

        GameSettings.setDifficulty(GameSettings.Difficulty.NIGHTMARE);
        boss.applyDifficultySettings();
        assertEquals(1650.0, boss.getMaxHealth(), 1e-6);

        // Xác minh Boss vào trận ở độ khó Ác Mộng chỉ gọi đội 5 Lính Gác, hoàn toàn KHÔNG sinh thêm quái Điểm F / Trượt Môn / Deadline của cơ chế Ác Mộng cũ
        boss.update(5.0, player);
        List<Enemy> spawned = boss.consumeSpawnedMinions();
        assertEquals(CourseBoss.GUARD_SQUAD_SIZE, spawned.size());
        assertTrue(spawned.stream().allMatch(m -> m instanceof GuardMinionEnemy),
                "Cơ chế sinh quái riêng (Điểm F, Trượt Môn, Deadline) ở Ác Mộng cũ phải được xóa hoàn toàn; Boss chỉ triệu hồi Lính Gác");

        assertTrue(GameLoop.PLAYER_MELEE_DAMAGE > 50.0);
        assertTrue(GameLoop.PLAYER_BULLET_DAMAGE < 20.0);
        assertTrue(GameLoop.PLAYER_MELEE_DAMAGE > GameLoop.PLAYER_BULLET_DAMAGE * 3.0);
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

        Platform firstPlatform = parabolRoom.getPlatforms().getFirst();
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

    @Test
    @DisplayName("Đồng bộ toàn bộ 6 map JSON trong WorldGraph, hội thoại NPC đúng cơ chế Boss phụ Giữa Kỳ và liên kết phòng 2 chiều hợp lệ")
    void testAllDefaultCampusRoomsLoadSynchronizedAndHaveValidBossMechanics() throws IOException {
        RoomLoader loader = new RoomLoader();
        WorldGraph graph = WorldGraph.loadDefaultHustCampus(loader);
        Map<String, Room> nodes = graph.getNodes();
        assertEquals(6, nodes.size(), "Chiến dịch HUST phải nạp đầy đủ 6 phòng từ Năm 1 tới Năm 4");

        for (Room room : nodes.values()) {
            assertEquals(Room.DEFAULT_ROOM_WIDTH, room.getWidth(), 1e-6);
            assertEquals(Room.DEFAULT_ROOM_HEIGHT, room.getHeight(), 1e-6);
            assertFalse(room.getPlatforms().isEmpty(), "Mỗi phòng phải có bục địa hình");
            assertFalse(room.getNpcs().isEmpty(), "Mỗi phòng phải có NPC hướng dẫn");

            for (Map.Entry<EdgeDirection, String> edge : room.getNeighbors().entrySet()) {
                Room targetRoom = graph.getRoom(edge.getValue());
                assertNotNull(targetRoom, "Cổng nối từ " + room.getId() + " sang " + edge.getValue() + " phải tồn tại trong WorldGraph");
                assertEquals(room.getId(), targetRoom.getNeighbor(edge.getKey().opposite()),
                        "Liên kết giữa " + room.getId() + " và " + targetRoom.getId() + " phải đối xứng 2 chiều");
            }

            for (Npc npc : room.getNpcs()) {
                String idlePrompt = npc.interact(false);
                assertFalse(idlePrompt.contains("trên 5 quái"),
                        "Hội thoại NPC ở phòng " + room.getId() + " không được chứa mô tả cơ chế cũ đã bỏ");
            }

            if (!"parabol_gate_year1".equals(room.getId())) {
                CourseBoss boss = room.getEnemies().stream()
                        .filter(e -> e instanceof CourseBoss)
                        .map(e -> (CourseBoss) e)
                        .findFirst()
                        .orElseThrow(() -> new AssertionError("Phòng Boss " + room.getId() + " phải có CourseBoss"));
                assertNotNull(boss.getMidtermSubBoss(), "CourseBoss trong phòng JSON phải đi kèm Boss phụ Kỳ Thi Giữa Kỳ");
                assertTrue(boss.isInvulnerableUntilMinionsSpawned(), "CourseBoss đầu trận phải bật khiên bất tử cho tới khi Boss phụ bị hạ");
            }
        }
    }

    @Test
    @DisplayName("Quái mặt đất (BasicEnemy, FailedCourseEnemy) có trọng lực PlatformEnemy, không nhân đôi hệ số độ khó khi phân thân và làm sạch trạng thái Player khi qua Map")
    void testGroundEnemiesHaveGravitySplitCleanlyUnderDifficultyAndPlayerStateResetsOnTransition() throws IOException {
        Room room = new Room("ground_physics_sync_test", "Phòng Test Đồng Bộ Trọng Lực Quái Mặt Đất");
        Platform highPlatform = new Platform(760, 520, 360, 22, "Bục Cao");
        room.addPlatform(highPlatform);

        Player highPlayer = new Player(900, highPlatform.getY() - 68);
        highPlayer.setGravityEnabled(true);
        highPlayer.setOnGround(true);
        room.setPlayer(highPlayer);

        BasicEnemy deadlineEnemy = (BasicEnemy) EnemyFactory.createEnemy("DEADLINE", 500, 620);
        FailedCourseEnemy failedCourseEnemy = (FailedCourseEnemy) EnemyFactory.createEnemy("TRUOT_MON", 560, 620);
        assertInstanceOf(PlatformEnemy.class, deadlineEnemy);
        assertInstanceOf(PlatformEnemy.class, failedCourseEnemy);

        room.addEnemy(deadlineEnemy);
        room.addEnemy(failedCourseEnemy);
        for (int frame = 0; frame < 90; frame++) {
            room.update(1.0 / 60.0);
        }
        assertEquals(room.getGroundY() - deadlineEnemy.getHeight(), deadlineEnemy.getY(), 1.0,
                "Quái mặt đất BasicEnemy rơi xuống đất theo trọng lực thay vì bay chéo lên bục cao");
        assertEquals(room.getGroundY() - failedCourseEnemy.getHeight(), failedCourseEnemy.getY(), 1.0,
                "Quái mặt đất FailedCourseEnemy rơi xuống đất theo trọng lực thay vì bay chéo lên bục cao");

        // Kiểm tra SplitBehaviorStrategy fallback không bị nhân đôi hệ số độ khó Ác Mộng
        GameSettings.setDifficulty(GameSettings.Difficulty.NIGHTMARE);
        BasicEnemy customSplitCarrier = new BasicEnemy(400, 800, 44, 44, "Quái Thử Phân Thân", 100.0, 20.0, 100.0, null);
        SplitBehaviorStrategy fallbackSplit = new SplitBehaviorStrategy();
        customSplitCarrier.setStrategy(fallbackSplit);
        customSplitCarrier.takeDamage(customSplitCarrier.getMaxHealth() * 0.55);
        customSplitCarrier.update(0.05, highPlayer);
        List<Enemy> fallbackMinions = customSplitCarrier.consumeSpawnedMinions();
        assertEquals(2, fallbackMinions.size());
        assertEquals(customSplitCarrier.getMaxHealth() * 0.5, fallbackMinions.getFirst().getMaxHealth(), 1e-6,
                "Bản thể phân thân ở độ khó Ác Mộng phải có máu đúng bằng 50% máu cha, không bị nhân lặp hệ số độ khó");

        // Kiểm tra Player.healFull() xóa làm chậm và WorldGraph.transition() reset vận tốc rơi vy
        highPlayer.applySlow(0.5, 3.0);
        assertTrue(highPlayer.isSlowed());
        highPlayer.healFull();
        assertFalse(highPlayer.isSlowed(), "healFull() khi qua màn phải xóa sạch hiệu ứng làm chậm còn tồn đọng");

        WorldGraph graph = WorldGraph.loadDefaultHustCampus(new RoomLoader());
        graph.setCurrentRoom("parabol_gate_year1", highPlayer);
        for (Enemy e : graph.getCurrentRoom().getEnemies()) {
            e.takeDamage(9999.0);
        }
        highPlayer.setVy(420.0);
        highPlayer.setOnGround(false);
        assertTrue(graph.transition(EdgeDirection.RIGHT, highPlayer));
        assertEquals(0.0, highPlayer.getVy(), 1e-6, "Chuyển sang phòng bên cạnh phải reset vận tốc dọc vy = 0");
        assertTrue(highPlayer.isOnGround(), "Đặt nhân vật lên mặt đất phòng mới phải đồng bộ onGround = true");
    }
}
