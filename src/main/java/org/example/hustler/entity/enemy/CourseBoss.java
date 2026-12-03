package org.example.hustler.entity.enemy;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcType;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.hustler.combat.InfiniteLoopZone;
import org.example.hustler.combat.Projectile;
import org.example.hustler.core.GameSettings;
import org.example.hustler.entity.Player;
import org.example.hustler.entity.enemy.ai.DesperateAttackStrategy;
import org.example.hustler.entity.enemy.ai.DsaPhaseStrategy;

import java.io.InputStream;
import java.util.List;

/**
 * Lớp Boss Môn Học tại Đại Học Bách Khoa Hà Nội (Đại Số, Giải Tích 1, CTDL &amp; GT, Hệ Điều Hành, Đồ Án Tốt Nghiệp):
 * <ul>
 *   <li><b>Giai đoạn Hỗ Trợ / Bất Tử Đầu Trận</b>: Khi mới vào trận, Boss chính bật trạng thái Bất Tử, triệu hồi
 *       <b>Boss phụ — "Kỳ Thi Giữa Kỳ" ({@link MidtermSubBoss})</b> và định kỳ mỗi {@code 8.0s} tung vùng tròn làm chậm diện rộng
 *       ({@link #SUPPORT_SLOW_ZONE_RADIUS} = {@code 184px}, chỉ làm chậm chứ không ngắt di chuyển).</li>
 *   <li><b>Trực Tiếp Xuất Trận &amp; Liên Tục Di Chuyển</b>: Khi Boss phụ bị hạ, Boss chính liên tục di chuyển linh hoạt,
 *       chỉ bật nhảy lên các <b>bục thấp lân cận</b> ({@link #MAX_LOW_PLATFORM_STEP_HEIGHT}), không nhảy trực tiếp từ mặt đất
 *       lên bục cao nhất, và tự động tụt xuống khỏi bục ({@link #dropDownFromPlatform()}).</li>
 *   <li><b>Triệu Hồi Đội Lính Gác (Có Giới Hạn Số Lượng)</b>: Kích hoạt ngay lập tức khi Boss bước vào trận chiến ({@code 5} đơn vị nhỏ
 *       {@link GuardMinionEnemy}, giãn cách {@code 1.0s}/con, hồi chiêu {@code 18.0s}), <b>giới hạn tối đa {@link #MAX_ACTIVE_GUARDS} = 5
 *       Lính Gác đang sống cùng lúc</b> (chỉ triệu hồi bù khi có Lính Gác bị hạ, tuyệt đối không triệu hồi vô hạn).</li>
 *   <li><b>Tuyệt Kỹ Dịch Chuyển &amp; Đánh Xa Diện Rộng (Ải Năm 3 &amp; Năm 4 ở độ khó Khó / Ác Mộng)</b>:
 *     <ul>
 *       <li>Ở mức <b>Khó ({@link GameSettings.Difficulty#HARD})</b>: Khi máu xuống dưới {@code 50%}, Boss chính ngừng triệu hồi Lính Gác,
 *           dịch chuyển ra xa người chơi nhất có thể (cách rìa màn hình {@link #TELEPORT_EDGE_MARGIN}) rồi tung loạt đạn diện rộng
 *           phủ khắp màn hình (<b>không gây choáng</b>).</li>
 *       <li>Ở mức <b>Ác Mộng ({@link GameSettings.Difficulty#NIGHTMARE})</b>: Ngừng triệu hồi Lính Gác khi máu xuống dưới {@code 50%},
 *           và dịch chuyển ra xa + xả đạn diện rộng (không gây choáng) <b>2 lần</b> — mỗi lần khi Boss mất {@code 1/3} máu
 *           (tại mốc {@code <= 2/3} máu và {@code <= 1/3} máu).</li>
 *     </ul>
 *   </li>
 * </ul>
 */
public class CourseBoss extends PlatformEnemy {

    public static final double DEFAULT_WIDTH = 92.0;
    public static final double DEFAULT_HEIGHT = 112.0;
    public static final double PHASE_1_THRESHOLD = 0.65;
    public static final double PHASE_3_THRESHOLD = 0.30;

    /**
     * Trọng lực và lực nhảy vừa đủ lên bục thấp (~225px độ cao cực đại), không nhảy thẳng từ mặt đất lên bục cao nhất.
     */
    public static final double GRAVITY = 1250.0;
    public static final double JUMP_VELOCITY = -750.0;
    public static final double MAX_LOW_PLATFORM_STEP_HEIGHT = 205.0;
    public static final double MAX_LOW_PLATFORM_HORIZONTAL_GAP = 120.0;
    public static final double FAST_BOSS_MIN_SPEED = 135.0;
    public static final double BOSS_RANGED_STUN_DURATION = 0.45;
    public static final double BASE_SUPPORT_CONTROL_INTERVAL = 8.0;
    /**
     * Bán kính vùng tròn làm chậm hỗ trợ (mở rộng gấp đôi từ 92.0 lên 184.0).
     */
    public static final double SUPPORT_SLOW_ZONE_RADIUS = 184.0;

    /**
     * Chiêu triệu hồi Lính Gác của Boss chính: tối đa 5 con đang sống cùng lúc, giãn cách 1.0s/con, hồi chiêu 18.0s.
     */
    public static final int GUARD_SQUAD_SIZE = 5;
    public static final int MAX_ACTIVE_GUARDS = GUARD_SQUAD_SIZE;
    public static final double BASE_GUARD_SUMMON_COOLDOWN = 18.0;
    public static final double GUARD_SUMMON_STEP_INTERVAL = 1.0;
    private static final double[] GUARD_POST_OFFSETS = {-110.0, 110.0, -185.0, 185.0, 0.0};

    /**
     * Thông số tuyệt kỹ Dịch Chuyển & Đánh Xa Diện Rộng ở Ải Năm 3 & Năm 4 (độ khó Khó / Ác Mộng).
     */
    public static final double TELEPORT_EDGE_MARGIN = 110.0;
    public static final double HARD_TELEPORT_HP_THRESHOLD = 0.50;
    public static final double NIGHTMARE_FIRST_TELEPORT_HP_THRESHOLD = 2.0 / 3.0;
    public static final double NIGHTMARE_SECOND_TELEPORT_HP_THRESHOLD = 1.0 / 3.0;
    public static final double STOP_GUARD_SUMMON_HP_THRESHOLD = 0.50;
    public static final double TELEPORT_BARRAGE_CHANNEL_DURATION = 1.05;
    public static final int WIDE_BARRAGE_PRIMARY_PROJECTILE_COUNT = 9;
    public static final int WIDE_BARRAGE_SECONDARY_PROJECTILE_COUNT = 8;

    private static final Color CORE_STUNNED = Color.web("#FF8F00");
    private static final Color CORE_PHASE_1 = Color.web("#00695C");
    private static final Color CORE_PHASE_2 = Color.web("#E65100");
    private static final Color CORE_PHASE_3 = Color.web("#B71C1C");

    private static final Color BORDER_SLOWED = Color.web("#00E5FF");
    private static final Color BORDER_PHASE_1 = Color.web("#50E3C2");
    private static final Color BORDER_PHASE_2 = Color.web("#FFD740");
    private static final Color BORDER_PHASE_3 = Color.web("#FF1744");

    private static final Color TELEPORT_AURA_FILL = Color.rgb(224, 64, 251, 0.22);
    private static final Color TELEPORT_AURA_STROKE = Color.web("#E040FB");
    private static final Color BARRAGE_PRIMARY_COLOR = Color.web("#E040FB");
    private static final Color BARRAGE_SECONDARY_COLOR = Color.web("#FF4081");
    private static final Color AFTERIMAGE_COLOR = Color.rgb(80, 227, 194, 0.18);
    private static final Color SHIELD_AURA_FILL = Color.rgb(0, 229, 255, 0.16);
    private static final Color SHIELD_AURA_STROKE = Color.web("#00E5FF");
    private static final Color SLASH_ARC_COLOR = Color.web("#FF5252");
    private static final Color LEG_COLOR = Color.web("#37474F");
    private static final Color HEAD_COLOR = Color.web("#263238");
    private static final Color STAFF_COLOR = Color.web("#CFD8DC");
    private static final Color STAFF_ORB_ATTACK = Color.web("#FFEA00");

    private static final Color HUD_PANEL_BG = Color.rgb(18, 18, 30, 0.90);
    private static final Color HUD_BAR_BG = Color.web("#262638");
    private static final Color HUD_SHIELD_HP_COLOR = Color.web("#00B0FF");
    private static final Color HUD_PHASE2_HP_COLOR = Color.web("#FFAB00");
    private static final Color HUD_DIVIDER_COLOR = Color.rgb(255, 255, 255, 0.70);
    private static final Color HUD_BORDER_COLOR = Color.web("#E0E0EC");

    private static final Font BADGE_FONT = Font.font("Monospaced", FontWeight.EXTRA_BOLD, 16);
    private static final Font CODE_FONT = Font.font("SansSerif", FontWeight.BOLD, 12);
    private static final Font HUD_TITLE_FONT = Font.font("SansSerif", FontWeight.BOLD, 14);
    private static final Font HUD_HP_FONT = Font.font("Monospaced", FontWeight.BOLD, 13);

    private final int academicYear;
    private final String courseCode;
    private final String badgeText;
    private final String trapZoneLabel;
    private int currentPhase = 1;
    private Image sprite;

    // Cơ chế Bất tử đầu trận + Triệu hồi Boss phụ "Kỳ Thi Giữa Kỳ" + Tung vùng làm chậm hỗ trợ
    private boolean shieldActive = false;
    private MidtermSubBoss midtermSubBoss = null;
    private boolean subBossSummoned = false;
    private double supportControlCooldownTimer = 0.0;

    // Bộ triệu hồi đội Lính Gác dùng chung (tối đa 5 con đang sống cùng lúc, giãn cách 1s/con, hồi chiêu 18s)
    private final GuardSquadSummoner guardSummoner;

    // Trạng thái Dịch Chuyển + Đánh Xa Diện Rộng (Ải 3 & 4 ở độ khó Khó / Ác Mộng)
    private boolean hardTeleportTriggered = false;
    private boolean nightmareTeleport1Triggered = false;
    private boolean nightmareTeleport2Triggered = false;
    private int teleportCount = 0;
    private double teleportBarrageTimer = 0.0;
    private boolean pendingSecondaryBarrageVolley = false;

    public CourseBoss(String name, int academicYear, String courseCode, String badgeText,
                      String trapZoneLabel, double x, double y,
                      double maxHealth, double damage, double speed) {
        super(name, x, y, DEFAULT_WIDTH, DEFAULT_HEIGHT,
                maxHealth, damage, Math.max(speed, FAST_BOSS_MIN_SPEED),
                new DsaPhaseStrategy(1, trapZoneLabel),
                GRAVITY, JUMP_VELOCITY, 1.40,
                MAX_LOW_PLATFORM_STEP_HEIGHT, MAX_LOW_PLATFORM_HORIZONTAL_GAP,
                50.0, 185.0,
                8.0, 18.0,
                0.30, 0.55, 90.0,
                false);
        this.academicYear = academicYear;
        this.courseCode = courseCode != null ? courseCode : "MI1111";
        this.badgeText = badgeText != null ? badgeText : "BOSS";
        this.trapZoneLabel = trapZoneLabel != null ? trapZoneLabel : "while(true)";
        this.guardSummoner = new GuardSquadSummoner(
                this, MAX_ACTIVE_GUARDS, BASE_GUARD_SUMMON_COOLDOWN, GUARD_SUMMON_STEP_INTERVAL, GUARD_POST_OFFSETS);
    }

    protected void loadSpriteFromResource(String resourcePath) {
        if (resourcePath == null) {
            return;
        }
        try (InputStream is = getClass().getResourceAsStream(resourcePath)) {
            if (is != null) {
                this.sprite = new Image(is);
            }
        } catch (Exception ignored) {
        }
    }

    @Override
    protected boolean canNavigatePlatforms() {
        return teleportBarrageTimer <= 0 && !isInvulnerableUntilMinionsSpawned();
    }

    @Override
    public void triggerMeleeSmashAnimation() {
        super.triggerMeleeSmashAnimation(0.32);
    }

    private void adoptSurvivingSubBossGuards() {
        if (midtermSubBoss != null) {
            guardSummoner.adoptSurvivingGuards(midtermSubBoss.getActiveGuards());
        }
    }

    public int getActiveGuardCount() {
        return guardSummoner.getActiveGuardCount();
    }

    public List<GuardMinionEnemy> getActiveGuards() {
        return guardSummoner.getActiveGuards();
    }

    /**
     * Kích hoạt trạng thái Bất Tử đầu trận: Boss chính sẽ triệu hồi Boss phụ "Kỳ Thi Giữa Kỳ"
     * và miễn nhiễm sát thương cũng như hiệu ứng choáng/làm chậm cho đến khi Boss phụ bị tiêu diệt.
     */
    public CourseBoss enableSpawnProtectionShield() {
        this.shieldActive = true;
        if (!subBossSummoned) {
            summonMidtermSubBoss();
        }
        return this;
    }

    /**
     * Triệu hồi Boss phụ yếu hơn ("Kỳ Thi Giữa Kỳ" - {@link MidtermSubBoss}) ra giao chiến với người chơi.
     */
    public MidtermSubBoss summonMidtermSubBoss() {
        if (midtermSubBoss != null && !midtermSubBoss.isDead() && midtermSubBoss.isActive()) {
            return midtermSubBoss;
        }
        double spawnX = Math.max(120.0, this.x - 160.0);
        double spawnY = this.y + (this.height - MidtermSubBoss.DEFAULT_HEIGHT);
        double subMaxHp = Math.max(180.0, this.baseMaxHealth * 0.45);
        double subDamage = Math.max(11.0, this.baseDamage * 0.65);
        double subSpeed = Math.max(145.0, this.speed * 1.05);

        midtermSubBoss = new MidtermSubBoss(this.name, this.courseCode, spawnX, spawnY, subMaxHp, subDamage, subSpeed);
        midtermSubBoss.setRoomWidth(this.roomWidth);
        midtermSubBoss.setTarget(this.target);
        if (this.knownPlatforms != null) {
            midtermSubBoss.setKnownPlatforms(this.knownPlatforms);
        }
        spawnMinion(midtermSubBoss);

        subBossSummoned = true;
        shieldActive = true;
        return midtermSubBoss;
    }

    /**
     * Triệu hồi 1 đơn vị nhỏ {@link GuardMinionEnemy} giữ vai trò Lính Gác quanh Boss chính (tối đa {@link #MAX_ACTIVE_GUARDS} con đang sống).
     */
    public GuardMinionEnemy summonGuardMinion(int indexInWave) {
        return guardSummoner.summonOne(indexInWave);
    }

    public boolean isHighStageTeleportBoss() {
        return academicYear == 3 || academicYear == 4;
    }

    public boolean isTeleportBarrageDifficultyActive() {
        GameSettings.Difficulty difficulty = GameSettings.getCurrentDifficulty();
        return isHighStageTeleportBoss()
                && (difficulty == GameSettings.Difficulty.HARD || difficulty == GameSettings.Difficulty.NIGHTMARE);
    }

    /**
     * Ở Ải Năm 3 &amp; Năm 4 với độ khó Khó / Ác Mộng: Boss chính ngừng triệu hồi Lính Gác khi máu xuống dưới 50%.
     */
    public boolean isGuardSummoningHalted() {
        return isTeleportBarrageDifficultyActive() && getHealthPercentage() < STOP_GUARD_SUMMON_HP_THRESHOLD;
    }

    private void updateGuardSummoning(double deltaTime) {
        guardSummoner.update(deltaTime, this::isGuardSummoningHalted, this::adoptSurvivingSubBossGuards);
    }

    /**
     * Kiểm tra mốc máu để kích hoạt Dịch Chuyển ra xa người chơi nhất có thể (cách rìa màn hình 1 khoảng)
     * kèm loạt Đánh Xa Diện Rộng (không gây choáng) cho Boss chính ở Ải Năm 3 &amp; Năm 4.
     */
    private void checkAndTriggerSpecialTeleport() {
        if (isDead() || !active || isInvulnerableUntilMinionsSpawned() || !isHighStageTeleportBoss()) {
            return;
        }
        if (teleportBarrageTimer > 0 || this.target == null) {
            return;
        }

        GameSettings.Difficulty difficulty = GameSettings.getCurrentDifficulty();
        double hpRatio = getHealthPercentage();

        if (difficulty == GameSettings.Difficulty.HARD) {
            if (!hardTeleportTriggered && hpRatio < HARD_TELEPORT_HP_THRESHOLD) {
                hardTeleportTriggered = true;
                executeFarEdgeTeleportAndWideBarrage(this.target);
            }
        } else if (difficulty == GameSettings.Difficulty.NIGHTMARE) {
            if (!nightmareTeleport1Triggered && hpRatio <= NIGHTMARE_FIRST_TELEPORT_HP_THRESHOLD + 1e-9) {
                nightmareTeleport1Triggered = true;
                executeFarEdgeTeleportAndWideBarrage(this.target);
            } else if (nightmareTeleport1Triggered && !nightmareTeleport2Triggered
                    && hpRatio <= NIGHTMARE_SECOND_TELEPORT_HP_THRESHOLD + 1e-9) {
                nightmareTeleport2Triggered = true;
                executeFarEdgeTeleportAndWideBarrage(this.target);
            }
        }
    }

    private void executeFarEdgeTeleportAndWideBarrage(Player targetPlayer) {
        double leftCandidateX = TELEPORT_EDGE_MARGIN;
        double rightCandidateX = Math.max(leftCandidateX, roomWidth - TELEPORT_EDGE_MARGIN - this.width);
        double playerCenterX = (targetPlayer != null) ? targetPlayer.getCenterX() : (roomWidth * 0.5);

        double distIfLeft = Math.abs((leftCandidateX + this.width * 0.5) - playerCenterX);
        double distIfRight = Math.abs((rightCandidateX + this.width * 0.5) - playerCenterX);

        this.x = (distIfRight >= distIfLeft) ? rightCandidateX : leftCandidateX;
        this.y = this.lastGroundY - this.height;
        this.vx = 0.0;
        this.vy = 0.0;
        this.onGround = true;
        this.onPlatform = false;
        this.platformDropTimer = 0.0;
        this.stunned = false;
        this.stunTimer = 0.0;
        this.facingDirection = (playerCenterX >= getCenterX()) ? 1 : -1;

        this.teleportCount++;
        this.teleportBarrageTimer = TELEPORT_BARRAGE_CHANNEL_DURATION;
        this.pendingSecondaryBarrageVolley = true;

        if (isGuardSummoningHalted()) {
            guardSummoner.haltPendingWave();
        }

        triggerAttackAnimation();
        fireWideAreaNonStunningBarrage(targetPlayer, false);
    }

    /**
     * Tung loạt đạn đánh xa diện rộng (hình quạt rộng phủ khắp chiều cao phòng đấu) và TUYỆT ĐỐI KHÔNG gây choáng.
     */
    private void fireWideAreaNonStunningBarrage(Player targetPlayer, boolean secondStaggeredWave) {
        double originX = getCenterX();
        double originY = getCenterY() - 6.0;

        double baseAngle;
        if (targetPlayer != null) {
            double dx = targetPlayer.getCenterX() - originX;
            double dy = (targetPlayer.getCenterY() - originY) * 0.35;
            baseAngle = Math.atan2(dy, Math.abs(dx) < 1.0 ? facingDirection : dx);
        } else {
            baseAngle = (facingDirection >= 0) ? 0.0 : Math.PI;
        }

        int count = secondStaggeredWave ? WIDE_BARRAGE_SECONDARY_PROJECTILE_COUNT : WIDE_BARRAGE_PRIMARY_PROJECTILE_COUNT;
        double halfSpreadDeg = secondStaggeredWave ? 42.0 : 48.0;
        double bulletSpeed = secondStaggeredWave ? 420.0 : 390.0;
        Color orbColor = secondStaggeredWave ? BARRAGE_SECONDARY_COLOR : BARRAGE_PRIMARY_COLOR;
        double stepDeg = (2.0 * halfSpreadDeg) / (count - 1);

        for (int i = 0; i < count; i++) {
            double offsetRad = Math.toRadians(-halfSpreadDeg + i * stepDeg);
            double angle = baseAngle + offsetRad;

            Projectile wideShot = new Projectile(
                    originX - 9.0,
                    originY - 9.0,
                    18.0, 18.0,
                    Math.cos(angle) * bulletSpeed,
                    Math.sin(angle) * bulletSpeed,
                    this.damage * 0.90,
                    true,
                    5.5,
                    orbColor
            ).withStunDuration(0.0);
            spawnProjectile(wideShot);
        }
    }

    public boolean isMidtermSubBossDefeated() {
        return subBossSummoned && (midtermSubBoss == null || midtermSubBoss.isDead() || !midtermSubBoss.isActive());
    }

    public boolean isInvulnerableUntilMinionsSpawned() {
        if (!shieldActive) {
            return false;
        }
        if (!subBossSummoned) {
            return true;
        }
        if (isMidtermSubBossDefeated()) {
            shieldActive = false;
            return false;
        }
        return true;
    }

    public boolean isInvulnerableWhileSubBossAlive() {
        return isInvulnerableUntilMinionsSpawned();
    }

    /**
     * Tung vùng tròn làm chậm diện rộng hỗ trợ (bán kính gấp đôi = {@code 184px}, chỉ làm chậm chứ không trói chân).
     */
    public InfiniteLoopZone castSupportCrowdControl(Player targetPlayer) {
        double zoneX = (targetPlayer != null) ? targetPlayer.getCenterX() : this.getCenterX() - 200.0;
        double zoneY = (targetPlayer != null) ? targetPlayer.getCenterY() : this.getCenterY();

        InfiniteLoopZone zone = new InfiniteLoopZone(
                zoneX, zoneY,
                SUPPORT_SLOW_ZONE_RADIUS, 3.0, 0.42,
                this.damage * 0.12
        ).withLabel(trapZoneLabel);
        spawnLoopZone(zone);

        if (targetPlayer != null && !targetPlayer.isDead()) {
            zone.applyEffectIfInside(targetPlayer, 0.0);
        }
        return zone;
    }

    public double getEffectiveSupportControlInterval() {
        return BASE_SUPPORT_CONTROL_INTERVAL * GameSettings.getBossCooldownMultiplier();
    }

    public double getEffectiveGuardSummonCooldown() {
        return guardSummoner.getEffectiveCooldown();
    }

    public int getSummonedGuardCount() {
        return guardSummoner.getTotalSummonedCount();
    }

    public int getPendingGuardsToSummon() {
        return guardSummoner.getPendingToSummon();
    }

    public int getTeleportCount() {
        return teleportCount;
    }

    public boolean isTeleportBarraging() {
        return teleportBarrageTimer > 0;
    }

    @Override
    public void applyStun(double durationSeconds) {
        if (isInvulnerableUntilMinionsSpawned() || teleportBarrageTimer > 0) {
            return;
        }
        super.applyStun(durationSeconds);
    }

    @Override
    public boolean tryApplyHitStun(double durationSeconds, double resistanceCooldownSeconds) {
        if (isInvulnerableUntilMinionsSpawned() || teleportBarrageTimer > 0) {
            return false;
        }
        return super.tryApplyHitStun(durationSeconds, resistanceCooldownSeconds);
    }

    @Override
    public void applySlow(double factor, double durationSeconds) {
        if (isInvulnerableUntilMinionsSpawned()) {
            return;
        }
        super.applySlow(factor, durationSeconds);
    }

    @Override
    public void update(double deltaTime, Player player) {
        if (!active || isDead()) {
            return;
        }
        if (player != null) {
            this.target = player;
        }

        // Nếu đang bật khiên đầu trận mà chưa triệu hồi Boss phụ "Kỳ Thi Giữa Kỳ" thì triệu hồi ngay
        if (shieldActive && !subBossSummoned) {
            summonMidtermSubBoss();
        }

        // Trong khi Boss phụ còn sống: Boss chính bất tử, đứng ngoài tung vùng làm chậm hỗ trợ
        if (isInvulnerableUntilMinionsSpawned()) {
            updatePlatformTimers(deltaTime);
            updateCrowdControlTimers(deltaTime);
            if (attackAnimTimer > 0) {
                attackAnimTimer = Math.max(0.0, attackAnimTimer - deltaTime);
            }
            vx = 0;
            animTimer += deltaTime * 3.5;
            if (this.target != null) {
                facingDirection = (this.target.getCenterX() >= this.getCenterX()) ? 1 : -1;
            }
            if (deltaTime > 0) {
                supportControlCooldownTimer += deltaTime;
                double interval = getEffectiveSupportControlInterval();
                if (supportControlCooldownTimer >= interval) {
                    supportControlCooldownTimer -= interval;
                    castSupportCrowdControl(this.target);
                }
            }
            return;
        }

        // Kiểm tra kích hoạt Dịch Chuyển + Đánh Xa Diện Rộng cho Boss Ải Năm 3 & Năm 4 (Khó / Ác Mộng)
        checkAndTriggerSpecialTeleport();

        // Trong nhịp dừng ngắn ngay sau khi dịch chuyển ra xa, Boss đứng tại chỗ xả loạt đạn diện rộng (không gây choáng)
        if (teleportBarrageTimer > 0) {
            double channelDt = Math.min(deltaTime, teleportBarrageTimer);
            double remainingDt = Math.max(0.0, deltaTime - channelDt);

            updatePlatformTimers(channelDt);
            updateCrowdControlTimers(channelDt);
            teleportBarrageTimer = Math.max(0.0, teleportBarrageTimer - channelDt);
            vx = 0;
            animTimer += channelDt * 5.0;
            if (attackAnimTimer > 0) {
                attackAnimTimer = Math.max(0.0, attackAnimTimer - channelDt);
            }
            if (this.target != null) {
                facingDirection = (this.target.getCenterX() >= this.getCenterX()) ? 1 : -1;
            }
            if (pendingSecondaryBarrageVolley && teleportBarrageTimer <= TELEPORT_BARRAGE_CHANNEL_DURATION * 0.52) {
                pendingSecondaryBarrageVolley = false;
                triggerAttackAnimation();
                fireWideAreaNonStunningBarrage(this.target, true);
            }
            updateGuardSummoning(channelDt);

            if (teleportBarrageTimer > 0) {
                return;
            }
            checkAndTriggerSpecialTeleport();
            if (teleportBarrageTimer > 0 || remainingDt <= 0) {
                return;
            }
            super.update(remainingDt, player);
            updateGuardSummoning(remainingDt);
            return;
        }

        // Khi Boss phụ "Kỳ Thi Giữa Kỳ" đã bị đánh bại -> Boss chính trực tiếp tham chiến & gọi Lính Gác (giới hạn tối đa 5 con)
        super.update(deltaTime, player);
        updateGuardSummoning(deltaTime);
    }

    @Override
    protected void onBeforeStrategyUpdate(double deltaTime, Player player) {
        super.onBeforeStrategyUpdate(deltaTime, player);
        evaluatePhaseTransition();
    }

    @Override
    public void takeDamage(double amount) {
        if (isInvulnerableUntilMinionsSpawned()) {
            return;
        }
        super.takeDamage(amount);
    }

    @Override
    protected void onDamaged(double amount) {
        super.onDamaged(amount);
        syncStateAfterHealthChange();
    }

    @Override
    public void setHealth(double health) {
        super.setHealth(health);
        if (!isDead()) {
            syncStateAfterHealthChange();
        }
    }

    private void syncStateAfterHealthChange() {
        evaluatePhaseTransition();
        if (isGuardSummoningHalted()) {
            guardSummoner.haltPendingWave();
        }
        checkAndTriggerSpecialTeleport();
    }

    public void evaluatePhaseTransition() {
        if (isDead()) {
            return;
        }

        double ratio = getHealthPercentage();
        if (ratio < PHASE_3_THRESHOLD) {
            if (currentPhase != 3 || !(strategy instanceof DesperateAttackStrategy)) {
                currentPhase = 3;
                setStrategy(new DesperateAttackStrategy());
            }
        } else if (ratio <= PHASE_1_THRESHOLD) {
            if (currentPhase != 2) {
                currentPhase = 2;
                if (strategy instanceof DsaPhaseStrategy dsaStrategy) {
                    dsaStrategy.setPhase(2);
                } else {
                    setStrategy(new DsaPhaseStrategy(2, trapZoneLabel));
                }
            }
        } else {
            if (currentPhase != 1) {
                currentPhase = 1;
                if (strategy instanceof DsaPhaseStrategy dsaStrategy) {
                    dsaStrategy.setPhase(1);
                } else {
                    setStrategy(new DsaPhaseStrategy(1, trapZoneLabel));
                }
            }
        }
    }

    public int getCurrentPhase() {
        return currentPhase;
    }

    public int getAcademicYear() {
        return academicYear;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public String getBadgeText() {
        return badgeText;
    }

    public MidtermSubBoss getMidtermSubBoss() {
        return midtermSubBoss;
    }

    public int getSummonedMinionCount() {
        return (subBossSummoned ? 1 : 0) + guardSummoner.getTotalSummonedCount();
    }

    public void setShieldActive(boolean shieldActive) {
        this.shieldActive = shieldActive;
    }

    public String getPhaseStatusText() {
        if (isInvulnerableUntilMinionsSpawned()) {
            double subHpPct = (midtermSubBoss != null) ? (midtermSubBoss.getHealthPercentage() * 100.0) : 100.0;
            return String.format("BẤT TỬ + LÀM CHẬM HỖ TRỢ (Hạ Boss phụ 'Kỳ Thi Giữa Kỳ' [%.0f%% HP] để Boss chính xuất trận!)",
                    subHpPct);
        }
        if (teleportBarrageTimer > 0) {
            return "DỊCH CHUYỂN XA + ĐÁNH XA DIỆN RỘNG!";
        }
        String ccSuffix = "";
        if (isStunned()) {
            ccSuffix = " [BỊ CHOÁNG!]";
        } else if (isSlowed()) {
            ccSuffix = " [BỊ LÀM CHẬM!]";
        }
        String basePhase = switch (currentPhase) {
            case 1 -> "PHASE 1: Liên Tục Di Chuyển & Cận Chiến / Đánh Xa";
            case 2 -> "PHASE 2: Cuối Kỳ Tăng Tốc & Vùng Làm Chậm Rộng";
            case 3 -> "PHASE 3: Tuyệt Kỹ Cuối Kỳ & Bão Đạn 360°";
            default -> "PHASE " + currentPhase;
        };
        return basePhase + ccSuffix;
    }

    @Override
    public void render(GraphicsContext gc) {
        if (!active || isDead() || gc == null) {
            return;
        }

        if (sprite != null && !sprite.isError()) {
            gc.drawImage(sprite, x, y, width, height);
            renderCrowdControlEffects(gc);
            renderBossHud(gc);
            return;
        }

        Color coreColor = isStunned()
                ? CORE_STUNNED
                : switch (currentPhase) {
            case 1 -> CORE_PHASE_1;
            case 2 -> CORE_PHASE_2;
            default -> CORE_PHASE_3;
        };
        Color borderColor = isSlowed()
                ? BORDER_SLOWED
                : switch (currentPhase) {
            case 1 -> BORDER_PHASE_1;
            case 2 -> BORDER_PHASE_2;
            default -> BORDER_PHASE_3;
        };

        double cx = getCenterX();
        double cy = getCenterY();
        double stride = isStunned() ? 0.0 : Math.sin(animTimer * 1.35) * 9.5;
        double staffRaise = isAttackAnimating() ? -20.0 : 0.0;

        if (teleportBarrageTimer > 0) {
            gc.setFill(TELEPORT_AURA_FILL);
            gc.fillOval(x - 28, y - 20, width + 56, height + 36);
            gc.setStroke(TELEPORT_AURA_STROKE);
            gc.setLineWidth(3.5);
            gc.strokeOval(x - 28, y - 20, width + 56, height + 36);
        }

        if (!isStunned() && !isSlowed() && Math.abs(vx) > 125.0 && !isInvulnerableUntilMinionsSpawned()) {
            gc.setFill(AFTERIMAGE_COLOR);
            gc.fillRoundRect(x - facingDirection * 22 + 8, y + 26, width - 16, height - 50, 16, 16);
        }

        if (isInvulnerableUntilMinionsSpawned()) {
            gc.setFill(SHIELD_AURA_FILL);
            gc.fillOval(x - 24, y - 18, width + 48, height + 32);
            gc.setStroke(SHIELD_AURA_STROKE);
            gc.setLineWidth(3.0);
            gc.strokeOval(x - 24, y - 18, width + 48, height + 32);
        }

        if (isMeleeSmashing()) {
            gc.setStroke(SLASH_ARC_COLOR);
            gc.setLineWidth(9.0);
            double slashX = (facingDirection >= 0) ? cx : (cx - 135);
            gc.strokeArc(slashX, y + 8, 135, 96, facingDirection >= 0 ? -65 : 115, 130, ArcType.OPEN);
        }

        gc.setStroke(LEG_COLOR);
        gc.setLineWidth(10.0);
        gc.strokeLine(cx - 16, y + height - 28, cx - 18 + stride, y + height);
        gc.strokeLine(cx + 16, y + height - 28, cx + 18 - stride, y + height);

        gc.setFill(coreColor);
        gc.fillRoundRect(x + 8, y + 26, width - 16, height - 50, 16, 16);
        gc.setStroke(borderColor);
        gc.setLineWidth(3.5);
        gc.strokeRoundRect(x + 8, y + 26, width - 16, height - 50, 16, 16);

        gc.setFill(HEAD_COLOR);
        gc.fillOval(cx - 20, y + 2, 40, 30);
        gc.setStroke(borderColor);
        gc.setLineWidth(2.5);
        gc.strokeOval(cx - 20, y + 2, 40, 30);

        gc.setFill(borderColor);
        gc.fillOval(cx - 10, y + 12, 7, 7);
        gc.fillOval(cx + 3, y + 12, 7, 7);

        double staffX = cx + facingDirection * (width * 0.52 + (isMeleeSmashing() ? 24.0 : 0.0));
        double staffTopY = y + 12 + staffRaise + (isMeleeSmashing() ? 28.0 : 0.0);
        gc.setStroke(STAFF_COLOR);
        gc.setLineWidth(6.0);
        gc.strokeLine(cx + facingDirection * 20, y + 48, staffX, y + 36 + staffRaise * 0.5);
        gc.strokeLine(staffX, y + 80, staffX, staffTopY);

        gc.setFill(isAttackAnimating() ? STAFF_ORB_ATTACK : borderColor);
        gc.fillOval(staffX - 10, staffTopY - 14, 20, 20);

        gc.setFill(Color.WHITE);
        gc.setFont(BADGE_FONT);
        gc.fillText(badgeText, cx - 22, cy - 2);
        gc.setFont(CODE_FONT);
        gc.fillText(courseCode + " [P" + currentPhase + "]", cx - 28, cy + 18);

        renderCrowdControlEffects(gc);
        renderBossHud(gc);
    }

    private void renderBossHud(GraphicsContext gc) {
        double canvasWidth = gc.getCanvas() != null ? gc.getCanvas().getWidth() : DEFAULT_ROOM_WIDTH;
        double barWidth = 760.0;
        double barHeight = 20.0;
        double barX = (canvasWidth - barWidth) / 2.0;
        double barY = 44.0;

        gc.setFill(HUD_PANEL_BG);
        gc.fillRoundRect(barX - 20, barY - 30, barWidth + 40, barHeight + 54, 12, 12);

        boolean shielded = isInvulnerableUntilMinionsSpawned();
        gc.setFill(shielded ? SHIELD_AURA_STROKE : BORDER_PHASE_2);
        gc.setFont(HUD_TITLE_FONT);
        String title = String.format("BOSS NĂM %d (%s): %s — %s",
                academicYear, courseCode, name, getPhaseStatusText());
        gc.fillText(title, barX - 6, barY - 9);

        gc.setFill(HUD_BAR_BG);
        gc.fillRoundRect(barX, barY, barWidth, barHeight, 6, 6);

        Color hpColor = shielded
                ? HUD_SHIELD_HP_COLOR
                : switch (currentPhase) {
            case 1 -> BORDER_PHASE_1;
            case 2 -> HUD_PHASE2_HP_COLOR;
            default -> BORDER_PHASE_3;
        };
        double fillWidth = Math.max(0.0, barWidth * getHealthPercentage());
        gc.setFill(hpColor);
        gc.fillRoundRect(barX, barY, fillWidth, barHeight, 6, 6);

        gc.setStroke(HUD_DIVIDER_COLOR);
        gc.setLineWidth(1.5);
        double mark65 = barX + barWidth * PHASE_1_THRESHOLD;
        double mark30 = barX + barWidth * PHASE_3_THRESHOLD;
        gc.strokeLine(mark65, barY, mark65, barY + barHeight);
        gc.strokeLine(mark30, barY, mark30, barY + barHeight);

        gc.setStroke(HUD_BORDER_COLOR);
        gc.strokeRoundRect(barX, barY, barWidth, barHeight, 6, 6);

        gc.setFill(Color.WHITE);
        gc.setFont(HUD_HP_FONT);
        String hpText = String.format("%.0f / %.0f HP (%.0f%%)", health, maxHealth, getHealthPercentage() * 100.0);
        gc.fillText(hpText, barX + barWidth / 2.0 - 75, barY + 15);
    }
}
