package org.example.hustler.entity.enemy;

import javafx.geometry.Rectangle2D;
import org.example.hustler.combat.Combatable;
import org.example.hustler.combat.Hitbox;
import org.example.hustler.combat.InfiniteLoopZone;
import org.example.hustler.combat.Projectile;
import org.example.hustler.core.GameLoop;
import org.example.hustler.core.GameSettings;
import org.example.hustler.data.RoomLoader;
import org.example.hustler.entity.Interactable;
import org.example.hustler.entity.Player;
import org.example.hustler.entity.npc.NPC;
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
 * Unit Test kiểm thử toàn diện hệ thống Vật Lý Bục Nhảy, AI Chiến Thuật Gốc, Lính Gác Cận Chiến và Luồng Chuyển Màn WorldGraph.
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
    @DisplayName("EnemyFactory tạo đúng instance cho Quái thường, Lính Gác, Boss phụ và 4 Boss màn chơi riêng biệt")
    void testEnemyFactoryCreatesCorrectInstances() {
        Enemy fGrade = EnemyFactory.createEnemy("DIEM_F", 100, 150);
        Enemy failedCourse = EnemyFactory.createEnemy("TRUOT_MON", 200, 250);
        Enemy guardMinion = EnemyFactory.createEnemy("LINH_GAC", 300, 350);
        Enemy diveGuard = EnemyFactory.createEnemy("LINH_BAY_GIAI_TICH", 320, 250);
        Enemy bomberGuard = EnemyFactory.createEnemy("LINH_CAM_TU", 340, 350);
        Enemy slowAuraGuard = EnemyFactory.createEnemy("LINH_LAM_CHAM", 360, 350);
        Enemy healerGuard = EnemyFactory.createEnemy("LINH_HO_VE", 380, 350);
        Enemy midtermSubBoss = EnemyFactory.createEnemy("BOSS_GIUA_KY", 600, 400);
        Enemy derivativeSubBoss = EnemyFactory.createEnemy("BOSS_PHU_DAO_HAM", 620, 400);
        Enemy recursiveSubBoss = EnemyFactory.createEnemy("BOSS_PHU_DE_QUY", 640, 400);
        Enemy bugTarget = EnemyFactory.createEnemy("DEADLINE_BUG", 660, 400);
        Enemy pointerNode = EnemyFactory.createEnemy("CON_TRO", 680, 400);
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
        assertInstanceOf(CalculusDiveGuardEnemy.class, diveGuard);
        assertInstanceOf(BomberGuardEnemy.class, bomberGuard);
        assertInstanceOf(SlowAuraGuardEnemy.class, slowAuraGuard);
        assertInstanceOf(HealerGuardEnemy.class, healerGuard);

        assertInstanceOf(MidtermSubBoss.class, midtermSubBoss);
        assertInstanceOf(DerivativeSubBoss.class, derivativeSubBoss);
        assertInstanceOf(RecursiveSubBoss.class, recursiveSubBoss);
        assertInstanceOf(BugTargetEnemy.class, bugTarget);
        assertInstanceOf(PointerNodeEnemy.class, pointerNode);

        assertInstanceOf(AlgebraBoss.class, algebraBoss);
        assertInstanceOf(CalculusBoss.class, calculusBoss);
        assertInstanceOf(DsaBoss.class, dsaBoss);
        assertInstanceOf(CourseBoss.class, osBoss);
        assertInstanceOf(ThesisBoss.class, thesisBoss);

        assertTrue(guardMinion.getSpeed() <= 90.0 && guardMinion.getSpeed() < CourseBoss.FAST_BOSS_MIN_SPEED,
                "Tốc độ di chuyển của Lính Gác đi bộ Màn 1 phải vừa phải và nhỏ hơn tốc độ Boss");

        assertTrue(algebraBoss.getMaxHealth() >= 650.0);
        assertTrue(dsaBoss.getMaxHealth() >= 900.0);
        assertTrue(thesisBoss.getMaxHealth() >= 1300.0);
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

        boss.update(2.5, rangedPlayer);
        assertTrue(boss.consumeSpawnedProjectiles().isEmpty(),
                "Chưa đủ 3.0 giây giãn cách đánh xa thì DesperateAttackStrategy chưa bắn");

        boss.update(0.6, rangedPlayer);
        List<Projectile> radialBullets = boss.consumeSpawnedProjectiles();
        assertEquals(6, radialBullets.size(), "Khi đủ 3.0s và khoảng cách >= ~1/5 màn hình (280px), DesperateAttackStrategy bắn đúng 1 chu kỳ 6 tia");
        assertTrue(radialBullets.getFirst().getStunDuration() > 0, "Đạn đánh xa của Boss Phase 3 phải gây choáng khi trúng");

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
        Platform centerPlatform = new Platform(460, room.getGroundY() - 200, 360, 22, "Bục Giảng Trung Tâm");
        room.addPlatform(centerPlatform);

        Player playerBelow = new Player(640 - 22, room.getGroundY() - 68);
        playerBelow.setGravityEnabled(true);
        playerBelow.setOnGround(true);
        room.setPlayer(playerBelow);

        AlgebraBoss bossOnPlatform = new AlgebraBoss(640 - CourseBoss.DEFAULT_WIDTH * 0.5,
                centerPlatform.getY() - CourseBoss.DEFAULT_HEIGHT);
        room.addEnemy(bossOnPlatform);

        room.update(0.016);
        double initialPlayerHp = playerBelow.getHealth();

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

        Room lowPlatformRoom = new Room("low_platform_jump_test", "Phòng Test Nhảy Bục Thấp Gần");
        Platform lowPlatform = new Platform(300, lowPlatformRoom.getGroundY() - 190, 340, 22, "Bục Tầng 1 Thấp");
        lowPlatformRoom.addPlatform(lowPlatform);

        Player playerOnLowPlatform = new Player(450, lowPlatform.getY() - 68);
        playerOnLowPlatform.setGravityEnabled(true);
        playerOnLowPlatform.setOnGround(true);
        lowPlatformRoom.setPlayer(playerOnLowPlatform);

        GuardMinionEnemy lowGuard = new GuardMinionEnemy(340, lowPlatformRoom.getGroundY() - GuardMinionEnemy.DEFAULT_HEIGHT);
        MidtermSubBoss lowSubBoss = new MidtermSubBoss(360, lowPlatformRoom.getGroundY() - MidtermSubBoss.DEFAULT_HEIGHT);
        AlgebraBoss lowMainBoss = new AlgebraBoss(380, lowPlatformRoom.getGroundY() - CourseBoss.DEFAULT_HEIGHT);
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
        assertTrue(guardLandedLow, "Lính Gác phải nhảy lên được bục thấp gần nó");
        assertTrue(subBossLandedLow, "Boss phụ phải nhảy lên được bục thấp gần nó");
        assertTrue(mainBossLandedLow, "Boss chính phải nhảy lên được bục thấp gần nó");

        Room highOnlyRoom = new Room("high_platform_no_direct_jump_test", "Phòng Test Không Nhảy Thẳng Lên Bục Cao Nhất");
        Platform highestPlatform = new Platform(460, highOnlyRoom.getGroundY() - 360, 360, 22, "Bục Trung Tâm Cao Nhất");
        highOnlyRoom.addPlatform(highestPlatform);

        Player playerOnHighest = new Player(620, highestPlatform.getY() - 68);
        playerOnHighest.setGravityEnabled(true);
        playerOnHighest.setOnGround(true);
        highOnlyRoom.setPlayer(playerOnHighest);

        GuardMinionEnemy groundGuardUnderHigh = new GuardMinionEnemy(560, highOnlyRoom.getGroundY() - GuardMinionEnemy.DEFAULT_HEIGHT);
        MidtermSubBoss groundSubBossUnderHigh = new MidtermSubBoss(540, highOnlyRoom.getGroundY() - MidtermSubBoss.DEFAULT_HEIGHT);
        AlgebraBoss groundBossUnderHigh = new AlgebraBoss(520, highOnlyRoom.getGroundY() - CourseBoss.DEFAULT_HEIGHT);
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
    @DisplayName("Màn 1 (Đại Số): Vùng Ma Trận làm chậm kèm tia Laser quét qua bục nhảy và phá bất tử khi hạ Boss phụ")
    void testBossSlowZoneDoubledRadiusAndNoMovementInterruption() throws IOException {
        assertEquals(184.0, CourseBoss.SUPPORT_SLOW_ZONE_RADIUS, 1e-6);
        assertEquals(170.0, DsaPhaseStrategy.PHASE_1_SLOW_ZONE_RADIUS, 1e-6);
        assertEquals(210.0, DsaPhaseStrategy.PHASE_2_SLOW_ZONE_RADIUS, 1e-6);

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

        for (int i = 0; i < 7; i++) {
            d3Room.update(1.0);
        }
        assertTrue(d3Room.getLoopZones().isEmpty());

        d3Room.update(1.1);
        assertFalse(d3Room.getLoopZones().isEmpty());
        assertFalse(d3Room.getHazards().isEmpty(), "Màn 1 phải xuất hiện kèm 1 tia Laser Ma Trận quét qua bục nhảy");
        InfiniteLoopZone supportZone = d3Room.getLoopZones().getFirst();
        assertEquals(184.0, supportZone.getRadius(), 1e-6);
        assertEquals(0.0, supportZone.getRootDuration(), 1e-6);

        Player edgePlayer = new Player(supportZone.getCenterX() + 140.0, d3Room.getGroundY() - 68);
        edgePlayer.setGravityEnabled(true);
        edgePlayer.setOnGround(true);
        d3Room.setPlayer(edgePlayer);
        d3Room.update(0.05);

        assertTrue(edgePlayer.isSlowed());
        assertFalse(edgePlayer.isRooted());

        double xBefore = edgePlayer.getX();
        edgePlayer.setVx(edgePlayer.getBaseSpeed());
        edgePlayer.update(0.1, d3Room.getPlatforms(), d3Room.getGroundY());
        assertTrue(edgePlayer.getX() > xBefore);

        subBoss.takeDamage(subBoss.getMaxHealth() + 100.0);
        assertFalse(mainBoss.isInvulnerableUntilMinionsSpawned());
        d3Room.update(0.05);
        assertEquals(1, mainBoss.getSummonedGuardCount());
        for (int i = 0; i < 30; i++) {
            d3Room.update(1.0);
        }
        long aliveGuardsInRoom = d3Room.getEnemies().stream()
                .filter(e -> e instanceof GuardMinionEnemy && !e.isDead() && e.isActive())
                .count();
        assertTrue(aliveGuardsInRoom <= CourseBoss.MAX_ACTIVE_GUARDS);
    }

    @Test
    @DisplayName("Chiêu triệu hồi Lính Gác kích hoạt ngay khi vào trận, giới hạn tối đa 3/5 con đang sống, chỉ bù quân sau 18s hồi chiêu và không nhân bản khi người chơi bắn đạn")
    void testBossAndSubBossSummonGuardSquadCappedNoUnlimitedSpawnAndNoProjectileDuplication() {
        Player farPlayer = new Player(1700, 852);
        MidtermSubBoss subBoss = new MidtermSubBoss(600, 838);
        AlgebraBoss mainBoss = new AlgebraBoss(600, 808);

        assertEquals(18.0, MidtermSubBoss.BASE_GUARD_SUMMON_COOLDOWN, 1e-6);
        assertEquals(3, MidtermSubBoss.GUARD_SQUAD_SIZE);
        assertEquals(3, MidtermSubBoss.MAX_ACTIVE_GUARDS);
        assertEquals(18.0, CourseBoss.BASE_GUARD_SUMMON_COOLDOWN, 1e-6);
        assertEquals(5, CourseBoss.GUARD_SQUAD_SIZE);
        assertEquals(5, CourseBoss.MAX_ACTIVE_GUARDS);

        subBoss.update(0.1, farPlayer);
        assertEquals(1, subBoss.getSummonedGuardCount());
        List<Enemy> subWave = new ArrayList<>(subBoss.consumeSpawnedMinions());

        subBoss.update(0.8, farPlayer);
        assertEquals(1, subBoss.getSummonedGuardCount());

        subBoss.update(0.1, farPlayer);
        assertEquals(2, subBoss.getSummonedGuardCount());
        subWave.addAll(subBoss.consumeSpawnedMinions());

        subBoss.update(1.0, farPlayer);
        assertEquals(3, subBoss.getSummonedGuardCount());
        subWave.addAll(subBoss.consumeSpawnedMinions());
        assertEquals(3, subBoss.getActiveGuardCount());

        for (int sec = 0; sec < 40; sec++) {
            subBoss.update(1.0, farPlayer);
        }
        assertEquals(3, subBoss.getSummonedGuardCount());
        assertTrue(subBoss.consumeSpawnedMinions().isEmpty());

        subWave.getFirst().takeDamage(999.0);
        assertEquals(2, subBoss.getActiveGuardCount());
        subBoss.update(0.2, farPlayer);
        assertEquals(4, subBoss.getSummonedGuardCount());
        assertEquals(3, subBoss.getActiveGuardCount());
        subBoss.update(5.0, farPlayer);
        assertEquals(4, subBoss.getSummonedGuardCount());

        mainBoss.update(0.1, farPlayer);
        assertEquals(1, mainBoss.getSummonedGuardCount());
        mainBoss.update(0.9, farPlayer);
        assertEquals(2, mainBoss.getSummonedGuardCount());
        mainBoss.update(1.0, farPlayer);
        assertEquals(3, mainBoss.getSummonedGuardCount());
        mainBoss.update(1.0, farPlayer);
        assertEquals(4, mainBoss.getSummonedGuardCount());
        mainBoss.update(1.0, farPlayer);
        assertEquals(5, mainBoss.getSummonedGuardCount());
        List<Enemy> spawnedGuards = mainBoss.consumeSpawnedMinions();
        assertEquals(5, spawnedGuards.size());
        assertInstanceOf(GuardMinionEnemy.class, spawnedGuards.getFirst());

        spawnedGuards.get(0).takeDamage(999.0);
        spawnedGuards.get(1).takeDamage(999.0);
        assertEquals(3, mainBoss.getActiveGuardCount());

        mainBoss.update(13.8, farPlayer);
        assertEquals(5, mainBoss.getSummonedGuardCount());

        mainBoss.update(0.2, farPlayer);
        assertEquals(6, mainBoss.getSummonedGuardCount());
        assertEquals(4, mainBoss.getActiveGuardCount());

        mainBoss.update(1.0, farPlayer);
        assertEquals(7, mainBoss.getSummonedGuardCount());
        assertEquals(5, mainBoss.getActiveGuardCount());

        mainBoss.update(5.0, farPlayer);
        assertEquals(7, mainBoss.getSummonedGuardCount());

        Room combatRoom = new Room("projectile_no_dup_test", "Phòng Test Không Nhân Bản Lính Gác Khi Bắn Đạn");
        Player shooter = new Player(150, combatRoom.getGroundY() - 68);
        combatRoom.setPlayer(shooter);
        AlgebraBoss roomBoss = new AlgebraBoss(1020, combatRoom.getGroundY() - CourseBoss.DEFAULT_HEIGHT);
        combatRoom.addEnemy(roomBoss);

        for (int frame = 0; frame < 360; frame++) {
            if (frame % 8 == 0) {
                combatRoom.addProjectile(new Projectile(shooter.getCenterX(), shooter.getY() - 20, 0.0, -300.0, 15.0, false));
            }
            combatRoom.update(1.0 / 60.0);
        }
        List<Enemy> roomEnemies = combatRoom.getEnemies();
        Set<Enemy> uniqueRefs = new HashSet<>(roomEnemies);
        assertEquals(uniqueRefs.size(), roomEnemies.size());
        long roomGuardCount = roomEnemies.stream().filter(e -> e instanceof GuardMinionEnemy).count();
        assertEquals(CourseBoss.MAX_ACTIVE_GUARDS, roomGuardCount);

        GuardMinionEnemy activeSampleGuard = assertInstanceOf(GuardMinionEnemy.class, spawnedGuards.get(2));
        double distantX = (activeSampleGuard.getCenterX() > 960.0) ? 100.0 : 1800.0;
        Player distantPlayer = new Player(distantX, 852);
        activeSampleGuard.update(0.2, distantPlayer);
        assertFalse(activeSampleGuard.isEngagingTarget());
        assertTrue(Math.abs(activeSampleGuard.getVx()) > 0);

        Player intruder = new Player(activeSampleGuard.getX() + 80, activeSampleGuard.getY() - 20);
        activeSampleGuard.update(0.2, intruder);
        assertTrue(activeSampleGuard.isEngagingTarget());
    }

    @Test
    @DisplayName("Lính Gác di chuyển mượt với tốc độ vừa phải, tuyệt đối KHÔNG bị giật/kéo tức thời theo Boss khi Boss di chuyển hoặc dịch chuyển")
    void testGuardMinionModerateSpeedAndNoInstantSnapWhenBossMovesOrTeleports() {
        AlgebraBoss summonerBoss = new AlgebraBoss(420.0, 808.0);
        GuardMinionEnemy guard = new GuardMinionEnemy(320.0, 878.0, summonerBoss, -90.0, 920.0);
        Player distantPlayer = new Player(1820.0, 852.0);

        double dt = 1.0 / 60.0;
        double maxPatrolStep = guard.getSpeed() * GuardPatrolStrategy.PATROL_SPEED_MULTIPLIER * dt + 1e-6;
        double maxChaseStep = guard.getSpeed() * GuardPatrolStrategy.CHASE_SPEED_MULTIPLIER * dt + 1e-6;

        summonerBoss.setX(1730.0);

        double prevX = guard.getX();
        for (int frame = 0; frame < 60; frame++) {
            guard.update(dt, distantPlayer);
            double stepMoved = Math.abs(guard.getX() - prevX);
            assertTrue(stepMoved <= maxPatrolStep);
            prevX = guard.getX();
        }

        assertEquals(320.0 + guard.getSpeed() * GuardPatrolStrategy.PATROL_SPEED_MULTIPLIER, guard.getX(), 1.0);

        Player nearbyPlayer = new Player(guard.getX() + 180.0, 852.0);
        summonerBoss.setX(guard.getX() + 60.0);
        prevX = guard.getX();
        for (int frame = 0; frame < 30; frame++) {
            guard.update(dt, nearbyPlayer);
            double stepMoved = Math.abs(guard.getX() - prevX);
            assertTrue(stepMoved <= maxChaseStep);
            prevX = guard.getX();
        }
        assertTrue(Math.abs(guard.getVx()) < 95.0);
    }

    @Test
    @DisplayName("WideBarrageTeleportThresholdAction dự phòng (BOSS_HE_DIEU_HANH) vẫn hoạt động chuẩn ở HARD & NIGHTMARE")
    void testWideBarrageTeleportFallbackActionOnHardAndNightmare() {
        GameSettings.setDifficulty(GameSettings.Difficulty.HARD);
        Room osRoom = new Room("b1_os_year3_boss_test", "Test Boss Hệ Điều Hành", 3, 1920.0, 1080.0);
        Player leftPlayer = new Player(260.0, osRoom.getGroundY() - 68.0);
        osRoom.setPlayer(leftPlayer);

        CourseBoss osBoss = (CourseBoss) EnemyFactory.createEnemy("BOSS_HE_DIEU_HANH", 680.0, osRoom.getGroundY() - CourseBoss.DEFAULT_HEIGHT);
        osRoom.addEnemy(osBoss);

        osBoss.takeDamage(osBoss.getMaxHealth() * 0.40);
        assertEquals(0, osBoss.getTeleportCount());
        assertFalse(osBoss.isGuardSummoningHalted());

        osBoss.takeDamage(osBoss.getMaxHealth() * 0.15);
        assertEquals(1, osBoss.getTeleportCount());
        assertTrue(osBoss.isGuardSummoningHalted());

        double expectedRightEdgeX = 1920.0 - CourseBoss.TELEPORT_EDGE_MARGIN - osBoss.getWidth();
        assertEquals(expectedRightEdgeX, osBoss.getX(), 1e-6);

        osRoom.update(0.60);
        List<Projectile> hardBarrageShots = osRoom.getProjectiles();
        assertTrue(hardBarrageShots.size() >= CourseBoss.WIDE_BARRAGE_PRIMARY_PROJECTILE_COUNT);
        for (Projectile shot : hardBarrageShots) {
            assertEquals(0.0, shot.getStunDuration(), 1e-6);
        }

        GameSettings.setDifficulty(GameSettings.Difficulty.NIGHTMARE);
        CourseBoss nightmareOsBoss = (CourseBoss) EnemyFactory.createEnemy("BOSS_HE_DIEU_HANH", 800.0, 808.0);
        Player rightPlayer = new Player(1620.0, 852.0);
        nightmareOsBoss.update(0.05, rightPlayer);
        nightmareOsBoss.takeDamage(nightmareOsBoss.getMaxHealth() * 0.35);
        assertEquals(1, nightmareOsBoss.getTeleportCount());
        assertEquals(CourseBoss.TELEPORT_EDGE_MARGIN, nightmareOsBoss.getX(), 1e-6);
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
        assertTrue(boss.jump());
        assertTrue(boss.getVy() < 0);
        assertTrue(subBoss.jump());
        assertTrue(subBoss.getVy() < 0);

        Player nearMidPlayer = new Player(710, room.getGroundY() - 68);
        boss.update(6.2, nearMidPlayer);
        assertTrue(boss.consumeSpawnedProjectiles().isEmpty());

        Player closePlayer = new Player(boss.getX() + 50, room.getGroundY() - 68);
        double initialHp = closePlayer.getHealth();
        boss.update(1.0, closePlayer);
        assertTrue(closePlayer.getHealth() < initialHp);
        assertTrue(boss.isMeleeSmashing());
        assertFalse(closePlayer.isStunned());
        assertTrue(closePlayer.jump());

        DsaBoss periodicBoss = new DsaBoss(500, room.getGroundY() - CourseBoss.DEFAULT_HEIGHT, 1000.0, 24.0, 160.0);
        Player oneFifthScreenPlayer = new Player(835, room.getGroundY() - 68);

        periodicBoss.setSpeed(0.0);
        periodicBoss.update(2.5, oneFifthScreenPlayer);
        assertTrue(periodicBoss.consumeSpawnedProjectiles().isEmpty());

        periodicBoss.update(0.6, oneFifthScreenPlayer);
        List<Projectile> cycle1Shots = periodicBoss.consumeSpawnedProjectiles();
        assertEquals(1, cycle1Shots.size());

        periodicBoss.update(3.0, oneFifthScreenPlayer);
        assertEquals(1, periodicBoss.consumeSpawnedProjectiles().size());
        periodicBoss.update(3.0, oneFifthScreenPlayer);
        List<Projectile> cycle3Shots = periodicBoss.consumeSpawnedProjectiles();
        assertEquals(1, cycle3Shots.size());

        Projectile bossRangedShot = cycle3Shots.getFirst();
        assertEquals(CourseBoss.BOSS_RANGED_STUN_DURATION, bossRangedShot.getStunDuration(), 1e-6);

        Player hitPlayer = new Player(bossRangedShot.getX() - 4, bossRangedShot.getY() - 10);
        room.setPlayer(hitPlayer);
        room.addProjectile(bossRangedShot);
        assertFalse(hitPlayer.isStunned());
        room.update(0.01);
        assertTrue(hitPlayer.isStunned());
        assertFalse(hitPlayer.jump());
    }

    @Test
    @DisplayName("Cơ chế Boss bị Choáng (Stun) và Làm Chậm (Slow): miễn nhiễm khi đang bật khiên đầu trận, nhận đầy đủ hiệu ứng từ đòn Cận Chiến & Tầm Xa khi mất khiên")
    void testBossStunAndSlowMechanismsInCombat() {
        Room room = new Room("boss_cc_test", "Phòng Test Choáng & Làm Chậm Boss");
        Player player = new Player(300, room.getGroundY() - 68);
        room.setPlayer(player);

        AlgebraBoss mainBoss = new AlgebraBoss(1100, room.getGroundY() - CourseBoss.DEFAULT_HEIGHT, 1000.0, 24.0, 160.0);
        mainBoss.enableSpawnProtectionShield();
        room.addEnemy(mainBoss);
        MidtermSubBoss subBoss = mainBoss.getMidtermSubBoss();
        assertNotNull(subBoss);

        mainBoss.applyStun(0.6);
        mainBoss.applySlow(1.5, 0.5);
        assertFalse(mainBoss.isStunned());
        assertFalse(mainBoss.isSlowed());

        double subBaseSpeed = subBoss.getBaseSpeed();
        subBoss.applySlow(1.2, 0.5);
        assertTrue(subBoss.isSlowed());
        assertEquals(subBaseSpeed * 0.5, subBoss.getSpeed(), 1e-6);

        subBoss.applyStun(0.5);
        assertTrue(subBoss.isStunned());
        assertEquals(0.0, subBoss.getSpeed(), 1e-6);
        assertFalse(subBoss.jump());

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

        assertTrue(mainBoss.isSlowed());
        assertEquals(baseSpeed * GameLoop.PLAYER_BULLET_SLOW_FACTOR, mainBoss.getSpeed(), 1e-6);
        assertTrue(mainBoss.getPhaseStatusText().contains("BỊ LÀM CHẬM"));

        mainBoss.setOnGround(true);
        assertTrue(mainBoss.jump());
        assertEquals(CourseBoss.JUMP_VELOCITY * 0.85, mainBoss.getVy(), 1e-6);

        Rectangle2D meleeHitbox = mainBoss.getBounds();
        room.applyPlayerMeleeHitbox(meleeHitbox, GameLoop.PLAYER_MELEE_DAMAGE, GameLoop.PLAYER_MELEE_BOSS_STUN_DURATION);

        assertTrue(mainBoss.isStunned());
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
    @DisplayName("Thanh cài đặt độ khó 4 mức (Dễ - Bình Thường - Khó - Ác Mộng), giảm thời gian cảnh báo ở 2 mức khó cao nhất và tách sát thương Cận Chiến / Tầm Xa")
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
        assertTrue(GameSettings.isHighDifficulty());
        assertTrue(GameSettings.getTelegraphDurationMultiplier() < 1.0,
                "Ở độ khó cao nhất, thời gian cảnh báo (telegraph) phải giảm rõ rệt");
        boss.applyDifficultySettings();
        assertEquals(1650.0, boss.getMaxHealth(), 1e-6);

        boss.update(5.0, player);
        List<Enemy> spawned = boss.consumeSpawnedMinions();
        assertEquals(CourseBoss.GUARD_SQUAD_SIZE, spawned.size());
        assertTrue(spawned.stream().allMatch(m -> m instanceof BomberGuardEnemy),
                "Màn 3 (CTDL&GT) Boss chỉ triệu hồi đội 5 Lính Cảm Tử riêng theo màn, không sinh quái tạp nham");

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
    @DisplayName("Đồng bộ toàn bộ 6 map JSON trong WorldGraph với đúng 4 màn Boss phân hóa riêng biệt và hành lang thử thách Lính Gác B1")
    void testAllDefaultCampusRoomsLoadSynchronizedAndHaveValidBossMechanics() throws IOException {
        RoomLoader loader = new RoomLoader();
        WorldGraph graph = WorldGraph.loadDefaultHustCampus(loader);
        Map<String, Room> nodes = graph.getNodes();
        assertEquals(6, nodes.size(), "Chiến dịch HUST phải nạp đầy đủ chuỗi 6 phòng");

        for (Room room : nodes.values()) {
            assertTrue(room.getWidth() >= Room.DEFAULT_ROOM_WIDTH);
            assertTrue(room.getHeight() >= Room.DEFAULT_ROOM_HEIGHT);
            assertFalse(room.getPlatforms().isEmpty(), "Mỗi phòng phải có bục địa hình");
            assertFalse(room.getNpcs().isEmpty(), "Mỗi phòng phải có NPC hướng dẫn");

            for (Map.Entry<EdgeDirection, String> edge : room.getNeighbors().entrySet()) {
                Room targetRoom = graph.getRoom(edge.getValue());
                assertNotNull(targetRoom);
                assertEquals(room.getId(), targetRoom.getNeighbor(edge.getKey().opposite()),
                        "Liên kết giữa " + room.getId() + " và " + targetRoom.getId() + " phải đối xứng 2 chiều");
            }

            for (NPC npc : room.getNpcs()) {
                assertInstanceOf(Interactable.class, npc);
                String idlePrompt = npc.interact(false);
                assertFalse(idlePrompt.contains("trên 5 quái"));
            }
        }

        // Màn 1: Đại Số Tuyến Tính
        Room algebraRoom = graph.getRoom("d3_algebra_year1");
        AlgebraBoss algebraBoss = algebraRoom.getEnemies().stream()
                .filter(e -> e instanceof AlgebraBoss).map(e -> (AlgebraBoss) e).findFirst().orElseThrow();
        assertTrue(algebraBoss.isInvulnerableUntilMinionsSpawned());
        assertNotNull(algebraBoss.getMidtermSubBoss());

        // Màn 2: Giải Tích 1 (Boss phụ Đạo Hàm Gia Tốc)
        Room calculusRoom = graph.getRoom("d5_calculus_year1");
        CalculusBoss calculusBoss = calculusRoom.getEnemies().stream()
                .filter(e -> e instanceof CalculusBoss).map(e -> (CalculusBoss) e).findFirst().orElseThrow();
        assertTrue(calculusBoss.isInvulnerableUntilMinionsSpawned());
        assertInstanceOf(DerivativeSubBoss.class, calculusBoss.getMidtermSubBoss());

        // Màn 3: CTDL & GT (Boss phụ Phân Thân Đệ Quy)
        Room dsaRoom = graph.getRoom("d9_dsa_year2");
        DsaBoss dsaBoss = dsaRoom.getEnemies().stream()
                .filter(e -> e instanceof DsaBoss).map(e -> (DsaBoss) e).findFirst().orElseThrow();
        assertTrue(dsaBoss.isInvulnerableUntilMinionsSpawned());
        assertInstanceOf(RecursiveSubBoss.class, dsaBoss.getMidtermSubBoss());

        // Phòng chuyển tiếp B1: Thử thách đội hình Lính Gác (không có CourseBoss để giữ chuẩn 4 trận Boss riêng biệt)
        Room b1Room = graph.getRoom("b1_os_year3");
        assertTrue(b1Room.getEnemies().stream().noneMatch(e -> e instanceof CourseBoss),
                "b1_os_year3 là hành lang thử thách Lính Gác nối giữa Màn 3 và Màn 4");
        assertEquals(4, b1Room.getEnemies().size());

        // Màn 4: Trùm Cuối Đồ Án Tốt Nghiệp (KHÔNG bất tử ngay từ đầu, bật Khiên Deadline định kỳ 15s)
        Room thesisRoom = graph.getRoom("c1_thesis_year4");
        ThesisBoss thesisBoss = thesisRoom.getEnemies().stream()
                .filter(e -> e instanceof ThesisBoss).map(e -> (ThesisBoss) e).findFirst().orElseThrow();
        assertFalse(thesisBoss.isInvulnerableUntilMinionsSpawned(),
                "Trùm Cuối Màn 4 KHÔNG bất tử từ đầu mà kích hoạt Khiên Deadline định kỳ mỗi 15 giây");
    }

    @Test
    @DisplayName("Quái mặt đất (BasicEnemy, FailedCourseEnemy) có trọng lực PlatformEnemy, không nhân đôi hệ số độ khó khi phân thân và làm sạch trạng thái Player khi qua Map")
    void testGroundEnemiesHaveGravitySplitCleanlyUnderDifficultyAndPlayerStateResetsOnTransition() throws IOException {
        Room room = new Room("ground_physics_sync_test", "Phòng Test Đồng Bộ Trọng Lực Quái Mặt Đất");
        Platform highPlatform = new Platform(520, room.getGroundY() - 320, 360, 22, "Bục Cao");
        room.addPlatform(highPlatform);

        Player highPlayer = new Player(660, highPlatform.getY() - 68);
        highPlayer.setGravityEnabled(true);
        highPlayer.setOnGround(true);
        room.setPlayer(highPlayer);

        BasicEnemy deadlineEnemy = (BasicEnemy) EnemyFactory.createEnemy("DEADLINE", 320, 420);
        FailedCourseEnemy failedCourseEnemy = (FailedCourseEnemy) EnemyFactory.createEnemy("TRUOT_MON", 380, 420);
        assertInstanceOf(PlatformEnemy.class, deadlineEnemy);
        assertInstanceOf(PlatformEnemy.class, failedCourseEnemy);

        room.addEnemy(deadlineEnemy);
        room.addEnemy(failedCourseEnemy);
        for (int frame = 0; frame < 90; frame++) {
            room.update(1.0 / 60.0);
        }
        assertEquals(room.getGroundY() - deadlineEnemy.getHeight(), deadlineEnemy.getY(), 1.0);
        assertEquals(room.getGroundY() - failedCourseEnemy.getHeight(), failedCourseEnemy.getY(), 1.0);

        GameSettings.setDifficulty(GameSettings.Difficulty.NIGHTMARE);
        BasicEnemy customSplitCarrier = new BasicEnemy("Quái Thử Phân Thân", 400, 500, 44, 44, 100.0, 20.0, 100.0, null, "E");
        SplitBehaviorStrategy fallbackSplit = new SplitBehaviorStrategy();
        customSplitCarrier.setStrategy(fallbackSplit);
        customSplitCarrier.takeDamage(customSplitCarrier.getMaxHealth() * 0.55);
        customSplitCarrier.update(0.05, highPlayer);
        List<Enemy> fallbackMinions = customSplitCarrier.consumeSpawnedMinions();
        assertEquals(2, fallbackMinions.size());
        assertEquals(customSplitCarrier.getMaxHealth() * 0.5, fallbackMinions.getFirst().getMaxHealth(), 1e-6);

        highPlayer.applySlow(3.0, 0.5);
        highPlayer.applyKnockback(500.0, 0.0, 0.4);
        assertTrue(highPlayer.isSlowed());
        assertTrue(highPlayer.isKnockedBack());
        highPlayer.healFull();
        assertFalse(highPlayer.isSlowed());
        assertFalse(highPlayer.isKnockedBack(), "healFull() khi qua màn phải xóa sạch cả hiệu ứng đẩy lùi");

        WorldGraph graph = WorldGraph.loadDefaultHustCampus(new RoomLoader());
        graph.setCurrentRoom("parabol_gate_year1", highPlayer);
        for (Enemy e : graph.getCurrentRoom().getEnemies()) {
            e.takeDamage(9999.0);
        }
        highPlayer.setVy(420.0);
        highPlayer.setOnGround(false);
        assertTrue(graph.transition(EdgeDirection.RIGHT, highPlayer));
        assertEquals(0.0, highPlayer.getVy(), 1e-6);
        assertTrue(highPlayer.isOnGround());
    }

    @Test
    @DisplayName("Chuẩn tích hợp v2.1: Combatable, Hitbox, thứ tự applySlow(duration, factor), onDeathListener và alias TV5 + mặc định 1280x720")
    void testArchitectureV21ContractsAliasesAndDefaultResolution() {
        Room defaultRoom = new Room("default_1280_test", "Phòng chuẩn 1280x720");
        assertEquals(1280.0, defaultRoom.getWidth(), 1e-6);
        assertEquals(720.0, defaultRoom.getHeight(), 1e-6);
        assertEquals(620.0, defaultRoom.getGroundY(), 1e-6);

        assertInstanceOf(FGradeEnemy.class, EnemyFactory.createEnemy("DiemF", 100, 200));
        assertInstanceOf(FailedCourseEnemy.class, EnemyFactory.createEnemy("TruotMon", 150, 200));
        assertInstanceOf(AlgebraBoss.class, EnemyFactory.createEnemy("BossDaiSo", 200, 200));
        assertInstanceOf(CalculusBoss.class, EnemyFactory.createEnemy("BossGiaiTich", 250, 200));
        assertInstanceOf(DsaBoss.class, EnemyFactory.createEnemy("BossCTDLGT", 300, 200));
        assertInstanceOf(ThesisBoss.class, EnemyFactory.createEnemy("ThesisBoss", 350, 200));

        Player player = new Player(100, 500);
        Enemy enemy = EnemyFactory.createEnemy("DiemF", 120, 510);
        assertInstanceOf(Combatable.class, player);
        assertInstanceOf(Combatable.class, enemy);

        Hitbox playerBox = player.getHitbox();
        Hitbox enemyBox = enemy.getHitbox();
        assertTrue(playerBox.intersects(enemyBox));

        double baseEnemySpeed = enemy.getBaseSpeed();
        enemy.applySlow(2.0, 0.5);
        assertTrue(enemy.isSlowed());
        assertEquals(baseEnemySpeed * 0.5, enemy.getSpeed(), 1e-6);

        int[] deathCount = {0};
        enemy.setOnDeathListener(dead -> deathCount[0]++);
        double dealt = enemy.takeDamage(25.0, 120.0, -40.0);
        assertEquals(25.0, dealt, 1e-6);
        assertTrue(enemy.isAlive());
        assertEquals(0, deathCount[0]);

        double lethal = enemy.takeDamage(999.0, 0.0, 0.0);
        assertTrue(lethal > 0.0);
        assertFalse(enemy.isAlive());
        assertEquals(1, deathCount[0], "Hook onDeathListener phải kích hoạt đúng 1 lần khi quái bị hạ");

        // Đánh thêm khi đã chết không được gọi lại onDeathListener
        assertEquals(0.0, enemy.takeDamage(50.0, 0.0, 0.0), 1e-6);
        assertEquals(1, deathCount[0]);

        // Boss có khiên bảo vệ -> isInvincible() == true và takeDamage trả về 0
        AlgebraBoss shieldedBoss = new AlgebraBoss(600, 500);
        shieldedBoss.enableSpawnProtectionShield();
        assertTrue(shieldedBoss.isInvincible());
        assertEquals(0.0, shieldedBoss.takeDamage(100.0, 0.0, 0.0), 1e-6);
    }
}
