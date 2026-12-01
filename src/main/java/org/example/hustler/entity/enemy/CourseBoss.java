package org.example.hustler.entity.enemy;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcType;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.hustler.combat.InfiniteLoopZone;
import org.example.hustler.core.GameSettings;
import org.example.hustler.entity.Player;
import org.example.hustler.entity.enemy.ai.DesperateAttackStrategy;
import org.example.hustler.entity.enemy.ai.DsaPhaseStrategy;
import org.example.hustler.world.Platform;

import java.io.InputStream;
import java.util.List;

/**
 * Lớp Boss Môn Học tại Đại Học Bách Khoa Hà Nội (Đại Số, Giải Tích 1, CTDL & GT, Hệ Điều Hành, Đồ Án Tốt Nghiệp)
 * được thiết kế theo cơ chế chiến đấu tốc độ cao của <b>Bleach vs Naruto</b>:
 * <ul>
 *   <li><b>Giai đoạn Hỗ Trợ / Bất Tử Đầu Trận</b>: Khi mới vào trận, Boss chính bật trạng thái Bất Tử (miễn nhiễm sát thương và hiệu ứng khống chế),
 *       lập tức triệu hồi <b>Boss phụ yếu hơn — "Kỳ Thi Giữa Kỳ" ({@link MidtermSubBoss})</b> lao vào đánh trực diện với người chơi.
 *       Trong lúc Boss phụ còn sống, Boss chính đứng hỗ trợ tung đòn khống chế (khóa chân / làm chậm) lên người chơi với thời gian hồi chiêu cơ bản {@code 8.0s}.</li>
 *   <li><b>Trực Tiếp Xuất Trận</b>: Ngay khi Boss phụ "Kỳ Thi Giữa Kỳ" bị người chơi đánh bại, khiên bất tử của Boss chính vỡ,
 *       Boss chính trực tiếp lao vào giao chiến.</li>
 *   <li><b>Đánh Thường &amp; Đánh Xa Theo Chu Kỳ</b>: Đòn đánh thường (cận chiến) của Boss gây sát thương mà <b>không gây choáng</b>;
 *       hiệu ứng gây choáng lên người chơi được chuyển hoàn toàn sang <b>đòn đánh xa theo chu kỳ</b> (kích hoạt ở khoảng cách ngắn hơn ~1/5 màn hình).</li>
 *   <li><b>Cơ chế Boss Bị Choáng (Stun) &amp; Bị Làm Chậm (Slow)</b>: Khi đã mất khiên bất tử, Boss (cũng như Boss phụ) có thể bị
 *       làm chậm bởi đạn tầm xa của người chơi hoặc bị làm choáng bởi đòn cận chiến của người chơi.</li>
 *   <li><b>Chế độ Ác Mộng ({@link GameSettings.Difficulty#NIGHTMARE})</b>: Ngoài Boss phụ Giữa Kỳ, Boss chính còn định kỳ triệu hồi thêm
 *       các quái nhỏ (Deadline, Điểm F, Trượt Môn) như ở nhánh cũ để gia tăng áp lực tối đa.</li>
 * </ul>
 */
public class CourseBoss extends Enemy {

    public static final double DEFAULT_WIDTH = 92.0;
    public static final double DEFAULT_HEIGHT = 112.0;
    public static final double PHASE_1_THRESHOLD = 0.65;
    public static final double PHASE_3_THRESHOLD = 0.30;

    public static final double GRAVITY = 1450.0;
    public static final double JUMP_VELOCITY = -730.0;
    public static final double FAST_BOSS_MIN_SPEED = 205.0;
    public static final double BOSS_RANGED_STUN_DURATION = 0.45;
    public static final double BASE_SUPPORT_CONTROL_INTERVAL = 8.0;

    private final int academicYear;
    private final String courseCode;
    private final String badgeText;
    private final String trapZoneLabel;
    private int currentPhase = 1;
    private Image sprite;

    // Cơ chế Bleach vs Naruto: Bất tử đầu trận + Triệu hồi Boss phụ "Kỳ Thi Giữa Kỳ" + Tung đòn khống chế hỗ trợ
    private boolean shieldActive = false;
    private MidtermSubBoss midtermSubBoss = null;
    private boolean subBossSummoned = false;
    private int summonedMinionCount = 0;
    private double supportControlCooldownTimer = 0.0;

    // Cơ chế bổ sung ở mức độ Ác Mộng (NIGHTMARE): Định kỳ sinh thêm quái nhỏ như nhánh cũ
    private int nightmareMinionCount = 0;
    private double nightmareSummonTimer = 0.0;
    private static final double BASE_NIGHTMARE_SUMMON_INTERVAL = 2.6;
    private static final int MAX_NIGHTMARE_SUMMONS = 8;

    // Cơ chế nhảy & vật lý theo phương thẳng đứng
    private boolean onGround = true;
    private double jumpCooldownTimer = 0.0;

    // Hoạt ảnh đánh tầm gần (Melee Smash)
    private double meleeAnimTimer = 0.0;

    public CourseBoss(String name, int academicYear, String courseCode, String badgeText,
                      String trapZoneLabel, double x, double y,
                      double maxHealth, double damage, double speed) {
        super(name, x, y, DEFAULT_WIDTH, DEFAULT_HEIGHT,
                maxHealth, damage, Math.max(speed, FAST_BOSS_MIN_SPEED),
                new DsaPhaseStrategy(1, trapZoneLabel));
        this.academicYear = academicYear;
        this.courseCode = courseCode != null ? courseCode : "MI1111";
        this.badgeText = badgeText != null ? badgeText : "BOSS";
        this.trapZoneLabel = trapZoneLabel != null ? trapZoneLabel : "while(true)";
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
        double subSpeed = Math.max(220.0, this.speed * 1.05);

        midtermSubBoss = new MidtermSubBoss(this.name, this.courseCode, spawnX, spawnY, subMaxHp, subDamage, subSpeed);
        midtermSubBoss.setTarget(this.target);
        spawnMinion(midtermSubBoss);

        subBossSummoned = true;
        summonedMinionCount++;
        shieldActive = true;
        return midtermSubBoss;
    }

    /**
     * Cơ chế riêng cho mức độ Ác Mộng ({@link GameSettings.Difficulty#NIGHTMARE}):
     * Boss định kỳ sinh thêm các quái nhỏ (Deadline, Điểm F, Trượt Môn) xung quanh vị trí Boss giống như ở nhánh cũ.
     */
    public Enemy summonNightmareMinion() {
        String[] minionPool = {"DEADLINE", "DIEM_F", "TRUOT_MON"};
        String chosenType = minionPool[nightmareMinionCount % minionPool.length];

        double offsetDir = (nightmareMinionCount % 2 == 0) ? -1.0 : 1.0;
        double spawnX = Math.max(80.0, Math.min(1800.0, getCenterX() + offsetDir * (90.0 + (nightmareMinionCount * 18.0))));
        double spawnY = "DIEM_F".equals(chosenType) ? Math.max(180.0, y - 160.0) : (y + height - 60.0);

        Enemy minion = EnemyFactory.createEnemy(chosenType, spawnX, spawnY);
        minion.setTarget(this.target);
        spawnMinion(minion);

        nightmareMinionCount++;
        summonedMinionCount++;
        return minion;
    }

    public Enemy summonOneMinion() {
        if (!subBossSummoned || midtermSubBoss == null) {
            return summonMidtermSubBoss();
        }
        return summonNightmareMinion();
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

    public InfiniteLoopZone castSupportCrowdControl(Player targetPlayer) {
        double zoneX = (targetPlayer != null) ? targetPlayer.getCenterX() : this.getCenterX() - 200.0;
        double zoneY = (targetPlayer != null) ? targetPlayer.getCenterY() : this.getCenterY();

        InfiniteLoopZone zone = new InfiniteLoopZone(
                zoneX, zoneY,
                92.0, 2.5, 0.42, 1.05,
                this.damage * 0.12
        ).withLabel(trapZoneLabel);
        spawnLoopZone(zone);

        if (targetPlayer != null && !targetPlayer.isDead()) {
            zone.applyEffectIfInside(targetPlayer, 0.0);
        }
        return zone;
    }

    /**
     * Thực hiện cú nhảy cao của Boss (không thể nhảy nếu đang bị choáng; giảm lực nhảy nhẹ khi bị làm chậm).
     */
    public boolean jump() {
        if (isDead() || !active || isStunned()) {
            return false;
        }
        if (onGround && jumpCooldownTimer <= 0) {
            this.vy = JUMP_VELOCITY * (isSlowed() ? 0.85 : 1.0);
            this.onGround = false;
            this.jumpCooldownTimer = 0.85;
            return true;
        }
        return false;
    }

    /**
     * Cập nhật trọng lực và đáp lên bục địa hình (Platform) cho Boss chính.
     */
    public void updateVerticalPhysics(double deltaTime, List<Platform> platforms, double groundY) {
        if (deltaTime <= 0 || isDead() || !active) {
            return;
        }
        double prevBottom = y + height;
        vy += GRAVITY * deltaTime;
        y += vy * deltaTime;
        onGround = false;

        if (vy >= 0 && platforms != null) {
            for (Platform p : platforms) {
                boolean horizontalOverlap = (x + width - 8 > p.getX()) && (x + 8 < p.getX() + p.getWidth());
                double platformTop = p.getY();
                if (horizontalOverlap && prevBottom <= platformTop + 18.0 && (y + height) >= platformTop) {
                    y = platformTop - height;
                    vy = 0;
                    onGround = true;
                    break;
                }
            }
        }

        if (y + height >= groundY) {
            y = groundY - height;
            vy = 0;
            onGround = true;
        }
    }

    public void triggerMeleeSmashAnimation() {
        this.meleeAnimTimer = 0.32;
        triggerAttackAnimation();
    }

    public boolean isMeleeSmashing() {
        return meleeAnimTimer > 0;
    }

    public boolean isOnGround() {
        return onGround;
    }

    public void setOnGround(boolean onGround) {
        this.onGround = onGround;
    }

    public double getEffectiveSupportControlInterval() {
        return BASE_SUPPORT_CONTROL_INTERVAL * GameSettings.getBossCooldownMultiplier();
    }

    public double getEffectiveNightmareSummonInterval() {
        return BASE_NIGHTMARE_SUMMON_INTERVAL * GameSettings.getBossCooldownMultiplier();
    }

    public int getNightmareMinionCount() {
        return nightmareMinionCount;
    }

    @Override
    public void applyStun(double durationSeconds) {
        if (isInvulnerableUntilMinionsSpawned()) {
            return;
        }
        super.applyStun(durationSeconds);
    }

    @Override
    public boolean tryApplyHitStun(double durationSeconds, double resistanceCooldownSeconds) {
        if (isInvulnerableUntilMinionsSpawned()) {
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

        if (meleeAnimTimer > 0) {
            meleeAnimTimer = Math.max(0.0, meleeAnimTimer - deltaTime);
        }
        if (jumpCooldownTimer > 0) {
            jumpCooldownTimer = Math.max(0.0, jumpCooldownTimer - deltaTime);
        }

        // Nếu đang bật khiên đầu trận mà chưa triệu hồi Boss phụ "Kỳ Thi Giữa Kỳ" thì triệu hồi ngay
        if (shieldActive && !subBossSummoned) {
            summonMidtermSubBoss();
        }

        // Ở chế độ ÁC MỘNG (NIGHTMARE): Định kỳ sinh thêm quái nhỏ như ở nhánh cũ (tạm ngưng khi Boss đang bị choáng)
        if (deltaTime > 0 && !isStunned() && GameSettings.isNightmareMinionSpawnEnabled()
                && nightmareMinionCount < MAX_NIGHTMARE_SUMMONS) {
            nightmareSummonTimer += deltaTime;
            double summonInterval = getEffectiveNightmareSummonInterval();
            if (nightmareSummonTimer >= summonInterval) {
                nightmareSummonTimer -= summonInterval;
                summonNightmareMinion();
            }
        }

        // Trong khi Boss phụ còn sống: Boss chính bất tử, đứng ngoài tung đòn khống chế hỗ trợ
        if (isInvulnerableUntilMinionsSpawned()) {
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

        // Khi Boss phụ "Kỳ Thi Giữa Kỳ" đã bị đánh bại -> Boss chính trực tiếp tham chiến (có xử lý Stun & Slow từ Enemy.update)
        super.update(deltaTime, player);
    }

    @Override
    protected void onBeforeStrategyUpdate(double deltaTime, Player player) {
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
        evaluatePhaseTransition();
    }

    @Override
    public void setHealth(double health) {
        super.setHealth(health);
        if (!isDead()) {
            evaluatePhaseTransition();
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
        return midtermSubBoss;
    }

    public int getSummonedMinionCount() {
        return summonedMinionCount;
    }

    public void setShieldActive(boolean shieldActive) {
        this.shieldActive = shieldActive;
    }

    public String getPhaseStatusText() {
        if (isInvulnerableUntilMinionsSpawned()) {
            double subHpPct = (midtermSubBoss != null) ? (midtermSubBoss.getHealthPercentage() * 100.0) : 100.0;
            return String.format("BẤT TỬ + KHỐNG CHẾ HỖ TRỢ (Hạ Boss phụ 'Kỳ Thi Giữa Kỳ' [%.0f%% HP] để Boss chính xuất trận!)",
                    subHpPct);
        }
        String ccSuffix = "";
        if (isStunned()) {
            ccSuffix = " [BỊ CHOÁNG!]";
        } else if (isSlowed()) {
            ccSuffix = " [BỊ LÀM CHẬM!]";
        }
        String basePhase = switch (currentPhase) {
            case 1 -> "PHASE 1: Trực Tiếp Xuất Trận (Áp Sát Cận Chiến & Đánh Xa Chu Kỳ)";
            case 2 -> "PHASE 2: Cuối Kỳ Bùng Nổ (Tốc Độ Cao & Đạn Choáng Theo Chu Kỳ)";
            case 3 -> "PHASE 3: Tuyệt Kỹ Cuối Kỳ (Áp Sát Cận Chiến + Bão Đạn Choáng 360°)";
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
                ? Color.web("#FF8F00")
                : switch (currentPhase) {
                    case 1 -> Color.web("#00695C");
                    case 2 -> Color.web("#E65100");
                    default -> Color.web("#B71C1C");
                };
        Color borderColor = isSlowed()
                ? Color.web("#00E5FF")
                : switch (currentPhase) {
                    case 1 -> Color.web("#50E3C2");
                    case 2 -> Color.web("#FFD740");
                    default -> Color.web("#FF1744");
                };

        double cx = getCenterX();
        double cy = getCenterY();
        double stride = isStunned() ? 0.0 : Math.sin(animTimer * 1.35) * 9.5;
        double staffRaise = isAttackAnimating() ? -20.0 : 0.0;

        // Vệt tàn ảnh (Flash-Step / Shunpo Afterimage) kiểu Bleach vs Naruto khi Boss di chuyển tốc độ cao
        if (!isStunned() && !isSlowed() && Math.abs(vx) > 150.0 && !isInvulnerableUntilMinionsSpawned()) {
            gc.setFill(Color.rgb(80, 227, 194, 0.18));
            gc.fillRoundRect(x - facingDirection * 22 + 8, y + 26, width - 16, height - 50, 16, 16);
        }

        if (isInvulnerableUntilMinionsSpawned()) {
            gc.setFill(Color.rgb(0, 229, 255, 0.16));
            gc.fillOval(x - 24, y - 18, width + 48, height + 32);
            gc.setStroke(Color.web("#00E5FF"));
            gc.setLineWidth(3.0);
            gc.strokeOval(x - 24, y - 18, width + 48, height + 32);
        }

        if (isMeleeSmashing()) {
            gc.setStroke(Color.web("#FF5252"));
            gc.setLineWidth(9.0);
            double slashX = (facingDirection >= 0) ? cx : (cx - 135);
            gc.strokeArc(slashX, y + 8, 135, 96, facingDirection >= 0 ? -65 : 115, 130, ArcType.OPEN);
        }

        gc.setStroke(Color.web("#37474F"));
        gc.setLineWidth(10.0);
        gc.strokeLine(cx - 16, y + height - 28, cx - 18 + stride, y + height);
        gc.strokeLine(cx + 16, y + height - 28, cx + 18 - stride, y + height);

        gc.setFill(coreColor);
        gc.fillRoundRect(x + 8, y + 26, width - 16, height - 50, 16, 16);
        gc.setStroke(borderColor);
        gc.setLineWidth(3.5);
        gc.strokeRoundRect(x + 8, y + 26, width - 16, height - 50, 16, 16);

        gc.setFill(Color.web("#263238"));
        gc.fillOval(cx - 20, y + 2, 40, 30);
        gc.setStroke(borderColor);
        gc.setLineWidth(2.5);
        gc.strokeOval(cx - 20, y + 2, 40, 30);

        gc.setFill(borderColor);
        gc.fillOval(cx - 10, y + 12, 7, 7);
        gc.fillOval(cx + 3, y + 12, 7, 7);

        double staffX = cx + facingDirection * (width * 0.52 + (isMeleeSmashing() ? 24.0 : 0.0));
        double staffTopY = y + 12 + staffRaise + (isMeleeSmashing() ? 28.0 : 0.0);
        gc.setStroke(Color.web("#CFD8DC"));
        gc.setLineWidth(6.0);
        gc.strokeLine(cx + facingDirection * 20, y + 48, staffX, y + 36 + staffRaise * 0.5);
        gc.strokeLine(staffX, y + 80, staffX, staffTopY);

        gc.setFill(isAttackAnimating() ? Color.web("#FFEA00") : borderColor);
        gc.fillOval(staffX - 10, staffTopY - 14, 20, 20);

        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Monospaced", FontWeight.EXTRA_BOLD, 16));
        gc.fillText(badgeText, cx - 22, cy - 2);
        gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 12));
        gc.fillText(courseCode + " [P" + currentPhase + "]", cx - 28, cy + 18);

        renderCrowdControlEffects(gc);
        renderBossHud(gc);
    }

    private void renderBossHud(GraphicsContext gc) {
        double canvasWidth = gc.getCanvas() != null ? gc.getCanvas().getWidth() : 1920.0;
        double barWidth = 760.0;
        double barHeight = 20.0;
        double barX = (canvasWidth - barWidth) / 2.0;
        double barY = 44.0;

        gc.setFill(Color.rgb(18, 18, 30, 0.90));
        gc.fillRoundRect(barX - 20, barY - 30, barWidth + 40, barHeight + 54, 12, 12);

        gc.setFill(isInvulnerableUntilMinionsSpawned() ? Color.web("#00E5FF") : Color.web("#FFD740"));
        gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 14));
        String title = String.format("BOSS NĂM %d (%s): %s — %s",
                academicYear, courseCode, name, getPhaseStatusText());
        gc.fillText(title, barX - 6, barY - 9);

        gc.setFill(Color.web("#262638"));
        gc.fillRoundRect(barX, barY, barWidth, barHeight, 6, 6);

        Color hpColor = isInvulnerableUntilMinionsSpawned()
                ? Color.web("#00B0FF")
                : switch (currentPhase) {
                    case 1 -> Color.web("#50E3C2");
                    case 2 -> Color.web("#FFAB00");
                    default -> Color.web("#FF1744");
                };
        double fillWidth = Math.max(0.0, barWidth * getHealthPercentage());
        gc.setFill(hpColor);
        gc.fillRoundRect(barX, barY, fillWidth, barHeight, 6, 6);

        gc.setStroke(Color.rgb(255, 255, 255, 0.70));
        gc.setLineWidth(1.5);
        double mark65 = barX + barWidth * PHASE_1_THRESHOLD;
        double mark30 = barX + barWidth * PHASE_3_THRESHOLD;
        gc.strokeLine(mark65, barY, mark65, barY + barHeight);
        gc.strokeLine(mark30, barY, mark30, barY + barHeight);

        gc.setStroke(Color.web("#E0E0EC"));
        gc.strokeRoundRect(barX, barY, barWidth, barHeight, 6, 6);

        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Monospaced", FontWeight.BOLD, 13));
        String hpText = String.format("%.0f / %.0f HP (%.0f%%)", health, maxHealth, getHealthPercentage() * 100.0);
        gc.fillText(hpText, barX + barWidth / 2.0 - 75, barY + 15);
    }
}
