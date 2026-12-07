package org.example.hustler.graphics;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.ArcType;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Bộ vẽ minh họa cắt cảnh riêng cho cốt truyện "HUSTler: Học Kỳ Cuối (The Last Semester)".
 * <p>
 * Tự động ưu tiên nạp ảnh tùy chỉnh từ {@code /images/cutscenes/<sceneKey>.png} (hoặc .webp/.jpg) nếu nhóm bổ sung ảnh vẽ tay,
 * và tự động vẽ cảnh 2D Canvas đầy đủ sắc thái cảm xúc nếu chưa có file ảnh.
 */
public final class LastSemesterCutsceneRenderer {

    private static final Map<String, Image> CUTSCENE_IMAGE_CACHE = new HashMap<>();

    private LastSemesterCutsceneRenderer() {
    }

    // =========================================================================
    // 5 CẢNH INTRO MỚI — TỪ NGÀY NHẬP HỌC TUỔI 18 ĐẾN LỜI HỨA 5 NĂM
    // =========================================================================
    public static void renderIntroScene(GraphicsContext gc, int index, double x, double y, double w, double h, double t) {
        String key = "intro_0" + (index + 1);
        if (drawCustomImageIfExists(gc, key, x, y, w, h)) return;

        switch (index) {
            case 0 -> renderIntro01AdmissionDayParabol(gc, x, y, w, h, t);
            case 1 -> renderIntro02PinkDreamFriends(gc, x, y, w, h, t);
            case 2 -> renderIntro03FiveYearsMontage(gc, x, y, w, h, t);
            case 3 -> renderIntro04AbstractPressureBosses(gc, x, y, w, h, t);
            default -> renderIntro05PromiseBeforeB1(gc, x, y, w, h, t);
        }
    }

    // =========================================================================
    // 5 CẢNH CHUYỂN CHƯƠNG — VẼ RIÊNG THEO TỪNG BƯỚC NGOẶT NĂM HỌC
    // =========================================================================
    public static void renderTransitionScene(GraphicsContext gc, String moodKey, double x, double y, double w, double h, double t) {
        if (drawCustomImageIfExists(gc, "chapter_" + moodKey.toLowerCase(), x, y, w, h)) return;

        switch (moodKey) {
            case "YEAR2_PRESSURE_NIGHT" -> renderTransYear2PeerPressureDesk(gc, x, y, w, h, t);
            case "YEAR3_RAIN_COLLAPSE" -> renderTransYear3FriendsSplitRain(gc, x, y, w, h, t);
            case "YEAR3_KTX_MIRROR" -> renderTransYear3KtxMirror(gc, x, y, w, h, t);
            case "YEAR4_WARM_REUNION" -> renderTransYear4ReunionSunlight(gc, x, y, w, h, t);
            default -> renderTransYear5ThesisHallDoors(gc, x, y, w, h, t);
        }
    }

    // =========================================================================
    // 5 CẢNH OUTRO — THE LAST DAY (TỰ SỰ -> NHẬN BẰNG -> PARABOL -> TIN NHẮN -> ẢNH NHÓM)
    // =========================================================================
    public static void renderOutroScene(GraphicsContext gc, int index, double x, double y, double w, double h, double t) {
        String key = "outro_0" + (index + 1);
        if (drawCustomImageIfExists(gc, key, x, y, w, h)) return;

        switch (index) {
            case 0 -> renderOutro01BlackReflection(gc, x, y, w, h, t);
            case 1 -> renderOutro02GraduationStageGown(gc, x, y, w, h, t);
            case 2 -> renderOutro03ParabolSunsetGraduate(gc, x, y, w, h, t);
            case 3 -> renderOutro04TuanMessagePopup(gc, x, y, w, h, t);
            default -> renderOutro05GroupPhotoTheEnd(gc, x, y, w, h, t);
        }
    }

    // -------------------------------------------------------------------------
    // INTRO SCENES
    // -------------------------------------------------------------------------
    private static void renderIntro01AdmissionDayParabol(GraphicsContext gc, double x, double y, double w, double h, double t) {
        LinearGradient sky = new LinearGradient(0, y, 0, y + h, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#38BDF8")),
                new Stop(0.55, Color.web("#BAE6FD")),
                new Stop(1.0, Color.web("#FEF3C7")));
        gc.setFill(sky);
        gc.fillRect(x, y, w, h);

        // Mặt trời mùa thu rực rỡ
        RadialGradient sun = new RadialGradient(0, 0, x + w * 0.80, y + h * 0.22, 170, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.rgb(255, 251, 235, 0.96)),
                new Stop(0.45, Color.rgb(253, 224, 71, 0.55)),
                new Stop(1.0, Color.TRANSPARENT));
        gc.setFill(sun);
        gc.fillOval(x + w * 0.80 - 170, y + h * 0.22 - 170, 340, 340);

        // Mây trôi nhẹ
        gc.setFill(Color.rgb(255, 255, 255, 0.80));
        double cloudShift = (t * 14.0) % (w + 180.0);
        drawCloud(gc, x + ((120 + cloudShift) % (w + 160)) - 80, y + h * 0.18, 1.0);
        drawCloud(gc, x + ((520 + cloudShift * 0.7) % (w + 160)) - 80, y + h * 0.13, 0.85);

        double groundY = y + h * 0.76;
        // Dãy nhà C1 xa xa
        gc.setFill(Color.web("#FDE68A"));
        gc.fillRect(x + w * 0.14, groundY - 120, w * 0.72, 120);
        gc.setFill(Color.web("#B91C1C"));
        gc.fillRect(x + w * 0.12, groundY - 134, w * 0.76, 16);
        for (int i = 0; i < 9; i++) {
            gc.setFill(Color.web("#78350F"));
            gc.fillRect(x + w * 0.18 + i * (w * 0.073), groundY - 94, 24, 44);
        }

        // Hàng cây xanh hai bên
        gc.setFill(Color.web("#15803D"));
        gc.fillOval(x - 20, groundY - 140, 170, 145);
        gc.fillOval(x + w - 150, groundY - 145, 180, 150);

        // Cổng Parabol biểu tượng HUST
        double cx = x + w * 0.50;
        gc.setStroke(Color.web("#F8FAFC"));
        gc.setLineWidth(14.0);
        gc.strokeArc(cx - 138, groundY - 195, 276, 360, 0, 180, ArcType.OPEN);
        gc.setStroke(Color.web("#DC2626"));
        gc.setLineWidth(4.0);
        gc.strokeArc(cx - 126, groundY - 183, 252, 336, 0, 180, ArcType.OPEN);

        gc.setFill(Color.web("#B91C1C"));
        gc.fillRoundRect(cx - 110, groundY - 210, 220, 24, 6, 6);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        gc.setFill(Color.web("#FEF08A"));
        gc.fillText("ĐẠI HỌC BÁCH KHOA HÀ NỘI", cx, groundY - 194);

        // Sân gạch sáng
        gc.setFill(Color.web("#E2E8F0"));
        gc.fillRect(x, groundY, w, y + h - groundY);

        // Minh Khôi tuổi 18 mặc áo sơ mi trắng, cầm giấy báo trúng tuyển nhìn lên cổng
        drawStudentCharacter(gc, cx - 22, groundY, Color.web("#F8FAFC"), Color.web("#1E3A8A"), false, true, t);
        // Tờ giấy báo trúng tuyển
        gc.setFill(Color.web("#FEF9C3"));
        gc.fillRect(cx + 12, groundY - 46, 16, 20);
        gc.setStroke(Color.web("#DC2626"));
        gc.setLineWidth(1.5);
        gc.strokeRect(cx + 12, groundY - 46, 16, 20);

        // Lá vàng bay nhẹ
        for (int i = 0; i < 10; i++) {
            double lx = x + ((i * 97.0 + t * 28.0) % w);
            double ly = y + ((i * 53.0 + t * 22.0) % (h * 0.78));
            gc.setFill(Color.rgb(251, 191, 36, 0.75));
            gc.fillOval(lx, ly, 7, 3.5);
        }
    }

    private static void renderIntro02PinkDreamFriends(GraphicsContext gc, double x, double y, double w, double h, double t) {
        LinearGradient bg = new LinearGradient(0, y, 0, y + h, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#FEF3C7")),
                new Stop(0.6, Color.web("#FDE68A")),
                new Stop(1.0, Color.web("#FCA5A5")));
        gc.setFill(bg);
        gc.fillRect(x, y, w, h);

        double groundY = y + h * 0.78;
        gc.setFill(Color.web("#F8FAFC"));
        gc.fillRect(x, groundY, w, y + h - groundY);

        // 3 bong bóng ước mơ phía trên đầu: Dự án công nghệ, Cúp giải thưởng, Bằng kỹ sư
        double bob = Math.sin(t * 2.2) * 5.0;
        drawDreamBubble(gc, x + w * 0.24, y + h * 0.28 + bob, "DỰ ÁN CÔNG NGHỆ", Color.web("#0284C7"));
        drawDreamBubble(gc, x + w * 0.50, y + h * 0.22 - bob, "CÚP & THÀNH TÍCH", Color.web("#D97706"));
        drawDreamBubble(gc, x + w * 0.76, y + h * 0.28 + bob, "KỸ SƯ BÁCH KHOA", Color.web("#DC2626"));

        // 4 người bạn đứng cùng nhau tươi cười: Tuấn, Minh Khôi, Linh, Nam
        double cx = x + w * 0.50;
        drawStudentCharacter(gc, cx - 155, groundY, Color.web("#0284C7"), Color.web("#1E293B"), false, false, t);
        drawStudentCharacter(gc, cx - 55, groundY, Color.web("#F8FAFC"), Color.web("#1E3A8A"), false, false, t + 0.5);
        drawStudentCharacter(gc, cx + 45, groundY, Color.web("#7C3AED"), Color.web("#1E293B"), true, false, t + 1.0);
        drawStudentCharacter(gc, cx + 145, groundY, Color.web("#0F766E"), Color.web("#1E293B"), false, false, t + 1.5);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        gc.setFill(Color.web("#0F172A"));
        gc.fillText("TUẤN", cx - 137, groundY + 20);
        gc.fillText("MINH KHÔI", cx - 37, groundY + 20);
        gc.fillText("LINH", cx + 63, groundY + 20);
        gc.fillText("NAM", cx + 163, groundY + 20);
    }

    private static void renderIntro03FiveYearsMontage(GraphicsContext gc, double x, double y, double w, double h, double t) {
        gc.setFill(Color.web("#090D1A"));
        gc.fillRect(x, y, w, h);

        // 4 khung thời gian song song thể hiện sự chuyển sắc 5 năm đại học
        double gap = 14.0;
        double pad = 20.0;
        double colW = (w - pad * 2 - gap * 3) / 4.0;
        double colH = h - pad * 2;
        String[] years = {"NĂM 1", "NĂM 2", "NĂM 3", "NĂM 4–5"};
        String[] labels = {"HÁO HỨC", "ÁP LỰC", "SỤP ĐỔ", "TRƯỞNG THÀNH"};
        Color[] topColors = {Color.web("#38BDF8"), Color.web("#1E3A8A"), Color.web("#0F172A"), Color.web("#F59E0B")};
        Color[] botColors = {Color.web("#FEF08A"), Color.web("#0F172A"), Color.web("#3B0764"), Color.web("#B91C1C")};

        for (int i = 0; i < 4; i++) {
            double cx = x + pad + i * (colW + gap);
            double cy = y + pad;
            LinearGradient g = new LinearGradient(0, cy, 0, cy + colH, false, CycleMethod.NO_CYCLE,
                    new Stop(0.0, topColors[i]), new Stop(1.0, botColors[i]));
            gc.setFill(g);
            gc.fillRoundRect(cx, cy, colW, colH, 10, 10);

            double pulse = 0.65 + 0.35 * Math.sin(t * 2.5 - i * 0.9);
            gc.setStroke(Color.rgb(250, 204, 21, pulse));
            gc.setLineWidth(2.0);
            gc.strokeRoundRect(cx, cy, colW, colH, 10, 10);

            // Biểu tượng nhỏ đại diện từng năm
            double midX = cx + colW * 0.5;
            double midY = cy + colH * 0.50;
            if (i == 0) {
                gc.setFill(Color.web("#FEF9C3"));
                gc.fillOval(midX - 24, midY - 34, 48, 48);
            } else if (i == 1) {
                gc.setStroke(Color.web("#38BDF8"));
                gc.setLineWidth(3.0);
                gc.strokeOval(midX - 28, midY - 36, 56, 56);
                gc.strokeLine(midX, midY - 8, midX, midY - 26);
                gc.strokeLine(midX, midY - 8, midX + 16, midY - 2);
            } else if (i == 2) {
                gc.setStroke(Color.rgb(148, 197, 255, 0.7));
                gc.setLineWidth(2.0);
                for (int r = -2; r <= 2; r++) {
                    gc.strokeLine(midX + r * 14, midY - 36, midX + r * 14 - 8, midY + 12);
                }
            } else {
                gc.setFill(Color.web("#FEF08A"));
                gc.fillPolygon(new double[]{midX, midX + 34, midX, midX - 34},
                        new double[]{midY - 30, midY - 14, midY + 2, midY - 14}, 4);
                gc.fillRect(midX - 18, midY - 8, 36, 14);
            }

            gc.setTextAlign(TextAlignment.CENTER);
            gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15.5));
            gc.setFill(Color.WHITE);
            gc.fillText(years[i], midX, cy + 32);
            gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
            gc.setFill(Color.web("#FEF08A"));
            gc.fillText(labels[i], midX, cy + colH - 22);
        }
    }

    private static void renderIntro04AbstractPressureBosses(GraphicsContext gc, double x, double y, double w, double h, double t) {
        LinearGradient bg = new LinearGradient(0, y, 0, y + h, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#0A0618")),
                new Stop(0.6, Color.web("#1E0F35")),
                new Stop(1.0, Color.web("#090B14")));
        gc.setFill(bg);
        gc.fillRect(x, y, w, h);

        String[] bossNames = {"THE GATEKEEPER", "THE DEADLINE", "THE DOUBT", "THE PERFECTIONIST"};
        String[] symbols = {"det(A)=0", "23:59", "?", "99.9%"};
        Color[] colors = {Color.web("#EF4444"), Color.web("#38BDF8"), Color.web("#A855F7"), Color.web("#14B8A6")};

        double spacing = w / 4.0;
        for (int i = 0; i < 4; i++) {
            double bx = x + spacing * (i + 0.5);
            double by = y + h * 0.46 + Math.sin(t * 2.2 + i * 1.4) * 8.0;

            RadialGradient aura = new RadialGradient(0, 0, bx, by, 72, false, CycleMethod.NO_CYCLE,
                    new Stop(0.0, colors[i].deriveColor(0, 1, 1, 0.45)),
                    new Stop(1.0, Color.TRANSPARENT));
            gc.setFill(aura);
            gc.fillOval(bx - 72, by - 72, 144, 144);

            gc.setFill(Color.web("#0F172A"));
            gc.fillRoundRect(bx - 42, by - 46, 84, 92, 16, 16);
            gc.setStroke(colors[i]);
            gc.setLineWidth(2.6);
            gc.strokeRoundRect(bx - 42, by - 46, 84, 92, 16, 16);

            gc.setTextAlign(TextAlignment.CENTER);
            gc.setFont(Font.font("Consolas", FontWeight.BOLD, 17));
            gc.setFill(colors[i]);
            gc.fillText(symbols[i], bx, by + 6);

            gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
            gc.setFill(Color.web("#E2E8F0"));
            gc.fillText(bossNames[i], bx, by + 74);
        }
    }

    private static void renderIntro05PromiseBeforeB1(GraphicsContext gc, double x, double y, double w, double h, double t) {
        LinearGradient bg = new LinearGradient(0, y, 0, y + h, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#1E1B4B")),
                new Stop(0.5, Color.web("#7C2D12")),
                new Stop(1.0, Color.web("#F59E0B")));
        gc.setFill(bg);
        gc.fillRect(x, y, w, h);

        double cx = x + w * 0.50;
        double floorY = y + h * 0.80;

        // Cánh cửa ánh sáng Tòa B1 phía xa
        RadialGradient gateGlow = new RadialGradient(0, 0, cx, floorY - 105, 190, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.rgb(254, 249, 195, 0.85)),
                new Stop(0.55, Color.rgb(250, 204, 21, 0.30)),
                new Stop(1.0, Color.TRANSPARENT));
        gc.setFill(gateGlow);
        gc.fillOval(cx - 190, floorY - 295, 380, 380);

        gc.setFill(Color.web("#FFFBEB"));
        gc.fillRoundRect(cx - 66, floorY - 176, 132, 176, 14, 14);
        gc.setStroke(Color.web("#F59E0B"));
        gc.setLineWidth(4.0);
        gc.strokeRoundRect(cx - 66, floorY - 176, 132, 176, 14, 14);

        gc.setFill(Color.web("#1E293B"));
        gc.fillRect(x, floorY, w, y + h - floorY);

        // Minh Khôi quay lưng bước về phía ánh sáng
        drawStudentCharacter(gc, cx - 18, floorY, Color.web("#1E3A8A"), Color.web("#0F172A"), false, true, t);
    }

    // -------------------------------------------------------------------------
    // CHAPTER TRANSITION SCENES
    // -------------------------------------------------------------------------
    private static void renderTransYear2PeerPressureDesk(GraphicsContext gc, double x, double y, double w, double h, double t) {
        LinearGradient bg = new LinearGradient(0, y, 0, y + h, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#070E24")),
                new Stop(1.0, Color.web("#172554")));
        gc.setFill(bg);
        gc.fillRect(x, y, w, h);

        // Phía sau mờ ảo: bong bóng thành tích bạn bè (Học bổng, Thực tập, Nghiên cứu)
        double drift = Math.sin(t * 1.8) * 6.0;
        drawFaintPeerBadge(gc, x + w * 0.22, y + h * 0.24 + drift, "★ HỌC BỔNG LOẠI A");
        drawFaintPeerBadge(gc, x + w * 0.78, y + h * 0.22 - drift, "★ THỰC TẬP SỚM");
        drawFaintPeerBadge(gc, x + w * 0.52, y + h * 0.16 + drift * 0.6, "★ LAB NGHIÊN CỨU");

        // Bàn học ngập giấy tờ & laptop sáng xanh ở 02:15 AM
        double deskY = y + h * 0.66;
        gc.setFill(Color.web("#1E293B"));
        gc.fillRect(x + w * 0.18, deskY, w * 0.64, h * 0.34);

        // Chồng sách & giấy tờ chất cao
        gc.setFill(Color.web("#CBD5E1"));
        gc.fillRect(x + w * 0.22, deskY - 58, 74, 58);
        gc.setFill(Color.web("#991B1B"));
        gc.fillRect(x + w * 0.24, deskY - 74, 68, 16);
        gc.setFill(Color.web("#1D4ED8"));
        gc.fillRect(x + w * 0.21, deskY - 90, 72, 16);

        // Laptop phát ánh sáng lạnh
        double lx = x + w * 0.44;
        RadialGradient glow = new RadialGradient(0, 0, lx + 65, deskY - 40, 150, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.rgb(56, 189, 248, 0.38)),
                new Stop(1.0, Color.TRANSPARENT));
        gc.setFill(glow);
        gc.fillOval(lx - 85, deskY - 190, 300, 300);

        gc.setFill(Color.web("#0F172A"));
        gc.fillRoundRect(lx, deskY - 82, 130, 78, 6, 6);
        gc.setStroke(Color.web("#38BDF8"));
        gc.setLineWidth(2.0);
        gc.strokeRoundRect(lx, deskY - 82, 130, 78, 6, 6);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 16));
        gc.setFill(Color.web("#F87171"));
        gc.fillText("02:15 AM", lx + 65, deskY - 46);
        gc.setFont(Font.font("Consolas", FontWeight.NORMAL, 11));
        gc.setFill(Color.web("#7DD3FC"));
        gc.fillText("DEADLINE: 08:00", lx + 65, deskY - 24);

        // Bóng Minh Khôi cúi đầu bên bàn
        gc.setFill(Color.web("#334155"));
        gc.fillOval(x + w * 0.64, deskY - 92, 42, 42);
        gc.fillRoundRect(x + w * 0.61, deskY - 50, 76, 54, 16, 16);
    }

    private static void renderTransYear3FriendsSplitRain(GraphicsContext gc, double x, double y, double w, double h, double t) {
        LinearGradient bg = new LinearGradient(0, y, 0, y + h, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#060A17")),
                new Stop(1.0, Color.web("#1E293B")));
        gc.setFill(bg);
        gc.fillRect(x, y, w, h);

        double groundY = y + h * 0.78;
        gc.setFill(Color.web("#0F172A"));
        gc.fillRect(x, groundY, w, y + h - groundY);

        // Vệt đèn đường lạnh giữa cơn mưa
        double cx = x + w * 0.50;
        RadialGradient lamp = new RadialGradient(0, 0, cx, y + h * 0.28, 220, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.rgb(148, 163, 184, 0.25)),
                new Stop(1.0, Color.TRANSPARENT));
        gc.setFill(lamp);
        gc.fillRect(x, y, w, h);

        // Hai người bạn (Tuấn & Nam) đi xa dần về hai hướng trong màn sương mưa
        gc.save();
        gc.setGlobalAlpha(0.45);
        drawStudentCharacter(gc, x + w * 0.16, groundY, Color.web("#0284C7"), Color.web("#0F172A"), false, true, t);
        drawStudentCharacter(gc, x + w * 0.80, groundY, Color.web("#0F766E"), Color.web("#0F172A"), false, true, t);
        gc.restore();

        // Minh Khôi ngồi một mình trên băng ghế khán đài ở chính giữa
        gc.setFill(Color.web("#334155"));
        gc.fillRect(cx - 72, groundY - 24, 144, 10);
        gc.fillRect(cx - 60, groundY - 14, 10, 14);
        gc.fillRect(cx + 50, groundY - 14, 10, 14);
        drawStudentCharacter(gc, cx - 18, groundY - 12, Color.web("#475569"), Color.web("#0F172A"), false, false, t);

        // Cơn mưa rơi chéo dày đặc
        gc.setStroke(Color.rgb(148, 197, 255, 0.48));
        gc.setLineWidth(1.5);
        for (int i = 0; i < 85; i++) {
            double rx = x + ((i * 23.0 - t * 140.0) % w + w) % w;
            double ry = y + ((i * 31.0 + t * 460.0) % h);
            gc.strokeLine(rx, ry, rx - 5, ry + 16);
        }
    }

    private static void renderTransYear3KtxMirror(GraphicsContext gc, double x, double y, double w, double h, double t) {
        LinearGradient bg = new LinearGradient(0, y, 0, y + h, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#090717")),
                new Stop(0.65, Color.web("#170C2E")),
                new Stop(1.0, Color.web("#06060F")));
        gc.setFill(bg);
        gc.fillRect(x, y, w, h);

        double cx = x + w * 0.50;
        double floorY = y + h * 0.80;

        RadialGradient glow = new RadialGradient(0, 0, cx, y + h * 0.45, 240, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.rgb(168, 85, 247, 0.35 + 0.08 * Math.sin(t * 3.0))),
                new Stop(0.6, Color.rgb(220, 38, 38, 0.14)),
                new Stop(1.0, Color.TRANSPARENT));
        gc.setFill(glow);
        gc.fillRect(x, y, w, h);

        gc.setFill(Color.web("#0F172A"));
        gc.fillRoundRect(cx - 115, y + h * 0.18, 230, 126, 8, 8);
        gc.setStroke(Color.web("#A855F7"));
        gc.setLineWidth(2.2);
        gc.strokeRoundRect(cx - 115, y + h * 0.18, 230, 126, 8, 8);

        gc.setTextAlign(TextAlignment.LEFT);
        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 12));
        gc.setFill(Color.web("#F87171"));
        gc.fillText("> javac Future.java", cx - 98, y + h * 0.28);
        gc.fillText("ERROR: DoubtOverflow", cx - 98, y + h * 0.36);
        gc.setFill(Color.web("#C084FC"));
        gc.fillText("while (true) { doubt(); }", cx - 98, y + h * 0.44);

        gc.setFill(Color.web("#111827"));
        gc.fillRect(x, floorY, w, y + h - floorY);

        drawStudentCharacter(gc, cx - 170, floorY, Color.web("#38BDF8"), Color.web("#1E293B"), false, false, t);

        // Bản Ngã Hoài Nghi (bóng đen tím mắt đỏ)
        double rx = cx + 130;
        gc.setFill(Color.web("#1E1B4B"));
        gc.fillOval(rx + 6, floorY - 76, 24, 24);
        gc.fillRoundRect(rx + 2, floorY - 50, 32, 34, 8, 8);
        gc.fillRect(rx + 6, floorY - 16, 10, 16);
        gc.fillRect(rx + 20, floorY - 16, 10, 16);
        gc.setStroke(Color.web("#A855F7"));
        gc.setLineWidth(1.6);
        gc.strokeOval(rx + 6, floorY - 76, 24, 24);
        gc.setFill(Color.web("#EF4444"));
        gc.fillOval(rx + 11, floorY - 66, 4.5, 4.5);
        gc.fillOval(rx + 19, floorY - 66, 4.5, 4.5);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        gc.setFill(Color.rgb(252, 165, 165, 0.78 + 0.22 * Math.sin(t * 3.0)));
        gc.fillText("\"Mày thực sự nghĩ mình có thể tốt nghiệp sao?\"", cx, floorY - 96);
    }

    private static void renderTransYear4ReunionSunlight(GraphicsContext gc, double x, double y, double w, double h, double t) {
        LinearGradient sky = new LinearGradient(0, y, 0, y + h, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#1E3A8A")),
                new Stop(0.45, Color.web("#EA580C")),
                new Stop(1.0, Color.web("#FDE68A")));
        gc.setFill(sky);
        gc.fillRect(x, y, w, h);

        double groundY = y + h * 0.78;
        // Mặt tiền C1 nắng chiều ấm áp
        gc.setFill(Color.web("#FEF3C7"));
        gc.fillRect(x + w * 0.14, groundY - 150, w * 0.72, 150);
        gc.setFill(Color.web("#991B1B"));
        gc.fillRect(x + w * 0.12, groundY - 164, w * 0.76, 16);
        for (int i = 0; i < 6; i++) {
            gc.setFill(Color.web("#F8FAFC"));
            gc.fillRect(x + w * 0.19 + i * (w * 0.12), groundY - 148, 12, 148);
        }

        gc.setFill(Color.web("#CBD5E1"));
        gc.fillRect(x, groundY, w, y + h - groundY);

        // Tuấn, Minh Khôi, Linh tụ họp quanh bản vẽ đồ án chung
        double cx = x + w * 0.50;
        drawStudentCharacter(gc, cx - 100, groundY, Color.web("#0284C7"), Color.web("#1E293B"), false, false, t);
        drawStudentCharacter(gc, cx - 18, groundY, Color.web("#F8FAFC"), Color.web("#1E3A8A"), false, false, t + 0.4);
        drawStudentCharacter(gc, cx + 64, groundY, Color.web("#7C3AED"), Color.web("#1E293B"), true, false, t + 0.8);

        // Bảng bản vẽ sáng ấm phía trên
        gc.setFill(Color.rgb(15, 23, 42, 0.86));
        gc.fillRoundRect(cx - 120, y + h * 0.14, 240, 40, 10, 10);
        gc.setStroke(Color.web("#FACC15"));
        gc.setLineWidth(1.5);
        gc.strokeRoundRect(cx - 120, y + h * 0.14, 240, 40, 10, 10);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13.5));
        gc.setFill(Color.web("#FEF08A"));
        gc.fillText("★ DỰ ÁN NĂM TƯ — CÙNG ĐỨNG DẬY ★", cx, y + h * 0.14 + 25);
    }

    private static void renderTransYear5ThesisHallDoors(GraphicsContext gc, double x, double y, double w, double h, double t) {
        LinearGradient bg = new LinearGradient(0, y, 0, y + h, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#451A03")),
                new Stop(0.55, Color.web("#B45309")),
                new Stop(1.0, Color.web("#FEF08A")));
        gc.setFill(bg);
        gc.fillRect(x, y, w, h);

        double cx = x + w * 0.50;
        double floorY = y + h * 0.80;

        // Cánh cửa gỗ lớn Hội trường bảo vệ B1
        gc.setFill(Color.web("#78350F"));
        gc.fillRoundRect(cx - 110, floorY - 210, 220, 210, 12, 12);
        gc.setStroke(Color.web("#FACC15"));
        gc.setLineWidth(4.0);
        gc.strokeRoundRect(cx - 110, floorY - 210, 220, 210, 12, 12);
        gc.strokeLine(cx, floorY - 210, cx, floorY);

        gc.setFill(Color.web("#991B1B"));
        gc.fillRoundRect(cx - 140, floorY - 246, 280, 28, 6, 6);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        gc.setFill(Color.web("#FEF08A"));
        gc.fillText("HỘI TRƯỜNG BẢO VỆ ĐỒ ÁN • B1", cx, floorY - 227);

        gc.setFill(Color.web("#1E293B"));
        gc.fillRect(x, floorY, w, y + h - floorY);

        // Hình bóng mờ cậu nhóc 18 tuổi phía sau Khôi
        gc.save();
        gc.setGlobalAlpha(0.32 + 0.10 * Math.sin(t * 2.0));
        drawStudentCharacter(gc, cx - 86, floorY, Color.web("#FEF9C3"), Color.web("#64748B"), false, true, t);
        gc.restore();

        // Minh Khôi năm cuối cầm cuốn đồ án bìa đỏ
        drawStudentCharacter(gc, cx - 18, floorY, Color.web("#1E3A8A"), Color.web("#0F172A"), false, true, t);
        gc.setFill(Color.web("#DC2626"));
        gc.fillRect(cx + 12, floorY - 46, 16, 22);
    }

    // -------------------------------------------------------------------------
    // OUTRO SCENES — THE LAST DAY (5 BESPOKE SCENES)
    // -------------------------------------------------------------------------
    private static void renderOutro01BlackReflection(GraphicsContext gc, double x, double y, double w, double h, double t) {
        gc.setFill(Color.web("#04060D"));
        gc.fillRect(x, y, w, h);

        for (int i = 0; i < 30; i++) {
            double px = x + ((i * 67.0 + Math.sin(t * 0.7 + i) * 20.0) % w + w) % w;
            double py = y + h - ((t * (18.0 + (i % 4) * 5.0) + i * 31.0) % h);
            gc.setFill(Color.rgb(254, 240, 138, 0.25 + 0.18 * Math.sin(t * 2.0 + i)));
            gc.fillOval(px, py, 2.5, 2.5);
        }

        String[] lines = {
                "Năm năm trước, cậu bước qua cánh cổng này với một giấc mơ.",
                "Cậu từng nghĩ rằng chỉ cần đủ thông minh, mọi thứ sẽ trở nên dễ dàng.",
                "Nhưng cậu đã sai.",
                "Cậu đã thất bại. Đã từng muốn bỏ cuộc. Đã từng cảm thấy mình không đủ giỏi.",
                "Nhưng cuối cùng, cậu vẫn ở đây."
        };
        gc.setTextAlign(TextAlignment.CENTER);
        double baseY = y + h * 0.22;
        for (int i = 0; i < lines.length; i++) {
            double lineAlpha = Math.max(0.0, Math.min(1.0, (t - i * 0.65) * 1.15));
            boolean last = (i == lines.length - 1);
            gc.setFill(last ? Color.rgb(250, 204, 21, lineAlpha) : Color.rgb(226, 232, 240, lineAlpha));
            gc.setFont(Font.font("Segoe UI", last ? FontWeight.BOLD : FontWeight.NORMAL, last ? 22 : 17));
            gc.fillText(lines[i], x + w * 0.5, baseY + i * 40.0);
        }
    }

    private static void renderOutro02GraduationStageGown(GraphicsContext gc, double x, double y, double w, double h, double t) {
        LinearGradient bg = new LinearGradient(0, y, 0, y + h, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#451A03")),
                new Stop(0.5, Color.web("#991B1B")),
                new Stop(1.0, Color.web("#F59E0B")));
        gc.setFill(bg);
        gc.fillRect(x, y, w, h);

        double cx = x + w * 0.50;
        double stageY = y + h * 0.78;

        // Phông lễ tốt nghiệp vàng-đỏ
        gc.setFill(Color.web("#7F1D1D"));
        gc.fillRoundRect(cx - 260, y + 26, 520, 62, 10, 10);
        gc.setStroke(Color.web("#FACC15"));
        gc.setLineWidth(2.4);
        gc.strokeRoundRect(cx - 260, y + 26, 520, 62, 10, 10);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        gc.setFill(Color.web("#FEF08A"));
        gc.fillText("LỄ TỐT NGHIỆP KỸ SƯ • ĐẠI HỌC BÁCH KHOA HÀ NỘI", cx, y + 64);

        gc.setFill(Color.web("#78350F"));
        gc.fillRect(x, stageY, w, y + h - stageY);

        // Thầy Hướng Dẫn trao bằng & Minh Khôi mặc áo cử nhân xanh + đội mũ tốt nghiệp + cầm bằng đỏ!
        drawStudentCharacter(gc, cx - 95, stageY, Color.web("#1E3A8A"), Color.web("#0F172A"), false, false, t);
        drawGraduateCharacter(gc, cx + 25, stageY, t);

        // Hoa giấy rơi lấp lánh
        Color[] confetti = {Color.web("#FACC15"), Color.web("#F87171"), Color.web("#38BDF8"), Color.web("#4ADE80")};
        for (int i = 0; i < 36; i++) {
            double fx = x + ((i * 47.0 + Math.sin(t * 2.0 + i) * 24.0) % w + w) % w;
            double fy = y + ((i * 29.0 + t * (48.0 + (i % 4) * 14.0)) % h);
            gc.setFill(confetti[i % confetti.length]);
            gc.fillRect(fx, fy, 6, 4);
        }
    }

    private static void renderOutro03ParabolSunsetGraduate(GraphicsContext gc, double x, double y, double w, double h, double t) {
        LinearGradient sunset = new LinearGradient(0, y, 0, y + h, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#1E3A8A")),
                new Stop(0.42, Color.web("#EA580C")),
                new Stop(0.78, Color.web("#FBBF24")),
                new Stop(1.0, Color.web("#FEF3C7")));
        gc.setFill(sunset);
        gc.fillRect(x, y, w, h);

        double cx = x + w * 0.50;
        double groundY = y + h * 0.78;

        RadialGradient sun = new RadialGradient(0, 0, cx, groundY - 95, 220, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.rgb(255, 251, 235, 0.90)),
                new Stop(0.45, Color.rgb(251, 191, 36, 0.48)),
                new Stop(1.0, Color.TRANSPARENT));
        gc.setFill(sun);
        gc.fillOval(cx - 220, groundY - 315, 440, 440);

        // Cổng Parabol ngược nắng hoàng hôn ấm áp
        gc.setStroke(Color.web("#FFFBEB"));
        gc.setLineWidth(14.0);
        gc.strokeArc(cx - 140, groundY - 190, 280, 350, 0, 180, ArcType.OPEN);
        gc.setStroke(Color.web("#B91C1C"));
        gc.setLineWidth(4.0);
        gc.strokeArc(cx - 128, groundY - 178, 256, 326, 0, 180, ArcType.OPEN);

        gc.setFill(Color.web("#334155"));
        gc.fillRect(x, groundY, w, y + h - groundY);

        // Minh Khôi mặc áo cử nhân cầm tấm bằng đỏ bước ra khỏi cổng, nhìn lại lần cuối
        drawGraduateCharacter(gc, cx + 65, groundY, t);
    }

    private static void renderOutro04TuanMessagePopup(GraphicsContext gc, double x, double y, double w, double h, double t) {
        renderOutro03ParabolSunsetGraduate(gc, x, y, w, h, t);
        gc.setFill(Color.rgb(9, 13, 26, 0.58));
        gc.fillRect(x, y, w, h);

        double phoneW = 480.0;
        double phoneH = 252.0;
        double phoneX = x + (w - phoneW) * 0.5;
        double phoneY = y + (h - phoneH) * 0.5;

        gc.setFill(Color.rgb(10, 15, 30, 0.95));
        gc.fillRoundRect(phoneX, phoneY, phoneW, phoneH, 16, 16);
        gc.setStroke(Color.web("#FACC15"));
        gc.setLineWidth(2.2);
        gc.strokeRoundRect(phoneX, phoneY, phoneW, phoneH, 16, 16);

        gc.setTextAlign(TextAlignment.LEFT);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        gc.setFill(Color.web("#4ADE80"));
        gc.fillText("● TUẤN (BẠN THÂN K69)  •  VỪA XONG", phoneX + 24, phoneY + 30);

        gc.setFill(Color.web("#1E293B"));
        gc.fillRoundRect(phoneX + 22, phoneY + 48, 345, 62, 12, 12);
        gc.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 14.5));
        gc.setFill(Color.web("#F8FAFC"));
        gc.fillText("Ê, tốt nghiệp rồi. Quán trà đá đủ cả Linh", phoneX + 36, phoneY + 72);
        gc.fillText("với Nam rồi đấy. Giờ đi đâu tiếp?", phoneX + 36, phoneY + 94);

        gc.setFill(Color.web("#14532D"));
        gc.fillRoundRect(phoneX + 112, phoneY + 124, 346, 62, 12, 12);
        gc.setStroke(Color.web("#4ADE80"));
        gc.setLineWidth(1.2);
        gc.strokeRoundRect(phoneX + 112, phoneY + 124, 346, 62, 12, 12);
        gc.setFill(Color.web("#FEF9C3"));
        gc.fillText("Không biết. Nhưng lần này, tao không", phoneX + 126, phoneY + 148);
        gc.fillText("còn sợ bắt đầu lại nữa.", phoneX + 126, phoneY + 170);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 14));
        gc.setFill(Color.web("#FACC15"));
        gc.fillText("HUSTler • THE LAST SEMESTER", phoneX + phoneW * 0.5, phoneY + 224);
    }

    private static void renderOutro05GroupPhotoTheEnd(GraphicsContext gc, double x, double y, double w, double h, double t) {
        LinearGradient bg = new LinearGradient(0, y, 0, y + h, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#0F172A")),
                new Stop(1.0, Color.web("#1E1B4B")));
        gc.setFill(bg);
        gc.fillRect(x, y, w, h);

        // Khung ảnh kỷ niệm Polaroid lớn ở trung tâm
        double frameW = 540.0;
        double frameH = h - 38.0;
        double fx = x + (w - frameW) * 0.5;
        double fy = y + 18.0;

        gc.setFill(Color.web("#F8FAFC"));
        gc.fillRoundRect(fx, fy, frameW, frameH, 8, 8);

        double photoX = fx + 18;
        double photoY = fy + 18;
        double photoW = frameW - 36;
        double photoH = frameH - 72;

        LinearGradient photoSky = new LinearGradient(0, photoY, 0, photoY + photoH, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#38BDF8")),
                new Stop(0.65, Color.web("#FDE68A")),
                new Stop(1.0, Color.web("#CBD5E1")));
        gc.setFill(photoSky);
        gc.fillRect(photoX, photoY, photoW, photoH);

        double cx = photoX + photoW * 0.5;
        double floorY = photoY + photoH - 18;
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(10.0);
        gc.strokeArc(cx - 110, floorY - 140, 220, 240, 0, 180, ArcType.OPEN);

        // Cả 5 người: Nam, Tuấn, Minh Khôi (áo cử nhân ở giữa!), Linh, Thầy Hướng Dẫn
        drawStudentCharacter(gc, cx - 170, floorY, Color.web("#0F766E"), Color.web("#1E293B"), false, false, t);
        drawStudentCharacter(gc, cx - 95, floorY, Color.web("#0284C7"), Color.web("#1E293B"), false, false, t + 0.3);
        drawGraduateCharacter(gc, cx - 22, floorY, t);
        drawStudentCharacter(gc, cx + 62, floorY, Color.web("#7C3AED"), Color.web("#1E293B"), true, false, t + 0.6);
        drawStudentCharacter(gc, cx + 136, floorY, Color.web("#1E3A8A"), Color.web("#0F172A"), false, false, t + 0.9);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 19));
        gc.setFill(Color.web("#0F172A"));
        gc.fillText("THE END  •  HUSTler: THE LAST SEMESTER (5 NĂM BÁCH KHOA)", cx, fy + frameH - 22);
    }

    // -------------------------------------------------------------------------
    // SHARED DRAWING HELPERS
    // -------------------------------------------------------------------------
    private static void drawCloud(GraphicsContext gc, double cx, double cy, double scale) {
        gc.fillOval(cx, cy, 56 * scale, 26 * scale);
        gc.fillOval(cx + 18 * scale, cy - 10 * scale, 48 * scale, 28 * scale);
        gc.fillOval(cx + 42 * scale, cy + 2 * scale, 44 * scale, 22 * scale);
    }

    private static void drawDreamBubble(GraphicsContext gc, double cx, double cy, String label, Color accent) {
        gc.setFill(Color.rgb(255, 255, 255, 0.90));
        gc.fillRoundRect(cx - 92, cy - 26, 184, 52, 24, 24);
        gc.setStroke(accent);
        gc.setLineWidth(2.4);
        gc.strokeRoundRect(cx - 92, cy - 26, 184, 52, 24, 24);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        gc.setFill(accent);
        gc.fillText("✦ " + label, cx, cy + 5);
    }

    private static void drawFaintPeerBadge(GraphicsContext gc, double cx, double cy, String text) {
        Font badgeFont = Font.font("Segoe UI", FontWeight.BOLD, 12.5);
        double badgeW = Math.max(190.0, StoryCutsceneRenderer.measureTextWidth(text, badgeFont) + 32.0);
        gc.setFill(Color.rgb(30, 58, 138, 0.45));
        gc.fillRoundRect(cx - badgeW * 0.5, cy - 18, badgeW, 34, 10, 10);
        gc.setStroke(Color.rgb(125, 211, 252, 0.45));
        gc.setLineWidth(1.2);
        gc.strokeRoundRect(cx - badgeW * 0.5, cy - 18, badgeW, 34, 10, 10);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(badgeFont);
        gc.setFill(Color.rgb(186, 230, 253, 0.85));
        gc.fillText(text, cx, cy + 4, badgeW - 18.0);
    }

    private static void drawStudentCharacter(
            GraphicsContext gc, double x, double floorY, Color shirt, Color pants,
            boolean longHair, boolean backView, double t) {
        double b = Math.sin(t * 2.4) * 1.2;
        gc.setFill(Color.rgb(15, 23, 42, 0.25));
        gc.fillOval(x + 2, floorY - 4, 34, 8);

        gc.setFill(pants);
        gc.fillRoundRect(x + 8, floorY - 26, 9, 26, 3, 3);
        gc.fillRoundRect(x + 21, floorY - 26, 9, 26, 3, 3);

        gc.setFill(shirt);
        gc.fillRoundRect(x + 4, floorY - 56 + b, 30, 34, 8, 8);

        gc.setFill(Color.web("#FDE68A"));
        gc.fillOval(x + 7, floorY - 82 + b, 24, 25);

        gc.setFill(Color.web("#1E293B"));
        if (backView) {
            gc.fillOval(x + 6, floorY - 83 + b, 26, 24);
        } else {
            gc.fillArc(x + 6, floorY - 84 + b, 26, 20, 0, 180, ArcType.ROUND);
            if (longHair) {
                gc.fillRect(x + 5, floorY - 74 + b, 5, 22);
                gc.fillRect(x + 28, floorY - 74 + b, 5, 22);
            }
            gc.fillOval(x + 13, floorY - 71 + b, 3, 3.2);
            gc.fillOval(x + 22, floorY - 71 + b, 3, 3.2);
        }
    }

    /** Vẽ Minh Khôi trong bộ lễ phục cử nhân xanh Bách Khoa, mũ tốt nghiệp và tấm bằng đỏ. */
    private static void drawGraduateCharacter(GraphicsContext gc, double x, double floorY, double t) {
        double b = Math.sin(t * 2.4) * 1.2;
        gc.setFill(Color.rgb(15, 23, 42, 0.30));
        gc.fillOval(x + 2, floorY - 4, 40, 8);

        // Áo choàng cử nhân xanh đậm + dải vàng đỏ HUST
        gc.setFill(Color.web("#1E3A8A"));
        gc.fillPolygon(
                new double[]{x + 6, x + 36, x + 42, x},
                new double[]{floorY - 58 + b, floorY - 58 + b, floorY - 2, floorY - 2},
                4
        );
        gc.setFill(Color.web("#DC2626"));
        gc.fillPolygon(new double[]{x + 15, x + 27, x + 21}, new double[]{floorY - 58 + b, floorY - 58 + b, floorY - 36 + b}, 3);
        gc.setStroke(Color.web("#FACC15"));
        gc.setLineWidth(2.0);
        gc.strokeLine(x + 15, floorY - 58 + b, x + 21, floorY - 36 + b);
        gc.strokeLine(x + 27, floorY - 58 + b, x + 21, floorY - 36 + b);

        // Đầu & nụ cười
        gc.setFill(Color.web("#FDE68A"));
        gc.fillOval(x + 9, floorY - 84 + b, 24, 25);
        gc.setFill(Color.web("#0F172A"));
        gc.fillOval(x + 15, floorY - 73 + b, 3, 3);
        gc.fillOval(x + 24, floorY - 73 + b, 3, 3);

        // Mũ cử nhân + tua rua vàng
        gc.setFill(Color.web("#0F172A"));
        gc.fillPolygon(
                new double[]{x + 21, x + 42, x + 21, x},
                new double[]{floorY - 94 + b, floorY - 85 + b, floorY - 78 + b, floorY - 85 + b},
                4
        );
        gc.setStroke(Color.web("#FACC15"));
        gc.setLineWidth(2.0);
        gc.strokeLine(x + 36, floorY - 84 + b, x + 39, floorY - 70 + b);

        // Tấm bằng tốt nghiệp bìa đỏ cầm tay
        gc.setFill(Color.web("#DC2626"));
        gc.fillRoundRect(x + 31, floorY - 46 + b, 15, 20, 3, 3);
        gc.setStroke(Color.web("#FACC15"));
        gc.setLineWidth(1.4);
        gc.strokeRoundRect(x + 31, floorY - 46 + b, 15, 20, 3, 3);
    }

    private static boolean drawCustomImageIfExists(GraphicsContext gc, String key, double x, double y, double w, double h) {
        if (CUTSCENE_IMAGE_CACHE.containsKey(key)) {
            Image cached = CUTSCENE_IMAGE_CACHE.get(key);
            if (cached != null) {
                gc.drawImage(cached, x, y, w, h);
                return true;
            }
            return false;
        }
        String[] exts = {".png", ".webp", ".jpg", ".jpeg"};
        for (String ext : exts) {
            try (InputStream is = LastSemesterCutsceneRenderer.class.getResourceAsStream("/images/cutscenes/" + key + ext)) {
                if (is != null) {
                    Image img = new Image(is);
                    if (!img.isError() && img.getWidth() > 0 && img.getHeight() > 0) {
                        CUTSCENE_IMAGE_CACHE.put(key, img);
                        gc.drawImage(img, x, y, w, h);
                        return true;
                    }
                }
            } catch (Exception ignored) {
            }
        }
        CUTSCENE_IMAGE_CACHE.put(key, null);
        return false;
    }
}
