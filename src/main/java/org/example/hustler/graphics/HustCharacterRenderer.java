package org.example.hustler.graphics;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

public class HustCharacterRenderer {

    public static void render(GraphicsContext gc, double x, double y, double width, double height,
                              int facingDir, boolean isRunning, boolean onGround, double animTime) {
        renderScaled(gc, x, y, width, height, 1.0, facingDir, isRunning, onGround, animTime);
    }

    public static void renderScaled(GraphicsContext gc, double x, double y, double width, double height, double scale,
                                    int facingDir, boolean isRunning, boolean onGround, double animTime) {
        gc.save();
        gc.translate(x, y);
        gc.scale(scale, scale);

        double legSwing = isRunning ? Math.sin(animTime * 15.0) * 8.0 : (!onGround ? 5.5 : 0);
        double armSwing = isRunning ? -Math.sin(animTime * 15.0) * 6.5 : (!onGround ? -4.0 : 0);
        double bobY = isRunning ? Math.abs(Math.sin(animTime * 15.0)) * -2.8 : Math.sin(animTime * 2.5) * 0.8;
        double cordSway = isRunning ? Math.sin(animTime * 15.0) * 2.6 : Math.sin(animTime * 2.0) * 0.8;

        double py = bobY;

        // 1. Bóng đổ tiếp xúc mặt đất
        gc.setFill(Color.rgb(15, 23, 42, 0.30));
        gc.fillOval(5, height - 5, width - 10, 10);

        // 2. Balo đen đeo sau lưng (quai đeo & khóa cài sắc nét)
        double bagX = (facingDir == 1) ? -2 : width - 13;
        gc.setFill(Color.web("#1F242D"));
        gc.fillRoundRect(bagX, py + 27, 15, 33, 7, 7);
        gc.setStroke(Color.web("#0F172A"));
        gc.setLineWidth(1.2);
        gc.strokeRoundRect(bagX, py + 27, 15, 33, 7, 7);
        gc.setFill(Color.web("#374151"));
        gc.fillRoundRect(bagX + 2, py + 34, 11, 12, 4, 4);

        // 3. Quần dài màu xám chuẩn đồng phục sinh viên Bách Khoa
        LinearGradient pantsGrad = new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#6B7280")),
                new Stop(0.5, Color.web("#8E959E")),
                new Stop(1.0, Color.web("#646B73")));
        gc.setFill(pantsGrad);
        gc.fillRoundRect(12 - legSwing, py + 51, 9.5, 19, 4, 4);
        gc.fillRoundRect(25 + legSwing, py + 51, 9.5, 19, 4, 4);

        // Giày thể thao trắng đế cao su
        drawSneaker(gc, 10 - legSwing, py + 66.5, facingDir);
        drawSneaker(gc, 23 + legSwing, py + 66.5, facingDir);

        // 4. ÁO KHOÁC GIÓ ĐỒNG PHỤC HUST (ĐỎ ĐÔ ĐẶC TRƯNG + VIỀN PIPING TRẮNG VAI RAGLAN)
        LinearGradient hustRedJacket = new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#991F1C")),
                new Stop(0.45, Color.web("#C2332E")),
                new Stop(1.0, Color.web("#8F1D1A")));
        gc.setFill(hustRedJacket);
        gc.fillRoundRect(7, py + 26, 32, 30, 10, 10);
        gc.setStroke(Color.web("#7A1614"));
        gc.setLineWidth(1.1);
        gc.strokeRoundRect(7, py + 26, 32, 30, 10, 10);

        // Áo thun trắng cổ tròn lấp ló bên trong cổ áo khoác
        double neckX = (facingDir == 1) ? 21 : 17;
        gc.setFill(Color.web("#F8FAFC"));
        gc.fillPolygon(new double[]{neckX, neckX + 8, neckX + 4}, new double[]{py + 26, py + 26, py + 33}, 3);

        // Khóa kéo (Zipper) sẫm màu chạy dọc thân áo
        double zipX = (facingDir == 1) ? 26 : 20;
        gc.setStroke(Color.web("#450A0A"));
        gc.setLineWidth(1.5);
        gc.strokeLine(zipX, py + 27, zipX, py + 55.5);

        // Chữ "HUST" trắng sắc nét trên ngực trái
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 5.6));
        double chestTextX = (facingDir == 1) ? 32.5 : 13.5;
        gc.fillText("HUST", chestTextX, py + 37.5);

        // Đường túi áo chéo hai bên hông
        gc.setStroke(Color.web("#7F1D1D"));
        gc.setLineWidth(1.1);
        if (facingDir == 1) {
            gc.strokeLine(31, py + 43, 34, py + 51);
        } else {
            gc.strokeLine(15, py + 43, 12, py + 51);
        }

        // Dây rút mũ màu đen với đầu bọc kim loại
        gc.setStroke(Color.web("#18181B"));
        gc.setLineWidth(1.5);
        gc.strokeLine(zipX - 3, py + 28, zipX - 4 + cordSway, py + 40);
        gc.strokeLine(zipX + 3, py + 28, zipX + 2 + cordSway, py + 40);

        // Quai balo đen vắt qua vai
        gc.setFill(Color.web("#1F242D"));
        double strapX = (facingDir == 1) ? 14 : 27;
        gc.fillRoundRect(strapX, py + 26, 4.5, 27, 2, 2);

        // 5. KHUÔN MẶT, KÍNH CẬN & KHẨU TRANG
        gc.setFill(Color.web("#FDE68A"));
        gc.fillOval(9, py + 3, 28, 25);

        // Đôi mắt sắc nét
        double eyeX = (facingDir == 1) ? 24.5 : 13.5;
        gc.setFill(Color.web("#0F172A"));
        gc.fillOval(eyeX, py + 12, 4.2, 4.8);
        gc.setFill(Color.WHITE);
        gc.fillOval(eyeX + 1, py + 12.8, 1.6, 1.6);

        // KÍNH CẬN (Gọng thanh mảnh, tròng kính có ánh phản quang)
        double glassX = (facingDir == 1) ? 21 : 10.5;
        gc.setFill(Color.rgb(224, 242, 254, 0.45));
        gc.fillRoundRect(glassX, py + 10, 13, 8.2, 3, 3);
        gc.setStroke(Color.web("#1E293B"));
        gc.setLineWidth(1.5);
        gc.strokeRoundRect(glassX, py + 10, 13, 8.2, 3, 3);
        if (facingDir == 1) {
            gc.strokeLine(14, py + 13, glassX, py + 13.5);
        } else {
            gc.strokeLine(glassX + 13, py + 13.5, 32, py + 13);
        }
        gc.setStroke(Color.rgb(255, 255, 255, 0.90));
        gc.setLineWidth(1.0);
        gc.strokeLine(glassX + 2.8, py + 16.2, glassX + 6.8, py + 11.4);

        // KHẨU TRANG TRẮNG ÔM SÁT CẰM & MŨI
        double maskX = (facingDir == 1) ? 18 : 9.5;
        gc.setFill(Color.web("#F8FAFC"));
        gc.fillRoundRect(maskX, py + 18.2, 18, 10.2, 5, 5);
        gc.setStroke(Color.web("#94A3B8"));
        gc.setLineWidth(1.0);
        gc.strokeRoundRect(maskX, py + 18.2, 18, 10.2, 5, 5);
        gc.strokeLine(maskX + 3, py + 21.8, maskX + 15, py + 21.8);
        gc.strokeLine(maskX + 3, py + 25.0, maskX + 15, py + 25.0);

        // 6. MŨ TRÙM ĐẦU ÁO KHOÁC HUST ĐỎ ĐÔ (Lớp ngoài đỏ + viền lót đỏ sẫm bên trong)
        gc.setFill(Color.web("#B82925"));
        gc.beginPath();
        if (facingDir == 1) {
            gc.moveTo(29, py + 5.5);
            gc.bezierCurveTo(22, py - 4.5, 4, py + 1, 6, py + 22);
            gc.bezierCurveTo(7, py + 28.5, 15, py + 29.5, 19, py + 27.5);
            gc.bezierCurveTo(15, py + 19.5, 16, py + 9, 29, py + 5.5);
        } else {
            gc.moveTo(17, py + 5.5);
            gc.bezierCurveTo(24, py - 4.5, 42, py + 1, 40, py + 22);
            gc.bezierCurveTo(39, py + 28.5, 31, py + 29.5, 27, py + 27.5);
            gc.bezierCurveTo(31, py + 19.5, 30, py + 9, 17, py + 5.5);
        }
        gc.closePath();
        gc.fill();
        gc.setStroke(Color.web("#7A1614"));
        gc.setLineWidth(1.2);
        gc.stroke();

        // Viền lót mũ đỏ sẫm ôm sát khuôn mặt
        gc.setStroke(Color.web("#7F1D1D"));
        gc.setLineWidth(2.2);
        gc.beginPath();
        if (facingDir == 1) {
            gc.moveTo(29, py + 5.5);
            gc.quadraticCurveTo(16, py + 11, 18, py + 26.5);
        } else {
            gc.moveTo(17, py + 5.5);
            gc.quadraticCurveTo(30, py + 11, 28, py + 26.5);
        }
        gc.stroke();

        // 7. CÁNH TAY ÁO KHOÁC ĐỎ + VIỀN PIPING TRẮNG VAI RAGLAN + LOGO TRÒN HUST TRÊN TAY ÁO
        double armX = 18.5 + armSwing;
        gc.setFill(Color.web("#B82925"));
        gc.fillRoundRect(armX, py + 28, 9, 19, 4.5, 4.5);
        gc.setStroke(Color.web("#7A1614"));
        gc.setLineWidth(1.0);
        gc.strokeRoundRect(armX, py + 28, 9, 19, 4.5, 4.5);

        // Đường piping trắng đặc trưng chạy dọc đường may vai raglan
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(1.3);
        gc.beginPath();
        if (facingDir == 1) {
            gc.moveTo(armX + 1, py + 28);
            gc.quadraticCurveTo(armX + 6, py + 31, armX + 8.5, py + 36);
        } else {
            gc.moveTo(armX + 8, py + 28);
            gc.quadraticCurveTo(armX + 3, py + 31, armX + 0.5, py + 36);
        }
        gc.stroke();

        // Huy hiệu tròn trắng HUST trên bắp tay áo
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(1.0);
        gc.strokeOval(armX + 2, py + 36.5, 5, 5);

        // Bo chun cổ tay & bàn tay
        gc.setFill(Color.web("#991B1B"));
        gc.fillRect(armX + 0.5, py + 44.5, 8, 2.5);
        gc.setFill(Color.web("#FDE68A"));
        gc.fillOval(armX + 1.2, py + 46.5, 6.5, 6);

        gc.restore();
    }

    private static void drawSneaker(GraphicsContext gc, double sx, double sy, int facingDir) {
        gc.setFill(Color.web("#F8FAFC"));
        gc.fillRoundRect(sx, sy, 14, 6.5, 3, 3);
        gc.setStroke(Color.web("#CBD5E1"));
        gc.setLineWidth(0.9);
        gc.strokeRoundRect(sx, sy, 14, 6.5, 3, 3);
        gc.setFill(Color.web("#334155"));
        double heelX = (facingDir == 1) ? sx : sx + 9;
        gc.fillRect(heelX, sy + 1, 5, 4);
    }
}