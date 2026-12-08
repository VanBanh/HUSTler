package org.example.hustler.entity.enemy;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.hustler.core.GameSettings;
import org.example.hustler.entity.Player;

/**
 * Lính Gác Màn 2 (Giải Tích 1): <b>Lính Bay Cận Chiến Bổ Nhào ({@code CalculusDiveGuardEnemy})</b>.
 * <ul>
 *   <li>Lơ lửng tuần tra trên không trung, TUYỆT ĐỐI KHÔNG bắn đạn tầm xa.</li>
 *   <li>Đặc biệt ưu tiên phát hiện và lao xuống bổ nhào cận chiến vào người chơi khi đứng trên các bục cao
 *       (có cảnh báo đường lao ngắn trước khi bổ nhào), sau đó vọt ngược lên độ cao ban đầu.</li>
 * </ul>
 */
public class CalculusDiveGuardEnemy extends Enemy {

    public enum FlightState {
        HOVER_PATROL,
        DIVE_TELEGRAPH,
        DIVING_STRIKE,
        ASCEND_BACK
    }

    public static final double DEFAULT_WIDTH = 40.0;
    public static final double DEFAULT_HEIGHT = 40.0;
    public static final double DEFAULT_MAX_HEALTH = 52.0;
    public static final double DEFAULT_DAMAGE = 15.0;
    public static final double DEFAULT_SPEED = 138.0;
    public static final double BASE_DIVE_TELEGRAPH_SECONDS = 0.52;

    private static final Color BODY_COLOR = Color.web("#0097A7");
    private static final Color DIVE_COLOR = Color.web("#FFEA00");
    private static final Color WING_COLOR = Color.web("#80DEEA");
    private static final Color TELEGRAPH_LINE_COLOR = Color.rgb(255, 234, 0, 0.78);
    private static final Font BADGE_FONT = Font.font("Monospaced", FontWeight.BOLD, 11);
    private static final Font WARN_FONT = Font.font("SansSerif", FontWeight.BOLD, 11);

    private FlightState state = FlightState.HOVER_PATROL;
    private double hoverAltitudeY;
    private double hoverPhase = 0.0;
    private double patrolDir = 1.0;
    private double stateTimer = 0.0;
    private double diveCooldown = 0.6;
    private double lockedTargetX;
    private double lockedTargetY;
    private double diveDirX;
    private double diveDirY;
    private final double groundReferenceY;

    public CalculusDiveGuardEnemy(double x, double y) {
        this(x, y, PlatformEnemy.DEFAULT_GROUND_Y);
    }

    public CalculusDiveGuardEnemy(double x, double y, double groundY) {
        super("Lính Bay Đạo Hàm", x, Math.min(y, groundY - 260.0), DEFAULT_WIDTH, DEFAULT_HEIGHT,
                DEFAULT_MAX_HEALTH, DEFAULT_DAMAGE, DEFAULT_SPEED, null);
        this.groundReferenceY = groundY > 0 ? groundY : PlatformEnemy.DEFAULT_GROUND_Y;
        this.hoverAltitudeY = Math.clamp(this.y, 170.0, Math.max(170.0, this.groundReferenceY - 310.0));
        this.y = this.hoverAltitudeY;
    }

    @Override
    protected void onBeforeStrategyUpdate(double deltaTime, Player player) {
        if (deltaTime <= 0 || isStunned()) {
            return;
        }
        hoverPhase += deltaTime * 3.8;
        if (diveCooldown > 0) {
            diveCooldown = Math.max(0.0, diveCooldown - deltaTime);
        }

        switch (state) {
            case HOVER_PATROL -> updateHoverPatrol(deltaTime, player);
            case DIVE_TELEGRAPH -> updateDiveTelegraph(deltaTime);
            case DIVING_STRIKE -> updateDivingStrike(deltaTime, player);
            case ASCEND_BACK -> updateAscendBack(deltaTime);
        }
    }

    private void updateHoverPatrol(double deltaTime, Player player) {
        double moveSpeed = getSpeed();
        double minX = 64.0;
        double maxX = Math.max(minX, roomWidth - 64.0 - width);

        if (player != null && !player.isDead()) {
            double dxToPlayer = player.getCenterX() - getCenterX();
            if (Math.abs(dxToPlayer) > 90.0) {
                patrolDir = Math.signum(dxToPlayer);
            }
        }

        double nextX = x + patrolDir * moveSpeed * deltaTime;
        if (nextX <= minX) {
            nextX = minX;
            patrolDir = 1.0;
        } else if (nextX >= maxX) {
            nextX = maxX;
            patrolDir = -1.0;
        }
        this.vx = patrolDir * moveSpeed;
        this.x = nextX;
        this.y = hoverAltitudeY + Math.sin(hoverPhase) * 18.0;

        if (player != null && !player.isDead() && diveCooldown <= 0) {
            boolean playerElevatedOnPlatform = (player.getY() + player.getHeight()) < (groundReferenceY - 40.0);
            double effectiveRange = playerElevatedOnPlatform ? 560.0 : 340.0;
            if (distanceTo(player) <= effectiveRange) {
                startDiveTelegraph(player);
            }
        }
    }

    private void startDiveTelegraph(Player player) {
        this.state = FlightState.DIVE_TELEGRAPH;
        this.stateTimer = Math.max(0.16, BASE_DIVE_TELEGRAPH_SECONDS * GameSettings.getTelegraphDurationMultiplier());
        this.lockedTargetX = player.getCenterX();
        this.lockedTargetY = Math.min(groundReferenceY - 20.0, player.getCenterY());
        this.vx = 0.0;
        this.vy = 0.0;
    }

    private void updateDiveTelegraph(double deltaTime) {
        stateTimer -= deltaTime;
        if (stateTimer <= 0) {
            double dx = lockedTargetX - getCenterX();
            double dy = lockedTargetY - getCenterY();
            double len = Math.hypot(dx, dy);
            this.diveDirX = len > 1e-4 ? dx / len : 0.0;
            this.diveDirY = len > 1e-4 ? dy / len : 1.0;
            this.state = FlightState.DIVING_STRIKE;
            this.stateTimer = 1.15;
        }
    }

    private void updateDivingStrike(double deltaTime, Player player) {
        stateTimer -= deltaTime;
        double diveSpeed = getSpeed() * 2.55;
        this.vx = diveDirX * diveSpeed;
        this.vy = diveDirY * diveSpeed;
        this.x = Math.clamp(this.x + this.vx * deltaTime, 40.0, Math.max(40.0, roomWidth - 40.0 - width));
        this.y = Math.min(groundReferenceY - height, this.y + this.vy * deltaTime);

        if (player != null && !player.isDead() && intersects(player)) {
            triggerAttackAnimation();
            player.takeDamage(getDamage());
            transitionToAscend();
            return;
        }

        double distToLock = Math.hypot(lockedTargetX - getCenterX(), lockedTargetY - getCenterY());
        if (distToLock <= 22.0 || stateTimer <= 0 || this.y >= groundReferenceY - height - 2.0) {
            transitionToAscend();
        }
    }

    private void transitionToAscend() {
        this.state = FlightState.ASCEND_BACK;
        this.diveCooldown = 1.65 * GameSettings.getBossCooldownMultiplier();
    }

    private void updateAscendBack(double deltaTime) {
        double ascendSpeed = Math.max(120.0, getSpeed() * 1.9);
        this.vx = patrolDir * getSpeed() * 0.45;
        this.vy = -ascendSpeed;
        this.x = Math.clamp(this.x + this.vx * deltaTime, 40.0, Math.max(40.0, roomWidth - 40.0 - width));
        this.y += this.vy * deltaTime;
        if (this.y <= hoverAltitudeY) {
            this.y = hoverAltitudeY;
            this.vy = 0.0;
            this.state = FlightState.HOVER_PATROL;
        }
    }

    public FlightState getFlightState() {
        return state;
    }

    /**
     * Vẽ đường cảnh báo bổ nhào (telegraph) để giữ nguyên phản hồi lối chơi khi dùng sprite sheet TV4.
     */
    public void renderPreSpriteOverlay(GraphicsContext gc) {
        if (!active || isDead() || gc == null || state != FlightState.DIVE_TELEGRAPH) {
            return;
        }
        double cx = getCenterX();
        double cy = getCenterY();
        gc.setStroke(TELEGRAPH_LINE_COLOR);
        gc.setLineWidth(2.2);
        gc.setLineDashes(8.0, 6.0);
        gc.strokeLine(cx, cy, lockedTargetX, lockedTargetY);
        gc.setLineDashes(null);
        gc.strokeOval(lockedTargetX - 18, lockedTargetY - 10, 36, 20);

        gc.setFill(DIVE_COLOR);
        gc.setFont(WARN_FONT);
        gc.fillText("⚠ BỔ NHÀO!", cx - 32, y - 22);
    }

    @Override
    public void render(GraphicsContext gc) {
        if (!active || isDead() || gc == null) {
            return;
        }
        renderHealthBar(gc, WING_COLOR);

        double cx = getCenterX();
        double cy = getCenterY();
        double wingOffset = isStunned() ? 0.0 : Math.sin(animTimer * 2.4) * 12.0;

        renderPreSpriteOverlay(gc);

        boolean diving = (state == FlightState.DIVING_STRIKE || state == FlightState.DIVE_TELEGRAPH);
        gc.setStroke(diving ? DIVE_COLOR : WING_COLOR);
        gc.setLineWidth(3.5);
        gc.strokeLine(cx - 8, cy, x - 12, cy - wingOffset);
        gc.strokeLine(cx + 8, cy, x + width + 12, cy - wingOffset);

        gc.setFill(diving ? Color.web("#F57F17") : BODY_COLOR);
        gc.fillOval(x + 4, y + 4, width - 8, height - 8);
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(1.8);
        gc.strokeOval(x + 4, y + 4, width - 8, height - 8);

        gc.setFill(Color.WHITE);
        gc.setFont(BADGE_FONT);
        gc.fillText("d/dx", cx - 13, cy + 4);
    }
}
