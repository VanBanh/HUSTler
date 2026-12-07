package org.example.hustler.item;

import org.example.hustler.entity.Player;

/**
 * Lớp trừu tượng đại diện cho các vật phẩm tiêu hao (Consumable Items).
 * Dùng một lần là biến mất khỏi túi đồ.
 */
public abstract class ConsumableItem extends Item {

    protected ConsumableItem(String id, String name, String description, double x, double y) {
        super(id, name, description, x, y, 32.0, 32.0);
    }

    /**
     * Ghi đè phương thức useItem: Khi vật phẩm tiêu hao được dùng,
     * hiệu ứng applyEffect sẽ được áp dụng lên Player và trả về true để xóa khỏi túi đồ.
     */
    @Override
    public boolean useItem(Player player) {
        if (player == null || !player.isAlive()) {
            return false;
        }
        applyEffect(player);
        return true; // Bị tiêu thụ
    }
}
