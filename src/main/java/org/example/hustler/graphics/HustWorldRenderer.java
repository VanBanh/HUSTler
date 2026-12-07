package org.example.hustler.graphics;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class HustWorldRenderer {
    private static final int PW = 320;
    private static final int PH = 180;
    private static final double SCALE = 4.0;
    private static final double GROUND_Y = 620.0;
    private static final Map<String, Image> SCENE_CACHE = new HashMap<>();

    public static void renderCantinD3Scene(GraphicsContext gc, double animTime) {
        drawMapBackground(gc, "cantin_d3", false);
    }

    public static void renderGiangDuongD3Scene(GraphicsContext gc, double animTime) {
        drawMapBackground(gc, "giang_duong_d3", false);
    }

    public static void renderParabolGateScene(GraphicsContext gc, double centerX, double groundY,
                                              double width, double height, double animTime, boolean nightMode) {
        drawMapBackground(gc, "cong_parabol", nightMode);
    }

    public static void renderTaQuangBuuScene(GraphicsContext gc, double animTime) {
        drawMapBackground(gc, "thu_vien_tqb", false);
    }

    public static void renderStadiumScene(GraphicsContext gc, double animTime) {
        drawMapBackground(gc, "stadium_hust", false);
    }

    public static void renderGiangDuongB1Scene(GraphicsContext gc, double animTime) {
        drawMapBackground(gc, "giang_duong_b1", false);
    }

    public static void renderToaNhaB1Scene(GraphicsContext gc, double animTime) {
        renderGiangDuongB1Scene(gc, animTime);
    }

    /** Màn 3B: Phòng KTX B9 u ám — Đã bổ sung bàn học đỡ PC, giường tầng có thang & sàn KTX. */
    public static void renderKtxMazeScene(GraphicsContext gc, double animTime) {
        double fullW = PW * SCALE;
        double fullH = PH * SCALE;
        Image img = getMapImage("ktx_me_cung");
        if (img != null) {
            gc.setImageSmoothing(false);
            gc.drawImage(img, 0, 0, fullW, fullH);
            return;
        }

        // Tường phòng KTX & len chân tường
        LinearGradient wall = new LinearGradient(0, 0, 0, GROUND_Y, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#070614")),
                new Stop(0.65, Color.web("#120E29")),
                new Stop(1.0, Color.web("#181333")));
        gc.setFill(wall);
        gc.fillRect(0, 0, fullW, GROUND_Y);
        gc.setFill(Color.web("#090B16"));
        gc.fillRect(0, GROUND_Y - 12, fullW, 12);

        // Sàn gạch KTX tiếp đất đầy đủ
        gc.setFill(Color.web("#111827"));
        gc.fillRect(0, GROUND_Y, fullW, fullH - GROUND_Y);
        gc.setStroke(Color.web("#1E293B"));
        gc.setLineWidth(1.5);
        for (double gx = 40; gx < fullW; gx += 80) {
            gc.strokeLine(gx, GROUND_Y, gx - 24, fullH);
        }

        // Cửa sổ song sắt KTX nhìn ra đêm mưa
        gc.setFill(Color.web("#090F1E"));
        gc.fillRect(95, 110, 230, 250);
        gc.setStroke(Color.web("#475569"));
        gc.setLineWidth(5);
        gc.strokeRect(95, 110, 230, 250);
        gc.setLineWidth(2.5);
        for (double bx = 133; bx < 320; bx += 38) {
            gc.strokeLine(bx, 110, bx, 360);
        }
        gc.strokeLine(95, 235, 325, 235);

        // Giường tầng sắt KTX chạm sàn, có lan can, chăn gối & thang leo
        double bedX = 920;
        double bedW = 280;
        double bedTopY = 230;
        gc.setFill(Color.web("#1E293B"));
        gc.fillRect(bedX, bedTopY, 10, GROUND_Y - bedTopY);
        gc.fillRect(bedX + bedW - 10, bedTopY, 10, GROUND_Y - bedTopY);
        // Tầng trên & tầng dưới
        gc.setFill(Color.web("#334155"));
        gc.fillRect(bedX, 345, bedW, 18);
        gc.fillRect(bedX, 515, bedW, 18);
        gc.setFill(Color.web("#1D4ED8"));
        gc.fillRoundRect(bedX + 16, 325, 175, 20, 6, 6);
        gc.fillRoundRect(bedX + 16, 495, 175, 20, 6, 6);
        gc.setFill(Color.web("#CBD5E1"));
        gc.fillRoundRect(bedX + 205, 327, 56, 18, 6, 6);
        gc.fillRoundRect(bedX + 205, 497, 56, 18, 6, 6);
        // Thang leo giường tầng
        gc.setStroke(Color.web("#64748B"));
        gc.setLineWidth(3.5);
        gc.strokeLine(bedX + 36, 345, bedX + 36, GROUND_Y);
        gc.strokeLine(bedX + 76, 345, bedX + 76, GROUND_Y);
        for (double ry = 385; ry < GROUND_Y; ry += 42) {
            gc.strokeLine(bedX + 36, ry, bedX + 76, ry);
        }

        // Bàn học gỗ chạm sàn đỡ bộ PC ở trung tâm (sửa lỗi màn hình bay lơ lửng)
        double deskX = 480;
        double deskW = 320;
        double deskY = 485;
        gc.setFill(Color.web("#3E1F10"));
        gc.fillRect(deskX + 18, deskY + 12, 12, GROUND_Y - deskY - 12);
        gc.fillRect(deskX + deskW - 30, deskY + 12, 12, GROUND_Y - deskY - 12);
        gc.setFill(Color.web("#78350F"));
        gc.fillRoundRect(deskX, deskY, deskW, 14, 4, 4);

        // Màn hình máy tính đặt trên mặt bàn
        double monX = 530;
        double monY = 322;
        gc.setFill(Color.web("#334155"));
        gc.fillRect(628, monY + 132, 24, deskY - (monY + 132));
        gc.fillRect(595, deskY - 5, 90, 5);

        RadialGradient screenGlow = new RadialGradient(0, 0, 640, 388, 360, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.rgb(139, 92, 246, 0.30 + 0.06 * Math.sin(animTime * 2.5))),
                new Stop(0.55, Color.rgb(59, 130, 246, 0.12)),
                new Stop(1.0, Color.TRANSPARENT));
        gc.setFill(screenGlow);
        gc.fillRect(0, 0, fullW, fullH);

        gc.setFill(Color.web("#1E293B"));
        gc.fillRoundRect(monX, monY, 220, 132, 8, 8);
        gc.setStroke(Color.web("#A855F7"));
        gc.setLineWidth(2.4);
        gc.strokeRoundRect(monX, monY, 220, 132, 8, 8);
        gc.setFill(Color.web("#090D1A"));
        gc.fillRect(monX + 12, monY + 12, 196, 108);

        gc.setTextAlign(TextAlignment.LEFT);
        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 12));
        gc.setFill(Color.web("#F87171"));
        gc.fillText("02:47 AM // KTX B9", monX + 24, monY + 36);
        gc.fillText("ERR: SELF_DOUBT", monX + 24, monY + 58);
        gc.setFill(Color.web("#C084FC"));
        gc.fillText("while (true) {", monX + 24, monY + 80);
        gc.fillText("  rememberFailure();", monX + 24, monY + 100);
    }

    /** Màn 4A: Khuôn viên Tòa nhà C1 nắng chiều — Bổ sung mái ngói dốc, bậc tam cấp & sân lát gạch. */
    public static void renderKhuonVienC1Scene(GraphicsContext gc, double animTime) {
        double fullW = PW * SCALE;
        double fullH = PH * SCALE;
        Image img = getMapImage("khuon_vien_c1");
        if (img != null) {
            gc.setImageSmoothing(false);
            gc.drawImage(img, 0, 0, fullW, fullH);
            return;
        }

        LinearGradient sky = new LinearGradient(0, 0, 0, GROUND_Y, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#1E3A8A")),
                new Stop(0.45, Color.web("#D97706")),
                new Stop(1.0, Color.web("#FDE68A")));
        gc.setFill(sky);
        gc.fillRect(0, 0, fullW, GROUND_Y);

        RadialGradient sun = new RadialGradient(0, 0, 220, 145, 220, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.rgb(255, 251, 235, 0.92)),
                new Stop(0.35, Color.rgb(253, 224, 71, 0.55)),
                new Stop(1.0, Color.TRANSPARENT));
        gc.setFill(sun);
        gc.fillOval(0, -75, 440, 440);

        // Tòa nhà C1 Pháp cổ với mái ngói đỏ dốc & bậc tam cấp chạm mặt sân
        gc.setFill(Color.web("#FEF3C7"));
        gc.fillRect(140, 210, 1000, GROUND_Y - 210);
        gc.setFill(Color.web("#991B1B"));
        gc.fillPolygon(new double[]{110, 1170, 1135, 145}, new double[]{210, 210, 168, 168}, 4);

        for (int i = 0; i < 8; i++) {
            double colX = 185 + i * 124;
            gc.setFill(Color.web("#78350F"));
            gc.fillRoundRect(colX + 26, 265, 68, 115, 14, 14);
            gc.setFill(Color.rgb(254, 240, 138, 0.35 + 0.1 * Math.sin(animTime + i)));
            gc.fillRect(colX + 34, 277, 52, 92);
            gc.setFill(Color.web("#F8FAFC"));
            gc.fillRect(colX, 210, 20, GROUND_Y - 210);
            gc.setFill(Color.web("#CBD5E1"));
            gc.fillRect(colX - 4, GROUND_Y - 14, 28, 14);
        }

        // Bậc tam cấp sảnh chính C1
        gc.setFill(Color.web("#E2E8F0"));
        gc.fillRect(520, GROUND_Y - 18, 240, 18);
        gc.setFill(Color.web("#CBD5E1"));
        gc.fillRect(500, GROUND_Y - 9, 280, 9);

        // Bảng tên tòa nhà
        gc.setFill(Color.web("#7F1D1D"));
        gc.fillRoundRect(460, 218, 360, 34, 6, 6);
        gc.setStroke(Color.web("#FACC15"));
        gc.setLineWidth(1.5);
        gc.strokeRoundRect(460, 218, 360, 34, 6, 6);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        gc.setFill(Color.web("#FEF08A"));
        gc.fillText("KHUÔN VIÊN C1  •  PHÒNG LAB NGHIÊN CỨU", 640, 240);

        // Thân & tán cây cổ thụ hai bên
        gc.setFill(Color.web("#3E2723"));
        gc.fillRect(42, 460, 24, GROUND_Y - 460);
        gc.fillRect(1208, 455, 24, GROUND_Y - 455);
        gc.setFill(Color.web("#14532D"));
        gc.fillOval(-50, 300, 220, 190);
        gc.fillOval(1100, 290, 230, 200);

        // Mặt sân gạch khuôn viên C1 ở dưới (sửa lỗi nền bầu trời lộ bên dưới móng nhà)
        gc.setFill(Color.web("#64748B"));
        gc.fillRect(0, GROUND_Y, fullW, fullH - GROUND_Y);
        gc.setFill(Color.web("#94A3B8"));
        gc.fillRect(0, GROUND_Y, fullW, 8);
        gc.setStroke(Color.web("#475569"));
        gc.setLineWidth(1.5);
        for (double gx = 40; gx < fullW; gx += 80) {
            gc.strokeLine(gx, GROUND_Y + 8, gx - 22, fullH);
        }
    }

    /** Màn 2B: Phòng Máy Tính & Lab — Bổ sung trần đèn, bảng thuật toán, bàn liền mạch & sàn phòng Lab. */
    public static void renderComputerLabScene(GraphicsContext gc, double animTime) {
        double fullW = PW * SCALE;
        double fullH = PH * SCALE;
        Image img = getMapImage("phong_may_lab");
        if (img != null) {
            gc.setImageSmoothing(false);
            gc.drawImage(img, 0, 0, fullW, fullH);
            return;
        }

        LinearGradient bg = new LinearGradient(0, 0, 0, GROUND_Y, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#060D1F")),
                new Stop(0.65, Color.web("#0F1E3A")),
                new Stop(1.0, Color.web("#16284C")));
        gc.setFill(bg);
        gc.fillRect(0, 0, fullW, GROUND_Y);

        // Trần nhà & dãy đèn huỳnh quang xanh lạnh
        gc.setFill(Color.web("#090F1E"));
        gc.fillRect(0, 0, fullW, 38);
        for (int i = 0; i < 4; i++) {
            double lx = 150 + i * 310;
            gc.setFill(Color.web("#38BDF8"));
            gc.fillRect(lx, 44, 140, 5);
        }

        // Bảng trắng thuật toán hai bên tường
        gc.setFill(Color.web("#1E293B"));
        gc.fillRoundRect(75, 118, 310, 145, 8, 8);
        gc.setStroke(Color.web("#475569"));
        gc.setLineWidth(2.0);
        gc.strokeRoundRect(75, 118, 310, 145, 8, 8);
        gc.setTextAlign(TextAlignment.LEFT);
        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 13));
        gc.setFill(Color.web("#7DD3FC"));
        gc.fillText("// LAB CTDL & GIẢI THUẬT", 95, 148);
        gc.fillText("Dijkstra(G, s): O((V+E)logV)", 95, 174);
        gc.fillText("DP[i][j] = min(DP[i-1][k])", 95, 200);
        gc.setFill(Color.web("#F87171"));
        gc.fillText("Memory Limit: 256 MB", 95, 228);

        // Đồng hồ đếm ngược Deadline đỏ treo giữa tường
        int totalSec = Math.max(0, 299 - ((int) animTime % 300));
        String clockText = String.format("00:%02d:%02d", totalSec / 60, totalSec % 60);
        RadialGradient redGlow = new RadialGradient(0, 0, 640, 175, 280, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.rgb(239, 68, 68, 0.28 + 0.08 * Math.sin(animTime * 4.0))),
                new Stop(1.0, Color.TRANSPARENT));
        gc.setFill(redGlow);
        gc.fillOval(360, -105, 560, 560);

        gc.setFill(Color.web("#090D16"));
        gc.fillRoundRect(460, 118, 360, 108, 12, 12);
        gc.setStroke(Color.web("#EF4444"));
        gc.setLineWidth(3.0);
        gc.strokeRoundRect(460, 118, 360, 108, 12, 12);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 13));
        gc.setFill(Color.web("#FCA5A5"));
        gc.fillText("⚠ PORTAL NỘP ĐỒ ÁN ĐÓNG SAU ⚠", 640, 144);
        gc.setFont(Font.font("Consolas", FontWeight.EXTRA_BOLD, 46));
        gc.setFill(Color.web("#EF4444"));
        gc.fillText(clockText, 640, 202);

        // Tủ Server rack bên phải
        gc.setFill(Color.web("#0F172A"));
        gc.fillRoundRect(920, 115, 260, 165, 8, 8);
        gc.setStroke(Color.web("#334155"));
        gc.strokeRoundRect(920, 115, 260, 165, 8, 8);
        for (int s = 0; s < 5; s++) {
            double sy = 130 + s * 28;
            gc.setFill(Color.web("#1E293B"));
            gc.fillRect(936, sy, 228, 18);
            gc.setFill((s % 2 == 0) ? Color.web("#22C55E") : Color.web("#38BDF8"));
            gc.fillOval(946, sy + 6, 6, 6);
        }

        // Dãy bàn máy tính chạm sàn (y = 535..620)
        double deskTopY = 535;
        gc.setFill(Color.web("#1E293B"));
        gc.fillRect(45, deskTopY, fullW - 90, 14);
        for (int i = 0; i < 6; i++) {
            double mx = 80 + i * 192;
            double my = 435;
            // Chân bàn chạm mặt sàn GROUND_Y
            gc.setFill(Color.web("#0F172A"));
            gc.fillRect(mx + 56, deskTopY + 14, 14, GROUND_Y - (deskTopY + 14));
            // Màn hình
            gc.setFill(Color.web("#1E293B"));
            gc.fillRoundRect(mx, my, 128, 82, 6, 6);
            gc.setStroke(Color.web("#38BDF8"));
            gc.setLineWidth(1.8);
            gc.strokeRoundRect(mx, my, 128, 82, 6, 6);
            gc.setFill(Color.web("#0C1933"));
            gc.fillRect(mx + 8, my + 8, 112, 64);
            gc.setFill(i % 2 == 0 ? Color.rgb(56, 189, 248, 0.55) : Color.rgb(248, 113, 113, 0.55));
            for (int line = 0; line < 4; line++) {
                gc.fillRect(mx + 16, my + 18 + line * 12, 48 + ((i + line) % 3) * 18, 5);
            }
            gc.setFill(Color.web("#334155"));
            gc.fillRect(mx + 56, my + 82, 16, 18);
        }

        // Sàn phòng Lab
        gc.setFill(Color.web("#0B1324"));
        gc.fillRect(0, GROUND_Y, fullW, fullH - GROUND_Y);
        gc.setStroke(Color.web("#1E293B"));
        gc.setLineWidth(1.5);
        for (double gx = 40; gx < fullW; gx += 80) {
            gc.strokeLine(gx, GROUND_Y, gx - 24, fullH);
        }
    }

    /** Màn 4B: Phòng Nghiên Cứu & Khu Triển Lãm Công Nghệ — Bổ sung sàn phản chiếu, chân bục & kiến trúc kính. */
    public static void renderResearchHallScene(GraphicsContext gc, double animTime) {
        double fullW = PW * SCALE;
        double fullH = PH * SCALE;
        Image img = getMapImage("phong_nghien_cuu");
        if (img != null) {
            gc.setImageSmoothing(false);
            gc.drawImage(img, 0, 0, fullW, fullH);
            return;
        }

        LinearGradient bg = new LinearGradient(0, 0, 0, GROUND_Y, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#0C2438")),
                new Stop(0.55, Color.web("#134E4A")),
                new Stop(1.0, Color.web("#115E59")));
        gc.setFill(bg);
        gc.fillRect(0, 0, fullW, GROUND_Y);

        for (int i = 0; i < 4; i++) {
            double wx = 110 + i * 280;
            LinearGradient glass = new LinearGradient(0, 90, 0, 420, false, CycleMethod.NO_CYCLE,
                    new Stop(0.0, Color.rgb(253, 224, 71, 0.25)),
                    new Stop(1.0, Color.rgb(45, 212, 191, 0.10)));
            gc.setFill(glass);
            gc.fillRect(wx, 85, 210, 320);
            gc.setStroke(Color.web("#2DD4BF"));
            gc.setLineWidth(2.0);
            gc.strokeRect(wx, 85, 210, 320);
        }

        gc.setFill(Color.rgb(15, 23, 42, 0.90));
        gc.fillRoundRect(390, 108, 500, 46, 10, 10);
        gc.setStroke(Color.web("#FACC15"));
        gc.setLineWidth(2.0);
        gc.strokeRoundRect(390, 108, 500, 46, 10, 10);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 16));
        gc.setFill(Color.web("#FEF08A"));
        gc.fillText("✦ KHU TRIỂN LÃM CÔNG NGHỆ & LAB NGHIÊN CỨU ✦", 640, 137);

        // 3 bục mô hình hologram đặt vững trên mặt sàn GROUND_Y
        for (int i = 0; i < 3; i++) {
            double px = 240 + i * 400;
            double pulse = 1.0 + 0.08 * Math.sin(animTime * 3.0 + i);
            gc.setFill(Color.web("#1E293B"));
            gc.fillRoundRect(px - 48, GROUND_Y - 105, 96, 105, 8, 8);
            gc.setStroke(Color.web("#2DD4BF"));
            gc.setLineWidth(1.5);
            gc.strokeRoundRect(px - 48, GROUND_Y - 105, 96, 105, 8, 8);

            RadialGradient holo = new RadialGradient(0, 0, px, GROUND_Y - 165, 65 * pulse, false, CycleMethod.NO_CYCLE,
                    new Stop(0.0, Color.rgb(45, 212, 191, 0.55)),
                    new Stop(1.0, Color.TRANSPARENT));
            gc.setFill(holo);
            gc.fillOval(px - 65 * pulse, GROUND_Y - 165 - 65 * pulse, 130 * pulse, 130 * pulse);
            gc.setStroke(Color.web("#5EEAD4"));
            gc.setLineWidth(2.0);
            gc.strokeOval(px - 24, GROUND_Y - 188, 48, 48);
        }

        // Sàn đá triển lãm
        gc.setFill(Color.web("#0F172A"));
        gc.fillRect(0, GROUND_Y, fullW, fullH - GROUND_Y);
        gc.setFill(Color.web("#2DD4BF"));
        gc.fillRect(0, GROUND_Y, fullW, 3);
    }

    /** Màn 5B: Hành Lang Lễ Tốt Nghiệp — Bổ sung sàn thảm đỏ, cột vòm & Cánh Cửa Tốt Nghiệp thực sự. */
    public static void renderGraduationCorridorScene(GraphicsContext gc, double animTime) {
        double fullW = PW * SCALE;
        double fullH = PH * SCALE;
        Image img = getMapImage("hanh_lang_tot_nghiep");
        if (img != null) {
            gc.setImageSmoothing(false);
            gc.drawImage(img, 0, 0, fullW, fullH);
            return;
        }

        LinearGradient bg = new LinearGradient(0, 0, 1.0, 0.9, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#451A03")),
                new Stop(0.45, Color.web("#B45309")),
                new Stop(0.85, Color.web("#FDE68A")),
                new Stop(1.0, Color.web("#FFFBEB")));
        gc.setFill(bg);
        gc.fillRect(0, 0, fullW, GROUND_Y);

        for (int i = 0; i < 4; i++) {
            double ax = 90 + i * 225;
            gc.setFill(Color.rgb(255, 251, 235, 0.34));
            gc.fillRoundRect(ax, 120, 135, 360, 68, 68);
            gc.setStroke(Color.web("#FDE68A"));
            gc.setLineWidth(2.5);
            gc.strokeRoundRect(ax, 120, 135, 360, 68, 68);
            gc.setFill(Color.web("#B91C1C"));
            gc.fillPolygon(
                    new double[]{ax + 45, ax + 90, ax + 90, ax + 67.5, ax + 45},
                    new double[]{90, 90, 180, 162, 180},
                    5
            );
            gc.setFill(Color.web("#FACC15"));
            gc.fillOval(ax + 60, 118, 15, 15);
        }

        gc.setFill(Color.web("#991B1B"));
        gc.fillRoundRect(310, 32, 660, 44, 10, 10);
        gc.setStroke(Color.web("#FACC15"));
        gc.setLineWidth(2.2);
        gc.strokeRoundRect(310, 32, 660, 44, 10, 10);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 17));
        gc.setFill(Color.web("#FEF08A"));
        gc.fillText("🎓 HÀNH LANG LỄ TỐT NGHIỆP • ĐẠI HỌC BÁCH KHOA HÀ NỘI 🎓", 640, 60);

        // Cánh Cửa Tốt Nghiệp kiến trúc ở cuối hành lang bên phải
        double doorX = 1020;
        double doorW = 150;
        double doorH = 260;
        double doorY = GROUND_Y - doorH;
        double pulse = 1.0 + 0.06 * Math.sin(animTime * 2.5);
        RadialGradient archGlow = new RadialGradient(0, 0, doorX + doorW * 0.5, doorY + doorH * 0.5, 210 * pulse, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.rgb(255, 251, 235, 0.95)),
                new Stop(0.55, Color.rgb(250, 204, 21, 0.45)),
                new Stop(1.0, Color.TRANSPARENT));
        gc.setFill(archGlow);
        gc.fillOval(doorX + doorW * 0.5 - 210 * pulse, doorY + doorH * 0.5 - 210 * pulse, 420 * pulse, 420 * pulse);

        gc.setFill(Color.web("#FFFBEB"));
        gc.fillRoundRect(doorX, doorY, doorW, doorH, 75, 75);
        gc.setStroke(Color.web("#FACC15"));
        gc.setLineWidth(4.0);
        gc.strokeRoundRect(doorX, doorY, doorW, doorH, 75, 75);

        // Sàn hành lang lát đá & thảm đỏ tốt nghiệp
        gc.setFill(Color.web("#CBD5E1"));
        gc.fillRect(0, GROUND_Y, fullW, fullH - GROUND_Y);
        gc.setFill(Color.web("#B91C1C"));
        gc.fillRect(0, GROUND_Y + 14, fullW, 56);
        gc.setFill(Color.web("#FACC15"));
        gc.fillRect(0, GROUND_Y + 14, fullW, 4);
        gc.fillRect(0, GROUND_Y + 66, fullW, 4);
    }

    private static void drawMapBackground(GraphicsContext gc, String mapKey, boolean nightMode) {
        double fullW = PW * SCALE;
        double fullH = PH * SCALE;
        gc.clearRect(0, 0, fullW, fullH);
        gc.setFill(nightMode ? Color.web("#0F172A") : Color.web("#60A5FA"));
        gc.fillRect(0, 0, fullW, fullH);
        Image img = getMapImage(mapKey);
        if (img != null) {
            gc.setImageSmoothing(false);
            gc.drawImage(img, 0, 0, fullW, fullH);
            if (nightMode) {
                gc.setFill(Color.rgb(15, 23, 42, 0.35));
                gc.fillRect(0, 0, fullW, fullH);
            }
            return;
        }
        gc.setFill(Color.web("#93C5FD"));
        gc.fillRect(0, 260, fullW, 360);
        gc.setTextAlign(TextAlignment.RIGHT);
        gc.setFill(Color.rgb(15, 23, 42, 0.85));
        gc.fillRoundRect(730, 24, 526, 46, 10, 10);
        gc.setFill(Color.web("#FACC15"));
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        gc.fillText("Chưa tìm thấy ảnh: src/main/resources/images/maps/" + mapKey + ".png", 1240, 52);
    }

    private static Image getMapImage(String mapKey) {
        if (SCENE_CACHE.containsKey(mapKey)) {
            return SCENE_CACHE.get(mapKey);
        }
        String[] extensions = {".png", ".webp", ".jpg", ".jpeg"};
        for (String ext : extensions) {
            try (InputStream is = HustWorldRenderer.class.getResourceAsStream("/images/maps/" + mapKey + ext)) {
                if (is != null) {
                    byte[] bytes = is.readAllBytes();
                    Image img = decodeImageBytes(bytes);
                    if (img != null && !img.isError() && img.getWidth() > 0 && img.getHeight() > 0) {
                        SCENE_CACHE.put(mapKey, img);
                        return img;
                    }
                }
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    private static Image decodeImageBytes(byte[] bytes) {
        Image fxImg = new Image(new ByteArrayInputStream(bytes));
        if (!fxImg.isError() && fxImg.getWidth() > 0 && fxImg.getHeight() > 0) {
            return fxImg;
        }
        try {
            BufferedImage bi = ImageIO.read(new ByteArrayInputStream(bytes));
            if (bi != null) {
                int w = bi.getWidth();
                int h = bi.getHeight();
                WritableImage writable = new WritableImage(w, h);
                PixelWriter pw = writable.getPixelWriter();
                int[] argbPixels = new int[w * h];
                bi.getRGB(0, 0, w, h, argbPixels, 0, w);
                pw.setPixels(0, 0, w, h, PixelFormat.getIntArgbInstance(), argbPixels, 0, w);
                return writable;
            }
        } catch (Exception ignored) {
        }
        return null;
    }
}