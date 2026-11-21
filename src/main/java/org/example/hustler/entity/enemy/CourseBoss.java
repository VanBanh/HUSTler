package org.example.hustler.entity.enemy;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcType;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.hustler.core.GameSettings;
import org.example.hustler.entity.Player;
import org.example.hustler.entity.enemy.ai.DesperateAttackStrategy;
import org.example.hustler.entity.enemy.ai.DsaPhaseStrategy;

import java.io.InputStream;

/**
 * Lớp Boss Môn Học tại Đại Học Bách Khoa Hà Nội (Đại Số, Giải Tích 1, CTDL & GT, Hệ Điều Hành, Đồ Án Tốt Nghiệp).
 * <p>
 * Cơ chế đặc biệt của Boss:
 * <ul>
 *   <li><b>Khiên Bất Tử Đầu Màn</b>: Khi mới vào màn chơi, Boss có khiên bảo vệ không thể mất máu.
 *       Định kỳ Boss tự triệu hồi các quái nhỏ (Điểm F, Trượt Môn, Deadline). Chỉ khi Boss đã tạo ra
 *       <b>trên 5 quái nhỏ</b> ({@code summonedMinionCount > 5}, tức từ con thứ 6 trở đi) thì khiên mới vỡ
 *       và Boss mới bắt đầu nhận sát thương.</li>
 *   <li><b>Kết hợp Tầm Xa & Đánh Tầm Gần</b>: Vừa bắn đạn/thả vùng khóa chân tầm xa (số tia đạn vừa phải, dễ nhìn),
 *       vừa vung quyền trượng đập cận chiến (Melee Smash) khi Player lại gần.</li>
 *   <li><b>Tốc độ di chuyển chậm rãi, uy lực</b>.</li>
 *   <li><b>Quản lý 3 Phase theo % máu</b>:
 *     <ul>
 *       <li>Phase 1 ({@code > 65%}): {@link DsaPhaseStrategy} (Phase 1).</li>
 *       <li>Phase 2 ({@code 30% - 65%}): {@link DsaPhaseStrategy} (Phase 2).</li>
 *       <li>Phase 3 ({@code < 30%}): Tự động gọi {@code setStrategy(new DesperateAttackStrategy())}.</li>
 *     </ul>
 *   </li>
 * </ul>
 */
public class CourseBoss extends Enemy {

    public static final double DEFAULT_WIDTH = 92.0;
    public static final double DEFAULT_HEIGHT = 112.0;
    public static final double PHASE_1_THRESHOLD = 0.65;
    public static final double PHASE_3_THRESHOLD = 0.30;
    public static final int REQUIRED_MINIONS_TO_UNLOCK_DAMAGE = 6; // "trên 5 quái" (>= 6)

    private final int academicYear;
    private final String courseCode;
    private final String badgeText;
    private final String trapZoneLabel;
    private int currentPhase = 1;
    private Image sprite;

    // Cơ chế triệu hồi quái con từ Boss lớn & Khiên bất tử trước khi tạo trên 5 quái
    private boolean shieldActive = false;
    private int summonedMinionCount = 0;
    private double baseSummonInterval = 2.6;
    private double summonTimer = 0.0;
    private static final int MAX_TOTAL_SUMMONS = 8;

    // Hoạt ảnh đánh tầm gần (Melee Smash)
    private double meleeAnimTimer = 0.0;

    public CourseBoss(String name, int academicYear, String courseCode, String badgeText,
                      String trapZoneLabel, double x, double y,
                      double maxHealth, double damage, double speed) {
        // Giảm tốc độ di chuyển của Boss chậm lại (tối đa khoảng 55 - 65 px/s)
        super(name, x, y, DEFAULT_WIDTH, DEFAULT_HEIGHT,
                maxHealth, damage, Math.min(speed, 58.0), new DsaPhaseStrategy(1, trapZoneLabel));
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
     * Kích hoạt cơ chế Khiên Bất Tử đầu màn chơi: Boss không thể mất máu cho đến khi tạo ra trên 5 quái nhỏ.
     */
    public CourseBoss enableSpawnProtectionShield() {
        this.shieldActive = (this.summonedMinionCount < REQUIRED_MINIONS_TO_UNLOCK_DAMAGE);
        return this;
    }

    public boolean isInvulnerableUntilMinionsSpawned() {
        return shieldActive && summonedMinionCount < REQUIRED_MINIONS_TO_UNLOCK_DAMAGE;
    }

    /**
     * Boss tự tạo ra 1 quái nhỏ xuất hiện xung quanh vị trí của Boss.
     * Khi tổng số quái do Boss tạo ra đạt trên 5 ({@code >= 6}), khiên bất tử tự động vỡ.
     */
    public Enemy summonOneMinion() {
        String[] minionPool = {"DEADLINE", "DIEM_F", "TRUOT_MON"};
        String chosenType = minionPool[summonedMinionCount % minionPool.length];

        double offsetDir = (summonedMinionCount % 2 == 0) ? -1.0 : 1.0;
        double spawnX = Math.max(80.0, Math.min(1800.0, getCenterX() + offsetDir * (90.0 + (summonedMinionCount * 18.0))));
        double spawnY = "DIEM_F".equals(chosenType) ? Math.max(180.0, y - 160.0) : (y + height - 60.0);

        Enemy minion = EnemyFactory.createEnemy(chosenType, spawnX, spawnY);
        minion.setTarget(this.target);
        spawnMinion(minion);

        summonedMinionCount++;
        if (summonedMinionCount >= REQUIRED_MINIONS_TO_UNLOCK_DAMAGE) {
            shieldActive = false;
        }
        return minion;
    }

    public void triggerMeleeSmashAnimation() {
        this.meleeAnimTimer = 0.35;
        triggerAttackAnimation();
    }

    public boolean isMeleeSmashing() {
        return meleeAnimTimer > 0;
    }

    public double getEffectiveSummonInterval() {
        return baseSummonInterval * GameSettings.getBossCooldownMultiplier();
    }

    @Override
    protected void onBeforeStrategyUpdate(double deltaTime, Player player) {
        if (meleeAnimTimer > 0) {
            meleeAnimTimer = Math.max(0.0, meleeAnimTimer - deltaTime);
        }

        // Tự động tạo quái nhỏ từ Boss lớn theo chu kỳ (có tính hệ số hồi chiêu từ GameSettings)
        if (deltaTime > 0 && summonedMinionCount < MAX_TOTAL_SUMMONS) {
            summonTimer += deltaTime;
            double effectiveInterval = getEffectiveSummonInterval();
            if (summonTimer >= effectiveInterval) {
                summonTimer -= effectiveInterval;
                summonOneMinion();
            }
        }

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

    public int getSummonedMinionCount() {
        return summonedMinionCount;
    }

    public void setShieldActive(boolean shieldActive) {
        this.shieldActive = shieldActive;
    }

    public String getPhaseStatusText() {
        if (isInvulnerableUntilMinionsSpawned()) {
            return String.format("KHIÊN BẤT TỬ (Đã gọi %d/%d quái — Tạo > 5 quái để phá khiên!)",
                    summonedMinionCount, REQUIRED_MINIONS_TO_UNLOCK_DAMAGE);
        }
        return switch (currentPhase) {
            case 1 -> "PHASE 1: Giữa Kỳ (Cận Chiến + Phân Nhánh)";
            case 2 -> "PHASE 2: Cuối Kỳ (Đệ Quy Tăng Cường)";
            case 3 -> "PHASE 3: Đề Thi Tuyệt Vọng (Tỏa Tròn 360°)";
            default -> "PHASE " + currentPhase;
        };
    }

    @Override
    public void render(GraphicsContext gc) {
        if (!active || isDead() || gc == null) {
            return;
        }

        if (sprite != null && !sprite.isError()) {
            gc.drawImage(sprite, x, y, width, height);
            renderBossHud(gc);
            return;
        }

        Color coreColor = switch (currentPhase) {
            case 1 -> Color.web("#00695C");
            case 2 -> Color.web("#E65100");
            default -> Color.web("#B71C1C");
        };
        Color borderColor = switch (currentPhase) {
            case 1 -> Color.web("#50E3C2");
            case 2 -> Color.web("#FFD740");
            default -> Color.web("#FF1744");
        };

        double cx = getCenterX();
        double cy = getCenterY();
        double stride = Math.sin(animTimer) * 7.0;
        double staffRaise = isAttackAnimating() ? -20.0 : 0.0;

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

        renderBossHud(gc);
    }

    private void renderBossHud(GraphicsContext gc) {
        double canvasWidth = gc.getCanvas() != null ? gc.getCanvas().getWidth() : 1920.0;
        double barWidth = 720.0;
        double barHeight = 20.0;
        double barX = (canvasWidth - barWidth) / 2.0;
        double barY = 44.0;

        gc.setFill(Color.rgb(18, 18, 30, 0.90));
        gc.fillRoundRect(barX - 20, barY - 30, barWidth + 40, barHeight + 54, 12, 12);

        gc.setFill(isInvulnerableUntilMinionsSpawned() ? Color.web("#00E5FF") : Color.web("#FFD740"));
        gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 15));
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
