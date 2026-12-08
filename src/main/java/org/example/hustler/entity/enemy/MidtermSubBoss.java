package org.example.hustler.entity.enemy;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcType;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.hustler.entity.Player;
import org.example.hustler.entity.enemy.ai.DsaPhaseStrategy;
import org.example.hustler.entity.enemy.boss.GuardSquadProfile;

import java.util.List;

/**
 * Boss phụ Màn 1 (Đại Số Tuyến Tính): <b>"Kỳ Thi Giữa Kỳ" ({@code MidtermSubBoss})</b>.
 */
public class MidtermSubBoss extends PlatformEnemy {

    public static final double DEFAULT_WIDTH = 64.0;
    public static final double DEFAULT_HEIGHT = 82.0;
    public static final double DEFAULT_MAX_HEALTH = 360.0;
    public static final double DEFAULT_DAMAGE = 18.0;
    public static final double DEFAULT_SPEED = 160.0;

    public static final double GRAVITY = 1250.0;
    public static final double JUMP_VELOCITY = -740.0;
    public static final double MAX_LOW_PLATFORM_STEP_HEIGHT = 205.0;
    public static final double MAX_LOW_PLATFORM_HORIZONTAL_GAP = 120.0;

    public static final int GUARD_SQUAD_SIZE = 3;
    public static final int MAX_ACTIVE_GUARDS = GUARD_SQUAD_SIZE;
    public static final double BASE_GUARD_SUMMON_COOLDOWN = 18.0;
    public static final double GUARD_SUMMON_STEP_INTERVAL = 1.0;
    private static final double[] GUARD_POST_OFFSETS = {-95.0, 95.0, 0.0};

    private static final Color HP_BAR_COLOR = Color.web("#FFAB00");
    private static final Color AFTERIMAGE_COLOR = Color.rgb(255, 171, 0, 0.20);
    private static final Color SLASH_COLOR = Color.web("#FFD740");
    private static final Color LEG_COLOR = Color.web("#37474F");
    private static final Color BODY_STUNNED = Color.web("#FF8F00");
    private static final Color BODY_NORMAL = Color.web("#E65100");
    private static final Color BORDER_SLOWED = Color.web("#00E5FF");
    private static final Color BORDER_NORMAL = Color.web("#FFD740");
    private static final Color HEAD_COLOR = Color.web("#263238");
    private static final Color BLADE_COLOR = Color.web("#FFF59D");

    private static final Font TITLE_FONT = Font.font("SansSerif", FontWeight.EXTRA_BOLD, 11);
    private static final Font CODE_FONT = Font.font("Monospaced", FontWeight.BOLD, 10);

    protected final String courseCode;
    protected final GuardSquadSummoner guardSummoner;

    public MidtermSubBoss(double x, double y) {
        this("Kỳ Thi Giữa Kỳ", "GIỮA KỲ", x, y, DEFAULT_MAX_HEALTH, DEFAULT_DAMAGE, DEFAULT_SPEED);
    }

    public MidtermSubBoss(String parentCourseName, String courseCode, double x, double y,
                          double maxHealth, double damage, double speed) {
        this(parentCourseName, courseCode, x, y, DEFAULT_WIDTH, DEFAULT_HEIGHT,
                maxHealth, damage, speed, GuardSquadProfile.algebraWalkingMelee());
    }

    public MidtermSubBoss(String parentCourseName, String courseCode, double x, double y,
                          double width, double height,
                          double maxHealth, double damage, double speed,
                          GuardSquadProfile squadProfile) {
        super("Kỳ Thi Giữa Kỳ — " + (parentCourseName != null ? parentCourseName : "HUST"),
                x, y, width, height,
                maxHealth, damage, Math.max(CourseBoss.FAST_BOSS_MIN_SPEED, speed),
                new DsaPhaseStrategy(1, "GIỮA KỲ!"),
                GRAVITY, JUMP_VELOCITY, 1.40,
                MAX_LOW_PLATFORM_STEP_HEIGHT, MAX_LOW_PLATFORM_HORIZONTAL_GAP,
                50.0, 185.0,
                6.0, 18.0,
                0.30, 0.55, 90.0,
                false);
        this.courseCode = courseCode != null ? courseCode : "MIDTERM";
        this.guardSummoner = new GuardSquadSummoner(
                this, MAX_ACTIVE_GUARDS, BASE_GUARD_SUMMON_COOLDOWN, GUARD_SUMMON_STEP_INTERVAL,
                GUARD_POST_OFFSETS, squadProfile);
    }

    @Override
    protected void onAfterStrategyUpdate(double deltaTime, Player player) {
        super.onAfterStrategyUpdate(deltaTime, player);
        guardSummoner.update(deltaTime, null, null);
    }

    public Enemy summonGuardMinion(int indexInWave) {
        return guardSummoner.summonOne(indexInWave);
    }

    public int getActiveGuardCount() {
        return guardSummoner.getActiveGuardCount();
    }

    public List<Enemy> getActiveGuards() {
        return guardSummoner.getActiveGuards();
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

    public String getCourseCode() {
        return courseCode;
    }

    @Override
    public void render(GraphicsContext gc) {
        if (!active || isDead() || gc == null) {
            return;
        }

        renderHealthBar(gc, HP_BAR_COLOR);

        double cx = getCenterX();
        double cy = getCenterY();
        double stride = isStunned() ? 0.0 : Math.sin(animTimer * 1.4) * 10.0;

        if (!isStunned() && !isSlowed() && Math.abs(vx) > 125.0) {
            gc.setFill(AFTERIMAGE_COLOR);
            gc.fillRoundRect(x - facingDirection * 18 + 6, y + 18, width - 12, height - 34, 12, 12);
        }

        if (isMeleeSmashing()) {
            gc.setStroke(SLASH_COLOR);
            gc.setLineWidth(7.0);
            double slashX = (facingDirection >= 0) ? cx : (cx - 105);
            gc.strokeArc(slashX, y + 6, 105, 74, facingDirection >= 0 ? -65 : 115, 130, ArcType.OPEN);
        }

        gc.setStroke(LEG_COLOR);
        gc.setLineWidth(7.5);
        gc.strokeLine(cx - 11, y + height - 22, cx - 14 + stride, y + height);
        gc.strokeLine(cx + 11, y + height - 22, cx + 14 - stride, y + height);

        Color bodyFill = isStunned() ? BODY_STUNNED : BODY_NORMAL;
        Color bodyBorder = isSlowed() ? BORDER_SLOWED : BORDER_NORMAL;
        gc.setFill(bodyFill);
        gc.fillRoundRect(x + 6, y + 20, width - 12, height - 38, 12, 12);
        gc.setStroke(bodyBorder);
        gc.setLineWidth(2.5);
        gc.strokeRoundRect(x + 6, y + 20, width - 12, height - 38, 12, 12);

        gc.setFill(HEAD_COLOR);
        gc.fillOval(cx - 14, y + 2, 28, 22);
        gc.setStroke(bodyBorder);
        gc.setLineWidth(2.0);
        gc.strokeOval(cx - 14, y + 2, 28, 22);

        double bladeEndX = cx + facingDirection * (width * 0.60 + (isMeleeSmashing() ? 22.0 : 0.0));
        double bladeEndY = y + 32 + (isMeleeSmashing() ? 10.0 : -8.0);
        gc.setStroke(BLADE_COLOR);
        gc.setLineWidth(4.5);
        gc.strokeLine(cx + facingDirection * 12, y + 38, bladeEndX, bladeEndY);

        gc.setFill(Color.WHITE);
        gc.setFont(TITLE_FONT);
        gc.fillText("GIỮA KỲ", cx - 22, cy + 2);
        gc.setFont(CODE_FONT);
        gc.fillText(courseCode, cx - 18, cy + 16);
    }
}
