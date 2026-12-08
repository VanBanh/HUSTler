package org.example.hustler.graphics;

import javafx.scene.canvas.GraphicsContext;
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
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;

import java.util.ArrayList;
import java.util.List;

public final class StoryCutsceneRenderer {

    private static WritableImage minhFrontSprite;
    private static WritableImage minhExhaustedSprite;
    private static WritableImage minhSittingSprite;
    private static WritableImage minhSittingLeftSprite;
    private static WritableImage minhStandingSprite;
    private static WritableImage minhBackSprite;
    private static WritableImage advisorLeftSprite;
    private static WritableImage advisorRightSprite;

    private StoryCutsceneRenderer() {
    }

    // =========================================================================
    // NỀN LƯỚI, KHUNG PIXEL & VĂN BẢN DÙNG CHUNG CHO INTRO / OUTRO / GAME OVER
    // =========================================================================
    public static void renderBackdropGrid(GraphicsContext gc, double w, double h) {
        gc.setFill(Color.web("#070B14"));
        gc.fillRect(0, 0, w, h);

        gc.setStroke(Color.web("#111827"));
        gc.setLineWidth(1.0);
        double gridStep = 28.0;
        for (double gx = 0; gx < w; gx += gridStep) {
            gc.strokeLine(gx, 0, gx, h);
        }
        for (double gy = 0; gy < h; gy += gridStep) {
            gc.strokeLine(0, gy, w, gy);
        }
    }

    public static void drawPixelFrame(
            GraphicsContext gc, double x, double y, double w, double h,
            Color bg, Color border, Color cornerDot) {
        gc.setFill(bg);
        gc.fillRect(x, y, w, h);

        gc.setStroke(border);
        gc.setLineWidth(3.0);
        gc.strokeRect(x, y, w, h);

        gc.setFill(cornerDot);
        gc.fillRect(x - 2, y - 2, 5, 5);
        gc.fillRect(x + w - 3, y - 2, 5, 5);
        gc.fillRect(x - 2, y + h - 3, 5, 5);
        gc.fillRect(x + w - 3, y + h - 3, 5, 5);
    }

    public static double measureTextWidth(String text, Font font) {
        if (text == null || text.isEmpty()) {
            return 0.0;
        }
        Font activeFont = (font != null) ? font : Font.font("Segoe UI", FontWeight.NORMAL, 14);
        try {
            Text probe = new Text(text);
            probe.setFont(activeFont);
            double width = probe.getLayoutBounds().getWidth();
            if (width > 0.0) {
                return width;
            }
        } catch (Throwable ignored) {
            // Fallback an toàn trong môi trường unit test không khởi chạy JavaFX Toolkit
        }
        return text.length() * activeFont.getSize() * 0.56;
    }

    /**
     * Vẽ thanh tiêu đề góc trên trái cho mọi màn cắt cảnh với font tiếng Việt chuẩn ({@code Segoe UI})
     * và bề rộng khung tự động co giãn vừa khít theo nội dung (không bao giờ tràn viền hoặc đè lên ô chỉ số slide).
     *
     * @return Bề rộng thực tế {@code headerBoxW} đã vẽ để căn tọa độ các ô chỉ số slide ngay bên phải.
     */
    public static double drawCutsceneHeader(
            GraphicsContext gc,
            double marginX, double topY, double topH, double maxHeaderW,
            String text, Color bg, Color border, Color cornerDot, Color textColor) {
        Font headerFont = Font.font("Segoe UI", FontWeight.BOLD, 13.5);
        double textW = measureTextWidth(text, headerFont);
        double safeMaxW = Math.max(260.0, maxHeaderW);
        double headerBoxW = Math.max(280.0, Math.min(safeMaxW, Math.ceil(textW) + 36.0));

        drawPixelFrame(gc, marginX, topY, headerBoxW, topH, bg, border, cornerDot);

        gc.setTextAlign(TextAlignment.LEFT);
        gc.setFont(headerFont);
        gc.setFill(textColor);
        gc.fillText(text, marginX + 16.0, topY + topH * 0.5 + 5.0, Math.max(80.0, headerBoxW - 32.0));
        return headerBoxW;
    }

    public static void drawWrappedText(GraphicsContext gc, String text, double x, double y, double maxWidth, double lineHeight) {
        if (text == null || text.isEmpty()) return;
        Font activeFont = gc.getFont();
        String[] words = text.split(" ");
        StringBuilder line = new StringBuilder();
        double curY = y;

        for (String word : words) {
            String test = line.length() == 0 ? word : line + " " + word;
            if (measureTextWidth(test, activeFont) > maxWidth && line.length() > 0) {
                gc.fillText(line.toString(), x, curY, maxWidth);
                line = new StringBuilder(word);
                curY += lineHeight;
            } else {
                line = new StringBuilder(test);
            }
        }
        if (line.length() > 0) {
            gc.fillText(line.toString(), x, curY, maxWidth);
        }
    }

    /**
     * Vẽ đoạn văn bản chạy chữ từng ký tự dựa trên bố cục xuống dòng của toàn bộ chuỗi gốc,
     * tránh hiện tượng nhảy từ sang dòng dưới trong lúc đang gõ chữ.
     */
    public static void drawWrappedTextRevealed(
            GraphicsContext gc, String fullText, int visibleLen,
            double x, double y, double maxWidth, double lineHeight) {
        if (fullText == null || fullText.isEmpty() || visibleLen <= 0) return;
        Font activeFont = gc.getFont();
        String[] words = fullText.split(" ");
        List<String> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();

        for (String word : words) {
            String test = line.length() == 0 ? word : line + " " + word;
            if (measureTextWidth(test, activeFont) > maxWidth && line.length() > 0) {
                lines.add(line.toString());
                line = new StringBuilder(word);
            } else {
                line = new StringBuilder(test);
            }
        }
        if (line.length() > 0) {
            lines.add(line.toString());
        }

        int remaining = Math.min(visibleLen, fullText.length());
        double curY = y;
        for (int i = 0; i < lines.size() && remaining > 0; i++) {
            String ln = lines.get(i);
            if (remaining >= ln.length()) {
                gc.fillText(ln, x, curY, maxWidth);
                remaining -= ln.length();
                if (i < lines.size() - 1) {
                    remaining -= 1;
                }
            } else {
                gc.fillText(ln.substring(0, remaining), x, curY, maxWidth);
                remaining = 0;
            }
            curY += lineHeight;
        }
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

    // =========================================================================
    // ĐIỀU PHỐI INTRO (5 CẢNH) • OUTRO (3 CẢNH) • GAME OVER (3 CẢNH)
    // =========================================================================
    public static void renderIntroScene(GraphicsContext gc, int index, double x, double y, double w, double h, double t) {
        switch (index) {
            case 0 -> renderScene01CanteenD3(gc, x, y, w, h);
            case 1 -> renderScene02ParabolGate(gc, x, y, w, h, t);
            case 2 -> renderScene03TaQuangBuuFWraiths(gc, x, y, w, h, t);
            case 3 -> renderScene04StadiumHust(gc, x, y, w, h, t);
            default -> renderScene05RoadToB1(gc, x, y, w, h, t);
        }
        applyVignette(gc, x, y, w, h, 0.45);
    }

    public static void renderOutroScene(GraphicsContext gc, int index, double x, double y, double w, double h, double t) {
        switch (index) {
            case 0 -> renderOutro01B1BreakerCleared(gc, x, y, w, h, t);
            case 1 -> renderOutro02DawnAtParabolGate(gc, x, y, w, h, t);
            default -> renderOutro03ExamRoomMorning(gc, x, y, w, h, t);
        }
        applyVignette(gc, x, y, w, h, 0.24);
    }

    public static void renderGameOverScene(GraphicsContext gc, int index, String locationTag, double x, double y, double w, double h, double t) {
        switch (index) {
            case 0 -> renderGameOver01ExhaustedAtCampus(gc, locationTag, x, y, w, h, t);
            case 1 -> renderGameOver02B1SealOverwhelmed(gc, x, y, w, h, t);
            default -> renderGameOver03MissedExamDoor(gc, x, y, w, h, t);
        }
        applyVignette(gc, x, y, w, h, 0.36);
    }

    // =========================================================================
    // 5 CẢNH MỞ ĐẦU (INTRO)
    // =========================================================================
    private static void renderScene01CanteenD3(GraphicsContext gc, double x, double y, double w, double h) {
        double floorY = y + h * 0.75;

        LinearGradient wallGrad = new LinearGradient(0, y, 0, floorY, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#1C100B")),
                new Stop(0.55, Color.web("#2E1911")),
                new Stop(1.0, Color.web("#1E110C")));
        gc.setFill(wallGrad);
        gc.fillRect(x, y, w, floorY - y);

        gc.setFill(Color.web("#120A07"));
        gc.fillRect(x, y, w, h * 0.055);
        gc.fillRect(x, y + h * 0.46, w, 4);

        gc.setFill(Color.web("#334155"));
        gc.fillRect(x + w * 0.14, y + h * 0.06, 95, 5);
        gc.setFill(Color.web("#64748B"));
        gc.fillRect(x + w * 0.16, y + h * 0.075, 91, 3);

        double tileWallW = w * 0.34;
        gc.setFill(Color.web("#261710"));
        gc.fillRect(x + w * 0.02, y + h * 0.07, tileWallW, floorY - (y + h * 0.07));
        gc.setStroke(Color.web("#3B2318"));
        gc.setLineWidth(1.0);
        for (double ty = y + h * 0.10; ty < floorY; ty += 18) {
            gc.strokeLine(x + w * 0.02, ty, x + w * 0.02 + tileWallW, ty);
        }

        gc.setFill(Color.web("#25140D"));
        gc.fillRect(x, floorY, w, y + h - floorY);
        int rows = 4;
        double rowH = (y + h - floorY) / rows;
        double tileW = 42.0;
        for (int r = 0; r < rows; r++) {
            double ry = floorY + r * rowH;
            for (int c = -1; c < (int) (w / tileW) + 2; c++) {
                double tx = x + c * tileW + (r % 2) * (tileW * 0.5);
                gc.setFill(((r + c) % 2 == 0) ? Color.web("#3B2116") : Color.web("#26140D"));
                gc.fillRect(tx, ry, tileW - 1, rowH - 1);
            }
        }

        double winW = w * 0.18;
        double winH = h * 0.34;
        double winY = y + h * 0.15;
        drawCleanNightWindow(gc, x + w * 0.51, winY, winW, winH);
        drawCleanNightWindow(gc, x + w * 0.74, winY, winW, winH);

        double menuX = x + w * 0.04;
        double menuY = y + h * 0.09;
        double menuW = w * 0.25;
        double menuH = h * 0.15;
        gc.setFill(Color.web("#0F172A"));
        gc.fillRoundRect(menuX, menuY, menuW, menuH, 6, 6);
        gc.setStroke(Color.web("#D97706"));
        gc.setLineWidth(2.0);
        gc.strokeRoundRect(menuX, menuY, menuW, menuH, 6, 6);

        gc.setTextAlign(TextAlignment.LEFT);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11));
        gc.setFill(Color.web("#FBBF24"));
        gc.fillText("CĂN TIN D3 • THỰC ĐƠN ĐÊM", menuX + 10, menuY + 17);
        gc.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 10.5));
        gc.setFill(Color.web("#38BDF8"));
        gc.fillText("Cơm sườn nướng   •   Trà đá", menuX + 10, menuY + 32);
        gc.setFill(Color.web("#F87171"));
        gc.fillText("Bánh mì chảo     •   Cà phê", menuX + 10, menuY + 46);

        double shelfX = x + w * 0.04;
        double shelfY = y + h * 0.27;
        double shelfW = w * 0.22;
        gc.setFill(Color.web("#64748B"));
        gc.fillRect(shelfX + 8, shelfY, 4, floorY - shelfY - h * 0.18);
        gc.fillRect(shelfX + shelfW - 12, shelfY, 4, floorY - shelfY - h * 0.18);
        gc.setFill(Color.web("#94A3B8"));
        gc.fillRect(shelfX, shelfY + 18, shelfW, 4);
        gc.fillRect(shelfX, shelfY + 44, shelfW, 4);

        gc.setFill(Color.web("#E2E8F0"));
        gc.fillRoundRect(shelfX + 18, shelfY + 4, 24, 14, 4, 4);
        gc.fillRoundRect(shelfX + 52, shelfY + 6, 28, 12, 4, 4);
        gc.setFill(Color.web("#38BDF8"));
        gc.fillRoundRect(shelfX + 94, shelfY + 2, 22, 16, 4, 4);
        gc.setFill(Color.web("#F8FAFC"));
        gc.fillRoundRect(shelfX + 22, shelfY + 28, 22, 16, 4, 4);
        gc.fillRoundRect(shelfX + 64, shelfY + 30, 32, 14, 4, 4);

        double counterX = x + w * 0.03;
        double counterW = w * 0.31;
        double counterH = h * 0.20;
        double counterY = floorY - counterH;
        gc.setFill(Color.web("#5C240C"));
        gc.fillRect(counterX, counterY, counterW, counterH);
        gc.setFill(Color.web("#9A3412"));
        gc.fillRect(counterX + 6, counterY + 8, counterW - 12, counterH - 14);
        gc.setFill(Color.web("#D97706"));
        gc.fillRoundRect(counterX - 5, counterY - 5, counterW + 10, 7, 3, 3);

        gc.setFill(Color.web("#334155"));
        gc.fillRect(counterX + 6, counterY - 12, 24, 7);
        gc.setFill(Color.web("#475569"));
        gc.fillRect(counterX + 8, counterY - 15, 20, 3);

        double caseX = counterX + 38;
        double caseY = counterY - 36;
        double caseW = counterW - 52;
        gc.setFill(rgba(186, 230, 253, 0.16));
        gc.fillRect(caseX, caseY, caseW, 31);
        gc.setStroke(Color.web("#CBD5E1"));
        gc.setLineWidth(1.8);
        gc.strokeRect(caseX, caseY, caseW, 31);
        gc.setFill(Color.web("#EF4444"));
        gc.fillRoundRect(caseX + 10, caseY + 19, 34, 9, 3, 3);
        gc.setFill(Color.web("#22C55E"));
        gc.fillRoundRect(caseX + 54, caseY + 19, 38, 9, 3, 3);
        gc.setFill(Color.web("#F59E0B"));
        gc.fillRoundRect(caseX + 102, caseY + 19, 36, 9, 3, 3);

        double boardX = x + w * 0.365;
        double boardY = y + h * 0.32;
        gc.setFill(Color.web("#78350F"));
        gc.fillRect(boardX, boardY, 96, 46);
        gc.setFill(Color.web("#FEF3C7"));
        gc.fillRect(boardX + 8, boardY + 7, 34, 24);
        gc.setFill(Color.web("#E0F2FE"));
        gc.fillRect(boardX + 50, boardY + 10, 38, 28);

        double clkX = x + w * 0.365;
        double clkY = y + h * 0.15;
        gc.setFill(Color.web("#090D16"));
        gc.fillRoundRect(clkX, clkY, 96, 36, 6, 6);
        gc.setStroke(Color.web("#EF4444"));
        gc.setLineWidth(2.0);
        gc.strokeRoundRect(clkX, clkY, 96, 36, 6, 6);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 21));
        gc.setFill(Color.web("#F87171"));
        gc.fillText("23:45", clkX + 48, clkY + 25);

        double bgTableX = x + w * 0.78;
        double bgTableY = floorY - h * 0.13;
        gc.setFill(Color.web("#3E1F10"));
        gc.fillRect(bgTableX + 12, bgTableY + 6, 6, floorY - bgTableY - 6);
        gc.fillRect(bgTableX + 86, bgTableY + 6, 6, floorY - bgTableY - 6);
        gc.setFill(Color.web("#6B3418"));
        gc.fillRoundRect(bgTableX, bgTableY, 104, 7, 3, 3);
        gc.setFill(Color.web("#1E293B"));
        gc.fillRect(bgTableX + 104, bgTableY - 16, 6, floorY - (bgTableY - 16));
        gc.fillRect(bgTableX + 88, bgTableY + 2, 22, 5);

        double lampX = x + w * 0.60;
        double lampHeadY = y + h * 0.14;
        gc.setStroke(Color.web("#0F172A"));
        gc.setLineWidth(3.0);
        gc.strokeLine(lampX, y, lampX, lampHeadY);

        LinearGradient lightCone = new LinearGradient(0, lampHeadY, 0, floorY + 10, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, rgba(254, 240, 138, 0.42)),
                new Stop(0.55, rgba(253, 224, 71, 0.15)),
                new Stop(1.0, rgba(253, 224, 71, 0.0)));
        gc.setFill(lightCone);
        gc.fillPolygon(
                new double[]{lampX - 18, lampX + 18, lampX + 145, lampX - 145},
                new double[]{lampHeadY + 8, lampHeadY + 8, floorY + 12, floorY + 12},
                4
        );

        gc.setFill(Color.web("#D97706"));
        gc.fillPolygon(
                new double[]{lampX - 12, lampX + 12, lampX + 22, lampX - 22},
                new double[]{lampHeadY, lampHeadY, lampHeadY + 10, lampHeadY + 10},
                4
        );
        gc.setFill(Color.web("#FEF9C3"));
        gc.fillOval(lampX - 8, lampHeadY + 7, 16, 7);

        double tableX = x + w * 0.49;
        double tableW = w * 0.24;
        double tableY = floorY - h * 0.16;
        gc.setFill(rgba(5, 8, 17, 0.45));
        gc.fillOval(tableX + 10, floorY - 4, tableW - 20, 12);

        gc.setFill(Color.web("#451A03"));
        gc.fillRect(tableX + 18, tableY + 8, 9, floorY - tableY - 6);
        gc.fillRect(tableX + tableW - 27, tableY + 8, 9, floorY - tableY - 6);
        gc.setFill(Color.web("#92400E"));
        gc.fillRoundRect(tableX, tableY, tableW, 9, 4, 4);
        gc.setFill(Color.web("#B45309"));
        gc.fillRect(tableX + 2, tableY + 1, tableW - 4, 3);

        double chairX = tableX - 38;
        gc.setFill(Color.web("#1E293B"));
        gc.fillRoundRect(chairX, tableY - 28, 9, 36, 3, 3);
        gc.fillRoundRect(chairX + 2, tableY + 4, 38, 6, 3, 3);
        gc.fillRect(chairX + 5, tableY + 10, 5, floorY - (tableY + 10) + 2);
        gc.fillRect(chairX + 28, tableY + 10, 5, floorY - (tableY + 10) + 2);

        WritableImage sittingSprite = getMinhSittingSprite();
        double spriteScale = 1.95;
        double sw = sittingSprite.getWidth() * spriteScale;
        double sh = sittingSprite.getHeight() * spriteScale;
        boolean prevSmooth = gc.isImageSmoothing();
        gc.setImageSmoothing(false);
        gc.drawImage(sittingSprite, Math.round(chairX + 2), Math.round(floorY - sh + 2), Math.round(sw), Math.round(sh));
        gc.setImageSmoothing(prevSmooth);

        gc.setFill(Color.web("#DC2626"));
        gc.fillRoundRect(tableX + 24, tableY - 7, 36, 7, 2, 2);
        gc.setFill(Color.web("#F8FAFC"));
        gc.fillRect(tableX + 26, tableY - 5, 32, 3);
        gc.setFill(Color.web("#0284C7"));
        gc.fillRoundRect(tableX + 27, tableY - 13, 31, 6, 2, 2);

        gc.setFill(Color.web("#F8FAFC"));
        gc.fillPolygon(
                new double[]{tableX + 66, tableX + 98, tableX + 94, tableX + 62},
                new double[]{tableY - 4, tableY - 4, tableY, tableY},
                4
        );
        gc.setFill(Color.web("#334155"));
        gc.fillRect(tableX + 108, tableY - 3, 36, 3);
        gc.fillPolygon(
                new double[]{tableX + 140, tableX + 148, tableX + 144, tableX + 136},
                new double[]{tableY - 26, tableY - 26, tableY - 2, tableY - 2},
                4
        );
        RadialGradient screenGlow = new RadialGradient(0, 0, tableX + 120, tableY - 14, 48, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, rgba(56, 189, 248, 0.35)),
                new Stop(1.0, Color.TRANSPARENT));
        gc.setFill(screenGlow);
        gc.fillOval(tableX + 72, tableY - 62, 96, 96);

        gc.setFill(Color.web("#475569"));
        gc.fillRect(tableX + 153, tableY - 11, 8, 11);
        gc.setFill(Color.web("#FACC15"));
        gc.fillRect(tableX + 155, tableY - 16, 2, 5);
        gc.setFill(Color.web("#EF4444"));
        gc.fillRect(tableX + 158, tableY - 15, 2, 4);

        double mugX = tableX + 170;
        gc.setFill(Color.web("#CBD5E1"));
        gc.fillRoundRect(mugX - 3, tableY - 2, 18, 2, 1, 1);
        gc.setFill(Color.web("#F8FAFC"));
        gc.fillRoundRect(mugX, tableY - 14, 12, 12, 3, 3);
        gc.setStroke(Color.web("#CBD5E1"));
        gc.setLineWidth(1.8);
        gc.strokeArc(mugX + 10, tableY - 12, 6, 8, -90, 180, ArcType.OPEN);
    }

    private static void renderScene02ParabolGate(GraphicsContext gc, double x, double y, double w, double h, double t) {
        double groundY = y + h * 0.77;

        LinearGradient sky = new LinearGradient(0, y, 0, groundY, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#040711")),
                new Stop(0.60, Color.web("#0B1324")),
                new Stop(1.0, Color.web("#162038")));
        gc.setFill(sky);
        gc.fillRect(x, y, w, groundY - y);

        drawSmoothStars(gc, x, y, w, h * 0.48, 34);

        gc.setFill(Color.web("#0B111E"));
        gc.fillRect(x + w * 0.02, groundY - h * 0.30, w * 0.16, h * 0.30);
        gc.fillRect(x + w * 0.20, groundY - h * 0.22, w * 0.12, h * 0.22);
        gc.fillRect(x + w * 0.56, groundY - h * 0.26, w * 0.18, h * 0.26);
        gc.fillRect(x + w * 0.84, groundY - h * 0.32, w * 0.15, h * 0.32);

        gc.setFill(rgba(254, 240, 138, 0.25));
        gc.fillRect(x + w * 0.05, groundY - h * 0.24, 10, 7);
        gc.fillRect(x + w * 0.11, groundY - h * 0.18, 10, 7);
        gc.fillRect(x + w * 0.60, groundY - h * 0.20, 12, 7);
        gc.fillRect(x + w * 0.88, groundY - h * 0.25, 12, 8);
        gc.fillRect(x + w * 0.93, groundY - h * 0.19, 12, 8);

        drawRealisticTree(gc, x + w * 0.07, groundY, 1.02);
        drawRealisticTree(gc, x + w * 0.23, groundY, 0.82);
        drawRealisticTree(gc, x + w * 0.61, groundY, 0.88);
        drawRealisticTree(gc, x + w * 0.92, groundY, 1.06);

        drawCampusStreetLamp(gc, x + w * 0.17, groundY, h * 0.44);
        drawCampusStreetLamp(gc, x + w * 0.83, groundY, h * 0.44);

        double gateHouseX = x + w * 0.66;
        double gateHouseW = w * 0.14;
        double gateHouseH = h * 0.22;
        double gateHouseY = groundY - gateHouseH;

        gc.setFill(Color.web("#E2E8F0"));
        gc.fillRect(gateHouseX, gateHouseY, gateHouseW, gateHouseH);
        gc.setFill(Color.web("#CBD5E1"));
        gc.fillRect(gateHouseX, gateHouseY + gateHouseH - 14, gateHouseW, 14);
        gc.setFill(Color.web("#991B1B"));
        gc.fillPolygon(
                new double[]{gateHouseX - 7, gateHouseX + gateHouseW + 7, gateHouseX + gateHouseW + 2, gateHouseX - 2},
                new double[]{gateHouseY, gateHouseY, gateHouseY - 10, gateHouseY - 10},
                4
        );
        double gwX = gateHouseX + 14;
        double gwY = gateHouseY + 12;
        double gwW = gateHouseW - 28;
        gc.setFill(Color.web("#FEF08A"));
        gc.fillRect(gwX, gwY, gwW, 24);
        gc.setStroke(Color.web("#1E293B"));
        gc.setLineWidth(2.0);
        gc.strokeRect(gwX, gwY, gwW, 24);
        gc.strokeLine(gwX + gwW / 3.0, gwY, gwX + gwW / 3.0, gwY + 24);
        gc.strokeLine(gwX + 2 * gwW / 3.0, gwY, gwX + 2 * gwW / 3.0, gwY + 24);

        double signX = x + w * 0.595;
        double signY = groundY - 46;
        gc.setFill(Color.web("#CBD5E1"));
        gc.fillRect(signX, signY, 54, 46);
        gc.setFill(Color.web("#991B1B"));
        gc.fillRect(signX + 5, signY + 6, 44, 18);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 10));
        gc.setFill(Color.web("#FEF08A"));
        gc.fillText("HUST", signX + 27, signY + 18);

        double archCx = x + w * 0.41;
        double archTopY = y + h * 0.13;
        double halfSpan = w * 0.175;

        double surgePulse = 0.72 + 0.28 * Math.sin(t * 4.5);
        RadialGradient gateCoreGlow = new RadialGradient(
                0, 0, archCx, groundY - 18, halfSpan * 1.15, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, rgba(220, 38, 38, 0.36 * surgePulse)),
                new Stop(0.55, rgba(153, 27, 27, 0.16 * surgePulse)),
                new Stop(1.0, Color.TRANSPARENT)
        );
        gc.setFill(gateCoreGlow);
        gc.fillOval(archCx - halfSpan * 1.15, groundY - halfSpan * 0.85, halfSpan * 2.3, halfSpan * 1.5);

        double verticalPulse = 0.45 + 0.55 * Math.sin(t * 6.0);
        for (int dx = (int) -halfSpan + 22; dx <= (int) halfSpan - 22; dx += 18) {
            double norm = dx / halfSpan;
            double py = archTopY + (groundY - archTopY) * norm * norm + 9;
            if (py < groundY - 4) {
                gc.setStroke(rgba(239, 68, 68, verticalPulse * 0.32));
                gc.setLineWidth(5.5);
                gc.strokeLine(archCx + dx, py, archCx + dx, groundY - 2);

                gc.setStroke(rgba(252, 165, 165, 0.30 + 0.70 * verticalPulse));
                gc.setLineWidth(2.0);
                gc.strokeLine(archCx + dx, py, archCx + dx, groundY - 2);

                gc.setFill(rgba(254, 202, 202, 0.45 + 0.55 * verticalPulse));
                gc.fillOval(archCx + dx - 2.2, py - 2.2, 4.4, 4.4);
                gc.fillOval(archCx + dx - 2.2, groundY - 5.5, 4.4, 4.4);
            }
        }

        gc.setLineCap(StrokeLineCap.BUTT);
        gc.setStroke(Color.web("#94A3B8"));
        gc.setLineWidth(15.0);
        strokeParabolCurve(gc, archCx - 6, archTopY, groundY, halfSpan);

        gc.setStroke(Color.web("#F8FAFC"));
        gc.setLineWidth(12.0);
        strokeParabolCurve(gc, archCx + 3, archTopY, groundY, halfSpan);

        double leftFootX = archCx - halfSpan - 20;
        double rightFootX = archCx + halfSpan - 20;
        gc.setFill(Color.web("#CBD5E1"));
        gc.fillRoundRect(leftFootX, groundY - 22, 40, 22, 4, 4);
        gc.fillRoundRect(rightFootX, groundY - 22, 40, 22, 4, 4);
        gc.setFill(Color.web("#B91C1C"));
        gc.fillRect(leftFootX + 12, groundY - 16, 16, 10);
        gc.fillRect(rightFootX + 12, groundY - 16, 16, 10);

        gc.setStroke(Color.web("#64748B"));
        gc.setLineWidth(3.0);
        gc.strokeLine(x + 12, groundY - 58, leftFootX - 6, groundY - 58);
        gc.strokeLine(x + 12, groundY - 22, leftFootX - 6, groundY - 22);
        for (double fx = x + 18; fx < leftFootX - 8; fx += 15) {
            gc.strokeLine(fx, groundY - 68, fx, groundY);
        }
        gc.setFill(Color.web("#065F46"));
        for (double hx = x + 16; hx < leftFootX - 24; hx += 26) {
            gc.fillOval(hx, groundY - 18, 30, 18);
        }

        double floorBottomY = y + h;
        gc.setFill(Color.web("#1E2433"));
        gc.fillRect(x, groundY, w, floorBottomY - groundY);
        gc.setFill(Color.web("#475569"));
        gc.fillRect(x, groundY, w, 5);
        gc.setStroke(Color.web("#0F172A"));
        gc.setLineWidth(1.5);
        for (int r = 1; r <= 3; r++) {
            gc.strokeLine(x, groundY + r * 16, x + w, groundY + r * 16);
        }
        for (double gx = x + 36; gx < x + w; gx += 72) {
            gc.strokeLine(gx, groundY + 5, gx - 12, floorBottomY);
        }

        double blinkA = 0.35 + 0.65 * (0.5 + 0.5 * Math.sin(t * 7.5));
        double blinkB = 0.35 + 0.65 * (0.5 + 0.5 * Math.sin(t * 9.0 + 1.8));
        double floorH = Math.max(24.0, floorBottomY - groundY);

        drawRealisticCrackPath(gc,
                new double[]{archCx - 12, archCx - 24, archCx - 20, archCx - 35, archCx - 32, archCx - 52, archCx - 64},
                new double[]{groundY + 3, groundY + floorH * 0.22, groundY + floorH * 0.38, groundY + floorH * 0.56, groundY + floorH * 0.72, groundY + floorH * 0.88, floorBottomY},
                4.2, surgePulse * blinkA
        );
        drawRealisticCrackPath(gc,
                new double[]{archCx + 18, archCx + 30, archCx + 26, archCx + 44, archCx + 40, archCx + 64, archCx + 78},
                new double[]{groundY + 3, groundY + floorH * 0.20, groundY + floorH * 0.36, groundY + floorH * 0.54, groundY + floorH * 0.70, groundY + floorH * 0.86, floorBottomY},
                4.2, surgePulse * blinkB
        );
        drawRealisticCrackPath(gc,
                new double[]{archCx - 24, archCx - 46, archCx - 64, archCx - 88, archCx - 114},
                new double[]{groundY + floorH * 0.22, groundY + floorH * 0.34, groundY + floorH * 0.52, groundY + floorH * 0.72, floorBottomY - 4},
                2.8, blinkB
        );
        drawRealisticCrackPath(gc,
                new double[]{archCx + 30, archCx + 54, archCx + 76, archCx + 102, archCx + 126},
                new double[]{groundY + floorH * 0.20, groundY + floorH * 0.32, groundY + floorH * 0.50, groundY + floorH * 0.70, floorBottomY - 6},
                2.8, blinkA
        );

        int spanRange = Math.max(1, (int) (halfSpan * 1.36));
        for (int i = 0; i < 10; i++) {
            double pPhase = frac01((t * 0.8) + i * 0.17);
            double px = archCx - halfSpan * 0.68 + ((i * 47) % spanRange) + Math.sin(t * 3.0 + i) * 5.0;
            double py = groundY - 4 - pPhase * 52.0;
            double pAlpha = (1.0 - pPhase) * 0.85;
            gc.setFill(rgba(248, 113, 113, pAlpha));
            gc.fillOval(px, py, 3.0, 3.0);
        }
    }

    private static void renderScene03TaQuangBuuFWraiths(GraphicsContext gc, double x, double y, double w, double h, double t) {
        double groundY = y + h * 0.80;

        LinearGradient sky = new LinearGradient(0, y, 0, groundY, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#060B19")),
                new Stop(0.65, Color.web("#0F172A")),
                new Stop(1.0, Color.web("#1E293B")));
        gc.setFill(sky);
        gc.fillRect(x, y, w, groundY - y);

        drawSmoothStars(gc, x, y, w, h * 0.42, 30);

        gc.setFill(Color.web("#0C1322"));
        gc.fillRect(x + w * 0.02, groundY - h * 0.24, w * 0.20, h * 0.24);
        gc.fillRect(x + w * 0.78, groundY - h * 0.24, w * 0.20, h * 0.24);

        double libW = w * 0.52;
        double libX = x + (w - libW) * 0.5;
        double libTopY = y + h * 0.06;
        double libH = groundY - libTopY;

        gc.setFill(Color.web("#F1F5F9"));
        gc.fillRect(libX + 26, libTopY, libW - 52, libH);
        gc.setFill(Color.web("#E2E8F0"));
        gc.fillRect(libX, libTopY, 34, libH);
        gc.fillRect(libX + libW - 34, libTopY, 34, libH);
        gc.setFill(Color.web("#FFFFFF"));
        gc.fillRect(libX - 6, libTopY - 5, libW + 12, 7);

        gc.setFill(Color.web("#CBD5E1"));
        gc.fillRect(libX + 10, libTopY + 8, 4, libH - 12);
        gc.fillRect(libX + libW - 14, libTopY + 8, 4, libH - 12);

        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 6; c++) {
                double wx = libX + 46 + c * ((libW - 92) / 6.0);
                double wy = libTopY + 14 + r * 24;
                boolean lit = (r == 0 || c == 2 || c == 3);
                gc.setFill(Color.web("#94A3B8"));
                gc.fillRect(wx - 1.5, wy - 1.5, 31, 17);
                gc.setFill(lit ? Color.web("#FDE68A") : Color.web("#334155"));
                gc.fillRect(wx, wy, 28, 14);
                if (lit) {
                    gc.setFill(Color.web("#D97706"));
                    gc.fillRect(wx + 3, wy + 7, 6, 7);
                    gc.fillRect(wx + 12, wy + 5, 5, 9);
                    gc.fillRect(wx + 20, wy + 8, 5, 6);
                }
            }
        }

        double louverY = libTopY + libH * 0.48;
        gc.setFill(Color.web("#FFFFFF"));
        gc.fillRect(libX + 28, louverY, libW - 56, 38);
        gc.setFill(Color.web("#94A3B8"));
        for (double ly = louverY + 4; ly < louverY + 36; ly += 7) {
            gc.fillRect(libX + 28, ly, libW - 56, 2.5);
        }

        double clkCx = x + w * 0.5;
        double clkCy = louverY + 20;
        gc.setFill(Color.web("#1E293B"));
        gc.fillOval(clkCx - 20, clkCy - 20, 40, 40);
        gc.setFill(Color.web("#FFFFFF"));
        gc.fillOval(clkCx - 16, clkCy - 16, 32, 32);
        gc.setStroke(Color.web("#0F172A"));
        gc.setLineWidth(2.2);
        gc.strokeLine(clkCx, clkCy, clkCx, clkCy - 11);
        gc.strokeLine(clkCx, clkCy, clkCx + 8, clkCy + 3);

        double doorW = libW * 0.28;
        double doorX = clkCx - doorW * 0.5;
        double doorY = groundY - 46;
        gc.setFill(Color.web("#CBD5E1"));
        gc.fillRect(doorX - 6, doorY - 6, doorW + 12, 52);
        gc.setFill(Color.web("#FEF08A"));
        gc.fillRect(doorX, doorY, doorW, 46);
        gc.setStroke(Color.web("#94A3B8"));
        gc.setLineWidth(2.0);
        gc.strokeLine(clkCx, doorY, clkCx, groundY);
        gc.setFill(Color.web("#E2E8F0"));
        gc.fillRect(doorX - 14, groundY - 4, doorW + 28, 4);

        drawCampusStreetLamp(gc, x + w * 0.21, groundY, h * 0.36);
        drawCampusStreetLamp(gc, x + w * 0.79, groundY, h * 0.36);
        drawStoneBench(gc, x + w * 0.14, groundY);
        drawStoneBench(gc, x + w * 0.81, groundY);

        drawRealisticTree(gc, x + w * 0.08, groundY, 0.98);
        drawRealisticTree(gc, x + w * 0.92, groundY, 0.98);

        gc.setFill(Color.web("#334155"));
        gc.fillRect(x, groundY, w, y + h - groundY);
        gc.setFill(Color.web("#475569"));
        gc.fillRect(x, groundY, w, 5);
        gc.setFill(rgba(254, 240, 138, 0.16));
        gc.fillPolygon(
                new double[]{doorX, doorX + doorW, doorX + doorW + 46, doorX - 46},
                new double[]{groundY + 2, groundY + 2, y + h, y + h},
                4
        );

        drawFloatingZeroPaper(gc, x + w * 0.17, y + h * 0.56 + Math.sin(t * 2.8) * 5, -0.15);
        drawFloatingZeroPaper(gc, x + w * 0.34, y + h * 0.64 + Math.cos(t * 3.1) * 5, 0.12);
        drawFloatingZeroPaper(gc, x + w * 0.65, y + h * 0.62 + Math.sin(t * 2.5 + 1) * 5, -0.10);
        drawFloatingZeroPaper(gc, x + w * 0.82, y + h * 0.54 + Math.cos(t * 2.9 + 2) * 5, 0.16);

        drawDiemFWraith(gc, x + w * 0.24, y + h * 0.32 + Math.sin(t * 3.0) * 6, 1.0, t);
        drawDiemFWraith(gc, x + w * 0.50, y + h * 0.37 + Math.cos(t * 2.7) * 7, 1.12, t + 1.2);
        drawDiemFWraith(gc, x + w * 0.76, y + h * 0.29 + Math.sin(t * 3.3 + 0.8) * 6, 1.0, t + 2.4);
    }

    private static void renderScene04StadiumHust(GraphicsContext gc, double x, double y, double w, double h, double t) {
        double pitchTopY = y + h * 0.54;
        double trackTopY = y + h * 0.73;

        LinearGradient sky = new LinearGradient(0, y, 0, pitchTopY, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#040812")),
                new Stop(0.65, Color.web("#0B1324")),
                new Stop(1.0, Color.web("#162238")));
        gc.setFill(sky);
        gc.fillRect(x, y, w, pitchTopY - y);
        drawSmoothStars(gc, x, y, w, h * 0.40, 34);

        drawStadiumFloodlightTower(gc, x + w * 0.42, pitchTopY, h * 0.43);
        drawStadiumFloodlightTower(gc, x + w * 0.90, pitchTopY, h * 0.43);

        double standX = x + w * 0.02;
        double standW = w * 0.35;
        double standTopY = y + h * 0.22;

        gc.setFill(Color.web("#334155"));
        gc.fillRect(standX + 18, standTopY, 8, pitchTopY - standTopY);
        gc.fillRect(standX + standW - 34, standTopY, 8, pitchTopY - standTopY);
        gc.setFill(Color.web("#E2E8F0"));
        gc.fillPolygon(
                new double[]{standX - 4, standX + standW + 14, standX + standW + 4, standX + 6},
                new double[]{standTopY, standTopY - 6, standTopY + 5, standTopY + 9},
                4
        );
        gc.setFill(Color.web("#991B1B"));
        gc.fillRect(standX + 2, standTopY + 5, standW + 4, 4);

        double tierStartY = standTopY + 26;
        int tiers = 5;
        double tierH = (pitchTopY - tierStartY) / tiers;
        for (int i = 0; i < tiers; i++) {
            double ty = tierStartY + i * tierH;
            double tw = standW - 12 + i * 7;
            gc.setFill((i % 2 == 0) ? Color.web("#475569") : Color.web("#334155"));
            gc.fillRect(standX + 6, ty, tw, tierH);
            gc.setFill((i % 2 == 0) ? Color.web("#DC2626") : Color.web("#CBD5E1"));
            for (double sx = standX + 14; sx < standX + tw - 12; sx += 18) {
                gc.fillRect(sx, ty + 2, 11, 4);
            }
        }
        gc.setStroke(Color.web("#94A3B8"));
        gc.setLineWidth(2.0);
        gc.strokeLine(standX + 4, pitchTopY - 8, standX + standW + 24, pitchTopY - 8);

        drawRealisticTree(gc, x + w * 0.52, pitchTopY, 0.72);
        drawRealisticTree(gc, x + w * 0.67, pitchTopY, 0.80);
        drawRealisticTree(gc, x + w * 0.82, pitchTopY, 0.76);
        drawRealisticTree(gc, x + w * 0.95, pitchTopY, 0.86);

        gc.setStroke(Color.web("#475569"));
        gc.setLineWidth(2.0);
        gc.strokeLine(standX + standW + 24, pitchTopY - 12, x + w, pitchTopY - 12);
        for (double fx = standX + standW + 30; fx < x + w; fx += 18) {
            gc.strokeLine(fx, pitchTopY - 16, fx, pitchTopY);
        }

        double pitchH = trackTopY - pitchTopY;
        int stripes = 8;
        double stripeW = w / stripes;
        for (int i = 0; i < stripes; i++) {
            gc.setFill((i % 2 == 0) ? Color.web("#064E3B") : Color.web("#065F46"));
            gc.fillRect(x + i * stripeW, pitchTopY, stripeW + 1, pitchH);
        }

        gc.setStroke(rgba(241, 245, 249, 0.65));
        gc.setLineWidth(2.0);
        gc.strokeLine(x + 24, pitchTopY + 5, x + w - 24, pitchTopY + 5);
        gc.strokeLine(x + w * 0.50, pitchTopY + 5, x + w * 0.46, trackTopY - 4);
        gc.strokeOval(x + w * 0.48 - 36, pitchTopY + pitchH * 0.25, 72, pitchH * 0.52);

        gc.setFill(Color.web("#CBD5E1"));
        gc.fillRect(x, trackTopY - 4, w, 4);

        LinearGradient trackGrad = new LinearGradient(0, trackTopY, 0, y + h, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#7F1D1D")),
                new Stop(1.0, Color.web("#581515")));
        gc.setFill(trackGrad);
        gc.fillRect(x, trackTopY, w, y + h - trackTopY);

        gc.setStroke(rgba(248, 250, 252, 0.55));
        gc.setLineWidth(1.8);
        double trackH = y + h - trackTopY;
        gc.strokeLine(x, trackTopY + trackH * 0.34, x + w, trackTopY + trackH * 0.34);
        gc.strokeLine(x, trackTopY + trackH * 0.68, x + w, trackTopY + trackH * 0.68);

        WritableImage standingSprite = getMinhStandingSprite();
        double spriteScale = 1.85;
        double sw = standingSprite.getWidth() * spriteScale;
        double sh = standingSprite.getHeight() * spriteScale;
        double heroX = x + w * 0.22;
        double heroY = trackTopY + trackH * 0.54 - sh;

        double torchX = heroX + sw * 0.84;
        double torchY = heroY + sh * 0.63;
        LinearGradient beam = new LinearGradient(torchX, torchY, x + w * 0.68, torchY, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, rgba(254, 249, 195, 0.55)),
                new Stop(0.55, rgba(253, 224, 71, 0.16)),
                new Stop(1.0, Color.TRANSPARENT));
        gc.setFill(beam);
        gc.fillPolygon(
                new double[]{torchX, x + w * 0.68, x + w * 0.68, torchX},
                new double[]{torchY - 5, torchY - 42, torchY + 26, torchY + 5},
                4
        );

        gc.setFill(rgba(5, 8, 17, 0.50));
        gc.fillOval(heroX + 8, heroY + sh - 5, sw - 14, 10);

        boolean prevSmooth = gc.isImageSmoothing();
        gc.setImageSmoothing(false);
        gc.drawImage(standingSprite, Math.round(heroX), Math.round(heroY), Math.round(sw), Math.round(sh));
        gc.setImageSmoothing(prevSmooth);

        gc.setFill(Color.web("#1E293B"));
        gc.fillRoundRect(torchX - 8, torchY - 4, 13, 8, 2, 2);
        gc.setFill(Color.web("#FACC15"));
        gc.fillRect(torchX + 3, torchY - 3, 3, 6);

        drawDiemFWraith(gc, x + w * 0.62, y + h * 0.42 + Math.sin(t * 3.4) * 5, 1.02, t);
        drawDiemFWraith(gc, x + w * 0.79, y + h * 0.31 + Math.cos(t * 3.1) * 6, 1.06, t + 1.0);

        drawFloatingZeroPaper(gc, x + w * 0.52, y + h * 0.55 + Math.sin(t * 2.9) * 5, 0.22);
        drawFloatingZeroPaper(gc, x + w * 0.71, y + h * 0.63 + Math.cos(t * 2.6) * 4, -0.18);
    }

    private static void renderScene05RoadToB1(GraphicsContext gc, double x, double y, double w, double h, double t) {
        double groundY = y + h * 0.78;

        LinearGradient sky = new LinearGradient(0, y, 0, groundY, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#050914")),
                new Stop(0.55, Color.web("#0D1628")),
                new Stop(1.0, Color.web("#1B263B")));
        gc.setFill(sky);
        gc.fillRect(x, y, w, groundY - y);

        drawSmoothStars(gc, x, y, w, h * 0.44, 38);

        gc.setFill(rgba(30, 41, 59, 0.35));
        double cloudShift = (t * 8.0) % (w + 220);
        gc.fillOval(x + cloudShift - 180, y + h * 0.14, 150, 22);
        gc.fillOval(x + ((cloudShift + 380) % (w + 220)) - 180, y + h * 0.10, 180, 26);

        gc.setFill(Color.web("#FEF9C3"));
        gc.fillOval(x + w * 0.10, y + h * 0.10, 22, 22);
        gc.setFill(Color.web("#070D1B"));
        gc.fillOval(x + w * 0.10 + 6, y + h * 0.10 - 3, 20, 20);

        double centerX = x + w * 0.5;
        drawBuildingB1Facade(gc, centerX, y + h * 0.16, w * 0.50, groundY, true);

        drawRealisticTree(gc, x + w * 0.08, groundY, 1.08);
        drawRealisticTree(gc, x + w * 0.19, groundY, 0.82);
        drawRealisticTree(gc, x + w * 0.81, groundY, 0.82);
        drawRealisticTree(gc, x + w * 0.92, groundY, 1.08);

        drawCampusStreetLamp(gc, x + w * 0.25, groundY, h * 0.36);
        drawCampusStreetLamp(gc, x + w * 0.75, groundY, h * 0.36);

        double b1W = w * 0.50;
        double b1X = centerX - b1W * 0.5;
        gc.setFill(Color.web("#065F46"));
        for (double bx = x + 16; bx < b1X - 16; bx += 26) {
            gc.fillOval(bx, groundY - 16, 30, 16);
        }
        for (double bx = b1X + b1W + 10; bx < x + w - 34; bx += 26) {
            gc.fillOval(bx, groundY - 16, 30, 16);
        }

        gc.setFill(Color.web("#1E293B"));
        gc.fillRect(x, groundY, w, y + h - groundY);
        gc.setFill(Color.web("#334155"));
        gc.fillPolygon(
                new double[]{centerX - 75, centerX + 75, centerX + 240, centerX - 240},
                new double[]{groundY, groundY, y + h, y + h},
                4
        );
        gc.setStroke(Color.web("#64748B"));
        gc.setLineWidth(3.0);
        gc.strokeLine(centerX - 75, groundY, centerX - 240, y + h);
        gc.strokeLine(centerX + 75, groundY, centerX + 240, y + h);

        gc.setStroke(Color.web("#FACC15"));
        gc.setLineWidth(2.4);
        gc.strokeLine(centerX, groundY + 6, centerX, groundY + 18);
        gc.strokeLine(centerX, groundY + 26, centerX, groundY + 42);
        gc.strokeLine(centerX, groundY + 52, centerX, y + h);

        WritableImage backSprite = getMinhBackSprite();
        double spriteScale = 1.68;
        double sw = backSprite.getWidth() * spriteScale;
        double sh = backSprite.getHeight() * spriteScale;
        double heroX = centerX - 104;
        double heroY = groundY - sh + 20;

        double beamX = heroX + sw * 0.82;
        double beamY = heroY + sh * 0.56;
        LinearGradient pathBeam = new LinearGradient(beamX, beamY, centerX - 12, groundY - 12, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, rgba(254, 249, 195, 0.58)),
                new Stop(1.0, Color.TRANSPARENT));
        gc.setFill(pathBeam);
        gc.fillPolygon(
                new double[]{beamX, centerX - 38, centerX + 18, beamX},
                new double[]{beamY - 4, groundY - 26, groundY - 4, beamY + 4},
                4
        );

        gc.setFill(rgba(5, 8, 17, 0.52));
        gc.fillOval(heroX + 4, heroY + sh - 5, sw - 8, 9);

        boolean prevSmooth = gc.isImageSmoothing();
        gc.setImageSmoothing(false);
        gc.drawImage(backSprite, Math.round(heroX), Math.round(heroY), Math.round(sw), Math.round(sh));
        gc.setImageSmoothing(prevSmooth);
    }

    // =========================================================================
    // 3 CẢNH KẾT TRUYỆN CHIẾN THẮNG (OUTRO — CHI TIẾT CAO)
    // =========================================================================
    private static void renderOutro01B1BreakerCleared(GraphicsContext gc, double x, double y, double w, double h, double t) {
        double floorY = y + h * 0.78;
        double wallH = floorY - y;

        LinearGradient wallGrad = new LinearGradient(0, y, 0, floorY, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#1E293B")),
                new Stop(0.55, Color.web("#334155")),
                new Stop(1.0, Color.web("#475569")));
        gc.setFill(wallGrad);
        gc.fillRect(x, y, w, wallH);

        double dadoY = floorY - wallH * 0.28;
        gc.setFill(Color.web("#263449"));
        gc.fillRect(x, dadoY, w, floorY - dadoY);
        gc.setFill(Color.web("#64748B"));
        gc.fillRect(x, dadoY, w, 4);
        gc.setFill(Color.web("#0F172A"));
        gc.fillRect(x, floorY - 8, w, 8);

        gc.setFill(Color.web("#0F172A"));
        gc.fillRect(x, y, w, h * 0.055);
        gc.setFill(Color.web("#334155"));
        gc.fillRect(x, y + h * 0.055, w, 5);

        for (int i = 0; i < 3; i++) {
            double lx = x + w * (0.19 + i * 0.31);
            double ly = y + h * 0.085;
            RadialGradient tubeGlow = new RadialGradient(0, 0, lx, ly + 4, 110, false, CycleMethod.NO_CYCLE,
                    new Stop(0.0, rgba(254, 249, 195, 0.36)),
                    new Stop(0.6, rgba(254, 240, 138, 0.10)),
                    new Stop(1.0, Color.TRANSPARENT));
            gc.setFill(tubeGlow);
            gc.fillOval(lx - 110, ly - 24, 220, 110);

            gc.setFill(Color.web("#475569"));
            gc.fillRect(lx - 48, ly - 4, 96, 4);
            gc.setFill(Color.web("#FEFCE8"));
            gc.fillRect(lx - 44, ly, 88, 3);
            gc.fillRect(lx - 44, ly + 5, 88, 3);
        }

        double[] winXs = new double[]{x + w * 0.075, x + w * 0.355};
        double winW = w * 0.21;
        double winH = h * 0.33;
        double winY = y + h * 0.135;
        for (double wx : winXs) {
            LinearGradient dawnGlass = new LinearGradient(0, winY, 0, winY + winH, false, CycleMethod.NO_CYCLE,
                    new Stop(0.0, Color.web("#1D4ED8")),
                    new Stop(0.55, Color.web("#F59E0B")),
                    new Stop(1.0, Color.web("#FEF08A")));
            gc.setFill(dawnGlass);
            gc.fillRect(wx, winY, winW, winH);

            gc.setFill(rgba(30, 41, 59, 0.45));
            gc.fillRect(wx + winW * 0.28, winY + winH * 0.56, winW * 0.44, winH * 0.44);
            gc.setFill(rgba(253, 224, 71, 0.55));
            gc.fillRect(wx + winW * 0.35, winY + winH * 0.65, 10, 7);
            gc.fillRect(wx + winW * 0.54, winY + winH * 0.65, 10, 7);

            gc.setFill(rgba(6, 78, 59, 0.65));
            gc.fillOval(wx + 4, winY + winH * 0.48, 52, 42);
            gc.fillOval(wx + winW - 56, winY + winH * 0.44, 54, 46);

            gc.setStroke(rgba(226, 232, 240, 0.45));
            gc.setLineWidth(1.2);
            for (double barX = wx + 18; barX < wx + winW - 10; barX += 18) {
                gc.strokeLine(barX, winY, barX, winY + winH);
            }
            gc.setStroke(Color.web("#F8FAFC"));
            gc.setLineWidth(3.0);
            gc.strokeRect(wx, winY, winW, winH);
            gc.setLineWidth(2.0);
            gc.strokeLine(wx + winW * 0.5, winY, wx + winW * 0.5, winY + winH);
            gc.strokeLine(wx, winY + winH * 0.52, wx + winW, winY + winH * 0.52);

            gc.setFill(Color.web("#CBD5E1"));
            gc.fillRect(wx - 4, winY + winH, winW + 8, 5);

            gc.setFill(rgba(254, 240, 138, 0.13));
            gc.fillPolygon(
                    new double[]{wx, wx + winW, wx + winW + 30, wx + 30},
                    new double[]{winY + winH + 5, winY + winH + 5, floorY, floorY},
                    4
            );
        }

        double[] pillarXs = new double[]{x + w * 0.02, x + w * 0.308, x + w * 0.59, x + w * 0.945};
        for (double px : pillarXs) {
            gc.setFill(Color.web("#1E293B"));
            gc.fillRect(px, y + h * 0.055, 22, wallH - h * 0.055);
            gc.setFill(Color.web("#334155"));
            gc.fillRect(px + 3, y + h * 0.055, 6, wallH - h * 0.055);
            gc.setFill(Color.web("#64748B"));
            gc.fillRect(px - 2, floorY - 12, 26, 12);
        }

        double dirX = pillarXs[1] - 26;
        double dirY = y + h * 0.16;
        gc.setFill(Color.web("#1D4ED8"));
        gc.fillRoundRect(dirX, dirY, 74, 24, 4, 4);
        gc.setStroke(Color.web("#F8FAFC"));
        gc.setLineWidth(1.5);
        gc.strokeRoundRect(dirX, dirY, 74, 24, 4, 4);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 9.5));
        gc.setFill(Color.WHITE);
        gc.fillText("TẦNG 1 • B1", dirX + 37, dirY + 11);
        gc.setFill(Color.web("#FEF08A"));
        gc.fillText("◄ SẢNH CHÍNH", dirX + 37, dirY + 21);

        double fireX = x + w * 0.075;
        double fireY = dadoY - 4;
        gc.setFill(Color.web("#991B1B"));
        gc.fillRoundRect(fireX, fireY, 36, 48, 3, 3);
        gc.setStroke(Color.web("#FCA5A5"));
        gc.setLineWidth(1.5);
        gc.strokeRect(fireX + 4, fireY + 5, 28, 26);
        gc.setFill(Color.web("#EF4444"));
        gc.fillOval(fireX + 10, fireY + 10, 16, 16);
        gc.setFill(Color.web("#DC2626"));
        gc.fillRect(fireX + 42, fireY + 4, 24, 34);
        gc.setFill(Color.web("#FEF08A"));
        gc.fillRect(fireX + 45, fireY + 8, 18, 4);
        gc.setFill(Color.WHITE);
        gc.fillRect(fireX + 45, fireY + 15, 18, 2);
        gc.fillRect(fireX + 45, fireY + 20, 14, 2);
        gc.fillRect(fireX + 45, fireY + 25, 18, 2);
        gc.setFill(Color.web("#DC2626"));
        gc.fillRoundRect(fireX + 74, floorY - 26, 12, 26, 4, 4);
        gc.setFill(Color.web("#0F172A"));
        gc.fillRect(fireX + 77, floorY - 30, 6, 4);
        gc.strokeLine(fireX + 83, floorY - 28, fireX + 89, floorY - 16);

        double benchX = x + w * 0.175;
        double benchY = floorY - 18;
        gc.setFill(Color.web("#475569"));
        gc.fillRect(benchX + 8, benchY + 6, 4, 12);
        gc.fillRect(benchX + 74, benchY + 6, 4, 12);
        gc.setFill(Color.web("#94A3B8"));
        gc.fillRoundRect(benchX, benchY, 86, 6, 2, 2);
        gc.fillRoundRect(benchX + 2, benchY - 12, 82, 5, 2, 2);

        double noticeX = x + w * 0.355;
        double noticeY = dadoY - 4;
        double noticeW = w * 0.21;
        gc.setFill(Color.web("#78350F"));
        gc.fillRect(noticeX, noticeY, noticeW, 50);
        gc.setFill(Color.web("#1E293B"));
        gc.fillRect(noticeX + 4, noticeY + 4, noticeW - 8, 42);
        gc.setFill(Color.web("#F8FAFC"));
        gc.fillRect(noticeX + 10, noticeY + 8, 34, 32);
        gc.setFill(Color.web("#DC2626"));
        gc.fillRect(noticeX + 10, noticeY + 8, 34, 5);
        gc.setFill(Color.web("#FEF3C7"));
        gc.fillRect(noticeX + 52, noticeY + 10, 38, 28);
        gc.setFill(Color.web("#E0F2FE"));
        gc.fillRect(noticeX + 98, noticeY + 8, 40, 32);
        gc.setFill(Color.web("#0284C7"));
        gc.fillRect(noticeX + 98, noticeY + 8, 40, 5);

        double doorX = x + w * 0.845;
        double doorW = w * 0.088;
        double doorY = y + h * 0.24;
        double doorH = floorY - doorY;
        gc.setFill(Color.web("#78350F"));
        gc.fillRect(doorX - 4, doorY - 4, doorW + 8, doorH + 4);
        gc.setFill(Color.web("#92400E"));
        gc.fillRect(doorX, doorY, doorW, doorH);
        gc.setFill(Color.web("#FEF08A"));
        gc.fillRect(doorX + 7, doorY + 12, doorW * 0.34, doorH * 0.34);
        gc.fillRect(doorX + doorW * 0.56, doorY + 12, doorW * 0.34, doorH * 0.34);
        gc.setStroke(Color.web("#451A03"));
        gc.setLineWidth(2.0);
        gc.strokeLine(doorX + doorW * 0.5, doorY, doorX + doorW * 0.5, floorY);
        gc.setFill(Color.web("#FACC15"));
        gc.fillRect(doorX + doorW * 0.42, doorY + doorH * 0.54, 3, 8);
        gc.fillRect(doorX + doorW * 0.54, doorY + doorH * 0.54, 3, 8);

        gc.setFill(Color.web("#991B1B"));
        gc.fillRoundRect(doorX + doorW * 0.5 - 24, doorY - 20, 48, 13, 3, 3);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 9.5));
        gc.setFill(Color.web("#FEF08A"));
        gc.fillText("B1-102", doorX + doorW * 0.5, doorY - 10);

        double potX = doorX - 26;
        gc.setFill(Color.web("#B45309"));
        gc.fillPolygon(new double[]{potX, potX + 20, potX + 17, potX + 3},
                new double[]{floorY - 18, floorY - 18, floorY, floorY}, 4);
        gc.setFill(Color.web("#15803D"));
        gc.fillOval(potX - 4, floorY - 38, 16, 22);
        gc.fillOval(potX + 8, floorY - 36, 16, 20);
        gc.fillOval(potX + 2, floorY - 44, 16, 20);

        gc.setFill(Color.web("#CBD5E1"));
        gc.fillRect(x, floorY, w, y + h - floorY);
        gc.setStroke(Color.web("#94A3B8"));
        gc.setLineWidth(1.5);
        gc.strokeLine(x, floorY + (y + h - floorY) * 0.48, x + w, floorY + (y + h - floorY) * 0.48);
        for (double gx = x + 28; gx < x + w; gx += 62) {
            gc.strokeLine(gx, floorY, gx - 16, y + h);
        }

        double panelW = 148;
        double panelH = 158;
        double panelX = x + w * 0.642;
        double panelY = floorY - panelH - 20;

        gc.setFill(rgba(74, 222, 128, 0.14));
        gc.fillOval(panelX - 16, floorY + 2, panelW + 32, 24);

        gc.setFill(Color.web("#475569"));
        gc.fillRect(panelX + 28, y + h * 0.055, 6, panelY - (y + h * 0.055));
        gc.fillRect(panelX + panelW - 34, y + h * 0.055, 6, panelY - (y + h * 0.055));
        gc.fillRect(panelX + panelW, panelY + 34, 22, 5);
        gc.setFill(Color.web("#1E293B"));
        gc.fillRect(panelX + panelW + 20, panelY + 24, 22, 26);
        gc.setFill(Color.web("#22C55E"));
        gc.fillOval(panelX + panelW + 28, panelY + 33, 6, 6);

        gc.setFill(Color.web("#0F172A"));
        gc.fillRoundRect(panelX, panelY, panelW, panelH, 8, 8);
        gc.setStroke(Color.web("#22C55E"));
        gc.setLineWidth(2.6);
        gc.strokeRoundRect(panelX, panelY, panelW, panelH, 8, 8);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12.5));
        gc.setFill(Color.web("#4ADE80"));
        gc.fillText("B1 • CẦU DAO: MỞ", panelX + panelW * 0.5, panelY + 24);

        for (int b = 0; b < 3; b++) {
            double bx = panelX + 28 + b * 38;
            double by = panelY + 38;
            gc.setFill(Color.web("#1E293B"));
            gc.fillRect(bx, by, 16, 52);
            gc.setFill(Color.web("#22C55E"));
            gc.fillRect(bx + 2, by + 6, 12, 16);
            gc.fillOval(bx + 5, by + 58, 6, 6);
        }

        gc.setFill(Color.web("#1E293B"));
        gc.fillRoundRect(panelX + 14, panelY + 114, panelW - 28, 28, 4, 4);
        gc.setFill(Color.web("#4ADE80"));
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        gc.fillText("220V • ỔN ĐỊNH", panelX + panelW * 0.5, panelY + 133);

        double pulse = 0.75 + 0.25 * Math.sin(t * 4.5);
        RadialGradient sealBreakGlow = new RadialGradient(
                0, 0, panelX + panelW * 0.5, panelY + panelH * 0.5, 195, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, rgba(74, 222, 128, 0.34 * pulse)),
                new Stop(0.55, rgba(250, 204, 21, 0.14 * pulse)),
                new Stop(1.0, Color.TRANSPARENT)
        );
        gc.setFill(sealBreakGlow);
        gc.fillOval(panelX - 125, panelY - 105, panelW + 250, panelH + 210);

        WritableImage standingSprite = getMinhStandingSprite();
        double scale = 1.92;
        double sw = standingSprite.getWidth() * scale;
        double sh = standingSprite.getHeight() * scale;
        double heroX = panelX - sw - 16;
        double heroY = floorY - sh + 2;

        WritableImage advisorSprite = getAdvisorLeftSprite();
        double advW = advisorSprite.getWidth() * scale;
        double advH = advisorSprite.getHeight() * scale;
        double advX = panelX + panelW + 14;
        double advY = floorY - advH + 2;

        gc.setFill(rgba(15, 23, 42, 0.35));
        gc.fillOval(heroX + 6, floorY - 4, sw - 12, 10);
        gc.fillOval(advX + 6, floorY - 4, advW - 12, 10);

        boolean prevSmooth = gc.isImageSmoothing();
        gc.setImageSmoothing(false);
        gc.drawImage(standingSprite, Math.round(heroX), Math.round(heroY), Math.round(sw), Math.round(sh));
        gc.drawImage(advisorSprite, Math.round(advX), Math.round(advY), Math.round(advW), Math.round(advH));
        gc.setImageSmoothing(prevSmooth);

        for (int i = 0; i < 20; i++) {
            double p = frac01(t * 0.55 + i * 0.13);
            double sx = x + w * 0.10 + ((i * 61) % Math.max(1, (int) (w * 0.80)));
            double sy = floorY - 12 - p * (h * 0.62);
            gc.setFill(rgba(254, 240, 138, (1.0 - p) * 0.85));
            gc.fillOval(sx, sy, 3.5, 3.5);
        }
    }

    private static void renderOutro02DawnAtParabolGate(GraphicsContext gc, double x, double y, double w, double h, double t) {
        double groundY = y + h * 0.75;

        // 1. Bầu trời bình minh rực rỡ trên khuôn viên Bách Khoa
        LinearGradient dawnSky = new LinearGradient(0, y, 0, groundY, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#1E3A8A")),
                new Stop(0.45, Color.web("#3B82F6")),
                new Stop(0.78, Color.web("#F59E0B")),
                new Stop(1.0, Color.web("#FEF08A")));
        gc.setFill(dawnSky);
        gc.fillRect(x, y, w, groundY - y);

        double sunX = x + w * 0.79;
        double sunY = groundY - h * 0.44 - Math.sin(t * 1.5) * 2.5;
        RadialGradient sunAura = new RadialGradient(0, 0, sunX, sunY, 185, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, rgba(254, 249, 195, 0.95)),
                new Stop(0.32, rgba(253, 224, 71, 0.45)),
                new Stop(1.0, Color.TRANSPARENT));
        gc.setFill(sunAura);
        gc.fillOval(sunX - 185, sunY - 185, 370, 370);

        // Tia nắng sớm chiếu chéo qua Cổng Parabol
        gc.setFill(rgba(254, 249, 195, 0.13));
        gc.fillPolygon(new double[]{sunX, x + w * 0.16, x + w * 0.34}, new double[]{sunY, groundY, groundY}, 3);
        gc.fillPolygon(new double[]{sunX, x + w * 0.42, x + w * 0.58}, new double[]{sunY, groundY, groundY}, 3);

        gc.setFill(Color.web("#FEF9C3"));
        gc.fillOval(sunX - 24, sunY - 24, 48, 48);

        double cloudOffset = (t * 6.0) % (w + 260);
        gc.setFill(rgba(254, 243, 199, 0.42));
        gc.fillRoundRect(x + cloudOffset - 220, y + h * 0.11, 136, 16, 8, 8);
        gc.fillRoundRect(x + ((cloudOffset + 340) % (w + 260)) - 220, y + h * 0.17, 170, 18, 9, 9);
        gc.fillRoundRect(x + ((cloudOffset + 680) % (w + 260)) - 220, y + h * 0.09, 124, 14, 7, 7);

        for (int b = 0; b < 6; b++) {
            double bx = x + w * 0.14 + b * 24 + Math.sin(t * 1.2 + b) * 6;
            double by = y + h * 0.14 + (b % 2) * 11 + Math.cos(t * 3.5 + b) * 2.5;
            gc.setStroke(Color.web("#1E3A8A"));
            gc.setLineWidth(1.6);
            gc.strokePolyline(
                    new double[]{bx - 6, bx, bx + 6},
                    new double[]{by - 3, by + 1, by - 3},
                    3
            );
        }

        // 2. Đường chân trời giảng đường phía xa & Thư viện Tạ Quang Bửu ngay gần Cổng Parabol bên phải
        gc.setFill(rgba(30, 58, 138, 0.32));
        gc.fillRect(x + w * 0.02, groundY - h * 0.25, w * 0.15, h * 0.25);

        drawTaQuangBuuLibraryDayFacade(gc, x + w * 0.79, y + h * 0.18, w * 0.33, groundY);

        // 3. Cột cờ khuôn viên với lá cờ đỏ sao vàng bay nhẹ trong gió sớm
        double flagPoleX = x + w * 0.575;
        double flagTopY = y + h * 0.23;
        gc.setFill(Color.web("#CBD5E1"));
        gc.fillRect(flagPoleX - 6, groundY - 8, 12, 8);
        gc.setStroke(Color.web("#F8FAFC"));
        gc.setLineWidth(2.4);
        gc.strokeLine(flagPoleX, groundY - 8, flagPoleX, flagTopY);
        gc.setFill(Color.web("#FACC15"));
        gc.fillOval(flagPoleX - 3, flagTopY - 4, 6, 6);

        double wave = Math.sin(t * 4.5) * 2.5;
        gc.setFill(Color.web("#DC2626"));
        gc.fillPolygon(
                new double[]{flagPoleX, flagPoleX + 28, flagPoleX + 28, flagPoleX},
                new double[]{flagTopY + 2, flagTopY + 4 + wave, flagTopY + 20 + wave, flagTopY + 18},
                4
        );
        gc.setFill(Color.web("#FACC15"));
        gc.fillOval(flagPoleX + 11, flagTopY + 8 + wave * 0.5, 6, 6);

        // 4. Nhà bảo vệ cổng trường, barie đỏ-trắng mở thẳng & bia đá Bách Khoa
        double guardX = x + w * 0.625;
        double guardW = w * 0.095;
        double guardH = h * 0.19;
        double guardY = groundY - guardH;
        gc.setFill(Color.web("#F1F5F9"));
        gc.fillRect(guardX, guardY, guardW, guardH);
        gc.setFill(Color.web("#991B1B"));
        gc.fillPolygon(
                new double[]{guardX - 6, guardX + guardW + 6, guardX + guardW + 2, guardX - 2},
                new double[]{guardY, guardY, guardY - 9, guardY - 9},
                4
        );
        gc.setFill(Color.web("#BAE6FD"));
        gc.fillRect(guardX + 11, guardY + 10, guardW - 22, 18);

        // Trụ barie mở thông thoáng
        gc.setFill(Color.web("#F59E0B"));
        gc.fillRect(guardX - 10, groundY - 22, 8, 22);
        gc.setStroke(Color.web("#DC2626"));
        gc.setLineWidth(3.5);
        gc.strokeLine(guardX - 6, groundY - 20, guardX - 14, groundY - 68);
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(3.5);
        gc.strokeLine(guardX - 9, groundY - 36, guardX - 11, groundY - 48);

        // Bia đá ĐHBK Hà Nội cạnh chân cổng
        double signX = x + w * 0.495;
        double signW = 72.0;
        double signY = groundY - 46;
        gc.setFill(Color.web("#E2E8F0"));
        gc.fillRect(signX, signY, signW, 46);
        gc.setStroke(Color.web("#94A3B8"));
        gc.setLineWidth(1.5);
        gc.strokeRect(signX, signY, signW, 46);
        gc.setFill(Color.web("#991B1B"));
        gc.fillRect(signX + 4, signY + 5, signW - 8, 18);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 10));
        gc.setFill(Color.web("#FEF08A"));
        gc.fillText("HUST", signX + signW * 0.5, signY + 18);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 8.0));
        gc.setFill(Color.web("#1E293B"));
        gc.fillText("ĐHBK HÀ NỘI", signX + signW * 0.5, signY + 35);

        // 5. Hàng cây cổ thụ, cột đèn khuôn viên, ghế đá & thùng rác xanh
        drawRealisticTree(gc, x + w * 0.055, groundY, 1.04);
        drawRealisticTree(gc, x + w * 0.185, groundY, 0.84);
        drawRealisticTree(gc, x + w * 0.955, groundY, 1.06);

        drawCampusStreetLamp(gc, x + w * 0.13, groundY, h * 0.40);
        drawCampusStreetLamp(gc, x + w * 0.90, groundY, h * 0.40);
        drawStoneBench(gc, x + w * 0.075, groundY);

        double binX = x + w * 0.87;
        gc.setFill(Color.web("#16A34A"));
        gc.fillRoundRect(binX, groundY - 22, 14, 22, 3, 3);
        gc.setFill(Color.web("#15803D"));
        gc.fillRect(binX - 1, groundY - 25, 16, 4);

        // 6. Cổng Parabol trắng sáng & hàng rào sắt khuôn viên
        double archCx = x + w * 0.335;
        double archTopY = y + h * 0.14;
        double halfSpan = w * 0.16;
        double leftFootX = archCx - halfSpan - 20;
        double rightFootX = archCx + halfSpan - 20;

        gc.setStroke(Color.web("#334155"));
        gc.setLineWidth(2.6);
        gc.strokeLine(x + 10, groundY - 52, leftFootX - 6, groundY - 52);
        gc.strokeLine(x + 10, groundY - 20, leftFootX - 6, groundY - 20);
        for (double fx = x + 16; fx < leftFootX - 8; fx += 14) {
            gc.strokeLine(fx, groundY - 60, fx, groundY);
        }
        gc.setFill(Color.web("#15803D"));
        for (double hx = x + 14; hx < leftFootX - 24; hx += 24) {
            gc.fillOval(hx, groundY - 16, 28, 16);
        }

        gc.setLineCap(StrokeLineCap.BUTT);
        gc.setStroke(Color.web("#94A3B8"));
        gc.setLineWidth(15.0);
        strokeParabolCurve(gc, archCx - 6, archTopY, groundY, halfSpan);

        gc.setStroke(Color.web("#FFFFFF"));
        gc.setLineWidth(12.0);
        strokeParabolCurve(gc, archCx + 3, archTopY, groundY, halfSpan);

        gc.setFill(Color.web("#E2E8F0"));
        gc.fillRoundRect(leftFootX, groundY - 22, 40, 22, 4, 4);
        gc.fillRoundRect(rightFootX, groundY - 22, 40, 22, 4, 4);
        gc.setFill(Color.web("#B91C1C"));
        gc.fillRect(leftFootX + 12, groundY - 16, 16, 10);
        gc.fillRect(rightFootX + 12, groundY - 16, 16, 10);

        // 7. Vỉa hè lát gạch khuôn viên + Bó vỉa + Mặt đường Giải Phóng kẻ vạch phân làn thực tế
        double sidewalkH = 22.0;
        double roadTopY = groundY + sidewalkH;
        gc.setFill(Color.web("#94A3B8"));
        gc.fillRect(x, groundY, w, sidewalkH);

        gc.setFill(Color.web("#B91C1C"));
        gc.fillPolygon(
                new double[]{leftFootX + 16, rightFootX + 24, rightFootX + 34, leftFootX + 6},
                new double[]{groundY, groundY, groundY + sidewalkH - 4, groundY + sidewalkH - 4},
                4
        );
        gc.setStroke(rgba(254, 240, 138, 0.35));
        gc.setLineWidth(1.2);
        gc.strokeLine(leftFootX + 11, groundY + sidewalkH * 0.5, rightFootX + 29, groundY + sidewalkH * 0.5);

        gc.setStroke(Color.web("#64748B"));
        gc.setLineWidth(1.0);
        for (double sx = x + 20; sx < x + w; sx += 28) {
            gc.strokeLine(sx, groundY, sx - 6, groundY + sidewalkH - 4);
        }

        gc.setFill(Color.web("#CBD5E1"));
        gc.fillRect(x, groundY + sidewalkH - 4, w, 4);
        gc.setFill(Color.web("#334155"));
        for (double gx = x + 48; gx < x + w; gx += 165) {
            gc.fillRect(gx, groundY + sidewalkH - 3, 18, 3);
        }

        double roadH = y + h - roadTopY;
        LinearGradient roadGrad = new LinearGradient(0, roadTopY, 0, y + h, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#1E293B")),
                new Stop(1.0, Color.web("#0F172A")));
        gc.setFill(roadGrad);
        gc.fillRect(x, roadTopY, w, roadH);

        gc.setStroke(rgba(226, 232, 240, 0.45));
        gc.setLineWidth(1.8);
        gc.strokeLine(x, roadTopY + 5, x + w, roadTopY + 5);

        double midLaneY = roadTopY + roadH * 0.52;
        gc.setStroke(Color.web("#FACC15"));
        gc.setLineWidth(2.6);
        for (double lx = x + 18; lx < x + w; lx += 68) {
            gc.strokeLine(lx, midLaneY, lx + 36, midLaneY);
        }

        // 8. Minh đứng dưới Cổng Parabol trong nắng sớm
        WritableImage minhSprite = getMinhStandingSprite();
        double scale = 1.84;
        double sw = minhSprite.getWidth() * scale;
        double sh = minhSprite.getHeight() * scale;
        double heroX = archCx - sw * 0.5;
        double heroY = groundY + 4 - sh;

        gc.setFill(rgba(15, 23, 42, 0.30));
        gc.fillOval(heroX + 6, groundY + 1, sw - 12, 8);

        boolean prevSmooth = gc.isImageSmoothing();
        gc.setImageSmoothing(false);
        gc.drawImage(minhSprite, Math.round(heroX), Math.round(heroY), Math.round(sw), Math.round(sh));
        gc.setImageSmoothing(prevSmooth);
    }

    private static void drawTaQuangBuuLibraryDayFacade(GraphicsContext gc, double centerX, double libTopY, double libW, double groundY) {
        double libX = centerX - libW * 0.5;
        double libH = groundY - libTopY;
        double wingW = Math.max(24.0, libW * 0.13);

        // Khối thân chính & hai tháp cánh đặc trưng của Thư viện Tạ Quang Bửu
        gc.setFill(Color.web("#F8FAFC"));
        gc.fillRect(libX + wingW - 4, libTopY + 6, libW - (wingW - 4) * 2, libH - 6);

        gc.setFill(Color.web("#E2E8F0"));
        gc.fillRect(libX, libTopY, wingW, libH);
        gc.fillRect(libX + libW - wingW, libTopY, wingW, libH);

        // Mái hiên đua & gờ chỉ trắng trên đỉnh
        gc.setFill(Color.web("#FFFFFF"));
        gc.fillRect(libX - 5, libTopY - 5, libW + 10, 6);
        gc.setFill(Color.web("#CBD5E1"));
        gc.fillRect(libX - 3, libTopY + 1, libW + 6, 3);

        // Các đường gân dọc trên hai tháp cánh
        gc.setFill(Color.web("#94A3B8"));
        gc.fillRect(libX + wingW * 0.35, libTopY + 8, 2.5, libH - 12);
        gc.fillRect(libX + wingW * 0.65, libTopY + 8, 2.5, libH - 12);
        gc.fillRect(libX + libW - wingW * 0.35 - 2.5, libTopY + 8, 2.5, libH - 12);
        gc.fillRect(libX + libW - wingW * 0.65 - 2.5, libTopY + 8, 2.5, libH - 12);

        // Biển tên đỏ THƯ VIỆN TẠ QUANG BỬU trên nóc tòa nhà
        double signW = Math.min(libW - 16, 152.0);
        gc.setFill(Color.web("#991B1B"));
        gc.fillRoundRect(centerX - signW * 0.5, libTopY - 21, signW, 15, 3, 3);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 9.5));
        gc.setFill(Color.web("#FEF08A"));
        gc.fillText("THƯ VIỆN TẠ QUANG BỬU", centerX, libTopY - 10);

        // Các hàng cửa sổ kính phản chiếu ánh nắng bình minh
        double innerX = libX + wingW + 8;
        double innerW = libW - (wingW + 8) * 2;
        int cols = 6;
        double colStep = innerW / cols;
        double winW = Math.max(12.0, colStep - 7.0);
        for (int r = 0; r < 2; r++) {
            double wy = libTopY + 12 + r * 20;
            for (int c = 0; c < cols; c++) {
                double wx = innerX + c * colStep + 3;
                boolean warmSun = ((r + c) % 2 == 0);
                gc.setFill(Color.web("#94A3B8"));
                gc.fillRect(wx - 1, wy - 1, winW + 2, 13);
                gc.setFill(warmSun ? Color.web("#FDE68A") : Color.web("#BAE6FD"));
                gc.fillRect(wx, wy, winW, 11);
            }
        }

        // Hệ lam chắn nắng ngang đặc trưng ở tầng giữa
        double louverY = libTopY + libH * 0.44;
        double louverH = Math.max(24.0, libH * 0.21);
        gc.setFill(Color.web("#E2E8F0"));
        gc.fillRect(libX + wingW, louverY, libW - wingW * 2, louverH);
        gc.setFill(Color.web("#94A3B8"));
        for (double ly = louverY + 3; ly < louverY + louverH - 2; ly += 5.5) {
            gc.fillRect(libX + wingW, ly, libW - wingW * 2, 2.0);
        }

        // Tháp đồng hồ tròn biểu tượng ngay chính giữa hệ lam (chỉ giờ 06:15)
        double clkCy = louverY + louverH * 0.52;
        double clkR = 16.0;
        gc.setFill(Color.web("#1E293B"));
        gc.fillOval(centerX - clkR - 3, clkCy - clkR - 3, (clkR + 3) * 2, (clkR + 3) * 2);
        gc.setFill(Color.web("#FFFFFF"));
        gc.fillOval(centerX - clkR, clkCy - clkR, clkR * 2, clkR * 2);
        gc.setStroke(Color.web("#0F172A"));
        gc.setLineWidth(2.0);
        gc.strokeLine(centerX, clkCy, centerX - 1, clkCy + 9); // Kim giờ ~6h
        gc.strokeLine(centerX, clkCy, centerX + 10, clkCy);    // Kim phút ~15p

        // Sảnh kính lối vào & bậc tam cấp tầng trệt
        double doorW = innerW * 0.44;
        double doorX = centerX - doorW * 0.5;
        double doorH = Math.max(26.0, groundY - (louverY + louverH + 8));
        double doorY = groundY - doorH;
        gc.setFill(Color.web("#CBD5E1"));
        gc.fillRect(doorX - 5, doorY - 5, doorW + 10, doorH + 5);
        gc.setFill(Color.web("#FEF08A"));
        gc.fillRect(doorX, doorY, doorW, doorH);
        gc.setStroke(Color.web("#64748B"));
        gc.setLineWidth(1.6);
        gc.strokeLine(centerX, doorY, centerX, groundY);
        gc.setFill(Color.web("#CBD5E1"));
        gc.fillRect(doorX - 10, groundY - 4, doorW + 20, 4);
    }

    private static void renderOutro03ExamRoomMorning(GraphicsContext gc, double x, double y, double w, double h, double t) {
        double floorY = y + h * 0.77;
        double wallH = floorY - y;

        LinearGradient wallGrad = new LinearGradient(0, y, 0, floorY, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#F8FAFC")),
                new Stop(1.0, Color.web("#E2E8F0")));
        gc.setFill(wallGrad);
        gc.fillRect(x, y, w, wallH);

        double dadoY = floorY - wallH * 0.24;
        gc.setFill(Color.web("#CBD5E1"));
        gc.fillRect(x, dadoY, w, floorY - dadoY);
        gc.setFill(Color.web("#94A3B8"));
        gc.fillRect(x, dadoY, w, 3);

        gc.setFill(Color.web("#334155"));
        gc.fillRect(x, y, w, h * 0.045);

        gc.setFill(Color.web("#1E293B"));
        gc.fillPolygon(new double[]{x + 14, x + 32, x + 32, x + 14},
                new double[]{y + h * 0.08, y + h * 0.06, y + h * 0.15, y + h * 0.13}, 4);

        double[] fanXs = new double[]{x + w * 0.34, x + w * 0.74};
        for (double fx : fanXs) {
            double fy = y + h * 0.11;
            gc.setFill(Color.web("#475569"));
            gc.fillRect(fx - 2, y + h * 0.045, 4, fy - (y + h * 0.045));
            double bladeSpan = 34.0 * Math.abs(Math.cos(t * 5.0));
            gc.setFill(Color.web("#64748B"));
            gc.fillRect(fx - bladeSpan, fy - 2, bladeSpan * 2, 4);
            gc.setFill(Color.web("#1E293B"));
            gc.fillOval(fx - 7, fy - 4, 14, 8);
        }

        double boardX = x + w * 0.15;
        double boardY = y + h * 0.14;
        double boardW = w * 0.36;
        double boardH = h * 0.34;
        gc.setFill(Color.web("#78350F"));
        gc.fillRect(boardX - 6, boardY - 6, boardW + 12, boardH + 12);
        gc.setFill(Color.web("#065F46"));
        gc.fillRect(boardX, boardY, boardW, boardH);

        gc.setFill(Color.web("#92400E"));
        gc.fillRect(boardX - 8, boardY + boardH + 4, boardW + 16, 6);
        gc.setFill(Color.WHITE);
        gc.fillRect(boardX + 18, boardY + boardH + 1, 14, 3);
        gc.setFill(Color.web("#FACC15"));
        gc.fillRect(boardX + 36, boardY + boardH + 1, 12, 3);
        gc.setFill(Color.web("#1E293B"));
        gc.fillRect(boardX + 58, boardY + boardH - 2, 22, 6);

        gc.setFill(Color.web("#991B1B"));
        gc.fillRoundRect(boardX + boardW * 0.5 - 64, boardY - 26, 128, 16, 4, 4);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 10.5));
        gc.setFill(Color.web("#FEF08A"));
        gc.fillText("PHÒNG THI B1-204", boardX + boardW * 0.5, boardY - 14);

        gc.setTextAlign(TextAlignment.LEFT);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12.5));
        gc.setFill(Color.web("#F8FAFC"));
        gc.fillText("KỲ THI CUỐI KỲ • ĐHBK HÀ NỘI", boardX + 14, boardY + 25);
        gc.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 11.5));
        gc.setFill(Color.web("#FEF08A"));
        gc.fillText("Môn: Cấu trúc dữ liệu & GT", boardX + 14, boardY + 47);
        gc.fillText("Mã HP: IT3010 • Thời gian: 90'", boardX + 14, boardY + 67);
        gc.fillText("Giờ phát đề: 07:00", boardX + 14, boardY + 87);

        double treeCx = boardX + boardW - 54;
        double treeTopY = boardY + 34;
        gc.setStroke(rgba(248, 250, 252, 0.72));
        gc.setLineWidth(1.4);
        gc.strokeLine(treeCx, treeTopY, treeCx - 22, treeTopY + 28);
        gc.strokeLine(treeCx, treeTopY, treeCx + 22, treeTopY + 28);
        gc.strokeLine(treeCx - 22, treeTopY + 28, treeCx - 34, treeTopY + 54);
        gc.strokeLine(treeCx - 22, treeTopY + 28, treeCx - 10, treeTopY + 54);
        gc.strokeOval(treeCx - 7, treeTopY - 7, 14, 14);
        gc.strokeOval(treeCx - 29, treeTopY + 21, 14, 14);
        gc.strokeOval(treeCx + 15, treeTopY + 21, 14, 14);

        double clkX = x + w * 0.54;
        double clkY = y + h * 0.14;
        gc.setFill(Color.web("#0F172A"));
        gc.fillRoundRect(clkX, clkY, 92, 34, 6, 6);
        gc.setStroke(Color.web("#16A34A"));
        gc.setLineWidth(2.0);
        gc.strokeRoundRect(clkX, clkY, 92, 34, 6, 6);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 19));
        gc.setFill(Color.web("#4ADE80"));
        gc.fillText("06:55", clkX + 46, clkY + 24);

        double ruleY = clkY + 44;
        gc.setFill(Color.web("#F8FAFC"));
        gc.fillRect(clkX + 6, ruleY, 80, 66);
        gc.setStroke(Color.web("#64748B"));
        gc.setLineWidth(1.5);
        gc.strokeRect(clkX + 6, ruleY, 80, 66);
        gc.setFill(Color.web("#DC2626"));
        gc.fillRect(clkX + 12, ruleY + 7, 68, 8);
        gc.setFill(Color.web("#94A3B8"));
        for (int l = 0; l < 5; l++) {
            gc.fillRect(clkX + 12, ruleY + 21 + l * 8, (l % 2 == 0) ? 66 : 52, 3);
        }

        double[] winXs = new double[]{x + w * 0.66, x + w * 0.83};
        double winW = w * 0.14;
        double winH = h * 0.35;
        double winY = y + h * 0.14;
        for (double wx : winXs) {
            LinearGradient sunWin = new LinearGradient(0, winY, 0, winY + winH, false, CycleMethod.NO_CYCLE,
                    new Stop(0.0, Color.web("#7DD3FC")),
                    new Stop(0.65, Color.web("#E0F2FE")),
                    new Stop(1.0, Color.web("#FEF9C3")));
            gc.setFill(sunWin);
            gc.fillRect(wx, winY, winW, winH);

            gc.setFill(rgba(22, 163, 74, 0.38));
            gc.fillOval(wx + 6, winY + winH * 0.56, 46, 36);
            gc.fillOval(wx + winW - 48, winY + winH * 0.50, 46, 40);

            gc.setStroke(Color.web("#94A3B8"));
            gc.setLineWidth(3.0);
            gc.strokeRect(wx, winY, winW, winH);
            gc.setLineWidth(2.0);
            gc.strokeLine(wx + winW * 0.5, winY, wx + winW * 0.5, winY + winH);
            gc.strokeLine(wx, winY + winH * 0.5, wx + winW, winY + winH * 0.5);
            gc.setFill(Color.web("#CBD5E1"));
            gc.fillRect(wx - 3, winY + winH, winW + 6, 4);
        }

        gc.setFill(Color.web("#CBD5E1"));
        gc.fillRect(x, floorY, w, y + h - floorY);
        gc.setStroke(Color.web("#94A3B8"));
        gc.setLineWidth(1.2);
        for (double gx = x + 36; gx < x + w; gx += 68) {
            gc.strokeLine(gx, floorY, gx - 16, y + h);
        }

        double sunPulse = 0.22 + 0.05 * Math.sin(t * 2.5);
        gc.setFill(rgba(254, 240, 138, sunPulse));
        gc.fillPolygon(
                new double[]{winXs[0], winXs[1] + winW, x + w * 0.88, x + w * 0.34},
                new double[]{winY, winY, floorY + 14, floorY + 14},
                4
        );
        for (int d = 0; d < 14; d++) {
            double dx = x + w * 0.45 + ((d * 43) % Math.max(1, (int) (w * 0.45))) + Math.sin(t * 1.8 + d) * 6;
            double dy = y + h * 0.25 + ((d * 29) % Math.max(1, (int) (h * 0.46))) + Math.cos(t * 2.1 + d) * 4;
            gc.setFill(rgba(254, 249, 195, 0.75));
            gc.fillOval(dx, dy, 2.5, 2.5);
        }

        double podiumW = w * 0.22;
        gc.setFill(Color.web("#94A3B8"));
        gc.fillRect(x, floorY - 8, podiumW, 8);

        double proctorDeskX = x + w * 0.08;
        double proctorDeskY = floorY - 8 - h * 0.14;
        gc.setFill(Color.web("#78350F"));
        gc.fillRect(proctorDeskX + 8, proctorDeskY + 6, 86, floorY - 8 - (proctorDeskY + 6));
        gc.setFill(Color.web("#92400E"));
        gc.fillRoundRect(proctorDeskX, proctorDeskY, 102, 8, 3, 3);
        gc.setFill(Color.web("#FEF08A"));
        gc.fillRect(proctorDeskX + 16, proctorDeskY - 7, 38, 7);
        gc.setFill(Color.web("#DC2626"));
        gc.fillRect(proctorDeskX + 30, proctorDeskY - 7, 8, 7);
        gc.setFill(Color.WHITE);
        gc.fillRect(proctorDeskX + 62, proctorDeskY - 4, 28, 4);

        WritableImage proctor = getAdvisorRightSprite();
        double pScale = 1.82;
        boolean prevSmooth = gc.isImageSmoothing();
        gc.setImageSmoothing(false);
        gc.drawImage(proctor, Math.round(x + w * 0.02), Math.round(floorY - 8 - proctor.getHeight() * pScale + 2),
                Math.round(proctor.getWidth() * pScale), Math.round(proctor.getHeight() * pScale));
        gc.setImageSmoothing(prevSmooth);

        double bgDeskX = x + w * 0.68;
        double bgDeskY = floorY - h * 0.13;
        gc.setFill(Color.web("#78350F"));
        gc.fillRect(bgDeskX + 12, bgDeskY + 6, 7, floorY - bgDeskY - 6);
        gc.fillRect(bgDeskX + 148, bgDeskY + 6, 7, floorY - bgDeskY - 6);
        gc.setFill(Color.web("#92400E"));
        gc.fillRoundRect(bgDeskX, bgDeskY, 168, 7, 3, 3);
        gc.setFill(Color.web("#451A03"));
        gc.fillRect(bgDeskX + 20, bgDeskY + 14, 136, 5);
        gc.fillRect(bgDeskX + 26, bgDeskY + 19, 5, floorY - (bgDeskY + 19));
        gc.fillRect(bgDeskX + 144, bgDeskY + 19, 5, floorY - (bgDeskY + 19));

        double coolerX = x + w * 0.92;
        gc.setFill(Color.web("#E2E8F0"));
        gc.fillRect(coolerX, floorY - 38, 22, 38);
        gc.setFill(Color.web("#38BDF8"));
        gc.fillRoundRect(coolerX + 3, floorY - 58, 16, 20, 4, 4);

        double tableX = x + w * 0.34;
        double tableW = w * 0.26;
        double tableY = floorY - h * 0.16;

        gc.setFill(rgba(15, 23, 42, 0.22));
        gc.fillOval(tableX - 10, floorY - 4, tableW + 34, 10);

        gc.setFill(Color.web("#78350F"));
        gc.fillRect(tableX + 16, tableY + 8, 9, floorY - tableY - 6);
        gc.fillRect(tableX + tableW - 25, tableY + 8, 9, floorY - tableY - 6);
        gc.setFill(Color.web("#92400E"));
        gc.fillRect(tableX + 20, tableY + 20, tableW - 40, 5);
        gc.setFill(Color.web("#B45309"));
        gc.fillRoundRect(tableX, tableY, tableW, 9, 4, 4);
        gc.setFill(Color.web("#D97706"));
        gc.fillRect(tableX + 2, tableY + 1, tableW - 4, 3);

        double chairX = tableX + tableW - 6;
        gc.setFill(Color.web("#334155"));
        gc.fillRoundRect(chairX + 33, tableY - 26, 9, 34, 3, 3);
        gc.fillRoundRect(chairX + 4, tableY + 4, 36, 6, 3, 3);
        gc.fillRect(chairX + 9, tableY + 10, 5, floorY - (tableY + 10) + 2);
        gc.fillRect(chairX + 30, tableY + 10, 5, floorY - (tableY + 10) + 2);

        WritableImage sittingLeftSprite = getMinhSittingLeftSprite();
        double scale = 1.95;
        double sw = sittingLeftSprite.getWidth() * scale;
        double sh = sittingLeftSprite.getHeight() * scale;
        prevSmooth = gc.isImageSmoothing();
        gc.setImageSmoothing(false);
        gc.drawImage(sittingLeftSprite, Math.round(chairX - 24), Math.round(floorY - sh + 2), Math.round(sw), Math.round(sh));
        gc.setImageSmoothing(prevSmooth);

        gc.setFill(Color.web("#BAE6FD"));
        gc.fillRoundRect(tableX + 26, tableY - 14, 10, 14, 3, 3);
        gc.setFill(Color.web("#0284C7"));
        gc.fillRect(tableX + 28, tableY - 17, 6, 3);
        gc.setFill(Color.web("#DC2626"));
        gc.fillRect(tableX + 46, tableY - 2, 18, 2);
        gc.setFill(Color.web("#1E293B"));
        gc.fillRect(tableX + 72, tableY - 4, 22, 4);
        gc.setFill(Color.web("#38BDF8"));
        gc.fillRect(tableX + 82, tableY - 5, 10, 2);
        gc.setFill(Color.web("#0284C7"));
        gc.fillRect(tableX + 102, tableY - 3, 18, 3);
        gc.setFill(Color.WHITE);
        gc.fillRect(tableX + 128, tableY - 3, 46, 3);
    }

    // =========================================================================
    // 3 CẢNH CỐT TRUYỆN THẤT BẠI (GAME OVER — CHI TIẾT CAO)
    // =========================================================================
    private static void renderGameOver01ExhaustedAtCampus(GraphicsContext gc, String locationTag, double x, double y, double w, double h, double t) {
        double groundY = y + h * 0.77;

        LinearGradient redNightSky = new LinearGradient(0, y, 0, groundY, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#07040C")),
                new Stop(0.52, Color.web("#220914")),
                new Stop(1.0, Color.web("#450A16")));
        gc.setFill(redNightSky);
        gc.fillRect(x, y, w, groundY - y);

        drawSmoothStars(gc, x, y, w, h * 0.36, 26);

        double cloudShift = (t * 7.0) % (w + 260);
        gc.setFill(rgba(69, 10, 20, 0.42));
        gc.fillOval(x + cloudShift - 200, y + h * 0.12, 170, 24);
        gc.fillOval(x + ((cloudShift + 410) % (w + 260)) - 200, y + h * 0.08, 200, 26);

        double libW = w * 0.36;
        double libX = x + w * 0.60;
        double libTopY = y + h * 0.13;
        double libH = groundY - libTopY;

        gc.setFill(Color.web("#1C1324"));
        gc.fillRect(libX + 18, libTopY, libW - 36, libH);
        gc.setFill(Color.web("#261930"));
        gc.fillRect(libX, libTopY, 24, libH);
        gc.fillRect(libX + libW - 24, libTopY, 24, libH);
        gc.setFill(Color.web("#3B2547"));
        gc.fillRect(libX - 4, libTopY - 4, libW + 8, 5);

        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 5; c++) {
                double wx = libX + 32 + c * ((libW - 64) / 5.0);
                double wy = libTopY + 12 + r * 20;
                boolean crimsonLit = ((r + c) % 2 == 0);
                gc.setFill(crimsonLit ? rgba(220, 38, 38, 0.48) : Color.web("#110B18"));
                gc.fillRect(wx, wy, 20, 11);
            }
        }
        double louverY = libTopY + libH * 0.50;
        gc.setFill(Color.web("#2E1D3B"));
        gc.fillRect(libX + 20, louverY, libW - 40, 28);
        double libClkX = libX + libW * 0.5;
        double libClkY = louverY + 14;
        gc.setFill(Color.web("#0F0714"));
        gc.fillOval(libClkX - 15, libClkY - 15, 30, 30);
        gc.setFill(Color.web("#7F1D1D"));
        gc.fillOval(libClkX - 12, libClkY - 12, 24, 24);
        gc.setStroke(Color.web("#FECACA"));
        gc.setLineWidth(1.6);
        gc.strokeLine(libClkX, libClkY, libClkX, libClkY - 8);
        gc.strokeLine(libClkX, libClkY, libClkX + 6, libClkY + 2);

        double libDoorW = libW * 0.28;
        double libDoorX = libClkX - libDoorW * 0.5;
        gc.setFill(rgba(185, 28, 28, 0.42));
        gc.fillRect(libDoorX, groundY - 34, libDoorW, 34);
        gc.setFill(Color.web("#334155"));
        gc.fillRect(libDoorX - 10, groundY - 4, libDoorW + 20, 4);

        double archCx = x + w * 0.25;
        double archTopY = y + h * 0.15;
        double halfSpan = w * 0.155;
        double leftFootX = archCx - halfSpan - 18;
        double rightFootX = archCx + halfSpan - 18;

        gc.setStroke(Color.web("#334155"));
        gc.setLineWidth(2.4);
        gc.strokeLine(x + 8, groundY - 48, leftFootX - 6, groundY - 48);
        gc.strokeLine(x + 8, groundY - 18, leftFootX - 6, groundY - 18);
        for (double fx = x + 14; fx < leftFootX - 6; fx += 14) {
            gc.strokeLine(fx, groundY - 56, fx, groundY);
        }
        gc.setFill(Color.web("#064E3B"));
        for (double hx = x + 12; hx < leftFootX - 20; hx += 24) {
            gc.fillOval(hx, groundY - 15, 26, 15);
        }

        gc.setLineCap(StrokeLineCap.BUTT);
        gc.setStroke(Color.web("#451A25"));
        gc.setLineWidth(14.0);
        strokeParabolCurve(gc, archCx - 5, archTopY, groundY, halfSpan);
        gc.setStroke(Color.web("#991B1B"));
        gc.setLineWidth(11.0);
        strokeParabolCurve(gc, archCx + 3, archTopY, groundY, halfSpan);

        gc.setFill(Color.web("#475569"));
        gc.fillRoundRect(leftFootX, groundY - 20, 36, 20, 4, 4);
        gc.fillRoundRect(rightFootX, groundY - 20, 36, 20, 4, 4);
        gc.setFill(Color.web("#DC2626"));
        gc.fillRect(leftFootX + 10, groundY - 14, 16, 8);
        gc.fillRect(rightFootX + 10, groundY - 14, 16, 8);

        drawRealisticTree(gc, x + w * 0.06, groundY, 0.96);
        drawRealisticTree(gc, x + w * 0.54, groundY, 0.84);
        drawRealisticTree(gc, x + w * 0.95, groundY, 0.98);
        drawStoneBench(gc, x + w * 0.49, groundY);

        drawCampusStreetLamp(gc, x + w * 0.14, groundY, h * 0.36);
        drawCampusStreetLamp(gc, x + w * 0.88, groundY, h * 0.36);

        double fogPulse = 0.26 + 0.08 * Math.sin(t * 3.0);
        RadialGradient redFog = new RadialGradient(0, 0, x + w * 0.45, groundY - 16, w * 0.50, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, rgba(220, 38, 38, fogPulse)),
                new Stop(1.0, Color.TRANSPARENT));
        gc.setFill(redFog);
        gc.fillRect(x, y, w, h);

        double floorH = Math.max(24.0, y + h - groundY);
        gc.setFill(Color.web("#181320"));
        gc.fillRect(x, groundY, w, floorH);
        gc.setFill(Color.web("#475569"));
        gc.fillRect(x, groundY, w, 4);
        gc.setStroke(Color.web("#272136"));
        gc.setLineWidth(1.3);
        gc.strokeLine(x, groundY + floorH * 0.48, x + w, groundY + floorH * 0.48);
        for (double gx = x + 32; gx < x + w; gx += 64) {
            gc.strokeLine(gx, groundY + 4, gx - 14, y + h);
        }

        drawRealisticFloorCracks(gc, x, groundY, w, floorH, t);

        WritableImage minhExhausted = getMinhExhaustedSprite();
        double scale = 1.85;
        double sw = minhExhausted.getWidth() * scale;
        double sh = minhExhausted.getHeight() * scale;
        double heroX = x + w * 0.38 - sw * 0.5;
        double heroY = groundY - sh + 2;

        gc.setFill(rgba(5, 3, 10, 0.62));
        gc.fillOval(heroX - 2, groundY - 3, sw + 4, 9);

        boolean prevSmooth = gc.isImageSmoothing();
        gc.setImageSmoothing(false);
        gc.drawImage(minhExhausted, Math.round(heroX), Math.round(heroY), Math.round(sw), Math.round(sh));
        gc.setImageSmoothing(prevSmooth);

        double torchX = heroX + sw + 6;
        double torchY = groundY - 3;
        double flicker = (Math.sin(t * 17.0) > -0.3) ? 0.38 : 0.08;
        LinearGradient weakBeam = new LinearGradient(torchX + 12, torchY, torchX + 125, torchY, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, rgba(254, 240, 138, flicker)),
                new Stop(1.0, Color.TRANSPARENT));
        gc.setFill(weakBeam);
        gc.fillPolygon(
                new double[]{torchX + 12, torchX + 128, torchX + 128, torchX + 12},
                new double[]{torchY - 3, torchY - 18, torchY + 8, torchY + 3},
                4
        );
        gc.setFill(Color.web("#1E293B"));
        gc.fillRoundRect(torchX, torchY - 4, 14, 7, 2, 2);
        gc.setFill(Color.web("#FACC15"));
        gc.fillRect(torchX + 12, torchY - 3, 3, 5);

        drawDiemFWraith(gc, x + w * 0.22, y + h * 0.31 + Math.sin(t * 3.2) * 6, 1.04, t);
        drawDiemFWraith(gc, x + w * 0.64, y + h * 0.28 + Math.cos(t * 2.9) * 6, 1.12, t + 1.1);
        drawDiemFWraith(gc, x + w * 0.80, y + h * 0.43 + Math.sin(t * 3.5 + 1) * 5, 0.98, t + 2.2);

        drawFloatingZeroPaper(gc, x + w * 0.31, y + h * 0.48 + Math.sin(t * 2.6) * 5, -0.22);
        drawFloatingZeroPaper(gc, x + w * 0.56, y + h * 0.52 + Math.cos(t * 3.1) * 5, 0.18);
        drawFloatingZeroPaper(gc, x + w * 0.72, y + h * 0.60 + Math.sin(t * 2.4) * 4, -0.14);

        if (locationTag != null && !locationTag.isBlank()) {
            gc.setFill(rgba(127, 29, 29, 0.88));
            gc.fillRoundRect(x + 14, y + 12, Math.min(w - 28, locationTag.length() * 8.2 + 34), 22, 4, 4);
            gc.setStroke(Color.web("#EF4444"));
            gc.setLineWidth(1.2);
            gc.strokeRoundRect(x + 14, y + 12, Math.min(w - 28, locationTag.length() * 8.2 + 34), 22, 4, 4);
            gc.setTextAlign(TextAlignment.LEFT);
            gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11));
            gc.setFill(Color.web("#FECACA"));
            gc.fillText("✕ " + locationTag, x + 22, y + 27);
        }
    }

    private static void drawRealisticFloorCracks(GraphicsContext gc, double x, double groundY, double w, double floorH, double t) {
        double bottomY = groundY + floorH;
        double pulseA = 0.68 + 0.32 * Math.sin(t * 5.2);
        double pulseB = 0.68 + 0.32 * Math.sin(t * 6.4 + 1.5);

        double epi1X = x + w * 0.25;
        drawRealisticCrackPath(gc,
                new double[]{epi1X - 18, epi1X - 34, epi1X - 28, epi1X - 52, epi1X - 48, epi1X - 78, epi1X - 96},
                new double[]{groundY + 3, groundY + floorH * 0.20, groundY + floorH * 0.38, groundY + floorH * 0.56, groundY + floorH * 0.72, groundY + floorH * 0.88, bottomY},
                4.4, pulseA
        );
        drawRealisticCrackPath(gc,
                new double[]{epi1X + 12, epi1X + 26, epi1X + 22, epi1X + 44, epi1X + 38, epi1X + 64, epi1X + 82},
                new double[]{groundY + 3, groundY + floorH * 0.22, groundY + floorH * 0.40, groundY + floorH * 0.58, groundY + floorH * 0.74, groundY + floorH * 0.90, bottomY},
                4.2, pulseB
        );
        drawRealisticCrackPath(gc,
                new double[]{epi1X - 34, epi1X - 66, epi1X - 92, epi1X - 126, epi1X - 152},
                new double[]{groundY + floorH * 0.20, groundY + floorH * 0.30, groundY + floorH * 0.46, groundY + floorH * 0.64, bottomY - 5},
                2.6, pulseB
        );
        drawRealisticCrackPath(gc,
                new double[]{epi1X + 26, epi1X + 58, epi1X + 88, epi1X + 116},
                new double[]{groundY + floorH * 0.22, groundY + floorH * 0.34, groundY + floorH * 0.52, groundY + floorH * 0.72},
                2.4, pulseA
        );
        drawHairlineCrack(gc, new double[]{epi1X - 52, epi1X - 74, epi1X - 92}, new double[]{groundY + floorH * 0.56, groundY + floorH * 0.64, groundY + floorH * 0.78});
        drawHairlineCrack(gc, new double[]{epi1X - 4, epi1X - 12, epi1X - 6, epi1X - 18}, new double[]{groundY + floorH * 0.14, groundY + floorH * 0.34, groundY + floorH * 0.54, groundY + floorH * 0.76});

        double epi2X = x + w * 0.44;
        drawRealisticCrackPath(gc,
                new double[]{epi2X - 8, epi2X - 24, epi2X - 18, epi2X - 42, epi2X - 36, epi2X - 62, epi2X - 74},
                new double[]{groundY + 4, groundY + floorH * 0.24, groundY + floorH * 0.42, groundY + floorH * 0.60, groundY + floorH * 0.76, groundY + floorH * 0.90, bottomY},
                4.6, pulseB
        );
        drawRealisticCrackPath(gc,
                new double[]{epi2X + 16, epi2X + 34, epi2X + 28, epi2X + 54, epi2X + 48, epi2X + 78, epi2X + 98},
                new double[]{groundY + 3, groundY + floorH * 0.20, groundY + floorH * 0.38, groundY + floorH * 0.55, groundY + floorH * 0.72, groundY + floorH * 0.88, bottomY},
                4.5, pulseA
        );
        drawRealisticCrackPath(gc,
                new double[]{epi2X - 24, epi2X - 56, epi2X - 86, epi2X - 112},
                new double[]{groundY + floorH * 0.24, groundY + floorH * 0.36, groundY + floorH * 0.54, groundY + floorH * 0.74},
                2.5, pulseA
        );
        drawRealisticCrackPath(gc,
                new double[]{epi2X + 34, epi2X + 68, epi2X + 96, epi2X + 132, epi2X + 158},
                new double[]{groundY + floorH * 0.20, groundY + floorH * 0.32, groundY + floorH * 0.48, groundY + floorH * 0.68, bottomY - 4},
                2.7, pulseB
        );
        drawHairlineCrack(gc, new double[]{epi2X + 4, epi2X + 12, epi2X + 4, epi2X + 16}, new double[]{groundY + floorH * 0.16, groundY + floorH * 0.38, groundY + floorH * 0.62, groundY + floorH * 0.84});
        drawHairlineCrack(gc, new double[]{epi2X + 54, epi2X + 76, epi2X + 98}, new double[]{groundY + floorH * 0.55, groundY + floorH * 0.64, groundY + floorH * 0.80});

        double epi3X = x + w * 0.68;
        drawRealisticCrackPath(gc,
                new double[]{epi3X - 10, epi3X - 26, epi3X - 20, epi3X - 44, epi3X - 60},
                new double[]{groundY + 3, groundY + floorH * 0.25, groundY + floorH * 0.48, groundY + floorH * 0.74, bottomY},
                3.8, pulseA
        );
        drawRealisticCrackPath(gc,
                new double[]{epi3X + 14, epi3X + 32, epi3X + 26, epi3X + 52, epi3X + 72},
                new double[]{groundY + 3, groundY + floorH * 0.24, groundY + floorH * 0.46, groundY + floorH * 0.72, bottomY},
                3.6, pulseB
        );
        drawRealisticCrackPath(gc,
                new double[]{epi3X + 32, epi3X + 64, epi3X + 94, epi3X + 124},
                new double[]{groundY + floorH * 0.24, groundY + floorH * 0.38, groundY + floorH * 0.56, groundY + floorH * 0.78},
                2.3, pulseA
        );
        drawHairlineCrack(gc, new double[]{epi3X - 26, epi3X - 48, epi3X - 72}, new double[]{groundY + floorH * 0.25, groundY + floorH * 0.38, groundY + floorH * 0.54});

        double[][] rubble = {
                {epi1X - 26, groundY + floorH * 0.24, 5, 3},
                {epi1X + 20, groundY + floorH * 0.32, 6, 3},
                {epi1X - 44, groundY + floorH * 0.62, 4, 3},
                {epi2X - 16, groundY + floorH * 0.30, 6, 4},
                {epi2X + 26, groundY + floorH * 0.28, 5, 3},
                {epi2X + 46, groundY + floorH * 0.60, 7, 4},
                {epi2X - 34, groundY + floorH * 0.68, 5, 3},
                {epi3X - 18, groundY + floorH * 0.34, 5, 3},
                {epi3X + 24, groundY + floorH * 0.40, 6, 3}
        };
        for (double[] r : rubble) {
            gc.setFill(Color.web("#09060E"));
            gc.fillPolygon(
                    new double[]{r[0], r[0] + r[2], r[0] + r[2] * 0.7, r[0] - r[2] * 0.2},
                    new double[]{r[1], r[1] - r[3] * 0.4, r[1] + r[3], r[1] + r[3] * 0.8},
                    4
            );
            gc.setFill(Color.web("#475569"));
            gc.fillRect(r[0] + 1, r[1] - 1, r[2] * 0.55, 1.5);
        }

        for (int i = 0; i < 14; i++) {
            double p = frac01(t * 0.75 + i * 0.19);
            double ex = x + w * 0.16 + ((i * 53) % Math.max(1, (int) (w * 0.68))) + Math.sin(t * 3.0 + i) * 4.0;
            double ey = groundY + 4 - p * 34.0;
            gc.setFill(rgba(248, 113, 113, (1.0 - p) * 0.82));
            gc.fillOval(ex, ey, 2.5, 2.5);
        }
    }

    private static void drawRealisticCrackPath(GraphicsContext gc, double[] xs, double[] ys, double maxWidth, double intensity) {
        int segs = xs.length - 1;
        if (segs <= 0) return;

        for (int i = 0; i < segs; i++) {
            double ratio = 1.0 - (double) i / segs;
            double wTrench = Math.max(0.8, maxWidth * (0.25 + 0.75 * ratio));

            gc.setStroke(rgba(220, 38, 38, 0.28 * intensity * ratio));
            gc.setLineWidth(wTrench + 5.5);
            gc.strokeLine(xs[i], ys[i], xs[i + 1], ys[i + 1]);

            gc.setStroke(rgba(100, 116, 139, 0.48));
            gc.setLineWidth(1.1);
            gc.strokeLine(xs[i] + 1.4, ys[i] + 0.8, xs[i + 1] + 1.4, ys[i + 1] + 0.8);

            gc.setStroke(Color.web("#06040A"));
            gc.setLineWidth(wTrench);
            gc.strokeLine(xs[i], ys[i], xs[i + 1], ys[i + 1]);

            if (ratio > 0.22) {
                gc.setStroke(rgba(239, 68, 68, 0.85 * intensity * ratio));
                gc.setLineWidth(Math.max(0.7, wTrench * 0.48));
                gc.strokeLine(xs[i], ys[i], xs[i + 1], ys[i + 1]);
            }
            if (ratio > 0.55) {
                gc.setStroke(rgba(254, 202, 202, 0.72 * intensity));
                gc.setLineWidth(Math.max(0.5, wTrench * 0.22));
                gc.strokeLine(xs[i], ys[i], xs[i + 1], ys[i + 1]);
            }
        }
    }

    private static void drawHairlineCrack(GraphicsContext gc, double[] xs, double[] ys) {
        gc.setStroke(rgba(71, 85, 105, 0.35));
        gc.setLineWidth(1.0);
        for (int i = 0; i < xs.length - 1; i++) {
            gc.strokeLine(xs[i] + 0.8, ys[i] + 0.5, xs[i + 1] + 0.8, ys[i + 1] + 0.5);
        }
        gc.setStroke(Color.web("#09060E"));
        gc.setLineWidth(1.1);
        gc.strokePolyline(xs, ys, xs.length);
    }

    private static void renderGameOver02B1SealOverwhelmed(GraphicsContext gc, double x, double y, double w, double h, double t) {
        double floorY = y + h * 0.78;
        double wallH = floorY - y;

        LinearGradient darkWall = new LinearGradient(0, y, 0, floorY, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#0D101B")),
                new Stop(0.55, Color.web("#1B1626")),
                new Stop(1.0, Color.web("#2B1726")));
        gc.setFill(darkWall);
        gc.fillRect(x, y, w, wallH);

        double dadoY = floorY - wallH * 0.28;
        gc.setFill(Color.web("#181322"));
        gc.fillRect(x, dadoY, w, floorY - dadoY);
        gc.setFill(Color.web("#475569"));
        gc.fillRect(x, dadoY, w, 3);
        gc.setFill(Color.web("#090D16"));
        gc.fillRect(x, floorY - 8, w, 8);

        gc.setFill(Color.web("#090D16"));
        gc.fillRect(x, y, w, h * 0.055);
        gc.setFill(Color.web("#334155"));
        gc.fillRect(x, y + h * 0.055, w, 5);

        double[] winXs = new double[]{x + w * 0.075, x + w * 0.355};
        double winW = w * 0.21;
        double winH = h * 0.33;
        double winY = y + h * 0.135;
        for (double wx : winXs) {
            LinearGradient crimsonGlass = new LinearGradient(0, winY, 0, winY + winH, false, CycleMethod.NO_CYCLE,
                    new Stop(0.0, Color.web("#180A16")),
                    new Stop(0.55, Color.web("#58111E")),
                    new Stop(1.0, Color.web("#991B1B")));
            gc.setFill(crimsonGlass);
            gc.fillRect(wx, winY, winW, winH);

            gc.setFill(rgba(10, 6, 14, 0.65));
            gc.fillRect(wx + winW * 0.26, winY + winH * 0.56, winW * 0.46, winH * 0.44);
            gc.fillOval(wx + 4, winY + winH * 0.48, 52, 42);
            gc.fillOval(wx + winW - 56, winY + winH * 0.44, 54, 46);

            gc.setStroke(rgba(148, 163, 184, 0.35));
            gc.setLineWidth(1.2);
            for (double barX = wx + 18; barX < wx + winW - 10; barX += 18) {
                gc.strokeLine(barX, winY, barX, winY + winH);
            }
            gc.setStroke(Color.web("#64748B"));
            gc.setLineWidth(3.0);
            gc.strokeRect(wx, winY, winW, winH);
            gc.setLineWidth(2.0);
            gc.strokeLine(wx + winW * 0.5, winY, wx + winW * 0.5, winY + winH);
            gc.strokeLine(wx, winY + winH * 0.52, wx + winW, winY + winH * 0.52);

            gc.setFill(Color.web("#475569"));
            gc.fillRect(wx - 4, winY + winH, winW + 8, 5);
        }

        double[] pillarXs = new double[]{x + w * 0.02, x + w * 0.308, x + w * 0.59, x + w * 0.945};
        for (double px : pillarXs) {
            gc.setFill(Color.web("#111625"));
            gc.fillRect(px, y + h * 0.055, 22, wallH - h * 0.055);
            gc.setFill(Color.web("#1E293B"));
            gc.fillRect(px + 3, y + h * 0.055, 6, wallH - h * 0.055);
            gc.setFill(Color.web("#334155"));
            gc.fillRect(px - 2, floorY - 12, 26, 12);
        }

        double dirX = pillarXs[1] - 26;
        double dirY = y + h * 0.16;
        gc.setFill(Color.web("#7F1D1D"));
        gc.fillRoundRect(dirX, dirY, 74, 24, 4, 4);
        gc.setStroke(Color.web("#FCA5A5"));
        gc.setLineWidth(1.4);
        gc.strokeRoundRect(dirX, dirY, 74, 24, 4, 4);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 9.5));
        gc.setFill(Color.WHITE);
        gc.fillText("TẦNG 1 • B1", dirX + 37, dirY + 11);
        gc.setFill(Color.web("#FECACA"));
        gc.fillText("◄ SẢNH CHÍNH", dirX + 37, dirY + 21);

        double fireX = x + w * 0.075;
        double fireY = dadoY - 4;
        gc.setFill(Color.web("#7F1D1D"));
        gc.fillRoundRect(fireX, fireY, 36, 48, 3, 3);
        gc.setStroke(Color.web("#F87171"));
        gc.setLineWidth(1.4);
        gc.strokeRect(fireX + 4, fireY + 5, 28, 26);
        gc.setFill(Color.web("#DC2626"));
        gc.fillOval(fireX + 10, fireY + 10, 16, 16);
        gc.fillRect(fireX + 42, fireY + 4, 24, 34);
        gc.setFill(Color.web("#FEF08A"));
        gc.fillRect(fireX + 45, fireY + 8, 18, 4);
        gc.setFill(Color.web("#CBD5E1"));
        gc.fillRect(fireX + 45, fireY + 15, 18, 2);
        gc.fillRect(fireX + 45, fireY + 20, 14, 2);
        gc.fillRect(fireX + 45, fireY + 25, 18, 2);
        gc.setFill(Color.web("#991B1B"));
        gc.fillRoundRect(fireX + 74, floorY - 26, 12, 26, 4, 4);
        gc.setFill(Color.web("#090D16"));
        gc.fillRect(fireX + 77, floorY - 30, 6, 4);

        double benchX = x + w * 0.175;
        double benchY = floorY - 18;
        gc.setFill(Color.web("#334155"));
        gc.fillRect(benchX + 8, benchY + 6, 4, 12);
        gc.fillRect(benchX + 74, benchY + 6, 4, 12);
        gc.setFill(Color.web("#64748B"));
        gc.fillRoundRect(benchX, benchY, 86, 6, 2, 2);
        gc.fillRoundRect(benchX + 2, benchY - 12, 82, 5, 2, 2);

        double noticeX = x + w * 0.355;
        double noticeY = dadoY - 4;
        double noticeW = w * 0.21;
        gc.setFill(Color.web("#451A03"));
        gc.fillRect(noticeX, noticeY, noticeW, 50);
        gc.setFill(Color.web("#0F172A"));
        gc.fillRect(noticeX + 4, noticeY + 4, noticeW - 8, 42);
        gc.setFill(Color.web("#CBD5E1"));
        gc.fillRect(noticeX + 10, noticeY + 8, 34, 32);
        gc.setFill(Color.web("#DC2626"));
        gc.fillRect(noticeX + 10, noticeY + 8, 34, 5);
        gc.setFill(Color.web("#FEF3C7"));
        gc.fillRect(noticeX + 52, noticeY + 10, 38, 28);
        gc.setFill(Color.web("#94A3B8"));
        gc.fillRect(noticeX + 98, noticeY + 8, 40, 32);

        double doorX = x + w * 0.845;
        double doorW = w * 0.088;
        double doorY = y + h * 0.24;
        double doorH = floorY - doorY;
        gc.setFill(Color.web("#451A03"));
        gc.fillRect(doorX - 4, doorY - 4, doorW + 8, doorH + 4);
        gc.setFill(Color.web("#78350F"));
        gc.fillRect(doorX, doorY, doorW, doorH);
        gc.setFill(Color.web("#2B0912"));
        gc.fillRect(doorX + 7, doorY + 12, doorW * 0.34, doorH * 0.34);
        gc.fillRect(doorX + doorW * 0.56, doorY + 12, doorW * 0.34, doorH * 0.34);
        gc.setStroke(Color.web("#291002"));
        gc.setLineWidth(2.0);
        gc.strokeLine(doorX + doorW * 0.5, doorY, doorX + doorW * 0.5, floorY);

        gc.setFill(Color.web("#7F1D1D"));
        gc.fillRoundRect(doorX + doorW * 0.5 - 24, doorY - 20, 48, 13, 3, 3);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 9.5));
        gc.setFill(Color.web("#FECACA"));
        gc.fillText("B1-102", doorX + doorW * 0.5, doorY - 10);

        double potX = doorX - 26;
        gc.setFill(Color.web("#78350F"));
        gc.fillPolygon(new double[]{potX, potX + 20, potX + 17, potX + 3},
                new double[]{floorY - 18, floorY - 18, floorY, floorY}, 4);
        gc.setFill(Color.web("#064E3B"));
        gc.fillOval(potX - 4, floorY - 38, 16, 22);
        gc.fillOval(potX + 8, floorY - 36, 16, 20);
        gc.fillOval(potX + 2, floorY - 44, 16, 20);

        gc.setFill(Color.web("#1E2233"));
        gc.fillRect(x, floorY, w, y + h - floorY);
        gc.setStroke(Color.web("#333B52"));
        gc.setLineWidth(1.4);
        gc.strokeLine(x, floorY + (y + h - floorY) * 0.48, x + w, floorY + (y + h - floorY) * 0.48);
        for (double gx = x + 28; gx < x + w; gx += 62) {
            gc.strokeLine(gx, floorY, gx - 16, y + h);
        }

        for (int i = 0; i < 3; i++) {
            double lx = x + w * (0.19 + i * 0.31);
            double ly = y + h * 0.055;
            drawRealisticEmergencyBeacon(gc, lx, ly, floorY, t + i * 1.15);
        }

        double panelW = 152;
        double panelH = 158;
        double panelX = x + w * 0.640;
        double panelY = floorY - panelH - 20;

        gc.setFill(rgba(239, 68, 68, 0.16));
        gc.fillOval(panelX - 18, floorY + 2, panelW + 36, 24);

        gc.setFill(Color.web("#334155"));
        gc.fillRect(panelX + 28, y + h * 0.055, 6, panelY - (y + h * 0.055));
        gc.fillRect(panelX + panelW - 34, y + h * 0.055, 6, panelY - (y + h * 0.055));
        gc.fillRect(panelX + panelW, panelY + 34, 22, 5);
        gc.setFill(Color.web("#0F172A"));
        gc.fillRect(panelX + panelW + 20, panelY + 24, 22, 26);
        gc.setFill(Color.web("#EF4444"));
        gc.fillOval(panelX + panelW + 28, panelY + 33, 6, 6);

        RadialGradient jamGlow = new RadialGradient(0, 0, panelX + panelW * 0.5, panelY + panelH * 0.5, 190, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, rgba(220, 38, 38, 0.38)),
                new Stop(1.0, Color.TRANSPARENT));
        gc.setFill(jamGlow);
        gc.fillOval(panelX - 120, panelY - 100, panelW + 240, panelH + 200);

        gc.setFill(Color.web("#090D16"));
        gc.fillRoundRect(panelX, panelY, panelW, panelH, 8, 8);
        gc.setStroke(Color.web("#EF4444"));
        gc.setLineWidth(2.6);
        gc.strokeRoundRect(panelX, panelY, panelW, panelH, 8, 8);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12.5));
        gc.setFill(Color.web("#F87171"));
        gc.fillText("B1 • CẦU DAO: KHÓA", panelX + panelW * 0.5, panelY + 24);

        for (int b = 0; b < 3; b++) {
            double bx = panelX + 29 + b * 39;
            double by = panelY + 38;
            gc.setFill(Color.web("#1E293B"));
            gc.fillRect(bx, by, 16, 52);
            gc.setFill(Color.web("#EF4444"));
            gc.fillRect(bx + 2, by + 30, 12, 16);
            gc.fillOval(bx + 5, by + 58, 6, 6);
        }
        gc.setFill(Color.web("#1E293B"));
        gc.fillRoundRect(panelX + 12, panelY + 114, panelW - 24, 28, 4, 4);
        gc.setFill(Color.web("#F87171"));
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11.5));
        gc.fillText("QUÁ TẢI • NHIỄU ĐỎ", panelX + panelW * 0.5, panelY + 133);

        double sparkAlpha = 0.45 + 0.55 * Math.abs(Math.sin(t * 14.0));
        gc.setStroke(rgba(252, 165, 165, sparkAlpha));
        gc.setLineWidth(1.6);
        gc.strokePolyline(
                new double[]{panelX - 6, panelX + 8, panelX + 2, panelX + 16},
                new double[]{panelY + 46, panelY + 54, panelY + 62, panelY + 70},
                4
        );
        gc.strokePolyline(
                new double[]{panelX + panelW + 6, panelX + panelW - 8, panelX + panelW - 2, panelX + panelW - 14},
                new double[]{panelY + 74, panelY + 84, panelY + 92, panelY + 102},
                4
        );

        WritableImage advisor = getAdvisorRightSprite();
        double scale = 1.90;
        double advW = advisor.getWidth() * scale;
        double advH = advisor.getHeight() * scale;
        double advX = panelX - advW - 22;
        double advY = floorY - advH + 2;

        gc.setFill(rgba(5, 8, 17, 0.45));
        gc.fillOval(advX + 6, floorY - 4, advW - 12, 10);

        boolean prevSmooth = gc.isImageSmoothing();
        gc.setImageSmoothing(false);
        gc.drawImage(advisor, Math.round(advX), Math.round(advY), Math.round(advW), Math.round(advH));
        gc.setImageSmoothing(prevSmooth);
    }

    private static void renderGameOver03MissedExamDoor(GraphicsContext gc, double x, double y, double w, double h, double t) {
        double floorY = y + h * 0.78;
        double wallH = floorY - y;

        LinearGradient wallGrad = new LinearGradient(0, y, 0, floorY, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#1E293B")),
                new Stop(0.60, Color.web("#29374A")),
                new Stop(1.0, Color.web("#334155")));
        gc.setFill(wallGrad);
        gc.fillRect(x, y, w, wallH);

        double dadoY = floorY - wallH * 0.27;
        gc.setFill(Color.web("#222F42"));
        gc.fillRect(x, dadoY, w, floorY - dadoY);
        gc.setFill(Color.web("#475569"));
        gc.fillRect(x, dadoY, w, 3);
        gc.setFill(Color.web("#0F172A"));
        gc.fillRect(x, floorY - 8, w, 8);

        gc.setFill(Color.web("#0F172A"));
        gc.fillRect(x, y, w, h * 0.055);
        gc.setFill(Color.web("#334155"));
        gc.fillRect(x, y + h * 0.055, w, 5);

        for (int i = 0; i < 2; i++) {
            double lx = x + w * (0.26 + i * 0.48);
            double ly = y + h * 0.085;
            RadialGradient coldTube = new RadialGradient(0, 0, lx, ly + 4, 100, false, CycleMethod.NO_CYCLE,
                    new Stop(0.0, rgba(203, 213, 225, 0.22)),
                    new Stop(1.0, Color.TRANSPARENT));
            gc.setFill(coldTube);
            gc.fillOval(lx - 100, ly - 20, 200, 90);

            gc.setFill(Color.web("#475569"));
            gc.fillRect(lx - 44, ly - 3, 88, 4);
            gc.setFill(Color.web("#CBD5E1"));
            gc.fillRect(lx - 40, ly + 1, 80, 3);
        }

        double[] pillarXs = new double[]{x + w * 0.02, x + w * 0.34, x + w * 0.67, x + w * 0.945};
        for (double px : pillarXs) {
            gc.setFill(Color.web("#182232"));
            gc.fillRect(px, y + h * 0.055, 22, wallH - h * 0.055);
            gc.setFill(Color.web("#273549"));
            gc.fillRect(px + 3, y + h * 0.055, 6, wallH - h * 0.055);
            gc.setFill(Color.web("#475569"));
            gc.fillRect(px - 2, floorY - 12, 26, 12);
        }

        double dirX = pillarXs[1] - 26;
        double dirY = y + h * 0.14;
        gc.setFill(Color.web("#1D4ED8"));
        gc.fillRoundRect(dirX, dirY, 74, 24, 4, 4);
        gc.setStroke(Color.web("#CBD5E1"));
        gc.setLineWidth(1.4);
        gc.strokeRoundRect(dirX, dirY, 74, 24, 4, 4);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 9.5));
        gc.setFill(Color.WHITE);
        gc.fillText("TẦNG 2 • B1", dirX + 37, dirY + 11);
        gc.setFill(Color.web("#BAE6FD"));
        gc.fillText("B1-201 ► 206", dirX + 37, dirY + 21);

        double winX = x + w * 0.075;
        double winY = y + h * 0.14;
        double winW = w * 0.22;
        double winH = h * 0.34;
        LinearGradient overcastSky = new LinearGradient(0, winY, 0, winY + winH, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#475569")),
                new Stop(0.65, Color.web("#64748B")),
                new Stop(1.0, Color.web("#94A3B8")));
        gc.setFill(overcastSky);
        gc.fillRect(winX, winY, winW, winH);

        gc.setFill(rgba(30, 41, 59, 0.45));
        gc.fillRect(winX + winW * 0.25, winY + winH * 0.56, winW * 0.48, winH * 0.44);
        gc.setFill(rgba(15, 61, 46, 0.55));
        gc.fillOval(winX + 4, winY + winH * 0.48, 50, 40);
        gc.fillOval(winX + winW - 54, winY + winH * 0.44, 52, 44);

        gc.setStroke(rgba(203, 213, 225, 0.45));
        gc.setLineWidth(1.2);
        for (double barX = winX + 18; barX < winX + winW - 10; barX += 18) {
            gc.strokeLine(barX, winY, barX, winY + winH);
        }
        gc.setStroke(Color.web("#CBD5E1"));
        gc.setLineWidth(3.0);
        gc.strokeRect(winX, winY, winW, winH);
        gc.setLineWidth(2.0);
        gc.strokeLine(winX + winW * 0.5, winY, winX + winW * 0.5, winY + winH);
        gc.strokeLine(winX, winY + winH * 0.52, winX + winW, winY + winH * 0.52);
        gc.setFill(Color.web("#94A3B8"));
        gc.fillRect(winX - 4, winY + winH, winW + 8, 5);

        gc.setFill(Color.web("#DC2626"));
        gc.fillRoundRect(x + w * 0.065, floorY - 26, 12, 26, 4, 4);
        gc.setFill(Color.web("#0F172A"));
        gc.fillRect(x + w * 0.065 + 3, floorY - 30, 6, 4);

        double listX = x + w * 0.12;
        double listY = dadoY - 2;
        gc.setFill(Color.web("#78350F"));
        gc.fillRect(listX, listY, 124, 48);
        gc.setFill(Color.web("#F8FAFC"));
        gc.fillRect(listX + 6, listY + 5, 52, 38);
        gc.setFill(Color.web("#DC2626"));
        gc.fillRect(listX + 6, listY + 5, 52, 5);
        gc.setFill(Color.web("#E2E8F0"));
        gc.fillRect(listX + 66, listY + 5, 52, 38);
        gc.setFill(Color.web("#0284C7"));
        gc.fillRect(listX + 66, listY + 5, 52, 5);

        double doorW = w * 0.24;
        double doorX = x + w * 0.40;
        double doorY = y + h * 0.20;
        double doorH = floorY - doorY;

        gc.setFill(Color.web("#451A03"));
        gc.fillRect(doorX - 6, doorY - 24, doorW + 12, doorH + 24);
        gc.setFill(Color.web("#1E293B"));
        gc.fillRect(doorX, doorY - 19, doorW, 14);
        gc.setStroke(Color.web("#78350F"));
        gc.setLineWidth(1.5);
        gc.strokeLine(doorX + doorW * 0.5, doorY - 19, doorX + doorW * 0.5, doorY - 5);

        gc.setFill(Color.web("#78350F"));
        gc.fillRect(doorX, doorY, doorW, doorH);
        gc.setStroke(Color.web("#451A03"));
        gc.setLineWidth(2.5);
        gc.strokeLine(doorX + doorW * 0.5, doorY, doorX + doorW * 0.5, floorY);

        gc.setFill(Color.web("#0F172A"));
        gc.fillRect(doorX + 14, doorY + 12, doorW * 0.34, doorH * 0.26);
        gc.fillRect(doorX + doorW * 0.56, doorY + 12, doorW * 0.34, doorH * 0.26);
        gc.setFill(Color.web("#FACC15"));
        gc.fillRect(doorX + doorW * 0.44, doorY + doorH * 0.58, 3, 9);
        gc.fillRect(doorX + doorW * 0.53, doorY + doorH * 0.58, 3, 9);

        gc.setFill(Color.web("#991B1B"));
        gc.fillRoundRect(doorX + doorW * 0.5 - 58, doorY - 46, 116, 18, 4, 4);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11));
        gc.setFill(Color.web("#FEF08A"));
        gc.fillText("PHÒNG THI B1-204", doorX + doorW * 0.5, doorY - 33);

        double noticeW = doorW + 24;
        double noticeX = doorX - 12;
        double noticeY = doorY + doorH * 0.36;
        gc.setFill(Color.web("#7F1D1D"));
        gc.fillRoundRect(noticeX, noticeY, noticeW, 40, 5, 5);
        gc.setStroke(Color.web("#FCA5A5"));
        gc.setLineWidth(2.0);
        gc.strokeRoundRect(noticeX, noticeY, noticeW, 40, 5, 5);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11));
        gc.setFill(Color.WHITE);
        gc.fillText("ĐÃ PHÁT ĐỀ THI", doorX + doorW * 0.5, noticeY + 16);
        gc.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 10));
        gc.setFill(Color.web("#FECACA"));
        gc.fillText("Cấm thí sinh vào muộn", doorX + doorW * 0.5, noticeY + 31);

        double clkX = x + w * 0.74;
        double clkY = y + h * 0.16;
        gc.setFill(Color.web("#090D16"));
        gc.fillRoundRect(clkX, clkY, 106, 38, 6, 6);
        gc.setStroke(Color.web("#EF4444"));
        gc.setLineWidth(2.2);
        gc.strokeRoundRect(clkX, clkY, 106, 38, 6, 6);
        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 21));
        gc.setFill(Color.web("#F87171"));
        gc.fillText("07:05", clkX + 53, clkY + 26);

        double rBenchX = x + w * 0.725;
        double rBenchY = floorY - 18;
        gc.setFill(Color.web("#334155"));
        gc.fillRect(rBenchX + 10, rBenchY + 6, 4, 12);
        gc.fillRect(rBenchX + 106, rBenchY + 6, 4, 12);
        gc.setFill(Color.web("#64748B"));
        gc.fillRoundRect(rBenchX, rBenchY, 120, 6, 2, 2);
        gc.fillRoundRect(rBenchX + 2, rBenchY - 12, 116, 5, 2, 2);

        gc.setFill(Color.web("#64748B"));
        gc.fillRect(x, floorY, w, y + h - floorY);
        gc.setStroke(Color.web("#475569"));
        gc.setLineWidth(1.4);
        gc.strokeLine(x, floorY + (y + h - floorY) * 0.48, x + w, floorY + (y + h - floorY) * 0.48);
        for (double gx = x + 32; gx < x + w; gx += 64) {
            gc.strokeLine(gx, floorY, gx - 16, y + h);
        }

        WritableImage minhFront = getMinhFrontSprite();
        double scale = 1.92;
        double sw = minhFront.getWidth() * scale;
        double sh = minhFront.getHeight() * scale;
        double heroX = doorX - sw - 18;
        double heroY = floorY - sh + 4;

        gc.setFill(rgba(15, 23, 42, 0.35));
        gc.fillOval(heroX + 4, floorY, sw - 8, 9);

        boolean prevSmooth = gc.isImageSmoothing();
        gc.setImageSmoothing(false);
        gc.drawImage(minhFront, Math.round(heroX), Math.round(heroY), Math.round(sw), Math.round(sh));
        gc.setImageSmoothing(prevSmooth);
    }

    private static void drawRealisticEmergencyBeacon(GraphicsContext gc, double cx, double ceilingY, double floorY, double phase) {
        double sweep = Math.sin(phase * 3.8);
        double intensity = 0.62 + 0.38 * Math.abs(sweep);
        double beamShift = sweep * 86.0;

        LinearGradient coneGrad = new LinearGradient(cx, ceilingY + 8, cx + beamShift * 0.5, floorY, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, rgba(254, 202, 202, 0.45 * intensity)),
                new Stop(0.35, rgba(239, 68, 68, 0.22 * intensity)),
                new Stop(1.0, rgba(153, 27, 27, 0.0)));
        gc.setFill(coneGrad);
        gc.fillPolygon(
                new double[]{cx - 8, cx + 8, cx + 125 + beamShift, cx - 125 + beamShift},
                new double[]{ceilingY + 12, ceilingY + 12, floorY, floorY},
                4
        );

        RadialGradient halo = new RadialGradient(0, 0, cx, ceilingY + 11, 56, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, rgba(254, 226, 226, 0.72 * intensity)),
                new Stop(0.45, rgba(239, 68, 68, 0.32 * intensity)),
                new Stop(1.0, Color.TRANSPARENT));
        gc.setFill(halo);
        gc.fillOval(cx - 56, ceilingY - 22, 112, 74);

        gc.setFill(rgba(239, 68, 68, 0.14 * intensity));
        gc.fillOval(cx - 52 + beamShift * 0.75, floorY + 8, 104, 16);

        gc.setFill(Color.web("#1E293B"));
        gc.fillRect(cx - 14, ceilingY, 28, 4);
        gc.setFill(Color.web("#475569"));
        gc.fillRect(cx - 12, ceilingY + 4, 24, 2);

        gc.setFill(Color.web("#991B1B"));
        gc.fillArc(cx - 10, ceilingY - 2, 20, 18, 180, 180, ArcType.CHORD);
        gc.setFill(rgba(239, 68, 68, 0.92));
        gc.fillArc(cx - 8, ceilingY, 16, 15, 180, 180, ArcType.CHORD);

        gc.setFill(rgba(255, 241, 242, 0.65 + 0.35 * intensity));
        gc.fillOval(cx - 4, ceilingY + 6, 8, 6);

        gc.setStroke(rgba(254, 202, 202, 0.75));
        gc.setLineWidth(1.2);
        gc.strokeArc(cx - 7, ceilingY + 1, 14, 12, 205, 55, ArcType.OPEN);
    }

    private static void drawBuildingB1Facade(GraphicsContext gc, double centerX, double b1TopY, double b1W, double groundY, boolean showSign) {
        double b1X = centerX - b1W * 0.5;
        double b1H = groundY - b1TopY;

        gc.setFill(Color.web("#E2E8F0"));
        gc.fillRect(b1X, b1TopY + 12, b1W, b1H - 12);
        gc.setFill(Color.web("#F8FAFC"));
        gc.fillRect(centerX - b1W * 0.24, b1TopY, b1W * 0.48, b1H);

        gc.setFill(Color.web("#FFFFFF"));
        gc.fillRect(centerX - b1W * 0.18, b1TopY - 18, b1W * 0.36, 18);
        gc.setFill(Color.web("#CBD5E1"));
        gc.fillRect(b1X - 6, b1TopY + 8, b1W + 12, 5);
        gc.fillRect(centerX - b1W * 0.25, b1TopY - 3, b1W * 0.50, 5);

        if (showSign) {
            gc.setFill(Color.web("#991B1B"));
            gc.fillRoundRect(centerX - 42, b1TopY - 14, 84, 14, 3, 3);
            gc.setTextAlign(TextAlignment.CENTER);
            gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11));
            gc.setFill(Color.web("#FEF08A"));
            gc.fillText("TÒA NHÀ B1", centerX, b1TopY - 3);
        }

        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 9; c++) {
                if (r >= 2 && c >= 3 && c <= 5) continue;
                double wx = b1X + 18 + c * ((b1W - 36) / 9.0);
                double wy = b1TopY + 20 + r * 24;
                boolean yellowLit = ((r + c) % 3 == 0);
                gc.setFill(Color.web("#94A3B8"));
                gc.fillRect(wx - 1, wy - 1, 20, 14);
                if (yellowLit) {
                    gc.setFill(Color.web("#FDE047"));
                    gc.fillRect(wx, wy, 18, 12);
                    gc.setFill(Color.web("#F59E0B"));
                    gc.fillRect(wx, wy + 9, 18, 3);
                } else {
                    gc.setFill(Color.web("#334155"));
                    gc.fillRect(wx, wy, 18, 12);
                }
            }
        }

        double porticoW = b1W * 0.34;
        double porticoX = centerX - porticoW * 0.5;
        double porticoY = groundY - 52;
        gc.setFill(Color.web("#CBD5E1"));
        gc.fillRect(porticoX - 6, porticoY - 6, porticoW + 12, 6);
        gc.setFill(Color.web("#FDE68A"));
        gc.fillRect(porticoX + 8, porticoY, porticoW - 16, 52);
        gc.setFill(Color.web("#FFFFFF"));
        for (int p = 0; p < 4; p++) {
            double colX = porticoX + 4 + p * ((porticoW - 16) / 3.0);
            gc.fillRect(colX, porticoY, 8, 52);
        }
        gc.setFill(Color.web("#E2E8F0"));
        gc.fillRect(porticoX - 10, groundY - 4, porticoW + 20, 4);
    }

    // =========================================================================
    // SPRITE PIXEL-ART NHÂN VẬT CHÍNH MINH & NHÂN VẬT PHỤ TRONG CUTSCENE
    // =========================================================================
    public static WritableImage getMinhFrontSprite() {
        if (minhFrontSprite == null) {
            minhFrontSprite = buildMinhFrontSprite();
        }
        return minhFrontSprite;
    }

    public static WritableImage getMinhExhaustedSprite() {
        if (minhExhaustedSprite == null) {
            minhExhaustedSprite = buildMinhExhaustedSprite();
        }
        return minhExhaustedSprite;
    }

    public static WritableImage getMinhSittingSprite() {
        if (minhSittingSprite == null) {
            minhSittingSprite = buildMinhSideSprite(true);
        }
        return minhSittingSprite;
    }

    public static WritableImage getMinhSittingLeftSprite() {
        if (minhSittingLeftSprite == null) {
            minhSittingLeftSprite = flipHorizontal(getMinhSittingSprite());
        }
        return minhSittingLeftSprite;
    }

    public static WritableImage getMinhStandingSprite() {
        if (minhStandingSprite == null) {
            minhStandingSprite = buildMinhSideSprite(false);
        }
        return minhStandingSprite;
    }

    public static WritableImage getMinhBackSprite() {
        if (minhBackSprite == null) {
            minhBackSprite = buildMinhBackSprite();
        }
        return minhBackSprite;
    }

    private static WritableImage getAdvisorLeftSprite() {
        if (advisorLeftSprite == null) {
            advisorLeftSprite = buildAdvisorSprite(false);
        }
        return advisorLeftSprite;
    }

    private static WritableImage getAdvisorRightSprite() {
        if (advisorRightSprite == null) {
            advisorRightSprite = buildAdvisorSprite(true);
        }
        return advisorRightSprite;
    }

    private static WritableImage flipHorizontal(WritableImage src) {
        int w = (int) src.getWidth();
        int h = (int) src.getHeight();
        WritableImage flipped = new WritableImage(w, h);
        var pr = src.getPixelReader();
        var pw = flipped.getPixelWriter();
        for (int py = 0; py < h; py++) {
            for (int px = 0; px < w; px++) {
                pw.setColor(w - 1 - px, py, pr.getColor(px, py));
            }
        }
        return flipped;
    }

    private static WritableImage buildMinhExhaustedSprite() {
        int w = 54;
        int h = 24;
        WritableImage img = new WritableImage(w, h);
        PixelWriter pw = img.getPixelWriter();

        Color outline   = Color.web("#18181B");
        Color hoodDark  = Color.web("#991B1B");
        Color hoodMid   = Color.web("#DC2626");
        Color hoodLight = Color.web("#EF4444");
        Color hoodInner = Color.web("#3B0A0A");

        Color hair      = Color.web("#0F172A");
        Color skin      = Color.web("#FDE68A");
        Color maskWhite = Color.web("#F8FAFC");
        Color maskShade = Color.web("#CBD5E1");

        Color bagOut    = Color.web("#090D16");
        Color bagDark   = Color.web("#1E293B");
        Color bagMid    = Color.web("#334155");

        Color pantsDark = Color.web("#27272A");
        Color pantsMid  = Color.web("#3F3F46");
        Color shoeWhite = Color.web("#F8FAFC");
        Color shoeSole  = Color.web("#94A3B8");

        pxRect(pw, w, h, 1, 15, 6, 9, outline);
        pxRect(pw, w, h, 2, 16, 1, 7, shoeSole);
        pxRect(pw, w, h, 3, 16, 3, 3, shoeWhite);
        pxRect(pw, w, h, 3, 20, 3, 3, shoeWhite);

        pxRect(pw, w, h, 6, 16, 16, 8, outline);
        pxRect(pw, w, h, 7, 17, 14, 3, pantsMid);
        pxRect(pw, w, h, 7, 20, 14, 1, pantsDark);
        pxRect(pw, w, h, 7, 21, 14, 2, pantsMid);

        pxRect(pw, w, h, 21, 13, 16, 11, outline);
        pxRect(pw, w, h, 22, 14, 14, 9, hoodMid);
        pxRect(pw, w, h, 22, 14, 14, 2, hoodLight);
        pxRect(pw, w, h, 22, 22, 14, 1, hoodDark);

        pxRect(pw, w, h, 22, 7, 10, 8, bagOut);
        pxRect(pw, w, h, 23, 8, 8, 6, bagDark);
        pxRect(pw, w, h, 24, 9, 6, 2, bagMid);
        pxRect(pw, w, h, 24, 12, 6, 1, bagMid);

        pxRect(pw, w, h, 25, 18, 11, 5, outline);
        pxRect(pw, w, h, 26, 19, 8, 3, hoodMid);
        pxRect(pw, w, h, 32, 19, 1, 3, Color.WHITE);
        pxRect(pw, w, h, 34, 19, 2, 3, skin);

        pxRect(pw, w, h, 45, 19, 7, 4, outline);
        pxRect(pw, w, h, 46, 20, 3, 2, hoodMid);
        pxRect(pw, w, h, 49, 20, 2, 2, skin);

        pxRect(pw, w, h, 36, 11, 10, 1, outline);
        pxRect(pw, w, h, 35, 12, 12, 11, outline);
        pxRect(pw, w, h, 36, 23, 10, 1, outline);

        pxRect(pw, w, h, 36, 12, 10, 11, hoodMid);
        pxRect(pw, w, h, 37, 12, 7, 1, hoodLight);
        pxRect(pw, w, h, 36, 14, 2, 9, hoodDark);

        pxRect(pw, w, h, 39, 14, 7, 9, hoodInner);
        pxRect(pw, w, h, 40, 15, 5, 8, skin);
        pxRect(pw, w, h, 39, 14, 6, 2, hair);
        pxPixel(pw, w, h, 40, 16, hair);
        pxPixel(pw, w, h, 44, 16, hair);

        pxRect(pw, w, h, 42, 17, 2, 1, hair);

        pxRect(pw, w, h, 41, 19, 4, 3, maskWhite);
        pxRect(pw, w, h, 41, 22, 4, 1, maskShade);
        pxPixel(pw, w, h, 40, 20, maskShade);

        return img;
    }

    private static WritableImage buildMinhFrontSprite() {
        int w = 34;
        int h = 50;
        WritableImage img = new WritableImage(w, h);
        PixelWriter pw = img.getPixelWriter();

        Color outline   = Color.web("#18181B");
        Color hoodDark  = Color.web("#991B1B");
        Color hoodMid   = Color.web("#DC2626");
        Color hoodLight = Color.web("#EF4444");
        Color hoodInner = Color.web("#3B0A0A");

        Color hair      = Color.web("#0F172A");
        Color hairShade = Color.web("#1E293B");
        Color skin      = Color.web("#FDE68A");
        Color skinShade = Color.web("#F59E0B");
        Color maskWhite = Color.web("#F8FAFC");
        Color maskShade = Color.web("#CBD5E1");

        Color bagOut    = Color.web("#090D16");
        Color bagDark   = Color.web("#1E293B");

        Color pantsDark = Color.web("#27272A");
        Color pantsMid  = Color.web("#3F3F46");
        Color shoeWhite = Color.web("#F8FAFC");
        Color shoeSole  = Color.web("#94A3B8");

        pxRect(pw, w, h, 10, 2, 14, 1, outline);
        pxRect(pw, w, h, 8, 3, 18, 16, outline);
        pxRect(pw, w, h, 7, 6, 20, 11, outline);
        pxRect(pw, w, h, 9, 4, 16, 14, hoodMid);
        pxRect(pw, w, h, 11, 3, 12, 2, hoodLight);
        pxRect(pw, w, h, 8, 7, 2, 9, hoodDark);
        pxRect(pw, w, h, 24, 7, 2, 9, hoodDark);
        pxRect(pw, w, h, 9, 16, 16, 2, hoodDark);

        pxRect(pw, w, h, 10, 6, 14, 11, hoodInner);
        pxRect(pw, w, h, 11, 7, 12, 9, skin);
        pxPixel(pw, w, h, 11, 11, skinShade);
        pxPixel(pw, w, h, 22, 11, skinShade);

        pxRect(pw, w, h, 11, 6, 12, 3, hair);
        pxPixel(pw, w, h, 13, 6, hairShade);
        pxPixel(pw, w, h, 19, 6, hairShade);
        pxPixel(pw, w, h, 12, 9, hair);
        pxPixel(pw, w, h, 15, 9, hair);
        pxPixel(pw, w, h, 18, 9, hair);
        pxPixel(pw, w, h, 21, 9, hair);

        pxRect(pw, w, h, 12, 10, 2, 2, hair);
        pxPixel(pw, w, h, 12, 10, Color.WHITE);
        pxRect(pw, w, h, 20, 10, 2, 2, hair);
        pxPixel(pw, w, h, 20, 10, Color.WHITE);

        pxRect(pw, w, h, 12, 12, 10, 4, maskWhite);
        pxRect(pw, w, h, 13, 15, 8, 1, maskShade);
        pxPixel(pw, w, h, 11, 13, maskShade);
        pxPixel(pw, w, h, 22, 13, maskShade);

        pxRect(pw, w, h, 9, 19, 16, 18, outline);
        pxRect(pw, w, h, 10, 20, 14, 16, hoodMid);
        pxRect(pw, w, h, 10, 34, 14, 2, hoodDark);

        pxRect(pw, w, h, 10, 20, 2, 10, bagOut);
        pxRect(pw, w, h, 22, 20, 2, 10, bagOut);
        pxPixel(pw, w, h, 11, 21, bagDark);
        pxPixel(pw, w, h, 22, 21, bagDark);

        pxRect(pw, w, h, 16, 19, 2, 16, maskWhite);
        pxRect(pw, w, h, 15, 19, 1, 2, maskShade);
        pxRect(pw, w, h, 18, 19, 1, 2, maskShade);

        pxPixel(pw, w, h, 19, 24, Color.WHITE);
        pxPixel(pw, w, h, 21, 24, Color.WHITE);
        pxRect(pw, w, h, 19, 25, 3, 1, Color.WHITE);
        pxPixel(pw, w, h, 19, 26, Color.WHITE);
        pxPixel(pw, w, h, 21, 26, Color.WHITE);

        pxRect(pw, w, h, 5, 20, 5, 14, outline);
        pxRect(pw, w, h, 6, 21, 3, 12, hoodMid);
        pxRect(pw, w, h, 6, 32, 3, 1, hoodDark);
        pxRect(pw, w, h, 6, 34, 3, 3, outline);
        pxRect(pw, w, h, 7, 34, 2, 2, skin);

        pxRect(pw, w, h, 24, 20, 5, 14, outline);
        pxRect(pw, w, h, 25, 21, 3, 12, hoodMid);
        pxRect(pw, w, h, 25, 32, 3, 1, hoodDark);
        pxRect(pw, w, h, 26, 25, 2, 3, Color.WHITE);
        pxRect(pw, w, h, 25, 34, 3, 3, outline);
        pxRect(pw, w, h, 25, 34, 2, 2, skin);

        pxRect(pw, w, h, 9, 36, 16, 11, outline);
        pxRect(pw, w, h, 10, 37, 6, 9, pantsMid);
        pxRect(pw, w, h, 18, 37, 6, 9, pantsMid);
        pxRect(pw, w, h, 16, 39, 2, 8, outline);
        pxRect(pw, w, h, 11, 38, 2, 7, pantsDark);
        pxRect(pw, w, h, 21, 38, 2, 7, pantsDark);

        pxRect(pw, w, h, 8, 46, 8, 4, outline);
        pxRect(pw, w, h, 9, 47, 6, 2, shoeWhite);
        pxRect(pw, w, h, 9, 48, 6, 1, shoeSole);
        pxPixel(pw, w, h, 12, 47, pantsDark);

        pxRect(pw, w, h, 18, 46, 8, 4, outline);
        pxRect(pw, w, h, 19, 47, 6, 2, shoeWhite);
        pxRect(pw, w, h, 19, 48, 6, 1, shoeSole);
        pxPixel(pw, w, h, 21, 47, pantsDark);

        return img;
    }

    private static WritableImage buildAdvisorSprite(boolean facingRight) {
        WritableImage leftImg = buildAdvisorLeftRaw();
        return facingRight ? flipHorizontal(leftImg) : leftImg;
    }

    private static WritableImage buildAdvisorLeftRaw() {
        int w = 34;
        int h = 50;
        WritableImage img = new WritableImage(w, h);
        PixelWriter pw = img.getPixelWriter();

        Color outline   = Color.web("#18181B");
        Color hair      = Color.web("#1E293B");
        Color hairGray  = Color.web("#64748B");
        Color skin      = Color.web("#FDE68A");
        Color skinShade = Color.web("#F59E0B");
        Color suitDark  = Color.web("#172554");
        Color suitMid   = Color.web("#1E3A8A");
        Color shirt     = Color.web("#F8FAFC");
        Color tieRed    = Color.web("#DC2626");
        Color folderYel = Color.web("#FACC15");
        Color folderOut = Color.web("#CA8A04");
        Color pants     = Color.web("#1E293B");
        Color shoe      = Color.web("#090D16");

        pxRect(pw, w, h, 11, 2, 13, 1, outline);
        pxRect(pw, w, h, 9, 3, 17, 15, outline);
        pxRect(pw, w, h, 10, 4, 15, 4, hair);
        pxPixel(pw, w, h, 22, 5, hairGray);
        pxPixel(pw, w, h, 23, 7, hairGray);
        pxRect(pw, w, h, 10, 8, 12, 9, skin);
        pxRect(pw, w, h, 22, 6, 3, 11, hair);
        pxPixel(pw, w, h, 17, 11, skinShade);

        pxRect(pw, w, h, 11, 9, 2, 3, outline);
        pxPixel(pw, w, h, 11, 9, Color.WHITE);
        pxRect(pw, w, h, 10, 9, 4, 1, outline);
        pxRect(pw, w, h, 10, 12, 4, 1, outline);
        pxRect(pw, w, h, 14, 10, 3, 1, outline);

        pxRect(pw, w, h, 10, 18, 15, 19, outline);
        pxRect(pw, w, h, 11, 19, 13, 17, suitMid);
        pxRect(pw, w, h, 20, 19, 4, 17, suitDark);
        pxRect(pw, w, h, 11, 19, 5, 8, shirt);
        pxRect(pw, w, h, 12, 20, 2, 7, tieRed);

        pxRect(pw, w, h, 14, 21, 6, 12, outline);
        pxRect(pw, w, h, 15, 22, 4, 10, suitMid);
        pxRect(pw, w, h, 8, 28, 8, 10, outline);
        pxRect(pw, w, h, 9, 29, 6, 8, folderYel);
        pxRect(pw, w, h, 9, 35, 6, 2, folderOut);

        pxRect(pw, w, h, 11, 37, 12, 10, outline);
        pxRect(pw, w, h, 12, 38, 4, 8, pants);
        pxRect(pw, w, h, 18, 38, 4, 8, pants);
        pxRect(pw, w, h, 10, 46, 13, 4, outline);
        pxRect(pw, w, h, 11, 47, 11, 2, shoe);

        return img;
    }

    private static WritableImage buildMinhSideSprite(boolean sitting) {
        int w = 34;
        int h = 50;
        WritableImage img = new WritableImage(w, h);
        PixelWriter pw = img.getPixelWriter();

        Color outline   = Color.web("#18181B");
        Color hoodDark  = Color.web("#991B1B");
        Color hoodMid   = Color.web("#DC2626");
        Color hoodLight = Color.web("#EF4444");
        Color hoodInner = Color.web("#3B0A0A");

        Color hair      = Color.web("#0F172A");
        Color skin      = Color.web("#FDE68A");
        Color skinShade = Color.web("#F59E0B");
        Color maskWhite = Color.web("#F8FAFC");
        Color maskShade = Color.web("#CBD5E1");

        Color bagOut    = Color.web("#090D16");
        Color bagDark   = Color.web("#1E293B");
        Color bagMid    = Color.web("#334155");

        Color pantsDark = Color.web("#27272A");
        Color pantsMid  = Color.web("#3F3F46");
        Color shoeWhite = Color.web("#F8FAFC");
        Color shoeSole  = Color.web("#94A3B8");

        pxRect(pw, w, h, 3, 21, 8, 17, bagOut);
        pxRect(pw, w, h, 4, 22, 6, 15, bagDark);
        pxRect(pw, w, h, 4, 23, 2, 12, bagMid);
        pxRect(pw, w, h, 5, 20, 4, 1, bagDark);

        pxRect(pw, w, h, 10, 2, 14, 1, outline);
        pxRect(pw, w, h, 8, 3, 18, 16, outline);
        pxRect(pw, w, h, 7, 6, 20, 11, outline);
        pxRect(pw, w, h, 9, 4, 16, 14, hoodMid);
        pxRect(pw, w, h, 11, 3, 12, 2, hoodLight);
        pxRect(pw, w, h, 8, 7, 4, 10, hoodDark);
        pxRect(pw, w, h, 9, 16, 15, 2, hoodDark);

        pxRect(pw, w, h, 16, 6, 10, 11, hoodInner);
        pxRect(pw, w, h, 17, 7, 8, 9, skin);
        pxPixel(pw, w, h, 17, 11, skinShade);

        pxRect(pw, w, h, 16, 6, 9, 3, hair);
        pxPixel(pw, w, h, 18, 9, hair);
        pxPixel(pw, w, h, 21, 9, hair);
        pxPixel(pw, w, h, 24, 9, hair);

        pxRect(pw, w, h, 22, 9, 2, 3, hair);
        pxPixel(pw, w, h, 22, 9, Color.WHITE);

        pxRect(pw, w, h, 19, 12, 6, 4, maskWhite);
        pxRect(pw, w, h, 19, 15, 6, 1, maskShade);
        pxPixel(pw, w, h, 18, 12, maskShade);

        pxRect(pw, w, h, 10, 19, 15, 19, outline);
        pxRect(pw, w, h, 11, 20, 13, 17, hoodMid);
        pxRect(pw, w, h, 11, 35, 13, 2, hoodDark);
        pxRect(pw, w, h, 11, 20, 2, 11, bagOut);
        pxPixel(pw, w, h, 21, 24, Color.WHITE);
        pxPixel(pw, w, h, 23, 24, Color.WHITE);
        pxRect(pw, w, h, 21, 25, 3, 1, Color.WHITE);

        pxRect(pw, w, h, 13, 21, 6, 14, outline);
        pxRect(pw, w, h, 14, 22, 4, 12, hoodMid);
        pxRect(pw, w, h, 15, 20, 2, 2, Color.WHITE);
        pxRect(pw, w, h, 14, 25, 4, 4, Color.WHITE);
        pxRect(pw, w, h, 15, 26, 2, 2, hoodMid);
        pxRect(pw, w, h, 14, 34, 4, 3, outline);
        pxRect(pw, w, h, 15, 34, 2, 2, skin);

        if (sitting) {
            pxRect(pw, w, h, 11, 37, 16, 6, outline);
            pxRect(pw, w, h, 12, 38, 14, 4, pantsMid);
            pxRect(pw, w, h, 21, 41, 6, 7, outline);
            pxRect(pw, w, h, 22, 41, 4, 6, pantsMid);
            pxRect(pw, w, h, 21, 47, 8, 3, outline);
            pxRect(pw, w, h, 22, 47, 6, 2, shoeWhite);
            pxRect(pw, w, h, 22, 49, 6, 1, shoeSole);
        } else {
            pxRect(pw, w, h, 12, 37, 11, 10, outline);
            pxRect(pw, w, h, 13, 38, 4, 8, pantsDark);
            pxRect(pw, w, h, 18, 38, 4, 8, pantsMid);
            pxRect(pw, w, h, 12, 46, 13, 4, outline);
            pxRect(pw, w, h, 13, 47, 11, 2, shoeWhite);
            pxRect(pw, w, h, 13, 48, 11, 1, shoeSole);
        }

        return img;
    }

    private static WritableImage buildMinhBackSprite() {
        int w = 32;
        int h = 50;
        WritableImage img = new WritableImage(w, h);
        PixelWriter pw = img.getPixelWriter();

        Color outline   = Color.web("#18181B");
        Color hoodDark  = Color.web("#991B1B");
        Color hoodMid   = Color.web("#DC2626");
        Color hoodLight = Color.web("#EF4444");

        Color skin      = Color.web("#FDE68A");
        Color bagOut    = Color.web("#090D16");
        Color bagDark   = Color.web("#1E293B");
        Color bagMid    = Color.web("#334155");

        Color pantsDark = Color.web("#27272A");
        Color pantsMid  = Color.web("#3F3F46");
        Color shoeWhite = Color.web("#F8FAFC");
        Color shoeSole  = Color.web("#94A3B8");

        pxRect(pw, w, h, 9, 2, 14, 1, outline);
        pxRect(pw, w, h, 7, 3, 18, 16, outline);
        pxRect(pw, w, h, 6, 6, 20, 11, outline);
        pxRect(pw, w, h, 8, 4, 16, 14, hoodMid);
        pxRect(pw, w, h, 10, 4, 12, 4, hoodLight);
        pxRect(pw, w, h, 9, 15, 14, 3, hoodDark);
        pxRect(pw, w, h, 12, 13, 8, 1, hoodDark);

        pxRect(pw, w, h, 5, 20, 22, 17, outline);
        pxRect(pw, w, h, 6, 21, 20, 15, hoodMid);
        pxRect(pw, w, h, 7, 34, 18, 2, hoodDark);
        pxRect(pw, w, h, 7, 20, 2, 3, Color.WHITE);
        pxRect(pw, w, h, 23, 20, 2, 3, Color.WHITE);
        pxRect(pw, w, h, 5, 35, 3, 3, outline);
        pxPixel(pw, w, h, 6, 36, skin);
        pxRect(pw, w, h, 24, 35, 3, 3, outline);
        pxPixel(pw, w, h, 25, 36, skin);

        pxRect(pw, w, h, 14, 18, 4, 2, bagOut);
        pxRect(pw, w, h, 8, 19, 2, 5, bagOut);
        pxRect(pw, w, h, 22, 19, 2, 5, bagOut);
        pxRect(pw, w, h, 9, 20, 14, 15, bagOut);
        pxRect(pw, w, h, 10, 21, 12, 13, bagDark);
        pxRect(pw, w, h, 11, 22, 10, 4, bagMid);
        pxRect(pw, w, h, 11, 28, 10, 5, bagMid);

        pxRect(pw, w, h, 8, 36, 16, 11, outline);
        pxRect(pw, w, h, 9, 37, 6, 9, pantsMid);
        pxRect(pw, w, h, 17, 37, 6, 9, pantsMid);
        pxRect(pw, w, h, 15, 39, 2, 8, outline);
        pxRect(pw, w, h, 10, 38, 2, 7, pantsDark);
        pxRect(pw, w, h, 20, 38, 2, 7, pantsDark);

        pxRect(pw, w, h, 8, 46, 7, 4, outline);
        pxRect(pw, w, h, 9, 47, 5, 2, shoeWhite);
        pxRect(pw, w, h, 9, 48, 5, 1, shoeSole);

        pxRect(pw, w, h, 17, 46, 7, 4, outline);
        pxRect(pw, w, h, 18, 47, 5, 2, shoeWhite);
        pxRect(pw, w, h, 18, 48, 5, 1, shoeSole);

        return img;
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

    private static void pxPixel(PixelWriter pw, int maxW, int maxH, int x, int y, Color c) {
        if (x >= 0 && y >= 0 && x < maxW && y < maxH) {
            pw.setColor(x, y, c);
        }
    }

    // =========================================================================
    // CÁC HÀM VẼ KIẾN TRÚC & HIỆU ỨNG PHỤ TRỢ
    // =========================================================================
    private static Color rgba(int r, int g, int b, double alpha) {
        double clamped = Math.max(0.0, Math.min(1.0, alpha));
        return Color.rgb(r, g, b, clamped);
    }

    private static double frac01(double value) {
        double mod = value % 1.0;
        return mod < 0.0 ? mod + 1.0 : mod;
    }

    private static void drawCleanNightWindow(GraphicsContext gc, double x, double y, double w, double h) {
        LinearGradient glassGrad = new LinearGradient(0, y, 0, y + h, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#070C18")),
                new Stop(1.0, Color.web("#111827")));
        gc.setFill(glassGrad);
        gc.fillRect(x, y, w, h);

        gc.setFill(Color.web("#1E293B"));
        gc.fillRect(x + 4, y + h * 0.68, w * 0.34, h * 0.30);
        gc.fillRect(x + w * 0.54, y + h * 0.62, w * 0.38, h * 0.36);

        gc.setStroke(rgba(226, 232, 240, 0.14));
        gc.setLineWidth(3.0);
        gc.strokeLine(x + w * 0.16, y + h * 0.82, x + w * 0.38, y + h * 0.18);
        gc.strokeLine(x + w * 0.62, y + h * 0.82, x + w * 0.84, y + h * 0.18);

        gc.setFill(Color.web("#FEF08A"));
        gc.fillOval(x + w * 0.24, y + h * 0.22, 2.2, 2.2);
        gc.fillOval(x + w * 0.72, y + h * 0.18, 2.2, 2.2);

        gc.setStroke(Color.web("#CBD5E1"));
        gc.setLineWidth(4.0);
        gc.strokeRect(x, y, w, h);
        gc.setLineWidth(3.0);
        gc.strokeLine(x + w * 0.5, y, x + w * 0.5, y + h);
        gc.strokeLine(x, y + h * 0.5, x + w, y + h * 0.5);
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

    private static void drawStadiumFloodlightTower(GraphicsContext gc, double x, double groundY, double height) {
        double topY = groundY - height;
        RadialGradient floodGlow = new RadialGradient(0, 0, x, topY, 64, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, rgba(224, 242, 254, 0.38)),
                new Stop(0.55, rgba(186, 230, 253, 0.12)),
                new Stop(1.0, Color.TRANSPARENT));
        gc.setFill(floodGlow);
        gc.fillOval(x - 64, topY - 40, 128, 96);

        gc.setStroke(Color.web("#475569"));
        gc.setLineWidth(2.6);
        gc.strokeLine(x - 5, groundY, x - 2, topY + 14);
        gc.strokeLine(x + 5, groundY, x + 2, topY + 14);
        gc.setLineWidth(1.4);
        for (double py = groundY - 14; py > topY + 16; py -= 16) {
            gc.strokeLine(x - 4, py, x + 4, py - 8);
            gc.strokeLine(x + 4, py - 8, x - 3, py - 16);
        }

        gc.setFill(Color.web("#1E293B"));
        gc.fillRect(x - 18, topY, 36, 15);
        gc.setFill(Color.web("#E0F2FE"));
        for (int r = 0; r < 2; r++) {
            for (int c = 0; c < 4; c++) {
                gc.fillRect(x - 15 + c * 8, topY + 2 + r * 6, 5, 4);
            }
        }
    }

    private static void drawCampusStreetLamp(GraphicsContext gc, double x, double groundY, double height) {
        double topY = groundY - height;
        RadialGradient lampGlow = new RadialGradient(0, 0, x, topY, 48, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, rgba(254, 240, 138, 0.55)),
                new Stop(0.5, rgba(253, 224, 71, 0.18)),
                new Stop(1.0, Color.TRANSPARENT));
        gc.setFill(lampGlow);
        gc.fillOval(x - 48, topY - 48, 96, 96);

        gc.setFill(Color.web("#334155"));
        gc.fillRect(x - 4, groundY - 12, 8, 12);
        gc.setFill(Color.web("#475569"));
        gc.fillRect(x - 2, topY + 8, 4, height - 20);

        gc.setFill(Color.web("#1E293B"));
        gc.fillPolygon(
                new double[]{x - 9, x + 9, x + 5, x - 5},
                new double[]{topY + 2, topY + 2, topY - 4, topY - 4},
                4
        );
        gc.setFill(Color.web("#FEF9C3"));
        gc.fillOval(x - 6, topY + 1, 12, 9);
    }

    private static void drawStoneBench(GraphicsContext gc, double x, double groundY) {
        gc.setFill(Color.web("#64748B"));
        gc.fillRect(x + 6, groundY - 12, 5, 12);
        gc.fillRect(x + 41, groundY - 12, 5, 12);
        gc.setFill(Color.web("#CBD5E1"));
        gc.fillRect(x, groundY - 15, 52, 4);
        gc.fillRect(x + 2, groundY - 26, 48, 6);
    }

    private static void drawRealisticTree(GraphicsContext gc, double centerX, double groundY, double scale) {
        gc.save();
        gc.translate(centerX, groundY);
        gc.scale(scale, scale);

        gc.setFill(Color.web("#3E2723"));
        gc.fillPolygon(
                new double[]{-11, 11, 6, -6},
                new double[]{0, 0, -68, -68},
                4
        );
        gc.setStroke(Color.web("#3E2723"));
        gc.setLineWidth(5.0);
        gc.strokeLine(0, -48, -26, -74);
        gc.strokeLine(0, -54, 28, -78);

        gc.setFill(Color.web("#064E3B"));
        gc.fillOval(-56, -124, 58, 48);
        gc.fillOval(-2, -126, 60, 50);
        gc.fillOval(-34, -146, 68, 54);

        gc.setFill(Color.web("#065F46"));
        gc.fillOval(-48, -118, 48, 38);
        gc.fillOval(2, -120, 48, 38);
        gc.fillOval(-28, -138, 56, 42);

        gc.setFill(Color.web("#047857"));
        gc.fillOval(-20, -136, 40, 22);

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
            double r = (i % 5 == 0) ? 2.2 : 1.5;
            gc.fillOval(sx, sy, r, r);
        }
    }

    private static void drawDiemFWraith(GraphicsContext gc, double cx, double cy, double scale, double t) {
        gc.save();
        gc.translate(cx, cy);
        gc.scale(scale, scale);

        double flap = Math.sin(t * 11.0) * 9.0;

        RadialGradient aura = new RadialGradient(0, 0, 0, 0, 46, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, rgba(239, 68, 68, 0.45)),
                new Stop(1.0, Color.TRANSPARENT));
        gc.setFill(aura);
        gc.fillOval(-46, -46, 92, 92);

        gc.setFill(Color.web("#7F1D1D"));
        gc.fillPolygon(
                new double[]{-18, -46, -34, -18},
                new double[]{-6, -18 + flap, 6 + flap * 0.5, 12},
                4
        );
        gc.fillPolygon(
                new double[]{18, 46, 34, 18},
                new double[]{-6, -18 + flap, 6 + flap * 0.5, 12},
                4
        );

        gc.setFill(Color.web("#F59E0B"));
        gc.fillPolygon(new double[]{-14, -8, -4}, new double[]{-20, -31, -20}, 3);
        gc.fillPolygon(new double[]{4, 8, 14}, new double[]{-20, -31, -20}, 3);

        LinearGradient bodyGrad = new LinearGradient(0, -22, 0, 22, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#EF4444")),
                new Stop(1.0, Color.web("#991B1B")));
        gc.setFill(bodyGrad);
        gc.fillRoundRect(-22, -22, 44, 44, 11, 11);
        gc.setStroke(Color.web("#FACC15"));
        gc.setLineWidth(2.0);
        gc.strokeRoundRect(-22, -22, 44, 44, 11, 11);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        gc.fillText("F", 0, 9);

        gc.restore();
    }

    private static void drawFloatingZeroPaper(GraphicsContext gc, double cx, double cy, double angleRad) {
        gc.save();
        gc.translate(cx, cy);
        gc.rotate(Math.toDegrees(angleRad));

        gc.setFill(Color.web("#FFFBEB"));
        gc.fillRoundRect(-16, -20, 32, 40, 4, 4);
        gc.setStroke(Color.web("#DC2626"));
        gc.setLineWidth(1.8);
        gc.strokeRoundRect(-16, -20, 32, 40, 4, 4);

        gc.setStroke(Color.web("#CBD5E1"));
        gc.setLineWidth(1.2);
        gc.strokeLine(-10, -11, 10, -11);
        gc.strokeLine(-10, 12, 10, 12);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Color.web("#DC2626"));
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        gc.fillText("0đ", 0, 5);

        gc.restore();
    }
}