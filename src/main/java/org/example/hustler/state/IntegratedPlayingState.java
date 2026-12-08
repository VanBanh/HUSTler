package org.example.hustler.state;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import org.example.hustler.audio.SoundManager;
import org.example.hustler.combat.AttackHitbox;
import org.example.hustler.combat.AttackType;
import org.example.hustler.combat.CombatHazard;
import org.example.hustler.combat.CombatManager;
import org.example.hustler.combat.Combatable;
import org.example.hustler.combat.InfiniteLoopZone;
import org.example.hustler.combat.LaserSweepHazard;
import org.example.hustler.combat.Projectile;
import org.example.hustler.combat.RewindLoopZone;
import org.example.hustler.combat.ShockwaveHazard;
import org.example.hustler.core.GameSettings;
import org.example.hustler.entity.Player;
import org.example.hustler.entity.enemy.BugTargetEnemy;
import org.example.hustler.entity.enemy.CourseBoss;
import org.example.hustler.entity.enemy.DerivativeSubBoss;
import org.example.hustler.entity.enemy.Enemy;
import org.example.hustler.entity.enemy.EnemyFactory;
import org.example.hustler.entity.enemy.FGradeEnemy;
import org.example.hustler.entity.enemy.FailedCourseEnemy;
import org.example.hustler.entity.enemy.MidtermSubBoss;
import org.example.hustler.entity.enemy.MiniFailedCourseEnemy;
import org.example.hustler.entity.enemy.PlatformEnemy;
import org.example.hustler.entity.enemy.PointerNodeEnemy;
import org.example.hustler.entity.enemy.RecursiveSubBoss;
import org.example.hustler.graphics.AmbientWeatherRenderer;
import org.example.hustler.graphics.IntegratedSpriteRenderer;
import org.example.hustler.graphics.IntegratedWorldDecorationRenderer;
import org.example.hustler.graphics.VfxSpriteSet;
import org.example.hustler.item.BanhMiD3;
import org.example.hustler.item.ButChi2B;
import org.example.hustler.item.Item;
import org.example.hustler.item.ItemDropManager;
import org.example.hustler.item.LonBoHuc;
import org.example.hustler.item.TheSinhVien;
import org.example.hustler.ui.BossIntroBanner;
import org.example.hustler.ui.DamagePopup;
import org.example.hustler.ui.DialogueBox;
import org.example.hustler.ui.DialogueNode;
import org.example.hustler.ui.DialogueOption;
import org.example.hustler.ui.GameHUD;
import org.example.hustler.ui.StoryBanner;
import org.example.hustler.world.Platform;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Màn chơi chiến dịch tích hợp hoàn chỉnh của <b>HUSTler: Học Kỳ Cuối (The Last Semester)</b>.
 * <p>
 * Hợp nhất đầy đủ cả 4 phân hệ:
 * <ul>
 *   <li><b>TV2:</b> Nhân vật {@link Player} (Combo 3 đòn J, đá xoáy không trung, bắn Auto-Aim K, Dash L,
 *       Khiên 360° S, Bão Chậm U, Chưởng Choáng I), {@link CombatManager}, Kho đồ 6 ô + 4 vật phẩm HUST,
 *       {@link ItemDropManager}, {@link GameHUD}, {@link DamagePopup}.</li>
 *   <li><b>TV3:</b> Toàn bộ 6 Boss cốt truyện ({@code AlgebraBoss}, {@code CalculusBoss}, {@code DsaBoss},
 *       {@code DoubtBoss}, {@code PerfectionistBoss}, {@code ThesisBoss}), Quái/Lính Gác/Boss phụ,
 *       {@link EnemyFactory}, đạn/vùng khống chế/Hazard và độ khó 4 mức ({@link GameSettings}).</li>
 *   <li><b>TV4:</b> Bộ 13 Sprite nhân vật, 7 bộ Sprite Quái/Boss, 14 VFX Sprite Sheet thông qua
 *       {@link IntegratedSpriteRenderer} và hệ thống BGM/SFX {@link SoundManager}.</li>
 *   <li><b>TV5:</b> Chuỗi 11 bản đồ pixel art HUST, 11 Ký ức (Memory Relics), hệ thống hội thoại NPC,
 *       {@link StoryBanner}, {@link BossIntroBanner}, {@link ChapterTransitionState}, {@link AmbientWeatherRenderer},
 *       {@link OutroStoryState} và {@link GameOverState}.</li>
 * </ul>
 */
public class IntegratedPlayingState implements GameState {

    public static final double ROOM_WIDTH = 1280.0;
    public static final double ROOM_HEIGHT = 720.0;
    public static final double GROUND_Y = 620.0;

    // Tỷ lệ rơi vật phẩm thấp để giữ độ thử thách (Boss 40%, Boss phụ 20%, Quái thường 10%, Lính/Phân thân 5%, Bug/Con trỏ 0%)
    public static final double BOSS_DROP_CHANCE = 0.40;
    public static final double SUB_BOSS_DROP_CHANCE = 0.20;
    public static final double REGULAR_ENEMY_DROP_CHANCE = 0.10;
    public static final double MINION_DROP_CHANCE = 0.05;

    private static final List<String> CAMPAIGN_ORDER = List.of(
            "cong_parabol",
            "cantin_d3",
            "giang_duong_d3",
            "thu_vien_tqb",
            "phong_may_lab",
            "stadium_hust",
            "ktx_me_cung",
            "khuon_vien_c1",
            "phong_nghien_cuu",
            "giang_duong_b1",
            "hanh_lang_tot_nghiep"
    );

    private final GameStateManager gsm;
    private final ObjectMapper mapper = new ObjectMapper();
    private final Player player;
    private final GameHUD gameHud = new GameHUD();
    private final ItemDropManager itemDropManager = new ItemDropManager();
    private final IntegratedSpriteRenderer spriteRenderer = new IntegratedSpriteRenderer();
    private final DialogueBox dialogueBox = new DialogueBox();
    private final StoryBanner storyBanner = new StoryBanner();
    private final BossIntroBanner bossIntroBanner = new BossIntroBanner();

    private final Set<KeyCode> pressedKeys = new HashSet<>();
    private final Set<String> collectedRelics = new HashSet<>();
    private final Set<String> combatClearedRooms = new HashSet<>();
    private final Set<String> npcStoryFlags = new HashSet<>();
    private final Set<String> talkedNpcs = new HashSet<>();
    private final Set<String> shownChapterIntros = new HashSet<>();
    private final Set<String> shownTransitions = new HashSet<>();

    private final List<Platform> elevatedPlatforms = new ArrayList<>();
    private final List<Enemy> activeEnemies = new ArrayList<>();
    private final List<PendingWaveEnemy> pendingWaveEnemies = new ArrayList<>();
    private final List<Projectile> enemyProjectiles = new ArrayList<>();
    private final List<InfiniteLoopZone> loopZones = new ArrayList<>();
    private final List<CombatHazard> hazards = new ArrayList<>();
    private final List<DamagePopup> damagePopups = new ArrayList<>();

    private record PendingBossIntro(String chapterLabel, String bossTitle, String bossQuote, Color accentColor) {
    }

    private record PendingWaveEnemy(String type, double x, double y, double hpScale, int wave) {
    }

    private JsonNode currentRoom;
    private String currentRoomId = "cong_parabol";
    private int currentWaveNumber = 1;
    private int totalWavesInRoom = 1;
    private double animTime = 0.0;
    private double playerDropTimer = 0.0;
    private double promiseFlashTimer = -1.0;

    // Hàng đợi cốt truyện đầu mỗi màn (ngưng đọng thời gian cho tới khi đọc xong Banner chương & Boss Intro)
    private PendingBossIntro pendingBossIntro = null;
    private boolean waitingForCombatStart = false;

    private int selectedInventorySlot = -1;
    private double slotSelectTimer = 0.0;
    private String notificationMessage = "";
    private double notificationTimer = 0.0;
    private boolean shieldSfxPlaying = false;
    private boolean bossWasShielded = false;
    private int dropCounter = 0;

    public IntegratedPlayingState(GameStateManager gsm) {
        this.gsm = gsm;
        this.player = new Player(130.0, GROUND_Y - 64.0);
        this.player.setGravityEnabled(true);
        // Không tự động đóng StoryBanner khi đang ngưng đọng thời gian chờ người chơi đọc hết cốt truyện
        this.storyBanner.setWaitForUserAdvance(true);
        // Tặng sẵn 1 Bánh Mì D3 khởi đầu hành trình Năm Nhất để người chơi sử dụng ngay khi cần
        this.player.getInventory().addItem(new BanhMiD3(0, 0));

        loadDialoguesFromJson();
        loadStartRoomFromWorldGraph();
    }

    private void loadStartRoomFromWorldGraph() {
        String startRoomId = "cong_parabol";
        try (InputStream is = getClass().getResourceAsStream("/data/world_graph.json")) {
            if (is != null) {
                JsonNode graph = mapper.readTree(is);
                startRoomId = graph.path("startRoom").asText("cong_parabol");
            }
        } catch (Exception ignored) {
        }
        loadRoom(startRoomId, -1, -1);
    }

    private void loadDialoguesFromJson() {
        try (InputStream is = getClass().getResourceAsStream("/data/dialogues.json")) {
            if (is == null) {
                return;
            }
            JsonNode root = mapper.readTree(is);
            for (JsonNode node : root.path("nodes")) {
                String id = node.path("id").asText();
                String speaker = node.path("speaker").asText();
                String text = node.path("text").asText();
                List<DialogueOption> options = new ArrayList<>();
                for (JsonNode opt : node.path("options")) {
                    options.add(new DialogueOption(
                            opt.path("label").asText(),
                            opt.path("nextNodeId").isNull() ? null : opt.path("nextNodeId").asText(),
                            opt.path("action").asText("NONE")
                    ));
                }
                dialogueBox.registerNode(new DialogueNode(id, speaker, text, options));
            }
        } catch (Exception ignored) {
        }
    }

    public boolean loadRoom(String roomId) {
        return loadRoom(roomId, -1, -1);
    }

    public boolean loadRoom(String roomId, double spawnX, double spawnY) {
        try (InputStream is = getClass().getResourceAsStream("/data/rooms/" + roomId + ".json")) {
            if (is == null) {
                showNotification("Không tìm thấy dữ liệu phòng: " + roomId, 2.5);
                return false;
            }
            stopShieldSfx();
            pressedKeys.clear();
            currentRoom = mapper.readTree(is);
            currentRoomId = currentRoom.path("id").asText(roomId);

            // 1. Nạp danh sách bục địa hình (loại trừ mặt đất y >= 600)
            elevatedPlatforms.clear();
            for (JsonNode plat : currentRoom.path("platforms")) {
                double py = plat.path("y").asDouble();
                if (py < 600.0) {
                    elevatedPlatforms.add(new Platform(
                            plat.path("x").asDouble(),
                            py,
                            plat.path("width").asDouble(),
                            plat.path("height").asDouble(24.0)
                    ));
                }
            }

            // 2. Đặt vị trí Player
            double targetX = (spawnX >= 0) ? spawnX : currentRoom.path("spawnPoint").path("x").asDouble(130.0);
            double targetY = (spawnY >= 0) ? spawnY : currentRoom.path("spawnPoint").path("y").asDouble(GROUND_Y - player.getHeight());
            player.setX(Math.clamp(targetX, 24.0, ROOM_WIDTH - player.getWidth() - 24.0));
            player.setY(Math.min(targetY, GROUND_Y - player.getHeight()));
            player.setVx(0.0);
            player.setVy(0.0);
            player.setBlocking(false);
            player.setOnGround(true, GROUND_Y);
            playerDropTimer = 0.0;
            selectedInventorySlot = -1;

            // 3. Cập nhật năm học trên HUD TV2
            int year = resolveStudentYear(currentRoomId);
            player.setStudentYear(year);
            gameHud.setStudentYearLabel("NĂM " + year);

            // 4. Dọn dẹp thực thể phòng cũ & sinh Quái/Boss thực của TV3
            activeEnemies.clear();
            pendingWaveEnemies.clear();
            currentWaveNumber = 1;
            totalWavesInRoom = 1;
            enemyProjectiles.clear();
            loopZones.clear();
            hazards.clear();
            damagePopups.clear();
            itemDropManager.clear();
            spriteRenderer.resetRoomCache();
            bossWasShielded = false;
            pendingBossIntro = null;
            waitingForCombatStart = false;
            storyBanner.dismissImmediately();
            bossIntroBanner.dismissBossIntro();
            dialogueBox.close();

            boolean hasEnemiesInJson = currentRoom.path("enemies").isArray() && !currentRoom.path("enemies").isEmpty();
            if (!hasEnemiesInJson) {
                combatClearedRooms.add(currentRoomId);
            } else if (!combatClearedRooms.contains(currentRoomId)) {
                spawnEnemiesFromRoomJson(currentRoom);
            }

            // 5. Kích hoạt chuỗi cốt truyện & hội thoại mở màn (ngưng đọng thời gian tới khi đọc & trò chuyện xong)
            if (!shownChapterIntros.contains(currentRoomId)) {
                shownChapterIntros.add(currentRoomId);
                waitingForCombatStart = hasEnemiesInJson && !combatClearedRooms.contains(currentRoomId);
                triggerRoomEntrancePresentation(currentRoomId);
            }

            // 6. Đồng bộ nhạc nền BGM (chỉ bật nhạc Boss khi vào Boss Intro hoặc bắt đầu chiến đấu)
            syncRoomBgm();
            return true;
        } catch (Exception e) {
            showNotification("Lỗi tải phòng " + roomId + ": " + e.getMessage(), 3.0);
            return false;
        }
    }

    private void spawnEnemiesFromRoomJson(JsonNode roomJson) {
        int maxWave = 1;
        for (JsonNode enemyNode : roomJson.path("enemies")) {
            String type = enemyNode.path("type").asText("");
            if (type.isBlank() || !EnemyFactory.isRegistered(type)) {
                continue;
            }
            double ex = enemyNode.path("x").asDouble(860.0);
            double ey = enemyNode.path("y").asDouble(GROUND_Y - 80.0);
            int wave = Math.max(1, enemyNode.path("wave").asInt(1));
            double hpScale = enemyNode.path("hpScale").asDouble(1.0);
            maxWave = Math.max(maxWave, wave);
            if (wave == 1) {
                Enemy enemy = EnemyFactory.createEnemy(type, ex, ey);
                if (enemy != null) {
                    enemy.scaleBaseMaxHealth(hpScale);
                    configureAndAddEnemy(enemy, true);
                }
            } else {
                pendingWaveEnemies.add(new PendingWaveEnemy(type, ex, ey, hpScale, wave));
            }
        }
        currentWaveNumber = 1;
        totalWavesInRoom = maxWave;
    }

    private void configureAndAddEnemy(Enemy enemy, boolean initialRoomSpawn) {
        if (enemy == null || activeEnemies.contains(enemy)) {
            return;
        }
        enemy.setRoomWidth(ROOM_WIDTH);
        enemy.setTarget(player);

        if (!(enemy instanceof FGradeEnemy) && !(enemy instanceof BugTargetEnemy) && !(enemy instanceof PointerNodeEnemy)) {
            if (enemy.getY() + enemy.getHeight() > GROUND_Y || (initialRoomSpawn && enemy.getY() >= 490.0)) {
                enemy.setY(GROUND_Y - enemy.getHeight());
            }
        }
        if (enemy instanceof PlatformEnemy pe) {
            pe.setKnownPlatforms(elevatedPlatforms);
            pe.setGroundY(GROUND_Y);
        }
        enemy.setOnDeathListener(this::onEnemyDefeated);

        if (initialRoomSpawn && enemy instanceof CourseBoss boss) {
            boss.enableSpawnProtectionShield();
            bossWasShielded = boss.isInvulnerableUntilMinionsSpawned();
        }

        activeEnemies.add(enemy);

        // Thu nhận ngay các Boss phụ / Lính gác khởi đầu (nếu Boss triệu hồi ngay lúc bật khiên)
        List<Enemy> initialMinions = enemy.consumeSpawnedMinions();
        for (Enemy minion : initialMinions) {
            configureAndAddEnemy(minion, false);
        }
        hazards.addAll(enemy.consumeSpawnedHazards());
        loopZones.addAll(enemy.consumeSpawnedLoopZones());
        enemyProjectiles.addAll(enemy.consumeSpawnedProjectiles());
    }

    /**
     * Làm mới độ khó ngay lập tức cho toàn bộ Quái/Boss đang có mặt (gọi từ Pause Menu khi đổi độ khó).
     */
    public void refreshCurrentRoomDifficulty() {
        for (Enemy enemy : activeEnemies) {
            enemy.applyDifficultySettings();
        }
        showNotification("Đã áp dụng độ khó: " + GameSettings.getCurrentDifficulty().getDisplayName(), 2.2);
    }

    /**
     * Hồi sinh Minh Khôi tại đầu phòng hiện tại với đầy máu & nội năng sau khi nhấn Chơi Lại ở Game Over.
     */
    private void respawnInCurrentRoom() {
        player.healFull();
        player.setEnergy(100.0);
        loadRoom(currentRoomId, -1, -1);
    }

    private void syncRoomBgm() {
        boolean bossThemeReady = hasAliveBoss() && (!isStoryFrozen() || bossIntroBanner.isBossIntroActive());
        if (bossThemeReady) {
            SoundManager.getInstance().playBgm("bgm_boss");
        } else {
            SoundManager.getInstance().playBgm("bgm_menu");
        }
    }

    /**
     * Trả về {@code true} khi thời gian chiến đấu đang bị ngưng đọng để người chơi đọc hết cốt truyện
     * đầu màn (Banner chương -> Boss Intro) hoặc khi người chơi chủ động trò chuyện với NPC trong màn.
     */
    public boolean isStoryFrozen() {
        return dialogueBox.isActive()
                || storyBanner.isActive()
                || bossIntroBanner.isBossIntroActive()
                || pendingBossIntro != null;
    }

    private void advancePendingPreStageStory() {
        if (storyBanner.isActive() || dialogueBox.isActive() || bossIntroBanner.isBossIntroActive()) {
            return;
        }
        if (pendingBossIntro != null) {
            PendingBossIntro intro = pendingBossIntro;
            pendingBossIntro = null;
            bossIntroBanner.showBossIntro(intro.chapterLabel(), intro.bossTitle(), intro.bossQuote(), intro.accentColor());
            syncRoomBgm();
            return;
        }
        if (waitingForCombatStart) {
            waitingForCombatStart = false;
            syncRoomBgm();
            showNotification("⚔ CỐT TRUYỆN ĐÃ XONG — CHIẾN ĐẤU BẮT ĐẦU!", 2.2);
        }
    }

    /**
     * Bỏ qua toàn bộ chuỗi cốt truyện mở màn đang chờ (hữu ích cho kiểm thử tự động).
     */
    public void skipPreBattleStory() {
        storyBanner.dismissImmediately();
        bossIntroBanner.dismissBossIntro();
        dialogueBox.close();
        pendingBossIntro = null;
        waitingForCombatStart = false;
        syncRoomBgm();
    }

    public boolean hasAliveBoss() {
        for (Enemy enemy : activeEnemies) {
            if (enemy instanceof CourseBoss && enemy.isActive() && !enemy.isDead()) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void enter() {
        pressedKeys.clear();
        stopShieldSfx();
        syncRoomBgm();
    }

    @Override
    public void exit() {
        pressedKeys.clear();
        player.setBlocking(false);
        stopShieldSfx();
    }

    @Override
    public void onFocusLost() {
        pressedKeys.clear();
        player.setBlocking(false);
        stopShieldSfx();
    }

    @Override
    public void handleKeyPressed(KeyEvent e) {
        KeyCode code = resolveKeyCode(e);
        if (code == null) {
            return;
        }

        if (promiseFlashTimer >= 0.0) {
            return;
        }

        // Khi đang ngưng đọng thời gian đọc/trò chuyện cốt truyện: khóa toàn bộ phím di chuyển & chiến đấu
        if (isStoryFrozen()) {
            pressedKeys.clear();
            player.setBlocking(false);
            stopShieldSfx();
            if (code == KeyCode.ESCAPE) {
                gsm.setState(new PauseMenuState(gsm, this, this::refreshCurrentRoomDifficulty));
                return;
            }
            if (dialogueBox.isActive()) {
                dialogueBox.handleKeyPressed(code);
                advancePendingPreStageStory();
                return;
            }
            if (storyBanner.isActive() && (code == KeyCode.ENTER || code == KeyCode.SPACE)) {
                storyBanner.handleAdvanceInput(code);
                advancePendingPreStageStory();
                return;
            }
            return;
        }

        boolean newlyPressed = pressedKeys.add(code);

        if (code == KeyCode.ESCAPE) {
            pressedKeys.clear();
            player.setBlocking(false);
            stopShieldSfx();
            gsm.setState(new PauseMenuState(gsm, this, this::refreshCurrentRoomDifficulty));
            return;
        }

        // Khóa toàn bộ thao tác (nhảy, thủ, lướt, đánh, dùng đồ, nhặt đồ, tụt bục...) khi đang tung chiêu U, I hoặc đánh thường J (chuẩn TV2)
        if (player.isActionLocked()) {
            return;
        }

        // Phím số 1..6: Chọn ô đồ (bấm 1 lần chọn -> bấm J hoặc bấm lại chính phím số đó để dùng/trang bị)
        int digitSlot = mapDigitKeyToSlot(code);
        if (digitSlot >= 0 && newlyPressed) {
            handleInventorySlotKey(digitSlot);
            return;
        }

        // Tụt khỏi bục địa hình: phím [DOWN] hoặc [S + SPACE]
        if (code == KeyCode.DOWN && newlyPressed) {
            tryDropDownFromPlatform();
            return;
        }
        if (code == KeyCode.SPACE && newlyPressed && pressedKeys.contains(KeyCode.S) && isStandingOnElevatedPlatform()) {
            tryDropDownFromPlatform();
            return;
        }

        // Hủy trạng thái đỡ đòn ngay lập tức khi bấm bất kỳ chiêu thức tấn công hoặc nhảy/lướt (chuẩn TV2 InputManager)
        if (newlyPressed && (code == KeyCode.J || code == KeyCode.K || code == KeyCode.U || code == KeyCode.I
                || code == KeyCode.L || code == KeyCode.W || code == KeyCode.UP || code == KeyCode.SPACE)) {
            if (player.isBlocking()) {
                player.setBlocking(false);
            }
            stopShieldSfx();
        }

        // Nhảy & Double Jump: W / SPACE / UP
        if ((code == KeyCode.W || code == KeyCode.SPACE || code == KeyCode.UP) && newlyPressed) {
            player.triggerJump();
            return;
        }

        // Nhấn [S] trên mặt đất: Bật Khiên năng lượng 360° (chỉ bật ở lần nhấn mới — bỏ qua key-repeat của OS để không vừa giữ S vừa ném K)
        if (code == KeyCode.S && newlyPressed) {
            if (player.isShieldBroken()) {
                showNotification(String.format("💥 Khiên đang vỡ! Chờ %.1fs để hồi phục...", player.getShieldBreakTimer()), 1.1);
                return;
            }
            if (player.isOnGround() && !player.isDashing() && !player.isStunned() && !player.isActionLocked()) {
                player.setBlocking(true);
                if (player.isBlocking() && !shieldSfxPlaying) {
                    SoundManager.getInstance().playSfxLoop("sfx_energy_shield");
                    shieldSfxPlaying = true;
                }
            }
            return;
        }

        // L: Dash lướt né đòn (đúng chuẩn phím TV2, không gắn thêm SHIFT tránh kích hoạt nhầm)
        if (code == KeyCode.L && newlyPressed) {
            stopShieldSfx();
            if (player.triggerDash()) {
                SoundManager.getInstance().playSfx("sfx_whoosh");
            }
            return;
        }

        // J: Nếu đang giữ phím số 1..6 hoặc vừa chọn ô đồ thì dùng/trang bị ô đó, ngược lại tung Combo 3 đòn / Đá xoáy
        if (code == KeyCode.J && newlyPressed) {
            int heldDigitSlot = getCurrentlyHeldDigitSlot();
            int targetSlot = (heldDigitSlot >= 0) ? heldDigitSlot : selectedInventorySlot;
            if (targetSlot >= 0) {
                selectedInventorySlot = targetSlot;
                useSelectedInventorySlot();
                return;
            }
            executePlayerAttack("J");
            return;
        }

        // K: Bắn số π Auto-Aim
        if (code == KeyCode.K && newlyPressed) {
            selectedInventorySlot = -1;
            player.setNearestTarget(findNearestAliveEnemy());
            executePlayerAttack("K");
            return;
        }

        // U: Bão trường lực làm chậm 50%
        if (code == KeyCode.U && newlyPressed) {
            selectedInventorySlot = -1;
            executePlayerAttack("U");
            return;
        }

        // I: Siêu chưởng năng lượng 100% MP gây choáng 2s
        if (code == KeyCode.I && newlyPressed) {
            selectedInventorySlot = -1;
            executePlayerAttack("I");
            return;
        }

        // E: Nhặt vật phẩm rơi / Lời hứa tuổi 18 / Trò chuyện NPC / Qua cổng
        if (code == KeyCode.E && newlyPressed) {
            handleInteract();
        }
    }

    @Override
    public void handleKeyReleased(KeyEvent e) {
        KeyCode code = resolveKeyCode(e);
        if (code == null) {
            return;
        }
        pressedKeys.remove(code);
        if (code == KeyCode.S) {
            player.setBlocking(false);
            stopShieldSfx();
        }
    }

    @Override
    public void handleMouseMoved(MouseEvent e) {
        if (dialogueBox.isActive()) {
            dialogueBox.handleMouseMoved(e.getX(), e.getY());
        }
    }

    @Override
    public void handleMouseClicked(MouseEvent e) {
        if (dialogueBox.isActive()) {
            dialogueBox.handleMouseClicked(e.getX(), e.getY());
            advancePendingPreStageStory();
            return;
        }
        if (storyBanner.isActive()) {
            storyBanner.handleMouseClick();
            advancePendingPreStageStory();
        }
    }

    private void executePlayerAttack(String actionKey) {
        stopShieldSfx();
        AttackHitbox attack = player.executeComboAttack(false, false, actionKey);
        if (attack == null) {
            if ("I".equalsIgnoreCase(actionKey) && player.getEnergy() < 100.0) {
                showNotification("Cần đủ 100% MP để tung Siêu Chưởng [I]!", 1.4);
            }
            return;
        }
        switch (attack.getType()) {
            case NORMAL_J -> SoundManager.getInstance().playSfx("sfx_punch_normal");
            case NORMAL_J_2 -> SoundManager.getInstance().playSfx("sfx_punch_hard");
            case NORMAL_J_3, AERIAL_SPIN_J -> SoundManager.getInstance().playSfx("sfx_kick");
            case RANGED_THROW_K -> SoundManager.getInstance().playSfx("sfx_whoosh");
            case ULTIMATE_U -> SoundManager.getInstance().playSfxForDuration("sfx_force_field", 0.55);
            case SUPER_ULTIMATE_I -> SoundManager.getInstance().playSfx("sfx_energyblast");
            default -> { }
        }
    }

    private void handleInventorySlotKey(int slotIndex) {
        Item item = player.getInventory().getItem(slotIndex);
        if (item == null) {
            selectedInventorySlot = -1;
            showNotification("Ô đồ [" + (slotIndex + 1) + "] đang trống!", 1.2);
            return;
        }
        if (selectedInventorySlot == slotIndex) {
            // Bấm phím số lần 2 để dùng/trang bị nhanh
            useSelectedInventorySlot();
        } else {
            selectedInventorySlot = slotIndex;
            slotSelectTimer = 3.5;
            showNotification("Đã chọn [" + item.getName() + "] — Nhấn [J] hoặc [" + (slotIndex + 1) + "] để dùng/mặc", 2.4);
        }
    }

    private void useSelectedInventorySlot() {
        int slot = selectedInventorySlot;
        selectedInventorySlot = -1;
        slotSelectTimer = 0.0;
        if (slot < 0) {
            return;
        }
        Item item = player.getInventory().getItem(slot);
        if (item == null) {
            return;
        }
        String itemName = item.getName();
        if (player.getInventory().useItem(slot, player)) {
            SoundManager.getInstance().playSfx("sfx_pick_up");
            showNotification("Đã dùng / trang bị: " + itemName + "!", 2.0);
        } else if (item instanceof org.example.hustler.item.EquipmentItem) {
            showNotification("Bạn đã trang bị [" + itemName + "] rồi (không thể cộng dồn)!", 2.2);
        }
    }

    private boolean isStandingOnElevatedPlatform() {
        return player.isOnGround() && (player.getY() + player.getHeight()) < (GROUND_Y - 10.0);
    }

    private void tryDropDownFromPlatform() {
        if (isStandingOnElevatedPlatform() && !player.isStunned() && !player.isActionLocked()) {
            player.setBlocking(false);
            stopShieldSfx();
            player.setY(player.getY() + 14.0);
            player.setOnGround(false, GROUND_Y);
            player.clearCoyoteTimer();
            playerDropTimer = 0.24;
        }
    }

    private void handleInteract() {
        if (currentRoom == null) {
            return;
        }

        // 1. Ưu tiên nhặt vật phẩm rơi nếu đứng cạnh
        int beforeDropped = itemDropManager.getDroppedItems().size();
        itemDropManager.update(0.0, player, true);
        if (itemDropManager.getDroppedItems().size() < beforeDropped) {
            SoundManager.getInstance().playSfx("sfx_pick_up");
            showNotification("Đã nhặt vật phẩm vào Túi đồ! Bấm [1..6] + [J] để dùng.", 2.2);
            return;
        }

        // 2. Khoảnh khắc cuối cùng tại Map 10: gặp Minh Khôi (18 tuổi)
        if ("hanh_lang_tot_nghiep".equals(currentRoomId) && promiseFlashTimer < 0.0) {
            double ghostX = 1068.0;
            double ghostY = 544.0;
            if (Math.abs(player.getCenterX() - (ghostX + 23.0)) < 120.0
                    && Math.abs(player.getCenterY() - (ghostY + 38.0)) < 120.0) {
                pressedKeys.clear();
                promiseFlashTimer = 0.0;
                SoundManager.getInstance().playSfx("sfx_collectable");
                showNotification("\"Chúng ta... đã làm được rồi!\" — Bước vào The Last Day...", 3.0);
                return;
            }
        }

        // 3. Nói chuyện với NPC gần nhất (mỗi NPC chỉ trò chuyện đúng 1 lần)
        String alreadyTalkedNpcName = null;
        for (JsonNode npc : currentRoom.path("npcs")) {
            double npcX = npc.path("x").asDouble();
            double npcY = npc.path("y").asDouble();
            if (Math.abs(player.getCenterX() - (npcX + 25.0)) < 115.0
                    && Math.abs(player.getCenterY() - (npcY + 40.0)) < 115.0) {
                String dialogueId = npc.path("dialogueId").asText("dialogue_tuan_parabol");
                String npcId = npc.path("id").asText("");
                String npcKey = npcId.isBlank() ? dialogueId : npcId;

                if (talkedNpcs.contains(npcKey)) {
                    if ("npc_co_ban_com".equals(npcKey) && player.getHp() < player.getMaxHp()) {
                        player.healFull();
                        SoundManager.getInstance().playSfx("sfx_collectable");
                        showNotification("Cô Bán Cơm D3: Ăn thêm suất cơm nhé! Đã hồi đầy 100% HP!", 2.4);
                        return;
                    }
                    alreadyTalkedNpcName = npc.path("name").asText("NPC");
                    continue;
                }

                talkedNpcs.add(npcKey);
                pressedKeys.clear();
                player.setBlocking(false);
                stopShieldSfx();
                dialogueBox.startDialogue(dialogueId, this::handleDialogueAction);
                return;
            }
        }

        // 4. Bước qua cổng dịch chuyển
        for (JsonNode portal : currentRoom.path("portals")) {
            double px = portal.path("x").asDouble();
            double pw = portal.path("width").asDouble(65.0);
            if (player.getX() + player.getWidth() >= px - 18.0 && player.getX() <= px + pw + 18.0) {
                String targetRoom = portal.path("targetRoom").asText();
                if (!canEnterRoom(targetRoom)) {
                    showNotification(getLockedPortalHint(currentRoomId), 2.6);
                    return;
                }
                double targetX = portal.path("targetX").asDouble(130.0);
                double targetY = portal.path("targetY").asDouble(GROUND_Y - player.getHeight());
                transitionToRoomWithStory(targetRoom, targetX, targetY);
                return;
            }
        }

        if (alreadyTalkedNpcName != null) {
            showNotification("Bạn đã trò chuyện với " + alreadyTalkedNpcName + " rồi.", 2.0);
        }
    }

    private void handleDialogueAction(String action) {
        if (action == null || action.isBlank() || "NONE".equals(action)) {
            return;
        }
        npcStoryFlags.add(action);
        switch (action) {
            case "HEAL_ONLY", "UNLOCK_CH4A", "UNLOCK_CH4B" -> {
                player.healFull();
                SoundManager.getInstance().playSfx("sfx_collectable");
                showNotification("Đã hồi đầy 100% HP!", 2.4);
            }
            case "UNLOCK_CH2A", "UNLOCK_CH2B", "UNLOCK_CH3A", "UNLOCK_CH3B" -> {
                player.heal(35.0);
                player.addEnergy(30.0);
                SoundManager.getInstance().playSfx("sfx_collectable");
                showNotification("Tinh thần phấn chấn! Hồi +35 HP & +30% MP.", 2.4);
            }
            case "UNLOCK_CH1A" -> {
                SoundManager.getInstance().playSfx("sfx_collectable");
                if (canEnterRoom("cantin_d3")) {
                    showNotification("Cổng sang Căn Tin D3 đã mở!", 2.5);
                } else {
                    showNotification("Hãy nhảy lên bệ cao nhặt [Giấy Báo Trúng Tuyển ĐHBK] để mở cổng!", 2.6);
                }
            }
            default -> {
                player.heal(25.0);
                SoundManager.getInstance().playSfx("sfx_collectable");
                showNotification("Lời khuyên quý giá! Hồi +25 HP.", 2.0);
            }
        }
    }

    private void transitionToRoomWithStory(String targetRoom, double targetX, double targetY) {
        if (!shownTransitions.contains(targetRoom)) {
            ChapterTransitionState cutscene = switch (targetRoom) {
                case "thu_vien_tqb" -> ChapterTransitionState.createYear2PressureTransition(gsm, () -> {
                    loadRoom(targetRoom, targetX, targetY);
                    return this;
                });
                case "stadium_hust" -> ChapterTransitionState.createYear3CollapseTransition(gsm, () -> {
                    loadRoom(targetRoom, targetX, targetY);
                    return this;
                });
                case "ktx_me_cung" -> ChapterTransitionState.createYear3DoubtMirrorTransition(gsm, () -> {
                    loadRoom(targetRoom, targetX, targetY);
                    return this;
                });
                case "khuon_vien_c1" -> ChapterTransitionState.createYear4AwakeningTransition(gsm, () -> {
                    loadRoom(targetRoom, targetX, targetY);
                    return this;
                });
                case "giang_duong_b1" -> ChapterTransitionState.createYear5FinalTransition(gsm, () -> {
                    loadRoom(targetRoom, targetX, targetY);
                    return this;
                });
                default -> null;
            };
            if (cutscene != null) {
                shownTransitions.add(targetRoom);
                pressedKeys.clear();
                stopShieldSfx();
                gsm.setState(cutscene);
                return;
            }
        }
        loadRoom(targetRoom, targetX, targetY);
    }

    /**
     * Luật mở cổng mượt mà:
     * - Lùi về phòng trước: LUÔN MỞ (để quay lại Căn Tin D3 hồi máu hoặc khám phá ký ức).
     * - Phòng khởi đầu an toàn (Cổng Parabol): cần gặp Tuấn + nhặt Giấy Báo Trúng Tuyển.
     * - Các phòng chiến đấu / Boss: mở ngay khi hạ hết Quái & Boss trong phòng hiện tại!
     */
    public boolean canEnterRoom(String targetRoom) {
        if (targetRoom == null || targetRoom.isBlank()) {
            return true;
        }
        int currentIdx = CAMPAIGN_ORDER.indexOf(currentRoomId);
        int targetIdx = CAMPAIGN_ORDER.indexOf(targetRoom);
        if (targetIdx >= 0 && currentIdx >= 0 && targetIdx <= currentIdx) {
            return true;
        }
        if ("cong_parabol".equals(currentRoomId) && "cantin_d3".equals(targetRoom)) {
            return npcStoryFlags.contains("UNLOCK_CH1A") && collectedRelics.contains("relic_giay_bao");
        }
        return combatClearedRooms.contains(currentRoomId);
    }

    private String getLockedPortalHint(String roomId) {
        if ("cong_parabol".equals(roomId)) {
            return "Cổng khóa! Hãy gặp Tuấn [E] và nhặt [Giấy Báo Trúng Tuyển] trên cao.";
        }
        return "Cổng khóa! Hãy hạ toàn bộ Quái & Boss trong khu vực này trước!";
    }

    @Override
    public void update(double deltaTime) {
        if (deltaTime <= 0.0) {
            return;
        }
        animTime += deltaTime;
        storyBanner.update(deltaTime);
        dialogueBox.update(deltaTime);
        bossIntroBanner.update(deltaTime);
        if (notificationTimer > 0.0) {
            notificationTimer = Math.max(0.0, notificationTimer - deltaTime);
        }
        if (slotSelectTimer > 0.0) {
            slotSelectTimer = Math.max(0.0, slotSelectTimer - deltaTime);
            if (slotSelectTimer <= 0.0) {
                selectedInventorySlot = -1;
            }
        }
        if (playerDropTimer > 0.0) {
            playerDropTimer = Math.max(0.0, playerDropTimer - deltaTime);
        }

        // Hiệu ứng lóe sáng vàng hoàn thành lời hứa tuổi 18 -> Outro 5 slide
        if (promiseFlashTimer >= 0.0) {
            promiseFlashTimer += deltaTime;
            if (promiseFlashTimer >= 1.15) {
                promiseFlashTimer = -1.0;
                pressedKeys.clear();
                stopShieldSfx();
                gsm.setState(new OutroStoryState(gsm, gsm::createMainMenuState));
            }
            return;
        }

        if (currentRoom == null) {
            return;
        }

        // NGƯNG ĐỌNG THỜI GIAN: Khóa hoàn toàn Player, Quái, Boss, Đạn & Hazard cho tới khi trò chuyện xong hết cốt truyện!
        if (isStoryFrozen()) {
            advancePendingPreStageStory();
            return;
        }
        if (waitingForCombatStart) {
            advancePendingPreStageStory();
        }

        // 1. Di chuyển & Vật lý Player (TV2 đầy đủ Dash/Combo/Coyote + One-way Platform TV3/TV5)
        updatePlayerPhysics(deltaTime);

        // 2. Cập nhật vật phẩm rơi & thu thập Ký ức (Relics)
        itemDropManager.update(deltaTime, player, false);
        checkRelicCollection();

        // 3. Cập nhật mục tiêu Auto-Aim gần nhất cho chiêu [K]
        player.setNearestTarget(findNearestAliveEnemy());

        // 4. Giải quyết đòn đánh Player -> Quái/Boss qua CombatManager (TV2)
        resolvePlayerAttacksOnEnemies();

        // 5. Cập nhật toàn bộ Quái/Boss, đạn, vùng khống chế và Hazard (TV3)
        updateEnemiesAndHazards(deltaTime);

        // 6. Cập nhật chữ số sát thương bay (DamagePopup) & Sprite/VFX (TV4)
        updateDamagePopups(deltaTime);
        spriteRenderer.update(deltaTime, player, activeEnemies);

        // 7. Kiểm tra trạng thái sạch phòng & Game Over
        checkRoomClearedTransition();
        if (player.isDead()) {
            triggerGameOver();
        }
    }

    private void updatePlayerPhysics(double deltaTime) {
        double moveDir = 0.0;
        if (pressedKeys.contains(KeyCode.A) || pressedKeys.contains(KeyCode.LEFT)) moveDir -= 1.0;
        if (pressedKeys.contains(KeyCode.D) || pressedKeys.contains(KeyCode.RIGHT)) moveDir += 1.0;

        // Tự động tắt Khiên 360° nếu đã nhả [S], rời mặt đất, khiên bị vỡ, hoặc đang Dash/Choáng/Khóa hành động.
        // Không tự bật lại khiên theo trạng thái giữ [S] (chuẩn TV2: sau khi bấm K/J/U/I/L/W hủy khiên phải nhả và nhấn lại [S]).
        if (!pressedKeys.contains(KeyCode.S) || !player.isOnGround()
                || player.isDashing() || player.isStunned() || player.isActionLocked() || player.isShieldBroken()) {
            if (player.isBlocking()) {
                player.setBlocking(false);
            }
            stopShieldSfx();
        }

        if (!player.isRooted()) {
            player.moveHorizontal(moveDir);
        }

        double prevBottom = player.getY() + player.getHeight();
        player.update(deltaTime);

        // Va chạm One-Way Platforms & Mặt đất (GROUND_Y = 620)
        boolean landed = false;
        double bottom = player.getY() + player.getHeight();
        if (player.getVy() >= 0.0 && playerDropTimer <= 0.0 && !player.isDashing()) {
            for (Platform plat : elevatedPlatforms) {
                boolean horiz = (player.getX() + player.getWidth() - 6.0 > plat.getX())
                        && (player.getX() + 6.0 < plat.getX() + plat.getWidth());
                if (horiz && prevBottom <= plat.getY() + 16.0 && bottom >= plat.getY()) {
                    player.setOnGround(true, plat.getY());
                    landed = true;
                    break;
                }
            }
        }
        if (!landed) {
            if (bottom >= GROUND_Y) {
                player.setOnGround(true, GROUND_Y);
            } else if (player.isOnGround()) {
                player.setOnGround(false, GROUND_Y);
            }
        }
    }

    private void resolvePlayerAttacksOnEnemies() {
        List<AttackHitbox> activeAttacks = player.getActiveAttacks();
        if (activeAttacks.isEmpty() || activeEnemies.isEmpty()) {
            return;
        }
        List<Enemy> snapshot = new ArrayList<>(activeEnemies);
        for (AttackHitbox attack : activeAttacks) {
            if (!attack.isActive()) {
                continue;
            }
            for (Enemy enemy : snapshot) {
                if (!enemy.isActive() || enemy.isDead()) {
                    continue;
                }
                boolean shieldedBoss = (enemy instanceof CourseBoss boss) && boss.isInvulnerableUntilMinionsSpawned();
                if (shieldedBoss && attack.getBounds().intersects(enemy.getHitbox()) && attack.canHitTarget(enemy)) {
                    attack.registerHit(enemy);
                    if (attack.isProjectile() && attack.getType() == AttackType.RANGED_THROW_K) {
                        attack.deactivate();
                    }
                    damagePopups.add(new DamagePopup(
                            enemy.getCenterX() - 34, enemy.getY() - 10, "KHIÊN BẤT TỬ!", Color.web("#38BDF8")));
                    continue;
                }

                double dmg = CombatManager.resolveAttack(attack, enemy);
                if (dmg > 0.0) {
                    player.addEnergy(attack.getEnergyGenerated());
                    Color popupColor = switch (attack.getType()) {
                        case SUPER_ULTIMATE_I -> Color.web("#FACC15");
                        case NORMAL_J_3, AERIAL_SPIN_J -> Color.web("#FB923C");
                        case ULTIMATE_U -> Color.web("#38BDF8");
                        default -> Color.WHITE;
                    };
                    String label = (attack.getType() == AttackType.SUPER_ULTIMATE_I || attack.getType().isComboFinisher())
                            ? "-" + Math.round(dmg) + "!"
                            : "-" + Math.round(dmg);
                    damagePopups.add(new DamagePopup(
                            enemy.getCenterX() - 16, enemy.getY() - 6, label, popupColor));
                }
            }
        }
    }

    private void handlePlayerDamageFeedback(double hpBefore, double shieldBefore, String stunBlockedLabel) {
        double hpLost = Math.max(0.0, hpBefore - player.getHp());
        double shieldLost = Math.max(0.0, shieldBefore - player.getShieldHp());
        boolean broke = player.consumeShieldJustBroke();
        boolean stunBlocked = player.consumeStunJustBlocked();

        if (broke) {
            stopShieldSfx();
            SoundManager.getInstance().playSfx("sfx_shieldbreak");
            spriteRenderer.spawnBurst(VfxSpriteSet.Effect.SHOCKWAVE,
                    player.getCenterX(), player.getCenterY(), 170.0, 170.0, false);
            damagePopups.add(new DamagePopup(
                    player.getCenterX() - 36, player.getY() - 26, "💥 VỠ KHIÊN!", Color.web("#F97316")));
            if (hpLost >= 0.9) {
                damagePopups.add(new DamagePopup(
                        player.getCenterX() - 14, player.getY() - 6, "-" + Math.round(hpLost), Color.web("#EF4444")));
            }
            return;
        }

        if (stunBlocked) {
            SoundManager.getInstance().playSfx("sfx_energy_shield");
            damagePopups.add(new DamagePopup(
                    player.getCenterX() - 40, player.getY() - 16,
                    stunBlockedLabel != null ? stunBlockedLabel : "🛡 CHẶN CHOÁNG!",
                    Color.web("#38BDF8")));
            return;
        }

        if (shieldLost >= 0.9) {
            SoundManager.getInstance().playSfx("sfx_energy_shield");
            String text = (stunBlockedLabel != null)
                    ? stunBlockedLabel
                    : ("🛡 -" + Math.round(shieldLost));
            damagePopups.add(new DamagePopup(
                    player.getCenterX() - 28, player.getY() - 14, text, Color.web("#38BDF8")));
        }

        if (hpLost >= 0.9) {
            damagePopups.add(new DamagePopup(
                    player.getCenterX() - 14, player.getY() - 10, "-" + Math.round(hpLost), Color.web("#EF4444")));
        }
    }

    private void updateEnemiesAndHazards(double deltaTime) {
        // 1. Cập nhật vùng làm chậm / tua ngược
        Iterator<InfiniteLoopZone> zoneIter = loopZones.iterator();
        while (zoneIter.hasNext()) {
            InfiniteLoopZone zone = zoneIter.next();
            zone.update(deltaTime);
            if (!zone.isActive()) {
                zoneIter.remove();
                continue;
            }
            double hpBefore = player.getHp();
            double shieldBefore = player.getShieldHp();
            zone.applyEffectIfInside(player, deltaTime);
            handlePlayerDamageFeedback(hpBefore, shieldBefore, "🛡 CHẶN CHOÁNG!");
        }

        // 2. Cập nhật các Hazard Boss (LaserSweep, IntegralRain, Shockwave, AsymptoteZone)
        Iterator<CombatHazard> hazardIter = hazards.iterator();
        while (hazardIter.hasNext()) {
            CombatHazard hazard = hazardIter.next();
            double hpBefore = player.getHp();
            double shieldBefore = player.getShieldHp();
            hazard.update(deltaTime, elevatedPlatforms, GROUND_Y, ROOM_WIDTH, player);
            handlePlayerDamageFeedback(hpBefore, shieldBefore, null);
            if (!hazard.isActive()) {
                hazardIter.remove();
            }
        }

        // 3. Cập nhật toàn bộ Quái/Boss và thu thập lính/đạn/hazard sinh thêm
        List<Enemy> newlySpawnedMinions = new ArrayList<>();
        boolean currentBossShielded = false;
        CourseBoss activeBossRef = null;

        Iterator<Enemy> enemyIter = activeEnemies.iterator();
        while (enemyIter.hasNext()) {
            Enemy enemy = enemyIter.next();
            if (!enemy.isActive() || enemy.isDead()) {
                collectEnemySpawns(enemy, newlySpawnedMinions);
                enemyIter.remove();
                continue;
            }

            double hpBeforeAi = player.getHp();
            double shieldBeforeAi = player.getShieldHp();
            enemy.update(deltaTime, player);
            handlePlayerDamageFeedback(hpBeforeAi, shieldBeforeAi, null);

            if (enemy instanceof PlatformEnemy pe) {
                pe.updateVerticalPhysics(deltaTime, elevatedPlatforms, GROUND_Y);
            } else if (!(enemy instanceof FGradeEnemy) && !(enemy instanceof BugTargetEnemy)
                    && !(enemy instanceof PointerNodeEnemy) && enemy.getY() + enemy.getHeight() > GROUND_Y) {
                enemy.setY(GROUND_Y - enemy.getHeight());
            }

            collectEnemySpawns(enemy, newlySpawnedMinions);

            if (enemy instanceof CourseBoss boss) {
                activeBossRef = boss;
                if (boss.isInvulnerableUntilMinionsSpawned()) {
                    currentBossShielded = true;
                }
            }

            // Va chạm cận chiến giữa Quái/Boss đang sống với Player
            if (enemy.getDamage() > 0.0 && enemy.intersects(player) && !player.isInvincible()) {
                double hpBefore = player.getHp();
                double shieldBefore = player.getShieldHp();
                double kbX = player.getCenterX() < enemy.getCenterX() ? -220.0 : 220.0;
                player.takeDamage(enemy.getDamage(), kbX, -170.0);
                handlePlayerDamageFeedback(hpBefore, shieldBefore, null);
            }
        }

        // Phát hiện khoảnh khắc Khiên Bất Tử của Boss vừa bị phá vỡ!
        if (bossWasShielded && !currentBossShielded && activeBossRef != null && !activeBossRef.isDead()) {
            SoundManager.getInstance().playSfx("sfx_shieldbreak");
            spriteRenderer.spawnBurst(VfxSpriteSet.Effect.SHOCKWAVE,
                    activeBossRef.getCenterX(), activeBossRef.getCenterY(), 220, 220, false);
            showNotification("⚡ KHIÊN BOSS ĐÃ VỠ! Dồn sát thương ngay!", 2.5);
        }
        bossWasShielded = currentBossShielded;

        for (Enemy minion : newlySpawnedMinions) {
            configureAndAddEnemy(minion, false);
        }

        // 4. Cập nhật đạn bắn ra từ Quái/Boss (hỗ trợ đạn phân nhánh cây nhị phân của DsaBoss!)
        List<Projectile> branched = new ArrayList<>();
        Iterator<Projectile> projIter = enemyProjectiles.iterator();
        while (projIter.hasNext()) {
            Projectile p = projIter.next();
            p.update(deltaTime);
            branched.addAll(p.consumeChildProjectiles());

            if (!p.isActive() || p.getX() < -60 || p.getX() > ROOM_WIDTH + 60
                    || p.getY() < -60 || p.getY() > ROOM_HEIGHT + 60) {
                projIter.remove();
                continue;
            }
            if (p.isFromEnemy() && p.intersects(player)) {
                boolean wasBlocking = player.isBlocking();
                double hpBefore = player.getHp();
                double shieldBefore = player.getShieldHp();
                double kbX = p.getVx() >= 0 ? 150.0 : -150.0;
                double taken = player.takeDamage(p.getDamage(), kbX, -90.0);
                boolean absorbedCleanlyByShield = wasBlocking && player.isBlocking() && (shieldBefore - player.getShieldHp() > 0.0);
                boolean hitBrokeShield = wasBlocking && player.isShieldJustBroke();

                // Chỉ áp dụng Choáng / Làm chậm nếu KHÔNG được khiên hấp thụ trọn vẹn (đánh không khiên hoặc đòn vừa làm vỡ khiên!)
                if (!absorbedCleanlyByShield && (taken > 0.0 || hitBrokeShield)) {
                    if (p.getStunDuration() > 0) {
                        player.applyStun(p.getStunDuration());
                    }
                    if (p.getSlowDuration() > 0) {
                        player.applySlow(p.getSlowDuration(), p.getSlowFactor());
                    }
                }
                String blockLabel = (absorbedCleanlyByShield && p.getStunDuration() > 0)
                        ? "🛡 CHẶN CHOÁNG (-" + Math.round(shieldBefore - player.getShieldHp()) + ")"
                        : null;
                handlePlayerDamageFeedback(hpBefore, shieldBefore, blockLabel);
                p.setActive(false);
                projIter.remove();
            }
        }
        enemyProjectiles.addAll(branched);
    }

    private void collectEnemySpawns(Enemy enemy, List<Enemy> minionOut) {
        minionOut.addAll(enemy.consumeSpawnedMinions());
        enemyProjectiles.addAll(enemy.consumeSpawnedProjectiles());

        List<InfiniteLoopZone> newZones = enemy.consumeSpawnedLoopZones();
        for (InfiniteLoopZone zone : newZones) {
            loopZones.add(zone);
            if (zone instanceof RewindLoopZone) {
                SoundManager.getInstance().playSfx("sfx_rewind");
            }
        }

        List<CombatHazard> newHazards = enemy.consumeSpawnedHazards();
        for (CombatHazard hazard : newHazards) {
            hazards.add(hazard);
            if (hazard instanceof LaserSweepHazard) {
                SoundManager.getInstance().playSfx("sfx_laserbeam");
            } else if (hazard instanceof ShockwaveHazard) {
                SoundManager.getInstance().playSfx("sfx_explosion");
            }
        }
    }

    private void onEnemyDefeated(Enemy enemy) {
        if (enemy == null) {
            return;
        }
        spriteRenderer.spawnBurst(
                VfxSpriteSet.Effect.SPLIT_POOF,
                enemy.getCenterX(), enemy.getCenterY(),
                enemy instanceof CourseBoss ? 190.0 : 110.0,
                enemy instanceof CourseBoss ? 190.0 : 110.0,
                false
        );

        double expReward;
        if (enemy instanceof CourseBoss) {
            expReward = 160.0;
            player.heal(player.getMaxHp() * 0.25);
            player.addEnergy(35.0);
            SoundManager.getInstance().playSfx("sfx_explosion");
            showNotification("★ ĐÃ HẠ GỤC BOSS: " + enemy.getName() + "! (+160 EXP)", 3.2);
            // Xóa các mục tiêu tiện ích phụ thuộc Boss nếu còn sót lại
            for (Enemy other : activeEnemies) {
                if (other != enemy && (other instanceof BugTargetEnemy || other instanceof PointerNodeEnemy)) {
                    other.setActive(false);
                }
            }
        } else if (enemy instanceof MidtermSubBoss || enemy instanceof DerivativeSubBoss
                || enemy instanceof RecursiveSubBoss) {
            expReward = 65.0;
            SoundManager.getInstance().playSfx("sfx_shieldbreak");
        } else if (enemy instanceof FGradeEnemy || enemy instanceof FailedCourseEnemy) {
            expReward = 35.0;
            SoundManager.getInstance().playSfx("sfx_collectable");
        } else {
            expReward = 18.0;
        }

        player.addExp(expReward);
        damagePopups.add(new DamagePopup(
                enemy.getCenterX() - 24, enemy.getY() - 22, "+" + Math.round(expReward) + " EXP", Color.web("#4ADE80")));

        // Rơi vật phẩm HUST theo tỷ lệ thấp (TV2 ItemDropManager)
        double dropChance = resolveDropChance(enemy);
        if (dropChance > 0.0 && ThreadLocalRandom.current().nextDouble() < dropChance) {
            double dropX = Math.clamp(enemy.getCenterX() - 14.0, 56.0, ROOM_WIDTH - 86.0);
            double dropY = GROUND_Y - 34.0;
            Item drop = createNextHustDrop(dropX, dropY, enemy instanceof CourseBoss);
            itemDropManager.spawnDrop(drop, dropX, dropY);
        }
    }

    public static double resolveDropChance(Enemy enemy) {
        if (enemy == null || enemy instanceof BugTargetEnemy || enemy instanceof PointerNodeEnemy) {
            return 0.0;
        }
        if (enemy instanceof CourseBoss) {
            return BOSS_DROP_CHANCE;
        }
        if (enemy instanceof MidtermSubBoss) {
            return SUB_BOSS_DROP_CHANCE;
        }
        if (enemy instanceof MiniFailedCourseEnemy) {
            return MINION_DROP_CHANCE;
        }
        if (enemy instanceof FGradeEnemy || enemy instanceof FailedCourseEnemy) {
            return REGULAR_ENEMY_DROP_CHANCE;
        }
        return MINION_DROP_CHANCE;
    }

    private Item createNextHustDrop(double x, double y, boolean fromBoss) {
        dropCounter++;
        if (fromBoss) {
            return switch (dropCounter % 3) {
                case 0 -> new ButChi2B(x, y);
                case 1 -> new TheSinhVien(x, y);
                default -> new BanhMiD3(x, y);
            };
        }
        return switch (dropCounter % 4) {
            case 0 -> new LonBoHuc(x, y);
            case 1 -> new BanhMiD3(x, y);
            case 2 -> new BanhMiD3(x, y);
            default -> new LonBoHuc(x, y);
        };
    }

    private void checkRoomClearedTransition() {
        if (combatClearedRooms.contains(currentRoomId)) {
            return;
        }
        boolean anyAlive = false;
        for (Enemy enemy : activeEnemies) {
            if (enemy.isActive() && !enemy.isDead()) {
                anyAlive = true;
                break;
            }
        }
        if (!anyAlive) {
            if (!pendingWaveEnemies.isEmpty()) {
                spawnNextEnemyWave();
                return;
            }
            combatClearedRooms.add(currentRoomId);
            syncRoomBgm();
            if ("giang_duong_b1".equals(currentRoomId)) {
                showNotification("★ ĐÃ BẢO VỆ THÀNH CÔNG ĐỒ ÁN! Cổng sang Hành Lang Lễ Tốt Nghiệp đã mở!", 3.8);
            } else if ("giang_duong_d3".equals(currentRoomId)) {
                showNotification("★ VƯỢT QUA CỬA ẢI TOÁN ĐẠI CƯƠNG! Cổng sang Năm Hai (Thư Viện TQB) đã mở!", 3.5);
            } else {
                showNotification("★ SẠCH QUÁI! Cổng đi tiếp sang khu vực mới đã mở!", 3.0);
            }
        }
    }

    private void spawnNextEnemyWave() {
        int nextWave = pendingWaveEnemies.stream()
                .mapToInt(PendingWaveEnemy::wave)
                .min()
                .orElse(currentWaveNumber + 1);
        currentWaveNumber = nextWave;

        // Dọn sạch đạn, vùng làm chậm & hazard tồn dư từ đợt trước trước khi đợt mới xuất hiện
        enemyProjectiles.clear();
        loopZones.clear();
        hazards.clear();
        bossWasShielded = false;

        List<PendingWaveEnemy> toSpawn = new ArrayList<>();
        Iterator<PendingWaveEnemy> iter = pendingWaveEnemies.iterator();
        while (iter.hasNext()) {
            PendingWaveEnemy candidate = iter.next();
            if (candidate.wave() <= nextWave) {
                toSpawn.add(candidate);
                iter.remove();
            }
        }

        boolean spawnedBoss = false;
        for (PendingWaveEnemy spec : toSpawn) {
            Enemy enemy = EnemyFactory.createEnemy(spec.type(), spec.x(), spec.y());
            if (enemy != null) {
                enemy.scaleBaseMaxHealth(spec.hpScale());
                configureAndAddEnemy(enemy, true);
                if (enemy instanceof CourseBoss) {
                    spawnedBoss = true;
                }
            }
        }

        if ("giang_duong_d3".equals(currentRoomId) && nextWave == 2 && spawnedBoss) {
            pressedKeys.clear();
            player.setBlocking(false);
            stopShieldSfx();
            bossIntroBanner.showBossIntro(
                    "CHƯƠNG I • CỬA ẢI TOÁN ĐẠI CƯƠNG (ĐỢT 2/2)",
                    "GIẢI TÍCH 1 — ÁC MỘNG TIỆM CẬN & MƯA TÍCH PHÂN",
                    "Qua được Đại Số rồi sao? Đừng hòng sống sót qua Giải Tích 1!",
                    Color.web("#38BDF8")
            );
            SoundManager.getInstance().playSfx("sfx_shieldbreak");
            showNotification("⚡ ĐỢT 2/2: BOSS GIẢI TÍCH 1 XUẤT HIỆN!", 3.2);
        } else {
            showNotification("⚡ ĐỢT " + currentWaveNumber + "/" + totalWavesInRoom + " XUẤT HIỆN!", 2.6);
        }
        syncRoomBgm();
    }

    private void checkRelicCollection() {
        if (currentRoom == null || !currentRoom.has("relic")) {
            return;
        }
        JsonNode relic = currentRoom.path("relic");
        String relicId = relic.path("id").asText();
        if (relicId.isEmpty() || collectedRelics.contains(relicId)) {
            return;
        }
        double rx = relic.path("x").asDouble();
        double ry = relic.path("y").asDouble();
        if (Math.abs(player.getCenterX() - (rx + 16.0)) < 42.0 && Math.abs(player.getCenterY() - (ry + 16.0)) < 48.0) {
            collectedRelics.add(relicId);
            String relicName = relic.path("name").asText("Ký ức");
            String monologue = relic.path("monologue").asText("");
            player.addExp(25.0);
            player.heal(15.0);
            SoundManager.getInstance().playSfx("sfx_collectable");
            showNotification("★ Thu thập Ký ức [" + relicName + "] (+25 EXP, +15 HP)", 2.8);
            if (!monologue.isBlank()) {
                bossIntroBanner.showRelicMonologue(relicName, monologue);
            }
        }
    }

    private void updateDamagePopups(double deltaTime) {
        Iterator<DamagePopup> iter = damagePopups.iterator();
        while (iter.hasNext()) {
            DamagePopup popup = iter.next();
            popup.update(deltaTime);
            if (!popup.isAlive()) {
                iter.remove();
            }
        }
    }

    private void triggerGameOver() {
        pressedKeys.clear();
        player.setBlocking(false);
        stopShieldSfx();
        String location = getRoomDisplayName(currentRoomId).toUpperCase(Locale.ROOT);
        gsm.setState(new GameOverState(
                gsm,
                location,
                () -> {
                    respawnInCurrentRoom();
                    return this;
                },
                gsm::createMainMenuState
        ));
    }

    private Combatable findNearestAliveEnemy() {
        Enemy best = null;
        double bestDist = Double.MAX_VALUE;
        for (Enemy enemy : activeEnemies) {
            if (!enemy.isActive() || enemy.isDead()) {
                continue;
            }
            // Tránh khóa đạn K vào Boss đang có khiên bất tử nếu vẫn còn Boss phụ / Bug đang sống
            double dist = Math.hypot(enemy.getCenterX() - player.getCenterX(), enemy.getCenterY() - player.getCenterY());
            if (enemy instanceof CourseBoss b && b.isInvulnerableUntilMinionsSpawned()) {
                dist += 2000.0;
            }
            if (dist < bestDist) {
                bestDist = dist;
                best = enemy;
            }
        }
        return best;
    }

    @Override
    public void render(GraphicsContext gc) {
        if (gc == null || currentRoom == null) {
            return;
        }
        gc.setImageSmoothing(false);

        // 1. Nền 16:9 pixel art thực tế (đủ 11/11 map Bách Khoa)
        IntegratedWorldDecorationRenderer.renderRoomBackground(gc, currentRoomId, animTime);

        // 2. Mặt sàn, bệ nhảy, ký ức, cổng dịch chuyển & NPC
        IntegratedWorldDecorationRenderer.renderPlatforms(gc, currentRoom, currentRoomId);
        IntegratedWorldDecorationRenderer.renderRelic(gc, currentRoom, collectedRelics, currentRoomId, animTime);
        IntegratedWorldDecorationRenderer.renderPortals(gc, currentRoom, this::canEnterRoom, this::getRoomDisplayName, animTime);
        IntegratedWorldDecorationRenderer.renderNpcs(gc, currentRoom, player.getCenterX(), player.getCenterY(),
                spriteRenderer, animTime, talkedNpcs);

        if ("hanh_lang_tot_nghiep".equals(currentRoomId)) {
            IntegratedWorldDecorationRenderer.renderAge18PromiseGhost(gc, player.getCenterX(), player.getCenterY(), animTime);
        }

        // 3. Vật phẩm rơi (TV2 ItemDropManager)
        itemDropManager.render(gc, player);

        // 4. Vùng khống chế, Hazard, Đạn & Hiệu ứng chiến đấu (TV3 + TV4 VFX)
        spriteRenderer.renderCombatEffects(gc, loopZones, hazards, enemyProjectiles);

        // 5. Quái vật & 6 Boss môn học (TV3 + TV4 EnemySpriteSet / Mirror DoubtBoss)
        // Vẽ quái thường trước, Boss sau để thanh máu Boss & Boss Bark luôn rõ nét nhất
        for (Enemy enemy : activeEnemies) {
            if (!(enemy instanceof CourseBoss)) {
                spriteRenderer.renderEnemy(gc, enemy);
            }
        }
        for (Enemy enemy : activeEnemies) {
            if (enemy instanceof CourseBoss) {
                spriteRenderer.renderEnemy(gc, enemy);
            }
        }

        // 6. Nhân vật chính Minh Khôi (TV2 Player + TV4 13-action PlayerSpriteSet + VFX kỹ năng)
        spriteRenderer.renderPlayer(gc, player);

        // 7. Chữ số sát thương bay (TV2 DamagePopup)
        for (DamagePopup popup : damagePopups) {
            popup.render(gc);
        }

        // 8. Hiệu ứng thời tiết không khí theo từng chương (TV5 AmbientWeatherRenderer)
        AmbientWeatherRenderer.render(gc, currentRoomId, animTime, "hanh_lang_tot_nghiep".equals(currentRoomId));

        // 9. Hiệu ứng lóe sáng vàng hoàn thành lời hứa tuổi 18
        if (promiseFlashTimer >= 0.0) {
            double flashAlpha = Math.min(1.0, promiseFlashTimer / 1.0);
            gc.setFill(Color.rgb(255, 251, 235, flashAlpha));
            gc.fillRect(0, 0, ROOM_WIDTH, ROOM_HEIGHT);
        }

        // 10. HUD chuẩn 1280×720: Top-Left Player Status + Bottom-Center Inventory + Bottom Control Guide (TV2)
        gameHud.render(gc, player, null, notificationMessage, notificationTimer);
        renderSelectedInventoryHighlight(gc);

        // 11. Thẻ địa điểm & nhiệm vụ gọn góc trên phải (x = 900..1262 -> 0% chồng lấn HUD Player & Boss!)
        renderCompactRoomQuestCard(gc);

        // 11b. Hiệu ứng ngưng đọng thời gian khi đang đọc / trò chuyện cốt truyện trước hoặc trong màn chơi
        if (isStoryFrozen()) {
            renderTimeFreezeIndicator(gc);
        }

        // 12. Lớp phủ Cốt truyện, Boss Intro & Hộp thoại (TV5)
        storyBanner.render(gc);
        bossIntroBanner.render(gc);
        dialogueBox.render(gc);
    }

    private void renderTimeFreezeIndicator(GraphicsContext gc) {
        gc.save();
        try {
            // Màn phủ xanh đậm nhẹ thể hiện không gian chiến đấu đang tạm dừng thời gian
            gc.setFill(Color.rgb(6, 12, 28, 0.28));
            gc.fillRect(0, 0, ROOM_WIDTH, ROOM_HEIGHT);

            double pillW = 540.0;
            double pillH = 30.0;
            double pillX = (ROOM_WIDTH - pillW) * 0.5;
            double pillY = 86.0;

            gc.setFill(Color.rgb(12, 22, 46, 0.94));
            gc.fillRoundRect(pillX, pillY, pillW, pillH, 15, 15);
            gc.setStroke(Color.web("#38BDF8"));
            gc.setLineWidth(1.6);
            gc.strokeRoundRect(pillX, pillY, pillW, pillH, 15, 15);

            gc.setTextAlign(TextAlignment.CENTER);
            gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12.5));
            gc.setFill(Color.web("#E0F2FE"));
            String freezeMsg;
            if (bossIntroBanner.isBossIntroActive() && currentWaveNumber > 1) {
                freezeMsg = "⚡  ĐỢT " + currentWaveNumber + "/" + totalWavesInRoom
                        + " XUẤT HIỆN  •  Chuẩn bị nghênh chiến...";
            } else if (dialogueBox.isActive()) {
                freezeMsg = "⏸  NGƯNG ĐỌNG THỜI GIAN  •  Đang trò chuyện cùng nhân vật";
            } else if (waitingForCombatStart) {
                freezeMsg = "⏸  NGƯNG ĐỌNG THỜI GIAN  •  Đọc xong cốt truyện để bắt đầu chiến đấu";
            } else {
                freezeMsg = "⏸  NGƯNG ĐỌNG THỜI GIAN  •  Đang đọc cốt truyện";
            }
            gc.fillText(freezeMsg, ROOM_WIDTH * 0.5, pillY + 19.5, pillW - 24.0);
        } finally {
            gc.restore();
        }
    }

    private void renderSelectedInventoryHighlight(GraphicsContext gc) {
        if (selectedInventorySlot < 0 || selectedInventorySlot >= 6) {
            return;
        }
        double slotSize = 46.0;
        double slotGap = 10.0;
        double panelW = 16.0 * 2 + 6 * slotSize + 5 * slotGap;
        double startX = (ROOM_WIDTH - panelW) * 0.5;
        double startY = ROOM_HEIGHT - 76.0 - 26.0;
        double slotX = startX + 16.0 + selectedInventorySlot * (slotSize + slotGap);
        double slotY = startY + 23.0;

        gc.save();
        gc.setStroke(Color.web("#FACC15"));
        gc.setLineWidth(3.0);
        gc.strokeRoundRect(slotX - 2, slotY - 2, slotSize + 4, slotSize + 4, 8, 8);
        gc.restore();
    }

    private void renderCompactRoomQuestCard(GraphicsContext gc) {
        double cardX = 900.0;
        double cardY = 14.0;
        double cardW = 362.0;
        double cardH = 108.0;

        gc.save();
        try {
            gc.setFill(Color.rgb(12, 17, 31, 0.88));
            gc.fillRoundRect(cardX, cardY, cardW, cardH, 10, 10);
            gc.setStroke(combatClearedRooms.contains(currentRoomId) ? Color.web("#22C55E") : Color.web("#F59E0B"));
            gc.setLineWidth(1.5);
            gc.strokeRoundRect(cardX, cardY, cardW, cardH, 10, 10);

            gc.setTextAlign(TextAlignment.LEFT);
            gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13.5));
            gc.setFill(Color.WHITE);
            gc.fillText("📍 " + getRoomDisplayName(currentRoomId), cardX + 12, cardY + 22, cardW - 110);

            // Huy hiệu độ khó góc phải thẻ
            GameSettings.Difficulty diff = GameSettings.getCurrentDifficulty();
            Color diffColor = switch (diff) {
                case EASY -> Color.web("#4ADE80");
                case NORMAL, CUSTOM -> Color.web("#38BDF8");
                case HARD -> Color.web("#F59E0B");
                case NIGHTMARE -> Color.web("#EF4444");
            };
            gc.setTextAlign(TextAlignment.RIGHT);
            gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11.5));
            gc.setFill(diffColor);
            gc.fillText(diff.getDisplayName(), cardX + cardW - 12, cardY + 22);

            // Trạng thái chiến đấu / cổng
            gc.setTextAlign(TextAlignment.LEFT);
            gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
            if ("cong_parabol".equals(currentRoomId)) {
                boolean unlocked = canEnterRoom("cantin_d3");
                gc.setFill(unlocked ? Color.web("#4ADE80") : Color.web("#FACC15"));
                gc.fillText(unlocked
                        ? "✔ Cổng sang Căn Tin D3 đã mở [E]"
                        : "○ Gặp Tuấn [E] & nhặt Giấy Báo trên cao", cardX + 12, cardY + 46, cardW - 24);
            } else if ("cantin_d3".equals(currentRoomId)) {
                gc.setFill(Color.web("#4ADE80"));
                gc.fillText("☕ Trạm nghỉ an toàn: Hồi máu [E] -> Giảng Đường D3", cardX + 12, cardY + 46, cardW - 24);
            } else if ("hanh_lang_tot_nghiep".equals(currentRoomId)) {
                gc.setFill(Color.web("#FACC15"));
                gc.fillText("★ Gặp Minh Khôi (18 tuổi) cuối hành lang [E]", cardX + 12, cardY + 46, cardW - 24);
            } else {
                int aliveCount = countAliveEnemies();
                if (aliveCount > 0 || !pendingWaveEnemies.isEmpty()) {
                    String waveSuffix = (totalWavesInRoom > 1)
                            ? " [Đợt " + currentWaveNumber + "/" + totalWavesInRoom + "]"
                            : "";
                    gc.setFill(Color.web("#FCA5A5"));
                    gc.fillText("⚔ Địch còn lại: " + aliveCount + (hasAliveBoss() ? " (BOSS!)" : "") + waveSuffix,
                            cardX + 12, cardY + 46, cardW - 24);
                } else {
                    gc.setFill(Color.web("#4ADE80"));
                    gc.fillText("✔ Đã chinh phục! Qua cổng phải [E] để đi tiếp", cardX + 12, cardY + 46, cardW - 24);
                }
            }

            // Trạng thái Ký ức & Phím Tạm dừng
            int totalRelics = CAMPAIGN_ORDER.size();
            gc.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 11.5));
            gc.setFill(Color.web("#CBD5E1"));
            String relicLine = "Ký ức đã thu thập: " + collectedRelics.size() + " / " + totalRelics;
            if (currentRoom.has("relic")) {
                String relicId = currentRoom.path("relic").path("id").asText("");
                String relicName = currentRoom.path("relic").path("name").asText("");
                relicLine = collectedRelics.contains(relicId)
                        ? "✔ Ký ức: " + relicName + " (" + collectedRelics.size() + "/" + totalRelics + ")"
                        : "★ Ký ức phòng này: " + relicName;
            }
            gc.fillText(relicLine, cardX + 12, cardY + 70, cardW - 24);

            gc.setFill(Color.web("#94A3B8"));
            gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11));
            gc.fillText("[ESC] Tạm dừng / Đổi độ khó  •  [↓] Tụt khỏi bục", cardX + 12, cardY + 94, cardW - 24);
        } finally {
            gc.restore();
        }
    }

    private int countAliveEnemies() {
        int count = 0;
        for (Enemy enemy : activeEnemies) {
            if (enemy.isActive() && !enemy.isDead()) {
                count++;
            }
        }
        return count;
    }

    private void triggerRoomEntrancePresentation(String roomId) {
        switch (roomId) {
            case "cong_parabol" -> storyBanner.showChapter(
                    "CHƯƠNG I  •  CỔNG PARABOL (NĂM NHẤT)",
                    "NGÀY NHẬP HỌC — GIẤC MƠ MÀU HỒNG",
                    "Nắng thu rực rỡ trước Cổng Parabol. Tuấn đang đứng đợi phía trước — hãy lại gần nhấn [E] trò chuyện với Tuấn và nhảy lên bệ cao nhặt [Giấy Báo Trúng Tuyển ĐHBK] để bắt đầu Năm Nhất!"
            );
            case "cantin_d3" -> storyBanner.showChapter(
                    "CHƯƠNG I  •  CĂN TIN D3 (TRẠM NGHỈ CHÂN)",
                    "BỮA CƠM SƯỜN TRƯỚC CỬA ẢI ĐẠI CƯƠNG",
                    "Khu vực an toàn! Gặp Cô Bán Cơm D3 [E] để hồi đầy 100% HP bất cứ lúc nào và gặp Nam ở tầng trên để nghe cảnh báo về 2 môn Toán Đại Cương đang chờ bên Giảng Đường D3."
            );
            case "giang_duong_d3" -> {
                storyBanner.showChapter(
                        "CHƯƠNG I  •  GIẢNG ĐƯỜNG D3 (CỬA ẢI TOÁN ĐẠI CƯƠNG)",
                        "CÚ SỐC ĐẠI HỌC — ĐẠI SỐ & GIẢI TÍCH",
                        "Bảng trượt xanh kín đặc ma trận và tích phân! Vượt qua liên tiếp 2 đợt Boss Đại Cương: Đợt 1 [Đại Số Tuyến Tính] -> Đợt 2 [Giải Tích 1] để bước sang Năm Hai!"
                );
                pendingBossIntro = new PendingBossIntro(
                        "CHƯƠNG I • CỬA ẢI TOÁN ĐẠI CƯƠNG (ĐỢT 1/2)",
                        "THE GATEKEEPER — ĐẠI SỐ TUYẾN TÍNH",
                        "Điểm 10 cấp 3 của cậu ở đây chẳng có nghĩa lý gì!",
                        Color.web("#EF4444")
                );
            }
            case "thu_vien_tqb" -> storyBanner.showChapter(
                    "CHƯƠNG II  •  THƯ VIỆN TQB 23:30 (NĂM HAI)",
                    "KHI THỰC TẾ BẮT ĐẦU NGHIỀN NÁT ƯỚC MƠ",
                    "Ánh đèn huỳnh quang lạnh lẽo giữa đêm. Lại gần Linh [E] để trò chuyện, quét sạch Điểm F & Trượt Môn và nhặt [Ly Cà Phê Đá Tan] trên tầng cao."
            );
            case "phong_may_lab" -> {
                storyBanner.showChapter(
                        "CHƯƠNG II  •  PHÒNG MÁY TÍNH & LAB",
                        "VÒNG LẶP VÔ HẠN — CTDL & GIẢI THUẬT",
                        "Đồng hồ đếm ngược đỏ rực trên tường! Gặp Nam [E] nghe tình hình rồi đối mặt Boss CTDL & Giải Thuật — cẩn thận vùng tua ngược và đạn rẽ nhánh cây nhị phân!"
                );
                pendingBossIntro = new PendingBossIntro(
                        "CHƯƠNG II • VÒNG LẶP VÔ HẠN",
                        "THE INFINITE LOOP — CTDL & GIẢI THUẬT",
                        "Càng cố sửa bug không có tư duy cấu trúc, vòng lặp càng kéo cậu quay lại điểm bắt đầu!",
                        Color.web("#A855F7")
                );
            }
            case "stadium_hust" -> storyBanner.showChapter(
                    "CHƯƠNG III  •  SVĐ BÁCH KHOA ĐÊM MƯA (NĂM BA)",
                    "ĐÁY SÂU CỦA CÔ ĐỘC",
                    "Mưa rơi nặng hạt trên đường chạy Bách Khoa. Gặp Thầy Giáo Thể Chất [E] trên khán đài rồi vượt qua cơn bão Điểm F & Trượt Môn để trở về KTX!"
            );
            case "ktx_me_cung" -> {
                storyBanner.showChapter(
                        "CHƯƠNG III  •  KTX U ÁM & MÊ CUNG CODE",
                        "TRẬN ĐẤU GƯƠNG 1-VS-1",
                        "Bóng tối mang chính hình hài Minh Khôi đang đứng chờ phía trước — càng ít máu càng nhanh! Hãy lại gần đọc [Bức Thư Của Nam] [E] trước khi đối mặt Bản Ngã Hoài Nghi."
                );
                pendingBossIntro = new PendingBossIntro(
                        "CHƯƠNG III • ĐỐI DIỆN CHÍNH BẢN THÂN",
                        "THE DOUBT — BẢN NGÃ HOÀI NGHI",
                        "Mày thực sự nghĩ mình có thể tốt nghiệp sao?",
                        Color.web("#C084FC")
                );
            }
            case "khuon_vien_c1" -> storyBanner.showChapter(
                    "CHƯƠNG IV  •  KHUÔN VIÊN C1 NẮNG CHIỀU (NĂM TƯ)",
                    "THE AWAKENING — ĐỨNG DẬY SAU THẤT BẠI",
                    "Nắng chiều ấm áp trở lại trên sân C1! Tái hợp cùng Tuấn & Linh [E] rồi dọn dẹp tàn dư Trượt Môn và nhặt [Bản Vẽ Dự Án Chung]."
            );
            case "phong_nghien_cuu" -> {
                storyBanner.showChapter(
                        "CHƯƠNG IV  •  PHÒNG NGHIÊN CỨU & TRIỂN LÃM",
                        "TÀI NĂNG KHÔNG BẰNG SỰ KIÊN TRÌ",
                        "Gặp Thầy Hướng Dẫn [E] rồi hạ gục Kẻ Cầu Toàn (dùng Chưởng Choáng [I] để ngắt giao thức tự sửa chữa!) để mở cánh cửa Học Kỳ Cuối!"
                );
                pendingBossIntro = new PendingBossIntro(
                        "CHƯƠNG IV • CẠM BẪY CỦA SỰ CẦU TOÀN",
                        "THE PERFECTIONIST — CỖ MÁY CẦU TOÀN",
                        "99% vẫn là thất bại! Xóa hết đi làm lại từ đầu!",
                        Color.web("#14B8A6")
                );
            }
            case "giang_duong_b1" -> {
                storyBanner.showChapter(
                        "CHƯƠNG V  •  GIẢNG ĐƯỜNG B1 — HỘI TRƯỜNG BẢO VỆ",
                        "TRẬN CHIẾN CUỐI CÙNG",
                        "Hội đồng Bảo vệ Đồ Án Tốt Nghiệp đã sẵn sàng! Gặp Thầy Hướng Dẫn [E] rồi chinh phục Trùm Cuối Đồ Án (phá sạch BUG khi Khiên Deadline kích hoạt!)."
                );
                pendingBossIntro = new PendingBossIntro(
                        "CHƯƠNG V • HỌC KỲ CUỐI (THE LAST SEMESTER)",
                        "THE GRADUATION — HỘI ĐỒNG ĐỒ ÁN TỐT NGHIỆP",
                        "Năm năm trước, cậu đã hứa gì trước Cổng Parabol?",
                        Color.web("#FACC15")
                );
            }
            case "hanh_lang_tot_nghiep" -> storyBanner.showChapter(
                    "THE LAST DAY  •  HÀNH LANG LỄ TỐT NGHIỆP",
                    "MỌI NGƯỜI ĐỀU ĐANG CHỜ CẬU",
                    "Không còn áp lực hay quái vật nào nữa. Hãy trò chuyện với Nam, Linh, Tuấn, Thầy Hướng Dẫn [E] và bước tới gặp Minh Khôi (18 tuổi) ở cuối lễ đài nhấn [E]!"
            );
            default -> { }
        }
    }

    private static int resolveStudentYear(String roomId) {
        return switch (roomId) {
            case "cong_parabol", "cantin_d3", "giang_duong_d3" -> 1;
            case "thu_vien_tqb", "phong_may_lab" -> 2;
            case "stadium_hust", "ktx_me_cung" -> 3;
            case "khuon_vien_c1", "phong_nghien_cuu" -> 4;
            default -> 5;
        };
    }

    public String getRoomDisplayName(String roomId) {
        return switch (roomId) {
            case "cong_parabol" -> "Cổng Parabol";
            case "cantin_d3" -> "Căn Tin D3";
            case "giang_duong_d3" -> "Giảng Đường D3";
            case "thu_vien_tqb" -> "Thư Viện Tạ Quang Bửu";
            case "phong_may_lab" -> "Phòng Máy Tính & Lab";
            case "stadium_hust" -> "SVĐ Bách Khoa";
            case "ktx_me_cung" -> "Phòng KTX U Ám";
            case "khuon_vien_c1" -> "Khuôn Viên C1";
            case "phong_nghien_cuu" -> "Phòng Nghiên Cứu & Lab";
            case "giang_duong_b1" -> "Giảng Đường B1";
            case "hanh_lang_tot_nghiep" -> "Hành Lang Lễ Tốt Nghiệp";
            default -> roomId.replace('_', ' ');
        };
    }

    private void showNotification(String message, double seconds) {
        this.notificationMessage = message != null ? message : "";
        this.notificationTimer = Math.max(0.5, seconds);
    }

    private void stopShieldSfx() {
        if (shieldSfxPlaying) {
            SoundManager.getInstance().stopSfx("sfx_energy_shield");
            shieldSfxPlaying = false;
        }
    }

    private int getCurrentlyHeldDigitSlot() {
        if (pressedKeys.contains(KeyCode.DIGIT1) || pressedKeys.contains(KeyCode.NUMPAD1)) return 0;
        if (pressedKeys.contains(KeyCode.DIGIT2) || pressedKeys.contains(KeyCode.NUMPAD2)) return 1;
        if (pressedKeys.contains(KeyCode.DIGIT3) || pressedKeys.contains(KeyCode.NUMPAD3)) return 2;
        if (pressedKeys.contains(KeyCode.DIGIT4) || pressedKeys.contains(KeyCode.NUMPAD4)) return 3;
        if (pressedKeys.contains(KeyCode.DIGIT5) || pressedKeys.contains(KeyCode.NUMPAD5)) return 4;
        if (pressedKeys.contains(KeyCode.DIGIT6) || pressedKeys.contains(KeyCode.NUMPAD6)) return 5;
        return -1;
    }

    private static int mapDigitKeyToSlot(KeyCode code) {
        return switch (code) {
            case DIGIT1, NUMPAD1 -> 0;
            case DIGIT2, NUMPAD2 -> 1;
            case DIGIT3, NUMPAD3 -> 2;
            case DIGIT4, NUMPAD4 -> 3;
            case DIGIT5, NUMPAD5 -> 4;
            case DIGIT6, NUMPAD6 -> 5;
            default -> -1;
        };
    }

    private static KeyCode resolveKeyCode(KeyEvent e) {
        if (e == null) {
            return null;
        }
        KeyCode code = e.getCode();
        if (code != null && code != KeyCode.UNDEFINED) {
            return code;
        }
        String text = e.getText();
        if (text == null || text.isEmpty()) {
            return code;
        }
        return switch (text.toUpperCase(Locale.ROOT)) {
            case "W", "Ư" -> KeyCode.W;
            case "A", "Ă", "Â" -> KeyCode.A;
            case "S" -> KeyCode.S;
            case "D", "Đ" -> KeyCode.D;
            case "J" -> KeyCode.J;
            case "K" -> KeyCode.K;
            case "L" -> KeyCode.L;
            case "U" -> KeyCode.U;
            case "I" -> KeyCode.I;
            case "E", "Ê" -> KeyCode.E;
            case "1" -> KeyCode.DIGIT1;
            case "2" -> KeyCode.DIGIT2;
            case "3" -> KeyCode.DIGIT3;
            case "4" -> KeyCode.DIGIT4;
            case "5" -> KeyCode.DIGIT5;
            case "6" -> KeyCode.DIGIT6;
            default -> code;
        };
    }

    // --- Getters phục vụ kiểm thử tích hợp & kiểm tra trạng thái ---

    public String getCurrentRoomId() {
        return currentRoomId;
    }

    public Player getPlayer() {
        return player;
    }

    public List<Enemy> getActiveEnemies() {
        return Collections.unmodifiableList(activeEnemies);
    }

    public List<Platform> getElevatedPlatforms() {
        return Collections.unmodifiableList(elevatedPlatforms);
    }

    public ItemDropManager getItemDropManager() {
        return itemDropManager;
    }

    public GameHUD getGameHud() {
        return gameHud;
    }

    public IntegratedSpriteRenderer getSpriteRenderer() {
        return spriteRenderer;
    }

    public boolean isRoomCombatCleared(String roomId) {
        return combatClearedRooms.contains(roomId);
    }

    public Set<String> getCollectedRelics() {
        return Collections.unmodifiableSet(collectedRelics);
    }

    public Set<String> getTalkedNpcs() {
        return Collections.unmodifiableSet(talkedNpcs);
    }

    public boolean isDialogueActive() {
        return dialogueBox.isActive();
    }

    public int getCurrentWaveNumber() {
        return currentWaveNumber;
    }

    public int getTotalWavesInRoom() {
        return totalWavesInRoom;
    }

    public boolean hasPendingEnemyWave() {
        return !pendingWaveEnemies.isEmpty();
    }
}
