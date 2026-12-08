package org.example.hustler.item;

import org.example.hustler.entity.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Quản lý kho đồ (Inventory) của Player theo cơ chế cố định ô (Fixed Slots).
 * <p>
 * ĐẢM BẢO: Khi người chơi dùng một vật phẩm tại ô X, ô X đó sẽ trở thành rỗng
 * (null),
 * các vật phẩm ở các ô khác GIỮ NGUYÊN VỊ TRÍ, TUYỆT ĐỐI KHÔNG BỊ DỒN SANG
 * TRÁI.
 * Khi nhặt vật phẩm mới, nó sẽ tự động lấp vào ô rỗng đầu tiên từ trái sang
 * phải.
 */
public class Inventory {

    public static final int DEFAULT_CAPACITY = 6;

    private final int capacity;
    private final List<Item> slots;

    public Inventory() {
        this(DEFAULT_CAPACITY);
    }

    public Inventory(int capacity) {
        this.capacity = capacity > 0 ? capacity : DEFAULT_CAPACITY;
        this.slots = new ArrayList<>(this.capacity);
        for (int i = 0; i < this.capacity; i++) {
            this.slots.add(null);
        }
    }

    /**
     * Thêm vật phẩm vào kho đồ (vào ô trống đầu tiên tìm thấy).
     *
     * @param item Vật phẩm cần nhặt
     * @return true nếu thêm thành công, false nếu tất cả các ô đã đầy
     */
    public boolean addItem(Item item) {
        if (item == null) {
            return false;
        }
        for (int i = 0; i < capacity; i++) {
            if (slots.get(i) == null) {
                item.setDropped(false);
                slots.set(i, item);
                return true;
            }
        }
        return false;
    }

    /**
     * Lấy vật phẩm tại ô chỉ định (có thể là null nếu ô trống).
     *
     * @param index Vị trí ô (0-based)
     * @return Item hoặc null nếu ô trống/không hợp lệ
     */
    public Item getItem(int index) {
        if (index < 0 || index >= capacity) {
            return null;
        }
        return slots.get(index);
    }

    /**
     * Xóa vật phẩm khỏi kho đồ (chuyển ô chứa vật phẩm đó thành null).
     * Tự động tháo trang bị (unequip) nếu món đồ đang được nhân vật mặc để tránh rò rỉ chỉ số.
     */
    public boolean removeItem(Item item, Player player) {
        if (item == null) {
            return false;
        }
        for (int i = 0; i < capacity; i++) {
            if (item.equals(slots.get(i))) {
                if (item instanceof EquipmentItem eq && eq.isEquipped() && player != null) {
                    eq.unequip(player);
                }
                slots.set(i, null);
                return true;
            }
        }
        return false;
    }

    /**
     * Xóa vật phẩm khỏi kho đồ (chuyển ô chứa vật phẩm đó thành null).
     */
    public boolean removeItem(Item item) {
        return removeItem(item, null);
    }

    /**
     * Sử dụng vật phẩm tại vị trí chỉ định.
     * <p>
     * Nếu vật phẩm là ConsumableItem và được dùng thành công, ô đó sẽ được đặt lại
     * thành null.
     * CÁC Ô KHÁC GIỮ NGUYÊN VỊ TRÍ, KHÔNG BỊ DỒN SANG TRÁI.
     *
     * @param index  Vị trí ô đồ (0-based)
     * @param player Người chơi sử dụng
     * @return true nếu thao tác sử dụng thành công
     */
    public boolean useItem(int index, Player player) {
        if (index < 0 || index >= capacity || player == null) {
            return false;
        }

        Item item = slots.get(index);
        if (item == null) {
            return false; // Ô này đang trống
        }

        // Chặn trang bị cộng dồn nhiều bản sao của cùng 1 loại EquipmentItem (ví dụ nhiều Thẻ Sinh Viên / Bút Chì 2B)
        if (item instanceof EquipmentItem eq && !eq.isEquipped()) {
            for (int i = 0; i < capacity; i++) {
                if (i == index) {
                    continue;
                }
                Item other = slots.get(i);
                if (other instanceof EquipmentItem otherEq
                        && otherEq.isEquipped()
                        && eq.getId() != null
                        && eq.getId().equals(otherEq.getId())) {
                    return false;
                }
            }
        }

        boolean consumed = item.useItem(player);
        if (consumed) {
            // Đặt ô này thành null, không làm xê dịch các ô khác
            slots.set(index, null);
        }
        return true;
    }

    /**
     * Trả về danh sách các ô đồ (danh sách có kích thước cố định = capacity, ô
     * trống có giá trị null).
     */
    public List<Item> getItems() {
        return Collections.unmodifiableList(slots);
    }

    public int getCapacity() {
        return capacity;
    }

    /**
     * Số lượng vật phẩm hiện có trong kho (số ô không null).
     */
    public int size() {
        int count = 0;
        for (Item item : slots) {
            if (item != null) {
                count++;
            }
        }
        return count;
    }

    /**
     * Kiểm tra kho đồ đã kín hết các ô hay chưa.
     */
    public boolean isFull() {
        return size() >= capacity;
    }
}
