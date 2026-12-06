package org.example.hustler.entity.npc;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * NPC Mẫu: Giảng viên Hướng dẫn Đồ án OOP tại sảnh nhà D3.
 * Giúp kiểm thử hệ thống hội thoại, tương tác mượt mà giữa Player và NPC.
 */
public class GiangVienHuongDan extends NPC {

    public GiangVienHuongDan(double x, double y) {
        super("npc_giang_vien_oop", "Thầy Hướng Dẫn", "Giảng viên bộ môn OOP", x, y, 44.0, 70.0);

        // Nạp kịch bản hội thoại hướng dẫn sinh viên
        addDialogue("Chào em! Thầy thấy em hoàn thiện phần Player, Combat và Item rất tốt đấy!");
        addDialogue("Nhớ sử dụng phím [L] để lướt né chiêu và kết hợp [W/S] với [J/K/U/I] để tạo combo nhé.");
        addDialogue("Chiêu [U] giờ không cần tốn năng lượng đâu, cứ tung chiêu thoải mái để tích nạp 100% cho [I]!");
        addDialogue("Chúc em bảo vệ đồ án HUSTler đạt điểm A tuyệt đối kỳ này nhé!");
    }

    @Override
    protected void renderSprite(GraphicsContext gc) {
        double px = getX();
        double py = getY();

        // 1. Áo sơ mi công sở xanh nhạt & Cà vạt đỏ
        gc.setFill(Color.web("#ECF0F1"));
        gc.fillRoundRect(px, py + 22, getWidth(), getHeight() - 22, 6, 6);

        // Áo vest ngoài màu xám đậm lịch sự
        gc.setFill(Color.web("#34495E"));
        gc.fillRect(px, py + 24, 12, getHeight() - 24);
        gc.fillRect(px + getWidth() - 12, py + 24, 12, getHeight() - 24);

        // Cà vạt đỏ Bách Khoa
        gc.setFill(Color.web("#C0392B"));
        gc.fillPolygon(
                new double[]{px + 19, px + 25, px + 22},
                new double[]{py + 26, py + 26, py + 48},
                3
        );

        // 2. Khuôn mặt giảng viên
        gc.setFill(Color.web("#FAD7A0"));
        gc.fillRoundRect(px + 6, py + 4, getWidth() - 12, 22, 6, 6);

        // Kính cận tri thức
        gc.setStroke(Color.web("#1A252F"));
        gc.setLineWidth(1.5);
        gc.strokeRect(px + 10, py + 10, 8, 7);
        gc.strokeRect(px + 24, py + 10, 8, 7);
        gc.strokeLine(px + 18, py + 13, px + 24, py + 13);

        // Mái tóc đen
        gc.setFill(Color.web("#2C3E50"));
        gc.fillRoundRect(px + 4, py, getWidth() - 8, 8, 4, 4);

        // Viền tổng thể
        gc.setStroke(Color.web("#2C3E50"));
        gc.setLineWidth(1.2);
        gc.strokeRoundRect(px, py + 22, getWidth(), getHeight() - 22, 6, 6);
    }
}
