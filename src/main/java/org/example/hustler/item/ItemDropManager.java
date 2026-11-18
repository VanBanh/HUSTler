package org.example.hustler.item;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import org.example.hustler.entity.Player;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Quản lý cơ chế vật phẩm rơi trên bản đồ (Drop Logic) khi quái chết
 * và xử lý va chạm nhặt đồ vào túi (Inventory) của Player.
 */
public class ItemDropManager {

    private final List<Item> droppedItems;

    public ItemDropManager() {
        this.droppedItems = new ArrayList<>();
    }

    /**
     * Sinh vật phẩm rơi tại tọa độ chỉ định (ví dụ khi quái vật bị tiêu diệt).
     */
    public void spawnDrop(Item item, double x, double y) {
        if (item == null) {
            return;
        }
        item.setX(x);
        item.setY(y);
        item.setDropped(true);
        droppedItems.add(item);
    }

    /**
     * Cập nhật hoạt ảnh và phát hiện va chạm nhặt đồ giữa Player và vật phẩm rơi.
     */
    public void update(double deltaTime, Player player) {
        if (player == null || !player.isAlive()) {
            return;
        }

        Iterator<Item> iterator = droppedItems.iterator();
        while (iterator.hasNext()) {
            Item item = iterator.next();
            item.update(deltaTime);

            // Kiểm tra va chạm AABB giữa vùng va chạm của Player và Item
            if (player.getHitbox().intersects(item.getHitbox())) {
                boolean added = player.getInventory().addItem(item);
                if (added) {
                    iterator.remove();
                }
            }
        }
    }

    /**
     * Hiển thị tất cả vật phẩm đang rơi trên màn chơi.
     */
    public void render(GraphicsContext gc) {
        for (Item item : droppedItems) {
            // Hiệu ứng hào quang / bóng mờ dưới vật phẩm rơi
            double glowX = item.getX() - 4;
            double glowY = item.getY() + item.getHeight() - 4;
            gc.setFill(Color.color(1.0, 0.9, 0.3, 0.25));
            gc.fillOval(glowX, glowY, item.getWidth() + 8, 8);

            item.render(gc);
        }
    }

    public List<Item> getDroppedItems() {
        return droppedItems;
    }

    public void clear() {
        droppedItems.clear();
    }
}
