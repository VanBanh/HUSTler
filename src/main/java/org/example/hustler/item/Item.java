package org.example.hustler.item;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import org.example.hustler.combat.Hitbox;
import org.example.hustler.entity.Player;
import org.example.hustler.graphics.AssetManager;

/**
 * Lớp trừu tượng gốc đại diện cho mọi vật phẩm trong game.
 * Áp dụng nguyên lý đóng gói (Encapsulation) và đa hình (Polymorphism).
 */
public abstract class Item {

    private final String id;
    private final String name;
    private final String description;

    // Tọa độ và kích thước trong không gian màn chơi khi rơi
    private double x;
    private double y;
    private double width;
    private double height;
    private boolean dropped;

    // Hiệu ứng nhấp nhô (floating animation) khi rơi trên mặt sàn
    private double floatOffset;
    private double floatTimer;

    protected Item(String id, String name, String description, double x, double y, double width, double height) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.x = x;
        this.y = y;
        this.width = width > 0 ? width : 32.0;
        this.height = height > 0 ? height : 32.0;
        this.dropped = false;
        this.floatOffset = 0.0;
        this.floatTimer = 0.0;
    }

    /**
     * Phương thức trừu tượng đa hình: Sử dụng vật phẩm từ túi đồ.
     *
     * @param player Người chơi sử dụng vật phẩm
     * @return true nếu vật phẩm bị tiêu hao hoặc dùng thành công, false nếu không thể dùng
     */
    public abstract boolean useItem(Player player);

    /**
     * Phương thức trừu tượng đa hình: Kích hoạt hiệu ứng của vật phẩm lên Player.
     *
     * @param player Người chơi nhận hiệu ứng
     */
    public abstract void applyEffect(Player player);

    /**
     * Cập nhật chuyển động hoạt ảnh khi vật phẩm đang rơi hoặc lơ lửng trên sàn.
     */
    public void update(double deltaTime) {
        if (dropped) {
            floatTimer += deltaTime * 3.0;
            floatOffset = Math.sin(floatTimer) * 5.0; // Hiệu ứng lơ lửng nhấp nhô nhẹ 5px
        }
    }

    /**
     * Vẽ vật phẩm ra Canvas.
     */
    public abstract void render(GraphicsContext gc);

    /**
     * Vẽ icon pixel-art của vật phẩm từ {@link AssetManager} (nếu tồn tại).
     * Khi rơi trên sàn tự thêm bóng sáng nhẹ & phóng thoáng +4px mỗi cạnh; khi ở trong HUD slot vẽ khít 32×32.
     */
    protected boolean renderSpriteIcon(GraphicsContext gc, String resourcePath) {
        if (gc == null || resourcePath == null || resourcePath.isBlank()) {
            return false;
        }
        Image icon = AssetManager.getInstance().loadImageOrNull(resourcePath);
        if (icon == null) {
            return false;
        }
        double currentY = y + (dropped ? floatOffset : 0.0);
        double pad = dropped ? 4.0 : 0.0;
        gc.save();
        gc.setImageSmoothing(false);
        if (dropped) {
            gc.setFill(Color.rgb(250, 204, 21, 0.24));
            gc.fillOval(x - 5.0, currentY + height - 3.0, width + 10.0, 9.0);
        }
        gc.drawImage(icon, x - pad, currentY - pad, width + pad * 2.0, height + pad * 2.0);
        gc.restore();
        return true;
    }

    /**
     * Lấy vùng va chạm của vật phẩm khi đang nằm trên sàn để Player nhặt.
     */
    public Hitbox getHitbox() {
        return new Hitbox(x, y + floatOffset, width, height);
    }

    // --- Getters & Setters ---

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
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

    public boolean isDropped() {
        return dropped;
    }

    public void setDropped(boolean dropped) {
        this.dropped = dropped;
        if (!dropped) {
            this.floatOffset = 0.0;
        }
    }

    public double getFloatOffset() {
        return floatOffset;
    }
}
