package org.example.hustler.item;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import org.example.hustler.entity.Player;

/**
 * Vật phẩm tiêu hao: Bánh mì D3 huyền thoại của sinh viên Bách Khoa.
 * Hồi phục 30 HP cho nhân vật (không vượt quá max HP).
 */
public class BanhMiD3 extends ConsumableItem {

    private static final double HEAL_AMOUNT = 30.0;

    public BanhMiD3(double x, double y) {
        super("item_banh_mi_d3", "Bánh Mì D3", "Bánh mì kẹp chả ngõ D3 nóng hổi, hồi phục 30 HP tức thì.", x, y);
    }

    @Override
    public void applyEffect(Player player) {
        if (player != null) {
            player.heal(HEAL_AMOUNT);
        }
    }

    @Override
    public void render(GraphicsContext gc) {
        if (renderSpriteIcon(gc, "items/item_banh_mi_d3.png")) {
            return;
        }
        double currentY = getY() + getFloatOffset();
        // Vẽ thân bánh mì (màu vàng nâu ấm)
        gc.setFill(Color.web("#E69A43"));
        gc.fillRoundRect(getX(), currentY + 6, getWidth(), getHeight() - 12, 10, 10);
        // Vẽ nhân chả/rau
        gc.setFill(Color.web("#88B04B"));
        gc.fillRect(getX() + 4, currentY + 12, getWidth() - 8, 4);
        gc.setFill(Color.web("#D9534F"));
        gc.fillRect(getX() + 6, currentY + 16, getWidth() - 12, 3);
        // Viền
        gc.setStroke(Color.web("#A0522D"));
        gc.setLineWidth(1.5);
        gc.strokeRoundRect(getX(), currentY + 6, getWidth(), getHeight() - 12, 10, 10);
    }
}
