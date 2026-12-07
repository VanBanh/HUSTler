package org.example.hustler.combat;

/**
 * Lớp đại diện cho vùng va chạm (AABB - Axis-Aligned Bounding Box).
 * Hỗ trợ kiểm tra va chạm giữa các thực thể, đòn đánh và vật phẩm trong game.
 */
public record Hitbox(double x, double y, double width, double height) {

    public Hitbox {
        if (width < 0 || height < 0) {
            throw new IllegalArgumentException("Kích thước Hitbox không được âm: " + width + "x" + height);
        }
    }

    /**
     * Kiểm tra va chạm hình học (giao nhau) với một Hitbox khác theo chuẩn AABB.
     *
     * @param other Hitbox cần kiểm tra va chạm
     * @return true nếu hai vùng va chạm chồng lấn nhau, ngược lại false
     */
    public boolean intersects(Hitbox other) {
        if (other == null) {
            return false;
        }
        return this.x < other.x + other.width &&
               this.x + this.width > other.x &&
               this.y < other.y + other.height &&
               this.y + this.height > other.y;
    }

    /**
     * Kiểm tra một điểm tọa độ (px, py) có nằm trong vùng Hitbox hay không.
     */
    public boolean contains(double px, double py) {
        return px >= this.x && px <= this.x + this.width &&
               py >= this.y && py <= this.y + this.height;
    }

    /**
     * Dịch chuyển Hitbox theo độ dời (offsetX, offsetY).
     */
    public Hitbox offset(double offsetX, double offsetY) {
        return new Hitbox(this.x + offsetX, this.y + offsetY, this.width, this.height);
    }
}
