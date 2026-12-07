package org.example.hustler.entity.enemy;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcType;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import org.example.hustler.combat.InfiniteLoopZone;
import org.example.hustler.core.GameSettings;
import org.example.hustler.entity.Player;
import org.example.hustler.entity.enemy.ai.DesperateAttackStrategy;
import org.example.hustler.entity.enemy.ai.DsaPhaseStrategy;
import org.example.hustler.entity.enemy.boss.GuardSquadProfile;
import org.example.hustler.entity.enemy.boss.InvulnerabilityRule;
import org.example.hustler.entity.enemy.boss.MatrixLaserSupportBehavior;
import org.example.hustler.entity.enemy.boss.MidtermSubBossRule;
import org.example.hustler.entity.enemy.boss.PhaseThresholdAction;
import org.example.hustler.entity.enemy.boss.SupportZoneBehavior;
import org.example.hustler.entity.enemy.boss.WideBarrageTeleportThresholdAction;

import java.io.InputStream;
import java.util.List;

/**
 * Lớp Boss Môn Học tại Đại Học Bách Khoa Hà Nội, được kiến trúc theo <b>Strategy Pattern</b> với 4 thành phần độc lập:
 * <ul>
 *   <li>{@link InvulnerabilityRule}: Quy tắc bất tử / phá khiên &amp; Boss phụ riêng theo màn.</li>
 *   <li>{@link SupportZoneBehavior}: Hiệu ứng vùng hỗ trợ &amp; tia quét phân tầng theo bục nhảy.</li>
 *   <li>{@link PhaseThresholdAction}: Tuyệt kỹ khi tụt mốc máu ở độ khó cao.</li>
 *   <li>{@link GuardSquadProfile}: Đội hình Lính Gác cận chiến / lao / tự nổ / hỗ trợ riêng cho từng màn (0% bắn đạn).</li>
 * </ul>
 */
public class CourseBoss extends PlatformEnemy {

    public static final double DEFAULT_WIDTH = 92.0;
    public static final double DEFAULT_HEIGHT = 112.0;
    public static final double PHASE_1_THRESHOLD = 0.65;
    public static final double PHASE_3_THRESHOLD = 0.30;

    public static final double GRAVITY = 1250.0;
    public static final double JUMP_VELOCITY = -750.0;
    public static final double MAX_LOW_PLATFORM_STEP_HEIGHT = 205.0;
    public static final double MAX_LOW_PLATFORM_HORIZONTAL_GAP = 120.0;
    public static final double FAST_BOSS_MIN_SPEED = 135.0;
    public static final double BOSS_RANGED_STUN_DURATION = 0.45;
    public static final double BASE_SUPPORT_CONTROL_INTERVAL = 8.0;
    public static final double SUPPORT_SLOW_ZONE_RADIUS = 184.0;

    public static final int GUARD_SQUAD_SIZE = 5;
    public static final int MAX_ACTIVE_GUARDS = GUARD_SQUAD_SIZE;
    public static final double BASE_GUARD_SUMMON_COOLDOWN = 18.0;
    public static final double GUARD_SUMMON_STEP_INTERVAL = 1.0;
    private static final double[] GUARD_POST_OFFSETS = {-110.0, 110.0, -185.0, 185.0, 0.0};

    public static final double TELEPORT_EDGE_MARGIN = 110.0;
    public static final double HARD_TELEPORT_HP_THRESHOLD = 0.50;
    public static final double NIGHTMARE_FIRST_TELEPORT_HP_THRESHOLD = 2.0 / 3.0;
    public static final double NIGHTMARE_SECOND_TELEPORT_HP_THRESHOLD = 1.0 / 3.0;
    public static final double STOP_GUARD_SUMMON_HP_THRESHOLD = 0.50;
    public static final double TELEPORT_BARRAGE_CHANNEL_DURATION = 1.05;
    public static final int WIDE_BARRAGE_PRIMARY_PROJECTILE_COUNT = 9;
    public static final int WIDE_BARRAGE_SECONDARY_PROJECTILE_COUNT = 8;

    public static final double BASE_SUBBOSS_SWAP_COOLDOWN = 5.5;

    private static final Color CORE_STUNNED = Color.web("#FF8F00");
    private static final Color CORE_PHASE_1 = Color.web("#00695C");
    private static final Color CORE_PHASE_2 = Color.web("#E65100");
    private static final Color CORE_PHASE_3 = Color.web("#B71C1C");

    private static final Color BORDER_SLOWED = Color.web("#00E5FF");
    private static final Color BORDER_PHASE_1 = Color.web("#50E3C2");
    private static final Color BORDER_PHASE_2 = Color.web("#FFD740");
    private static final Color BORDER_PHASE_3 = Color.web("#FF1744");

    private static final Color SWAP_AURA_COLOR = Color.rgb(255, 215, 64, 0.30);
    private static final Color AFTERIMAGE_COLOR = Color.rgb(80, 227, 194, 0.18);
    private static final Color SHIELD_AURA_FILL = Color.rgb(0, 229, 255, 0.16);
    private static final Color SHIELD_AURA_STROKE = Color.web("#00E5FF");
    private static final Color SLASH_ARC_COLOR = Color.web("#FF5252");
    private static final Color LEG_COLOR = Color.web("#37474F");
    private static final Color HEAD_COLOR = Color.web("#263238");
    private static final Color STAFF_COLOR = Color.web("#CFD8DC");
    private static final Color STAFF_ORB_ATTACK = Color.web("#FFEA00");

    private static final Color HUD_PANEL_BG = Color.rgb(18, 18, 30, 0.92);
    private static final Color HUD_BAR_BG = Color.web("#262638");
    private static final Color HUD_SHIELD_HP_COLOR = Color.web("#00B0FF");
    private static final Color HUD_SHIELD_OVERLAY_COLOR = Color.web("#00E5FF");
    private static final Color HUD_PHASE2_HP_COLOR = Color.web("#FFAB00");
    private static final Color HUD_DIVIDER_COLOR = Color.rgb(255, 255, 255, 0.70);
    private static final Color HUD_BORDER_COLOR = Color.web("#E0E0EC");

    private static final Font BADGE_FONT = Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 16);
    private static final Font CODE_FONT = Font.font("Segoe UI", FontWeight.BOLD, 12);
    private static final Font HUD_TITLE_FONT = Font.font("Segoe UI", FontWeight.BOLD, 13.5);
    private static final Font HUD_HP_FONT = Font.font("Segoe UI", FontWeight.BOLD, 12.5);
    private static final Font SWAP_FONT = Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 13);
    private static final Font BARK_FONT = Font.font("Segoe UI", FontWeight.BOLD, 12.5);
    private static final Color BARK_BG_COLOR = Color.rgb(12, 16, 30, 0.92);
    private static final Color BARK_BORDER_COLOR = Color.web("#FACC15");
    private static final Color BARK_TEXT_COLOR = Color.web("#FEF9C3");
    public static final double DEFAULT_BARK_DURATION = 3.8;
    public static final double COMPACT_HUD_MAX_WIDTH = 460.0;

    private final int academicYear;
    private final String courseCode;
    private final String badgeText;
    private final String trapZoneLabel;
    private int currentPhase = 1;
    private Image sprite;
    private Image attackSprite;

    private InvulnerabilityRule invulnerabilityRule;
    private SupportZoneBehavior supportZoneBehavior;
    private PhaseThresholdAction phaseThresholdAction;
    private final GuardSquadSummoner guardSummoner;

    private double supportControlCooldownTimer = 0.0;

    // Cơ chế Hoán đổi vị trí với Boss phụ khi bị đánh dồn ở 2 mức độ khó cao nhất
    private int pressureHitCount = 0;
    private double pressureWindowTimer = 0.0;
    private double cornerPressureTimer = 0.0;
    private double swapCooldownTimer = 0.0;
    private double swapVisualTimer = 0.0;
    private int subBossSwapCount = 0;

    // Hệ thống thoại ngắn trong trận (Boss Bark) phục vụ cốt truyện The Last Semester
    private String openingBark;
    private String midFightBark;
    private String desperateBark;
    private boolean openingBarkShown = false;
    private boolean midFightBarkShown = false;
    private boolean desperateBarkShown = false;
    private String activeBarkText = null;
    private double barkTimer = 0.0;

    public CourseBoss(String name, int academicYear, String courseCode, String badgeText,
                      String trapZoneLabel, double x, double y,
                      double maxHealth, double damage, double speed) {
        this(name, academicYear, courseCode, badgeText, trapZoneLabel, x, y, maxHealth, damage, speed,
                new MidtermSubBossRule(),
                new MatrixLaserSupportBehavior(),
                (academicYear >= 3) ? new WideBarrageTeleportThresholdAction() : null,
                GuardSquadProfile.algebraWalkingMelee());
    }

    public CourseBoss(String name, int academicYear, String courseCode, String badgeText,
                      String trapZoneLabel, double x, double y,
                      double maxHealth, double damage, double speed,
                      InvulnerabilityRule invulnerabilityRule,
                      SupportZoneBehavior supportZoneBehavior,
                      PhaseThresholdAction phaseThresholdAction,
                      GuardSquadProfile guardSquadProfile) {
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
        this.invulnerabilityRule = invulnerabilityRule != null ? invulnerabilityRule : new MidtermSubBossRule();
        this.supportZoneBehavior = supportZoneBehavior != null ? supportZoneBehavior : new MatrixLaserSupportBehavior();
        this.phaseThresholdAction = phaseThresholdAction;
        this.guardSummoner = new GuardSquadSummoner(
                this, MAX_ACTIVE_GUARDS, BASE_GUARD_SUMMON_COOLDOWN, GUARD_SUMMON_STEP_INTERVAL,
                GUARD_POST_OFFSETS,
                guardSquadProfile != null ? guardSquadProfile : GuardSquadProfile.algebraWalkingMelee()
        );
    }

    protected void loadSpriteFromResource(String resourcePath) {
        if (resourcePath == null) {
            return;
        }
        this.sprite = loadImageFirstAvailable(getClass(), resourcePath);
        if (resourcePath.endsWith("_walk.png")) {
            String attackPath = resourcePath.substring(0, resourcePath.length() - "_walk.png".length()) + "_attack.png";
            this.attackSprite = loadImageFirstAvailable(getClass(), attackPath);
        }
    }

    /**
     * Cấu hình 3 câu thoại ngắn trong trận (đầu trận, giữa trận <= 60% HP, tuyệt vọng <= 30% HP).
     */
    protected void configureStoryBarks(String openingBark, String midFightBark, String desperateBark) {
        this.openingBark = openingBark;
        this.midFightBark = midFightBark;
        this.desperateBark = desperateBark;
    }

    /**
     * Hiển thị ngay một câu thoại ngắn phía trên Boss mà không làm gián đoạn nhịp chiến đấu.
     */
    public void sayBark(String text, double durationSeconds) {
        if (text == null || text.isBlank()) {
            return;
        }
        this.activeBarkText = text.trim();
        this.barkTimer = Math.max(0.5, durationSeconds);
    }

    public String getActiveBarkText() {
        return barkTimer > 0 ? activeBarkText : null;
    }

    public boolean isBarkActive() {
        return barkTimer > 0 && activeBarkText != null;
    }

    protected void updateBarkTimers(double deltaTime, Player player) {
        if (deltaTime > 0 && barkTimer > 0) {
            barkTimer = Math.max(0.0, barkTimer - deltaTime);
            if (barkTimer <= 0) {
                activeBarkText = null;
            }
        }
        if (player != null && !player.isDead() && !openingBarkShown && openingBark != null && !openingBark.isBlank()) {
            openingBarkShown = true;
            sayBark(openingBark, DEFAULT_BARK_DURATION);
        }
    }

    protected void checkHealthTriggeredBarks() {
        double ratio = getHealthPercentage();
        if (!desperateBarkShown && ratio <= PHASE_3_THRESHOLD && desperateBark != null && !desperateBark.isBlank()) {
            desperateBarkShown = true;
            sayBark(desperateBark, DEFAULT_BARK_DURATION);
        } else if (!midFightBarkShown && ratio <= 0.60 && midFightBark != null && !midFightBark.isBlank()) {
            midFightBarkShown = true;
            sayBark(midFightBark, DEFAULT_BARK_DURATION);
        }
    }

    @Override
    protected boolean canNavigatePlatforms() {
        boolean thresholdBusy = (phaseThresholdAction != null && phaseThresholdAction.blocksStandardMovement());
        return !thresholdBusy && !invulnerabilityRule.shouldStandByAsSupport(this);
    }

    @Override
    public void triggerMeleeSmashAnimation() {
        super.triggerMeleeSmashAnimation(0.32);
    }

    private void adoptSurvivingSubBossGuards() {
        guardSummoner.adoptSurvivingGuards(invulnerabilityRule.getSurvivingSubBossGuardsToAdopt());
    }

    public int getActiveGuardCount() {
        return guardSummoner.getActiveGuardCount();
    }

    public List<Enemy> getActiveGuards() {
        return guardSummoner.getActiveGuards();
    }

    public CourseBoss enableSpawnProtectionShield() {
        invulnerabilityRule.enableProtection(this);
        return this;
    }

    public MidtermSubBoss summonMidtermSubBoss() {
        if (invulnerabilityRule instanceof MidtermSubBossRule midtermRule) {
            return midtermRule.summonSubBoss(this);
        }
        invulnerabilityRule.enableProtection(this);
        return invulnerabilityRule.getPrimaryMidtermSubBoss();
    }

    public Enemy summonGuardMinion(int indexInWave) {
        return guardSummoner.summonOne(indexInWave);
    }

    public boolean isGuardSummoningHalted() {
        return phaseThresholdAction != null && phaseThresholdAction.shouldHaltGuardSummoning(this);
    }

    private void updateGuardSummoning(double deltaTime) {
        guardSummoner.update(deltaTime, this::isGuardSummoningHalted, this::adoptSurvivingSubBossGuards);
    }

    /**
     * Dịch chuyển Boss chính tới mép mặt đất xa người chơi nhất có thể (dùng cho Màn 1 / Boss phụ trợ).
     */
    public void teleportToFarthestGroundEdge(Player targetPlayer) {
        double leftCandidateX = TELEPORT_EDGE_MARGIN;
        double rightCandidateX = Math.max(leftCandidateX, roomWidth - TELEPORT_EDGE_MARGIN - this.width);
        double playerCenterX = (targetPlayer != null) ? targetPlayer.getCenterX() : (roomWidth * 0.5);

        double distIfLeft = Math.abs((leftCandidateX + this.width * 0.5) - playerCenterX);
        double distIfRight = Math.abs((rightCandidateX + this.width * 0.5) - playerCenterX);

        double chosenX = (distIfRight >= distIfLeft) ? rightCandidateX : leftCandidateX;
        teleportToPosition(chosenX, this.lastGroundY - this.height, false);
        this.facingDirection = (playerCenterX >= getCenterX()) ? 1 : -1;
    }

    /**
     * Dịch chuyển Boss tới tọa độ xác định (trên mặt đất hoặc trên bục cao nhất) và xóa hiệu ứng choáng hiện tại.
     */
    public void teleportToPosition(double targetX, double targetY, boolean landedOnPlatform) {
        double maxX = Math.max(40.0, roomWidth - 40.0 - this.width);
        this.x = Math.clamp(targetX, 40.0, maxX);
        this.y = targetY;
        this.vx = 0.0;
        this.vy = 0.0;
        this.onGround = true;
        this.onPlatform = landedOnPlatform;
        this.platformDropTimer = 0.0;
        this.stunned = false;
        this.stunTimer = 0.0;

        if (isGuardSummoningHalted()) {
            guardSummoner.haltPendingWave();
        }
    }

    /**
     * Ở 2 mức độ khó cao nhất ({@code HARD} / {@code NIGHTMARE}): cho phép Boss chính hoán đổi vị trí với Boss phụ
     * (hoặc bản sao / mục tiêu liên kết) ngay khi bị người chơi áp sát đánh dồn!
     */
    public boolean trySwapPositionWithSubBoss() {
        if (!GameSettings.isHighDifficulty() || swapCooldownTimer > 0 || isDead() || !active) {
            return false;
        }
        Enemy partner = invulnerabilityRule.getActiveSwapPartner();
        if (partner == null || partner.isDead() || !partner.isActive()) {
            return false;
        }

        double bossCenterX = this.getCenterX();
        double bossBottomY = this.y + this.height;
        double partnerCenterX = partner.getCenterX();
        double partnerBottomY = partner.getY() + partner.getHeight();

        // Tránh hoán đổi nếu 2 thực thể đang đứng trùng sát nhau
        if (Math.hypot(bossCenterX - partnerCenterX, bossBottomY - partnerBottomY) < 40.0) {
            return false;
        }

        double maxBossX = Math.max(48.0, roomWidth - 48.0 - this.width);
        double maxPartnerX = Math.max(48.0, roomWidth - 48.0 - partner.getWidth());

        this.x = Math.clamp(partnerCenterX - this.width * 0.5, 48.0, maxBossX);
        this.y = Math.min(this.lastGroundY - this.height, partnerBottomY - this.height);
        this.vx = 0.0;
        this.vy = 0.0;

        partner.setX(Math.clamp(bossCenterX - partner.getWidth() * 0.5, 48.0, maxPartnerX));
        if (partner instanceof PlatformEnemy) {
            partner.setY(Math.min(this.lastGroundY - partner.getHeight(), bossBottomY - partner.getHeight()));
        }

        this.stunned = false;
        this.stunTimer = 0.0;
        this.pressureHitCount = 0;
        this.pressureWindowTimer = 0.0;
        this.cornerPressureTimer = 0.0;
        this.swapCooldownTimer = BASE_SUBBOSS_SWAP_COOLDOWN * GameSettings.getBossCooldownMultiplier();
        this.swapVisualTimer = 0.85;
        this.subBossSwapCount++;
        return true;
    }

    private void updatePressureAndSwapTimers(double deltaTime, Player player) {
        if (deltaTime <= 0) {
            return;
        }
        if (swapCooldownTimer > 0) {
            swapCooldownTimer = Math.max(0.0, swapCooldownTimer - deltaTime);
        }
        if (swapVisualTimer > 0) {
            swapVisualTimer = Math.max(0.0, swapVisualTimer - deltaTime);
        }
        if (pressureWindowTimer > 0) {
            pressureWindowTimer = Math.max(0.0, pressureWindowTimer - deltaTime);
            if (pressureWindowTimer <= 0) {
                pressureHitCount = 0;
            }
        }

        if (GameSettings.isHighDifficulty() && player != null && !player.isDead()) {
            boolean nearCorner = (this.x < 220.0) || (this.x + this.width > roomWidth - 220.0);
            if (distanceTo(player) <= 175.0 && nearCorner) {
                cornerPressureTimer += deltaTime;
                if (cornerPressureTimer >= 0.85) {
                    trySwapPositionWithSubBoss();
                }
            } else {
                cornerPressureTimer = Math.max(0.0, cornerPressureTimer - deltaTime * 0.5);
            }
        }
    }

    public boolean isInvulnerableUntilMinionsSpawned() {
        return invulnerabilityRule.isInvulnerable(this);
    }

    public boolean isInvulnerableWhileSubBossAlive() {
        return isInvulnerableUntilMinionsSpawned();
    }

    public InfiniteLoopZone castSupportCrowdControl(Player targetPlayer) {
        return supportZoneBehavior.castSupportSkill(this, targetPlayer);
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
        return phaseThresholdAction != null ? phaseThresholdAction.getTriggerCount() : 0;
    }

    public boolean isTeleportBarraging() {
        return phaseThresholdAction != null && phaseThresholdAction.blocksStandardMovement();
    }

    public int getSubBossSwapCount() {
        return subBossSwapCount;
    }

    public double getLastGroundY() {
        return lastGroundY;
    }

    public String getTrapZoneLabel() {
        return trapZoneLabel;
    }

    public InvulnerabilityRule getInvulnerabilityRule() {
        return invulnerabilityRule;
    }

    public void setInvulnerabilityRule(InvulnerabilityRule invulnerabilityRule) {
        if (invulnerabilityRule != null) {
            this.invulnerabilityRule = invulnerabilityRule;
        }
    }

    public SupportZoneBehavior getSupportZoneBehavior() {
        return supportZoneBehavior;
    }

    public void setSupportZoneBehavior(SupportZoneBehavior supportZoneBehavior) {
        if (supportZoneBehavior != null) {
            this.supportZoneBehavior = supportZoneBehavior;
        }
    }

    public PhaseThresholdAction getPhaseThresholdAction() {
        return phaseThresholdAction;
    }

    public void setPhaseThresholdAction(PhaseThresholdAction phaseThresholdAction) {
        this.phaseThresholdAction = phaseThresholdAction;
    }

    public GuardSquadProfile getGuardSquadProfile() {
        return guardSummoner.getSquadProfile();
    }

    public void setGuardSquadProfile(GuardSquadProfile profile) {
        guardSummoner.setSquadProfile(profile);
    }

    @Override
    public void applyStun(double durationSeconds) {
        if (isInvulnerableUntilMinionsSpawned() || isTeleportBarraging()) {
            return;
        }
        super.applyStun(durationSeconds);
    }

    @Override
    public boolean tryApplyHitStun(double durationSeconds, double resistanceCooldownSeconds) {
        if (isInvulnerableUntilMinionsSpawned() || isTeleportBarraging()) {
            return false;
        }
        return super.tryApplyHitStun(durationSeconds, resistanceCooldownSeconds);
    }

    @Override
    public void applySlow(double durationSeconds, double slowFactor) {
        if (isInvulnerableUntilMinionsSpawned()) {
            return;
        }
        super.applySlow(durationSeconds, slowFactor);
    }

    @Override
    public void update(double deltaTime, Player player) {
        if (!active || isDead()) {
            return;
        }
        if (player != null) {
            this.target = player;
        }

        invulnerabilityRule.update(this, this.target, deltaTime);
        updatePressureAndSwapTimers(deltaTime, this.target);
        updateBarkTimers(deltaTime, this.target);

        // Chế độ đứng yểm trợ phía sau Boss phụ (Màn 1, 2, 3 khi Boss phụ/bản sao còn sống)
        if (invulnerabilityRule.shouldStandByAsSupport(this)) {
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

        if (phaseThresholdAction != null) {
            phaseThresholdAction.checkAndTrigger(this, this.target);
            boolean consumedMovement = phaseThresholdAction.updateActiveAction(this, this.target, deltaTime);
            if (consumedMovement) {
                updatePlatformTimers(deltaTime);
                updateCrowdControlTimers(deltaTime);
                animTimer += deltaTime * 5.0;
                if (attackAnimTimer > 0) {
                    attackAnimTimer = Math.max(0.0, attackAnimTimer - deltaTime);
                }
                if (this.target != null && Math.abs(vx) < 5.0) {
                    facingDirection = (this.target.getCenterX() >= this.getCenterX()) ? 1 : -1;
                }
                updateGuardSummoning(deltaTime);
                return;
            }
        }

        super.update(deltaTime, player);
        updateGuardSummoning(deltaTime);
    }

    @Override
    protected void onBeforeStrategyUpdate(double deltaTime, Player player) {
        super.onBeforeStrategyUpdate(deltaTime, player);
        evaluatePhaseTransition();
    }

    @Override
    public boolean isInvincible() {
        return isInvulnerableUntilMinionsSpawned();
    }

    @Override
    public double takeDamage(double incomingDamage, double knockbackX, double knockbackY) {
        if (incomingDamage <= 0 || isDead()) {
            return 0.0;
        }
        // Ghi nhận áp lực bị đánh dồn (kể cả khi đang bật khiên) để kích hoạt Hoán Đổi Vị Trí với Boss phụ ở độ khó cao
        if (GameSettings.isHighDifficulty()) {
            pressureHitCount++;
            pressureWindowTimer = 2.4;
            if (pressureHitCount >= 2) {
                trySwapPositionWithSubBoss();
            }
        }

        if (isInvulnerableUntilMinionsSpawned()) {
            return 0.0;
        }

        double effectiveAmount = (phaseThresholdAction != null)
                ? phaseThresholdAction.modifyIncomingDamage(this, incomingDamage)
                : incomingDamage;
        return super.takeDamage(effectiveAmount, knockbackX, knockbackY);
    }

    @Override
    public void takeDamage(double amount) {
        takeDamage(amount, 0.0, 0.0);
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
        checkHealthTriggeredBarks();
        if (isGuardSummoningHalted()) {
            guardSummoner.haltPendingWave();
        }
        if (phaseThresholdAction != null) {
            phaseThresholdAction.checkAndTrigger(this, this.target);
        }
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
        return invulnerabilityRule.getPrimaryMidtermSubBoss();
    }

    public int getSummonedMinionCount() {
        return invulnerabilityRule.getSummonedSubEntityCount() + guardSummoner.getTotalSummonedCount();
    }

    public void setShieldActive(boolean shieldActive) {
        invulnerabilityRule.setForcedShieldState(shieldActive);
    }

    public String getPhaseStatusText() {
        if (swapVisualTimer > 0) {
            return "⇄ HOÁN ĐỔI VỊ TRÍ VỚI BOSS PHỤ!";
        }
        if (isInvulnerableUntilMinionsSpawned()) {
            return invulnerabilityRule.getShieldStatusText(this);
        }
        if (phaseThresholdAction != null && phaseThresholdAction.isActionActive()) {
            return phaseThresholdAction.getActiveStatusText();
        }
        String ccSuffix = "";
        if (isStunned()) {
            ccSuffix = " [BỊ CHOÁNG!]";
        } else if (isSlowed()) {
            ccSuffix = " [BỊ LÀM CHẬM!]";
        }
        String basePhase = switch (currentPhase) {
            case 1 -> "PHASE 1: " + supportZoneBehavior.getSupportSkillName();
            case 2 -> "PHASE 2: Tăng Tốc & " + supportZoneBehavior.getSupportSkillName();
            case 3 -> "PHASE 3: Quá Tải Cuối Kỳ";
            default -> "PHASE " + currentPhase;
        };
        return basePhase + ccSuffix;
    }

    /**
     * Vẽ các hiệu ứng nền trước sprite Boss (telegraph pha máu, hào quang hoán đổi, khiên bất tử)
     * để lớp render tích hợp sử dụng trực tiếp bộ {@code EnemySpriteSet} của TV4.
     */
    public void renderPreSpriteOverlays(GraphicsContext gc) {
        if (!active || isDead() || gc == null) {
            return;
        }
        if (phaseThresholdAction != null) {
            phaseThresholdAction.renderOverlay(this, gc);
        }
        if (swapVisualTimer > 0) {
            gc.setFill(SWAP_AURA_COLOR);
            gc.fillOval(x - 30, y - 22, width + 60, height + 44);
            gc.setFill(Color.web("#FFD740"));
            gc.setFont(SWAP_FONT);
            gc.fillText("⇄ HOÁN ĐỔI VỊ TRÍ!", getCenterX() - 68, y - 28);
        }
        if (isInvulnerableUntilMinionsSpawned()) {
            gc.setFill(SHIELD_AURA_FILL);
            gc.fillOval(x - 24, y - 18, width + 48, height + 32);
            gc.setStroke(SHIELD_AURA_STROKE);
            gc.setLineWidth(3.0);
            gc.strokeOval(x - 24, y - 18, width + 48, height + 32);
        }
    }

    /**
     * Vẽ các lớp phủ sau sprite Boss (trạng thái choáng/chậm, lời thoại ngắn Boss Bark và thanh máu Boss gọn gàng).
     */
    public void renderPostSpriteOverlays(GraphicsContext gc) {
        if (!active || isDead() || gc == null) {
            return;
        }
        renderCrowdControlEffects(gc);
        renderBarkBubble(gc);
        renderBossHud(gc);
    }

    @Override
    public void render(GraphicsContext gc) {
        if (!active || isDead() || gc == null) {
            return;
        }

        if (phaseThresholdAction != null) {
            phaseThresholdAction.renderOverlay(this, gc);
        }

        if (swapVisualTimer > 0) {
            gc.setFill(SWAP_AURA_COLOR);
            gc.fillOval(x - 30, y - 22, width + 60, height + 44);
            gc.setFill(Color.web("#FFD740"));
            gc.setFont(SWAP_FONT);
            gc.fillText("⇄ HOÁN ĐỔI VỊ TRÍ!", getCenterX() - 68, y - 28);
        }

        if (sprite != null && !sprite.isError()) {
            if (isInvulnerableUntilMinionsSpawned()) {
                gc.setFill(SHIELD_AURA_FILL);
                gc.fillOval(x - 24, y - 18, width + 48, height + 32);
                gc.setStroke(SHIELD_AURA_STROKE);
                gc.setLineWidth(3.0);
                gc.strokeOval(x - 24, y - 18, width + 48, height + 32);
            }
            Image activeSprite = ((isAttackAnimating() || isMeleeSmashing()) && attackSprite != null && !attackSprite.isError())
                    ? attackSprite : sprite;
            drawAnimatedSprite(gc, activeSprite, facingDirection < 0);
            renderCrowdControlEffects(gc);
            renderBarkBubble(gc);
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

        if (!isStunned() && !isSlowed() && Math.abs(vx) > 125.0 && !invulnerabilityRule.shouldStandByAsSupport(this)) {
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
        renderBarkBubble(gc);
        renderBossHud(gc);
    }

    protected void renderBarkBubble(GraphicsContext gc) {
        if (!isBarkActive() || gc == null) {
            return;
        }
        String text = "\"" + activeBarkText + "\"";
        double measuredW = measureUiTextWidth(text, BARK_FONT);
        double maxBubbleW = Math.min(460.0, Math.max(220.0, roomWidth - 40.0));
        double bubbleW = Math.min(maxBubbleW, Math.max(180.0, Math.ceil(measuredW) + 28.0));
        double bubbleH = 30.0;
        double bx = Math.clamp(getCenterX() - bubbleW * 0.5, 16.0, Math.max(16.0, roomWidth - bubbleW - 16.0));
        double by = Math.max(106.0, y - 48.0);

        gc.save();
        try {
            double alpha = barkTimer < 0.45 ? Math.max(0.0, barkTimer / 0.45) : 1.0;
            gc.setGlobalAlpha(alpha);
            gc.setFill(BARK_BG_COLOR);
            gc.fillRoundRect(bx, by, bubbleW, bubbleH, 10, 10);
            gc.setStroke(BARK_BORDER_COLOR);
            gc.setLineWidth(1.6);
            gc.strokeRoundRect(bx, by, bubbleW, bubbleH, 10, 10);

            gc.setTextAlign(TextAlignment.CENTER);
            gc.setFill(BARK_TEXT_COLOR);
            gc.setFont(BARK_FONT);
            gc.fillText(text, bx + bubbleW * 0.5, by + 19.5, bubbleW - 22.0);
        } finally {
            gc.restore();
        }
    }

    /**
     * Tính bề rộng thanh máu Boss gọn gàng theo kích thước phòng (nhường gọn góc trên trái cho HUD Player TV2
     * và góc trên phải cho bảng nhiệm vụ TV5).
     */
    public double computeBossHudBarWidth(double viewportWidth) {
        double hudSpaceWidth = viewportWidth > 0 ? viewportWidth : DEFAULT_ROOM_WIDTH;
        return Math.min(COMPACT_HUD_MAX_WIDTH, Math.max(260.0, hudSpaceWidth - 500.0));
    }

    protected void renderBossHud(GraphicsContext gc) {
        double hudSpaceWidth = (gc.getCanvas() != null && gc.getCanvas().getWidth() > 0)
                ? gc.getCanvas().getWidth()
                : (roomWidth > 0 ? roomWidth : DEFAULT_ROOM_WIDTH);
        double barWidth = computeBossHudBarWidth(hudSpaceWidth);
        double barHeight = 18.0;
        double barX = (hudSpaceWidth - barWidth) / 2.0;
        double barY = 40.0;

        boolean shielded = isInvulnerableUntilMinionsSpawned();
        double shieldRatio = invulnerabilityRule.getShieldBarRatio(this);

        gc.save();
        try {
            double panelX = barX - 16.0;
            double panelY = 14.0;
            double panelW = barWidth + 32.0;
            double panelH = shielded ? 64.0 : 54.0;

            gc.setFill(HUD_PANEL_BG);
            gc.fillRoundRect(panelX, panelY, panelW, panelH, 10, 10);
            gc.setStroke(shielded ? SHIELD_AURA_STROKE : Color.rgb(255, 215, 64, 0.55));
            gc.setLineWidth(1.4);
            gc.strokeRoundRect(panelX, panelY, panelW, panelH, 10, 10);

            gc.setTextAlign(TextAlignment.CENTER);
            gc.setFill(shielded ? SHIELD_AURA_STROKE : BORDER_PHASE_2);
            gc.setFont(HUD_TITLE_FONT);
            String title = String.format("BOSS (%s) %s — %s", courseCode, name, getPhaseStatusText());
            gc.fillText(title, barX + barWidth * 0.5, barY - 8.0, panelW - 20.0);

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
            gc.setLineWidth(1.4);
            double mark65 = barX + barWidth * PHASE_1_THRESHOLD;
            double mark30 = barX + barWidth * PHASE_3_THRESHOLD;
            gc.strokeLine(mark65, barY, mark65, barY + barHeight);
            gc.strokeLine(mark30, barY, mark30, barY + barHeight);

            gc.setStroke(shielded ? SHIELD_AURA_STROKE : HUD_BORDER_COLOR);
            gc.setLineWidth(shielded ? 2.2 : 1.4);
            gc.strokeRoundRect(barX, barY, barWidth, barHeight, 6, 6);

            // Thanh tiến trình Khiên Bất Tử bên dưới thanh Máu khi Boss đang bật khiên
            if (shielded) {
                double shieldBarY = barY + barHeight + 5.0;
                gc.setFill(HUD_BAR_BG);
                gc.fillRoundRect(barX, shieldBarY, barWidth, 7.0, 4, 4);
                gc.setFill(HUD_SHIELD_OVERLAY_COLOR);
                gc.fillRoundRect(barX, shieldBarY, barWidth * Math.clamp(shieldRatio, 0.05, 1.0), 7.0, 4, 4);
            }

            gc.setFill(Color.WHITE);
            gc.setFont(HUD_HP_FONT);
            String hpText = String.format("%.0f / %.0f HP (%.0f%%)%s",
                    health, maxHealth, getHealthPercentage() * 100.0,
                    shielded ? " [KHIÊN MIỄN SÁT THƯƠNG]" : "");
            gc.fillText(hpText, barX + barWidth * 0.5, barY + 13.5, barWidth - 16.0);
        } finally {
            gc.restore();
        }
    }
}
