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
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Bộ vẽ minh họa cắt cảnh chất lượng cao cho cốt truyện "HUSTler: Học Kỳ Cuối (The Last Semester)".
 * Đồng bộ phong cách pixel-art + kiến trúc Bách Khoa chi tiết với StoryCutsceneRenderer.
 */
public final class LastSemesterCutsceneRenderer {
    private static final Map<String, Image> CUTSCENE_IMAGE_CACHE = new HashMap<>();
    private static WritableImage minhGraduateSprite;
    private static WritableImage minhFreshmanSprite;
    private static WritableImage minhFrontSittingSprite;
    private static WritableImage minhShadowSprite;
    private static WritableImage advisorRightSprite;
    private static WritableImage advisorFrontSprite;
    private static WritableImage tuanSprite;
    private static WritableImage tuanWaveSprite;
    private static WritableImage linhSprite;
    private static WritableImage linhBouquetSprite;
    private static WritableImage namSprite;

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
        applyVignette(gc, x, y, w, h, 0.24);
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
        applyVignette(gc, x, y, w, h, 0.28);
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
        applyVignette(gc, x, y, w, h, 0.22);
    }

    // -------------------------------------------------------------------------
    // INTRO SCENES
    // -------------------------------------------------------------------------
    private static void renderIntro01AdmissionDayParabol(GraphicsContext gc, double x, double y, double w, double h, double t) {
        double groundY = y + h * 0.76;

        LinearGradient sky = new LinearGradient(0, y, 0, groundY, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#0284C7")),
                new Stop(0.55, Color.web("#7DD3FC")),
                new Stop(1.0, Color.web("#FEF3C7")));
        gc.setFill(sky);
        gc.fillRect(x, y, w, groundY - y);

        double sunX = x + w * 0.84;
        double sunY = y + h * 0.17;
        RadialGradient sun = new RadialGradient(0, 0, sunX, sunY, 190, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, rgba(255, 251, 235, 0.88)),
                new Stop(0.25, rgba(253, 224, 71, 0.36)),
                new Stop(0.55, rgba(254, 240, 138, 0.12)),
                new Stop(1.0, Color.TRANSPARENT));
        gc.setFill(sun);
        gc.fillOval(sunX - 190, sunY - 190, 380, 380);

        gc.setFill(rgba(255, 255, 255, 0.86));
        double cloudShift = (t * 10.0) % (w + 220.0);
        drawCloud(gc, x + ((110 + cloudShift) % (w + 200)) - 100, y + h * 0.12, 1.05);
        drawCloud(gc, x + ((480 + cloudShift * 0.75) % (w + 200)) - 100, y + h * 0.09, 0.85);

        // Tòa nhà C1 chuẩn thực tế phía sau cổng Parabol
        drawBuildingC1Backdrop(gc, x + w * 0.50, groundY - h * 0.49, w * 0.75, groundY, t);

        drawRealisticTree(gc, x + w * 0.06, groundY, 1.06);
        drawRealisticTree(gc, x + w * 0.94, groundY, 1.06);
        drawTwinGlobeStreetLamp(gc, x + w * 0.13, groundY, h * 0.42, true);
        drawTwinGlobeStreetLamp(gc, x + w * 0.87, groundY, h * 0.42, true);

        double archCx = x + w * 0.50;
        double archTopY = y + h * 0.18;
        double halfSpan = w * 0.175;
        drawParabolGateArchitecture(gc, x, w, archCx, archTopY, groundY, halfSpan);
        drawCampusSidewalkAndRoad(gc, x, y, w, h, groundY, archCx - halfSpan, archCx + halfSpan);

        WritableImage freshman = getMinhFreshmanSprite();
        double scale = 1.92;
        double sw = freshman.getWidth() * scale;
        double sh = freshman.getHeight() * scale;
        double heroX = archCx - sw * 0.5 - 6;
        double heroY = groundY + 4 - sh;
        gc.setFill(rgba(15, 23, 42, 0.28));
        gc.fillOval(heroX + 8, groundY + 1, sw - 16, 8);
        drawPixelSprite(gc, freshman, heroX, heroY, scale);

        gc.setFill(Color.web("#991B1B"));
        gc.fillRoundRect(archCx - 128, archTopY - 34, 256, 22, 5, 5);
        gc.setStroke(Color.web("#FACC15"));
        gc.setLineWidth(1.5);
        gc.strokeRoundRect(archCx - 128, archTopY - 34, 256, 22, 5, 5);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11));
        gc.setFill(Color.web("#FEF08A"));
        gc.fillText("CHÀO TÂN SINH VIÊN • ĐHBK HÀ NỘI", archCx, archTopY - 19);

        for (int i = 0; i < 12; i++) {
            double lx = x + ((i * 89.0 + t * 24.0 + Math.sin(t + i) * 14.0) % w + w) % w;
            double ly = y + ((i * 47.0 + t * 20.0) % (groundY - y));
            gc.setFill(rgba(251, 191, 36, 0.80));
            gc.fillOval(lx, ly, 6.5, 3.2);
        }
    }

    private static void renderIntro02PinkDreamFriends(GraphicsContext gc, double x, double y, double w, double h, double t) {
        double groundY = y + h * 0.77;

        LinearGradient sky = new LinearGradient(0, y, 0, groundY, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#38BDF8")),
                new Stop(0.55, Color.web("#FDE68A")),
                new Stop(1.0, Color.web("#FED7AA")));
        gc.setFill(sky);
        gc.fillRect(x, y, w, groundY - y);

        drawTaQuangBuuBackdrop(gc, x + w * 0.50, y + h * 0.14, w * 0.56, groundY, false);
        drawRealisticTree(gc, x + w * 0.08, groundY, 1.0);
        drawRealisticTree(gc, x + w * 0.92, groundY, 1.0);
        drawStoneBench(gc, x + w * 0.12, groundY);
        drawStoneBench(gc, x + w * 0.82, groundY);

        gc.setFill(Color.web("#CBD5E1"));
        gc.fillRect(x, groundY, w, y + h - groundY);
        gc.setStroke(Color.web("#94A3B8"));
        gc.setLineWidth(1.2);
        for (double gx = x + 32; gx < x + w; gx += 64) {
            gc.strokeLine(gx, groundY, gx - 16, y + h);
        }

        double bob = Math.sin(t * 2.2) * 4.5;
        drawIllustratedDreamMedallion(gc, x + w * 0.25, y + h * 0.22 + bob, 0, "DỰ ÁN CÔNG NGHỆ", Color.web("#0284C7"));
        drawIllustratedDreamMedallion(gc, x + w * 0.50, y + h * 0.17 - bob, 1, "CÚP & THÀNH TÍCH", Color.web("#D97706"));
        drawIllustratedDreamMedallion(gc, x + w * 0.75, y + h * 0.22 + bob, 2, "KỸ SƯ BÁCH KHOA", Color.web("#DC2626"));

        double cx = x + w * 0.50;
        double scale = 1.76;
        drawPixelFriend(gc, getTuanSprite(false), cx - 160, groundY, scale, "TUẤN");

        WritableImage minhFront = StoryCutsceneRenderer.getMinhFrontSprite();
        double mw = minhFront.getWidth() * scale;
        double mh = minhFront.getHeight() * scale;
        gc.setFill(rgba(15, 23, 42, 0.28));
        gc.fillOval(cx - 66, groundY - 3, mw, 8);
        drawPixelSprite(gc, minhFront, cx - 66, groundY - mh + 2, scale);
        drawNameTag(gc, cx - 66 + mw * 0.5, groundY + 18, "MINH KHÔI", true);

        drawPixelFriend(gc, getLinhSprite(false), cx + 32, groundY, scale, "LINH");
        drawPixelFriend(gc, getNamSprite(), cx + 126, groundY, scale, "NAM");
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

            if (i == 0) {
                LinearGradient g = new LinearGradient(0, cy, 0, floorY, false, CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#0284C7")), new Stop(1, Color.web("#FEF08A")));
                gc.setFill(g);
                gc.fillRect(cx, cy, colW, floorY - cy);
                gc.setFill(Color.web("#CBD5E1"));
                gc.fillRect(cx, floorY, colW, cy + colH - floorY);
                gc.setFill(Color.web("#94A3B8"));
                gc.fillRect(cx, floorY, colW, 4);
                gc.setStroke(Color.WHITE);
                gc.setLineWidth(7.0);
                strokeParabolCurve(gc, cx + colW * 0.5, cy + colH * 0.28, floorY, colW * 0.34);
                WritableImage freshman = getMinhFreshmanSprite();
                double sc = 1.32;
                drawPixelSprite(gc, freshman, cx + colW * 0.5 - freshman.getWidth() * sc * 0.5, floorY - freshman.getHeight() * sc + 2, sc);
            } else if (i == 1) {
                LinearGradient g = new LinearGradient(0, cy, 0, floorY, false, CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#090D1E")), new Stop(1, Color.web("#1E3A8A")));
                gc.setFill(g);
                gc.fillRect(cx, cy, colW, floorY - cy);
                gc.setFill(Color.web("#1E293B"));
                gc.fillRect(cx, floorY, colW, cy + colH - floorY);

                gc.setFill(Color.web("#0F172A"));
                gc.fillRoundRect(cx + colW * 0.5 - 46, cy + 48, 92, 28, 6, 6);
                gc.setStroke(Color.web("#EF4444"));
                gc.setLineWidth(1.6);
                gc.strokeRoundRect(cx + colW * 0.5 - 46, cy + 48, 92, 28, 6, 6);
                gc.setTextAlign(TextAlignment.CENTER);
                gc.setFont(Font.font("Consolas", FontWeight.BOLD, 15));
                gc.setFill(Color.web("#F87171"));
                gc.fillText("02:30 AM", cx + colW * 0.5, cy + 67);

                double deskX = cx + colW * 0.46;
                double deskW = colW * 0.46;
                double deskY = floorY - 34;
                gc.setFill(Color.web("#78350F"));
                gc.fillRect(deskX + 6, deskY + 5, 5, floorY - deskY - 5);
                gc.fillRect(deskX + deskW - 11, deskY + 5, 5, floorY - deskY - 5);
                gc.setFill(Color.web("#B45309"));
                gc.fillRoundRect(deskX, deskY, deskW, 5, 2, 2);

                gc.setFill(Color.web("#DC2626"));
                gc.fillRect(deskX + 10, deskY - 5, 24, 5);
                gc.setFill(Color.web("#38BDF8"));
                gc.fillRect(deskX + 12, deskY - 9, 20, 4);
                RadialGradient lapGlow = new RadialGradient(0, 0, deskX + deskW * 0.65, deskY - 10, 32, false, CycleMethod.NO_CYCLE,
                        new Stop(0.0, rgba(56, 189, 248, 0.45)), new Stop(1.0, Color.TRANSPARENT));
                gc.setFill(lapGlow);
                gc.fillOval(deskX + deskW * 0.65 - 32, deskY - 42, 64, 64);
                gc.setFill(Color.web("#94A3B8"));
                gc.fillRect(deskX + deskW * 0.48, deskY - 2, 22, 2);
                gc.fillPolygon(new double[]{deskX + deskW * 0.68, deskX + deskW * 0.74, deskX + deskW * 0.71, deskX + deskW * 0.65},
                        new double[]{deskY - 16, deskY - 16, deskY - 2, deskY - 2}, 4);

                double chairX = deskX - 24;
                double seatY = floorY - 16;
                gc.setFill(Color.web("#475569"));
                gc.fillRoundRect(chairX - 3, seatY - 22, 6, 26, 2, 2);
                gc.fillRoundRect(chairX - 1, seatY, 26, 4, 2, 2);
                gc.fillRect(chairX + 3, seatY + 4, 4, floorY - (seatY + 4));
                gc.fillRect(chairX + 17, seatY + 4, 4, floorY - (seatY + 4));

                drawPixelSprite(gc, StoryCutsceneRenderer.getMinhSittingSprite(), chairX - 2, floorY - 62, 1.3);
            } else if (i == 2) {
                LinearGradient g = new LinearGradient(0, cy, 0, floorY, false, CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#05070F")), new Stop(1, Color.web("#2E1065")));
                gc.setFill(g);
                gc.fillRect(cx, cy, colW, floorY - cy);
                gc.setFill(Color.web("#181320"));
                gc.fillRect(cx, floorY, colW, cy + colH - floorY);
                gc.setStroke(rgba(148, 197, 255, 0.55));
                gc.setLineWidth(1.2);
                for (int r = 0; r < 24; r++) {
                    double h1 = hash01(r * 37 + 11);
                    double h2 = hash01(r * 53 + 29);
                    double rx = cx + ((h1 * colW - t * 95.0) % colW + colW) % colW;
                    double ry = cy + ((h2 * (floorY - cy) + t * 290.0) % (floorY - cy));
                    gc.strokeLine(rx, ry, rx - 3.5, ry + 11);
                }
                drawPixelSprite(gc, StoryCutsceneRenderer.getMinhExhaustedSprite(), cx + colW * 0.5 - 35, floorY - 30, 1.3);
            } else {
                LinearGradient g = new LinearGradient(0, cy, 0, floorY, false, CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#1E3A8A")), new Stop(0.55, Color.web("#EA580C")), new Stop(1, Color.web("#FEF08A")));
                gc.setFill(g);
                gc.fillRect(cx, cy, colW, floorY - cy);
                gc.setFill(rgba(30, 41, 59, 0.35));
                gc.fillRect(cx + colW * 0.16, floorY - 84, colW * 0.68, 84);
                gc.setFill(rgba(254, 240, 138, 0.45));
                for (int r = 0; r < 2; r++) {
                    for (int c = 0; c < 4; c++) {
                        gc.fillRect(cx + colW * 0.22 + c * (colW * 0.15), floorY - 72 + r * 24, colW * 0.10, 14);
                    }
                }
                gc.setFill(Color.web("#334155"));
                gc.fillRect(cx, floorY, colW, cy + colH - floorY);
                drawPixelSprite(gc, StoryCutsceneRenderer.getMinhStandingSprite(), cx + colW * 0.5 - 22, floorY - 64, 1.3);
            }

            gc.setFill(rgba(6, 10, 20, 0.84));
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

        gc.setFill(Color.web("#0F1220"));
        gc.fillRect(x, floorY, w, y + h - floorY);
        gc.setStroke(Color.web("#1E293B"));
        gc.setLineWidth(1.2);
        for (double gx = x + 30; gx < x + w; gx += 60) {
            gc.strokeLine(gx, floorY, gx - 18, y + h);
        }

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

        String[] bossNames = {"THE GATEKEEPER", "THE DEADLINE", "THE DOUBT", "THE PERFECTIONIST"};
        String[] tags = {"det(A) = 0", "00:00:01", "HOÀI NGHI", "99.9% ≠ 100%"};
        Color[] colors = {Color.web("#EF4444"), Color.web("#38BDF8"), Color.web("#A855F7"), Color.web("#14B8A6")};
        double[] bxRatio = {0.14, 0.33, 0.67, 0.86};
        double[] byRatio = {0.34, 0.22, 0.22, 0.34};

        Font tagFont = Font.font("Segoe UI", FontWeight.BOLD, 11.5);
        Font nameFont = Font.font("Segoe UI", FontWeight.BOLD, 11.5);

        for (int i = 0; i < 4; i++) {
            double bx = x + w * bxRatio[i];
            double by = y + h * byRatio[i] + Math.sin(t * 2.4 + i * 1.3) * 7.0;

            gc.setStroke(colors[i].deriveColor(0, 1, 1, 0.24));
            gc.setLineWidth(1.5);
            gc.strokeLine(bx, by + 32, x + w * 0.50, heroY + 24);

            RadialGradient aura = new RadialGradient(0, 0, bx, by, 62, false, CycleMethod.NO_CYCLE,
                    new Stop(0.0, colors[i].deriveColor(0, 1, 1, 0.42)),
                    new Stop(1.0, Color.TRANSPARENT));
            gc.setFill(aura);
            gc.fillOval(bx - 62, by - 62, 124, 124);

            gc.setFill(Color.web("#0B1021"));
            double[] px = {bx, bx + 14, bx + 32, bx + 22, bx, bx - 22, bx - 32, bx - 14};
            double[] py = {by - 32, by - 22, by - 30, by + 16, by + 26, by + 16, by - 30, by - 22};
            gc.fillPolygon(px, py, 8);
            gc.setStroke(colors[i]);
            gc.setLineWidth(2.2);
            gc.strokePolygon(px, py, 8);

            gc.setFill(colors[i]);
            gc.fillPolygon(new double[]{bx - 14, bx - 5, bx - 7}, new double[]{by - 8, by - 4, by - 10}, 3);
            gc.fillPolygon(new double[]{bx + 14, bx + 5, bx + 7}, new double[]{by - 8, by - 4, by - 10}, 3);

            double tagW = StoryCutsceneRenderer.measureTextWidth(tags[i], tagFont);
            double nameW = StoryCutsceneRenderer.measureTextWidth(bossNames[i], nameFont);
            double pillW = Math.max(122.0, Math.max(tagW, nameW) + 24.0);
            double pillH = 40.0;
            double pillX = bx - pillW * 0.5;
            double pillY = by + 32.0;

            gc.setFill(rgba(9, 13, 26, 0.90));
            gc.fillRoundRect(pillX, pillY, pillW, pillH, 8, 8);
            gc.setStroke(colors[i]);
            gc.setLineWidth(1.5);
            gc.strokeRoundRect(pillX, pillY, pillW, pillH, 8, 8);

            gc.setTextAlign(TextAlignment.CENTER);
            gc.setFont(tagFont);
            gc.setFill(colors[i]);
            gc.fillText(tags[i], bx, pillY + 16);

            gc.setFont(nameFont);
            gc.setFill(Color.web("#F8FAFC"));
            gc.fillText(bossNames[i], bx, pillY + 33);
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
        drawSmoothStars(gc, x, y, w, h * 0.36);

        double cx = x + w * 0.50;
        drawBuildingB1Backdrop(gc, cx, y + h * 0.14, w * 0.52, groundY, t);
        drawRealisticTree(gc, x + w * 0.08, groundY, 1.04);
        drawRealisticTree(gc, x + w * 0.92, groundY, 1.04);
        drawCampusStreetLamp(gc, x + w * 0.22, groundY, h * 0.36);
        drawCampusStreetLamp(gc, x + w * 0.78, groundY, h * 0.36);

        gc.setFill(Color.web("#1E293B"));
        gc.fillRect(x, groundY, w, y + h - groundY);
        gc.setFill(Color.web("#334155"));
        gc.fillPolygon(new double[]{cx - 80, cx + 80, cx + 250, cx - 250},
                new double[]{groundY, groundY, y + h, y + h}, 4);
        gc.setStroke(Color.web("#FACC15"));
        gc.setLineWidth(2.2);
        gc.strokeLine(cx, groundY + 8, cx, y + h);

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
        double floorY = y + h * 0.78;

        LinearGradient wall = new LinearGradient(0, y, 0, floorY, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#060B19")),
                new Stop(0.65, Color.web("#0F1D3A")),
                new Stop(1.0, Color.web("#172554")));
        gc.setFill(wall);
        gc.fillRect(x, y, w, floorY - y);

        drawLibraryCeilingLight(gc, x + w * 0.28, y + 6, floorY);
        drawLibraryCeilingLight(gc, x + w * 0.72, y + 6, floorY);

        drawRichLibraryNightWindow(gc, x + w * 0.19, y + h * 0.13, w * 0.16, h * 0.34, t);
        drawRichLibraryNightWindow(gc, x + w * 0.65, y + h * 0.13, w * 0.16, h * 0.34, t);

        drawLibraryBookshelf(gc, x + 16, y + h * 0.16, w * 0.135, floorY);
        drawLibraryBookshelf(gc, x + w - 16 - w * 0.135, y + h * 0.16, w * 0.135, floorY);

        gc.setFill(rgba(15, 23, 42, 0.85));
        gc.fillRoundRect(x + w * 0.50 - 92, y + 12, 184, 22, 5, 5);
        gc.setStroke(rgba(148, 163, 184, 0.45));
        gc.setLineWidth(1.0);
        gc.strokeRoundRect(x + w * 0.50 - 92, y + 12, 184, 22, 5, 5);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 10));
        gc.setFill(Color.web("#94A3B8"));
        gc.fillText("TẦNG 4 • PHÒNG ĐỌC TẠ QUANG BỬU", x + w * 0.50, y + 26);

        double drift = Math.sin(t * 1.8) * 4.5;
        drawFaintPeerBadge(gc, x + w * 0.26, y + h * 0.21 + drift, "★ HỌC BỔNG LOẠI A");
        drawFaintPeerBadge(gc, x + w * 0.50, y + h * 0.14 - drift * 0.7, "★ LAB NGHIÊN CỨU AI");
        drawFaintPeerBadge(gc, x + w * 0.74, y + h * 0.21 + drift, "★ THỰC TẬP SỚM");

        gc.setFill(Color.web("#334155"));
        gc.fillRect(x, floorY - 7, w, 7);
        gc.setFill(Color.web("#1E293B"));
        gc.fillRect(x, floorY, w, y + h - floorY);
        gc.setStroke(rgba(51, 65, 85, 0.65));
        gc.setLineWidth(1.1);
        for (double gx = x + 36; gx < x + w; gx += 72) {
            gc.strokeLine(gx, floorY, gx - 18, y + h);
        }

        double tableX = x + w * 0.35;
        double tableW = w * 0.36;
        double tableY = floorY - h * 0.16;
        gc.setFill(rgba(5, 8, 17, 0.42));
        gc.fillOval(tableX - 24, floorY - 3, tableW + 44, 10);

        gc.setFill(Color.web("#451A03"));
        gc.fillRect(tableX + 18, tableY + 8, 9, floorY - tableY - 6);
        gc.fillRect(tableX + tableW - 27, tableY + 8, 9, floorY - tableY - 6);
        gc.setFill(Color.web("#92400E"));
        gc.fillRoundRect(tableX, tableY, tableW, 9, 4, 4);
        gc.setStroke(Color.web("#B45309"));
        gc.setLineWidth(1.0);
        gc.strokeLine(tableX + 2, tableY + 1, tableX + tableW - 2, tableY + 1);

        WritableImage sitting = StoryCutsceneRenderer.getMinhSittingSprite();
        double scale = 1.92;
        double sw = sitting.getWidth() * scale;
        double sh = sitting.getHeight() * scale;
        double heroX = tableX - sw * 0.62;
        double heroY = floorY - sh + 2;
        double seatY = floorY - 12.0 * scale;

        double chairBackX = heroX - 10;
        double chairSeatW = sw * 0.78;
        gc.setFill(Color.web("#475569"));
        gc.fillRoundRect(chairBackX, seatY - 46, 10, 50, 4, 4);
        gc.setStroke(Color.web("#94A3B8"));
        gc.setLineWidth(1.5);
        gc.strokeRoundRect(chairBackX, seatY - 46, 10, 50, 4, 4);

        gc.setFill(Color.web("#64748B"));
        gc.fillRoundRect(chairBackX + 2, seatY, chairSeatW, 8, 3, 3);
        gc.strokeRoundRect(chairBackX + 2, seatY, chairSeatW, 8, 3, 3);
        gc.fillRect(chairBackX + 7, seatY + 8, 6, floorY - (seatY + 8));
        gc.fillRect(chairBackX + chairSeatW - 11, seatY + 8, 6, floorY - (seatY + 8));

        drawPixelSprite(gc, sitting, heroX, heroY, scale);

        gc.setFill(Color.web("#DC2626"));
        gc.fillRect(tableX + 22, tableY - 8, 44, 8);
        gc.setFill(Color.web("#0284C7"));
        gc.fillRect(tableX + 25, tableY - 15, 38, 7);
        gc.setFill(Color.web("#F8FAFC"));
        gc.fillRect(tableX + 27, tableY - 21, 34, 6);
        gc.setFill(Color.web("#16A34A"));
        gc.fillRect(tableX + 29, tableY - 26, 30, 5);

        double lapX = tableX + 94;
        RadialGradient screenGlow = new RadialGradient(0, 0, lapX + 24, tableY - 18, 78, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, rgba(56, 189, 248, 0.50)),
                new Stop(1.0, Color.TRANSPARENT));
        gc.setFill(screenGlow);
        gc.fillOval(lapX - 54, tableY - 96, 156, 156);
        gc.setFill(Color.web("#94A3B8"));
        gc.fillRect(lapX, tableY - 3, 46, 3);
        gc.fillPolygon(new double[]{lapX + 40, lapX + 50, lapX + 46, lapX + 36},
                new double[]{tableY - 32, tableY - 32, tableY - 2, tableY - 2}, 4);
        gc.setStroke(Color.web("#38BDF8"));
        gc.setLineWidth(1.8);
        gc.strokeLine(lapX + 39, tableY - 29, lapX + 36, tableY - 5);

        double notesX = tableX + 162;
        gc.setFill(Color.web("#F8FAFC"));
        gc.fillPolygon(new double[]{notesX, notesX + 38, notesX + 44, notesX + 6},
                new double[]{tableY - 3, tableY - 3, tableY, tableY}, 4);
        double cupPenX = tableX + 216;
        gc.setFill(Color.web("#475569"));
        gc.fillRect(cupPenX, tableY - 14, 12, 14);
        gc.setStroke(Color.web("#FACC15"));
        gc.setLineWidth(1.6);
        gc.strokeLine(cupPenX + 3, tableY - 14, cupPenX + 1, tableY - 22);
        gc.setStroke(Color.web("#38BDF8"));
        gc.setLineWidth(1.6);
        gc.strokeLine(cupPenX + 8, tableY - 14, cupPenX + 11, tableY - 21);

        double mugX = tableX + 240;
        gc.setFill(Color.web("#E2E8F0"));
        gc.fillRoundRect(mugX, tableY - 12, 13, 12, 3, 3);
        gc.setStroke(Color.web("#94A3B8"));
        gc.setLineWidth(1.4);
        gc.strokeOval(mugX + 11, tableY - 10, 5, 7);
        double steamShift = Math.sin(t * 2.6) * 2.5;
        gc.setStroke(rgba(226, 232, 240, 0.35));
        gc.setLineWidth(1.3);
        gc.strokeLine(mugX + 4, tableY - 15, mugX + 4 + steamShift, tableY - 25);
        gc.strokeLine(mugX + 9, tableY - 16, mugX + 9 - steamShift, tableY - 27);

        double lampBaseX = tableX + tableW - 34;
        RadialGradient deskLampGlow = new RadialGradient(0, 0, lampBaseX - 8, tableY - 28, 72, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, rgba(253, 224, 71, 0.34)),
                new Stop(0.55, rgba(250, 204, 21, 0.12)),
                new Stop(1.0, Color.TRANSPARENT));
        gc.setFill(deskLampGlow);
        gc.fillOval(lampBaseX - 80, tableY - 100, 144, 144);
        gc.setFill(Color.web("#B45309"));
        gc.fillRect(lampBaseX - 8, tableY - 4, 18, 4);
        gc.fillRect(lampBaseX, tableY - 34, 3, 30);
        gc.setFill(Color.web("#15803D"));
        gc.fillPolygon(new double[]{lampBaseX - 18, lampBaseX + 12, lampBaseX + 8, lampBaseX - 14},
                new double[]{tableY - 34, tableY - 34, tableY - 43, tableY - 43}, 4);
        gc.setStroke(Color.web("#FACC15"));
        gc.setLineWidth(1.2);
        gc.strokeLine(lampBaseX - 16, tableY - 34, lampBaseX + 10, tableY - 34);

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
                new Stop(0.0, Color.web("#03060E")),
                new Stop(0.55, Color.web("#0F172A")),
                new Stop(1.0, Color.web("#1E293B")));
        gc.setFill(sky);
        gc.fillRect(x, y, w, groundY - y);

        drawStadiumGrandstandBackdrop(gc, x, groundY, w, h);

        drawStadiumLightMast(gc, x + w * 0.16, groundY, h * 0.46, 1.0);
        drawStadiumLightMast(gc, x + w * 0.84, groundY, h * 0.46, -1.0);

        LinearGradient trackGrad = new LinearGradient(0, groundY, 0, y + h, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#3B0A0A")),
                new Stop(0.55, Color.web("#581111")),
                new Stop(1.0, Color.web("#2B0707")));
        gc.setFill(trackGrad);
        gc.fillRect(x, groundY, w, y + h - groundY);

        gc.setStroke(rgba(248, 250, 252, 0.34));
        gc.setLineWidth(1.5);
        gc.strokeLine(x, groundY + 16, x + w, groundY + 16);
        gc.strokeLine(x, groundY + 42, x + w, groundY + 42);
        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 12));
        gc.setFill(rgba(248, 250, 252, 0.28));
        gc.fillText("2", x + w * 0.28, groundY + 34);
        gc.fillText("3", x + w * 0.72, groundY + 34);

        double p1x = x + w * 0.19;
        double p1y = groundY + 30;
        double p2x = x + w * 0.79;
        double p2y = groundY + 34;
        gc.setFill(rgba(186, 230, 253, 0.14));
        gc.fillOval(p1x - 64, p1y - 7, 128, 14);
        gc.fillOval(p2x - 68, p2y - 7, 136, 14);
        drawRainSplashRipple(gc, p1x - 16, p1y, frac01(t * 1.4));
        drawRainSplashRipple(gc, p1x + 22, p1y + 2, frac01(t * 1.4 + 0.45));
        drawRainSplashRipple(gc, p2x - 18, p2y - 1, frac01(t * 1.3 + 0.25));
        drawRainSplashRipple(gc, p2x + 20, p2y + 2, frac01(t * 1.3 + 0.72));

        double cx = x + w * 0.50;
        double benchW = 152.0;
        double seatY = groundY - 22.0;
        gc.setFill(rgba(3, 6, 14, 0.42));
        gc.fillOval(cx - benchW * 0.5 - 6, groundY - 3, benchW + 12, 9);
        drawParkBenchFront(gc, cx - benchW * 0.5, seatY, groundY, benchW);

        WritableImage frontSit = getMinhFrontSittingSprite();
        double scale = 1.92;
        double sw = frontSit.getWidth() * scale;
        double heroX = cx - sw * 0.5;
        double heroY = seatY - 30.0 * scale + 2.0;
        drawPixelSprite(gc, frontSit, heroX, heroY, scale);

        drawNaturalRainfall(gc, x, y, w, h, groundY, t);
    }

    private static void renderTransYear3KtxMirror(GraphicsContext gc, double x, double y, double w, double h, double t) {
        double floorY = y + h * 0.79;
        LinearGradient wall = new LinearGradient(0, y, 0, floorY, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#090717")),
                new Stop(0.65, Color.web("#170C2E")),
                new Stop(1.0, Color.web("#0D0B1A")));
        gc.setFill(wall);
        gc.fillRect(x, y, w, floorY - y);

        drawRichLibraryNightWindow(gc, x + w * 0.08, y + h * 0.14, w * 0.16, h * 0.34, t);

        gc.setFill(Color.web("#111827"));
        gc.fillRect(x, floorY, w, y + h - floorY);
        gc.setStroke(Color.web("#1E293B"));
        gc.setLineWidth(1.2);
        for (double gx = x + 32; gx < x + w; gx += 64) {
            gc.strokeLine(gx, floorY, gx - 14, y + h);
        }

        double cx = x + w * 0.50;
        double deskW = 240;
        double deskY = floorY - 56;
        gc.setFill(Color.web("#1E293B"));
        gc.fillRect(cx - deskW * 0.5 + 12, deskY + 8, 8, floorY - deskY - 8);
        gc.fillRect(cx + deskW * 0.5 - 20, deskY + 8, 8, floorY - deskY - 8);
        gc.setFill(Color.web("#334155"));
        gc.fillRoundRect(cx - deskW * 0.5, deskY, deskW, 8, 3, 3);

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

        WritableImage minhStand = StoryCutsceneRenderer.getMinhStandingSprite();
        double scale = 1.85;
        double sw = minhStand.getWidth() * scale;
        double sh = minhStand.getHeight() * scale;
        drawPixelSprite(gc, minhStand, cx - 185, floorY - sh + 2, scale);

        WritableImage shadowSelf = getMinhShadowSprite();
        drawPixelSprite(gc, shadowSelf, cx + 185 - sw, floorY - sh + 2, scale);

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

        gc.setFill(Color.web("#CBD5E1"));
        gc.fillRect(x, groundY, w, y + h - groundY);
        gc.setStroke(Color.web("#94A3B8"));
        gc.setLineWidth(1.2);
        for (double gx = x + 36; gx < x + w; gx += 72) {
            gc.strokeLine(gx, groundY, gx - 18, y + h);
        }

        // Tòa nhà C1 chuẩn thực tế đặt vững chắc chạm khít mặt sân groundY
        drawBuildingC1Backdrop(gc, x + w * 0.50, groundY - h * 0.52, w * 0.78, groundY, t);

        drawRealisticTree(gc, x + w * 0.06, groundY + 1, 1.08);
        drawRealisticTree(gc, x + w * 0.94, groundY + 1, 1.08);
        drawTwinGlobeStreetLamp(gc, x + w * 0.13, groundY + 1, h * 0.36, true);
        drawTwinGlobeStreetLamp(gc, x + w * 0.87, groundY + 1, h * 0.36, true);

        drawWoodenParkBench(gc, x + w * 0.16, groundY + 6, 72);
        drawWoodenParkBench(gc, x + w * 0.74, groundY + 6, 72);

        double cx = x + w * 0.50;
        double scale = 1.78;
        drawPixelFriend(gc, getTuanSprite(false), cx - 126, groundY + 2, scale, "TUẤN");

        WritableImage minhFront = StoryCutsceneRenderer.getMinhFrontSprite();
        double mw = minhFront.getWidth() * scale;
        gc.setFill(rgba(15, 23, 42, 0.28));
        gc.fillOval(cx - mw * 0.5, groundY - 1, mw, 8);
        drawPixelSprite(gc, minhFront, cx - mw * 0.5, groundY - minhFront.getHeight() * scale + 4, scale);
        drawNameTag(gc, cx, groundY + 20, "MINH KHÔI", true);

        drawPixelFriend(gc, getLinhSprite(false), cx + 66, groundY + 2, scale, "LINH");

        for (int i = 0; i < 14; i++) {
            double px = x + ((i * 73.0 + t * 18.0 + Math.sin(t + i) * 10.0) % w + w) % w;
            double py = y + ((i * 41.0 + t * 12.0) % (groundY - y));
            gc.setFill(rgba(254, 240, 138, 0.68));
            gc.fillOval(px, py, 3.2, 3.2);
        }

        gc.setFill(rgba(15, 23, 42, 0.88));
        gc.fillRoundRect(cx - 145, y + h * 0.06, 290, 32, 8, 8);
        gc.setStroke(Color.web("#FACC15"));
        gc.setLineWidth(1.5);
        gc.strokeRoundRect(cx - 145, y + h * 0.06, 290, 32, 8, 8);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        gc.setFill(Color.web("#FEF08A"));
        gc.fillText("★ DỰ ÁN NĂM TƯ — CÙNG ĐỨNG DẬY ★", cx, y + h * 0.06 + 21);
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

        gc.setFill(Color.web("#CBD5E1"));
        gc.fillRect(x, floorY, w, y + h - floorY);

        gc.save();
        gc.setGlobalAlpha(0.38 + 0.10 * Math.sin(t * 2.0));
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
        double floorY = y + h * 0.77;
        double ceilingH = 24.0;

        // 1. Tường hành lang Bách Khoa tông xanh xám trầm ấm sang trọng
        LinearGradient wall = new LinearGradient(0, y, 0, floorY, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#0B1120")),
                new Stop(0.55, Color.web("#1E293B")),
                new Stop(1.0, Color.web("#273549")));
        gc.setFill(wall);
        gc.fillRect(x, y, w, floorY - y);

        // Ốp gỗ gụ chân tường (Wainscoting) có phào chỉ nổi
        double wainscotY = floorY - h * 0.21;
        gc.setFill(Color.web("#2C1A12"));
        gc.fillRect(x, wainscotY, w, floorY - wainscotY);
        gc.setFill(Color.web("#78350F"));
        gc.fillRect(x, wainscotY - 4, w, 4.5);
        gc.setFill(Color.web("#B45309"));
        gc.fillRect(x, wainscotY - 1.5, w, 1.5);
        gc.setStroke(rgba(180, 83, 9, 0.32));
        gc.setLineWidth(1.0);
        for (double wx = x + 22; wx < x + w; wx += 44) {
            gc.strokeRect(wx, wainscotY + 6, 32, floorY - wainscotY - 12);
        }

        // Dầm trần kiến trúc
        gc.setFill(Color.web("#090E1A"));
        gc.fillRect(x, y, w, ceilingH);
        gc.setFill(Color.web("#334155"));
        gc.fillRect(x, y + ceilingH - 3, w, 3);

        // 2. CỬA SỔ TOÀN CẢNH Ở TRUNG TÂM NHÌN RA KHUÔN VIÊN BÁCH KHOA LÚC BÌNH MINH
        double winW = w * 0.46;
        double winH = h * 0.53;
        double winX = x + (w - winW) * 0.5;
        double winY = y + ceilingH + 16;
        double winHorizonY = winY + winH * 0.76;

        gc.save();
        gc.beginPath();
        gc.rect(winX, winY, winW, winH);
        gc.clip();

        // Bầu trời bình minh chuyển sắc tự nhiên — không có hình tròn dán đè giả tạo
        LinearGradient dawnGlass = new LinearGradient(0, winY, 0, winHorizonY, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#0369A1")),
                new Stop(0.32, Color.web("#0284C7")),
                new Stop(0.62, Color.web("#38BDF8")),
                new Stop(0.84, Color.web("#FDBA74")),
                new Stop(0.95, Color.web("#FDE68A")),
                new Stop(1.0, Color.web("#FEF9C3")));
        gc.setFill(dawnGlass);
        gc.fillRect(winX, winY, winW, winHorizonY - winY);

        // Quầng tán xạ bình minh hòa mượt vào đường chân trời (không lộ viền tròn)
        double sunX = winX + winW * 0.50;
        double sunY = winHorizonY - 16;
        RadialGradient horizonScatter = new RadialGradient(0, 0, sunX, sunY, winW * 0.52, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, rgba(255, 251, 235, 0.58)),
                new Stop(0.25, rgba(254, 240, 138, 0.34)),
                new Stop(0.55, rgba(251, 146, 60, 0.14)),
                new Stop(0.82, rgba(251, 146, 60, 0.04)),
                new Stop(1.0, Color.TRANSPARENT));
        gc.setFill(horizonScatter);
        gc.fillRect(winX, winY, winW, winHorizonY - winY);

        // Mây bình minh mềm mại bắt nắng hồng vàng
        gc.setFill(rgba(255, 251, 235, 0.52));
        drawCloud(gc, winX + 26, winY + 18, 0.54);
        drawCloud(gc, winX + winW - 94, winY + 24, 0.48);

        // Bóng dáng tòa nhà C1 & cột cờ đỏ sao vàng phía xa khuôn viên
        double miniC1W = winW * 0.62;
        double miniC1X = sunX - miniC1W * 0.5;
        double miniC1H = 44.0;
        gc.setFill(rgba(241, 245, 249, 0.78));
        gc.fillRect(miniC1X, winHorizonY - miniC1H, miniC1W, miniC1H);
        gc.setFill(rgba(254, 240, 138, 0.65));
        gc.fillRect(miniC1X - 2, winHorizonY - miniC1H - 3, miniC1W + 4, 3);
        gc.setFill(rgba(15, 118, 110, 0.38));
        for (int r = 0; r < 2; r++) {
            for (int c = 0; c < 8; c++) {
                gc.fillRect(miniC1X + 10 + c * (miniC1W - 20) / 8.0, winHorizonY - miniC1H + 8 + r * 14, 12, 8);
            }
        }
        // Cột cờ đỏ sao vàng
        gc.setStroke(Color.web("#E2E8F0"));
        gc.setLineWidth(1.2);
        gc.strokeLine(sunX - 22, winHorizonY - miniC1H - 16, sunX - 22, winHorizonY - miniC1H);
        gc.setFill(Color.web("#DC2626"));
        gc.fillRect(sunX - 21, winHorizonY - miniC1H - 16, 11, 7);
        gc.setFill(Color.web("#FACC15"));
        gc.fillOval(sunX - 17, winHorizonY - miniC1H - 14, 2.5, 2.5);

        // Thảm cỏ xanh & hàng cây có ĐẦY ĐỦ THÂN CÂY, CÀNH VÀ TÁN LÁ PHÂN TẦNG
        gc.setFill(Color.web("#15803D"));
        gc.fillRect(winX, winHorizonY - 6, winW, 8);
        drawWindowRealisticTree(gc, winX + 24, winHorizonY - 2, 0.60);
        drawWindowRealisticTree(gc, winX + 70, winHorizonY - 2, 0.46);
        drawWindowRealisticTree(gc, winX + winW - 70, winHorizonY - 2, 0.46);
        drawWindowRealisticTree(gc, winX + winW - 24, winHorizonY - 2, 0.60);

        // Đèn đường hai bóng cầu đặc trưng khuôn viên Bách Khoa
        drawTwinGlobeStreetLamp(gc, winX + 47, winHorizonY - 2, 42, true);
        drawTwinGlobeStreetLamp(gc, winX + winW - 47, winHorizonY - 2, 42, true);

        // Sân quảng trường đá lát & Cổng Parabol trắng nổi bật (không thảm đỏ)
        gc.setFill(Color.web("#94A3B8"));
        gc.fillRect(winX, winHorizonY, winW, winY + winH - winHorizonY);
        gc.setFill(Color.web("#CBD5E1"));
        gc.fillRect(winX, winHorizonY, winW, 4);
        gc.setStroke(rgba(100, 116, 139, 0.45));
        gc.setLineWidth(1.0);
        for (double gx = winX + 24; gx < winX + winW; gx += 36) {
            gc.strokeLine(gx, winHorizonY, gx - 10, winY + winH);
        }

        double archSpan = winW * 0.23;
        gc.setStroke(Color.web("#94A3B8"));
        gc.setLineWidth(9.0);
        strokeParabolCurve(gc, sunX - 3, winY + winH * 0.22, winHorizonY, archSpan);
        gc.setStroke(Color.web("#FFFFFF"));
        gc.setLineWidth(7.5);
        strokeParabolCurve(gc, sunX + 1, winY + winH * 0.22, winHorizonY, archSpan);

        // Chân đế cổng Parabol
        gc.setFill(Color.web("#E2E8F0"));
        gc.fillRect(sunX - archSpan - 9, winHorizonY - 10, 18, 10);
        gc.fillRect(sunX + archSpan - 9, winHorizonY - 10, 18, 10);
        gc.setFill(Color.web("#B91C1C"));
        gc.fillRect(sunX - archSpan - 4, winHorizonY - 7, 8, 5);
        gc.fillRect(sunX + archSpan - 4, winHorizonY - 7, 8, 5);
        gc.restore();

        // Khung cửa sổ chia 4 ô sắc nét
        gc.setStroke(Color.web("#E2E8F0"));
        gc.setLineWidth(3.8);
        gc.strokeRect(winX, winY, winW, winH);
        gc.setLineWidth(2.4);
        gc.strokeLine(winX + winW * 0.5, winY, winX + winW * 0.5, winY + winH);
        gc.strokeLine(winX, winY + winH * 0.54, winX + winW, winY + winH * 0.54);
        gc.setFill(Color.web("#CBD5E1"));
        gc.fillRect(winX - 7, winY + winH, winW + 14, 6);

        // Hai cột trụ kiến trúc có rãnh & chân đế hai bên cửa sổ
        drawHallFlutedPillar(gc, winX - 28, y + ceilingH, floorY);
        drawHallFlutedPillar(gc, winX + winW + 4, y + ceilingH, floorY);

        // 3. BÊN TRÁI: BẢNG KỶ NIỆM 5 NĂM VỚI 4 BỨC TRANH PIXEL-ART CÓ NỘI DUNG RÕ RÀNG
        double leftSpaceW = winX - 34 - x;
        double boardX = x + 16;
        double boardY = y + ceilingH + 22;
        double boardW = Math.min(182.0, leftSpaceW - 14.0);
        double boardH = h * 0.43;
        if (boardW >= 124) {
            gc.setFill(Color.web("#3E2723"));
            gc.fillRoundRect(boardX - 4, boardY - 4, boardW + 8, boardH + 8, 8, 8);
            gc.setFill(Color.web("#0F172A"));
            gc.fillRoundRect(boardX, boardY, boardW, boardH, 6, 6);
            gc.setStroke(Color.web("#FACC15"));
            gc.setLineWidth(1.5);
            gc.strokeRoundRect(boardX, boardY, boardW, boardH, 6, 6);

            gc.setFill(Color.web("#991B1B"));
            gc.fillRoundRect(boardX + 7, boardY + 6, boardW - 14, 17, 4, 4);
            gc.setTextAlign(TextAlignment.CENTER);
            gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 9.0));
            gc.setFill(Color.web("#FEF08A"));
            gc.fillText("HÀNH TRÌNH 5 NĂM • K69", boardX + boardW * 0.5, boardY + 17.5);

            double pW = (boardW - 22) * 0.5;
            double pH = (boardH - 36) * 0.5;
            for (int idx = 0; idx < 4; idx++) {
                int r = idx / 2;
                int c = idx % 2;
                double px = boardX + 8 + c * (pW + 6);
                double py = boardY + 28 + r * (pH + 6);
                drawStoryMiniPainting(gc, px, py, pW, pH, idx);
            }
        }

        // 4. BÊN PHẢI: CHẬU CÂY LÁ XANH CHI TIẾT + GHẾ BĂNG GỖ + BÓ HOA & CUỘN BẰNG TỐT NGHIỆP
        double rightSpaceStart = winX + winW + 36;
        double rightSpaceW = (x + w) - rightSpaceStart - 12;
        if (rightSpaceW >= 100) {
            drawIndoorPottedPlant(gc, rightSpaceStart + 24, floorY);
            double benchX = rightSpaceStart + 50;
            double benchW = Math.min(92.0, rightSpaceW - 54);
            if (benchW >= 50) {
                drawWoodenParkBench(gc, benchX, floorY, benchW);
                gc.setFill(Color.web("#16A34A"));
                gc.fillPolygon(new double[]{benchX + 14, benchX + 27, benchX + 23, benchX + 16},
                        new double[]{floorY - 19, floorY - 19, floorY - 14, floorY - 14}, 4);
                gc.setFill(Color.web("#FACC15"));
                gc.fillOval(benchX + 13, floorY - 23, 6, 6);
                gc.fillOval(benchX + 20, floorY - 24, 6, 6);
                gc.setFill(Color.web("#EA580C"));
                gc.fillOval(benchX + 16, floorY - 21, 5, 5);

                gc.setFill(Color.web("#F8FAFC"));
                gc.fillRoundRect(benchX + 34, floorY - 17, 18, 4.5, 2, 2);
                gc.setFill(Color.web("#DC2626"));
                gc.fillRect(benchX + 42, floorY - 17.5, 3, 5.5);
            }
        }

        // 5. SÀN GẠCH ĐÁ HOA CƯƠNG BÓNG & HIỆU ỨNG ÁNH SÁNG TỰ NHIÊN (KHÔNG VIỀN HÌNH NÓN/TRÒN)
        gc.setFill(Color.web("#CBD5E1"));
        gc.fillRect(x, floorY, w, y + h - floorY);
        gc.setStroke(Color.web("#94A3B8"));
        gc.setLineWidth(1.0);
        for (double gx = x + 40; gx < x + w; gx += 80) {
            gc.strokeLine(gx, floorY, gx - 20, y + h);
        }

        // Khuếch tán ánh sáng ban mai mềm mại từ cửa sổ lan tỏa xuống sàn gạch (tán xạ tự nhiên, không viền sắc)
        double floorMidY = floorY + (y + h - floorY) * 0.45;
        RadialGradient floorDaylightWash = new RadialGradient(
                0, 0, winX + winW * 0.5, floorY + 12, winW * 0.72, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, rgba(254, 249, 195, 0.34)),
                new Stop(0.32, rgba(253, 224, 71, 0.18)),
                new Stop(0.65, rgba(254, 240, 138, 0.06)),
                new Stop(1.0, Color.TRANSPARENT)
        );
        gc.setFill(floorDaylightWash);
        gc.fillRect(x, floorY, w, y + h - floorY);

        // Dải sáng nắng ban mai khuếch tán nhẹ trong không khí trước cửa sổ (mờ dần mọi phía)
        RadialGradient windowAirDiffusion = new RadialGradient(
                0, 0, winX + winW * 0.5, winY + winH * 0.72, winW * 0.65, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, rgba(254, 249, 195, 0.16)),
                new Stop(0.45, rgba(253, 224, 71, 0.07)),
                new Stop(0.80, rgba(254, 240, 138, 0.02)),
                new Stop(1.0, Color.TRANSPARENT)
        );
        gc.setFill(windowAirDiffusion);
        gc.fillRect(x, y + ceilingH, w, y + h - (y + ceilingH));

        // Bóng đố cửa giữa mờ nhẹ trên sàn đá bóng
        LinearGradient mullionShadow = new LinearGradient(0, floorY, 0, y + h, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, rgba(71, 85, 105, 0.12)),
                new Stop(1.0, Color.TRANSPARENT));
        gc.setFill(mullionShadow);
        gc.fillRect(winX + winW * 0.5 - 4, floorY, 8, y + h - floorY);

        // 3 đèn thả trần thủy tinh tỏa ánh sáng ấm áp tự nhiên (không có hình nón sắc cạnh)
        double[] lampRatios = {0.14, 0.50, 0.86};
        for (double lr : lampRatios) {
            drawPendantCeilingLamp(gc, x + w * lr, y + ceilingH, floorY);
        }

        // 6. NHÂN VẬT BÊN TRÁI (MINH KHÔI TUỔI 18) & BÊN PHẢI (MINH KHÔI TỐT NGHIỆP) + PHẢN CHIẾU SÀN
        WritableImage freshman = getMinhFreshmanSprite();
        double fScale = 1.85;
        double fW = freshman.getWidth() * fScale;
        double fH = freshman.getHeight() * fScale;
        double fX = winX + 44;
        double fY = floorY - fH + 2;

        // Bóng phản chiếu mờ trên nền đá bóng
        gc.save();
        gc.setGlobalAlpha(0.11);
        gc.translate(0, floorY * 2 + 2);
        gc.scale(1.0, -0.45);
        drawPixelSprite(gc, freshman, fX, fY, fScale);
        gc.restore();

        gc.setFill(rgba(15, 23, 42, 0.16));
        gc.fillOval(fX + 8, floorY - 2, fW - 16, 7);
        gc.save();
        gc.setGlobalAlpha(0.80 + 0.12 * Math.sin(t * 2.0));
        drawPixelSprite(gc, freshman, fX, fY, fScale);
        gc.restore();

        WritableImage grad = getMinhGraduateSprite();
        double gScale = 1.92;
        double gW = grad.getWidth() * gScale;
        double gH = grad.getHeight() * gScale;
        double gX = winX + winW - 114;
        double gY = floorY - gH + 2;

        gc.save();
        gc.setGlobalAlpha(0.13);
        gc.translate(0, floorY * 2 + 2);
        gc.scale(1.0, -0.45);
        drawPixelSprite(gc, grad, gX, gY, gScale);
        gc.restore();

        gc.setFill(rgba(15, 23, 42, 0.26));
        gc.fillOval(gX + 8, floorY - 2, gW - 16, 8);
        drawPixelSprite(gc, grad, gX, gY, gScale);

        // Hạt bụi vàng đa tầng lấp lánh nhẹ trong không khí ban mai
        for (int i = 0; i < 32; i++) {
            double p = frac01(t * (0.28 + hash01(i * 19 + 3) * 0.18) + hash01(i * 41 + 7));
            double sway = Math.sin(t * 1.6 + i * 1.3) * 8.0;
            double px = winX + 16 + hash01(i * 67 + 11) * (winW - 32) + sway;
            double py = floorY - p * (h * 0.58);
            double fade = Math.sin(p * Math.PI);
            double r = (i % 3 == 0) ? 2.4 : 1.6;
            gc.setFill(rgba(254, 249, 195, fade * 0.72));
            gc.fillOval(px - r, py - r, r * 2, r * 2);
        }
    }

    private static void renderOutro02GraduationStageGown(GraphicsContext gc, double x, double y, double w, double h, double t) {
        double stageY = y + h * 0.77;

        LinearGradient bg = new LinearGradient(0, y, 0, stageY, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#2B0909")),
                new Stop(0.55, Color.web("#7F1D1D")),
                new Stop(1.0, Color.web("#991B1B")));
        gc.setFill(bg);
        gc.fillRect(x, y, w, stageY - y);

        gc.setFill(Color.web("#450A0A"));
        gc.fillRect(x, y, w * 0.11, stageY - y);
        gc.fillRect(x + w * 0.89, y, w * 0.11, stageY - y);

        double cx = x + w * 0.50;
        RadialGradient stageGlow = new RadialGradient(0, 0, cx, stageY - 80, 260, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, rgba(254, 240, 138, 0.22)),
                new Stop(0.55, rgba(253, 224, 71, 0.08)),
                new Stop(1.0, Color.TRANSPARENT));
        gc.setFill(stageGlow);
        gc.fillRect(x, y, w, stageY - y);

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

        gc.setFill(Color.web("#451A03"));
        gc.fillRect(x + w * 0.18, stageY - 64, 46, 64);
        gc.setFill(Color.web("#92400E"));
        gc.fillRect(x + w * 0.17, stageY - 70, 54, 8);

        gc.setFill(Color.web("#78350F"));
        gc.fillRect(x, stageY, w, y + h - stageY);
        gc.setFill(Color.web("#B91C1C"));
        gc.fillRect(x + w * 0.14, stageY, w * 0.72, y + h - stageY);
        gc.setFill(Color.web("#FACC15"));
        gc.fillRect(x, stageY, w, 4);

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
        gc.fillOval(gradX + 8, stageY - 3, gradW - 16, 9);

        drawPixelSprite(gc, advisor, advX, stageY - advH + 2, scale);
        drawPixelSprite(gc, graduate, gradX, stageY - gradH + 2, scale);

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

        LinearGradient sunset = new LinearGradient(0, y, 0, groundY, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#1E3A8A")),
                new Stop(0.45, Color.web("#EA580C")),
                new Stop(0.78, Color.web("#F59E0B")),
                new Stop(1.0, Color.web("#FEF08A")));
        gc.setFill(sunset);
        gc.fillRect(x, y, w, groundY - y);

        double sunX = x + w * 0.76;
        double sunY = groundY - h * 0.42;
        RadialGradient sunAura = new RadialGradient(0, 0, sunX, sunY, 210, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, rgba(254, 249, 195, 0.90)),
                new Stop(0.28, rgba(253, 224, 71, 0.42)),
                new Stop(0.62, rgba(251, 146, 60, 0.14)),
                new Stop(1.0, Color.TRANSPARENT));
        gc.setFill(sunAura);
        gc.fillOval(sunX - 210, sunY - 210, 420, 420);
        gc.setFill(Color.web("#FEF9C3"));
        gc.fillOval(sunX - 22, sunY - 22, 44, 44);

        drawTaQuangBuuBackdrop(gc, x + w * 0.80, y + h * 0.20, w * 0.30, groundY, true);

        drawRealisticTree(gc, x + w * 0.06, groundY, 1.04);
        drawRealisticTree(gc, x + w * 0.18, groundY, 0.84);
        drawRealisticTree(gc, x + w * 0.95, groundY, 1.04);
        drawCampusStreetLamp(gc, x + w * 0.13, groundY, h * 0.38);

        double archCx = x + w * 0.36;
        double archTopY = y + h * 0.14;
        double halfSpan = w * 0.165;
        drawParabolGateArchitecture(gc, x, w, archCx, archTopY, groundY, halfSpan);
        drawCampusSidewalkAndRoad(gc, x, y, w, h, groundY, archCx - halfSpan, archCx + halfSpan);

        WritableImage graduate = getMinhGraduateSprite();
        double scale = 1.90;
        double sw = graduate.getWidth() * scale;
        double sh = graduate.getHeight() * scale;
        double heroX = archCx + halfSpan * 0.38;
        double heroY = groundY + 6 - sh;
        gc.setFill(rgba(15, 23, 42, 0.32));
        gc.fillOval(heroX + 8, groundY + 3, sw - 16, 8);
        drawPixelSprite(gc, graduate, heroX, heroY, scale);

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

        gc.setFill(rgba(10, 15, 30, 0.96));
        gc.fillRoundRect(phoneX, phoneY, phoneW, phoneH, 18, 18);
        gc.setStroke(Color.web("#FACC15"));
        gc.setLineWidth(2.4);
        gc.strokeRoundRect(phoneX, phoneY, phoneW, phoneH, 18, 18);

        gc.setFill(Color.web("#1E293B"));
        gc.fillRoundRect(phoneX + 8, phoneY + 8, phoneW - 16, 36, 12, 12);
        gc.setFill(Color.web("#22C55E"));
        gc.fillOval(phoneX + 22, phoneY + 21, 10, 10);
        gc.setTextAlign(TextAlignment.LEFT);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        gc.setFill(Color.web("#F8FAFC"));
        gc.fillText("TUẤN (BẠN THÂN K69)  •  Đang hoạt động", phoneX + 40, phoneY + 31);

        gc.setFill(Color.web("#1E293B"));
        gc.fillRoundRect(phoneX + 20, phoneY + 56, 355, 62, 12, 12);
        gc.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 14));
        gc.setFill(Color.web("#F8FAFC"));
        gc.fillText("Ê, tốt nghiệp rồi. Quán trà đá đủ cả Linh", phoneX + 34, phoneY + 80);
        gc.fillText("với Nam rồi đấy. Giờ đi đâu tiếp?", phoneX + 34, phoneY + 102);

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
                new Stop(0.0, Color.web("#080C1A")),
                new Stop(0.5, Color.web("#17153B")),
                new Stop(1.0, Color.web("#0B1120")));
        gc.setFill(bg);
        gc.fillRect(x, y, w, h);

        RadialGradient backdropGlow = new RadialGradient(0, 0, x + w * 0.5, y + h * 0.5, w * 0.45, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, rgba(250, 204, 21, 0.16)),
                new Stop(0.6, rgba(56, 189, 248, 0.06)),
                new Stop(1.0, Color.TRANSPARENT));
        gc.setFill(backdropGlow);
        gc.fillRect(x, y, w, h);

        Color[] bokehColors = {rgba(250, 204, 21, 0.24), rgba(248, 113, 113, 0.20), rgba(56, 189, 248, 0.22), rgba(74, 222, 128, 0.20)};
        for (int i = 0; i < 28; i++) {
            double bx = x + hash01(i * 31 + 7) * w;
            double by = y + hash01(i * 47 + 13) * h;
            double r = 6.0 + hash01(i * 19 + 5) * 14.0 + Math.sin(t * 1.8 + i) * 2.0;
            gc.setFill(bokehColors[i % bokehColors.length]);
            gc.fillOval(bx - r, by - r, r * 2, r * 2);
        }

        double frameW = 630.0;
        double frameH = h - 22.0;
        double fx = x + (w - frameW) * 0.5;
        double fy = y + 11.0;

        gc.setFill(rgba(2, 4, 10, 0.55));
        gc.fillRoundRect(fx + 6, fy + 8, frameW, frameH, 12, 12);

        gc.setFill(Color.web("#FFFBEB"));
        gc.fillRoundRect(fx, fy, frameW, frameH, 10, 10);
        gc.setStroke(Color.web("#F59E0B"));
        gc.setLineWidth(2.4);
        gc.strokeRoundRect(fx, fy, frameW, frameH, 10, 10);
        gc.setStroke(rgba(217, 119, 6, 0.35));
        gc.setLineWidth(1.0);
        gc.strokeRoundRect(fx + 5, fy + 5, frameW - 10, frameH - 10, 7, 7);

        double photoX = fx + 18;
        double photoY = fy + 16;
        double photoW = frameW - 36;
        double photoH = frameH - 80;
        double floorY = photoY + photoH * 0.80;

        gc.save();
        gc.beginPath();
        gc.rect(photoX, photoY, photoW, photoH);
        gc.clip();

        LinearGradient photoSky = new LinearGradient(0, photoY, 0, floorY, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#0284C7")),
                new Stop(0.55, Color.web("#7DD3FC")),
                new Stop(1.0, Color.web("#FEF3C7")));
        gc.setFill(photoSky);
        gc.fillRect(photoX, photoY, photoW, floorY - photoY);

        double sunX = photoX + photoW * 0.85;
        double sunY = photoY + photoH * 0.20;
        RadialGradient sun = new RadialGradient(0, 0, sunX, sunY, 125, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, rgba(255, 251, 235, 0.88)),
                new Stop(0.32, rgba(253, 224, 71, 0.35)),
                new Stop(0.68, rgba(254, 240, 138, 0.10)),
                new Stop(1.0, Color.TRANSPARENT));
        gc.setFill(sun);
        gc.fillOval(sunX - 125, sunY - 125, 250, 250);

        gc.setFill(rgba(255, 255, 255, 0.85));
        drawCloud(gc, photoX + 46, photoY + 24, 0.78);
        drawCloud(gc, photoX + photoW - 155, photoY + 20, 0.68);

        double cx = photoX + photoW * 0.5;
        // Tòa nhà C1 chuẩn thực tế làm nền bức ảnh tốt nghiệp
        drawBuildingC1Backdrop(gc, cx, floorY - photoH * 0.55, photoW * 0.73, floorY, t);

        drawRealisticTree(gc, photoX + 34, floorY, 0.84);
        drawRealisticTree(gc, photoX + photoW - 34, floorY, 0.84);
        drawTwinGlobeStreetLamp(gc, photoX + 82, floorY, photoH * 0.44, true);
        drawTwinGlobeStreetLamp(gc, photoX + photoW - 82, floorY, photoH * 0.44, true);

        drawParabolGateArchitecture(gc, photoX, photoW, cx, photoY + 20, floorY, 146);

        // Quảng trường lát đá Bách Khoa sạch đẹp (không trải thảm đỏ)
        gc.setFill(Color.web("#94A3B8"));
        gc.fillRect(photoX, floorY, photoW, photoY + photoH - floorY);
        gc.setFill(Color.web("#CBD5E1"));
        gc.fillRect(photoX, floorY, photoW, 5);
        gc.setStroke(rgba(100, 116, 139, 0.45));
        gc.setLineWidth(1.1);
        for (double gx = photoX + 24; gx < photoX + photoW; gx += 46) {
            gc.strokeLine(gx, floorY, gx - 12, photoY + photoH);
        }

        double sc = 1.72;
        double minhW = getMinhGraduateSprite().getWidth() * sc;
        double minhH = getMinhGraduateSprite().getHeight() * sc;
        double minhX = cx - minhW * 0.5;

        gc.setFill(rgba(15, 23, 42, 0.26));
        gc.fillOval(cx - 162, floorY - 3, 324, 10);

        drawPixelFriend(gc, getNamSprite(), cx - 150, floorY + 2, sc, "");
        drawPixelFriend(gc, getTuanSprite(true), cx - 92, floorY + 2, sc, "");
        drawPixelSprite(gc, getMinhGraduateSprite(), minhX, floorY - minhH + 4, sc);
        drawPixelFriend(gc, getLinhSprite(true), cx + 36, floorY + 2, sc, "");
        drawPixelFriend(gc, getAdvisorFrontSprite(), cx + 96, floorY + 2, sc, "");

        Color[] conf = {Color.web("#FACC15"), Color.web("#EF4444"), Color.web("#38BDF8"), Color.web("#22C55E")};
        for (int i = 0; i < 24; i++) {
            double px = photoX + ((hash01(i * 41 + 3) * photoW + Math.sin(t * 2.0 + i) * 14.0) % photoW + photoW) % photoW;
            double py = photoY + ((hash01(i * 67 + 9) * photoH + t * 34.0) % photoH);
            gc.setFill(conf[i % conf.length]);
            gc.fillRect(px, py, 5, 3.5);
        }
        gc.restore();

        gc.setStroke(Color.web("#CBD5E1"));
        gc.setLineWidth(1.5);
        gc.strokeRect(photoX, photoY, photoW, photoH);

        double centerX = fx + frameW * 0.5;
        double titleY = fy + frameH - 34;

        gc.setStroke(Color.web("#D97706"));
        gc.setLineWidth(1.6);
        gc.setLineCap(StrokeLineCap.ROUND);
        drawCalligraphicSwirl(gc, centerX - 118, titleY - 7, -1.0);
        drawCalligraphicSwirl(gc, centerX + 118, titleY - 7, 1.0);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Segoe Script", FontWeight.BOLD, FontPosture.ITALIC, 26));
        gc.setFill(Color.web("#991B1B"));
        gc.fillText("The End", centerX, titleY);

        gc.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, FontPosture.ITALIC, 12.5));
        gc.setFill(Color.web("#334155"));
        gc.fillText("HUSTler: The Last Semester  •  Kỷ niệm 5 năm Đại học Bách Khoa Hà Nội", centerX, fy + frameH - 12);
    }

    // =========================================================================
    // SHARED ARCHITECTURAL & CHARACTER HELPERS
    // =========================================================================
    private static void drawParabolGateArchitecture(
            GraphicsContext gc, double areaX, double areaW,
            double archCx, double archTopY, double groundY, double halfSpan) {
        double leftFootX = archCx - halfSpan - 18;
        double rightFootX = archCx + halfSpan - 18;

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

        drawTrimmedHedgeStrip(gc, areaX + 10, leftFootX - 6, groundY);
        if (rightFenceStart < rightAreaEnd) {
            drawTrimmedHedgeStrip(gc, rightFenceStart, rightAreaEnd, groundY);
        }

        gc.setLineCap(StrokeLineCap.BUTT);
        gc.setStroke(Color.web("#94A3B8"));
        gc.setLineWidth(15.0);
        strokeParabolCurve(gc, archCx - 6, archTopY, groundY, halfSpan);
        gc.setStroke(Color.web("#FFFFFF"));
        gc.setLineWidth(12.0);
        strokeParabolCurve(gc, archCx + 3, archTopY, groundY, halfSpan);

        gc.setFill(Color.web("#E2E8F0"));
        gc.fillRoundRect(leftFootX, groundY - 22, 36, 22, 4, 4);
        gc.fillRoundRect(rightFootX, groundY - 22, 36, 22, 4, 4);
        gc.setFill(Color.web("#B91C1C"));
        gc.fillRect(leftFootX + 10, groundY - 16, 16, 10);
        gc.fillRect(rightFootX + 10, groundY - 16, 16, 10);

        if (rightFootX + 46 + 70 < rightAreaEnd) {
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

    private static void drawTrimmedHedgeStrip(GraphicsContext gc, double startX, double endX, double groundY) {
        double len = endX - startX;
        if (len <= 12) return;
        gc.setFill(Color.web("#64748B"));
        gc.fillRect(startX, groundY - 4, len, 4);
        gc.setFill(Color.web("#14532D"));
        gc.fillRoundRect(startX, groundY - 15, len, 11, 6, 6);
        gc.setFill(Color.web("#15803D"));
        gc.fillRoundRect(startX + 2, groundY - 14, len - 4, 7, 5, 5);
        gc.setFill(Color.web("#22C55E"));
        for (double hx = startX + 8; hx < endX - 14; hx += 22) {
            gc.fillRoundRect(hx, groundY - 13, 12, 3, 2, 2);
        }
    }

    /**
     * Vẽ vỉa hè lát đá quảng trường trước Cổng Parabol & mặt đường Giải Phóng (không trải thảm đỏ).
     */
    private static void drawCampusSidewalkAndRoad(
            GraphicsContext gc, double x, double y, double w, double h,
            double groundY, double gateLeftX, double gateRightX) {
        double sidewalkH = 22.0;
        double roadTopY = groundY + sidewalkH;

        gc.setFill(Color.web("#94A3B8"));
        gc.fillRect(x, groundY, w, sidewalkH);

        // Lối đi lát đá sáng màu trước cổng Parabol
        gc.setFill(Color.web("#CBD5E1"));
        gc.fillPolygon(
                new double[]{gateLeftX, gateRightX, gateRightX + 12, gateLeftX - 12},
                new double[]{groundY, groundY, groundY + sidewalkH - 4, groundY + sidewalkH - 4},
                4
        );
        gc.setStroke(rgba(100, 116, 139, 0.45));
        gc.setLineWidth(1.0);
        for (double sx = x + 28; sx < x + w; sx += 56) {
            gc.strokeLine(sx, groundY, sx - 6, groundY + sidewalkH - 4);
        }

        // Bó vỉa hè bê tông sáng
        gc.setFill(Color.web("#E2E8F0"));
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

    /**
     * Vẽ Tòa nhà C1 — Đại học Bách Khoa Hà Nội chuẩn kiến trúc thực tế:
     * - Khối sảnh trái 3 nhịp hoa gió chia 3 tầng, mái hiên sảnh lớn & 4 cột vuông, cột cờ đỏ sao vàng
     * - Mảng tường trắng đứng gắn biểu trưng ĐẠI HỌC BÁCH KHOA (chữ đo vừa khít không tràn) và chữ nổi C1
     * - Dãy giảng đường 4 tầng bên phải với khung cửa kính xanh cổ vịt trầm & các chậu cây cảnh trên lan can tầng 2
     * - Bậc tam cấp & nền móng chạm khít xuống mặt sân groundY
     */
    private static void drawBuildingC1Backdrop(GraphicsContext gc, double centerX, double topY, double bW, double groundY, double t) {
        double bx = centerX - bW * 0.5;
        double bh = groundY - topY;
        if (bW < 180 || bh < 80) return;

        double stepH = 8.0;
        double baseFloorY = groundY - stepH;

        double leftHallW = bW * 0.45;
        double emblemPierW = bW * 0.14;
        double rightWingW = bW - leftHallW - emblemPierW;

        double leftHallX = bx;
        double emblemPierX = leftHallX + leftHallW;
        double rightWingX = emblemPierX + emblemPierW;

        double mainBlockTopY = topY + 12.0;
        double mainBlockH = baseFloorY - mainBlockTopY;
        double rightWingTopY = mainBlockTopY + mainBlockH * 0.16;
        double rightWingH = baseFloorY - rightWingTopY;

        // 1. Cột cờ đỏ sao vàng trên nóc khối sảnh trái
        double flagPoleX = leftHallX + leftHallW * 0.22;
        double flagTopY = mainBlockTopY - 26.0;
        gc.setStroke(Color.web("#CBD5E1"));
        gc.setLineWidth(1.8);
        gc.strokeLine(flagPoleX, flagTopY, flagPoleX, mainBlockTopY);
        double wave = Math.sin(t * 3.0) * 2.2;
        gc.setFill(Color.web("#DC2626"));
        gc.fillPolygon(
                new double[]{flagPoleX + 1, flagPoleX + 24, flagPoleX + 24, flagPoleX + 1},
                new double[]{flagTopY + 1, flagTopY + 1 + wave, flagTopY + 14 + wave, flagTopY + 14},
                4
        );
        gc.setFill(Color.web("#FACC15"));
        gc.fillOval(flagPoleX + 10, flagTopY + 5 + wave * 0.5, 4.5, 4.5);

        // 2. Dãy giảng đường 4 tầng bên phải
        gc.setFill(Color.web("#E2E8F0"));
        gc.fillRect(rightWingX, rightWingTopY, rightWingW, rightWingH);

        gc.setFill(Color.web("#F8FAFC"));
        gc.fillRect(rightWingX - 2, rightWingTopY - 5, rightWingW + 8, 6);
        gc.setFill(Color.web("#94A3B8"));
        gc.fillRect(rightWingX, rightWingTopY + 1, rightWingW + 4, 3);

        int floors = 4;
        double floorH = (rightWingH - 6.0) / floors;
        int winCols = Math.max(4, (int) (rightWingW / 28.0));
        double colStep = (rightWingW - 14.0) / winCols;

        for (int f = 0; f < floors; f++) {
            double fy = rightWingTopY + 5.0 + f * floorH;
            double corridorH = floorH * 0.62;
            double railingH = floorH * 0.38;

            gc.setFill(Color.web("#CBD5E1"));
            gc.fillRect(rightWingX + 2, fy, rightWingW - 4, corridorH);

            for (int c = 0; c < winCols; c++) {
                double wx = rightWingX + 7.0 + c * colStep;
                double ww = Math.max(6.0, colStep - 4.0);
                double wy = fy + 2.0;
                double wh = Math.max(6.0, corridorH - 2.0);
                gc.setFill(Color.web("#0F766E"));
                gc.fillRect(wx, wy, ww, wh);
                gc.setFill(Color.web("#134E4A"));
                gc.fillRect(wx + 1.5, wy + 1.5, ww - 3.0, wh - 3.0);
                gc.setFill(Color.web("#115E59"));
                gc.fillRect(wx + ww * 0.5 - 0.6, wy + 1.0, 1.2, wh - 2.0);
                gc.setFill(rgba(94, 234, 212, 0.22));
                gc.fillRect(wx + 2.0, wy + 2.0, (ww - 5.0) * 0.42, wh - 4.0);
            }

            gc.setFill(Color.web("#F8FAFC"));
            gc.fillRect(rightWingX, fy + corridorH, rightWingW + 2, railingH);
            gc.setStroke(Color.web("#64748B"));
            gc.setLineWidth(1.0);
            gc.strokeLine(rightWingX, fy + corridorH, rightWingX + rightWingW + 2, fy + corridorH);
            gc.setStroke(rgba(15, 118, 110, 0.45));
            gc.strokeLine(rightWingX + 4, fy + corridorH + railingH * 0.48, rightWingX + rightWingW - 2, fy + corridorH + railingH * 0.48);

            for (int c = 0; c <= winCols; c += 2) {
                double px = rightWingX + 5.0 + c * colStep;
                gc.setFill(Color.web("#F1F5F9"));
                gc.fillRect(px, fy, 3.2, floorH);
            }

            if (f == 1) {
                for (int c = 0; c < winCols; c++) {
                    double potCx = rightWingX + 7.0 + c * colStep + (colStep - 4.0) * 0.5;
                    drawBalconyPottedShrub(gc, potCx, fy + corridorH + 2.5);
                }
            }
        }

        // 3. Khối sảnh chính 3 nhịp hoa gió trắng & mái hiên sảnh lớn
        gc.setFill(Color.web("#F8FAFC"));
        gc.fillRect(leftHallX, mainBlockTopY, leftHallW + emblemPierW, mainBlockH);

        gc.setFill(Color.web("#E2E8F0"));
        gc.fillRect(leftHallX - 4, mainBlockTopY - 6, leftHallW + emblemPierW + 8, 7);
        gc.setStroke(Color.web("#94A3B8"));
        gc.setLineWidth(1.1);
        gc.strokeRect(leftHallX - 4, mainBlockTopY - 6, leftHallW + emblemPierW + 8, 7);

        double canopyY = mainBlockTopY + mainBlockH * 0.63;
        double latticeTopY = mainBlockTopY + 8.0;
        double latticeH = canopyY - latticeTopY - 6.0;
        double pilasterW = 6.0;
        double bayAreaW = leftHallW - pilasterW * 4 - 8.0;
        double bayW = bayAreaW / 3.0;

        for (int b = 0; b < 3; b++) {
            double bxBay = leftHallX + 4.0 + pilasterW + b * (bayW + pilasterW);
            gc.setFill(Color.web("#334155"));
            gc.fillRect(bxBay, latticeTopY, bayW, latticeH);

            gc.setStroke(Color.web("#F8FAFC"));
            gc.setLineWidth(1.6);
            double cellStepX = Math.max(4.5, bayW / 7.0);
            double cellStepY = 5.0;
            for (double lx = bxBay; lx <= bxBay + bayW; lx += cellStepX) {
                gc.strokeLine(lx, latticeTopY, lx, latticeTopY + latticeH);
            }
            for (double ly = latticeTopY; ly <= latticeTopY + latticeH; ly += cellStepY) {
                gc.strokeLine(bxBay, ly, bxBay + bayW, ly);
            }
            gc.setFill(Color.web("#F1F5F9"));
            gc.fillRect(bxBay, latticeTopY + latticeH * 0.33 - 1.5, bayW, 3.0);
            gc.fillRect(bxBay, latticeTopY + latticeH * 0.66 - 1.5, bayW, 3.0);

            gc.setStroke(Color.web("#CBD5E1"));
            gc.setLineWidth(1.2);
            gc.strokeRect(bxBay, latticeTopY, bayW, latticeH);
        }

        for (int p = 0; p < 4; p++) {
            double px = leftHallX + 4.0 + p * (bayW + pilasterW);
            gc.setFill(Color.web("#F8FAFC"));
            gc.fillRect(px, mainBlockTopY + 2, pilasterW, canopyY - mainBlockTopY - 2);
            gc.setFill(Color.web("#CBD5E1"));
            gc.fillRect(px + pilasterW - 1.5, mainBlockTopY + 2, 1.5, canopyY - mainBlockTopY - 2);
        }

        double canopyH = 11.0;
        gc.setFill(Color.web("#F8FAFC"));
        gc.fillRect(leftHallX - 4, canopyY, leftHallW + 12, canopyH);
        gc.setFill(Color.web("#94A3B8"));
        gc.fillRect(leftHallX - 4, canopyY + canopyH - 2.5, leftHallW + 12, 2.5);

        double porticoTopY = canopyY + canopyH;
        double porticoH = baseFloorY - porticoTopY;
        gc.setFill(Color.web("#1E293B"));
        gc.fillRect(leftHallX + 4, porticoTopY, leftHallW - 6, porticoH);
        gc.setFill(rgba(56, 189, 248, 0.18));
        gc.fillRect(leftHallX + 16, porticoTopY + 6, leftHallW - 30, porticoH - 6);

        double colSpan = (leftHallW - 14.0) / 3.0;
        for (int c = 0; c < 4; c++) {
            double cxCol = leftHallX + 4.0 + c * colSpan;
            gc.setFill(Color.web("#F1F5F9"));
            gc.fillRect(cxCol, porticoTopY, 6.0, porticoH);
            gc.setFill(Color.web("#94A3B8"));
            gc.fillRect(cxCol + 4.5, porticoTopY, 1.5, porticoH);
        }

        // 4. Mảng tường trắng gắn biểu trưng "ĐẠI HỌC BÁCH KHOA" (cỡ chữ vừa khít không tràn) & chữ "C1"
        gc.setFill(Color.web("#F8FAFC"));
        gc.fillRect(emblemPierX, mainBlockTopY + 2, emblemPierW, mainBlockH - 2);
        gc.setStroke(Color.web("#CBD5E1"));
        gc.setLineWidth(1.2);
        gc.strokeLine(emblemPierX, mainBlockTopY + 2, emblemPierX, baseFloorY);
        gc.strokeLine(emblemPierX + emblemPierW, mainBlockTopY + 2, emblemPierX + emblemPierW, baseFloorY);

        double banW = Math.min(emblemPierW * 0.76, 46.0);
        double banY = mainBlockTopY + mainBlockH * 0.14;
        double banH = Math.min(Math.max(46.0, canopyY - banY - 2.0), 80.0);
        double banX = emblemPierX + (emblemPierW - banW) * 0.5;
        drawHustPlaqueLogo(gc, banX, banY, banW, banH);

        // Chữ nổi "C1" màu nâu đồng đặt ngay bên dưới biểu trưng giống hệt ảnh mẫu 2
        gc.setTextAlign(TextAlignment.CENTER);
        double c1FontSize = Math.max(13.0, Math.min(18.0, emblemPierW * 0.42));
        gc.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, c1FontSize));
        double c1X = emblemPierX + emblemPierW * 0.55;
        double c1Y = banY + banH + 17.5;
        gc.setFill(rgba(15, 23, 42, 0.25));
        gc.fillText("C1", c1X + 1.2, c1Y + 1.2);
        gc.setFill(Color.web("#78350F"));
        gc.fillText("C1", c1X, c1Y);

        // 5. Nền móng & bậc tam cấp chạm khít mặt đất
        gc.setFill(Color.web("#E2E8F0"));
        gc.fillRect(bx - 4, baseFloorY, bW + 8, stepH * 0.5);
        gc.setFill(Color.web("#CBD5E1"));
        gc.fillRect(bx - 6, baseFloorY + stepH * 0.5, bW + 12, stepH * 0.5 + 1.5);

        double stepsW = leftHallW + emblemPierW * 0.65;
        double stepsX = leftHallX - 4;
        gc.setFill(Color.web("#F1F5F9"));
        gc.fillRect(stepsX, baseFloorY, stepsW, 3.0);
        gc.setFill(Color.web("#CBD5E1"));
        gc.fillRect(stepsX - 3, baseFloorY + 3.0, stepsW + 6, 3.0);
        gc.setFill(Color.web("#94A3B8"));
        gc.fillRect(stepsX - 6, baseFloorY + 6.0, stepsW + 12, stepH - 6.0 + 1.5);

        gc.setFill(rgba(15, 23, 42, 0.34));
        gc.fillRect(bx - 8, groundY - 0.5, bW + 16, 2.5);

        drawTrimmedHedgeStrip(gc, leftHallX + 4, leftHallX + leftHallW * 0.36, baseFloorY);
        drawTrimmedHedgeStrip(gc, emblemPierX - 6, emblemPierX + emblemPierW + 18, baseFloorY);
        drawTrimmedHedgeStrip(gc, rightWingX + 24, rightWingX + rightWingW - 6, groundY + 1);

        drawBougainvilleaPot(gc, leftHallX + leftHallW * 0.72, groundY + 1);
        drawBougainvilleaPot(gc, rightWingX + rightWingW * 0.68, groundY + 1);
    }

    /**
     * Vẽ biểu trưng ĐẠI HỌC BÁCH KHOA chuẩn xác và tự động co cỡ chữ vừa khít khung, tuyệt đối không tràn viền.
     */
    private static void drawHustPlaqueLogo(GraphicsContext gc, double x, double y, double w, double h) {
        double botH = h * 0.22;
        double topH = h - botH;

        gc.save();
        gc.beginPath();
        gc.rect(x, y, w, h);
        gc.clip();

        // Nền trắng tổng thể
        gc.setFill(Color.web("#FFFFFF"));
        gc.fillRect(x, y, w, topH);

        // Mảng đỏ chéo bên trái chừa đủ khoảng trắng bên phải cho chữ "ĐẠI HỌC"
        gc.setFill(Color.web("#DC2626"));
        gc.fillPolygon(
                new double[]{x, x + w * 0.48, x + w * 0.28, x},
                new double[]{y, y, y + topH, y + topH},
                4
        );

        // Ngôi sao vàng 5 cánh góc trên trái
        drawStar5(gc, x + w * 0.19, y + topH * 0.17, Math.min(w, topH) * 0.11, Color.web("#FACC15"));

        // Chữ "ĐẠI HỌC" góc trên bên phải — tự động đo kích thước để nằm gọn 100% trong vùng trắng
        if (w >= 20) {
            double maxTopTextW = w * 0.45;
            double topFontSize = Math.min(6.2, w * 0.13);
            Font topFont = Font.font("Segoe UI", FontWeight.BOLD, topFontSize);
            double measuredTop = StoryCutsceneRenderer.measureTextWidth("ĐẠI HỌC", topFont);
            if (measuredTop > maxTopTextW && measuredTop > 0) {
                topFontSize = Math.max(3.6, topFontSize * (maxTopTextW / measuredTop));
                topFont = Font.font("Segoe UI", FontWeight.BOLD, topFontSize);
            }
            gc.setTextAlign(TextAlignment.CENTER);
            gc.setFont(topFont);
            gc.setFill(Color.web("#DC2626"));
            gc.fillText("ĐẠI HỌC", x + w * 0.74, y + topH * 0.23, maxTopTextW);
        }

        // Biểu tượng compa / bánh răng hình học Bách Khoa ở trung tâm
        double cx = x + w * 0.50;
        double cy = y + topH * 0.63;
        double r = Math.min(w, topH) * 0.21;
        gc.setStroke(Color.web("#B45309"));
        gc.setLineWidth(1.3);
        gc.strokePolygon(
                new double[]{cx, cx + r, cx + r * 0.85, cx, cx - r * 0.85, cx - r},
                new double[]{cy - r, cy - r * 0.4, cy + r * 0.5, cy + r, cy + r * 0.5, cy - r * 0.4},
                6
        );
        gc.setStroke(Color.web("#DC2626"));
        gc.setLineWidth(1.4);
        gc.strokeLine(x + w * 0.72, y + topH * 0.31, cx - r * 0.62, cy + r * 0.62);
        gc.strokeLine(x + w * 0.72, y + topH * 0.31, cx + r * 0.42, cy + r * 0.82);

        // Dải vàng-cam dưới đáy với chữ "BÁCH KHOA" — tự động đo kích thước để nằm gọn 100% trong khung
        double botY = y + topH;
        gc.setFill(Color.web("#FBBF24"));
        gc.fillRect(x, botY, w, botH);
        if (w >= 20) {
            double maxBotTextW = w - 4.0;
            double botFontSize = Math.min(6.4, w * 0.135);
            Font botFont = Font.font("Segoe UI", FontWeight.EXTRA_BOLD, botFontSize);
            double measuredBot = StoryCutsceneRenderer.measureTextWidth("BÁCH KHOA", botFont);
            if (measuredBot > maxBotTextW && measuredBot > 0) {
                botFontSize = Math.max(3.6, botFontSize * (maxBotTextW / measuredBot));
                botFont = Font.font("Segoe UI", FontWeight.EXTRA_BOLD, botFontSize);
            }
            gc.setTextAlign(TextAlignment.CENTER);
            gc.setFont(botFont);
            gc.setFill(Color.web("#991B1B"));
            gc.fillText("BÁCH KHOA", x + w * 0.50, botY + botH * 0.74, maxBotTextW);
        }

        gc.restore();

        // Viền khung biểu trưng
        gc.setStroke(Color.web("#D97706"));
        gc.setLineWidth(1.0);
        gc.strokeRect(x, y, w, h);
    }

    private static void drawStar5(GraphicsContext gc, double cx, double cy, double outerR, Color color) {
        double innerR = outerR * 0.42;
        double[] xs = new double[10];
        double[] ys = new double[10];
        for (int i = 0; i < 10; i++) {
            double angle = -Math.PI / 2.0 + i * Math.PI / 5.0;
            double r = (i % 2 == 0) ? outerR : innerR;
            xs[i] = cx + Math.cos(angle) * r;
            ys[i] = cy + Math.sin(angle) * r;
        }
        gc.setFill(color);
        gc.fillPolygon(xs, ys, 10);
    }

    /**
     * Vẽ chậu cây cảnh chi tiết trên lan can tầng 2 của Tòa nhà C1 (chậu gốm nâu + thân cành + tán lá phân tầng).
     */
    private static void drawBalconyPottedShrub(GraphicsContext gc, double cx, double railY) {
        gc.setFill(Color.web("#9A3412"));
        gc.fillPolygon(
                new double[]{cx - 3.6, cx + 3.6, cx + 2.6, cx - 2.6},
                new double[]{railY - 4.0, railY - 4.0, railY, railY},
                4
        );
        gc.setFill(Color.web("#C2410C"));
        gc.fillRect(cx - 4.0, railY - 5.0, 8.0, 1.4);

        gc.setStroke(Color.web("#4E342E"));
        gc.setLineWidth(1.2);
        gc.strokeLine(cx, railY - 5.0, cx, railY - 8.5);

        gc.setFill(Color.web("#14532D"));
        gc.fillOval(cx - 6.0, railY - 12.0, 6.5, 5.5);
        gc.fillOval(cx - 0.5, railY - 12.0, 6.5, 5.5);
        gc.fillOval(cx - 4.5, railY - 15.0, 9.0, 6.5);

        gc.setFill(Color.web("#22C55E"));
        gc.fillOval(cx - 4.5, railY - 11.5, 4.5, 4.0);
        gc.fillOval(cx + 0.2, railY - 11.5, 4.5, 4.0);
        gc.fillOval(cx - 3.0, railY - 14.0, 6.0, 4.5);

        gc.setFill(Color.web("#86EFAC"));
        gc.fillOval(cx - 1.8, railY - 13.2, 3.4, 2.4);
    }

    /**
     * Vẽ 4 bức tranh pixel-art có nội dung câu chuyện rõ ràng trên bảng kỷ niệm 5 năm:
     * 0: Cổng Parabol ngày nhập học | 1: Đêm đèn sách Thư viện TQB | 2: Laptop & Code | 3: Mũ & Bằng tốt nghiệp
     */
    private static void drawStoryMiniPainting(GraphicsContext gc, double x, double y, double w, double h, int sceneKind) {
        gc.setFill(Color.web("#F8FAFC"));
        gc.fillRoundRect(x, y, w, h, 3, 3);
        double ix = x + 3;
        double iy = y + 3;
        double iw = w - 6;
        double ih = h - 9;

        gc.save();
        gc.beginPath();
        gc.rect(ix, iy, iw, ih);
        gc.clip();

        if (sceneKind == 0) {
            // 1. Cổng Parabol ngày nhập học (sân đá sáng, không thảm đỏ)
            gc.setFill(Color.web("#38BDF8"));
            gc.fillRect(ix, iy, iw, ih * 0.75);
            gc.setFill(Color.web("#FDE047"));
            gc.fillOval(ix + iw - 12, iy + 3, 8, 8);
            gc.setFill(Color.web("#94A3B8"));
            gc.fillRect(ix, iy + ih * 0.75, iw, ih * 0.25);
            gc.setFill(Color.web("#CBD5E1"));
            gc.fillRect(ix + iw * 0.24, iy + ih * 0.75, iw * 0.52, ih * 0.14);
            gc.setStroke(Color.WHITE);
            gc.setLineWidth(3.0);
            strokeParabolCurve(gc, ix + iw * 0.5, iy + ih * 0.22, iy + ih * 0.76, iw * 0.28);
        } else if (sceneKind == 1) {
            // 2. Đêm đèn sách Thư viện TQB
            gc.setFill(Color.web("#0F172A"));
            gc.fillRect(ix, iy, iw, ih);
            gc.setFill(Color.web("#1E3A8A"));
            gc.fillRect(ix + 6, iy + 5, iw * 0.34, ih * 0.45);
            gc.setFill(Color.web("#FACC15"));
            gc.fillOval(ix + iw - 14, iy + 4, 8, 8);
            gc.setFill(Color.web("#92400E"));
            gc.fillRect(ix + 4, iy + ih * 0.72, iw - 8, 4);
            gc.setFill(Color.web("#38BDF8"));
            gc.fillRect(ix + iw * 0.52, iy + ih * 0.52, 12, 8);
        } else if (sceneKind == 2) {
            // 3. Đồ án & Lập trình
            gc.setFill(Color.web("#1E1B4B"));
            gc.fillRect(ix, iy, iw, ih);
            gc.setFill(Color.web("#0F172A"));
            gc.fillRect(ix + 5, iy + 5, iw - 10, ih - 12);
            gc.setStroke(Color.web("#4ADE80"));
            gc.setLineWidth(1.4);
            gc.strokeLine(ix + 9, iy + 10, ix + iw * 0.58, iy + 10);
            gc.setStroke(Color.web("#38BDF8"));
            gc.strokeLine(ix + 9, iy + 15, ix + iw * 0.74, iy + 15);
            gc.setStroke(Color.web("#FACC15"));
            gc.strokeLine(ix + 9, iy + 20, ix + iw * 0.46, iy + 20);
        } else {
            // 4. Mũ tốt nghiệp & Bằng Kỹ sư Bách Khoa
            gc.setFill(Color.web("#7F1D1D"));
            gc.fillRect(ix, iy, iw, ih);
            double mx = ix + iw * 0.5;
            double my = iy + ih * 0.46;
            gc.setFill(Color.web("#1E293B"));
            gc.fillPolygon(
                    new double[]{mx, mx + 15, mx, mx - 15},
                    new double[]{my - 8, my - 2, my + 4, my - 2},
                    4
            );
            gc.fillRect(mx - 8, my + 2, 16, 6);
            gc.setStroke(Color.web("#FACC15"));
            gc.setLineWidth(1.5);
            gc.strokeLine(mx + 12, my - 1, mx + 14, my + 9);
            gc.setFill(Color.web("#FACC15"));
            gc.fillRect(mx - 10, my + 11, 20, 4);
        }
        gc.restore();

        gc.setFill(Color.web("#DC2626"));
        gc.fillOval(x + w * 0.5 - 2.2, y - 1.5, 4.4, 4.4);
    }

    /**
     * Vẽ cây xanh ngoài cửa sổ có gốc loe tự nhiên, cành phân nhánh và tán lá nhiều cụm bắt nắng.
     */
    private static void drawWindowRealisticTree(GraphicsContext gc, double cx, double groundY, double scale) {
        gc.save();
        gc.translate(cx, groundY);
        gc.scale(scale, scale);

        gc.setFill(rgba(15, 23, 42, 0.24));
        gc.fillOval(-22, -2, 44, 5);

        // Thân cây thuôn tự nhiên & rễ loe bám đất
        gc.setFill(Color.web("#4E342E"));
        gc.fillPolygon(
                new double[]{-8, 8, 4.5, 3, -3, -4.5},
                new double[]{0, 0, -14, -44, -44, -14},
                6
        );
        gc.setStroke(Color.web("#4E342E"));
        gc.setLineWidth(3.6);
        gc.setLineCap(StrokeLineCap.ROUND);
        gc.strokeLine(-1, -30, -15, -48);
        gc.strokeLine(1, -32, 15, -48);
        gc.setLineWidth(2.4);
        gc.strokeLine(0, -38, -6, -54);
        gc.strokeLine(0, -38, 7, -54);

        // Tán lá nhiều cụm hữu cơ (không còn dạng 2 quả bóng trên que)
        gc.setFill(Color.web("#14532D"));
        gc.fillOval(-34, -62, 30, 24);
        gc.fillOval(4, -63, 30, 24);
        gc.fillOval(-24, -76, 30, 26);
        gc.fillOval(-4, -77, 30, 26);
        gc.fillOval(-16, -86, 32, 24);

        gc.setFill(Color.web("#15803D"));
        gc.fillOval(-28, -59, 24, 18);
        gc.fillOval(4, -60, 24, 18);
        gc.fillOval(-20, -72, 24, 20);
        gc.fillOval(-2, -73, 24, 20);
        gc.fillOval(-13, -82, 26, 18);

        // Cụm lá bắt nắng bình minh vàng xanh phía trên
        gc.setFill(Color.web("#22C55E"));
        gc.fillOval(-18, -76, 18, 12);
        gc.fillOval(2, -75, 18, 12);
        gc.fillOval(-10, -81, 20, 11);
        gc.setFill(Color.web("#86EFAC"));
        gc.fillOval(-7, -79, 14, 6);

        gc.restore();
    }

    /**
     * Vẽ đèn thả trần thủy tinh kèm tán xạ ánh sáng mềm mại đa tầng (tuyệt đối không có khung hình nón hay hình tròn sắc cạnh).
     */
    private static void drawPendantCeilingLamp(GraphicsContext gc, double lx, double ceilingBottomY, double floorY) {
        double fixtureY = ceilingBottomY + 18.0;

        // Tán xạ ánh sáng ấm lan tỏa tự nhiên xuống không gian bên dưới (8 điểm dừng giảm dần theo hàm mũ)
        double poolCenterY = fixtureY + (floorY - fixtureY) * 0.42;
        double poolRadius = (floorY - fixtureY) * 0.92;
        RadialGradient ambientLight = new RadialGradient(
                0, 0, lx, poolCenterY, poolRadius, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, rgba(254, 249, 195, 0.16)),
                new Stop(0.18, rgba(253, 224, 71, 0.11)),
                new Stop(0.38, rgba(250, 204, 21, 0.06)),
                new Stop(0.58, rgba(245, 158, 11, 0.028)),
                new Stop(0.78, rgba(245, 158, 11, 0.008)),
                new Stop(1.0, Color.TRANSPARENT)
        );
        gc.setFill(ambientLight);
        gc.fillRect(lx - poolRadius, ceilingBottomY, poolRadius * 2, floorY - ceilingBottomY);

        // Vệt sáng phản chiếu mềm trên mặt sàn ngay dưới đèn
        RadialGradient floorPool = new RadialGradient(
                0, 0, lx, floorY + 16, 95, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, rgba(254, 249, 195, 0.18)),
                new Stop(0.45, rgba(253, 224, 71, 0.07)),
                new Stop(1.0, Color.TRANSPARENT)
        );
        gc.setFill(floorPool);
        gc.fillRect(lx - 95, floorY, 190, 40);

        // Quầng sáng mềm quanh bóng đèn
        RadialGradient bulbHalo = new RadialGradient(
                0, 0, lx, fixtureY + 2, 46, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, rgba(255, 251, 235, 0.85)),
                new Stop(0.22, rgba(253, 224, 71, 0.36)),
                new Stop(0.52, rgba(250, 204, 21, 0.12)),
                new Stop(0.80, rgba(250, 204, 21, 0.03)),
                new Stop(1.0, Color.TRANSPARENT)
        );
        gc.setFill(bulbHalo);
        gc.fillRect(lx - 46, ceilingBottomY, 92, 92);

        // Dây treo & chụp đèn đồng cổ điển
        gc.setStroke(Color.web("#94A3B8"));
        gc.setLineWidth(1.6);
        gc.strokeLine(lx, ceilingBottomY, lx, fixtureY - 6);
        gc.setFill(Color.web("#B45309"));
        gc.fillPolygon(
                new double[]{lx - 12, lx + 12, lx + 6, lx - 6},
                new double[]{fixtureY, fixtureY, fixtureY - 6, fixtureY - 6},
                4
        );
        gc.setFill(Color.web("#FFFBEB"));
        gc.fillOval(lx - 5.5, fixtureY - 1.5, 11, 7);
    }

    private static void drawBougainvilleaPot(GraphicsContext gc, double cx, double groundY) {
        gc.setFill(Color.web("#9A3412"));
        gc.fillPolygon(new double[]{cx - 8, cx + 8, cx + 6, cx - 6},
                new double[]{groundY - 11, groundY - 11, groundY, groundY}, 4);
        gc.setFill(Color.web("#C2410C"));
        gc.fillRect(cx - 9, groundY - 13, 18, 2.5);

        gc.setFill(Color.web("#15803D"));
        gc.fillOval(cx - 13, groundY - 24, 26, 13);
        gc.setFill(Color.web("#DB2777"));
        gc.fillOval(cx - 12, groundY - 27, 10, 8);
        gc.fillOval(cx + 2, groundY - 27, 10, 8);
        gc.fillOval(cx - 6, groundY - 31, 12, 9);
        gc.setFill(Color.web("#F472B6"));
        gc.fillOval(cx - 9, groundY - 25, 6, 5);
        gc.fillOval(cx + 3, groundY - 25, 6, 5);
        gc.fillOval(cx - 3, groundY - 29, 6, 5);
    }

    private static void drawWoodenParkBench(GraphicsContext gc, double x, double groundY, double width) {
        double seatY = groundY - 12.0;
        gc.setStroke(Color.web("#1E293B"));
        gc.setLineWidth(2.4);
        gc.strokeLine(x + 8, seatY - 12, x + 6, groundY);
        gc.strokeLine(x + width - 8, seatY - 12, x + width - 6, groundY);
        gc.strokeLine(x + 12, seatY, x + 14, groundY);
        gc.strokeLine(x + width - 12, seatY, x + width - 14, groundY);

        gc.setFill(Color.web("#92400E"));
        gc.fillRoundRect(x + 2, seatY - 13, width - 4, 4, 2, 2);
        gc.fillRoundRect(x + 2, seatY - 7, width - 4, 4, 2, 2);
        gc.setFill(Color.web("#B45309"));
        gc.fillRoundRect(x, seatY, width, 4.5, 2, 2);
    }

    private static void drawTwinGlobeStreetLamp(GraphicsContext gc, double x, double groundY, double height, boolean lit) {
        double topY = groundY - height;
        if (lit) {
            RadialGradient lampGlow = new RadialGradient(0, 0, x, topY + 4, 42, false, CycleMethod.NO_CYCLE,
                    new Stop(0.0, rgba(254, 249, 195, 0.36)),
                    new Stop(0.45, rgba(253, 224, 71, 0.12)),
                    new Stop(1.0, Color.TRANSPARENT));
            gc.setFill(lampGlow);
            gc.fillOval(x - 42, topY - 38, 84, 84);
        }
        gc.setFill(Color.web("#1E293B"));
        gc.fillRect(x - 4, groundY - 10, 8, 10);
        gc.fillRect(x - 1.8, topY + 7, 3.6, height - 17);
        gc.setStroke(Color.web("#1E293B"));
        gc.setLineWidth(2.0);
        gc.strokeLine(x - 10, topY + 9, x + 10, topY + 9);
        gc.setFill(Color.web("#FEF9C3"));
        gc.fillOval(x - 14, topY + 1, 8, 8);
        gc.fillOval(x + 6, topY + 1, 8, 8);
        gc.setStroke(Color.web("#94A3B8"));
        gc.setLineWidth(0.9);
        gc.strokeOval(x - 14, topY + 1, 8, 8);
        gc.strokeOval(x + 6, topY + 1, 8, 8);
    }

    private static void drawHallFlutedPillar(GraphicsContext gc, double x, double topY, double bottomY) {
        double w = 24.0;
        double h = bottomY - topY;
        gc.setFill(Color.web("#475569"));
        gc.fillRect(x, topY, w, h);
        gc.setFill(Color.web("#64748B"));
        gc.fillRect(x + 2, topY, 4, h);
        gc.fillRect(x + w - 4, topY, 2, h);
        gc.setStroke(Color.web("#334155"));
        gc.setLineWidth(1.2);
        gc.strokeLine(x + 9, topY + 10, x + 9, bottomY - 12);
        gc.strokeLine(x + 15, topY + 10, x + 15, bottomY - 12);
        gc.setFill(Color.web("#94A3B8"));
        gc.fillRect(x - 3, topY, w + 6, 8);
        gc.fillRect(x - 3, bottomY - 10, w + 6, 10);
    }

    private static void drawBuildingB1Backdrop(GraphicsContext gc, double centerX, double topY, double bW, double groundY, double t) {
        double bx = centerX - bW * 0.5;
        double bh = groundY - topY;

        gc.setFill(Color.web("#1E293B"));
        gc.fillRect(bx, topY + 18, bW, bh - 18);
        gc.setStroke(Color.web("#475569"));
        gc.setLineWidth(2.0);
        gc.strokeRect(bx, topY + 18, bW, bh - 18);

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
        double coreX = libX + 18;
        double coreW = libW - 36;

        gc.setFill(dayMode ? Color.web("#E2E8F0") : Color.web("#CBD5E1"));
        gc.fillRect(coreX, topY + 6, coreW, libH - 6);
        gc.setStroke(Color.web("#64748B"));
        gc.setLineWidth(1.6);
        gc.strokeRect(coreX, topY + 6, coreW, libH - 6);

        gc.setFill(Color.web("#94A3B8"));
        gc.fillRect(libX, topY, 20, libH);
        gc.fillRect(libX + libW - 20, topY, 20, libH);

        int floors = 4;
        int cols = 5;
        double padX = 10.0;
        double padY = 16.0;
        double usableW = coreW - padX * 2;
        double usableH = libH - padY - 18.0;
        if (usableW > 20 && usableH > 20) {
            double cellW = usableW / cols;
            double cellH = usableH / floors;
            for (int r = 0; r < floors; r++) {
                for (int c = 0; c < cols; c++) {
                    double wx = coreX + padX + c * cellW + 3;
                    double wy = topY + padY + r * cellH + 3;
                    double ww = Math.max(4, cellW - 6);
                    double wh = Math.max(4, cellH - 6);
                    gc.setFill(dayMode ? Color.web("#0284C7") : Color.web("#38BDF8"));
                    gc.fillRect(wx, wy, ww, wh);
                    gc.setFill(rgba(255, 255, 255, 0.28));
                    gc.fillRect(wx + 2, wy + 2, ww * 0.4, wh - 4);
                }
            }
        }

        gc.setFill(Color.web("#991B1B"));
        double signW = Math.min(libW - 12, 148);
        gc.fillRoundRect(centerX - signW * 0.5, topY - 18, signW, 15, 3, 3);
        gc.setStroke(Color.web("#FACC15"));
        gc.setLineWidth(1.1);
        gc.strokeRoundRect(centerX - signW * 0.5, topY - 18, signW, 15, 3, 3);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 9));
        gc.setFill(Color.web("#FEF08A"));
        gc.fillText("THƯ VIỆN TẠ QUANG BỬU", centerX, topY - 7);
    }

    private static void drawLibraryBookshelf(GraphicsContext gc, double x, double topY, double w, double floorY) {
        double h = floorY - topY;
        if (w < 30 || h < 60) return;

        gc.setFill(Color.web("#1E120A"));
        gc.fillRect(x, topY, w, h);
        gc.setStroke(Color.web("#451A03"));
        gc.setLineWidth(2.0);
        gc.strokeRect(x, topY, w, h);
        gc.setFill(Color.web("#451A03"));
        gc.fillRect(x - 3, topY - 4, w + 6, 6);

        int shelves = 5;
        double shelfH = (h - 10) / shelves;
        Color[] spineColors = {
                Color.web("#991B1B"), Color.web("#1E3A8A"), Color.web("#065F46"),
                Color.web("#92400E"), Color.web("#3730A3"), Color.web("#475569")
        };

        for (int s = 0; s < shelves; s++) {
            double sy = topY + 6 + s * shelfH;
            double boardY = sy + shelfH - 4;
            gc.setFill(Color.web("#78350F"));
            gc.fillRect(x + 3, boardY, w - 6, 4);

            double bx = x + 6;
            int idx = s * 11;
            while (bx < x + w - 12) {
                double bw = 5 + (idx % 4) * 2;
                double bh = shelfH - 9 - (idx % 3) * 3;
                if (bx + bw > x + w - 6) break;
                gc.setFill(spineColors[idx % spineColors.length]);
                gc.fillRect(bx, boardY - bh, bw, bh);
                gc.setFill(rgba(248, 250, 252, 0.72));
                gc.fillRect(bx + 1, boardY - 7, bw - 2, 2.5);
                bx += bw + 1.5;
                idx++;
            }
        }
    }

    private static void drawLibraryCeilingLight(GraphicsContext gc, double cx, double topY, double floorY) {
        double fixtureW = 130.0;
        RadialGradient softLight = new RadialGradient(
                0, 0, cx, topY + (floorY - topY) * 0.35, (floorY - topY) * 0.85, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, rgba(186, 230, 253, 0.08)),
                new Stop(0.5, rgba(186, 230, 253, 0.03)),
                new Stop(1.0, Color.TRANSPARENT)
        );
        gc.setFill(softLight);
        gc.fillRect(cx - 180, topY, 360, floorY - topY);

        gc.setFill(Color.web("#334155"));
        gc.fillRect(cx - fixtureW * 0.5, topY, fixtureW, 6);
        gc.setFill(rgba(224, 242, 254, 0.85));
        gc.fillRect(cx - fixtureW * 0.46, topY + 3, fixtureW * 0.92, 3);
    }

    private static void drawRichLibraryNightWindow(GraphicsContext gc, double x, double y, double w, double h, double t) {
        gc.setFill(Color.web("#050914"));
        gc.fillRect(x, y, w, h);

        gc.setFill(Color.web("#0B1326"));
        gc.fillRect(x + 4, y + h * 0.55, w * 0.35, h * 0.45 - 2);
        gc.fillRect(x + w * 0.45, y + h * 0.42, w * 0.48, h * 0.58 - 2);
        for (int i = 0; i < 8; i++) {
            double lx = x + 10 + hash01(i * 19 + 5) * (w - 22);
            double ly = y + h * 0.50 + hash01(i * 23 + 9) * (h * 0.44);
            double alpha = 0.25 + 0.15 * Math.sin(t * 1.6 + i);
            gc.setFill(rgba(253, 224, 71, alpha));
            gc.fillRect(lx, ly, 3, 3);
        }

        gc.setStroke(Color.web("#475569"));
        gc.setLineWidth(3.0);
        gc.strokeRect(x, y, w, h);
        gc.setLineWidth(2.0);
        gc.strokeLine(x + w * 0.5, y, x + w * 0.5, y + h);
        gc.strokeLine(x, y + h * 0.5, x + w, y + h * 0.5);
        gc.setFill(Color.web("#64748B"));
        gc.fillRect(x - 4, y + h, w + 8, 4);
    }

    private static void drawStadiumGrandstandBackdrop(GraphicsContext gc, double x, double groundY, double w, double h) {
        double standTopY = groundY - h * 0.34;
        gc.setFill(Color.web("#0B1221"));
        gc.fillRect(x, standTopY + 16, w, groundY - (standTopY + 16));

        gc.setFill(Color.web("#1E293B"));
        gc.fillPolygon(new double[]{x + w * 0.10, x + w * 0.90, x + w * 0.86, x + w * 0.14},
                new double[]{standTopY + 16, standTopY + 16, standTopY, standTopY}, 4);
        gc.setStroke(Color.web("#334155"));
        gc.setLineWidth(1.5);
        gc.strokeLine(x + w * 0.10, standTopY + 16, x + w * 0.90, standTopY + 16);

        gc.setStroke(rgba(51, 65, 85, 0.55));
        gc.setLineWidth(1.2);
        for (double rowY = standTopY + 28; rowY < groundY - 12; rowY += 12) {
            gc.strokeLine(x + w * 0.08, rowY, x + w * 0.92, rowY);
        }

        double tunnelW = 54.0;
        double tunnelH = 42.0;
        double tunnelX = x + (w - tunnelW) * 0.5;
        gc.setFill(Color.web("#03060E"));
        gc.fillRoundRect(tunnelX, groundY - tunnelH, tunnelW, tunnelH, 10, 10);
        gc.setStroke(Color.web("#334155"));
        gc.strokeRoundRect(tunnelX, groundY - tunnelH, tunnelW, tunnelH, 10, 10);

        gc.setStroke(rgba(71, 85, 105, 0.65));
        gc.setLineWidth(1.4);
        gc.strokeLine(x, groundY - 22, x + w, groundY - 22);
        for (double fx = x + 16; fx < x + w; fx += 24) {
            gc.strokeLine(fx, groundY - 22, fx, groundY);
        }
    }

    private static void drawStadiumLightMast(GraphicsContext gc, double x, double groundY, double height, double beamDir) {
        double topY = groundY - height;

        double beamTargetX = x + beamDir * 145.0;
        LinearGradient coneGrad = new LinearGradient(x, topY + 8, beamTargetX, groundY + 34, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, rgba(224, 242, 254, 0.24)),
                new Stop(0.45, rgba(186, 230, 253, 0.09)),
                new Stop(1.0, Color.TRANSPARENT));
        gc.setFill(coneGrad);
        gc.fillPolygon(new double[]{x - 16, x + 16, beamTargetX + 125, beamTargetX - 125},
                new double[]{topY + 12, topY + 12, groundY + 38, groundY + 38}, 4);

        RadialGradient outerGlow = new RadialGradient(0, 0, x, topY + 6, 110, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, rgba(240, 249, 255, 0.55)),
                new Stop(0.28, rgba(186, 230, 253, 0.24)),
                new Stop(0.65, rgba(125, 211, 252, 0.07)),
                new Stop(1.0, Color.TRANSPARENT));
        gc.setFill(outerGlow);
        gc.fillOval(x - 110, topY - 104, 220, 220);

        gc.setStroke(Color.web("#475569"));
        gc.setLineWidth(2.4);
        gc.strokeLine(x - 5, groundY, x - 2, topY + 14);
        gc.strokeLine(x + 5, groundY, x + 2, topY + 14);
        gc.setLineWidth(1.1);
        for (double py = groundY - 24; py > topY + 20; py -= 28) {
            gc.strokeLine(x - 4, py, x + 4, py - 14);
        }

        gc.setFill(Color.web("#1E293B"));
        gc.fillRoundRect(x - 20, topY - 2, 40, 16, 4, 4);
        gc.setFill(Color.web("#F0F9FF"));
        gc.fillRoundRect(x - 16, topY + 1, 14, 5, 2, 2);
        gc.fillRoundRect(x + 2, topY + 1, 14, 5, 2, 2);
        gc.fillRoundRect(x - 16, topY + 8, 14, 5, 2, 2);
        gc.fillRoundRect(x + 2, topY + 8, 14, 5, 2, 2);
    }

    private static void drawNaturalRainfall(GraphicsContext gc, double x, double y, double w, double h, double groundY, double t) {
        gc.setStroke(rgba(148, 197, 255, 0.24));
        gc.setLineWidth(0.95);
        for (int i = 0; i < 120; i++) {
            double h1 = hash01(i * 73 + 19);
            double h2 = hash01(i * 97 + 41);
            double speed = 280.0 + hash01(i * 13 + 7) * 90.0;
            double rx = x + ((h1 * w - t * (speed * 0.26)) % w + w) % w;
            double ry = y + ((h2 * h + t * speed) % h);
            gc.strokeLine(rx, ry, rx - 3.0, ry + 10.0);
        }

        gc.setStroke(rgba(186, 230, 253, 0.44));
        gc.setLineWidth(1.3);
        for (int i = 0; i < 75; i++) {
            double h1 = hash01(i * 131 + 53);
            double h2 = hash01(i * 157 + 89);
            double speed = 410.0 + hash01(i * 29 + 11) * 110.0;
            double rx = x + ((h1 * w - t * (speed * 0.28)) % w + w) % w;
            double ry = y + ((h2 * h + t * speed) % h);
            gc.strokeLine(rx, ry, rx - 4.5, ry + 15.0);
        }

        gc.setStroke(rgba(224, 242, 254, 0.62));
        gc.setLineWidth(1.65);
        for (int i = 0; i < 25; i++) {
            double h1 = hash01(i * 193 + 17);
            double h2 = hash01(i * 211 + 61);
            double speed = 540.0 + hash01(i * 43 + 23) * 120.0;
            double rx = x + ((h1 * w - t * (speed * 0.30)) % w + w) % w;
            double ry = y + ((h2 * h + t * speed) % h);
            gc.strokeLine(rx, ry, rx - 6.0, ry + 20.0);

            double splashPhase = frac01(t * 2.1 + h1 * 7.0);
            if (splashPhase < 0.35) {
                double sx = x + h1 * w;
                double sy = groundY + 6 + h2 * (y + h - groundY - 12);
                double spread = splashPhase * 12.0;
                gc.strokeLine(sx, sy, sx - spread, sy - 3.5);
                gc.strokeLine(sx, sy, sx + spread, sy - 3.5);
            }
        }
    }

    private static void drawRainSplashRipple(GraphicsContext gc, double cx, double cy, double phase) {
        double rx = 4.0 + phase * 18.0;
        double ry = 1.2 + phase * 4.5;
        gc.setStroke(rgba(224, 242, 254, (1.0 - phase) * 0.48));
        gc.setLineWidth(1.1);
        gc.strokeOval(cx - rx, cy - ry, rx * 2, ry * 2);
    }

    private static void drawIndoorPottedPlant(GraphicsContext gc, double cx, double groundY) {
        gc.setFill(Color.web("#9A3412"));
        gc.fillPolygon(new double[]{cx - 12, cx + 12, cx + 9, cx - 9},
                new double[]{groundY - 22, groundY - 22, groundY, groundY}, 4);
        gc.setFill(Color.web("#C2410C"));
        gc.fillRect(cx - 13, groundY - 25, 26, 3.5);
        gc.setStroke(Color.web("#4E342E"));
        gc.setLineWidth(2.4);
        gc.strokeLine(cx, groundY - 25, cx, groundY - 40);
        gc.setFill(Color.web("#065F46"));
        gc.fillOval(cx - 20, groundY - 46, 18, 14);
        gc.fillOval(cx + 2, groundY - 46, 18, 14);
        gc.fillOval(cx - 12, groundY - 58, 24, 18);
        gc.setFill(Color.web("#10B981"));
        gc.fillOval(cx - 15, groundY - 43, 13, 10);
        gc.fillOval(cx + 3, groundY - 43, 13, 10);
        gc.fillOval(cx - 8, groundY - 53, 16, 12);
    }

    private static void drawCalligraphicSwirl(GraphicsContext gc, double startX, double y, double dir) {
        gc.beginPath();
        gc.moveTo(startX, y);
        gc.bezierCurveTo(
                startX + dir * 24, y - 10,
                startX + dir * 48, y + 10,
                startX + dir * 72, y - 2
        );
        gc.bezierCurveTo(
                startX + dir * 82, y - 7,
                startX + dir * 76, y - 14,
                startX + dir * 68, y - 9
        );
        gc.stroke();
        gc.setFill(Color.web("#F59E0B"));
        gc.fillOval(startX + dir * 10 - 2, y - 2, 4, 4);
    }

    private static void drawParkBenchFront(GraphicsContext gc, double x, double seatY, double groundY, double width) {
        gc.setFill(Color.web("#334155"));
        gc.fillRect(x + 12, seatY - 18, 6, groundY - (seatY - 18));
        gc.fillRect(x + width - 18, seatY - 18, 6, groundY - (seatY - 18));

        gc.setFill(Color.web("#78350F"));
        gc.fillRoundRect(x + 4, seatY - 22, width - 8, 7, 3, 3);
        gc.fillRoundRect(x + 4, seatY - 12, width - 8, 7, 3, 3);
        gc.setStroke(Color.web("#1E293B"));
        gc.setLineWidth(1.2);
        gc.strokeRoundRect(x + 4, seatY - 22, width - 8, 7, 3, 3);
        gc.strokeRoundRect(x + 4, seatY - 12, width - 8, 7, 3, 3);

        gc.setFill(Color.web("#92400E"));
        gc.fillRoundRect(x, seatY, width, 8, 3, 3);
        gc.strokeRoundRect(x, seatY, width, 8, 3, 3);

        gc.setFill(Color.web("#475569"));
        gc.fillRoundRect(x + 2, seatY - 10, 8, 12, 2, 2);
        gc.fillRoundRect(x + width - 10, seatY - 10, 8, 12, 2, 2);
    }

    private static void drawPixelFriend(GraphicsContext gc, WritableImage sprite, double x, double floorY, double scale, String label) {
        double sw = sprite.getWidth() * scale;
        double sh = sprite.getHeight() * scale;
        gc.setFill(rgba(15, 23, 42, 0.26));
        gc.fillOval(x + 6, floorY - 3, sw - 12, 8);
        drawPixelSprite(gc, sprite, x, floorY - sh + 2, scale);
        if (label != null && !label.isEmpty()) {
            drawNameTag(gc, x + sw * 0.5, floorY + 18, label, false);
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

        gc.setFill(rgba(15, 23, 42, 0.24));
        gc.fillOval(-28, -3, 56, 8);

        // Thân cây thuôn tự nhiên & rễ bám đất
        gc.setFill(Color.web("#4E342E"));
        gc.fillPolygon(
                new double[]{-15, 15, 8, 6, -6, -8},
                new double[]{0, 0, -24, -86, -86, -24},
                6
        );
        gc.setStroke(Color.web("#4E342E"));
        gc.setLineWidth(6.5);
        gc.setLineCap(StrokeLineCap.ROUND);
        gc.strokeLine(-2, -62, -28, -94);
        gc.strokeLine(2, -64, 28, -94);
        gc.setLineWidth(4.5);
        gc.strokeLine(0, -76, -12, -104);
        gc.strokeLine(0, -76, 12, -104);

        gc.setStroke(Color.web("#3E2723"));
        gc.setLineWidth(2.0);
        gc.strokeLine(-3, -6, -1, -62);
        gc.strokeLine(4, -4, 2, -54);

        // Tán lá phân cụm nhiều lớp tự nhiên
        gc.setFill(Color.web("#14532D"));
        gc.fillOval(-64, -114, 54, 44);
        gc.fillOval(10, -116, 54, 44);
        gc.fillOval(-46, -136, 54, 46);
        gc.fillOval(-8, -138, 54, 46);
        gc.fillOval(-30, -150, 60, 44);

        gc.setFill(Color.web("#15803D"));
        gc.fillOval(-54, -109, 44, 34);
        gc.fillOval(10, -111, 44, 34);
        gc.fillOval(-38, -130, 44, 36);
        gc.fillOval(-4, -132, 44, 36);
        gc.fillOval(-24, -142, 48, 34);

        gc.setFill(Color.web("#22C55E"));
        gc.fillOval(-34, -134, 32, 18);
        gc.fillOval(4, -132, 32, 18);
        gc.fillOval(-20, -140, 40, 20);
        gc.setFill(Color.web("#4ADE80"));
        gc.fillOval(-14, -137, 26, 11);

        gc.restore();
    }

    private static void drawSmoothStars(GraphicsContext gc, double x, double y, double w, double h) {
        int s = 1337;
        for (int i = 0; i < 26; i++) {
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
    // PIXEL-ART SPRITES ĐỒNG BỘ HOÀN TOÀN VỚI MINH KHÔI GỐC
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
            Color paper = Color.web("#FEF9C3");
            Color redSeal = Color.web("#DC2626");
            Color lensGlint = Color.web("#94A3B8");

            pxRect(pw, w, h, 10, 4, 14, 14, outline);
            pxRect(pw, w, h, 11, 5, 12, 12, skin);
            pxRect(pw, w, h, 11, 5, 12, 3, hair);
            pxRect(pw, w, h, 11, 8, 2, 6, hair);
            pxRect(pw, w, h, 21, 8, 2, 6, hair);

            pxRect(pw, w, h, 13, 10, 3, 3, outline);
            pxRect(pw, w, h, 14, 11, 1, 1, lensGlint);
            pxRect(pw, w, h, 16, 11, 2, 1, outline);
            pxRect(pw, w, h, 18, 10, 3, 3, outline);
            pxRect(pw, w, h, 19, 11, 1, 1, lensGlint);

            pxRect(pw, w, h, 7, 18, 20, 18, outline);
            pxRect(pw, w, h, 8, 19, 3, 12, shirt);
            pxRect(pw, w, h, 8, 31, 3, 1, shirtShade);
            pxRect(pw, w, h, 8, 32, 3, 3, skin);

            pxRect(pw, w, h, 12, 19, 10, 15, shirt);
            pxRect(pw, w, h, 15, 19, 4, 2, skin);
            pxRect(pw, w, h, 16, 21, 1, 13, shirtShade);
            pxRect(pw, w, h, 19, 23, 2, 2, redSeal);

            pxRect(pw, w, h, 23, 19, 3, 11, shirt);
            pxRect(pw, w, h, 23, 30, 3, 3, skin);

            pxRect(pw, w, h, 11, 35, 12, 11, outline);
            pxRect(pw, w, h, 12, 36, 4, 9, pants);
            pxRect(pw, w, h, 18, 36, 4, 9, pants);
            pxRect(pw, w, h, 10, 46, 6, 4, outline);
            pxRect(pw, w, h, 18, 46, 6, 4, outline);
            pxRect(pw, w, h, 11, 47, 4, 2, shirt);
            pxRect(pw, w, h, 19, 47, 4, 2, shirt);

            pxRect(pw, w, h, 25, 24, 8, 10, outline);
            pxRect(pw, w, h, 26, 25, 6, 8, paper);
            pxRect(pw, w, h, 28, 29, 3, 3, redSeal);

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
            Color outline = Color.web("#18181B");
            Color gown = Color.web("#1E3A8A");
            Color gownShade = Color.web("#172554");
            Color sashRed = Color.web("#DC2626");
            Color gold = Color.web("#FACC15");
            Color skin = Color.web("#FDE68A");
            Color hair = Color.web("#0F172A");
            Color white = Color.web("#F8FAFC");
            Color shoe = Color.web("#18181B");
            Color lensGlint = Color.web("#94A3B8");
            Color smile = Color.web("#B45309");

            pxRect(pw, w, h, 7, 3, 22, 3, outline);
            pxRect(pw, w, h, 11, 1, 14, 2, outline);
            pxRect(pw, w, h, 17, 3, 2, 1, gold);
            pxRect(pw, w, h, 11, 6, 14, 3, outline);
            pxRect(pw, w, h, 26, 5, 2, 8, gold);

            pxRect(pw, w, h, 11, 8, 14, 13, outline);
            pxRect(pw, w, h, 12, 9, 12, 11, skin);
            pxRect(pw, w, h, 12, 9, 12, 2, hair);
            pxRect(pw, w, h, 12, 11, 2, 6, hair);
            pxRect(pw, w, h, 22, 11, 2, 6, hair);
            pxRect(pw, w, h, 14, 13, 3, 3, outline);
            pxRect(pw, w, h, 15, 14, 1, 1, lensGlint);
            pxRect(pw, w, h, 17, 14, 2, 1, outline);
            pxRect(pw, w, h, 19, 13, 3, 3, outline);
            pxRect(pw, w, h, 20, 14, 1, 1, lensGlint);
            pxRect(pw, w, h, 16, 18, 4, 1, smile);

            pxRect(pw, w, h, 7, 21, 22, 26, outline);
            pxRect(pw, w, h, 8, 22, 3, 13, gown);
            pxRect(pw, w, h, 8, 35, 3, 3, skin);
            pxRect(pw, w, h, 12, 22, 12, 24, gown);
            pxRect(pw, w, h, 17, 34, 2, 12, gownShade);
            pxRect(pw, w, h, 16, 22, 4, 2, white);
            pxRect(pw, w, h, 13, 22, 3, 11, gold);
            pxRect(pw, w, h, 14, 22, 2, 10, sashRed);
            pxRect(pw, w, h, 20, 22, 3, 11, gold);
            pxRect(pw, w, h, 20, 22, 2, 10, sashRed);
            pxRect(pw, w, h, 25, 22, 3, 12, gown);
            pxRect(pw, w, h, 25, 34, 3, 3, skin);

            pxRect(pw, w, h, 26, 28, 9, 11, outline);
            pxRect(pw, w, h, 27, 29, 7, 9, gold);
            pxRect(pw, w, h, 28, 30, 5, 7, sashRed);

            pxRect(pw, w, h, 11, 47, 6, 4, shoe);
            pxRect(pw, w, h, 19, 47, 6, 4, shoe);

            minhGraduateSprite = img;
        }
        return minhGraduateSprite;
    }

    private static WritableImage getTuanSprite(boolean waving) {
        if (!waving && tuanSprite != null) return tuanSprite;
        if (waving && tuanWaveSprite != null) return tuanWaveSprite;

        int w = 34;
        int h = 50;
        WritableImage img = new WritableImage(w, h);
        PixelWriter pw = img.getPixelWriter();
        Color outline = Color.web("#18181B");
        Color hair = Color.web("#0F172A");
        Color skin = Color.web("#FDE68A");
        Color jacket = Color.web("#0284C7");
        Color jacketShade = Color.web("#0369A1");
        Color white = Color.web("#F8FAFC");
        Color pants = Color.web("#1E293B");
        Color smile = Color.web("#B45309");

        pxRect(pw, w, h, 10, 4, 14, 14, outline);
        pxRect(pw, w, h, 11, 5, 12, 12, skin);
        pxRect(pw, w, h, 11, 5, 12, 3, hair);
        pxRect(pw, w, h, 11, 8, 2, 5, hair);
        pxRect(pw, w, h, 21, 8, 2, 5, hair);
        pxRect(pw, w, h, 13, 10, 2, 2, outline);
        pxRect(pw, w, h, 19, 10, 2, 2, outline);
        pxRect(pw, w, h, 15, 14, 4, 1, smile);

        pxRect(pw, w, h, 11, 18, 12, 18, outline);
        pxRect(pw, w, h, 12, 19, 10, 15, jacket);
        pxRect(pw, w, h, 15, 19, 4, 15, white);
        pxRect(pw, w, h, 12, 24, 3, 2, jacketShade);

        if (waving) {
            pxRect(pw, w, h, 5, 11, 6, 12, outline);
            pxRect(pw, w, h, 6, 14, 4, 8, jacket);
            pxRect(pw, w, h, 6, 11, 4, 3, skin);
        } else {
            pxRect(pw, w, h, 7, 18, 4, 17, outline);
            pxRect(pw, w, h, 8, 19, 3, 12, jacket);
            pxRect(pw, w, h, 8, 31, 3, 3, skin);
        }

        pxRect(pw, w, h, 23, 18, 4, 17, outline);
        pxRect(pw, w, h, 23, 19, 3, 12, jacket);
        pxRect(pw, w, h, 23, 31, 3, 3, skin);

        pxRect(pw, w, h, 11, 35, 12, 11, outline);
        pxRect(pw, w, h, 12, 36, 4, 9, pants);
        pxRect(pw, w, h, 18, 36, 4, 9, pants);
        pxRect(pw, w, h, 10, 46, 6, 4, outline);
        pxRect(pw, w, h, 18, 46, 6, 4, outline);
        pxRect(pw, w, h, 11, 47, 4, 2, white);
        pxRect(pw, w, h, 19, 47, 4, 2, white);

        if (waving) tuanWaveSprite = img;
        else tuanSprite = img;
        return img;
    }

    private static WritableImage getLinhSprite(boolean holdingBouquet) {
        if (!holdingBouquet && linhSprite != null) return linhSprite;
        if (holdingBouquet && linhBouquetSprite != null) return linhBouquetSprite;

        int w = 34;
        int h = 50;
        WritableImage img = new WritableImage(w, h);
        PixelWriter pw = img.getPixelWriter();
        Color outline = Color.web("#18181B");
        Color hair = Color.web("#0F172A");
        Color skin = Color.web("#FDE68A");
        Color cardigan = Color.web("#7C3AED");
        Color white = Color.web("#F8FAFC");
        Color skirt = Color.web("#1E293B");
        Color smile = Color.web("#DC2626");

        pxRect(pw, w, h, 9, 4, 16, 15, outline);
        pxRect(pw, w, h, 11, 5, 12, 12, skin);
        pxRect(pw, w, h, 10, 5, 14, 3, hair);
        pxRect(pw, w, h, 10, 8, 2, 16, hair);
        pxRect(pw, w, h, 22, 8, 2, 16, hair);
        pxRect(pw, w, h, 13, 10, 2, 2, outline);
        pxRect(pw, w, h, 19, 10, 2, 2, outline);
        pxRect(pw, w, h, 15, 14, 4, 1, smile);

        pxRect(pw, w, h, 11, 18, 12, 17, outline);
        pxRect(pw, w, h, 12, 19, 10, 14, cardigan);
        pxRect(pw, w, h, 15, 19, 4, 14, white);

        pxRect(pw, w, h, 7, 19, 4, 15, outline);
        pxRect(pw, w, h, 8, 20, 3, 10, cardigan);
        pxRect(pw, w, h, 8, 30, 3, 3, skin);
        pxRect(pw, w, h, 23, 19, 4, 15, outline);
        pxRect(pw, w, h, 23, 20, 3, 10, cardigan);
        pxRect(pw, w, h, 23, 30, 3, 3, skin);

        pxRect(pw, w, h, 11, 34, 12, 12, outline);
        pxRect(pw, w, h, 12, 35, 4, 10, skirt);
        pxRect(pw, w, h, 18, 35, 4, 10, skirt);
        pxRect(pw, w, h, 10, 46, 6, 4, outline);
        pxRect(pw, w, h, 18, 46, 6, 4, outline);
        pxRect(pw, w, h, 11, 47, 4, 2, white);
        pxRect(pw, w, h, 19, 47, 4, 2, white);

        if (holdingBouquet) {
            pxRect(pw, w, h, 19, 24, 9, 11, outline);
            pxRect(pw, w, h, 21, 29, 5, 5, Color.web("#16A34A"));
            pxRect(pw, w, h, 20, 24, 3, 3, Color.web("#FACC15"));
            pxRect(pw, w, h, 24, 24, 3, 3, Color.web("#FACC15"));
            pxRect(pw, w, h, 22, 26, 3, 3, Color.web("#EA580C"));
        }

        if (holdingBouquet) linhBouquetSprite = img;
        else linhSprite = img;
        return img;
    }

    private static WritableImage getNamSprite() {
        if (namSprite == null) {
            int w = 34;
            int h = 50;
            WritableImage img = new WritableImage(w, h);
            PixelWriter pw = img.getPixelWriter();
            Color outline = Color.web("#18181B");
            Color hair = Color.web("#0F172A");
            Color skin = Color.web("#FDE68A");
            Color jacket = Color.web("#0F766E");
            Color white = Color.web("#F8FAFC");
            Color pants = Color.web("#1E293B");
            Color smile = Color.web("#B45309");

            pxRect(pw, w, h, 10, 4, 14, 14, outline);
            pxRect(pw, w, h, 11, 5, 12, 12, skin);
            pxRect(pw, w, h, 11, 5, 12, 3, hair);
            pxRect(pw, w, h, 11, 8, 2, 5, hair);
            pxRect(pw, w, h, 21, 8, 2, 5, hair);
            pxRect(pw, w, h, 13, 10, 2, 2, outline);
            pxRect(pw, w, h, 19, 10, 2, 2, outline);
            pxRect(pw, w, h, 15, 14, 4, 1, smile);

            pxRect(pw, w, h, 7, 18, 20, 18, outline);
            pxRect(pw, w, h, 8, 19, 3, 12, jacket);
            pxRect(pw, w, h, 8, 31, 3, 3, skin);
            pxRect(pw, w, h, 12, 19, 10, 15, jacket);
            pxRect(pw, w, h, 15, 19, 4, 15, white);
            pxRect(pw, w, h, 23, 19, 3, 12, jacket);
            pxRect(pw, w, h, 23, 31, 3, 3, skin);

            pxRect(pw, w, h, 11, 35, 12, 11, outline);
            pxRect(pw, w, h, 12, 36, 4, 9, pants);
            pxRect(pw, w, h, 18, 36, 4, 9, pants);
            pxRect(pw, w, h, 10, 46, 6, 4, outline);
            pxRect(pw, w, h, 18, 46, 6, 4, outline);
            pxRect(pw, w, h, 11, 47, 4, 2, white);
            pxRect(pw, w, h, 19, 47, 4, 2, white);

            namSprite = img;
        }
        return namSprite;
    }

    private static WritableImage getAdvisorFrontSprite() {
        if (advisorFrontSprite == null) {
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
            Color smile = Color.web("#B45309");

            pxRect(pw, w, h, 10, 3, 14, 15, outline);
            pxRect(pw, w, h, 11, 4, 12, 3, hair);
            pxRect(pw, w, h, 11, 7, 12, 10, skin);
            pxRect(pw, w, h, 11, 7, 2, 5, hair);
            pxRect(pw, w, h, 21, 7, 2, 5, hair);
            pxRect(pw, w, h, 13, 10, 3, 2, outline);
            pxRect(pw, w, h, 18, 10, 3, 2, outline);
            pxRect(pw, w, h, 15, 14, 4, 1, smile);

            pxRect(pw, w, h, 7, 18, 20, 19, outline);
            pxRect(pw, w, h, 8, 19, 3, 13, suit);
            pxRect(pw, w, h, 8, 32, 3, 3, skin);
            pxRect(pw, w, h, 12, 19, 10, 17, suit);
            pxRect(pw, w, h, 15, 19, 4, 9, shirt);
            pxRect(pw, w, h, 16, 20, 2, 8, tie);
            pxRect(pw, w, h, 23, 19, 3, 12, suit);
            pxRect(pw, w, h, 23, 31, 3, 3, skin);

            pxRect(pw, w, h, 24, 27, 7, 9, outline);
            pxRect(pw, w, h, 25, 28, 5, 7, folder);

            pxRect(pw, w, h, 11, 37, 12, 10, outline);
            pxRect(pw, w, h, 12, 38, 4, 8, Color.web("#1E293B"));
            pxRect(pw, w, h, 18, 38, 4, 8, Color.web("#1E293B"));
            pxRect(pw, w, h, 10, 46, 14, 4, outline);

            advisorFrontSprite = img;
        }
        return advisorFrontSprite;
    }

    private static WritableImage getMinhFrontSittingSprite() {
        if (minhFrontSittingSprite == null) {
            int w = 32;
            int h = 42;
            WritableImage img = new WritableImage(w, h);
            PixelWriter pw = img.getPixelWriter();
            Color outline = Color.web("#18181B");
            Color hoodRed = Color.web("#DC2626");
            Color hoodDark = Color.web("#991B1B");
            Color hair = Color.web("#0F172A");
            Color skin = Color.web("#FDE68A");
            Color white = Color.web("#F8FAFC");
            Color pants = Color.web("#27272A");
            Color lensGlint = Color.web("#94A3B8");

            pxRect(pw, w, h, 9, 2, 14, 15, outline);
            pxRect(pw, w, h, 10, 3, 12, 13, hoodRed);
            pxRect(pw, w, h, 11, 5, 10, 11, hoodDark);

            pxRect(pw, w, h, 12, 6, 8, 9, skin);
            pxRect(pw, w, h, 12, 6, 8, 2, hair);
            pxRect(pw, w, h, 12, 9, 3, 3, outline);
            pxRect(pw, w, h, 13, 10, 1, 1, lensGlint);
            pxRect(pw, w, h, 15, 10, 2, 1, outline);
            pxRect(pw, w, h, 17, 9, 3, 3, outline);
            pxRect(pw, w, h, 18, 10, 1, 1, lensGlint);

            pxRect(pw, w, h, 7, 17, 18, 13, outline);
            pxRect(pw, w, h, 8, 18, 3, 9, hoodRed);
            pxRect(pw, w, h, 9, 27, 3, 3, skin);
            pxRect(pw, w, h, 12, 18, 8, 11, hoodRed);
            pxRect(pw, w, h, 15, 18, 2, 11, white);
            pxRect(pw, w, h, 18, 20, 1, 3, white);
            pxRect(pw, w, h, 21, 18, 3, 9, hoodRed);
            pxRect(pw, w, h, 20, 27, 3, 3, skin);

            pxRect(pw, w, h, 8, 29, 16, 4, outline);
            pxRect(pw, w, h, 9, 30, 14, 2, pants);
            pxRect(pw, w, h, 9, 33, 5, 6, outline);
            pxRect(pw, w, h, 10, 33, 3, 5, pants);
            pxRect(pw, w, h, 18, 33, 5, 6, outline);
            pxRect(pw, w, h, 19, 33, 3, 5, pants);
            pxRect(pw, w, h, 8, 38, 6, 4, outline);
            pxRect(pw, w, h, 9, 39, 4, 2, white);
            pxRect(pw, w, h, 18, 38, 6, 4, outline);
            pxRect(pw, w, h, 19, 39, 4, 2, white);

            minhFrontSittingSprite = img;
        }
        return minhFrontSittingSprite;
    }

    private static WritableImage getMinhShadowSprite() {
        if (minhShadowSprite == null) {
            int w = 32;
            int h = 48;
            WritableImage img = new WritableImage(w, h);
            PixelWriter pw = img.getPixelWriter();
            Color border = Color.web("#A855F7");
            Color body = Color.web("#1E1B4B");
            Color eye = Color.web("#EF4444");

            pxRect(pw, w, h, 9, 3, 14, 15, border);
            pxRect(pw, w, h, 10, 4, 12, 13, body);
            pxRect(pw, w, h, 12, 10, 3, 2, eye);
            pxRect(pw, w, h, 17, 10, 3, 2, eye);
            pxRect(pw, w, h, 7, 18, 18, 18, border);
            pxRect(pw, w, h, 8, 19, 16, 16, body);
            pxRect(pw, w, h, 10, 36, 12, 11, border);
            pxRect(pw, w, h, 11, 37, 4, 9, body);
            pxRect(pw, w, h, 17, 37, 4, 9, body);

            minhShadowSprite = img;
        }
        return minhShadowSprite;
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
        return Color.rgb(r, g, b, Math.clamp(alpha, 0.0, 1.0));
    }

    private static double frac01(double value) {
        double mod = value % 1.0;
        return mod < 0.0 ? mod + 1.0 : mod;
    }

    private static double hash01(int seed) {
        int n = seed * 0x5f356495;
        n = (n ^ (n >>> 15)) * 0x85ebca6b;
        n = (n ^ (n >>> 13)) * 0xc2b2ae35;
        n = n ^ (n >>> 16);
        return (n & 0x7fffffff) / (double) 0x7fffffff;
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