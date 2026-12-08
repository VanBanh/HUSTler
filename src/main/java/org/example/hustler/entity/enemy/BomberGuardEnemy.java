package org.example.hustler.entity.enemy;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.hustler.core.GameSettings;
import org.example.hustler.entity.Player;

/**
 * Lính Gác Màn 3 (CTDL &amp; GT): <b>Lính Cảm Tử Tự Nổ ({@code BomberGuardEnemy})</b>.
 * <ul>
 *   <li>Chạy tốc độ cao áp sát người chơi trên mặt đất và nhảy lên bục thấp, TUYỆT ĐỐI KHÔNG bắn đạn.</li>
 *   <li>Khi vào tầm áp sát ({@link #IGNITE_RANGE}), dừng lại kích hoạt cảnh báo ngắn (telegraph vòng tròn đỏ nhấp nháy)
 *       rồi tự phát nổ gây sát thương vùng ({@link #EXPLOSION_RADIUS}).</li>
 * </ul>
 */
public class BomberGuardEnemy extends PlatformEnemy {

    public static final double DEFAULT_WIDTH = 36.0;
    public static final double DEFAULT_HEIGHT = 42.0;
    public static final double DEFAULT_MAX_HEALTH = 38.0;
    public static final double DEFAULT_DAMAGE = 28.0;
    public static final double DEFAULT_SPEED = 168.0;
    public static final double GRAVITY = 980.0;
    public static final double JUMP_VELOCITY = -630.0;
    public static final double IGNITE_RANGE = 78.0;
    public static final double EXPLOSION_RADIUS = 126.0;
    public static final double BASE_FUSE_SECONDS = 0.62;

    private static final Color BODY_RUN = Color.web("#D84315");
    private static final Color BODY_FUSE = Color.web("#FF1744");
    private static final Color FUSE_AURA_FILL = Color.rgb(255, 23, 68, 0.20);
    private static final Color FUSE_AURA_STROKE = Color.web("#FFEA00");
    private static final Color LEG_COLOR = Color.web("#3E2723");
    private static final Font BADGE_FONT = Font.font("Monospaced", FontWeight.EXTRA_BOLD, 9.5);
    private static final Font WARN_FONT = Font.font("SansSerif", FontWeight.EXTRA_BOLD, 12);

    private boolean fusePrimed = false;
    private double fuseTimer = 0.0;
    private double totalFuseDuration = BASE_FUSE_SECONDS;
    private boolean exploded = false;

    public BomberGuardEnemy(double x, double y) {
        this(x, y, DEFAULT_GROUND_Y);
    }

    public BomberGuardEnemy(double x, double y, double groundY) {
        super("Lính Cảm Tử O(2^n)", x, y, DEFAULT_WIDTH, DEFAULT_HEIGHT,
                DEFAULT_MAX_HEALTH, DEFAULT_DAMAGE, DEFAULT_SPEED, null,
                GRAVITY, JUMP_VELOCITY, 1.45,
                205.0, 85.0,
                40.0, 140.0,
                5.0, 16.0,
                0.28, 0.55, 80.0,
                true);
        this.lastGroundY = groundY > 0 ? groundY : DEFAULT_GROUND_Y;
        this.onGround = (y + DEFAULT_HEIGHT) >= (this.lastGroundY - 2.0);
    }

    @Override
    protected void onBeforeStrategyUpdate(double deltaTime, Player player) {
        super.onBeforeStrategyUpdate(deltaTime, player);
        if (deltaTime <= 0 || isDead() || !active || isStunned()) {
            return;
        }

        if (fusePrimed) {
            vx = 0.0;
            fuseTimer -= deltaTime;
            if (fuseTimer <= 0) {
                detonate(player);
            }
            return;
        }

        if (player == null || player.isDead()) {
            vx = 0.0;
            return;
        }

        double dist = distanceTo(player);
        if (dist <= IGNITE_RANGE) {
            primeFuse();
            return;
        }

        double dx = player.getCenterX() - getCenterX();
        double dy = player.getCenterY() - getCenterY();
        double moveSpeed = getSpeed();
        if (Math.abs(dx) > 6.0) {
            double dir = Math.signum(dx);
            double step = Math.min(Math.abs(dx), moveSpeed * deltaTime);
            double maxX = Math.max(48.0, roomWidth - 48.0 - width);
            vx = dir * moveSpeed;
            x = Math.clamp(x + dir * step, 48.0, maxX);
        } else {
            vx = 0.0;
        }

        if (canJumpToNearbyLowPlatform(player)) {
            jump();
        } else if (dy > 55.0) {
            dropDownFromPlatform();
        }
    }

    private void primeFuse() {
        this.fusePrimed = true;
        this.totalFuseDuration = Math.max(0.22, BASE_FUSE_SECONDS * GameSettings.getTelegraphDurationMultiplier());
        this.fuseTimer = this.totalFuseDuration;
        this.vx = 0.0;
    }

    private void detonate(Player player) {
        this.exploded = true;
        if (player != null && player.isAlive() && distanceTo(player) <= EXPLOSION_RADIUS) {
            double pushDir = (player.getCenterX() >= getCenterX()) ? 1.0 : -1.0;
            player.takeDamage(getDamage(), pushDir * 320.0, -180.0);
        }
        this.health = 0.0;
        setAlive(false);
    }

    public boolean isFusePrimed() {
        return fusePrimed && active && !isDead();
    }

    public double getFuseTimer() {
        return fuseTimer;
    }

    public boolean hasExploded() {
        return exploded;
    }

    /**
     * Vẽ vòng tròn bán kính nổ và bộ đếm cảnh báo trước khi tự hủy (dùng chung cho cả chế độ sprite TV4).
     */
    public void renderPreSpriteOverlay(GraphicsContext gc) {
        if (!active || isDead() || gc == null || !fusePrimed) {
            return;
        }
        double cx = getCenterX();
        double cy = getCenterY();
        double progress = 1.0 - Math.clamp(fuseTimer / Math.max(0.05, totalFuseDuration), 0.0, 1.0);
        gc.setFill(FUSE_AURA_FILL);
        gc.fillOval(cx - EXPLOSION_RADIUS, cy - EXPLOSION_RADIUS, EXPLOSION_RADIUS * 2.0, EXPLOSION_RADIUS * 2.0);
        gc.setStroke(FUSE_AURA_STROKE);
        gc.setLineWidth(2.4);
        gc.strokeOval(cx - EXPLOSION_RADIUS * progress, cy - EXPLOSION_RADIUS * progress,
                EXPLOSION_RADIUS * 2.0 * progress, EXPLOSION_RADIUS * 2.0 * progress);

        gc.setFill(FUSE_AURA_STROKE);
        gc.setFont(WARN_FONT);
        gc.fillText(String.format("⚠ NỔ %.1fs!", fuseTimer), cx - 34, y - 22);
    }

    @Override
    public void render(GraphicsContext gc) {
        if (!active || isDead() || gc == null) {
            return;
        }

        double cx = getCenterX();
        double cy = getCenterY();

        renderPreSpriteOverlay(gc);

        renderHealthBar(gc, BODY_FUSE);

        double stride = (isStunned() || fusePrimed) ? 0.0 : Math.sin(animTimer * 1.5) * 6.5;
        gc.setStroke(LEG_COLOR);
        gc.setLineWidth(4.5);
        gc.strokeLine(cx - 5, y + height - 11, cx - 7 + stride, y + height);
        gc.strokeLine(cx + 5, y + height - 11, cx + 7 - stride, y + height);

        boolean blinkWhite = fusePrimed && ((int) (fuseTimer * 18.0) % 2 == 0);
        gc.setFill(blinkWhite ? Color.web("#FFF59D") : (fusePrimed ? BODY_FUSE : BODY_RUN));
        gc.fillOval(x + 2, y + 6, width - 4, height - 15);
        gc.setStroke(FUSE_AURA_STROKE);
        gc.setLineWidth(1.8);
        gc.strokeOval(x + 2, y + 6, width - 4, height - 15);

        // Ngòi nổ cháy trên đỉnh
        gc.setStroke(FUSE_AURA_STROKE);
        gc.setLineWidth(2.5);
        gc.strokeLine(cx, y + 6, cx + 6, y - 4);

        gc.setFill(blinkWhite ? Color.BLACK : Color.WHITE);
        gc.setFont(BADGE_FONT);
        gc.fillText("BOOM", cx - 13, cy + 2);
    }
}
