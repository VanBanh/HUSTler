package org.example.hustler.combat;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import org.example.hustler.entity.Entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Đạn bắn ra trong hệ thống chiến đấu.
 * <ul>
 *   <li>Đạn tầm xa của Boss ({@code fromEnemy == true}): hỗ trợ hiệu ứng gây choáng ({@code stunDuration}) lên người chơi
 *       và cơ chế tách nhánh đệ quy ("Cây nhị phân phân nhánh").</li>
 *   <li>Đạn tầm xa của người chơi ({@code fromEnemy == false}): hỗ trợ hiệu ứng làm chậm ({@code slowFactor}, {@code slowDuration})
 *       lên Boss và quái vật.</li>
 * </ul>
 */
public class Projectile extends Entity {

    private static final Color DEFAULT_ENEMY_COLOR = Color.web("#FF5252");
    private static final Color DEFAULT_PLAYER_COLOR = Color.web("#50E3C2");

    private final double damage;
    private final boolean fromEnemy;
    private final double maxLifeTime;
    private double lifeTime;
    private Color color;
    private double stunDuration = 0.0;
    private double slowFactor = 1.0;
    private double slowDuration = 0.0;

    // Cấu hình cho chiêu "Cây nhị phân phân nhánh" (Binary Tree Branching)
    private boolean branchingEnabled = false;
    private int remainingBranches = 0;
    private double branchInterval = 0.35;
    private double branchTimer = 0.0;
    private double branchSpreadAngleRad = Math.toRadians(28);
    private final List<Projectile> childProjectiles = new ArrayList<>();

    public Projectile(double x, double y, double vx, double vy, double damage, boolean fromEnemy) {
        this(x, y, 12, 12, vx, vy, damage, fromEnemy, 4.0,
                fromEnemy ? DEFAULT_ENEMY_COLOR : DEFAULT_PLAYER_COLOR);
    }

    public Projectile(double x, double y, double width, double height,
                      double vx, double vy, double damage, boolean fromEnemy,
                      double maxLifeTime, Color color) {
        super(x, y, width, height);
        this.vx = vx;
        this.vy = vy;
        this.damage = damage;
        this.fromEnemy = fromEnemy;
        this.maxLifeTime = maxLifeTime;
        this.lifeTime = 0.0;
        this.color = color != null ? color : DEFAULT_ENEMY_COLOR;
    }

    /**
     * Cấu hình thời gian gây choáng (giây) khi đạn đánh xa trúng mục tiêu.
     */
    public Projectile withStunDuration(double stunDuration) {
        this.stunDuration = Math.max(0.0, stunDuration);
        return this;
    }

    public double getStunDuration() {
        return stunDuration;
    }

    /**
     * Cấu hình hiệu ứng làm chậm tốc độ di chuyển (ví dụ đạn tầm xa của người chơi làm chậm Boss).
     */
    public Projectile withSlowEffect(double slowFactor, double slowDuration) {
        if (slowDuration > 0) {
            this.slowFactor = Math.clamp(slowFactor, 0.1, 1.0);
            this.slowDuration = slowDuration;
        }
        return this;
    }

    public double getSlowFactor() {
        return slowFactor;
    }

    public double getSlowDuration() {
        return slowDuration;
    }

    /**
     * Kích hoạt cơ chế tự tách nhánh như cây nhị phân sau mỗi khoảng thời gian {@code branchInterval}.
     */
    public Projectile configureBinaryBranching(int depth, double branchInterval, double spreadAngleRad) {
        this.branchingEnabled = depth > 0;
        this.remainingBranches = Math.max(0, depth);
        this.branchInterval = Math.max(0.05, branchInterval);
        this.branchSpreadAngleRad = spreadAngleRad;
        this.branchTimer = 0.0;
        return this;
    }

    @Override
    public void update(double deltaTime) {
        if (!active) {
            return;
        }

        x += vx * deltaTime;
        y += vy * deltaTime;
        lifeTime += deltaTime;

        if (branchingEnabled && remainingBranches > 0) {
            branchTimer += deltaTime;
            if (branchTimer >= branchInterval) {
                spawnBinaryChildren();
                active = false;
                return;
            }
        }

        if (lifeTime >= maxLifeTime) {
            active = false;
        }
    }

    private void spawnBinaryChildren() {
        double speed = Math.hypot(vx, vy);
        double baseAngle = Math.atan2(vy, vx);
        double leftAngle = baseAngle - branchSpreadAngleRad;
        double rightAngle = baseAngle + branchSpreadAngleRad;
        double remainingLife = Math.max(0.5, maxLifeTime - lifeTime);

        Projectile leftChild = new Projectile(
                x, y, width, height,
                Math.cos(leftAngle) * speed,
                Math.sin(leftAngle) * speed,
                damage, fromEnemy,
                remainingLife,
                color
        ).withStunDuration(this.stunDuration)
                .withSlowEffect(this.slowFactor, this.slowDuration)
                .configureBinaryBranching(remainingBranches - 1, branchInterval, branchSpreadAngleRad);

        Projectile rightChild = new Projectile(
                x, y, width, height,
                Math.cos(rightAngle) * speed,
                Math.sin(rightAngle) * speed,
                damage, fromEnemy,
                remainingLife,
                color
        ).withStunDuration(this.stunDuration)
                .withSlowEffect(this.slowFactor, this.slowDuration)
                .configureBinaryBranching(remainingBranches - 1, branchInterval, branchSpreadAngleRad);

        childProjectiles.add(leftChild);
        childProjectiles.add(rightChild);
    }

    public List<Projectile> consumeChildProjectiles() {
        if (childProjectiles.isEmpty()) {
            return Collections.emptyList();
        }
        List<Projectile> spawned = new ArrayList<>(childProjectiles);
        childProjectiles.clear();
        return spawned;
    }

    public List<Projectile> getPendingChildProjectiles() {
        return Collections.unmodifiableList(childProjectiles);
    }

    public double getDamage() {
        return damage;
    }

    public boolean isFromEnemy() {
        return fromEnemy;
    }

    public boolean isBranchingEnabled() {
        return branchingEnabled;
    }

    public int getRemainingBranches() {
        return remainingBranches;
    }

    public Color getColor() {
        return color;
    }

    public void setColor(Color color) {
        if (color != null) {
            this.color = color;
        }
    }

    @Override
    public void render(GraphicsContext gc) {
        if (!active || gc == null) {
            return;
        }
        gc.setFill(color);
        gc.fillOval(x, y, width, height);
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(1.0);
        gc.strokeOval(x, y, width, height);
    }
}
