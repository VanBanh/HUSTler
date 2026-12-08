package org.example.hustler.item;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * Trang bị: Bút chì 2B chuyên tô đề thi trắc nghiệm đại cương.
 * Tăng sức mạnh tấn công (+15 ATK).
 */
public class ButChi2B extends EquipmentItem {

    public ButChi2B(double x, double y) {
        super("equip_but_chi_2b", "Bút Chì 2B",
              "Bút chì gọt sắc nét dùng tô phiếu trắc nghiệm, tăng 15 ATK.",
              0.0, 15.0, 0.0, 0.0, x, y);
    }

    @Override
    public void render(GraphicsContext gc) {
        if (renderSpriteIcon(gc, "items/item_but_chi_2b.png")) {
            return;
        }
        double currentY = getY() + getFloatOffset();
        // Thân bút chì màu xanh lục đậm (vàng/xanh)
        gc.setFill(Color.web("#2E7D32"));
        gc.fillRect(getX() + 6, currentY + 8, getWidth() - 12, 8);

        // Đầu gọt gỗ
        gc.setFill(Color.web("#D7CCC8"));
        gc.fillPolygon(
            new double[]{getX() + getWidth() - 6, getX() + getWidth() - 1, getX() + getWidth() - 6},
            new double[]{currentY + 8, currentY + 12, currentY + 16},
            3
        );

        // Ngòi chì 2B đen nhánh
        gc.setFill(Color.web("#212121"));
        gc.fillPolygon(
            new double[]{getX() + getWidth() - 3, getX() + getWidth() - 1, getX() + getWidth() - 3},
            new double[]{currentY + 10, currentY + 12, currentY + 14},
            3
        );

        // Tẩy ở đuôi
        gc.setFill(Color.web("#F48FB1"));
        gc.fillRect(getX() + 4, currentY + 8, 3, 8);

        // Viền
        gc.setStroke(Color.web("#1B5E20"));
        gc.setLineWidth(1.2);
        gc.strokeRect(getX() + 6, currentY + 8, getWidth() - 12, 8);
    }
}
