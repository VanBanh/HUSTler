package org.example.hustler.ui;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

public class HustWorldRenderer {

    // =========================================================================
    // 1. CỔNG PARABOL ĐẠI HỌC BÁCH KHOA HÀ NỘI
    // =========================================================================
    public static void renderParabolGateScene(GraphicsContext gc, double gateCenterX, double groundY,
                                              double spanHalf, double archHeight, double animTime, boolean isMenu) {
        LinearGradient sky = new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#93C5FD")),
                new Stop(0.45, Color.web("#E0F2FE")),
                new Stop(1.0, Color.web("#FEF3C7")));
        gc.setFill(sky);
        gc.fillRect(0, 0, 1280, 720);

        // Vầng nắng ấm áp phía sau đỉnh vòm Parabol
        RadialGradient sunGlow = new RadialGradient(0, 0, gateCenterX + 45, 215, 310, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.rgb(254, 249, 195, 0.95)),
                new Stop(0.45, Color.rgb(253, 224, 71, 0.38)),
                new Stop(1.0, Color.rgb(253, 224, 71, 0.0)));
        gc.setFill(sunGlow);
        gc.fillOval(gateCenterX - 265, -95, 620, 620);

        // Tòa nhà giảng đường phía sau cổng
        double bldX = gateCenterX - 250;
        double bldW = 500;
        double bldTop = 265;
        gc.setFill(Color.web("#E7E5E4"));
        gc.fillRect(bldX, bldTop, bldW, groundY - bldTop);
        gc.setFill(Color.web("#D6D3D1"));
        gc.fillRect(bldX - 10, bldTop, bldW + 20, 14);

        // Ô kính thông tầng màu xanh ngọc ở giữa tòa nhà
        gc.setFill(Color.web("#34D399"));
        gc.fillRoundRect(gateCenterX - 42, bldTop + 34, 84, 68, 42, 42);
        gc.setStroke(Color.web("#065F46"));
        gc.setLineWidth(1.5);
        gc.strokeRoundRect(gateCenterX - 42, bldTop + 34, 84, 68, 42, 42);
        gc.strokeLine(gateCenterX, bldTop + 34, gateCenterX, bldTop + 102);
        gc.strokeLine(gateCenterX - 42, bldTop + 68, gateCenterX + 42, bldTop + 68);

        // Các hàng cửa sổ ngang có phản quang kính
        for (int r = 0; r < 5; r++) {
            double wy = bldTop + 36 + r * 52;
            for (int c = 0; c < 8; c++) {
                double wx = bldX + 24 + c * 58;
                if (r < 2 && Math.abs(wx - gateCenterX) < 55) continue;
                gc.setFill(Color.web("#44403C"));
                gc.fillRect(wx, wy, 34, 22);
                gc.setFill(Color.rgb(255, 255, 255, 0.14));
                gc.fillPolygon(new double[]{wx, wx + 16, wx + 6, wx}, new double[]{wy, wy, wy + 22, wy + 22}, 4);
            }
        }

        // Mái che cổng phụ & Cổng xếp sắt hai bên vòm Parabol
        double canopyY = groundY - 125;
        gc.setFill(Color.web("#D6D3D1"));
        gc.fillRect(140, canopyY, 1000, 14);
        gc.setFill(Color.web("#A8A29E"));
        gc.fillRect(140, canopyY + 14, 1000, 5);

        drawAccordionIronGate(gc, 200, gateCenterX - spanHalf - 16, canopyY + 19, groundY);
        drawAccordionIronGate(gc, gateCenterX + spanHalf + 16, 1080, canopyY + 19, groundY);
        drawAccordionIronGate(gc, gateCenterX - spanHalf + 18, gateCenterX - 25, canopyY + 38, groundY);
        drawAccordionIronGate(gc, gateCenterX + 25, gateCenterX + spanHalf - 18, canopyY + 38, groundY);

        // Kiến trúc Cổng Parabol bê tông xám trắng
        gc.setStroke(Color.rgb(41, 37, 36, 0.28));
        gc.setLineWidth(30);
        strokeSmoothParabola(gc, gateCenterX + 8, groundY, spanHalf, archHeight);

        LinearGradient concreteArch = new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#D6D3D1")),
                new Stop(0.5, Color.web("#F5F5F4")),
                new Stop(1.0, Color.web("#C7C2BA")));
        gc.setStroke(concreteArch);
        gc.setLineWidth(26);
        strokeSmoothParabola(gc, gateCenterX, groundY, spanHalf, archHeight);

        gc.setStroke(Color.web("#A8A29E"));
        gc.setLineWidth(2.2);
        strokeSmoothParabola(gc, gateCenterX, groundY, spanHalf - 6, archHeight - 6);
        gc.setStroke(Color.web("#FAFAF9"));
        gc.setLineWidth(2.0);
        strokeSmoothParabola(gc, gateCenterX, groundY, spanHalf + 12, archHeight + 12);

        gc.setFill(Color.web("#57534E"));
        gc.fillRoundRect(gateCenterX - spanHalf - 16, groundY - 34, 32, 34, 4, 4);
        gc.fillRoundRect(gateCenterX + spanHalf - 16, groundY - 34, 32, 34, 4, 4);

        // Vòm cây phượng vĩ chi tiết
        drawFlamboyantCanopy(gc, animTime);

        // Các tia nắng vàng xuyên qua kẽ lá xuống mặt sân
        gc.save();
        gc.setFill(Color.rgb(254, 240, 138, 0.14));
        gc.fillPolygon(
                new double[]{gateCenterX + 60, gateCenterX + 190, gateCenterX + 520, gateCenterX + 260},
                new double[]{160, 160, groundY, groundY},
                4
        );
        gc.fillPolygon(
                new double[]{gateCenterX - 40, gateCenterX + 50, gateCenterX + 140, gateCenterX - 180},
                new double[]{190, 190, groundY, groundY},
                4
        );
        gc.restore();

        if (!isMenu) {
            drawGuardHouseLeft(gc, groundY);
        }
    }

    // =========================================================================
    // 2. THƯ VIỆN TẠ QUANG BỬU & TƯỢNG CHỮ "HUST - ONE LOVE. ONE FUTURE."
    // =========================================================================
    public static void renderTaQuangBuuScene(GraphicsContext gc, double animTime) {
        LinearGradient sky = new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#93C5FD")),
                new Stop(0.55, Color.web("#DBEAFE")),
                new Stop(1.0, Color.web("#F8FAFC")));
        gc.setFill(sky);
        gc.fillRect(0, 0, 1280, 720);

        drawSoftCloud(gc, 140 + Math.sin(animTime * 0.2) * 12, 85, 0.95);
        drawSoftCloud(gc, 1060 + Math.cos(animTime * 0.18) * 14, 95, 1.0);

        double libX = 275;
        double libW = 730;
        double libTop = 18;

        // Khối tháp chính & hai cánh giật cấp
        gc.setFill(Color.web("#E5E9F0"));
        gc.fillRect(libX, libTop, libW, 560);
        gc.setStroke(Color.web("#CBD5E1"));
        gc.setLineWidth(2);
        gc.strokeRect(libX, libTop, libW, 560);

        gc.setFill(Color.web("#D8DEE9"));
        gc.fillRect(libX - 65, libTop + 55, 65, 505);
        gc.fillRect(libX + libW, libTop + 55, 65, 505);

        // Các tầng cửa sổ kính chữ nhật có hiệu ứng phản chiếu bầu trời
        for (int row = 0; row < 4; row++) {
            double wy = libTop + 26 + row * 48;
            for (int col = 0; col < 7; col++) {
                double wx = libX + 46 + col * 94;
                gc.setFill(Color.web("#334155"));
                gc.fillRect(wx, wy, 68, 28);
                gc.setFill(Color.rgb(186, 230, 253, 0.22));
                gc.fillPolygon(new double[]{wx, wx + 28, wx + 12, wx}, new double[]{wy, wy, wy + 28, wy + 28}, 4);
                gc.setStroke(Color.web("#94A3B8"));
                gc.setLineWidth(1.2);
                gc.strokeRect(wx, wy, 68, 28);
                gc.strokeLine(wx + 23, wy, wx + 23, wy + 28);
                gc.strokeLine(wx + 46, wy, wx + 46, wy + 28);
            }
        }

        // Dải viền kiến trúc màu xanh dương & Chữ vàng "THƯ VIỆN TẠ QUANG BỬU"
        double louverTop = 224;
        gc.setFill(Color.web("#1D4ED8"));
        gc.fillRect(libX - 10, louverTop - 14, 330, 12);
        gc.fillRect(libX + libW - 320, louverTop - 14, 330, 12);

        gc.setTextAlign(TextAlignment.LEFT);
        gc.setFill(Color.web("#B45309"));
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11.5));
        gc.fillText("THƯ VIỆN", libX + libW - 255, louverTop - 33);
        gc.setFill(Color.web("#D97706"));
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        gc.fillText("TẠ QUANG BỬU", libX + libW - 254, louverTop - 14);
        gc.setFill(Color.web("#F59E0B"));
        gc.fillText("TẠ QUANG BỬU", libX + libW - 255, louverTop - 15);

        // Hệ lam chắn nắng ngang
        for (int i = 0; i < 7; i++) {
            double ly = louverTop + i * 21;
            gc.setFill(Color.web("#CBD5E1"));
            gc.fillRect(libX - 18, ly, 325, 11);
            gc.setFill(Color.web("#64748B"));
            gc.fillRect(libX - 14, ly + 11, 321, 5);

            gc.setFill(Color.web("#CBD5E1"));
            gc.fillRect(libX + libW - 307, ly, 325, 11);
            gc.setFill(Color.web("#64748B"));
            gc.fillRect(libX + libW - 307, ly + 11, 321, 5);
        }

        // Đồng hồ tròn biểu tượng
        double clockX = 640;
        double clockY = louverTop + 74;
        double clockR = 46;
        gc.setFill(Color.web("#1E3A8A"));
        gc.fillOval(clockX - clockR - 5, clockY - clockR - 5, (clockR + 5) * 2, (clockR + 5) * 2);
        gc.setFill(Color.web("#F8FAFC"));
        gc.fillOval(clockX - clockR, clockY - clockR, clockR * 2, clockR * 2);
        gc.setStroke(Color.web("#0F172A"));
        gc.setLineWidth(2);
        gc.strokeOval(clockX - clockR, clockY - clockR, clockR * 2, clockR * 2);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Color.web("#0F172A"));
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        gc.fillText("12", clockX, clockY - 31);
        gc.fillText("6", clockX, clockY + 40);
        gc.fillText("9", clockX - 34, clockY + 4);
        gc.fillText("3", clockX + 34, clockY + 4);

        gc.setStroke(Color.web("#0F172A"));
        gc.setLineWidth(3.2);
        gc.strokeLine(clockX, clockY, clockX - 8, clockY - 22);
        gc.setLineWidth(2.2);
        gc.strokeLine(clockX, clockY, clockX + 20, clockY + 18);
        gc.setFill(Color.web("#B91C1C"));
        gc.fillOval(clockX - 4, clockY - 4, 8, 8);

        // Sảnh tầng 1 với 4 cột trụ tròn có đường rãnh dọc & cửa kính phản quang
        double porticoTop = 382;
        gc.setFill(Color.web("#F1F5F9"));
        gc.fillRect(libX - 24, porticoTop, libW + 48, 16);
        gc.setFill(Color.web("#1E293B"));
        gc.fillRect(libX + 20, porticoTop + 16, libW - 40, 162);

        gc.setFill(Color.web("#0F172A"));
        gc.fillRect(505, 445, 270, 115);
        gc.setStroke(Color.web("#94A3B8"));
        gc.setLineWidth(2);
        for (int g = 0; g < 4; g++) {
            double gx = 512 + g * 65;
            gc.strokeRect(gx, 452, 62, 106);
            gc.setFill(Color.rgb(148, 163, 184, 0.14));
            gc.fillPolygon(new double[]{gx + 4, gx + 26, gx + 14, gx + 4},
                    new double[]{456, 456, 554, 554}, 4);
        }

        double[] colX = {libX + 35, libX + 200, libX + libW - 226, libX + libW - 61};
        for (double cx : colX) {
            LinearGradient pillarGrad = new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                    new Stop(0.0, Color.web("#64748B")),
                    new Stop(0.4, Color.web("#E2E8F0")),
                    new Stop(1.0, Color.web("#475569")));
            gc.setFill(pillarGrad);
            gc.fillRect(cx, porticoTop + 16, 26, 144);
            gc.setStroke(Color.rgb(71, 85, 105, 0.45));
            gc.setLineWidth(1);
            gc.strokeLine(cx + 8, porticoTop + 26, cx + 8, porticoTop + 150);
            gc.strokeLine(cx + 18, porticoTop + 26, cx + 18, porticoTop + 150);

            gc.setFill(Color.web("#F1F5F9"));
            gc.fillRoundRect(cx - 4, porticoTop + 16, 34, 10, 4, 4);
            gc.fillRoundRect(cx - 4, porticoTop + 150, 34, 10, 4, 4);
        }

        // Bậc tam cấp đá granite trải rộng trước sảnh
        for (int s = 0; s < 6; s++) {
            double sy = 558 + s * 7;
            gc.setFill(s % 2 == 0 ? Color.web("#334155") : Color.web("#475569"));
            gc.fillRect(140 - s * 12, sy, 1000 + s * 24, 7);
        }

        // Cây bách tán nhiều tầng chi tiết bên trái & cây cọ cảnh / bách tán chi tiết bên phải (bám sát ảnh thực tế)
        drawDetailedAraucariaTree(gc, 96, 578, 1.32, animTime);
        drawDetailedRoyalPalmTree(gc, 1184, 578, 1.28, animTime);
        drawOrnamentalHedge(gc, 145, 578, 85);
        drawOrnamentalHedge(gc, 1055, 578, 85);

        // Biểu tượng chữ "HUST" 3D đỏ rực trên bệ đen "ONE LOVE. ONE FUTURE."
        drawHustMonument(gc, 640, 620);
    }

    // =========================================================================
    // 3. SÂN VẬN ĐỘNG BÁCH KHOA
    // =========================================================================
    public static void renderStadiumScene(GraphicsContext gc, double animTime) {
        LinearGradient sky = new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#CBD5E1")),
                new Stop(0.55, Color.web("#E2E8F0")),
                new Stop(1.0, Color.web("#F8FAFC")));
        gc.setFill(sky);
        gc.fillRect(0, 0, 1280, 720);

        // Rặng cổ thụ xà cừ / cây đa trường Bách Khoa tán rậm chi tiết bao quanh khán đài
        for (int i = 0; i < 12; i++) {
            double tx = i * 112 + 30;
            if (tx > 460 && tx < 780) continue; // Chừa khoảng thoáng cho tòa nhà mái ngói đỏ
            drawDetailedBanyanTree(gc, tx, 368, 1.12 + (i % 3) * 0.14, animTime, i);
        }
        // Hai cây cổ thụ lớn làm nền hai bên tòa nhà chính
        drawDetailedBanyanTree(gc, 435, 368, 1.38, animTime, 21);
        drawDetailedBanyanTree(gc, 825, 368, 1.34, animTime, 22);

        // Tòa nhà giảng đường/hành chính cổ kính tường vàng kem mái ngói đỏ chi tiết
        double bldX = 485;
        double bldY = 232;
        gc.setFill(Color.web("#FDE68A"));
        gc.fillRect(bldX, bldY, 275, 133);
        gc.setStroke(Color.web("#D97706"));
        gc.setLineWidth(1.5);
        gc.strokeRect(bldX, bldY, 275, 133);

        // Mái ngói đỏ có đường gân ngói & ống thông gió mái
        gc.setFill(Color.web("#B91C1C"));
        gc.fillPolygon(
                new double[]{bldX - 18, bldX + 293, bldX + 265, bldX + 10},
                new double[]{bldY, bldY, bldY - 36, bldY - 36},
                4
        );
        gc.setStroke(Color.web("#7F1D1D"));
        gc.setLineWidth(1.2);
        for (int t = 1; t <= 4; t++) {
            double ry = bldY - t * 7;
            gc.strokeLine(bldX - 14 + t * 5, ry, bldX + 289 - t * 5, ry);
        }
        // Ống thông gió trên mái
        gc.setFill(Color.web("#FEF3C7"));
        gc.fillRect(bldX + 65, bldY - 46, 22, 12);
        gc.fillRect(bldX + 188, bldY - 46, 22, 12);
        gc.setFill(Color.web("#991B1B"));
        gc.fillPolygon(new double[]{bldX + 61, bldX + 91, bldX + 76}, new double[]{bldY - 46, bldY - 46, bldY - 54}, 3);
        gc.fillPolygon(new double[]{bldX + 184, bldX + 214, bldX + 199}, new double[]{bldY - 46, bldY - 46, bldY - 54}, 3);

        // Cửa sổ chia ô kính & chớp gỗ
        for (int r = 0; r < 2; r++) {
            for (int c = 0; c < 6; c++) {
                double wx = bldX + 22 + c * 42;
                double wy = bldY + 18 + r * 46;
                gc.setFill(Color.web("#1E3A8A"));
                gc.fillRect(wx, wy, 22, 28);
                gc.setStroke(Color.web("#F8FAFC"));
                gc.setLineWidth(1.1);
                gc.strokeRect(wx, wy, 22, 28);
                gc.strokeLine(wx + 11, wy, wx + 11, wy + 28);
                gc.strokeLine(wx, wy + 14, wx + 22, wy + 14);
            }
        }

        // Cột đèn cao áp giàn thép vươn cao vút
        double poleX = 675;
        gc.setFill(Color.web("#94A3B8"));
        gc.fillRect(poleX - 3, 55, 6, 305);
        gc.setFill(Color.web("#334155"));
        gc.fillRoundRect(poleX - 36, 46, 72, 18, 4, 4);
        gc.setFill(Color.web("#FEF9C3"));
        for (int l = 0; l < 6; l++) {
            gc.fillOval(poleX - 31 + l * 10.5, 50, 7.5, 5);
            gc.fillOval(poleX - 31 + l * 10.5, 57, 7.5, 5);
        }

        // Khán đài bậc thang kẻ sọc vàng - trắng
        double standTop = 345;
        double standBottom = 445;
        gc.setFill(Color.web("#FEF08A"));
        gc.fillRect(0, standTop, 1280, standBottom - standTop);

        for (int step = 0; step < 8; step++) {
            double sy = standTop + step * 11;
            gc.setFill(step % 2 == 0 ? Color.web("#EAB308") : Color.web("#F8FAFC"));
            gc.fillRect(0, sy, 1280, 7);
            gc.setFill(Color.web("#94A3B8"));
            gc.fillRect(0, sy + 7, 1280, 4);
        }

        gc.setFill(Color.web("#D6D3D1"));
        gc.fillRect(0, 433, 1280, 26);
        gc.setStroke(Color.web("#2563EB"));
        gc.setLineWidth(2.2);
        for (double stairX : new double[]{210, 420, 860, 1080}) {
            gc.strokeLine(stairX, standTop, stairX - 24, 433);
            gc.strokeLine(stairX + 26, standTop, stairX + 2, 433);
        }

        // Mặt sân cỏ nhân tạo xanh mướt với các dải cỏ cắt đan xen & vạch kẻ trắng
        LinearGradient turfGrad = new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#15803D")),
                new Stop(1.0, Color.web("#22C55E")));
        gc.setFill(turfGrad);
        gc.fillRect(0, 459, 1280, 161);

        // Các dải cỏ sáng tối đan xen tự nhiên
        gc.setFill(Color.rgb(255, 255, 255, 0.05));
        for (int stripe = 0; stripe < 12; stripe += 2) {
            gc.fillRect(stripe * 110, 459, 110, 161);
        }

        gc.setStroke(Color.rgb(255, 255, 255, 0.88));
        gc.setLineWidth(2.2);
        gc.strokeLine(0, 474, 1280, 474);
        gc.strokeLine(640, 474, 590, 620);
        gc.strokeOval(510, 505, 220, 62);

        // Hàng cờ đỏ tung bay uốn lượn mềm mại dọc sân vận động
        for (int f = 0; f < 18; f++) {
            double fx = 45 + f * 72;
            double fy = 472;
            gc.setStroke(Color.web("#F8FAFC"));
            gc.setLineWidth(1.6);
            gc.strokeLine(fx, fy, fx, fy - 36);
            gc.setFill(Color.web("#FBBF24"));
            gc.fillOval(fx - 1.8, fy - 38, 3.6, 3.6);

            double wave1 = Math.sin(animTime * 5.2 + f * 0.7) * 3.5;
            double wave2 = Math.cos(animTime * 5.2 + f * 0.7) * 4.5;
            gc.setFill(Color.web("#DC2626"));
            gc.beginPath();
            gc.moveTo(fx, fy - 35);
            gc.quadraticCurveTo(fx + 9, fy - 37 + wave1, fx + 18, fy - 32 + wave2);
            gc.lineTo(fx + 16, fy - 20 + wave2);
            gc.quadraticCurveTo(fx + 8, fy - 24 + wave1, fx, fy - 21);
            gc.closePath();
            gc.fill();
        }
    }

    // =========================================================================
    // 4. CĂN TIN D3 - NHÀ ĂN SINH VIÊN BÁCH KHOA CHI TIẾT
    // =========================================================================
    public static void renderCantinD3Scene(GraphicsContext gc, double animTime) {
        LinearGradient wall = new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#FDE68A")),
                new Stop(0.6, Color.web("#FEF3C7")),
                new Stop(1.0, Color.web("#F59E0B")));
        gc.setFill(wall);
        gc.fillRect(0, 0, 1280, 720);

        // Ốp gạch men chân tường màu nâu ấm
        gc.setFill(Color.web("#92400E"));
        gc.fillRect(0, 520, 1280, 100);
        gc.setFill(Color.web("#78350F"));
        gc.fillRect(0, 514, 1280, 8);

        // Trần gỗ & đèn thả trần ấm áp
        gc.setFill(Color.web("#78350F"));
        gc.fillRect(0, 0, 1280, 38);

        for (int x = 160; x < 1280; x += 320) {
            gc.setFill(Color.rgb(217, 119, 6, 0.24));
            gc.fillRect(x, 38, 42, 582);

            // Quạt trần & đèn thả ấm
            double fanX = x + 160;
            gc.setStroke(Color.web("#451A03"));
            gc.setLineWidth(3);
            gc.strokeLine(fanX, 38, fanX, 95);
            double bladeW = 48 * Math.cos(animTime * 7.0 + x);
            gc.setFill(Color.web("#1E293B"));
            gc.fillOval(fanX - Math.abs(bladeW), 92, Math.abs(bladeW) * 2, 8);

            // Chụp đèn thả ấm áp
            double lampX = x + 21;
            gc.setStroke(Color.web("#1E293B"));
            gc.setLineWidth(2);
            gc.strokeLine(lampX, 38, lampX, 88);
            gc.setFill(Color.web("#B91C1C"));
            gc.fillPolygon(new double[]{lampX - 18, lampX + 18, lampX + 10, lampX - 10},
                    new double[]{104, 104, 88, 88}, 4);
            gc.setFill(Color.web("#FEF08A"));
            gc.fillOval(lampX - 7, 100, 14, 8);
        }

        // Hai khung cửa sổ vòm nhìn ra hàng cây xanh mướt của khuôn viên Bách Khoa
        double[] winX = {185, 875};
        for (double wx : winX) {
            gc.setFill(Color.web("#BAE6FD"));
            gc.fillRoundRect(wx, 135, 220, 195, 28, 28);
            drawDetailedBanyanTree(gc, wx + 65, 330, 0.62, animTime, 3);
            drawDetailedBanyanTree(gc, wx + 158, 330, 0.70, animTime, 7);
            gc.setStroke(Color.web("#78350F"));
            gc.setLineWidth(6);
            gc.strokeRoundRect(wx, 135, 220, 195, 28, 28);
            gc.strokeLine(wx + 110, 135, wx + 110, 330);
            gc.strokeLine(wx, 238, wx + 220, 238);
        }

        // Quầy phục vụ Căn tin D3 với tủ kính giữ nhiệt & khay thức ăn nóng hổi
        gc.setFill(Color.web("#FFFBEB"));
        gc.fillRoundRect(455, 344, 340, 276, 16, 16);
        gc.setStroke(Color.web("#B45309"));
        gc.setLineWidth(3);
        gc.strokeRoundRect(455, 344, 340, 276, 16, 16);

        gc.setFill(Color.web("#B82925"));
        gc.fillRoundRect(472, 360, 306, 44, 10, 10);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Color.web("#FDE68A"));
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        gc.fillText("CĂN TIN D3 • CƠM SINH VIÊN", 625, 387);

        // Tủ kính trưng bày khay thức ăn & khói nóng bay lên
        gc.setFill(Color.web("#E0F2FE"));
        gc.fillRoundRect(478, 514, 294, 52, 8, 8);
        gc.setStroke(Color.web("#0284C7"));
        gc.setLineWidth(2);
        gc.strokeRoundRect(478, 514, 294, 52, 8, 8);

        Color[] dishColors = {Color.web("#EA580C"), Color.web("#16A34A"), Color.web("#EAB308"), Color.web("#DC2626")};
        for (int d = 0; d < 4; d++) {
            double dx = 494 + d * 68;
            gc.setFill(Color.web("#94A3B8"));
            gc.fillRoundRect(dx, 544, 54, 14, 4, 4);
            gc.setFill(dishColors[d]);
            gc.fillOval(dx + 6, 538, 42, 12);

            // Làn khói nóng nhẹ bay lên
            double steamY = 532 - ((animTime * 16 + d * 7) % 18);
            double steamAlpha = 0.45 * (1.0 - ((animTime * 16 + d * 7) % 18) / 18.0);
            gc.setStroke(Color.rgb(255, 255, 255, Math.max(0, steamAlpha)));
            gc.setLineWidth(1.5);
            gc.strokeLine(dx + 22, steamY, dx + 26, steamY - 7);
        }

        // Chậu cây cảnh lá xum xuê hai bên quầy căn tin
        drawIndoorPottedPlant(gc, 412, 620, 1.0, animTime);
        drawIndoorPottedPlant(gc, 838, 620, 1.0, animTime);

        drawCantinTable(gc, 235, 565);
        drawCantinTable(gc, 965, 565);
    }

    // =========================================================================
    // HỆ THỐNG VẼ CÂY CỐI CHI TIẾT CHO TẤT CẢ CÁC BẢN ĐỒ
    // =========================================================================

    /**
     * 1. Cây Phượng Vĩ lá kép lông chim tỉa chi tiết tại Cổng Parabol
     */
    private static void drawFlamboyantCanopy(GraphicsContext gc, double animTime) {
        double sway = Math.sin(animTime * 1.4) * 3.5;

        LinearGradient leftBark = new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#1C1917")),
                new Stop(0.65, Color.web("#292524")),
                new Stop(1.0, Color.web("#44403C")));
        gc.setFill(leftBark);
        gc.beginPath();
        gc.moveTo(0, 620);
        gc.lineTo(0, 0);
        gc.lineTo(82, 0);
        gc.quadraticCurveTo(54, 190, 56, 410);
        gc.quadraticCurveTo(60, 560, 86, 620);
        gc.closePath();
        gc.fill();

        LinearGradient rightBark = new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#44403C")),
                new Stop(0.35, Color.web("#292524")),
                new Stop(1.0, Color.web("#1C1917")));
        gc.setFill(rightBark);
        gc.beginPath();
        gc.moveTo(1280, 620);
        gc.lineTo(1280, 0);
        gc.lineTo(1198, 0);
        gc.quadraticCurveTo(1226, 190, 1224, 410);
        gc.quadraticCurveTo(1220, 560, 1194, 620);
        gc.closePath();
        gc.fill();

        drawCurvedBranch(gc, 45, 220, 210, 135, 360 + sway, 105, 13, 3);
        drawCurvedBranch(gc, 55, 115, 290, 55, 530 + sway, 42, 16, 3);
        drawCurvedBranch(gc, 250, 75, 390, 95, 510 + sway, 130, 8, 2);
        drawCurvedBranch(gc, 48, 315, 145, 275, 240 + sway, 265, 9, 2);

        drawCurvedBranch(gc, 1235, 220, 1070, 135, 920 - sway, 105, 13, 3);
        drawCurvedBranch(gc, 1225, 115, 990, 55, 750 - sway, 42, 16, 3);
        drawCurvedBranch(gc, 1030, 75, 890, 95, 770 - sway, 130, 8, 2);
        drawCurvedBranch(gc, 1232, 315, 1135, 275, 1040 - sway, 265, 9, 2);

        double[][] backClusters = {
                {85, 45, 1.25}, {210, 35, 1.30}, {350, 28, 1.20}, {495, 22, 1.15},
                {785, 22, 1.15}, {930, 28, 1.20}, {1070, 35, 1.30}, {1195, 45, 1.25},
                {95, 155, 1.15}, {225, 130, 1.10}, {365, 115, 1.00},
                {915, 115, 1.00}, {1055, 130, 1.10}, {1185, 155, 1.15},
                {110, 265, 0.95}, {1170, 265, 0.95}
        };
        for (double[] cluster : backClusters) {
            double dir = (cluster[0] < 640) ? 1 : -1;
            drawPinnateFoliageSpray(gc, cluster[0] + sway * 0.6, cluster[1], cluster[2], dir,
                    Color.web("#064E3B"), Color.web("#14532D"));
        }

        double[][] midClusters = {
                {130, 70, 1.18}, {275, 58, 1.22}, {430, 48, 1.12}, {565, 36, 0.95},
                {715, 36, 0.95}, {850, 48, 1.12}, {1005, 58, 1.22}, {1150, 70, 1.18},
                {145, 185, 1.08}, {290, 155, 1.02}, {445, 138, 0.90},
                {835, 138, 0.90}, {990, 155, 1.02}, {1135, 185, 1.08},
                {155, 290, 0.88}, {1125, 290, 0.88}
        };
        for (double[] cluster : midClusters) {
            double dir = (cluster[0] < 640) ? 1 : -1;
            drawPinnateFoliageSpray(gc, cluster[0] + sway, cluster[1], cluster[2], dir,
                    Color.web("#15803D"), Color.web("#16A34A"));
        }

        double[][] sunlitFronds = {
                {330, 118, 1.05, 1}, {475, 112, 1.15, 1}, {555, 82, 0.95, 1},
                {240, 195, 1.00, 1}, {380, 165, 0.95, 1}, {185, 295, 0.90, 1},
                {950, 118, 1.05, -1}, {805, 112, 1.15, -1}, {725, 82, 0.95, -1},
                {1040, 195, 1.00, -1}, {900, 165, 0.95, -1}, {1095, 295, 0.90, -1}
        };
        for (double[] frond : sunlitFronds) {
            drawDelicateFernLeafSprig(gc, frond[0] + sway * 1.25, frond[1], frond[2], frond[3],
                    Color.web("#4D7C0F"), Color.web("#84CC16"), Color.web("#BEF264"));
        }

        for (int p = 0; p < 14; p++) {
            double px = 220 + (p * 63) + Math.sin(animTime * 1.6 + p) * 14;
            double py = 120 + (p % 5) * 34 + Math.cos(animTime * 2.1 + p) * 8;
            double alpha = 0.35 + 0.35 * Math.sin(animTime * 3.0 + p * 1.3);
            gc.setFill(Color.rgb(254, 249, 195, alpha));
            gc.fillOval(px, py, 3.5, 3.5);
        }
    }

    /**
     * 2. Cây Bách Tán nhiều tầng nhánh rủ chi tiết tại Thư viện Tạ Quang Bửu (thay khối tam giác thô)
     */
    private static void drawDetailedAraucariaTree(GraphicsContext gc, double cx, double groundY,
                                                  double scale, double animTime) {
        double sway = Math.sin(animTime * 1.3) * 2.2;

        // Thân cây thẳng đứng có vân vỏ gỗ & rễ bạnh gốc
        LinearGradient trunkGrad = new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#292524")),
                new Stop(0.5, Color.web("#57534E")),
                new Stop(1.0, Color.web("#1C1917")));
        gc.setFill(trunkGrad);
        gc.beginPath();
        gc.moveTo(cx - 12 * scale, groundY);
        gc.quadraticCurveTo(cx - 6 * scale, groundY - 40 * scale, cx - 3 * scale, groundY - 315 * scale);
        gc.lineTo(cx + 3 * scale, groundY - 315 * scale);
        gc.quadraticCurveTo(cx + 6 * scale, groundY - 40 * scale, cx + 12 * scale, groundY);
        gc.closePath();
        gc.fill();

        // 11 tầng cành bách tán vươn ngang, hơi võng xuống và hếch lên ở đầu ngọn với hàng trăm lá kim
        int tiers = 11;
        for (int t = 0; t < tiers; t++) {
            double progress = (double) t / (tiers - 1);
            double tierY = groundY - (52 + t * 25.5) * scale;
            double span = (76 * (1.0 - progress * 0.78) + 12) * scale;
            double tierSway = sway * (0.3 + progress * 0.9);

            // Cành gỗ nâng đỡ tầng lá
            drawCurvedBranch(gc, cx, tierY + 4 * scale, cx - span * 0.5, tierY + 9 * scale,
                    cx - span + tierSway, tierY - 2 * scale, 4.5 * scale, 1.5 * scale);
            drawCurvedBranch(gc, cx, tierY + 4 * scale, cx + span * 0.5, tierY + 9 * scale,
                    cx + span + tierSway, tierY - 2 * scale, 4.5 * scale, 1.5 * scale);

            // Các nhành lá kim rủ tự nhiên hai bên và ở giữa
            drawPineNeedleBough(gc, cx, tierY + 2 * scale, span, -1, tierSway, scale);
            drawPineNeedleBough(gc, cx, tierY + 2 * scale, span, 1, tierSway, scale);
            drawPineNeedleBough(gc, cx + tierSway * 0.5, tierY + 5 * scale, span * 0.45, -1, tierSway, scale * 0.85);
            drawPineNeedleBough(gc, cx + tierSway * 0.5, tierY + 5 * scale, span * 0.45, 1, tierSway, scale * 0.85);
        }

        // Ngọn cây bách tán vươn thẳng thanh thoát
        double topY = groundY - 325 * scale;
        drawDelicateFernLeafSprig(gc, cx + sway, topY + 26 * scale, 0.42 * scale, -0.35,
                Color.web("#14532D"), Color.web("#16A34A"), Color.web("#4ADE80"));
        drawDelicateFernLeafSprig(gc, cx + sway, topY + 26 * scale, 0.42 * scale, 0.35,
                Color.web("#14532D"), Color.web("#16A34A"), Color.web("#4ADE80"));
    }

    private static void drawPineNeedleBough(GraphicsContext gc, double startX, double startY,
                                            double span, double dir, double sway, double scale) {
        double endX = startX + dir * span + sway;
        double endY = startY - 3 * scale;
        double ctrlX = startX + dir * (span * 0.52);
        double ctrlY = startY + 10 * scale;

        int tufts = Math.max(5, (int) (span / (7.5 * scale)));
        for (int i = 0; i <= tufts; i++) {
            double t = (double) i / tufts;
            double inv = 1.0 - t;
            double bx = inv * inv * startX + 2 * inv * t * ctrlX + t * t * endX;
            double by = inv * inv * startY + 2 * inv * t * ctrlY + t * t * endY;

            double needleH = (12.0 + Math.sin(t * Math.PI) * 5.0) * scale;
            double needleW = 4.2 * scale;

            // Lớp bóng tối bên dưới
            gc.setFill(Color.web("#064E3B"));
            gc.fillPolygon(
                    new double[]{bx - needleW, bx + needleW, bx + dir * 2 * scale},
                    new double[]{by - 3 * scale, by - 3 * scale, by + needleH * 0.75},
                    3
            );
            // Lớp lá kim xanh lục tươi phía trên
            gc.setFill(t > 0.72 ? Color.web("#22C55E") : Color.web("#15803D"));
            gc.fillPolygon(
                    new double[]{bx - needleW * 0.85, bx + needleW * 0.85, bx + dir * 3 * scale},
                    new double[]{by - 6 * scale, by - 6 * scale, by + needleH * 0.55},
                    3
            );
        }
    }

    /**
     * 3. Cây Cọ Cảnh / Cau Vua tán lá xòe từng tàu lá kép bên phải Thư viện Tạ Quang Bửu
     */
    private static void drawDetailedRoyalPalmTree(GraphicsContext gc, double cx, double groundY,
                                                  double scale, double animTime) {
        double sway = Math.sin(animTime * 1.5 + 1.0) * 3.0;
        double crownY = groundY - 265 * scale;

        // Thân cây có các đốt vòng ngang đặc trưng
        LinearGradient stemGrad = new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#44403C")),
                new Stop(0.45, Color.web("#78716C")),
                new Stop(1.0, Color.web("#292524")));
        gc.setFill(stemGrad);
        gc.beginPath();
        gc.moveTo(cx - 11 * scale, groundY);
        gc.quadraticCurveTo(cx - 6 * scale, groundY - 130 * scale, cx - 5 * scale + sway * 0.4, crownY + 28 * scale);
        gc.lineTo(cx + 5 * scale + sway * 0.4, crownY + 28 * scale);
        gc.quadraticCurveTo(cx + 6 * scale, groundY - 130 * scale, cx + 11 * scale, groundY);
        gc.closePath();
        gc.fill();

        // Cổ hũ xanh mướt phía trên thân
        gc.setFill(Color.web("#15803D"));
        gc.fillRoundRect(cx - 6.5 * scale + sway * 0.5, crownY - 4 * scale, 13 * scale, 36 * scale, 6, 6);

        // 10 tàu lá cọ xòe tròn đều với từng lá chét nhỏ tỉa sắc nét
        double[][] fronds = {
                {-1.0, 12, 1.05}, {-0.88, -14, 1.00}, {-0.62, -36, 0.92}, {-0.28, -48, 0.85},
                {0.28, -48, 0.85}, {0.62, -36, 0.92}, {0.88, -14, 1.00}, {1.0, 12, 1.05},
                {-0.75, 28, 0.95}, {0.75, 28, 0.95}
        };
        for (int i = 0; i < fronds.length; i++) {
            double dir = fronds[i][0];
            double yOffset = fronds[i][1] * scale;
            double fScale = fronds[i][2] * scale;
            Color dark = (i % 2 == 0) ? Color.web("#14532D") : Color.web("#166534");
            Color mid = (i % 2 == 0) ? Color.web("#16A34A") : Color.web("#22C55E");
            drawDelicateFernLeafSprig(gc, cx + sway * 0.6, crownY + yOffset * 0.25, fScale, dir,
                    dark, mid, Color.web("#86EFAC"));
        }
    }

    /**
     * 4. Cổ thụ Xà Cừ / Cây Đa cổ kính nhiều lớp tán lá chi tiết quanh Sân vận động & Căn tin D3
     */
    private static void drawDetailedBanyanTree(GraphicsContext gc, double baseX, double groundY,
                                               double scale, double animTime, int seed) {
        double sway = Math.sin(animTime * 1.2 + seed * 0.8) * 2.5;

        // Thân cây xù xì có rễ bạnh vững chãi
        LinearGradient bark = new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#292524")),
                new Stop(0.45, Color.web("#57534E")),
                new Stop(1.0, Color.web("#1C1917")));
        gc.setFill(bark);
        gc.beginPath();
        gc.moveTo(baseX - 15 * scale, groundY);
        gc.quadraticCurveTo(baseX - 7 * scale, groundY - 38 * scale, baseX - 7 * scale, groundY - 82 * scale);
        gc.lineTo(baseX + 7 * scale, groundY - 82 * scale);
        gc.quadraticCurveTo(baseX + 7 * scale, groundY - 38 * scale, baseX + 15 * scale, groundY);
        gc.closePath();
        gc.fill();

        // Hệ thống cành lớn phân nhánh vươn rộng
        drawCurvedBranch(gc, baseX, groundY - 72 * scale, baseX - 24 * scale, groundY - 96 * scale,
                baseX - 46 * scale + sway, groundY - 116 * scale, 8 * scale, 2.5 * scale);
        drawCurvedBranch(gc, baseX, groundY - 74 * scale, baseX + 24 * scale, groundY - 96 * scale,
                baseX + 46 * scale + sway, groundY - 116 * scale, 8 * scale, 2.5 * scale);
        drawCurvedBranch(gc, baseX, groundY - 78 * scale, baseX - 4 * scale, groundY - 108 * scale,
                baseX + 4 * scale + sway, groundY - 134 * scale, 6.5 * scale, 2 * scale);

        // Các sợi rễ phụ buông nhẹ đặc trưng của cây đa / si trường Bách Khoa
        gc.setStroke(Color.web("#78350F"));
        gc.setLineWidth(1.1);
        gc.strokeLine(baseX - 28 * scale + sway, groundY - 102 * scale, baseX - 30 * scale + sway * 1.2, groundY - 64 * scale);
        gc.strokeLine(baseX + 32 * scale + sway, groundY - 104 * scale, baseX + 34 * scale + sway * 1.2, groundY - 68 * scale);

        // 3 lớp tán lá kết cấu tự nhiên (không dùng hình bầu dục phẳng đơn điệu)
        double[][] canopyNodes = {
                {-38, -112, 0.72, -1}, {38, -112, 0.72, 1}, {0, -134, 0.78, 1},
                {-22, -124, 0.68, -1}, {22, -124, 0.68, 1}
        };
        for (double[] node : canopyNodes) {
            drawPinnateFoliageSpray(gc,
                    baseX + node[0] * scale + sway,
                    groundY + node[1] * scale,
                    node[2] * scale,
                    node[3],
                    Color.web("#064E3B"),
                    Color.web("#15803D"));
        }
        // Chùm lá non đón nắng trên đỉnh tán
        drawDelicateFernLeafSprig(gc, baseX - 10 * scale + sway, groundY - 144 * scale, 0.56 * scale, -0.85,
                Color.web("#15803D"), Color.web("#22C55E"), Color.web("#86EFAC"));
        drawDelicateFernLeafSprig(gc, baseX + 10 * scale + sway, groundY - 144 * scale, 0.56 * scale, 0.85,
                Color.web("#15803D"), Color.web("#22C55E"), Color.web("#86EFAC"));
    }

    private static void drawOrnamentalHedge(GraphicsContext gc, double startX, double groundY, double width) {
        int bushes = (int) (width / 22);
        for (int i = 0; i <= bushes; i++) {
            double bx = startX + i * 22;
            gc.setFill(Color.web("#064E3B"));
            gc.fillOval(bx - 14, groundY - 22, 28, 22);
            gc.setFill(Color.web("#15803D"));
            gc.fillOval(bx - 12, groundY - 26, 24, 20);
            gc.setFill(Color.web("#4ADE80"));
            gc.fillOval(bx - 7, groundY - 27, 14, 10);
        }
    }

    private static void drawIndoorPottedPlant(GraphicsContext gc, double cx, double groundY, double scale, double animTime) {
        double sway = Math.sin(animTime * 1.8) * 1.5;
        // Chậu gốm sứ trắng sang trọng
        gc.setFill(Color.web("#F8FAFC"));
        gc.fillPolygon(
                new double[]{cx - 18 * scale, cx + 18 * scale, cx + 13 * scale, cx - 13 * scale},
                new double[]{groundY - 34 * scale, groundY - 34 * scale, groundY, groundY},
                4
        );
        gc.setStroke(Color.web("#CBD5E1"));
        gc.setLineWidth(1.5);
        gc.strokePolygon(
                new double[]{cx - 18 * scale, cx + 18 * scale, cx + 13 * scale, cx - 13 * scale},
                new double[]{groundY - 34 * scale, groundY - 34 * scale, groundY, groundY},
                4
        );
        gc.setFill(Color.web("#B45309"));
        gc.fillRect(cx - 19 * scale, groundY - 38 * scale, 38 * scale, 5 * scale);

        // Các nhánh lá trầu bà / cọ cảnh vươn mềm từ chậu
        double stemTop = groundY - 36 * scale;
        drawDelicateFernLeafSprig(gc, cx, stemTop, 0.48 * scale, -0.75 + sway * 0.02,
                Color.web("#14532D"), Color.web("#16A34A"), Color.web("#86EFAC"));
        drawDelicateFernLeafSprig(gc, cx, stemTop, 0.52 * scale, -0.25 + sway * 0.02,
                Color.web("#14532D"), Color.web("#22C55E"), Color.web("#BBF7D0"));
        drawDelicateFernLeafSprig(gc, cx, stemTop, 0.52 * scale, 0.30 + sway * 0.02,
                Color.web("#14532D"), Color.web("#22C55E"), Color.web("#BBF7D0"));
        drawDelicateFernLeafSprig(gc, cx, stemTop, 0.48 * scale, 0.78 + sway * 0.02,
                Color.web("#14532D"), Color.web("#16A34A"), Color.web("#86EFAC"));
    }

    private static void drawCurvedBranch(GraphicsContext gc, double x1, double y1,
                                         double cx, double cy, double x2, double y2,
                                         double startThick, double endThick) {
        gc.setFill(Color.web("#292524"));
        gc.beginPath();
        gc.moveTo(x1, y1 - startThick * 0.5);
        gc.quadraticCurveTo(cx, cy - (startThick + endThick) * 0.25, x2, y2 - endThick * 0.5);
        gc.lineTo(x2, y2 + endThick * 0.5);
        gc.quadraticCurveTo(cx, cy + (startThick + endThick) * 0.25, x1, y1 + startThick * 0.5);
        gc.closePath();
        gc.fill();

        gc.setStroke(Color.web("#57534E"));
        gc.setLineWidth(1.2);
        gc.beginPath();
        gc.moveTo(x1, y1 - startThick * 0.45);
        gc.quadraticCurveTo(cx, cy - (startThick + endThick) * 0.23, x2, y2 - endThick * 0.45);
        gc.stroke();
    }

    private static void drawPinnateFoliageSpray(GraphicsContext gc, double cx, double cy, double scale,
                                                double dir, Color darkLeaf, Color lightLeaf) {
        double[][] subPuffs = {
                {-34, -10, 38, 22}, {-12, -22, 44, 24}, {18, -16, 42, 22},
                {-26, 8, 40, 20}, {4, 6, 46, 22}, {30, 4, 36, 19}
        };
        for (double[] puff : subPuffs) {
            gc.setFill(darkLeaf);
            gc.fillOval(cx + puff[0] * scale, cy + puff[1] * scale, puff[2] * scale, puff[3] * scale);
        }

        drawDelicateFernLeafSprig(gc, cx - 20 * scale, cy - 4 * scale, scale * 0.85, dir, darkLeaf, lightLeaf, lightLeaf);
        drawDelicateFernLeafSprig(gc, cx + 8 * scale, cy + 6 * scale, scale * 0.80, dir, darkLeaf, lightLeaf, lightLeaf);
    }

    private static void drawDelicateFernLeafSprig(GraphicsContext gc, double startX, double startY,
                                                  double scale, double dir,
                                                  Color stemColor, Color leafletColor, Color tipHighlight) {
        double len = 92 * scale;
        double drop = 24 * scale;
        double endX = startX + dir * len;
        double endY = startY + drop;
        double ctrlX = startX + dir * (len * 0.52);
        double ctrlY = startY - 8 * scale;

        gc.setStroke(stemColor);
        gc.setLineWidth(1.4 * scale);
        gc.beginPath();
        gc.moveTo(startX, startY);
        gc.quadraticCurveTo(ctrlX, ctrlY, endX, endY);
        gc.stroke();

        int pairs = 11;
        for (int i = 1; i <= pairs; i++) {
            double t = (double) i / (pairs + 1);
            double inv = 1.0 - t;
            double sx = inv * inv * startX + 2 * inv * t * ctrlX + t * t * endX;
            double sy = inv * inv * startY + 2 * inv * t * ctrlY + t * t * endY;

            double taper = Math.sin(t * Math.PI);
            double leafLen = (11.0 + 7.0 * taper) * scale;
            double leafWid = (3.6 + 1.4 * taper) * scale;

            gc.setFill(i > pairs - 3 ? tipHighlight : leafletColor);

            gc.save();
            gc.translate(sx, sy);
            gc.rotate(dir * (-28 + t * 14));
            gc.fillOval(-leafWid * 0.5, -leafLen, leafWid, leafLen);
            gc.restore();

            gc.save();
            gc.translate(sx, sy);
            gc.rotate(dir * (148 - t * 12));
            gc.fillOval(-leafWid * 0.5, -leafLen, leafWid, leafLen);
            gc.restore();
        }
    }

    // =========================================================================
    // CÁC HÀM VẼ KIẾN TRÚC & NỘI THẤT CHI TIẾT PHỤ TRỢ
    // =========================================================================
    private static void strokeSmoothParabola(GraphicsContext gc, double cx, double baseY, double spanHalf, double height) {
        gc.beginPath();
        boolean first = true;
        for (double t = -1.0; t <= 1.001; t += 0.02) {
            double x = cx + t * spanHalf;
            double y = baseY - (1.0 - t * t) * height;
            if (first) {
                gc.moveTo(x, y);
                first = false;
            } else {
                gc.lineTo(x, y);
            }
        }
        gc.stroke();
    }

    private static void drawAccordionIronGate(GraphicsContext gc, double startX, double endX, double topY, double bottomY) {
        if (endX <= startX) return;
        gc.setStroke(Color.web("#334155"));
        gc.setLineWidth(2.0);
        gc.strokeLine(startX, topY, endX, topY);
        gc.strokeLine(startX, bottomY - 4, endX, bottomY - 4);
        double step = 18;
        for (double x = startX; x < endX - 6; x += step) {
            gc.strokeLine(x, topY, x, bottomY);
            gc.strokeLine(x, topY + 8, x + step, bottomY - 8);
            gc.strokeLine(x + step, topY + 8, x, bottomY - 8);
        }
    }

    private static void drawGuardHouseLeft(GraphicsContext gc, double groundY) {
        gc.setFill(Color.web("#E7E5E4"));
        gc.fillRect(0, groundY - 195, 165, 195);
        gc.setFill(Color.web("#D6D3D1"));
        gc.fillRect(0, groundY - 212, 185, 18);
        gc.setFill(Color.web("#475569"));
        gc.fillRect(45, groundY - 145, 76, 65);
        gc.setStroke(Color.web("#F8FAFC"));
        gc.setLineWidth(3);
        gc.strokeRect(45, groundY - 145, 76, 65);
        gc.strokeLine(83, groundY - 145, 83, groundY - 80);
    }

    private static void drawHustMonument(GraphicsContext gc, double cx, double groundY) {
        double baseW = 390;
        double topW = 355;
        double pedH = 34;
        double pedTopY = groundY - pedH;

        gc.setFill(Color.web("#111827"));
        gc.fillPolygon(
                new double[]{cx - topW / 2, cx + topW / 2, cx + baseW / 2, cx - baseW / 2},
                new double[]{pedTopY, pedTopY, groundY, groundY},
                4
        );
        gc.setStroke(Color.web("#374151"));
        gc.setLineWidth(1.5);
        gc.strokePolygon(
                new double[]{cx - topW / 2, cx + topW / 2, cx + baseW / 2, cx - baseW / 2},
                new double[]{pedTopY, pedTopY, groundY, groundY},
                4
        );

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13.5));
        gc.fillText("ONE LOVE. ONE FUTURE.", cx, groundY - 11);

        Font blockFont = Font.font("Segoe UI", FontWeight.BOLD, 88);
        gc.setFont(blockFont);
        gc.setFill(Color.web("#7F1D1D"));
        gc.fillText("HUST", cx + 6, pedTopY - 4);
        gc.setFill(Color.web("#DC2626"));
        gc.fillText("HUST", cx, pedTopY - 6);
    }

    private static void drawSoftCloud(GraphicsContext gc, double x, double y, double scale) {
        gc.setFill(Color.rgb(255, 255, 255, 0.88));
        gc.fillOval(x, y, 115 * scale, 38 * scale);
        gc.fillOval(x + 26 * scale, y - 16 * scale, 78 * scale, 44 * scale);
        gc.fillOval(x + 68 * scale, y - 4 * scale, 72 * scale, 36 * scale);
    }

    private static void drawCantinTable(GraphicsContext gc, double x, double y) {
        // Chân bàn sắt sơn tĩnh điện
        gc.setFill(Color.web("#475569"));
        gc.fillRect(x + 42, y + 10, 12, 45);
        gc.fillRoundRect(x + 26, y + 51, 44, 5, 2, 2);

        // Mặt bàn composite trắng viền gỗ
        gc.setFill(Color.web("#F8FAFC"));
        gc.fillRoundRect(x, y, 96, 10, 5, 5);
        gc.setStroke(Color.web("#CBD5E1"));
        gc.setLineWidth(1.2);
        gc.strokeRoundRect(x, y, 96, 10, 5, 5);

        // Khay cơm & cốc trà đá sinh viên trên bàn
        gc.setFill(Color.web("#94A3B8"));
        gc.fillRoundRect(x + 18, y - 4, 26, 4, 2, 2);
        gc.setFill(Color.web("#38BDF8"));
        gc.fillRect(x + 64, y - 9, 8, 9);

        // Hai ghế đẩu đỏ Bách Khoa
        gc.setFill(Color.web("#B82925"));
        gc.fillRoundRect(x - 24, y + 26, 20, 29, 5, 5);
        gc.fillRoundRect(x + 100, y + 26, 20, 29, 5, 5);
    }
}