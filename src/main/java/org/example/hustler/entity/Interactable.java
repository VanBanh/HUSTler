package org.example.hustler.entity;

import javafx.scene.canvas.GraphicsContext;
import org.example.hustler.combat.Hitbox;

/**
 * Interface trừu tượng hóa mọi thực thể có khả năng tương tác với Player trong game
 * (NPC, bảng thông báo, rương đồ, cổng chuyển cảnh, cửa hàng, máy bán nước tự động...).
 * <p>
 * Áp dụng nguyên lý Single Responsibility và Open/Closed Principle:
 * Bất kỳ đối tượng tương tác mới nào chỉ cần hiện thực interface này
 * mà không cần phải can thiệp hay sửa đổi lớp Player.
 */
public interface Interactable {

    /**
     * Lấy vùng va chạm hình học (AABB) dùng để phát hiện cự ly tương tác.
     */
    Hitbox getInteractionBounds();

    /**
     * Kiểm tra người chơi có đang đứng trong phạm vi tương tác hay không.
     */
    boolean isPlayerInRange(Player player);

    /**
     * Kích hoạt hành vi tương tác khi người chơi nhấn phím tương tác (mặc định phím [E]).
     */
    void onInteract(Player player);

    /**
     * Lấy văn bản gợi ý hiển thị trên đầu đối tượng khi người chơi lại gần.
     * Ví dụ: "[E] Nói chuyện", "[E] Nhặt đồ", "[E] Qua cổng".
     */
    String getPromptText();

    /**
     * Vẽ bong bóng gợi ý tương tác lên Canvas khi người chơi đứng trong phạm vi.
     */
    void renderPrompt(GraphicsContext gc, Player player);
}
