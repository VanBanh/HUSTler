package org.example.hustler.item;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * Trang bị: Thẻ sinh viên Đại học Bách Khoa Hà Nội mạ vàng.
 * Tăng mạnh chỉ số phòng thủ (+8 DEF) và thêm +20 Max HP.
 */
public class TheSinhVien extends EquipmentItem {

    public TheSinhVien(double x, double y) {
        super("equip_the_sinh_vien", "Thẻ Sinh Viên HUST",
              "Thẻ sinh viên tích hợp ngân hàng mạ bóng, tăng 8 DEF và 20 Max HP.",
              20.0, 0.0, 8.0, 0.0, x, y);
    }

    @Override
    public void render(GraphicsContext gc) {
        if (renderSpriteIcon(gc, "items/item_the_sinh_vien.png")) {
            return;
        }
        double currentY = getY() + getFloatOffset();
        // Nền thẻ sinh viên màu đỏ truyền thống Bách Khoa
        gc.setFill(Color.web("#B71C1C"));
        gc.fillRoundRect(getX() + 2, currentY + 6, getWidth() - 4, getHeight() - 12, 6, 6);

        // Ô ảnh thẻ màu trắng
        gc.setFill(Color.WHITE);
        gc.fillRect(getX() + 6, currentY + 10, 8, 10);

        // Vạch từ tính / chip màu vàng đồng
        gc.setFill(Color.web("#FFD700"));
        gc.fillRect(getX() + 18, currentY + 12, 10, 4);

        // Viền thẻ
        gc.setStroke(Color.web("#EF5350"));
        gc.setLineWidth(1.2);
        gc.strokeRoundRect(getX() + 2, currentY + 6, getWidth() - 4, getHeight() - 12, 6, 6);
    }
}
