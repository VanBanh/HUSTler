package org.example.hustler.entity.enemy;

import javafx.geometry.Rectangle2D;
import org.example.hustler.combat.Projectile;
import org.example.hustler.core.GameLoop;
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
 * Unit Test kiểm thử toàn diện cơ chế Boss trên nhánh {@code feature/enemy-ai-bosses2}:
 * <ul>
 *   <li>Factory Pattern ({@link EnemyFactory}): Khởi tạo đúng Quái Điểm F, Trượt Môn, Boss phụ Kỳ Thi Giữa Kỳ và Boss các môn học.</li>
 *   <li>Cơ chế Boss kiểu Bleach vs Naruto:
 *     <ul>
 *       <li>Boss được tăng thêm máu, tốc độ chạy nhanh vừa phải, có thể nhảy lên bục địa hình.</li>
 *       <li>Boss chính bất tử khi vào trận, triệu hồi Boss phụ yếu hơn ("Kỳ Thi Giữa Kỳ" - {@link MidtermSubBoss}) để đánh với người chơi.</li>
 *       <li>Trong lúc Boss phụ giao chiến, Boss chính đứng hỗ trợ tung đòn khống chế (khóa chân / làm chậm).</li>
 *       <li>Ngay khi Boss phụ bị đánh bại, Boss chính mất bất tử và trực tiếp lao vào tấn công.</li>
 *       <li>Khi người chơi bị Boss đánh trúng (cả đòn cận chiến lẫn đạn tầm xa), người chơi bị <b>choáng nhẹ</b> ({@link Player#isStunned()}).</li>
 *       <li><b>Cơ chế Boss Bị Choáng (Stun) &amp; Bị Làm Chậm (Slow)</b>: Boss phụ và Boss chính (sau khi mất khiên bất tử)
 *           có thể bị choáng bởi đòn cận chiến của người chơi và bị làm chậm bởi đạn tầm xa của người chơi.</li>
 *       <li>Các Boss ưu tiên áp sát tấn công tầm gần và chỉ tấn công tầm xa khi khoảng cách đủ lớn.</li>
 *     </ul>
 *   </li>
 *   <li>Thanh Cài Đặt Độ Khó 4 mức ({@link GameSettings}): <b>Dễ — Bình Thường — Khó — Ác Mộng</b>;
 *       ở mức <b>Ác Mộng</b> kích hoạt thêm cơ chế sinh quái nhỏ định kỳ như ở nhánh cũ.</li>
 *   <li>Sát thương người chơi: Đòn cận chiến (Chuột trái) có sát thương cao hơn hẳn đòn tầm xa (Chuột phải).</li>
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

        // Kiểm tra máu Boss đã được tăng thêm và tốc độ chạy giảm nhẹ ở mức cân bằng (205 - 255 px/s)
        assertTrue(algebraBoss.getMaxHealth() >= 650.0);
        assertTrue(dsaBoss.getMaxHealth() >= 900.0);
        assertTrue(dsaBoss.getSpeed() >= CourseBoss.FAST_BOSS_MIN_SPEED && dsaBoss.getSpeed() <= 260.0);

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
    @DisplayName("Boss môn học chuyển đổi 3 Phase và chỉ bắn tầm xa khi khoảng cách đủ lớn")
    void testCourseBossFastSpeedPhaseTransitionsAndRangedDistanceCheck() {
        DsaBoss boss = new DsaBoss(1200, 400, 1000.0, 25.0, 235.0);
        Player farPlayer = new Player(400, 450); // Khoảng cách ~800px (>= 380px)

        assertTrue(boss.getSpeed() >= CourseBoss.FAST_BOSS_MIN_SPEED,
                "Tốc độ di chuyển của Boss phải nhanh cơ động theo phong cách Bleach vs Naruto");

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

        // 4. Boss chính trực tiếp lao vào tấn công và có thể nhận sát thương
        double bossXBefore = mainBoss.getX();
        mainBoss.update(0.25, player);
        assertNotEquals(bossXBefore, mainBoss.getX(), "Boss chính phải trực tiếp di chuyển lao vào tấn công người chơi");

        mainBoss.takeDamage(150.0);
        assertEquals(fullBossHp - 150.0, mainBoss.getHealth(), 1e-6, "Sau khi Boss phụ bị hạ, Boss chính nhận sát thương bình thường");
    }

    @Test
    @DisplayName("Các Boss có thể nhảy, gây choáng nhẹ khi đánh trúng người chơi, ưu tiên cận chiến và CHỈ tấn công tầm xa khi khoảng cách đủ lớn")
    void testBossJumpLightStunMeleePriorityAndRangedOnlyAtLongDistance() {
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

        // Khi đã áp sát trong tầm cận chiến (<= 145px), Boss tung đòn cận chiến gây sát thương VÀ gây choáng nhẹ cho người chơi
        Player closePlayer = new Player(boss.getX() + 50, 840);
        double initialHp = closePlayer.getHealth();
        assertFalse(closePlayer.isStunned());
        boss.update(1.0, closePlayer);
        assertTrue(closePlayer.getHealth() < initialHp, "Boss phải đánh tầm gần gây sát thương khi áp sát người chơi");
        assertTrue(boss.isMeleeSmashing(), "Boss phải kích hoạt hoạt ảnh chém/đập tầm gần");
        assertTrue(closePlayer.isStunned(), "Người chơi phải bị choáng nhẹ khi bị Boss đánh trúng");
        assertFalse(closePlayer.jump(), "Khi đang bị choáng nhẹ, người chơi tạm thời không thể nhảy");

        // 3. Chỉ khi khoảng cách ĐỦ LỚN (>= 380px): Boss mới tung đòn tấn công tầm xa (đạn cũng có hiệu ứng choáng nhẹ)
        Player farPlayer = new Player(boss.getX() + 650, 840); // Khoảng cách ~650px (>= 380px)
        boss.update(2.6, farPlayer);
        List<Projectile> rangedProjectiles = boss.consumeSpawnedProjectiles();
        assertFalse(rangedProjectiles.isEmpty(),
                "Khi khoảng cách tới người chơi đủ lớn (>= 380px), Boss phải tung chiêu bắn đạn tầm xa");
        assertTrue(rangedProjectiles.get(0).getStunDuration() > 0, "Đạn của Boss cũng mang hiệu ứng gây choáng nhẹ khi trúng");
    }

    @Test
    @DisplayName("Cơ chế Boss bị Choáng (Stun) và Làm Chậm (Slow): miễn nhiễm khi đang bật khiên đầu trận, nhận đầy đủ hiệu ứng từ đòn Cận Chiến & Tầm Xa khi mất khiên")
    void testBossStunAndSlowMechanismsInCombat() {
        Room room = new Room("boss_cc_test", "Phòng Test Choáng & Làm Chậm Boss");
        Player player = new Player(300, room.getGroundY() - 68);
        room.setPlayer(player);

        DsaBoss mainBoss = new DsaBoss(1100, room.getGroundY() - CourseBoss.DEFAULT_HEIGHT, 1000.0, 24.0, 240.0);
        mainBoss.enableSpawnProtectionShield();
        room.addEnemy(mainBoss);
        MidtermSubBoss subBoss = mainBoss.getMidtermSubBoss();
        assertNotNull(subBoss);

        // 1. Khi Boss chính đang bật khiên bất tử (Boss phụ còn sống): Boss chính miễn nhiễm Choáng & Làm Chậm, nhưng Boss phụ bị dính bình thường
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

        // 2. Hạ gục Boss phụ -> Boss chính mất khiên bất tử, có thể bị Làm Chậm và Choáng bởi người chơi
        subBoss.takeDamage(subBoss.getMaxHealth() + 100.0);
        assertFalse(mainBoss.isInvulnerableUntilMinionsSpawned());

        // Đạn tầm xa của người chơi (Chuột phải / K) bắn trúng Boss chính -> gây Làm Chậm (Slow)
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
        assertTrue(mainBoss.getPhaseStatusText().contains("BỊ LÀM CHẬM"), "HUD Boss phải hiển thị trạng thái BỊ LÀM CHẬM");

        // Kiểm tra tốc độ nhảy giảm khi bị Làm Chậm
        mainBoss.setOnGround(true);
        assertTrue(mainBoss.jump());
        assertEquals(CourseBoss.JUMP_VELOCITY * 0.85, mainBoss.getVy(), 1e-6, "Lực nhảy của Boss giảm nhẹ khi đang bị Làm Chậm");

        // 3. Đòn chém cận chiến của người chơi (Chuột trái / J) trúng Boss chính -> gây Choáng (Stun)
        Rectangle2D meleeHitbox = mainBoss.getBounds();
        room.applyPlayerMeleeHitbox(meleeHitbox, GameLoop.PLAYER_MELEE_DAMAGE, GameLoop.PLAYER_MELEE_BOSS_STUN_DURATION);

        assertTrue(mainBoss.isStunned(), "Boss chính phải bị Choáng khi trúng đòn cận chiến của người chơi");
        assertEquals(0.0, mainBoss.getSpeed(), 1e-6, "Khi bị Choáng, tốc độ di chuyển của Boss bằng 0");
        assertTrue(mainBoss.getPhaseStatusText().contains("BỊ CHOÁNG"), "HUD Boss phải hiển thị trạng thái BỊ CHOÁNG");

        // Trong thời gian bị Choáng: Boss đứng khựng lại (không di chuyển ngang, không nhảy, không bắn đạn)
        Player farPlayer = new Player(250, room.getGroundY() - 68);
        double stunnedX = mainBoss.getX();
        mainBoss.setOnGround(true);
        assertFalse(mainBoss.jump(), "Boss đang bị Choáng không thể nhảy");
        mainBoss.update(0.20, farPlayer);
        assertEquals(stunnedX, mainBoss.getX(), 1e-6, "Boss đang bị Choáng không được di chuyển ngang");
        assertTrue(mainBoss.consumeSpawnedProjectiles().isEmpty(), "Boss đang bị Choáng không được tung đòn tấn công");

        // 4. Hết thời gian Choáng (nhưng vẫn trong thời gian kháng choáng liên hoàn): Boss tỉnh lại & di chuyển tiếp, chưa bị choáng chồng ngay lập tức
        mainBoss.update(0.35, farPlayer);
        assertFalse(mainBoss.isStunned(), "Boss phải hết Choáng sau khi hết thời gian hiệu lực");
        assertFalse(mainBoss.tryApplyHitStun(0.42, Room.DEFAULT_BOSS_STUN_RESISTANCE_COOLDOWN),
                "Kháng choáng ngắn hạn ngăn việc spam chém khóa cứng Boss vĩnh viễn");

        // Sau khi hết cả thời gian Làm Chậm và kháng choáng: Boss khôi phục 100% tốc độ gốc và có thể bị Choáng lại
        mainBoss.update(1.5, farPlayer);
        assertFalse(mainBoss.isSlowed(), "Boss hết hiệu ứng Làm Chậm sau khi hết thời gian");
        assertEquals(baseSpeed, mainBoss.getSpeed(), 1e-6, "Tốc độ Boss khôi phục về mặc định");
        assertTrue(mainBoss.tryApplyHitStun(0.42, Room.DEFAULT_BOSS_STUN_RESISTANCE_COOLDOWN),
                "Sau khi hết kháng choáng, Boss tiếp tục có thể bị làm Choáng bởi đòn cận chiến");
    }

    @Test
    @DisplayName("Thanh cài đặt độ khó 4 mức (Dễ - Bình Thường - Khó - Ác Mộng), ở mức Ác Mộng thêm cơ chế sinh quái nhỏ như nhánh cũ, và tách sát thương Cận Chiến / Tầm Xa")
    void testFourLevelDifficultyBarNightmareMinionSpawningAndPlayerAttackDamages() {
        // 1. Kiểm tra thanh 4 mức độ khó: EASY -> NORMAL -> HARD -> NIGHTMARE
        GameSettings.Difficulty[] barLevels = GameSettings.Difficulty.getBarLevels();
        assertEquals(4, barLevels.length, "Thanh cài đặt độ khó chỉ bao gồm đúng 4 mức độ");
        assertEquals(GameSettings.Difficulty.EASY, barLevels[0]);
        assertEquals(GameSettings.Difficulty.NORMAL, barLevels[1]);
        assertEquals(GameSettings.Difficulty.HARD, barLevels[2]);
        assertEquals(GameSettings.Difficulty.NIGHTMARE, barLevels[3]);

        DsaBoss boss = new DsaBoss(800, 808, 1000.0, 20.0, 235.0);
        Player player = new Player(400, 840);

        // Ở mức Bình Thường (NORMAL): Boss không tự đẻ thêm đàn quái nhỏ định kỳ
        GameSettings.setDifficulty(GameSettings.Difficulty.NORMAL);
        boss.update(3.0, player);
        assertEquals(0, boss.getNightmareMinionCount(), "Ở mức Bình Thường, Boss không sinh đàn quái nhỏ định kỳ");

        // Chuyển sang mức Ác Mộng (NIGHTMARE): Boss kích hoạt cơ chế sinh quái nhỏ định kỳ như ở nhánh cũ
        GameSettings.setDifficulty(GameSettings.Difficulty.NIGHTMARE);
        boss.applyDifficultySettings();
        assertTrue(GameSettings.isNightmareMinionSpawnEnabled(), "Mức Ác Mộng phải bật cơ chế sinh quái nhỏ từ Boss");
        assertEquals(1650.0, boss.getMaxHealth(), 1e-6);

        boss.update(2.0, player);
        assertTrue(boss.getNightmareMinionCount() >= 1, "Ở mức Ác Mộng, Boss phải tự động sinh thêm quái nhỏ như ở nhánh cũ");
        assertFalse(boss.consumeSpawnedMinions().isEmpty());

        // 2. Kiểm tra sát thương đòn cận chiến (Chuột trái) đã được tăng và sát thương đòn tầm xa (Chuột phải) đã được giảm
        assertTrue(GameLoop.PLAYER_MELEE_DAMAGE > 50.0, "Sát thương đòn cận chiến (Chuột trái) phải được tăng cao");
        assertTrue(GameLoop.PLAYER_BULLET_DAMAGE < 20.0, "Sát thương đòn tầm xa (Chuột phải) phải được giảm thấp");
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
