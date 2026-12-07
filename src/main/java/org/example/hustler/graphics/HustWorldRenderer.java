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

    /** Màn 3B: Phòng KTX u ám — Mê cung code (tự dùng ảnh map nếu có, hoặc vẽ nền khí chất KTX Bách Khoa). */
    public static void renderKtxMazeScene(GraphicsContext gc, double animTime) {
        double fullW = PW * SCALE;
        double fullH = PH * SCALE;
        Image img = getMapImage("ktx_me_cung");
        if (img != null) {
            gc.setImageSmoothing(false);
            gc.drawImage(img, 0, 0, fullW, fullH);
            return;
        }

        LinearGradient wall = new LinearGradient(0, 0, 0, fullH, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#070614")),
                new Stop(0.60, Color.web("#120E29")),
                new Stop(1.0, Color.web("#090B16")));
        gc.setFill(wall);
        gc.fillRect(0, 0, fullW, fullH);

        // Cửa sổ đêm mưa phía trái
        gc.setFill(Color.web("#0F172A"));
        gc.fillRect(110, 95, 220, 260);
        gc.setStroke(Color.web("#334155"));
        gc.setLineWidth(6);
        gc.strokeRect(110, 95, 220, 260);
        gc.strokeLine(220, 95, 220, 355);
        gc.strokeLine(110, 225, 330, 225);

        // Giường tầng KTX đổ bóng phía phải
        gc.setFill(Color.web("#111827"));
        gc.fillRect(920, 180, 260, 440);
        gc.setStroke(Color.web("#1E293B"));
        gc.setLineWidth(5);
        gc.strokeRect(920, 180, 260, 440);
        gc.fillRect(930, 290, 240, 26);
        gc.fillRect(930, 460, 240, 26);

        // Bàn máy tính phát ánh sáng xanh-tím lạnh ở trung tâm
        RadialGradient screenGlow = new RadialGradient(0, 0, 640, 340, 380, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.rgb(139, 92, 246, 0.28 + 0.06 * Math.sin(animTime * 2.5))),
                new Stop(0.55, Color.rgb(59, 130, 246, 0.12)),
                new Stop(1.0, Color.TRANSPARENT));
        gc.setFill(screenGlow);
        gc.fillRect(0, 0, fullW, fullH);

        gc.setFill(Color.web("#1E293B"));
        gc.fillRoundRect(530, 240, 220, 132, 8, 8);
        gc.setStroke(Color.web("#A855F7"));
        gc.setLineWidth(2.4);
        gc.strokeRoundRect(530, 240, 220, 132, 8, 8);
        gc.setFill(Color.web("#090D1A"));
        gc.fillRect(542, 252, 196, 108);

        gc.setTextAlign(TextAlignment.LEFT);
        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 12));
        gc.setFill(Color.web("#F87171"));
        gc.fillText("02:47 AM // KTX B9", 554, 276);
        gc.fillText("ERR: SELF_DOUBT", 554, 298);
        gc.setFill(Color.web("#C084FC"));
        gc.fillText("while (true) {", 554, 320);
        gc.fillText("  rememberFailure();", 554, 340);
    }

    /** Màn 4: Khuôn viên C1 & Phòng Lab nắng chiều ấm áp (dùng ảnh map nếu có, hoặc vẽ nền sân C1). */
    public static void renderKhuonVienC1Scene(GraphicsContext gc, double animTime) {
        double fullW = PW * SCALE;
        double fullH = PH * SCALE;
        Image img = getMapImage("khuon_vien_c1");
        if (img != null) {
            gc.setImageSmoothing(false);
            gc.drawImage(img, 0, 0, fullW, fullH);
            return;
        }

        // Bầu trời nắng chiều vàng cam ấm áp (chuyển tông hồi sinh)
        LinearGradient sky = new LinearGradient(0, 0, 0, 440, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#1E3A8A")),
                new Stop(0.45, Color.web("#D97706")),
                new Stop(1.0, Color.web("#FDE68A")));
        gc.setFill(sky);
        gc.fillRect(0, 0, fullW, fullH);

        // Mặt trời chiều rực ấm
        RadialGradient sun = new RadialGradient(0, 0, 240, 155, 220, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.rgb(255, 251, 235, 0.92)),
                new Stop(0.35, Color.rgb(253, 224, 71, 0.55)),
                new Stop(1.0, Color.TRANSPARENT));
        gc.setFill(sun);
        gc.fillOval(20, -65, 440, 440);

        // Mặt tiền tòa nhà C1 cổ điển (tường vàng kem + cột trụ trắng + biển HUST C1)
        gc.setFill(Color.web("#FEF3C7"));
        gc.fillRect(140, 210, 1000, 410);
        gc.setFill(Color.web("#991B1B"));
        gc.fillRect(120, 192, 1040, 28);

        // Hàng cột hành lang C1 & cửa sổ vòm
        for (int i = 0; i < 8; i++) {
            double colX = 185 + i * 124;
            gc.setFill(Color.web("#78350F"));
            gc.fillRoundRect(colX + 26, 260, 68, 110, 12, 12);
            gc.setFill(Color.rgb(254, 240, 138, 0.35 + 0.1 * Math.sin(animTime + i)));
            gc.fillRect(colX + 34, 272, 52, 86);

            gc.setFill(Color.web("#F8FAFC"));
            gc.fillRect(colX, 220, 20, 400);
        }

        // Bảng tên "TÒA NHÀ C1 • ĐẠI HỌC BÁCH KHOA HÀ NỘI"
        gc.setFill(Color.web("#7F1D1D"));
        gc.fillRoundRect(470, 218, 340, 34, 6, 6);
        gc.setStroke(Color.web("#FACC15"));
        gc.setLineWidth(1.5);
        gc.strokeRoundRect(470, 218, 340, 34, 6, 6);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        gc.setFill(Color.web("#FEF08A"));
        gc.fillText("KHUÔN VIÊN C1  •  PHÒNG LAB NGHIÊN CỨU", 640, 240);

        // Tán cây xanh hai bên sân
        gc.setFill(Color.web("#14532D"));
        gc.fillOval(-50, 320, 220, 190);
        gc.fillOval(1100, 310, 230, 200);
    }

    /** Màn 2B: Phòng Máy Tính & Lab Chuyên Ngành — Đồng hồ đếm ngược Deadline khổng lồ chạy trực tiếp. */
    public static void renderComputerLabScene(GraphicsContext gc, double animTime) {
        double fullW = PW * SCALE;
        double fullH = PH * SCALE;
        Image img = getMapImage("phong_may_lab");
        if (img != null) {
            gc.setImageSmoothing(false);
            gc.drawImage(img, 0, 0, fullW, fullH);
            return;
        }

        LinearGradient bg = new LinearGradient(0, 0, 0, fullH, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#060D1F")),
                new Stop(0.65, Color.web("#0F1E3A")),
                new Stop(1.0, Color.web("#070B16")));
        gc.setFill(bg);
        gc.fillRect(0, 0, fullW, fullH);

        // Đồng hồ đếm ngược Deadline đỏ khổng lồ treo giữa tường sau
        int totalSec = Math.max(0, 299 - ((int) animTime % 300));
        String clockText = String.format("00:%02d:%02d", totalSec / 60, totalSec % 60);

        RadialGradient redGlow = new RadialGradient(0, 0, 640, 175, 290, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.rgb(239, 68, 68, 0.28 + 0.08 * Math.sin(animTime * 4.0))),
                new Stop(1.0, Color.TRANSPARENT));
        gc.setFill(redGlow);
        gc.fillOval(350, -115, 580, 580);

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

        // Hàng dãy bàn máy tính phát sáng xanh lạnh dọc theo phòng Lab
        for (int i = 0; i < 6; i++) {
            double mx = 75 + i * 195;
            double my = 435;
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
            gc.fillRect(mx - 10, my + 100, 148, 14);
        }
    }

    /** Màn 4B: Phòng Nghiên Cứu & Khu Triển Lãm Công Nghệ — Hiện đại, ấm sáng. */
    public static void renderResearchHallScene(GraphicsContext gc, double animTime) {
        double fullW = PW * SCALE;
        double fullH = PH * SCALE;
        Image img = getMapImage("phong_nghien_cuu");
        if (img != null) {
            gc.setImageSmoothing(false);
            gc.drawImage(img, 0, 0, fullW, fullH);
            return;
        }

        LinearGradient bg = new LinearGradient(0, 0, 0, fullH, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#0C2438")),
                new Stop(0.55, Color.web("#134E4A")),
                new Stop(1.0, Color.web("#0F172A")));
        gc.setFill(bg);
        gc.fillRect(0, 0, fullW, fullH);

        // Khung cửa kính lớn đón ánh nắng chiều chiếu vào khu triển lãm công nghệ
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

        // Bảng lớn "HUST TECH EXPO • PHÒNG NGHIÊN CỨU NĂM TƯ"
        gc.setFill(Color.rgb(15, 23, 42, 0.90));
        gc.fillRoundRect(390, 108, 500, 46, 10, 10);
        gc.setStroke(Color.web("#FACC15"));
        gc.setLineWidth(2.0);
        gc.strokeRoundRect(390, 108, 500, 46, 10, 10);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 16));
        gc.setFill(Color.web("#FEF08A"));
        gc.fillText("✦ KHU TRIỂN LÃM CÔNG NGHỆ & LAB NGHIÊN CỨU ✦", 640, 137);

        // 3 bục mô hình hologram công nghệ
        for (int i = 0; i < 3; i++) {
            double px = 220 + i * 400;
            double pulse = 1.0 + 0.08 * Math.sin(animTime * 3.0 + i);
            gc.setFill(Color.web("#1E293B"));
            gc.fillRoundRect(px - 45, 515, 90, 105, 8, 8);
            RadialGradient holo = new RadialGradient(0, 0, px, 455, 65 * pulse, false, CycleMethod.NO_CYCLE,
                    new Stop(0.0, Color.rgb(45, 212, 191, 0.55)),
                    new Stop(1.0, Color.TRANSPARENT));
            gc.setFill(holo);
            gc.fillOval(px - 65 * pulse, 455 - 65 * pulse, 130 * pulse, 130 * pulse);
            gc.setStroke(Color.web("#5EEAD4"));
            gc.setLineWidth(2.0);
            gc.strokeOval(px - 24, 432, 48, 48);
        }
    }

    /** Màn 5B: Hành Lang Lễ Tốt Nghiệp — Ánh nắng vàng rực rỡ dẫn tới Cánh Cửa Tốt Nghiệp. */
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
                new Stop(0.0, Color.web("#78350F")),
                new Stop(0.45, Color.web("#D97706")),
                new Stop(0.85, Color.web("#FDE68A")),
                new Stop(1.0, Color.web("#FFFBEB")));
        gc.setFill(bg);
        gc.fillRect(0, 0, fullW, fullH);

        // Các ô cửa vòm chiếu luồng nắng vàng xiên dọc hành lang
        for (int i = 0; i < 5; i++) {
            double ax = 90 + i * 220;
            gc.setFill(Color.rgb(255, 251, 235, 0.34));
            gc.fillRoundRect(ax, 120, 135, 360, 68, 68);
            gc.setStroke(Color.web("#FDE68A"));
            gc.setLineWidth(2.5);
            gc.strokeRoundRect(ax, 120, 135, 360, 68, 68);

            // Cờ ruy-băng đỏ Bách Khoa chúc mừng tốt nghiệp
            gc.setFill(Color.web("#B91C1C"));
            gc.fillPolygon(
                    new double[]{ax + 45, ax + 90, ax + 90, ax + 67.5, ax + 45},
                    new double[]{90, 90, 180, 162, 180},
                    5
            );
            gc.setFill(Color.web("#FACC15"));
            gc.fillOval(ax + 60, 118, 15, 15);
        }

        // Băng rôn vàng-đỏ chúc mừng lễ tốt nghiệp
        gc.setFill(Color.web("#991B1B"));
        gc.fillRoundRect(310, 32, 660, 44, 10, 10);
        gc.setStroke(Color.web("#FACC15"));
        gc.setLineWidth(2.2);
        gc.strokeRoundRect(310, 32, 660, 44, 10, 10);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 17));
        gc.setFill(Color.web("#FEF08A"));
        gc.fillText("🎓 HÀNH LANG LỄ TỐT NGHIỆP • ĐẠI HỌC BÁCH KHOA HÀ NỘI 🎓", 640, 60);

        // Vòm Cánh Cửa Tốt Nghiệp tỏa sáng ở cuối hành lang bên phải
        double archX = 1090;
        double archY = 445;
        double pulse = 1.0 + 0.06 * Math.sin(animTime * 2.5);
        RadialGradient archGlow = new RadialGradient(0, 0, archX, archY, 195 * pulse, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.rgb(255, 251, 235, 0.95)),
                new Stop(0.55, Color.rgb(250, 204, 21, 0.42)),
                new Stop(1.0, Color.TRANSPARENT));
        gc.setFill(archGlow);
        gc.fillOval(archX - 195 * pulse, archY - 195 * pulse, 390 * pulse, 390 * pulse);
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