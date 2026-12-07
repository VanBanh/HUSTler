package org.example.hustler.graphics;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

/**
 * Lớp vẽ hiệu ứng thời tiết, ánh sáng và tâm trạng theo từng năm học cho
 * cốt truyện "HUSTler: Học Kỳ Cuối (The Last Semester)".
 */
public final class AmbientWeatherRenderer {

    private static final double W = 1280.0;
    private static final double H = 720.0;

    private static final String[] CODE_ERROR_FRAGMENTS = {
            "NullPointerException",
            "while (true) { doubt(); }",
            "BUILD FAILED",
            "0.0 / 10",
            "StackOverflowError",
            "DEADLINE EXCEEDED",
            "ERROR: LOST_MOTIVATION"
    };

    private AmbientWeatherRenderer() {
    }

    public static void render(GraphicsContext gc, String roomId, double animTime, boolean dawnEndingMoment) {
        if (gc == null || roomId == null) return;

        gc.save();
        try {
            if (dawnEndingMoment) {
                renderGoldenDawnPromise(gc, animTime);
                return;
            }

            switch (roomId) {
                case "cantin_d3", "giang_duong_d3" -> renderWarmMorningMotes(gc, animTime);
                case "cong_parabol" -> renderAutumnLeavesAndSun(gc, animTime);
                case "thu_vien_tqb", "phong_may_lab" -> renderMidnightLibraryGlow(gc, animTime);
                case "stadium_hust" -> renderNightRainStorm(gc, animTime);
                case "ktx_me_cung" -> renderKtxDoubtAtmosphere(gc, animTime);
                case "khuon_vien_c1", "phong_nghien_cuu" -> renderWarmAfternoonAwakening(gc, animTime);
                case "giang_duong_b1", "toa_nha_b1" -> renderFinalSemesterGoldenHall(gc, animTime);
                case "hanh_lang_tot_nghiep" -> renderGoldenDawnPromise(gc, animTime);
                default -> renderWarmMorningMotes(gc, animTime);
            }
        } finally {
            gc.restore();
        }
    }

    /** Năm 1A (Căn tin D3): Nắng sáng ấm áp, hạt bụi sáng nhẹ. */
    private static void renderWarmMorningMotes(GraphicsContext gc, double t) {
        gc.setFill(Color.rgb(254, 240, 138, 0.06));
        gc.fillRect(0, 0, W, H);

        for (int i = 0; i < 18; i++) {
            double x = ((i * 83.0 + t * (10.0 + (i % 4) * 3.0)) % (W + 40.0)) - 20.0;
            double y = 70.0 + ((i * 59.0) % 480.0) + Math.sin(t * 1.4 + i) * 14.0;
            double r = 2.0 + (i % 3);
            gc.setFill(Color.rgb(254, 249, 195, 0.28 + 0.16 * Math.sin(t * 2.0 + i)));
            gc.fillOval(x, y, r, r);
        }
    }

    /** Năm 1B (Cổng Parabol): Ánh nắng mùa thu rực rỡ & lá vàng rơi chậm. */
    private static void renderAutumnLeavesAndSun(GraphicsContext gc, double t) {
        LinearGradient sunShaft = new LinearGradient(0, 0, 0.45, 1.0, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.rgb(254, 240, 138, 0.14)),
                new Stop(0.55, Color.rgb(251, 191, 36, 0.05)),
                new Stop(1.0, Color.TRANSPARENT));
        gc.setFill(sunShaft);
        gc.fillRect(0, 0, W, H);

        for (int i = 0; i < 16; i++) {
            double speedY = 24.0 + (i % 5) * 8.0;
            double y = ((i * 67.0 + t * speedY) % (H + 30.0)) - 15.0;
            double x = ((i * 113.0 + t * 18.0 + Math.sin(t * 1.7 + i) * 36.0) % (W + 40.0)) - 20.0;
            if (x < -20) x += W + 40;
            gc.save();
            gc.translate(x, y);
            gc.rotate(Math.sin(t * 2.2 + i) * 35.0);
            gc.setFill((i % 2 == 0) ? Color.rgb(251, 191, 36, 0.58) : Color.rgb(249, 115, 22, 0.52));
            gc.fillOval(-5, -2.5, 10, 5);
            gc.restore();
        }
    }

    /** Năm 2 (Thư viện TQB 23:30): Tông xanh đêm lạnh, áp lực thi cử. */
    private static void renderMidnightLibraryGlow(GraphicsContext gc, double t) {
        gc.setFill(Color.rgb(15, 23, 66, 0.16));
        gc.fillRect(0, 0, W, H);

        for (int i = 0; i < 22; i++) {
            double x = ((i * 71.0 + Math.sin(t * 0.7 + i) * 18.0) % W + W) % W;
            double y = ((i * 47.0 - t * 14.0) % H + H) % H;
            double alpha = 0.22 + 0.18 * Math.sin(t * 2.5 + i);
            gc.setFill(Color.rgb(125, 211, 252, alpha));
            gc.fillRect(x, y, 2.5, 2.5);
        }
        renderVignette(gc, Color.rgb(8, 15, 38, 0.32));
    }

    /** Năm 3A (Sân vận động đêm mưa): Mưa rơi chéo + chớp nhẹ + vignette lạnh. */
    private static void renderNightRainStorm(GraphicsContext gc, double t) {
        gc.setFill(Color.rgb(12, 20, 44, 0.28));
        gc.fillRect(0, 0, W, H);

        // Chớp nhẹ theo chu kỳ thưa
        double flashCycle = t % 9.5;
        if ((flashCycle > 0.0 && flashCycle < 0.12) || (flashCycle > 0.18 && flashCycle < 0.25)) {
            gc.setFill(Color.rgb(226, 232, 240, 0.18));
            gc.fillRect(0, 0, W, H);
        }

        // Hạt mưa rơi chéo
        gc.setStroke(Color.rgb(148, 197, 255, 0.42));
        gc.setLineWidth(1.4);
        for (int i = 0; i < 95; i++) {
            double speed = 540.0 + (i % 5) * 75.0;
            double rx = ((i * 37.0 - t * 145.0) % (W + 120.0) + (W + 120.0)) % (W + 120.0) - 60.0;
            double ry = ((i * 53.0 + t * speed) % (H + 80.0)) - 40.0;
            double len = 14.0 + (i % 4) * 4.0;
            gc.strokeLine(rx, ry, rx - len * 0.28, ry + len);
        }

        renderVignette(gc, Color.rgb(4, 9, 24, 0.46));
    }

    /** Năm 3B (Phòng KTX u ám): Mê cung code lỗi & áp lực bản ngã. */
    private static void renderKtxDoubtAtmosphere(GraphicsContext gc, double t) {
        double pulse = 0.20 + 0.06 * Math.sin(t * 2.2);
        gc.setFill(Color.rgb(24, 12, 42, pulse));
        gc.fillRect(0, 0, W, H);

        gc.setTextAlign(TextAlignment.LEFT);
        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 12));
        for (int i = 0; i < CODE_ERROR_FRAGMENTS.length; i++) {
            double fx = 80.0 + ((i * 185.0 + Math.sin(t * 0.6 + i) * 28.0) % (W - 240.0));
            double fy = ((i * 115.0 - t * (16.0 + (i % 3) * 6.0)) % (H - 120.0) + (H - 120.0)) % (H - 120.0) + 50.0;
            double alpha = 0.14 + 0.10 * Math.sin(t * 2.8 + i * 1.3);
            gc.setFill(Color.rgb(248, 113, 113, alpha));
            gc.fillText(CODE_ERROR_FRAGMENTS[i], fx, fy);
        }

        renderVignette(gc, Color.rgb(18, 6, 26, 0.52));
    }

    /** Năm 4 (Khuôn viên C1): Nắng chiều ấm dần lên — thức tỉnh & hồi sinh. */
    private static void renderWarmAfternoonAwakening(GraphicsContext gc, double t) {
        LinearGradient sunset = new LinearGradient(0, 0, 1.0, 0.85, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.rgb(251, 146, 60, 0.14)),
                new Stop(0.6, Color.rgb(253, 224, 71, 0.06)),
                new Stop(1.0, Color.TRANSPARENT));
        gc.setFill(sunset);
        gc.fillRect(0, 0, W, H);

        for (int i = 0; i < 20; i++) {
            double x = ((i * 79.0 + Math.sin(t + i) * 22.0) % W + W) % W;
            double y = ((H - ((t * (22.0 + (i % 4) * 7.0) + i * 43.0) % H)) % H + H) % H;
            gc.setFill(Color.rgb(253, 186, 116, 0.38));
            gc.fillOval(x, y, 3.2, 3.2);
        }
    }

    /** Năm 5 (Tòa nhà B1): Ánh sáng vàng rực rỡ qua cửa sổ hội trường bảo vệ. */
    private static void renderFinalSemesterGoldenHall(GraphicsContext gc, double t) {
        LinearGradient rays = new LinearGradient(0.15, 0, 0.75, 1.0, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.rgb(253, 224, 71, 0.16)),
                new Stop(0.5, Color.rgb(245, 158, 11, 0.07)),
                new Stop(1.0, Color.TRANSPARENT));
        gc.setFill(rays);
        gc.fillRect(0, 0, W, H);

        for (int i = 0; i < 28; i++) {
            double x = ((i * 57.0 + Math.sin(t * 1.1 + i) * 20.0) % W + W) % W;
            double y = ((H - ((t * (26.0 + (i % 5) * 6.0) + i * 31.0) % H)) % H + H) % H;
            double r = 2.2 + (i % 3) * 0.9;
            gc.setFill(Color.rgb(254, 240, 138, 0.44 + 0.20 * Math.sin(t * 3.0 + i)));
            gc.fillOval(x, y, r, r);
        }
    }

    /** Khoảnh khắc 1% HP gặp lại Khôi 18 tuổi: Ánh bình minh vàng thuần khiết. */
    private static void renderGoldenDawnPromise(GraphicsContext gc, double t) {
        RadialGradient dawn = new RadialGradient(
                0, 0, W * 0.5, H * 0.42, 680, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.rgb(254, 249, 195, 0.36 + 0.06 * Math.sin(t * 2.0))),
                new Stop(0.55, Color.rgb(253, 224, 71, 0.18)),
                new Stop(1.0, Color.rgb(15, 23, 42, 0.25))
        );
        gc.setFill(dawn);
        gc.fillRect(0, 0, W, H);

        for (int i = 0; i < 42; i++) {
            double x = ((i * 39.0 + Math.sin(t * 0.9 + i) * 28.0) % W + W) % W;
            double y = ((H - ((t * (32.0 + (i % 5) * 9.0) + i * 29.0) % H)) % H + H) % H;
            double r = 2.5 + (i % 3);
            gc.setFill(Color.rgb(255, 251, 235, 0.58 + 0.22 * Math.sin(t * 2.6 + i)));
            gc.fillOval(x, y, r, r);
        }
    }

    private static void renderVignette(GraphicsContext gc, Color edgeColor) {
        RadialGradient vignette = new RadialGradient(
                0, 0, W * 0.5, H * 0.5, 760, false, CycleMethod.NO_CYCLE,
                new Stop(0.62, Color.TRANSPARENT),
                new Stop(1.0, edgeColor)
        );
        gc.setFill(vignette);
        gc.fillRect(0, 0, W, H);
    }
}
