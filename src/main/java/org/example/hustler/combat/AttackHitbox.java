package org.example.hustler.combat;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * Quản lý vùng đòn đánh tức thời (Attack Hitbox), sát thương và lực đẩy lùi
 * phát sinh trong một khoảng thời gian hữu hạn (duration).
 */
public class AttackHitbox {

    private Hitbox bounds;
    private final double damage;
    private final double knockbackX;
    private final double knockbackY;
    private double remainingDuration;
    private boolean active;

    public AttackHitbox(Hitbox bounds, double damage, double knockbackX, double knockbackY, double duration) {
        this.bounds = bounds;
        this.damage = damage;
        this.knockbackX = knockbackX;
        this.knockbackY = knockbackY;
        this.remainingDuration = duration;
        this.active = true;
    }

    /**
     * Cập nhật thời gian tồn tại của vùng ra đòn theo delta-time.
     */
    public void update(double deltaTime) {
        if (!active) {
            return;
        }
        remainingDuration -= deltaTime;
        if (remainingDuration <= 0) {
            active = false;
        }
    }

    /**
     * Cập nhật vị trí vùng đánh theo vị trí mới của chủ thể ra đòn.
     */
    public void updatePosition(double x, double y) {
        this.bounds = new Hitbox(x, y, bounds.width(), bounds.height());
    }

    public void render(GraphicsContext gc) {
        if (!active || bounds == null) {
            return;
        }
        gc.setFill(Color.color(1.0, 0.2, 0.2, 0.4));
        gc.fillRect(bounds.x(), bounds.y(), bounds.width(), bounds.height());
        gc.setStroke(Color.RED);
        gc.setLineWidth(1.5);
        gc.strokeRect(bounds.x(), bounds.y(), bounds.width(), bounds.height());
    }

    public Hitbox getBounds() {
        return bounds;
    }

    public double getDamage() {
        return damage;
    }

    public double getKnockbackX() {
        return knockbackX;
    }

    public double getKnockbackY() {
        return knockbackY;
    }

    public boolean isActive() {
        return active;
    }

    public void deactivate() {
        this.active = false;
    }
}
