package org.example.hustler.entity;

import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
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
    protected boolean active = true;

    public Entity(double x, double y, double width, double height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    /**
     * Trả về hộp giới hạn (bounding box) phục vụ kiểm tra va chạm.
     */
    public Rectangle2D getBounds() {
        return new Rectangle2D(x, y, width, height);
    }

    /**
     * Kiểm tra va chạm (AABB) với một thực thể khác.
     */
    public boolean intersects(Entity other) {
        if (other == null || !this.active || !other.active) {
            return false;
        }
        return this.getBounds().intersects(other.getBounds());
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

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public abstract void update(double deltaTime);

    @Override
    public abstract void render(GraphicsContext gc);
}
