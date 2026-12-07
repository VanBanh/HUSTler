package org.example.hustler.entity;

import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import org.example.hustler.combat.Hitbox;
import org.example.hustler.core.Renderable;
import org.example.hustler.core.Updatable;

/**
 * Lớp trừu tượng gốc cho tất cả các thực thể trong game (Player, NPC, Enemy, Projectile, TrapZone...).
 */
public abstract class Entity implements Updatable, Renderable {

    protected double x;
    protected double y;
    protected double width;
    protected double height;
    protected double vx;
    protected double vy;
    protected boolean alive = true;
    protected boolean active = true;

    public Entity(double x, double y, double width, double height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    /**
     * Lấy vùng va chạm chuẩn AABB ({@link Hitbox}) theo hợp đồng ARCHITECTURE.md v2.1.
     */
    public Hitbox getHitbox() {
        return new Hitbox(x, y, width, height);
    }

    /**
     * Trả về hộp giới hạn (bounding box) phục vụ kiểm tra va chạm JavaFX.
     */
    public Rectangle2D getBounds() {
        return new Rectangle2D(x, y, width, height);
    }

    /**
     * Kiểm tra va chạm (AABB) trực tiếp không cấp phát đối tượng tạm giúp tối ưu bộ nhớ ở 60 FPS.
     */
    public boolean intersects(Entity other) {
        if (other == null || !this.isAlive() || !other.isAlive()
                || this.width <= 0 || this.height <= 0
                || other.width <= 0 || other.height <= 0) {
            return false;
        }
        return this.x < other.x + other.width
                && this.x + this.width > other.x
                && this.y < other.y + other.height
                && this.y + this.height > other.y;
    }

    /**
     * Tính khoảng cách từ tâm thực thể này đến tâm thực thể khác.
     */
    public double distanceTo(Entity other) {
        if (other == null) {
            return Double.MAX_VALUE;
        }
        double dx = other.getCenterX() - this.getCenterX();
        double dy = other.getCenterY() - this.getCenterY();
        return Math.hypot(dx, dy);
    }

    public double getCenterX() {
        return x + width / 2.0;
    }

    public double getCenterY() {
        return y + height / 2.0;
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public double getWidth() {
        return width;
    }

    public void setWidth(double width) {
        this.width = width;
    }

    public double getHeight() {
        return height;
    }

    public void setHeight(double height) {
        this.height = height;
    }

    public double getVx() {
        return vx;
    }

    public void setVx(double vx) {
        this.vx = vx;
    }

    public double getVy() {
        return vy;
    }

    public void setVy(double vy) {
        this.vy = vy;
    }

    public boolean isAlive() {
        return alive && active;
    }

    public void setAlive(boolean alive) {
        this.alive = alive;
        this.active = alive;
    }

    public boolean isActive() {
        return active && alive;
    }

    public void setActive(boolean active) {
        this.active = active;
        this.alive = active;
    }

    @Override
    public abstract void update(double deltaTime);

    @Override
    public abstract void render(GraphicsContext gc);
}
