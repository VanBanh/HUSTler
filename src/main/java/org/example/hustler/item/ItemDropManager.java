package org.example.hustler.item;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.hustler.entity.Player;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Quản lý cơ chế vật phẩm rơi trên bản đồ (Drop Logic).
 * Yêu cầu người chơi nhấn phím [E] khi đứng cạnh để nhặt, không tự động nhặt bừa bãi.
 */
public class ItemDropManager {

    private final List<Item> droppedItems;

    public ItemDropManager() {
        this.droppedItems = new ArrayList<>();
    }

    /**
     * Sinh vật phẩm rơi tại tọa độ chỉ định trên sàn.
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
     * Cập nhật hoạt ảnh và kiểm tra nhặt đồ thủ công khi người chơi nhấn phím [S].
     *
     * @param deltaTime           Khoảng thời gian giữa 2 khung hình
     * @param player              Người chơi
     * @param isPressingPickupKey Người chơi có đang nhấn phím [S] hay không
     */
    public void update(double deltaTime, Player player, boolean isPressingPickupKey) {
        if (player == null || !player.isAlive()) {
            return;
        }

        Iterator<Item> iterator = droppedItems.iterator();
        while (iterator.hasNext()) {
            Item item = iterator.next();
            item.update(deltaTime);

            // Kiểm tra người chơi có đang đứng trong vùng nhặt đồ hay không
            if (player.getHitbox().intersects(item.getHitbox())) {
                // CHỈ NHẶT KHI NHẤN PHÍM [S]
                if (isPressingPickupKey) {
                    boolean added = player.getInventory().addItem(item);
                    if (added) {
                        iterator.remove();
                    }
                }
            }
        }
    }

    /**
     * Hiển thị tất cả vật phẩm đang rơi và gợi ý phím [E] khi người chơi lại gần.
     */
    public void render(GraphicsContext gc, Player player) {
        for (Item item : droppedItems) {
            // 1. Vẽ bóng mờ / hào quang dưới chân vật phẩm
            double glowX = item.getX() - 4;
            double glowY = item.getY() + item.getHeight() - 4;
            gc.setFill(Color.color(1.0, 0.9, 0.3, 0.25));
            gc.fillOval(glowX, glowY, item.getWidth() + 8, 8);

            // 2. Vẽ hình ảnh vật phẩm
            item.render(gc);

            // 3. Nếu Player đứng gần vật phẩm, hiện thông báo gợi ý "[E] Nhặt"
            if (player != null && player.isAlive() && player.getHitbox().intersects(item.getHitbox())) {
                double tipX = item.getX() - 10;
                double tipY = item.getY() + item.getFloatOffset() - 12;

                gc.setFill(Color.color(0.0, 0.0, 0.0, 0.75));
                gc.fillRoundRect(tipX, tipY - 14, 52, 18, 6, 6);
                gc.setStroke(Color.web("#F1C40F"));
                gc.setLineWidth(1.0);
                gc.strokeRoundRect(tipX, tipY - 14, 52, 18, 6, 6);

                gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 11));
                gc.setFill(Color.web("#F1C40F"));
                gc.fillText("[E] Nhặt", tipX + 5, tipY);
            }
        }
    }

    public List<Item> getDroppedItems() {
        return droppedItems;
    }

    public void clear() {
        droppedItems.clear();
    }
}
