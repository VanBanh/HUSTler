package org.example.hustler.item;

import org.example.hustler.entity.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Quản lý kho đồ (Inventory) của Player.
 * Đảm bảo tính đóng gói (Encapsulation), chống tràn số lượng ô đồ.
 */
public class Inventory {

    public static final int DEFAULT_CAPACITY = 20;

    private final int capacity;
    private final List<Item> items;

    public Inventory() {
        this(DEFAULT_CAPACITY);
    }

    public Inventory(int capacity) {
        this.capacity = capacity > 0 ? capacity : DEFAULT_CAPACITY;
        this.items = new ArrayList<>();
    }

    /**
     * Thêm vật phẩm vào kho đồ.
     *
     * @param item Vật phẩm cần nhặt
     * @return true nếu thêm thành công, false nếu kho đồ đã đầy
     */
    public boolean addItem(Item item) {
        if (item == null || items.size() >= capacity) {
            return false;
        }
        item.setDropped(false);
        return items.add(item);
    }

    /**
     * Xóa vật phẩm khỏi kho đồ.
     */
    public boolean removeItem(Item item) {
        return items.remove(item);
    }

    /**
     * Sử dụng vật phẩm tại vị trí chỉ định.
     * Nếu vật phẩm là ConsumableItem và được dùng thành công, nó sẽ bị xóa khỏi kho đồ.
     *
     * @param index  Vị trí ô đồ (0-based)
     * @param player Người chơi sử dụng
     * @return true nếu thao tác sử dụng thành công
     */
    public boolean useItem(int index, Player player) {
        if (index < 0 || index >= items.size() || player == null) {
            return false;
        }

        Item item = items.get(index);
        boolean consumed = item.useItem(player);
        if (consumed) {
            items.remove(index);
        }
        return true;
    }

    /**
     * Trả về danh sách vật phẩm không thể chỉnh sửa trực tiếp bên ngoài (Unmodifiable View).
     */
    public List<Item> getItems() {
        return Collections.unmodifiableList(items);
    }

    public int getCapacity() {
        return capacity;
    }

    public int size() {
        return items.size();
    }

    public boolean isFull() {
        return items.size() >= capacity;
    }
}
