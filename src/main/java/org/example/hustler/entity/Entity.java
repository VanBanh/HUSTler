package org.example.hustler.entity;

import javafx.scene.canvas.GraphicsContext;
import org.example.hustler.combat.Hitbox;

/**
 * Lớp cơ sở trừu tượng đại diện cho mọi thực thể tồn tại trong thế giới game
 * (Player, NPC, Quái vật, Boss, Bù nhìn luyện tập...).
 * <p>
 * Áp dụng tính Đa hình (Polymorphism) và Kế thừa trong OOP:
 * Cho phép thế giới game (Room / WorldGraph) quản lý toàn bộ các thực thể
 * trong một danh sách duy nhất List&lt;Entity&gt; để update và render tập trung.
 */
public abstract class Entity {

    protected double x;
    protected double y;
    protected double width;
    protected double height;
    protected double vx;
    protected double vy;
    protected boolean alive = true;

    public Entity(double x, double y, double width, double height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.vx = 0.0;
        this.vy = 0.0;
    }

    /**
     * Cập nhật trạng thái thực thể theo từng khung hình (Delta-Time).
     */
    public abstract void update(double deltaTime);

    /**
     * Vẽ hình ảnh thực thể lên Canvas.
     */
    public abstract void render(GraphicsContext gc);

    /**
     * Lấy vùng va chạm hình học (AABB) của thực thể.
     */
    public Hitbox getHitbox() {
        return new Hitbox(x, y, width, height);
    }

    public boolean isAlive() {
        return alive;
    }

    public void setAlive(boolean alive) {
        this.alive = alive;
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

    public double getHeight() {
        return height;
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
}
