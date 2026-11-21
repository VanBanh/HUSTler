package org.example.hustler.entity;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import org.example.hustler.combat.Damageable;

/**
 * Thực thể nhân vật người chơi phục vụ tương tác chiến đấu với Quái vật và Boss môn học
 * (nhận sát thương, hiệu ứng khóa chân Root / làm chậm Slow từ kỹ năng Boss).
 */
public class Player extends Entity implements Damageable {

    private double health;
    private double maxHealth;
    private double baseSpeed;
    private double speedMultiplier = 1.0;
    private double slowTimer = 0.0;
    private boolean rooted = false;
    private double rootTimer = 0.0;

    public Player(double x, double y) {
        this(x, y, 44, 68, 250.0, 360.0);
    }

    public Player(double x, double y, double width, double height, double maxHealth, double baseSpeed) {
        super(x, y, width, height);
        this.maxHealth = maxHealth;
        this.health = maxHealth;
        this.baseSpeed = baseSpeed;
    }

    @Override
    public void update(double deltaTime) {
        if (!active || isDead()) {
            return;
        }

        if (rootTimer > 0) {
            rootTimer -= deltaTime;
            if (rootTimer <= 0) {
                rootTimer = 0;
                rooted = false;
            }
        }

        if (slowTimer > 0) {
            slowTimer -= deltaTime;
            if (slowTimer <= 0) {
                slowTimer = 0;
                speedMultiplier = 1.0;
            }
        }

        if (!rooted) {
            x += vx * speedMultiplier * deltaTime;
            y += vy * speedMultiplier * deltaTime;
        }
    }

    public void applySlow(double factor, double durationSeconds) {
        double clamped = Math.max(0.0, Math.min(1.0, factor));
        if (durationSeconds > 0) {
            this.speedMultiplier = Math.min(this.speedMultiplier, clamped);
            this.slowTimer = Math.max(this.slowTimer, durationSeconds);
        }
    }

    public void applyRoot(double durationSeconds) {
        if (durationSeconds > 0) {
            this.rooted = true;
            this.rootTimer = Math.max(this.rootTimer, durationSeconds);
        }
    }

    public void healFull() {
        this.health = this.maxHealth;
        this.active = true;
    }

    @Override
    public void takeDamage(double amount) {
        if (amount <= 0 || isDead()) {
            return;
        }
        this.health = Math.max(0.0, this.health - amount);
        if (this.health <= 0) {
            this.active = false;
        }
    }

    @Override
    public boolean isDead() {
        return health <= 0;
    }

    @Override
    public double getHealth() {
        return health;
    }

    public void setHealth(double health) {
        this.health = Math.max(0.0, Math.min(maxHealth, health));
        this.active = this.health > 0;
    }

    @Override
    public double getMaxHealth() {
        return maxHealth;
    }

    public double getBaseSpeed() {
        return baseSpeed;
    }

    public double getEffectiveSpeed() {
        return rooted ? 0.0 : baseSpeed * speedMultiplier;
    }

    public double getSpeedMultiplier() {
        return speedMultiplier;
    }

    public boolean isRooted() {
        return rooted && rootTimer > 0;
    }

    public boolean isSlowed() {
        return slowTimer > 0 && speedMultiplier < 1.0;
    }

    public double getSlowTimer() {
        return slowTimer;
    }

    public double getRootTimer() {
        return rootTimer;
    }

    @Override
    public void render(GraphicsContext gc) {
        if (!active || gc == null) {
            return;
        }
        gc.setFill(Color.web("#4E95FF"));
        gc.fillRect(x, y, width, height);
    }
}
