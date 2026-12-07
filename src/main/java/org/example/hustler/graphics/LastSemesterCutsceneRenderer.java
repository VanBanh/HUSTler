package org.example.hustler.graphics;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Bộ vẽ minh họa cắt cảnh chất lượng cao cho cốt truyện "HUSTler: Học Kỳ Cuối (The Last Semester)".
 * Đồng bộ phong cách pixel-art + kiến trúc Bách Khoa chi tiết với StoryCutsceneRenderer (Game Over).
 */
public final class LastSemesterCutsceneRenderer {
    private static final Map<String, Image> CUTSCENE_IMAGE_CACHE = new HashMap<>();
    private static WritableImage minhGraduateSprite;
    private static WritableImage minhFreshmanSprite;
    private static WritableImage advisorRightSprite;

    private LastSemesterCutsceneRenderer() {
    }

    // =========================================================================
    // 5 CẢNH INTRO — TỪ NGÀY NHẬP HỌC TUỔI 18 ĐẾN LỜI HỨA 5 NĂM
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
        applyVignette(gc, x, y, w, h, 0.28);
    }

    // =========================================================================
    // 5 CẢNH CHUYỂN CHƯƠNG — BƯỚC NGOẶT TỪNG NĂM HỌC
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
        applyVignette(gc, x, y, w, h, 0.32);
    }

    // =========================================================================
    // 5 CẢNH OUTRO — THE LAST DAY
    // =========================================================================
    public static void renderOutroScene(GraphicsContext gc, int index, double x, double y, double w, double h, double t) {
        String key = "outro_0" + (index + 1);
        if (drawCustomImageIfExists(gc, key, x, y, w, h)) return;
        switch (index) {
            case 0 -> renderOutro01MemoryMirrorReflection(gc, x, y, w, h, t);
            case 1 -> renderOutro02GraduationStageGown(gc, x, y, w, h, t);
            case 2 -> renderOutro03ParabolSunsetGraduate(gc, x, y, w, h, t);
            case 3 -> renderOutro04TuanMessagePopup(gc, x, y, w, h, t);
            default -> renderOutro05GroupPhotoTheEnd(gc, x, y, w, h, t);
        }
        applyVignette(gc, x, y, w, h, 0.24);
    }

    // -------------------------------------------------------------------------
    // INTRO SCENES
    // -------------------------------------------------------------------------
    private static void renderIntro01AdmissionDayParabol(GraphicsContext gc, double x, double y, double w, double h, double t) {
        double groundY = y + h * 0.76;

        // Bầu trời nắng thu tháng 9 trong xanh
        LinearGradient sky = new LinearGradient(0, y, 0, groundY, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#0284C7")),
                new Stop(0.55, Color.web("#7DD3FC")),
                new Stop(1.0, Color.web("#FEF3C7")));
        gc.setFill(sky);
        gc.fillRect(x, y, w, groundY - y);

        double sunX = x + w * 0.82;
        double sunY = y + h * 0.19;
        RadialGradient sun = new RadialGradient(0, 0, sunX, sunY, 175, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, rgba(255, 251, 235, 0.96)),
                new Stop(0.38, rgba(253, 224, 71, 0.50)),
                new Stop(1.0, Color.TRANSPARENT));
        gc.setFill(sun);
        gc.fillOval(sunX - 175, sunY - 175, 350, 350);

        // Tia nắng sớm chiếu chéo
        gc.setFill(rgba(254, 249, 195, 0.12));
        gc.fillPolygon(new double[]{sunX, x + w * 0.22, x + w * 0.44}, new double[]{sunY, groundY, groundY}, 3);

        // Mây trắng trôi nhẹ
        gc.setFill(rgba(255, 255, 255, 0.85));
        double cloudShift = (t * 10.0) % (w + 220.0);
        drawCloud(gc, x + ((110 + cloudShift) % (w + 200)) - 100, y + h * 0.14, 1.05);
        drawCloud(gc, x + ((480 + cloudShift * 0.75) % (w + 200)) - 100, y + h * 0.10, 0.85);

        // Dãy nhà C1 cổ điển phía sau với mái ngói đỏ & hệ cột trắng
        drawBuildingC1Backdrop(gc, x + w * 0.50, groundY - h * 0.34, w * 0.68, groundY);

        // Hàng cây cổ thụ & đèn đường khuôn viên
        drawRealisticTree(gc, x + w * 0.07, groundY, 1.05);
        drawRealisticTree(gc, x + w * 0.21, groundY, 0.82);
        drawRealisticTree(gc, x + w * 0.79, groundY, 0.85);
        drawRealisticTree(gc, x + w * 0.93, groundY, 1.08);
        drawCampusStreetLamp(gc, x + w * 0.14, groundY, h * 0.40);
        drawCampusStreetLamp(gc, x + w * 0.86, groundY, h * 0.40);

        // Cổng Parabol Bách Khoa chuẩn hình học parabol + chân đế + hàng rào + bia đá
        double archCx = x + w * 0.50;
        double archTopY = y + h * 0.14;
        double halfSpan = w * 0.175;
        drawParabolGateArchitecture(gc, x, w, archCx, archTopY, groundY, halfSpan, true);

        // Vỉa hè lát gạch đỏ-xám & đường Giải Phóng phía trước
        drawCampusSidewalkAndRoad(gc, x, y, w, h, groundY, archCx - halfSpan, archCx + halfSpan);

        // Minh Khôi tuổi 18 đứng ngước nhìn Cổng Parabol, tay cầm giấy báo trúng tuyển
        WritableImage freshman = getMinhFreshmanSprite();
        double scale = 1.92;
        double sw = freshman.getWidth() * scale;
        double sh = freshman.getHeight() * scale;
        double heroX = archCx - sw * 0.5 - 12;
        double heroY = groundY + 4 - sh;
        gc.setFill(rgba(15, 23, 42, 0.28));
        gc.fillOval(heroX + 4, groundY + 1, sw - 8, 8);
        drawPixelSprite(gc, freshman, heroX, heroY, scale);

        // Băng rôn chào tân sinh viên treo trên cổng
        gc.setFill(Color.web("#991B1B"));
        gc.fillRoundRect(archCx - 124, archTopY - 26, 248, 22, 5, 5);
        gc.setStroke(Color.web("#FACC15"));
        gc.setLineWidth(1.5);
        gc.strokeRoundRect(archCx - 124, archTopY - 26, 248, 22, 5, 5);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11));
        gc.setFill(Color.web("#FEF08A"));
        gc.fillText("CHÀO TÂN SINH VIÊN • ĐHBK HÀ NỘI", archCx, archTopY - 11);

        // Lá vàng mùa thu rơi nhẹ
        for (int i = 0; i < 12; i++) {
            double lx = x + ((i * 89.0 + t * 24.0 + Math.sin(t + i) * 14.0) % w + w) % w;
            double ly = y + ((i * 47.0 + t * 20.0) % (groundY - y));
            gc.setFill(rgba(251, 191, 36, 0.80));
            gc.fillOval(lx, ly, 6.5, 3.2);
        }
    }

    private static void renderIntro02PinkDreamFriends(GraphicsContext gc, double x, double y, double w, double h, double t) {
        double groundY = y + h * 0.77;

        // Nền quảng trường Tạ Quang Bửu nắng vàng ấm áp
        LinearGradient sky = new LinearGradient(0, y, 0, groundY, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#38BDF8")),
                new Stop(0.55, Color.web("#FDE68A")),
                new Stop(1.0, Color.web("#FED7AA")));
        gc.setFill(sky);
        gc.fillRect(x, y, w, groundY - y);

        // Tòa thư viện Tạ Quang Bửu làm nền phía sau
        drawTaQuangBuuBackdrop(gc, x + w * 0.50, y + h * 0.14, w * 0.56, groundY, false);
        drawRealisticTree(gc, x + w * 0.08, groundY, 1.0);
        drawRealisticTree(gc, x + w * 0.92, groundY, 1.0);
        drawStoneBench(gc, x + w * 0.12, groundY);
        drawStoneBench(gc, x + w * 0.82, groundY);

        // Sân gạch quảng trường
        gc.setFill(Color.web("#CBD5E1"));
        gc.fillRect(x, groundY, w, y + h - groundY);
        gc.setStroke(Color.web("#94A3B8"));
        gc.setLineWidth(1.2);
        for (double gx = x + 32; gx < x + w; gx += 64) {
            gc.strokeLine(gx, groundY, gx - 16, y + h);
        }

        // 3 biểu tượng ước mơ bay bổng phía trên (Laptop Code, Cúp Vô Địch, Mũ Kỹ Sư)
        double bob = Math.sin(t * 2.2) * 4.5;
        drawIllustratedDreamMedallion(gc, x + w * 0.25, y + h * 0.22 + bob, 0, "DỰ ÁN CÔNG NGHỆ", Color.web("#0284C7"));
        drawIllustratedDreamMedallion(gc, x + w * 0.50, y + h * 0.17 - bob, 1, "CÚP & THÀNH TÍCH", Color.web("#D97706"));
        drawIllustratedDreamMedallion(gc, x + w * 0.75, y + h * 0.22 + bob, 2, "KỸ SƯ BÁCH KHOA", Color.web("#DC2626"));

        // 4 người bạn đứng cùng nhau (Tuấn, Minh Khôi áo đỏ HUST, Linh, Nam)
        double cx = x + w * 0.50;
        drawFriendCharacter(gc, cx - 155, groundY, Color.web("#0284C7"), false, "TUẤN", t);
        WritableImage minhFront = StoryCutsceneRenderer.getMinhFrontSprite();
        double mScale = 1.72;
        double mw = minhFront.getWidth() * mScale;
        double mh = minhFront.getHeight() * mScale;
        gc.setFill(rgba(15, 23, 42, 0.28));
        gc.fillOval(cx - 58, groundY - 3, mw, 8);
        drawPixelSprite(gc, minhFront, cx - 58, groundY - mh + 2, mScale);
        drawNameTag(gc, cx - 58 + mw * 0.5, groundY + 18, "MINH KHÔI", true);

        drawFriendCharacter(gc, cx + 48, groundY, Color.web("#7C3AED"), true, "LINH", t + 0.8);
        drawFriendCharacter(gc, cx + 148, groundY, Color.web("#0F766E"), false, "NAM", t + 1.4);
    }

    private static void renderIntro03FiveYearsMontage(GraphicsContext gc, double x, double y, double w, double h, double t) {
        gc.setFill(Color.web("#060A14"));
        gc.fillRect(x, y, w, h);

        double pad = 18.0;
        double gap = 12.0;
        double colW = (w - pad * 2 - gap * 3) / 4.0;
        double colH = h - pad * 2;

        String[] years = {"NĂM 1 • KHỞI ĐẦU", "NĂM 2 • ÁP LỰC", "NĂM 3 • SỤP ĐỔ", "NĂM 4–5 • HỒI SINH"};
        String[] subtitles = {"Cổng Parabol nắng thu", "Đêm trắng Thư viện TQB", "Cơn mưa Sân vận động", "Nắng chiều C1 & B1"};

        for (int i = 0; i < 4; i++) {
            double cx = x + pad + i * (colW + gap);
            double cy = y + pad;
            double floorY = cy + colH * 0.76;

            gc.save();
            gc.beginPath();
            gc.rect(cx, cy, colW, colH);
            gc.clip();

            // Vẽ khung cảnh thu nhỏ thực sự cho từng giai đoạn
            if (i == 0) {
                LinearGradient g = new LinearGradient(0, cy, 0, floorY, false, CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#0284C7")), new Stop(1, Color.web("#FEF08A")));
                gc.setFill(g);
                gc.fillRect(cx, cy, colW, floorY - cy);
                gc.setFill(Color.web("#CBD5E1"));
                gc.fillRect(cx, floorY, colW, cy + colH - floorY);
                gc.setStroke(Color.WHITE);
                gc.setLineWidth(7.0);
                strokeParabolCurve(gc, cx + colW * 0.5, cy + colH * 0.28, floorY, colW * 0.34);
                drawPixelSprite(gc, getMinhFreshmanSprite(), cx + colW * 0.5 - 22, floorY - 64, 1.3);
            } else if (i == 1) {
                LinearGradient g = new LinearGradient(0, cy, 0, floorY, false, CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#090D1E")), new Stop(1, Color.web("#1E3A8A")));
                gc.setFill(g);
                gc.fillRect(cx, cy, colW, floorY - cy);
                gc.setFill(Color.web("#1E293B"));
                gc.fillRect(cx, floorY, colW, cy + colH - floorY);
                // Đồng hồ 02:30 đỏ & chồng sách
                gc.setFill(Color.web("#0F172A"));
                gc.fillRoundRect(cx + colW * 0.5 - 46, cy + 54, 92, 30, 6, 6);
                gc.setStroke(Color.web("#EF4444"));
                gc.setLineWidth(1.6);
                gc.strokeRoundRect(cx + colW * 0.5 - 46, cy + 54, 92, 30, 6, 6);
                gc.setTextAlign(TextAlignment.CENTER);
                gc.setFont(Font.font("Consolas", FontWeight.BOLD, 16));
                gc.setFill(Color.web("#F87171"));
                gc.fillText("02:30 AM", cx + colW * 0.5, cy + 74);
                drawPixelSprite(gc, StoryCutsceneRenderer.getMinhSittingSprite(), cx + colW * 0.5 - 24, floorY - 64, 1.3);
            } else if (i == 2) {
                LinearGradient g = new LinearGradient(0, cy, 0, floorY, false, CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#05070F")), new Stop(1, Color.web("#2E1065")));
                gc.setFill(g);
                gc.fillRect(cx, cy, colW, floorY - cy);
                gc.setFill(Color.web("#181320"));
                gc.fillRect(cx, floorY, colW, cy + colH - floorY);
                // Mưa chéo & Minh gục ngã
                gc.setStroke(rgba(148, 197, 255, 0.55));
                gc.setLineWidth(1.3);
                for (int r = 0; r < 18; r++) {
                    double rx = cx + ((r * 19.0 - t * 90.0) % colW + colW) % colW;
                    double ry = cy + ((r * 27.0 + t * 280.0) % (floorY - cy));
                    gc.strokeLine(rx, ry, rx - 4, ry + 12);
                }
                drawPixelSprite(gc, StoryCutsceneRenderer.getMinhExhaustedSprite(), cx + colW * 0.5 - 35, floorY - 30, 1.3);
            } else {
                LinearGradient g = new LinearGradient(0, cy, 0, floorY, false, CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#1E3A8A")), new Stop(0.55, Color.web("#EA580C")), new Stop(1, Color.web("#FEF08A")));
                gc.setFill(g);
                gc.fillRect(cx, cy, colW, floorY - cy);
                gc.setFill(Color.web("#334155"));
                gc.fillRect(cx, floorY, colW, cy + colH - floorY);
                drawPixelSprite(gc, StoryCutsceneRenderer.getMinhStandingSprite(), cx + colW * 0.5 - 22, floorY - 64, 1.3);
            }

            // Thanh nhãn trên & dưới mỗi panel
            gc.setFill(rgba(6, 10, 20, 0.82));
            gc.fillRect(cx, cy, colW, 34);
            gc.fillRect(cx, cy + colH - 36, colW, 36);

            gc.setTextAlign(TextAlignment.CENTER);
            gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12.5));
            gc.setFill(Color.web("#FACC15"));
            gc.fillText(years[i], cx + colW * 0.5, cy + 22);

            gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
            gc.setFill(Color.web("#F8FAFC"));
            gc.fillText(subtitles[i], cx + colW * 0.5, cy + colH - 14);
            gc.restore();

            double pulse = 0.65 + 0.35 * Math.sin(t * 2.5 - i * 0.8);
            gc.setStroke(rgba(250, 204, 21, pulse));
            gc.setLineWidth(2.0);
            gc.strokeRoundRect(cx, cy, colW, colH, 8, 8);
        }
    }

    private static void renderIntro04AbstractPressureBosses(GraphicsContext gc, double x, double y, double w, double h, double t) {
        double floorY = y + h * 0.80;
        LinearGradient bg = new LinearGradient(0, y, 0, floorY, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#06040E")),
                new Stop(0.55, Color.web("#1A0B2E")),
                new Stop(1.0, Color.web("#2B0918")));
        gc.setFill(bg);
        gc.fillRect(x, y, w, floorY - y);

        // Sàn gạch tối phản chiếu ánh đỏ-tím
        gc.setFill(Color.web("#0F1220"));
        gc.fillRect(x, floorY, w, y + h - floorY);
        gc.setStroke(Color.web("#1E293B"));
        gc.setLineWidth(1.2);
        for (double gx = x + 30; gx < x + w; gx += 60) {
            gc.strokeLine(gx, floorY, gx - 18, y + h);
        }

        // Minh Khôi đứng vững ở trung tâm đối mặt 4 thực thể áp lực
        WritableImage minhFront = StoryCutsceneRenderer.getMinhFrontSprite();
        double scale = 1.85;
        double sw = minhFront.getWidth() * scale;
        double sh = minhFront.getHeight() * scale;
        double heroX = x + w * 0.50 - sw * 0.5;
        double heroY = floorY - sh + 2;
        RadialGradient heroAura = new RadialGradient(0, 0, x + w * 0.50, heroY + sh * 0.5, 95, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, rgba(250, 204, 21, 0.28)),
                new Stop(1.0, Color.TRANSPARENT));
        gc.setFill(heroAura);
        gc.fillOval(x + w * 0.50 - 95, heroY + sh * 0.5 - 95, 190, 190);
        drawPixelSprite(gc, minhFront, heroX, heroY, scale);

        // 4 thực thể Boss lơ lửng hình cung phía sau với tạo hình ma quái đặc trưng
        String[] bossNames = {"THE GATEKEEPER", "THE DEADLINE", "THE DOUBT", "THE PERFECTIONIST"};
        String[] tags = {"det(A) = 0", "00:00:01", "HOÀI NGHI", "99.9% ≠ 100%"};
        Color[] colors = {Color.web("#EF4444"), Color.web("#38BDF8"), Color.web("#A855F7"), Color.web("#14B8A6")};
        double[] bxRatio = {0.14, 0.33, 0.67, 0.86};
        double[] byRatio = {0.36, 0.24, 0.24, 0.36};

        for (int i = 0; i < 4; i++) {
            double bx = x + w * bxRatio[i];
            double by = y + h * byRatio[i] + Math.sin(t * 2.4 + i * 1.3) * 7.0;

            // Tia nối áp lực hướng về Minh Khôi
            gc.setStroke(colors[i].deriveColor(0, 1, 1, 0.22));
            gc.setLineWidth(1.5);
            gc.strokeLine(bx, by + 26, x + w * 0.50, heroY + 24);

            RadialGradient aura = new RadialGradient(0, 0, bx, by, 58, false, CycleMethod.NO_CYCLE,
                    new Stop(0.0, colors[i].deriveColor(0, 1, 1, 0.42)),
                    new Stop(1.0, Color.TRANSPARENT));
            gc.setFill(aura);
            gc.fillOval(bx - 58, by - 58, 116, 116);

            // Hình bóng thực thể có sừng/cánh năng lượng
            gc.setFill(Color.web("#0B1021"));
            gc.fillPolygon(new double[]{bx, bx + 34, bx + 24, bx - 24, bx - 34},
                    new double[]{by - 34, by - 8, by + 28, by + 28, by - 8}, 5);
            gc.setStroke(colors[i]);
            gc.setLineWidth(2.2);
            gc.strokePolygon(new double[]{bx, bx + 34, bx + 24, bx - 24, bx - 34},
                    new double[]{by - 34, by - 8, by + 28, by + 28, by - 8}, 5);

            // Đôi mắt phát sáng
            gc.setFill(colors[i]);
            gc.fillOval(bx - 12, by - 8, 7, 4);
            gc.fillOval(bx + 5, by - 8, 7, 4);

            gc.setTextAlign(TextAlignment.CENTER);
            gc.setFont(Font.font("Consolas", FontWeight.BOLD, 11.5));
            gc.setFill(colors[i]);
            gc.fillText(tags[i], bx, by + 16);

            gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11.5));
            gc.setFill(Color.web("#F8FAFC"));
            gc.fillText(bossNames[i], bx, by + 46);
        }
    }

    private static void renderIntro05PromiseBeforeB1(GraphicsContext gc, double x, double y, double w, double h, double t) {
        double groundY = y + h * 0.78;
        LinearGradient sky = new LinearGradient(0, y, 0, groundY, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#090E24")),
                new Stop(0.55, Color.web("#311042")),
                new Stop(1.0, Color.web("#B45309")));
        gc.setFill(sky);
        gc.fillRect(x, y, w, groundY - y);
        drawSmoothStars(gc, x, y, w, h * 0.36, 26);

        double cx = x + w * 0.50;
        // Mặt tiền Tòa nhà B1 rực sáng phía cuối con đường
        drawBuildingB1Backdrop(gc, cx, y + h * 0.14, w * 0.52, groundY, t);
        drawRealisticTree(gc, x + w * 0.08, groundY, 1.04);
        drawRealisticTree(gc, x + w * 0.92, groundY, 1.04);
        drawCampusStreetLamp(gc, x + w * 0.22, groundY, h * 0.36);
        drawCampusStreetLamp(gc, x + w * 0.78, groundY, h * 0.36);

        // Con đường lát đá dẫn thẳng tới sảnh B1
        gc.setFill(Color.web("#1E293B"));
        gc.fillRect(x, groundY, w, y + h - groundY);
        gc.setFill(Color.web("#334155"));
        gc.fillPolygon(new double[]{cx - 80, cx + 80, cx + 250, cx - 250},
                new double[]{groundY, groundY, y + h, y + h}, 4);
        gc.setStroke(Color.web("#FACC15"));
        gc.setLineWidth(2.2);
        gc.strokeLine(cx, groundY + 8, cx, y + h);

        // Minh Khôi đeo balo, áo đỏ HUST quay lưng bước thẳng về phía Tòa B1
        WritableImage minhBack = StoryCutsceneRenderer.getMinhBackSprite();
        double scale = 1.82;
        double sw = minhBack.getWidth() * scale;
        double sh = minhBack.getHeight() * scale;
        double heroX = cx - sw * 0.5;
        double heroY = groundY + 18 - sh;
        gc.setFill(rgba(5, 8, 17, 0.45));
        gc.fillOval(heroX + 4, groundY + 14, sw - 8, 9);
        drawPixelSprite(gc, minhBack, heroX, heroY, scale);
    }

    // -------------------------------------------------------------------------
    // CHAPTER TRANSITION SCENES
    // -------------------------------------------------------------------------
    private static void renderTransYear2PeerPressureDesk(GraphicsContext gc, double x, double y, double w, double h, double t) {
        double floorY = y + h * 0.77;
        // Phòng đọc Thư viện Tạ Quang Bửu lúc 23:30 đêm
        LinearGradient wall = new LinearGradient(0, y, 0, floorY, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#070D1F")),
                new Stop(1.0, Color.web("#172554")));
        gc.setFill(wall);
        gc.fillRect(x, y, w, floorY - y);

        // Cửa sổ đêm phía sau & ánh đèn huỳnh quang lạnh
        drawNightWindow(gc, x + w * 0.08, y + h * 0.14, w * 0.18, h * 0.34);
        drawNightWindow(gc, x + w * 0.74, y + h * 0.14, w * 0.18, h * 0.34);

        // Các bong bóng áp lực đồng trang lứa mờ ảo trên cao
        double drift = Math.sin(t * 1.8) * 5.0;
        drawFaintPeerBadge(gc, x + w * 0.24, y + h * 0.20 + drift, "★ HỌC BỔNG LOẠI A");
        drawFaintPeerBadge(gc, x + w * 0.50, y + h * 0.13 - drift * 0.7, "★ LAB NGHIÊN CỨU AI");
        drawFaintPeerBadge(gc, x + w * 0.76, y + h * 0.20 + drift, "★ THỰC TẬP SỚM");

        // Sàn thư viện
        gc.setFill(Color.web("#1E293B"));
        gc.fillRect(x, floorY, w, y + h - floorY);

        // Bàn học gỗ lớn ở trung tâm với chồng sách & laptop sáng xanh lạnh
        double tableX = x + w * 0.34;
        double tableW = w * 0.34;
        double tableY = floorY - h * 0.17;
        gc.setFill(Color.web("#451A03"));
        gc.fillRect(tableX + 16, tableY + 8, 9, floorY - tableY - 6);
        gc.fillRect(tableX + tableW - 25, tableY + 8, 9, floorY - tableY - 6);
        gc.setFill(Color.web("#92400E"));
        gc.fillRoundRect(tableX, tableY, tableW, 9, 4, 4);

        // Ghế & Minh Khôi ngồi học khuya (dùng sprite pixel-art chuẩn)
        double chairX = tableX - 36;
        gc.setFill(Color.web("#1E293B"));
        gc.fillRoundRect(chairX, tableY - 26, 9, 34, 3, 3);
        gc.fillRoundRect(chairX + 2, tableY + 4, 36, 6, 3, 3);
        gc.fillRect(chairX + 6, tableY + 10, 5, floorY - (tableY + 10));
        gc.fillRect(chairX + 26, tableY + 10, 5, floorY - (tableY + 10));

        WritableImage sitting = StoryCutsceneRenderer.getMinhSittingSprite();
        double scale = 1.92;
        drawPixelSprite(gc, sitting, chairX + 2, floorY - sitting.getHeight() * scale + 2, scale);

        // Chồng sách giáo trình & Laptop mở trên bàn
        gc.setFill(Color.web("#DC2626"));
        gc.fillRect(tableX + 24, tableY - 8, 42, 8);
        gc.setFill(Color.web("#0284C7"));
        gc.fillRect(tableX + 27, tableY - 15, 36, 7);
        gc.setFill(Color.web("#F8FAFC"));
        gc.fillRect(tableX + 29, tableY - 21, 32, 6);

        double lapX = tableX + 96;
        RadialGradient screenGlow = new RadialGradient(0, 0, lapX + 24, tableY - 18, 68, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, rgba(56, 189, 248, 0.42)),
                new Stop(1.0, Color.TRANSPARENT));
        gc.setFill(screenGlow);
        gc.fillOval(lapX - 44, tableY - 86, 136, 136);
        gc.setFill(Color.web("#334155"));
        gc.fillRect(lapX, tableY - 3, 44, 3);
        gc.fillPolygon(new double[]{lapX + 38, lapX + 48, lapX + 44, lapX + 34},
                new double[]{tableY - 30, tableY - 30, tableY - 2, tableY - 2}, 4);

        // Đồng hồ treo tường 23:30
        gc.setFill(Color.web("#090D16"));
        gc.fillRoundRect(x + w * 0.44, y + h * 0.25, 112, 36, 6, 6);
        gc.setStroke(Color.web("#38BDF8"));
        gc.setLineWidth(1.8);
        gc.strokeRoundRect(x + w * 0.44, y + h * 0.25, 112, 36, 6, 6);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 20));
        gc.setFill(Color.web("#7DD3FC"));
        gc.fillText("23:30", x + w * 0.44 + 56, y + h * 0.25 + 25);
    }

    private static void renderTransYear3FriendsSplitRain(GraphicsContext gc, double x, double y, double w, double h, double t) {
        double groundY = y + h * 0.77;
        LinearGradient sky = new LinearGradient(0, y, 0, groundY, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#040711")),
                new Stop(1.0, Color.web("#1E293B")));
        gc.setFill(sky);
        gc.fillRect(x, y, w, groundY - y);

        // Dàn đèn cao áp sân vận động Bách Khoa trong đêm mưa
        drawStadiumLightMast(gc, x + w * 0.16, groundY, h * 0.44);
        drawStadiumLightMast(gc, x + w * 0.84, groundY, h * 0.44);

        // Đường chạy điền kinh đỏ sẫm ướt mưa
        gc.setFill(Color.web("#450A0A"));
        gc.fillRect(x, groundY, w, y + h - groundY);
        gc.setStroke(rgba(248, 250, 252, 0.35));
        gc.setLineWidth(1.6);
        gc.strokeLine(x, groundY + 18, x + w, groundY + 18);

        // Hai người bạn rời đi về hai phía trong màn sương mưa
        gc.save();
        gc.setGlobalAlpha(0.55);
        drawFriendCharacter(gc, x + w * 0.14, groundY, Color.web("#0284C7"), false, "TUẤN", t);
        drawFriendCharacter(gc, x + w * 0.82, groundY, Color.web("#0F766E"), false, "NAM", t);
        gc.restore();

        // Minh Khôi ngồi cô độc trên băng ghế khán đài ở giữa
        double cx = x + w * 0.50;
        drawStoneBench(gc, cx - 42, groundY);
        WritableImage sitting = StoryCutsceneRenderer.getMinhSittingSprite();
        double scale = 1.82;
        drawPixelSprite(gc, sitting, cx - 24, groundY - sitting.getHeight() * scale - 6, scale);

        // Mưa đêm rơi chéo dày đặc
        gc.setStroke(rgba(148, 197, 255, 0.50));
        gc.setLineWidth(1.4);
        for (int i = 0; i < 90; i++) {
            double rx = x + ((i * 23.0 - t * 145.0) % w + w) % w;
            double ry = y + ((i * 31.0 + t * 460.0) % h);
            gc.strokeLine(rx, ry, rx - 5, ry + 16);
        }
    }

    private static void renderTransYear3KtxMirror(GraphicsContext gc, double x, double y, double w, double h, double t) {
        double floorY = y + h * 0.79;
        LinearGradient wall = new LinearGradient(0, y, 0, floorY, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#090717")),
                new Stop(0.65, Color.web("#170C2E")),
                new Stop(1.0, Color.web("#0D0B1A")));
        gc.setFill(wall);
        gc.fillRect(x, y, w, floorY - y);

        // Cửa sổ song sắt KTX nhìn ra đêm mưa
        drawNightWindow(gc, x + w * 0.08, y + h * 0.14, w * 0.16, h * 0.34);

        // Sàn gạch KTX
        gc.setFill(Color.web("#111827"));
        gc.fillRect(x, floorY, w, y + h - floorY);
        gc.setStroke(Color.web("#1E293B"));
        gc.setLineWidth(1.2);
        for (double gx = x + 32; gx < x + w; gx += 64) {
            gc.strokeLine(gx, floorY, gx - 14, y + h);
        }

        double cx = x + w * 0.50;
        // Bàn máy tính đặt chắc chắn trên sàn nhà
        double deskW = 240;
        double deskY = floorY - 56;
        gc.setFill(Color.web("#1E293B"));
        gc.fillRect(cx - deskW * 0.5 + 12, deskY + 8, 8, floorY - deskY - 8);
        gc.fillRect(cx + deskW * 0.5 - 20, deskY + 8, 8, floorY - deskY - 8);
        gc.setFill(Color.web("#334155"));
        gc.fillRoundRect(cx - deskW * 0.5, deskY, deskW, 8, 3, 3);

        // Màn hình máy tính đặt trên mặt bàn (không lơ lửng)
        double monW = 164;
        double monH = 92;
        double monY = deskY - monH - 12;
        gc.setFill(Color.web("#475569"));
        gc.fillRect(cx - 8, deskY - 12, 16, 12);
        gc.fillRect(cx - 24, deskY - 3, 48, 3);

        RadialGradient glow = new RadialGradient(0, 0, cx, monY + monH * 0.5, 190, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, rgba(168, 85, 247, 0.38 + 0.08 * Math.sin(t * 3.0))),
                new Stop(1.0, Color.TRANSPARENT));
        gc.setFill(glow);
        gc.fillOval(cx - 190, monY - 140, 380, 380);

        gc.setFill(Color.web("#090D1A"));
        gc.fillRoundRect(cx - monW * 0.5, monY, monW, monH, 6, 6);
        gc.setStroke(Color.web("#A855F7"));
        gc.setLineWidth(2.0);
        gc.strokeRoundRect(cx - monW * 0.5, monY, monW, monH, 6, 6);

        gc.setTextAlign(TextAlignment.LEFT);
        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 11));
        gc.setFill(Color.web("#F87171"));
        gc.fillText("> javac Future.java", cx - monW * 0.5 + 12, monY + 24);
        gc.fillText("ERR: DoubtOverflow", cx - monW * 0.5 + 12, monY + 42);
        gc.setFill(Color.web("#C084FC"));
        gc.fillText("while(true) doubt();", cx - monW * 0.5 + 12, monY + 60);

        // Minh Khôi (trái) đối diện Bản Ngã Hoài Nghi (phải - bóng tím mắt đỏ)
        WritableImage minhStand = StoryCutsceneRenderer.getMinhStandingSprite();
        double scale = 1.85;
        double sw = minhStand.getWidth() * scale;
        double sh = minhStand.getHeight() * scale;
        drawPixelSprite(gc, minhStand, cx - 185, floorY - sh + 2, scale);

        double rx = cx + 135;
        gc.setFill(Color.web("#1E1B4B"));
        gc.fillRoundRect(rx, floorY - sh + 12, sw * 0.85, sh - 12, 12, 12);
        gc.setStroke(Color.web("#A855F7"));
        gc.setLineWidth(1.8);
        gc.strokeRoundRect(rx, floorY - sh + 12, sw * 0.85, sh - 12, 12, 12);
        gc.setFill(Color.web("#EF4444"));
        gc.fillOval(rx + 12, floorY - sh + 26, 5, 5);
        gc.fillOval(rx + 24, floorY - sh + 26, 5, 5);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        gc.setFill(rgba(252, 165, 165, 0.80 + 0.20 * Math.sin(t * 3.0)));
        gc.fillText("\"Mày thực sự nghĩ mình có thể tốt nghiệp sao?\"", cx, y + h * 0.14);
    }

    private static void renderTransYear4ReunionSunlight(GraphicsContext gc, double x, double y, double w, double h, double t) {
        double groundY = y + h * 0.77;
        LinearGradient sky = new LinearGradient(0, y, 0, groundY, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#1E3A8A")),
                new Stop(0.45, Color.web("#EA580C")),
                new Stop(1.0, Color.web("#FEF08A")));
        gc.setFill(sky);
        gc.fillRect(x, y, w, groundY - y);

        // Tòa nhà C1 nắng chiều ấm áp
        drawBuildingC1Backdrop(gc, x + w * 0.50, groundY - h * 0.36, w * 0.72, groundY);
        drawRealisticTree(gc, x + w * 0.08, groundY, 1.02);
        drawRealisticTree(gc, x + w * 0.92, groundY, 1.02);

        // Sân gạch C1
        gc.setFill(Color.web("#CBD5E1"));
        gc.fillRect(x, groundY, w, y + h - groundY);

        // Tuấn, Minh Khôi (áo đỏ HUST), Linh tụ họp trước sân C1
        double cx = x + w * 0.50;
        drawFriendCharacter(gc, cx - 105, groundY, Color.web("#0284C7"), false, "TUẤN", t);
        WritableImage minhFront = StoryCutsceneRenderer.getMinhFrontSprite();
        double scale = 1.78;
        drawPixelSprite(gc, minhFront, cx - 28, groundY - minhFront.getHeight() * scale + 2, scale);
        drawFriendCharacter(gc, cx + 68, groundY, Color.web("#7C3AED"), true, "LINH", t + 0.6);

        gc.setFill(rgba(15, 23, 42, 0.88));
        gc.fillRoundRect(cx - 145, y + h * 0.11, 290, 34, 8, 8);
        gc.setStroke(Color.web("#FACC15"));
        gc.setLineWidth(1.5);
        gc.strokeRoundRect(cx - 145, y + h * 0.11, 290, 34, 8, 8);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        gc.setFill(Color.web("#FEF08A"));
        gc.fillText("★ DỰ ÁN NĂM TƯ — CÙNG ĐỨNG DẬY ★", cx, y + h * 0.11 + 22);
    }

    private static void renderTransYear5ThesisHallDoors(GraphicsContext gc, double x, double y, double w, double h, double t) {
        double floorY = y + h * 0.79;
        LinearGradient wall = new LinearGradient(0, y, 0, floorY, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#1E293B")),
                new Stop(0.55, Color.web("#451A03")),
                new Stop(1.0, Color.web("#92400E")));
        gc.setFill(wall);
        gc.fillRect(x, y, w, floorY - y);

        double cx = x + w * 0.50;
        // Cánh cửa gỗ đôi lớn Hội trường bảo vệ đồ án B1
        double doorW = 210;
        double doorH = 200;
        double doorY = floorY - doorH;
        RadialGradient doorGlow = new RadialGradient(0, 0, cx, doorY + doorH * 0.5, 220, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, rgba(254, 240, 138, 0.45)),
                new Stop(1.0, Color.TRANSPARENT));
        gc.setFill(doorGlow);
        gc.fillOval(cx - 220, doorY - 110, 440, 440);

        gc.setFill(Color.web("#451A03"));
        gc.fillRect(cx - doorW * 0.5 - 8, doorY - 8, doorW + 16, doorH + 8);
        gc.setFill(Color.web("#78350F"));
        gc.fillRect(cx - doorW * 0.5, doorY, doorW, doorH);
        gc.setFill(Color.web("#FEF08A"));
        gc.fillRect(cx - doorW * 0.5 + 16, doorY + 18, doorW * 0.36, doorH * 0.36);
        gc.fillRect(cx + doorW * 0.5 - 16 - doorW * 0.36, doorY + 18, doorW * 0.36, doorH * 0.36);
        gc.setStroke(Color.web("#FACC15"));
        gc.setLineWidth(2.4);
        gc.strokeLine(cx, doorY, cx, floorY);

        gc.setFill(Color.web("#991B1B"));
        gc.fillRoundRect(cx - 145, doorY - 38, 290, 26, 6, 6);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12.5));
        gc.setFill(Color.web("#FEF08A"));
        gc.fillText("HỘI TRƯỜNG BẢO VỆ ĐỒ ÁN • B1", cx, doorY - 21);

        // Sàn hành lang B1
        gc.setFill(Color.web("#CBD5E1"));
        gc.fillRect(x, floorY, w, y + h - floorY);

        // Hình bóng mờ cậu nhóc 18 tuổi phía sau đồng hành cùng Minh Khôi năm cuối
        gc.save();
        gc.setGlobalAlpha(0.36 + 0.10 * Math.sin(t * 2.0));
        WritableImage freshman = getMinhFreshmanSprite();
        double fScale = 1.75;
        drawPixelSprite(gc, freshman, cx - 112, floorY - freshman.getHeight() * fScale + 2, fScale);
        gc.restore();

        WritableImage minhStand = StoryCutsceneRenderer.getMinhStandingSprite();
        double scale = 1.88;
        drawPixelSprite(gc, minhStand, cx - 34, floorY - minhStand.getHeight() * scale + 2, scale);
    }

    // -------------------------------------------------------------------------
    // OUTRO SCENES — THE LAST DAY (5 CẢNH CHI TIẾT CAO)
    // -------------------------------------------------------------------------
    private static void renderOutro01MemoryMirrorReflection(GraphicsContext gc, double x, double y, double w, double h, double t) {
        double floorY = y + h * 0.78;
        // Hành lang tầng cao B1 lúc bình minh
        LinearGradient wall = new LinearGradient(0, y, 0, floorY, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#0B132B")),
                new Stop(0.55, Color.web("#1E293B")),
                new Stop(1.0, Color.web("#334155")));
        gc.setFill(wall);
        gc.fillRect(x, y, w, floorY - y);

        // Cửa kính lớn nhìn ra ánh bình minh vàng rực trên Cổng Parabol
        double winW = w * 0.44;
        double winH = h * 0.48;
        double winX = x + (w - winW) * 0.5;
        double winY = y + h * 0.11;
        LinearGradient dawnGlass = new LinearGradient(0, winY, 0, winY + winH, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#1D4ED8")),
                new Stop(0.52, Color.web("#F59E0B")),
                new Stop(1.0, Color.web("#FEF08A")));
        gc.setFill(dawnGlass);
        gc.fillRect(winX, winY, winW, winH);
        gc.setStroke(Color.web("#CBD5E1"));
        gc.setLineWidth(3.5);
        gc.strokeRect(winX, winY, winW, winH);
        gc.strokeLine(winX + winW * 0.5, winY, winX + winW * 0.5, winY + winH);

        // Sàn đá hành lang phản chiếu ánh nắng sớm
        gc.setFill(Color.web("#CBD5E1"));
        gc.fillRect(x, floorY, w, y + h - floorY);
        gc.setFill(rgba(254, 240, 138, 0.22));
        gc.fillPolygon(new double[]{winX, winX + winW, winX + winW + 60, winX - 60},
                new double[]{winY + winH, winY + winH, y + h, y + h}, 4);

        // Bên trái: hình bóng ký ức Minh Khôi tuổi 18 cầm giấy báo trúng tuyển
        gc.save();
        gc.setGlobalAlpha(0.55 + 0.12 * Math.sin(t * 2.0));
        WritableImage freshman = getMinhFreshmanSprite();
        double fScale = 1.85;
        drawPixelSprite(gc, freshman, winX + 46, floorY - freshman.getHeight() * fScale + 2, fScale);
        gc.restore();

        // Bên phải: Minh Khôi năm cuối trong bộ lễ phục cử nhân Bách Khoa nhìn lại chặng đường 5 năm
        WritableImage grad = getMinhGraduateSprite();
        double gScale = 1.92;
        drawPixelSprite(gc, grad, winX + winW - 110, floorY - grad.getHeight() * gScale + 2, gScale);

        // Hạt ánh sáng bình minh bay lên
        for (int i = 0; i < 24; i++) {
            double p = frac01(t * 0.45 + i * 0.17);
            double px = x + w * 0.15 + ((i * 53) % Math.max(1, (int) (w * 0.70)));
            double py = floorY - p * (h * 0.65);
            gc.setFill(rgba(254, 249, 195, (1.0 - p) * 0.85));
            gc.fillOval(px, py, 3.0, 3.0);
        }
    }

    private static void renderOutro02GraduationStageGown(GraphicsContext gc, double x, double y, double w, double h, double t) {
        double stageY = y + h * 0.77;

        // Phông nền Hội trường C2 Lễ Tốt Nghiệp sang trọng (đỏ đô & vàng kim HUST)
        LinearGradient bg = new LinearGradient(0, y, 0, stageY, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#2B0909")),
                new Stop(0.55, Color.web("#7F1D1D")),
                new Stop(1.0, Color.web("#991B1B")));
        gc.setFill(bg);
        gc.fillRect(x, y, w, stageY - y);

        // Rèm nhung đỏ hai bên sân khấu
        gc.setFill(Color.web("#450A0A"));
        gc.fillRect(x, y, w * 0.11, stageY - y);
        gc.fillRect(x + w * 0.89, y, w * 0.11, stageY - y);

        // Đèn rọi sân khấu từ trên xuống
        double cx = x + w * 0.50;
        gc.setFill(rgba(254, 240, 138, 0.14));
        gc.fillPolygon(new double[]{cx - 120, cx + 120, cx + 280, cx - 280},
                new double[]{y, y, stageY, stageY}, 4);

        // Phông chính lễ tốt nghiệp
        double bannerW = Math.min(w * 0.68, 620);
        double bannerX = cx - bannerW * 0.5;
        gc.setFill(Color.web("#1E1B4B"));
        gc.fillRoundRect(bannerX, y + 22, bannerW, 68, 10, 10);
        gc.setStroke(Color.web("#FACC15"));
        gc.setLineWidth(2.6);
        gc.strokeRoundRect(bannerX, y + 22, bannerW, 68, 10, 10);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        gc.setFill(Color.web("#FCA5A5"));
        gc.fillText("ĐẠI HỌC BÁCH KHOA HÀ NỘI  •  HANOI UNIVERSITY OF SCIENCE AND TECHNOLOGY", cx, y + 44);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        gc.setFill(Color.web("#FEF08A"));
        gc.fillText("LỄ TRAO BẰNG TỐT NGHIỆP KỸ SƯ", cx, y + 73);

        // Bục phát biểu gỗ bên trái
        gc.setFill(Color.web("#451A03"));
        gc.fillRect(x + w * 0.18, stageY - 64, 46, 64);
        gc.setFill(Color.web("#92400E"));
        gc.fillRect(x + w * 0.17, stageY - 70, 54, 8);

        // Sàn sân khấu trải thảm đỏ & viền vàng
        gc.setFill(Color.web("#78350F"));
        gc.fillRect(x, stageY, w, y + h - stageY);
        gc.setFill(Color.web("#B91C1C"));
        gc.fillRect(x + w * 0.14, stageY, w * 0.72, y + h - stageY);
        gc.setFill(Color.web("#FACC15"));
        gc.fillRect(x, stageY, w, 4);

        // Thầy Hướng Dẫn & Tân Kỹ Sư Minh Khôi (mặc lễ phục cử nhân cầm bằng đỏ) đứng cạnh nhau trên sân khấu
        WritableImage advisor = getAdvisorRightSprite();
        WritableImage graduate = getMinhGraduateSprite();
        double scale = 2.05;
        double advW = advisor.getWidth() * scale;
        double advH = advisor.getHeight() * scale;
        double gradW = graduate.getWidth() * scale;
        double gradH = graduate.getHeight() * scale;

        double advX = cx - advW - 14;
        double gradX = cx + 14;
        gc.setFill(rgba(15, 23, 42, 0.35));
        gc.fillOval(advX + 4, stageY - 3, advW - 8, 9);
        gc.fillOval(gradX + 4, stageY - 3, gradW - 8, 9);

        drawPixelSprite(gc, advisor, advX, stageY - advH + 2, scale);
        drawPixelSprite(gc, graduate, gradX, stageY - gradH + 2, scale);

        // Hoa giấy lấp lánh rơi khắp hội trường
        Color[] confetti = {Color.web("#FACC15"), Color.web("#F87171"), Color.web("#38BDF8"), Color.web("#4ADE80")};
        for (int i = 0; i < 40; i++) {
            double fx = x + ((i * 47.0 + Math.sin(t * 2.0 + i) * 24.0) % w + w) % w;
            double fy = y + ((i * 29.0 + t * (48.0 + (i % 4) * 14.0)) % h);
            gc.setFill(confetti[i % confetti.length]);
            gc.fillRect(fx, fy, 6, 4);
        }
    }

    private static void renderOutro03ParabolSunsetGraduate(GraphicsContext gc, double x, double y, double w, double h, double t) {
        double groundY = y + h * 0.75;

        // Bầu trời hoàng hôn rực rỡ trên Cổng Parabol
        LinearGradient sunset = new LinearGradient(0, y, 0, groundY, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#1E3A8A")),
                new Stop(0.45, Color.web("#EA580C")),
                new Stop(0.78, Color.web("#F59E0B")),
                new Stop(1.0, Color.web("#FEF08A")));
        gc.setFill(sunset);
        gc.fillRect(x, y, w, groundY - y);

        double sunX = x + w * 0.76;
        double sunY = groundY - h * 0.42;
        RadialGradient sunAura = new RadialGradient(0, 0, sunX, sunY, 190, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, rgba(254, 249, 195, 0.95)),
                new Stop(0.35, rgba(253, 224, 71, 0.48)),
                new Stop(1.0, Color.TRANSPARENT));
        gc.setFill(sunAura);
        gc.fillOval(sunX - 190, sunY - 190, 380, 380);
        gc.setFill(Color.web("#FEF9C3"));
        gc.fillOval(sunX - 24, sunY - 24, 48, 48);

        // Thư viện Tạ Quang Bửu phía xa bên phải
        drawTaQuangBuuBackdrop(gc, x + w * 0.80, y + h * 0.20, w * 0.30, groundY, true);

        // Hàng cây cổ thụ & đèn khuôn viên
        drawRealisticTree(gc, x + w * 0.06, groundY, 1.04);
        drawRealisticTree(gc, x + w * 0.18, groundY, 0.84);
        drawRealisticTree(gc, x + w * 0.95, groundY, 1.04);
        drawCampusStreetLamp(gc, x + w * 0.13, groundY, h * 0.38);

        // Cổng Parabol Bách Khoa chuẩn hình học parabol
        double archCx = x + w * 0.36;
        double archTopY = y + h * 0.14;
        double halfSpan = w * 0.165;
        drawParabolGateArchitecture(gc, x, w, archCx, archTopY, groundY, halfSpan, true);

        // Vỉa hè lát gạch đỏ-xám & đường Giải Phóng
        drawCampusSidewalkAndRoad(gc, x, y, w, h, groundY, archCx - halfSpan, archCx + halfSpan);

        // Tân kỹ sư Minh Khôi mặc áo cử nhân cầm tấm bằng đỏ bước ra khỏi cổng, ngoái nhìn lại
        WritableImage graduate = getMinhGraduateSprite();
        double scale = 1.90;
        double sw = graduate.getWidth() * scale;
        double sh = graduate.getHeight() * scale;
        double heroX = archCx + halfSpan * 0.42;
        double heroY = groundY + 6 - sh;
        gc.setFill(rgba(15, 23, 42, 0.32));
        gc.fillOval(heroX + 4, groundY + 3, sw - 8, 8);
        drawPixelSprite(gc, graduate, heroX, heroY, scale);

        // Hạt bụi nắng hoàng hôn bay nhẹ
        for (int i = 0; i < 14; i++) {
            double px = x + ((i * 79.0 + t * 18.0 + Math.sin(t + i) * 12.0) % w + w) % w;
            double py = y + ((i * 43.0 + t * 14.0) % (groundY - y));
            gc.setFill(rgba(254, 240, 138, 0.72));
            gc.fillOval(px, py, 3.5, 3.5);
        }
    }

    private static void renderOutro04TuanMessagePopup(GraphicsContext gc, double x, double y, double w, double h, double t) {
        renderOutro03ParabolSunsetGraduate(gc, x, y, w, h, t);
        gc.setFill(rgba(6, 10, 20, 0.62));
        gc.fillRect(x, y, w, h);

        double phoneW = 500.0;
        double phoneH = 264.0;
        double phoneX = x + (w - phoneW) * 0.5;
        double phoneY = y + (h - phoneH) * 0.5;

        // Khung điện thoại hiện đại có thanh trạng thái
        gc.setFill(rgba(10, 15, 30, 0.96));
        gc.fillRoundRect(phoneX, phoneY, phoneW, phoneH, 18, 18);
        gc.setStroke(Color.web("#FACC15"));
        gc.setLineWidth(2.4);
        gc.strokeRoundRect(phoneX, phoneY, phoneW, phoneH, 18, 18);

        // Header chat
        gc.setFill(Color.web("#1E293B"));
        gc.fillRoundRect(phoneX + 8, phoneY + 8, phoneW - 16, 36, 12, 12);
        gc.setFill(Color.web("#22C55E"));
        gc.fillOval(phoneX + 22, phoneY + 21, 10, 10);
        gc.setTextAlign(TextAlignment.LEFT);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        gc.setFill(Color.web("#F8FAFC"));
        gc.fillText("TUẤN (BẠN THÂN K69)  •  Đang hoạt động", phoneX + 40, phoneY + 31);

        // Tin nhắn đến từ Tuấn
        gc.setFill(Color.web("#1E293B"));
        gc.fillRoundRect(phoneX + 20, phoneY + 56, 355, 62, 12, 12);
        gc.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 14));
        gc.setFill(Color.web("#F8FAFC"));
        gc.fillText("Ê, tốt nghiệp rồi. Quán trà đá đủ cả Linh", phoneX + 34, phoneY + 80);
        gc.fillText("với Nam rồi đấy. Giờ đi đâu tiếp?", phoneX + 34, phoneY + 102);

        // Tin nhắn trả lời của Minh Khôi
        gc.setFill(Color.web("#14532D"));
        gc.fillRoundRect(phoneX + 125, phoneY + 130, 355, 62, 12, 12);
        gc.setStroke(Color.web("#4ADE80"));
        gc.setLineWidth(1.2);
        gc.strokeRoundRect(phoneX + 125, phoneY + 130, 355, 62, 12, 12);
        gc.setFill(Color.web("#FEF9C3"));
        gc.fillText("Không biết. Nhưng lần này, tao không", phoneX + 139, phoneY + 154);
        gc.fillText("còn sợ bắt đầu lại nữa.", phoneX + 139, phoneY + 176);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 13.5));
        gc.setFill(Color.web("#FACC15"));
        gc.fillText("✦  HUSTler • THE LAST SEMESTER  ✦", phoneX + phoneW * 0.5, phoneY + 236);
    }

    private static void renderOutro05GroupPhotoTheEnd(GraphicsContext gc, double x, double y, double w, double h, double t) {
        LinearGradient bg = new LinearGradient(0, y, 0, y + h, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#090D1A")),
                new Stop(1.0, Color.web("#1E1B4B")));
        gc.setFill(bg);
        gc.fillRect(x, y, w, h);

        // Khung ảnh kỷ niệm Polaroid lớn ở trung tâm
        double frameW = 590.0;
        double frameH = h - 32.0;
        double fx = x + (w - frameW) * 0.5;
        double fy = y + 16.0;

        gc.setFill(Color.web("#F8FAFC"));
        gc.fillRoundRect(fx, fy, frameW, frameH, 8, 8);
        gc.setStroke(Color.web("#FACC15"));
        gc.setLineWidth(2.0);
        gc.strokeRoundRect(fx, fy, frameW, frameH, 8, 8);

        double photoX = fx + 18;
        double photoY = fy + 18;
        double photoW = frameW - 36;
        double photoH = frameH - 72;
        double floorY = photoY + photoH * 0.78;

        gc.save();
        gc.beginPath();
        gc.rect(photoX, photoY, photoW, photoH);
        gc.clip();

        LinearGradient photoSky = new LinearGradient(0, photoY, 0, floorY, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#0284C7")),
                new Stop(0.60, Color.web("#BAE6FD")),
                new Stop(1.0, Color.web("#FEF3C7")));
        gc.setFill(photoSky);
        gc.fillRect(photoX, photoY, photoW, floorY - photoY);

        drawRealisticTree(gc, photoX + 36, floorY, 0.78);
        drawRealisticTree(gc, photoX + photoW - 36, floorY, 0.78);

        double cx = photoX + photoW * 0.5;
        // Cổng Parabol chuẩn đường cong parabol phía sau nhóm bạn
        gc.setLineCap(StrokeLineCap.BUTT);
        gc.setStroke(Color.web("#94A3B8"));
        gc.setLineWidth(12.0);
        strokeParabolCurve(gc, cx - 4, photoY + 24, floorY, 130);
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(10.0);
        strokeParabolCurve(gc, cx + 2, photoY + 24, floorY, 130);

        gc.setFill(Color.web("#CBD5E1"));
        gc.fillRect(photoX, floorY, photoW, photoY + photoH - floorY);

        // Cả 5 nhân vật: Nam, Tuấn, Tân Kỹ Sư Minh Khôi (giữa), Linh, Thầy Hướng Dẫn
        drawFriendCharacter(gc, cx - 188, floorY, Color.web("#0F766E"), false, "", t);
        drawFriendCharacter(gc, cx - 112, floorY, Color.web("#0284C7"), false, "", t + 0.3);

        WritableImage grad = getMinhGraduateSprite();
        double scale = 1.65;
        drawPixelSprite(gc, grad, cx - grad.getWidth() * scale * 0.5, floorY - grad.getHeight() * scale + 2, scale);

        drawFriendCharacter(gc, cx + 62, floorY, Color.web("#7C3AED"), true, "", t + 0.6);

        WritableImage advisor = getAdvisorRightSprite();
        drawPixelSprite(gc, advisor, cx + 132, floorY - advisor.getHeight() * scale + 2, scale);
        gc.restore();

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 17));
        gc.setFill(Color.web("#0F172A"));
        gc.fillText("THE END  •  HUSTler: THE LAST SEMESTER (5 NĂM BÁCH KHOA)", fx + frameW * 0.5, fy + frameH - 22);
    }

    // =========================================================================
    // SHARED ARCHITECTURAL & CHARACTER HELPERS
    // =========================================================================
    private static void drawParabolGateArchitecture(
            GraphicsContext gc, double areaX, double areaW,
            double archCx, double archTopY, double groundY, double halfSpan, boolean withStoneSign) {
        double leftFootX = archCx - halfSpan - 18;
        double rightFootX = archCx + halfSpan - 18;

        // Hàng rào sắt khuôn viên hai bên cổng
        double rightAreaEnd = areaX + areaW - 10;
        double rightFenceStart = rightFootX + 42;
        gc.setStroke(Color.web("#334155"));
        gc.setLineWidth(2.4);
        gc.strokeLine(areaX + 10, groundY - 50, leftFootX - 6, groundY - 50);
        gc.strokeLine(areaX + 10, groundY - 18, leftFootX - 6, groundY - 18);
        for (double fx = areaX + 16; fx < leftFootX - 6; fx += 14) {
            gc.strokeLine(fx, groundY - 58, fx, groundY);
        }
        if (rightFenceStart < rightAreaEnd) {
            gc.strokeLine(rightFenceStart, groundY - 50, rightAreaEnd, groundY - 50);
            gc.strokeLine(rightFenceStart, groundY - 18, rightAreaEnd, groundY - 18);
            for (double fx = rightFenceStart + 6; fx < rightAreaEnd; fx += 14) {
                gc.strokeLine(fx, groundY - 58, fx, groundY);
            }
        }
        gc.setFill(Color.web("#15803D"));
        for (double hx = areaX + 14; hx < leftFootX - 22; hx += 24) {
            gc.fillOval(hx, groundY - 15, 26, 15);
        }
        for (double hx = rightFenceStart + 4; hx < rightAreaEnd - 22; hx += 24) {
            gc.fillOval(hx, groundY - 15, 26, 15);
        }

        // Vòm Parabol chuẩn y = a*x^2
        gc.setLineCap(StrokeLineCap.BUTT);
        gc.setStroke(Color.web("#94A3B8"));
        gc.setLineWidth(15.0);
        strokeParabolCurve(gc, archCx - 6, archTopY, groundY, halfSpan);
        gc.setStroke(Color.web("#FFFFFF"));
        gc.setLineWidth(12.0);
        strokeParabolCurve(gc, archCx + 3, archTopY, groundY, halfSpan);

        // Chân đế bê tông & phù điêu đỏ Bách Khoa
        gc.setFill(Color.web("#E2E8F0"));
        gc.fillRoundRect(leftFootX, groundY - 22, 36, 22, 4, 4);
        gc.fillRoundRect(rightFootX, groundY - 22, 36, 22, 4, 4);
        gc.setFill(Color.web("#B91C1C"));
        gc.fillRect(leftFootX + 10, groundY - 16, 16, 10);
        gc.fillRect(rightFootX + 10, groundY - 16, 16, 10);

        if (withStoneSign) {
            double signX = rightFootX + 46;
            double signW = 70.0;
            double signY = groundY - 44;
            gc.setFill(Color.web("#E2E8F0"));
            gc.fillRect(signX, signY, signW, 44);
            gc.setStroke(Color.web("#94A3B8"));
            gc.setLineWidth(1.4);
            gc.strokeRect(signX, signY, signW, 44);
            gc.setFill(Color.web("#991B1B"));
            gc.fillRect(signX + 4, signY + 5, signW - 8, 17);
            gc.setTextAlign(TextAlignment.CENTER);
            gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 10));
            gc.setFill(Color.web("#FEF08A"));
            gc.fillText("HUST", signX + signW * 0.5, signY + 17);
            gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 8.0));
            gc.setFill(Color.web("#1E293B"));
            gc.fillText("ĐHBK HÀ NỘI", signX + signW * 0.5, signY + 34);
        }
    }

    private static void drawCampusSidewalkAndRoad(
            GraphicsContext gc, double x, double y, double w, double h,
            double groundY, double gateLeftX, double gateRightX) {
        double sidewalkH = 22.0;
        double roadTopY = groundY + sidewalkH;
        gc.setFill(Color.web("#94A3B8"));
        gc.fillRect(x, groundY, w, sidewalkH);
        gc.setFill(Color.web("#B91C1C"));
        gc.fillPolygon(
                new double[]{gateLeftX, gateRightX, gateRightX + 12, gateLeftX - 12},
                new double[]{groundY, groundY, groundY + sidewalkH - 4, groundY + sidewalkH - 4},
                4
        );
        gc.setFill(Color.web("#CBD5E1"));
        gc.fillRect(x, groundY + sidewalkH - 4, w, 4);

        double roadH = Math.max(12.0, y + h - roadTopY);
        LinearGradient roadGrad = new LinearGradient(0, roadTopY, 0, y + h, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#1E293B")),
                new Stop(1.0, Color.web("#0F172A")));
        gc.setFill(roadGrad);
        gc.fillRect(x, roadTopY, w, roadH);
        double midLaneY = roadTopY + roadH * 0.52;
        gc.setStroke(Color.web("#FACC15"));
        gc.setLineWidth(2.4);
        for (double lx = x + 18; lx < x + w; lx += 68) {
            gc.strokeLine(lx, midLaneY, lx + 36, midLaneY);
        }
    }

    private static void drawBuildingC1Backdrop(GraphicsContext gc, double centerX, double topY, double bW, double groundY) {
        double bx = centerX - bW * 0.5;
        double bh = groundY - topY;
        gc.setFill(Color.web("#FEF3C7"));
        gc.fillRect(bx, topY + 14, bW, bh - 14);
        // Mái ngói đỏ dốc đặc trưng nhà C1
        gc.setFill(Color.web("#991B1B"));
        gc.fillPolygon(new double[]{bx - 12, bx + bW + 12, bx + bW - 8, bx + 8},
                new double[]{topY + 14, topY + 14, topY, topY}, 4);
        int cols = 8;
        double step = bW / cols;
        for (int i = 0; i < cols; i++) {
            double cx = bx + i * step;
            gc.setFill(Color.web("#78350F"));
            gc.fillRoundRect(cx + step * 0.25, topY + 26, step * 0.5, 34, 8, 8);
            gc.setFill(Color.web("#F8FAFC"));
            gc.fillRect(cx + 4, topY + 14, 7, bh - 14);
        }
    }

    private static void drawBuildingB1Backdrop(GraphicsContext gc, double centerX, double topY, double bW, double groundY, double t) {
        double bx = centerX - bW * 0.5;
        double bh = groundY - topY;

        // Khối chính Tòa nhà B1 nhiều tầng
        gc.setFill(Color.web("#1E293B"));
        gc.fillRect(bx, topY + 18, bW, bh - 18);
        gc.setStroke(Color.web("#475569"));
        gc.setLineWidth(2.0);
        gc.strokeRect(bx, topY + 18, bW, bh - 18);

        // Viền mái & bảng tên TÒA NHÀ B1
        gc.setFill(Color.web("#0F172A"));
        gc.fillRect(bx - 6, topY + 10, bW + 12, 10);
        double signW = Math.min(bW * 0.56, 210);
        gc.setFill(Color.web("#991B1B"));
        gc.fillRoundRect(centerX - signW * 0.5, topY - 4, signW, 20, 4, 4);
        gc.setStroke(Color.web("#FACC15"));
        gc.setLineWidth(1.4);
        gc.strokeRoundRect(centerX - signW * 0.5, topY - 4, signW, 20, 4, 4);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 10));
        gc.setFill(Color.web("#FEF08A"));
        gc.fillText("TÒA NHÀ B1 • ĐHBK HÀ NỘI", centerX, topY + 10);

        // Hệ cửa kính các tầng giảng đường phát sáng ấm
        int floors = 3;
        int cols = 6;
        double padX = 16.0;
        double padY = 28.0;
        double usableW = bW - padX * 2;
        double usableH = bh - 78.0;
        double cellW = usableW / cols;
        double cellH = usableH / floors;

        for (int r = 0; r < floors; r++) {
            for (int c = 0; c < cols; c++) {
                double wx = bx + padX + c * cellW + 5;
                double wy = topY + padY + r * cellH + 4;
                double ww = cellW - 10;
                double wh = cellH - 10;
                double shimmer = 0.65 + 0.20 * Math.sin(t * 2.0 + r * 1.3 + c * 0.7);
                gc.setFill(rgba(253, 224, 71, shimmer));
                gc.fillRect(wx, wy, ww, wh);
                gc.setStroke(Color.web("#334155"));
                gc.setLineWidth(1.2);
                gc.strokeRect(wx, wy, ww, wh);
            }
        }

        // Sảnh chính kính tầng 1 ở giữa
        double lobbyW = bW * 0.30;
        double lobbyH = 44.0;
        double lobbyX = centerX - lobbyW * 0.5;
        double lobbyY = groundY - lobbyH;
        gc.setFill(rgba(254, 240, 138, 0.85));
        gc.fillRect(lobbyX, lobbyY, lobbyW, lobbyH);
        gc.setStroke(Color.web("#FACC15"));
        gc.setLineWidth(1.8);
        gc.strokeRect(lobbyX, lobbyY, lobbyW, lobbyH);
        gc.strokeLine(centerX, lobbyY, centerX, groundY);
    }

    private static void drawTaQuangBuuBackdrop(GraphicsContext gc, double centerX, double topY, double libW, double groundY, boolean dayMode) {
        double libX = centerX - libW * 0.5;
        double libH = groundY - topY;
        gc.setFill(dayMode ? Color.web("#F8FAFC") : Color.web("#E2E8F0"));
        gc.fillRect(libX + 18, topY + 6, libW - 36, libH - 6);
        gc.setFill(Color.web("#CBD5E1"));
        gc.fillRect(libX, topY, 22, libH);
        gc.fillRect(libX + libW - 22, topY, 22, libH);
        gc.setFill(Color.web("#991B1B"));
        double signW = Math.min(libW - 12, 148);
        gc.fillRoundRect(centerX - signW * 0.5, topY - 18, signW, 14, 3, 3);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 9));
        gc.setFill(Color.web("#FEF08A"));
        gc.fillText("THƯ VIỆN TẠ QUANG BỬU", centerX, topY - 8);
    }

    private static void drawFriendCharacter(GraphicsContext gc, double x, double floorY, Color jacketColor, boolean longHair, String label, double t) {
        double b = Math.sin(t * 2.4) * 1.0;
        gc.setFill(rgba(15, 23, 42, 0.26));
        gc.fillOval(x + 2, floorY - 3, 32, 8);
        // Quần & giày
        gc.setFill(Color.web("#27272A"));
        gc.fillRoundRect(x + 7, floorY - 26, 8, 24, 3, 3);
        gc.fillRoundRect(x + 19, floorY - 26, 8, 24, 3, 3);
        gc.setFill(Color.web("#F8FAFC"));
        gc.fillRoundRect(x + 6, floorY - 4, 10, 4, 2, 2);
        gc.fillRoundRect(x + 18, floorY - 4, 10, 4, 2, 2);
        // Áo khoác có viền outline rõ nét
        gc.setFill(jacketColor);
        gc.fillRoundRect(x + 4, floorY - 56 + b, 26, 32, 7, 7);
        gc.setStroke(Color.web("#0F172A"));
        gc.setLineWidth(1.4);
        gc.strokeRoundRect(x + 4, floorY - 56 + b, 26, 32, 7, 7);
        // Đầu, tóc & kính
        gc.setFill(Color.web("#FDE68A"));
        gc.fillOval(x + 6, floorY - 80 + b, 22, 23);
        gc.setStroke(Color.web("#0F172A"));
        gc.strokeOval(x + 6, floorY - 80 + b, 22, 23);
        gc.setFill(Color.web("#0F172A"));
        gc.fillArc(x + 5, floorY - 82 + b, 24, 18, 0, 180, ArcType.ROUND);
        if (longHair) {
            gc.fillRect(x + 4, floorY - 72 + b, 4, 22);
            gc.fillRect(x + 26, floorY - 72 + b, 4, 22);
        }
        gc.fillOval(x + 11, floorY - 70 + b, 3, 3);
        gc.fillOval(x + 20, floorY - 70 + b, 3, 3);
        if (label != null && !label.isEmpty()) {
            drawNameTag(gc, x + 17, floorY + 18, label, false);
        }
    }

    private static void drawNameTag(GraphicsContext gc, double cx, double y, String name, boolean highlight) {
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11));
        gc.setFill(highlight ? Color.web("#991B1B") : Color.web("#0F172A"));
        gc.fillText(name, cx, y);
    }

    private static void drawIllustratedDreamMedallion(GraphicsContext gc, double cx, double cy, int kind, String label, Color accent) {
        gc.setFill(rgba(15, 23, 42, 0.88));
        gc.fillRoundRect(cx - 88, cy - 30, 176, 60, 14, 14);
        gc.setStroke(accent);
        gc.setLineWidth(2.0);
        gc.strokeRoundRect(cx - 88, cy - 30, 176, 60, 14, 14);

        double iconX = cx - 58;
        if (kind == 0) {
            gc.setFill(Color.web("#38BDF8"));
            gc.fillRect(iconX - 12, cy - 10, 24, 15);
            gc.setFill(Color.web("#CBD5E1"));
            gc.fillRect(iconX - 15, cy + 5, 30, 3);
        } else if (kind == 1) {
            gc.setFill(Color.web("#FACC15"));
            gc.fillPolygon(new double[]{iconX - 10, iconX + 10, iconX + 6, iconX - 6},
                    new double[]{cy - 12, cy - 12, cy + 2, cy + 2}, 4);
            gc.fillRect(iconX - 2, cy + 2, 4, 8);
            gc.fillRect(iconX - 8, cy + 10, 16, 3);
        } else {
            gc.setFill(Color.web("#EF4444"));
            gc.fillPolygon(new double[]{iconX, iconX + 15, iconX, iconX - 15},
                    new double[]{cy - 12, cy - 4, cy + 4, cy - 4}, 4);
            gc.fillRect(iconX - 8, cy + 2, 16, 6);
        }

        gc.setTextAlign(TextAlignment.LEFT);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11.5));
        gc.setFill(Color.web("#F8FAFC"));
        gc.fillText(label, cx - 34, cy + 4);
    }

    private static void drawCloud(GraphicsContext gc, double cx, double cy, double scale) {
        gc.fillOval(cx, cy, 56 * scale, 24 * scale);
        gc.fillOval(cx + 18 * scale, cy - 10 * scale, 48 * scale, 26 * scale);
        gc.fillOval(cx + 42 * scale, cy + 2 * scale, 44 * scale, 20 * scale);
    }

    private static void drawFaintPeerBadge(GraphicsContext gc, double cx, double cy, String text) {
        Font badgeFont = Font.font("Segoe UI", FontWeight.BOLD, 12);
        double badgeW = Math.max(180.0, StoryCutsceneRenderer.measureTextWidth(text, badgeFont) + 28.0);
        gc.setFill(rgba(30, 58, 138, 0.55));
        gc.fillRoundRect(cx - badgeW * 0.5, cy - 16, badgeW, 32, 8, 8);
        gc.setStroke(rgba(125, 211, 252, 0.55));
        gc.setLineWidth(1.2);
        gc.strokeRoundRect(cx - badgeW * 0.5, cy - 16, badgeW, 32, 8, 8);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(badgeFont);
        gc.setFill(Color.web("#BAE6FD"));
        gc.fillText(text, cx, cy + 4, badgeW - 16.0);
    }

    private static void drawNightWindow(GraphicsContext gc, double x, double y, double w, double h) {
        gc.setFill(Color.web("#070C18"));
        gc.fillRect(x, y, w, h);
        gc.setStroke(Color.web("#475569"));
        gc.setLineWidth(3.0);
        gc.strokeRect(x, y, w, h);
        gc.strokeLine(x + w * 0.5, y, x + w * 0.5, y + h);
        gc.strokeLine(x, y + h * 0.5, x + w, y + h * 0.5);
    }

    private static void drawStadiumLightMast(GraphicsContext gc, double x, double groundY, double height) {
        double topY = groundY - height;
        RadialGradient glow = new RadialGradient(0, 0, x, topY, 64, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, rgba(224, 242, 254, 0.34)),
                new Stop(1.0, Color.TRANSPARENT));
        gc.setFill(glow);
        gc.fillOval(x - 64, topY - 40, 128, 96);
        gc.setStroke(Color.web("#475569"));
        gc.setLineWidth(2.6);
        gc.strokeLine(x - 4, groundY, x - 2, topY + 12);
        gc.strokeLine(x + 4, groundY, x + 2, topY + 12);
        gc.setFill(Color.web("#1E293B"));
        gc.fillRect(x - 16, topY, 32, 14);
        gc.setFill(Color.web("#E0F2FE"));
        gc.fillRect(x - 12, topY + 3, 24, 8);
    }

    private static void drawCampusStreetLamp(GraphicsContext gc, double x, double groundY, double height) {
        double topY = groundY - height;
        RadialGradient lampGlow = new RadialGradient(0, 0, x, topY, 44, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, rgba(254, 240, 138, 0.52)),
                new Stop(1.0, Color.TRANSPARENT));
        gc.setFill(lampGlow);
        gc.fillOval(x - 44, topY - 44, 88, 88);
        gc.setFill(Color.web("#334155"));
        gc.fillRect(x - 2, topY + 6, 4, height - 6);
        gc.setFill(Color.web("#FEF9C3"));
        gc.fillOval(x - 6, topY, 12, 9);
    }

    private static void drawStoneBench(GraphicsContext gc, double x, double groundY) {
        gc.setFill(Color.web("#64748B"));
        gc.fillRect(x + 6, groundY - 12, 5, 12);
        gc.fillRect(x + 68, groundY - 12, 5, 12);
        gc.setFill(Color.web("#CBD5E1"));
        gc.fillRect(x, groundY - 15, 80, 4);
        gc.fillRect(x + 2, groundY - 25, 76, 5);
    }

    private static void drawRealisticTree(GraphicsContext gc, double centerX, double groundY, double scale) {
        gc.save();
        gc.translate(centerX, groundY);
        gc.scale(scale, scale);
        gc.setFill(Color.web("#3E2723"));
        gc.fillPolygon(new double[]{-10, 10, 5, -5}, new double[]{0, 0, -64, -64}, 4);
        gc.setFill(Color.web("#064E3B"));
        gc.fillOval(-52, -118, 54, 44);
        gc.fillOval(-2, -120, 56, 46);
        gc.fillOval(-30, -138, 62, 50);
        gc.setFill(Color.web("#047857"));
        gc.fillOval(-22, -130, 44, 24);
        gc.restore();
    }

    private static void drawSmoothStars(GraphicsContext gc, double x, double y, double w, double h, int count) {
        int s = 1337;
        for (int i = 0; i < count; i++) {
            s = (s * 1103515245 + 12345) & 0x7fffffff;
            double sx = x + 12 + (s % (int) Math.max(10, w - 24));
            s = (s * 1103515245 + 12345) & 0x7fffffff;
            double sy = y + 10 + (s % (int) Math.max(10, h - 16));
            gc.setFill((i % 3 == 0) ? rgba(254, 240, 138, 0.75) : rgba(226, 232, 240, 0.65));
            gc.fillOval(sx, sy, 1.8, 1.8);
        }
    }

    private static void strokeParabolCurve(GraphicsContext gc, double cx, double topY, double baseY, double halfSpan) {
        gc.beginPath();
        int steps = 40;
        for (int i = 0; i <= steps; i++) {
            double norm = -1.0 + (2.0 * i) / steps;
            double px = cx + norm * halfSpan;
            double py = topY + (baseY - topY) * norm * norm;
            if (i == 0) gc.moveTo(px, py);
            else gc.lineTo(px, py);
        }
        gc.stroke();
    }

    private static void applyVignette(GraphicsContext gc, double x, double y, double w, double h, double edgeAlpha) {
        RadialGradient vignette = new RadialGradient(
                0, 0, x + w * 0.5, y + h * 0.5, Math.max(w, h) * 0.72, false, CycleMethod.NO_CYCLE,
                new Stop(0.70, Color.TRANSPARENT),
                new Stop(1.0, rgba(3, 6, 14, edgeAlpha))
        );
        gc.setFill(vignette);
        gc.fillRect(x, y, w, h);
    }

    private static void drawPixelSprite(GraphicsContext gc, WritableImage sprite, double x, double y, double scale) {
        boolean prevSmooth = gc.isImageSmoothing();
        gc.setImageSmoothing(false);
        gc.drawImage(sprite, Math.round(x), Math.round(y),
                Math.round(sprite.getWidth() * scale), Math.round(sprite.getHeight() * scale));
        gc.setImageSmoothing(prevSmooth);
    }

    // =========================================================================
    // PIXEL-ART SPRITES BỔ SUNG (TÂN SINH VIÊN 18 TUỔI, CỬ NHÂN TỐT NGHIỆP, THẦY HD)
    // =========================================================================
    private static WritableImage getMinhFreshmanSprite() {
        if (minhFreshmanSprite == null) {
            int w = 34;
            int h = 50;
            WritableImage img = new WritableImage(w, h);
            PixelWriter pw = img.getPixelWriter();
            Color outline = Color.web("#18181B");
            Color hair = Color.web("#0F172A");
            Color skin = Color.web("#FDE68A");
            Color shirt = Color.web("#F8FAFC");
            Color shirtShade = Color.web("#CBD5E1");
            Color pants = Color.web("#1E3A8A");
            Color paper = Color.web("#FEF08A");
            Color redSeal = Color.web("#DC2626");

            // Đầu & tóc
            pxRect(pw, w, h, 10, 4, 14, 14, outline);
            pxRect(pw, w, h, 11, 5, 12, 12, skin);
            pxRect(pw, w, h, 10, 4, 14, 4, hair);
            // Kính cận & mắt
            pxRect(pw, w, h, 12, 9, 4, 3, outline);
            pxRect(pw, w, h, 18, 9, 4, 3, outline);
            pxRect(pw, w, h, 16, 10, 2, 1, outline);
            // Áo sơ mi trắng & quần âu xanh
            pxRect(pw, w, h, 9, 18, 16, 18, outline);
            pxRect(pw, w, h, 10, 19, 14, 16, shirt);
            pxRect(pw, w, h, 16, 19, 2, 16, shirtShade);
            pxRect(pw, w, h, 9, 36, 16, 11, outline);
            pxRect(pw, w, h, 10, 37, 6, 9, pants);
            pxRect(pw, w, h, 18, 37, 6, 9, pants);
            pxRect(pw, w, h, 8, 46, 8, 4, outline);
            pxRect(pw, w, h, 18, 46, 8, 4, outline);
            pxRect(pw, w, h, 9, 47, 6, 2, shirt);
            pxRect(pw, w, h, 19, 47, 6, 2, shirt);
            // Giấy báo trúng tuyển cầm tay phải
            pxRect(pw, w, h, 24, 23, 8, 10, redSeal);
            pxRect(pw, w, h, 25, 24, 6, 8, paper);
            minhFreshmanSprite = img;
        }
        return minhFreshmanSprite;
    }

    private static WritableImage getMinhGraduateSprite() {
        if (minhGraduateSprite == null) {
            int w = 36;
            int h = 52;
            WritableImage img = new WritableImage(w, h);
            PixelWriter pw = img.getPixelWriter();
            Color outline = Color.web("#0F172A");
            Color gown = Color.web("#1E3A8A");
            Color gownShade = Color.web("#172554");
            Color sashRed = Color.web("#DC2626");
            Color gold = Color.web("#FACC15");
            Color skin = Color.web("#FDE68A");
            Color hair = Color.web("#0F172A");
            Color shoe = Color.web("#18181B");

            // Mũ cử nhân & tua rua vàng
            pxRect(pw, w, h, 6, 3, 24, 3, outline);
            pxRect(pw, w, h, 10, 1, 16, 2, outline);
            pxRect(pw, w, h, 11, 6, 14, 3, outline);
            pxRect(pw, w, h, 27, 6, 2, 7, gold);

            // Khuôn mặt & kính cận
            pxRect(pw, w, h, 11, 9, 14, 12, outline);
            pxRect(pw, w, h, 12, 10, 12, 10, skin);
            pxRect(pw, w, h, 12, 9, 12, 2, hair);
            pxRect(pw, w, h, 13, 13, 4, 3, outline);
            pxRect(pw, w, h, 19, 13, 4, 3, outline);
            pxRect(pw, w, h, 17, 14, 2, 1, outline);

            // Áo choàng cử nhân xanh & dải choàng đỏ-vàng HUST
            pxRect(pw, w, h, 7, 21, 22, 26, outline);
            pxRect(pw, w, h, 8, 22, 20, 24, gown);
            pxRect(pw, w, h, 8, 22, 3, 24, gownShade);
            pxRect(pw, w, h, 25, 22, 3, 24, gownShade);
            pxRect(pw, w, h, 13, 22, 10, 11, gold);
            pxRect(pw, w, h, 14, 22, 8, 9, sashRed);

            // Tấm bằng tốt nghiệp bìa đỏ viền vàng cầm tay phải
            pxRect(pw, w, h, 25, 27, 9, 12, gold);
            pxRect(pw, w, h, 26, 28, 7, 10, sashRed);

            // Giày tây
            pxRect(pw, w, h, 10, 47, 6, 4, shoe);
            pxRect(pw, w, h, 20, 47, 6, 4, shoe);
            minhGraduateSprite = img;
        }
        return minhGraduateSprite;
    }

    private static WritableImage getAdvisorRightSprite() {
        if (advisorRightSprite == null) {
            int w = 34;
            int h = 50;
            WritableImage img = new WritableImage(w, h);
            PixelWriter pw = img.getPixelWriter();
            Color outline = Color.web("#18181B");
            Color hair = Color.web("#334155");
            Color skin = Color.web("#FDE68A");
            Color suit = Color.web("#1E3A8A");
            Color shirt = Color.web("#F8FAFC");
            Color tie = Color.web("#DC2626");
            Color folder = Color.web("#FACC15");

            pxRect(pw, w, h, 10, 3, 14, 15, outline);
            pxRect(pw, w, h, 11, 4, 12, 4, hair);
            pxRect(pw, w, h, 11, 8, 12, 9, skin);
            pxRect(pw, w, h, 18, 10, 3, 2, outline);
            pxRect(pw, w, h, 10, 18, 14, 19, outline);
            pxRect(pw, w, h, 11, 19, 12, 17, suit);
            pxRect(pw, w, h, 16, 19, 5, 8, shirt);
            pxRect(pw, w, h, 18, 20, 2, 7, tie);
            pxRect(pw, w, h, 21, 27, 7, 10, outline);
            pxRect(pw, w, h, 22, 28, 5, 8, folder);
            pxRect(pw, w, h, 11, 37, 12, 10, outline);
            pxRect(pw, w, h, 12, 38, 4, 8, outline);
            pxRect(pw, w, h, 18, 38, 4, 8, outline);
            pxRect(pw, w, h, 10, 46, 14, 4, outline);
            advisorRightSprite = img;
        }
        return advisorRightSprite;
    }

    private static void pxRect(PixelWriter pw, int maxW, int maxH, int x, int y, int w, int h, Color c) {
        int x0 = Math.max(0, x);
        int y0 = Math.max(0, y);
        int x1 = Math.min(maxW, x + w);
        int y1 = Math.min(maxH, y + h);
        for (int py = y0; py < y1; py++) {
            for (int px = x0; px < x1; px++) {
                pw.setColor(px, py, c);
            }
        }
    }

    private static Color rgba(int r, int g, int b, double alpha) {
        return Color.rgb(r, g, b, Math.max(0.0, Math.min(1.0, alpha)));
    }

    private static double frac01(double value) {
        double mod = value % 1.0;
        return mod < 0.0 ? mod + 1.0 : mod;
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