package org.example.hustler.state;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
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

import java.util.ArrayList;
import java.util.List;

public class IntroStoryState implements GameState {

    private static class StorySlide {
        final String timeTag;
        final String eventTag;
        final String locationTag;
        final String title;
        final String narrative;

        StorySlide(String timeTag, String eventTag, String locationTag, String title, String narrative) {
            this.timeTag = timeTag;
            this.eventTag = eventTag;
            this.locationTag = locationTag;
            this.title = title;
            this.narrative = narrative;
        }
    }

    private final GameStateManager gsm;
    private final GameState nextState;
    private final List<StorySlide> slides = new ArrayList<>();

    private static WritableImage minhSittingSprite;
    private static WritableImage minhStandingSprite;
    private static WritableImage minhBackSprite;

    private int currentIndex = 0;
    private double elapsedTime = 0.0;
    private double revealedChars = 0.0;

    private double skipBtnX, skipBtnY, skipBtnW, skipBtnH;

    public IntroStoryState(GameStateManager gsm, GameState nextState) {
        this.gsm = gsm;
        this.nextState = nextState;
        initSlides();
    }

    public IntroStoryState(GameStateManager gsm) {
        this(gsm, new PlayingDemoState(gsm));
    }

    private void initSlides() {
        slides.clear();
        slides.add(new StorySlide(
                "23:45",
                "ĐÊM TRƯỚC KỲ THI CUỐI KỲ",
                "CĂN TIN KHU D3",
                "ÁNH ĐÈN MUỘN Ở BÁCH KHOA",
                "Gần nửa đêm, khu giảng đường Đại học Bách Khoa Hà Nội đã tắt đèn gần hết. Chỉ còn Minh — sinh viên năm hai — vẫn ngồi bên góc bàn Căn tin D3 cặm cụi ôn lại đống đề cương Cấu trúc dữ liệu & Giải thuật trước giờ thi sáng mai."
        ));
        slides.add(new StorySlide(
                "00:00",
                "CƠN ĐỊA CHẤN BẤT NGỜ",
                "CỔNG PARABOL • ĐƯỜNG GIẢI PHÓNG",
                "CÁNH CỔNG BỊ PHONG ẤN",
                "Đúng thời khắc giao ngày, một tiếng rung trầm đục dội lên từ sâu trong khuôn viên trường. Một luồng chấn động đỏ thẫm lan tới Cổng Parabol, khóa chặt cánh cổng và cắt đứt mọi lối ra đường Giải Phóng."
        ));
        slides.add(new StorySlide(
                "00:05",
                "BIẾN CỐ GIỮA ĐÊM",
                "THƯ VIỆN TẠ QUANG BỬU",
                "BÓNG MA ĐIỂM F TRỖI DẬY",
                "Giữa màn đêm tĩnh mịch, nỗi ám ảnh thi cử bỗng mang hình hài thực thể: những bóng ma Điểm F đỏ rực và từng xấp bài thi 0 điểm lơ lửng chặn kín mọi ngả đường trước Thư viện Tạ Quang Bửu."
        ));
        slides.add(new StorySlide(
                "00:12",
                "BÓNG TỐI BAO TRÙM",
                "SÂN VẬN ĐỘNG BÁCH KHOA",
                "SÂN VẬN ĐỘNG TRONG ĐÊM",
                "Trên khu vực Sân vận động Bách Khoa, mặt cỏ và đường chạy điền kinh chìm trong bóng tối cùng những bóng ma Điểm F lảng vảng. Ánh đèn pha cao áp hắt xuống khán đài vắng lặng, phủ lên cả khu sân bãi bầu không khí nặng nề, rờn rợn trước giờ thi."
        ));
        slides.add(new StorySlide(
                "00:20",
                "NGUỒN CƠN BIẾN CỐ",
                "TÒA NHÀ B1 • GIẢNG ĐƯỜNG",
                "ÁNH ĐÈN BẤT THƯỜNG Ở B1",
                "Từ phía sâu trong khuôn viên, tòa giảng đường B1 vẫn hắt ra những ô cửa sáng đèn vàng bất thường giữa đêm khuya. Mọi dấu hiệu kỳ lạ trong trường dường như đều bắt nguồn từ nơi này, trong khi thời khắc điểm thi buổi sáng đang mỗi lúc một đến gần."
        ));
    }

    @Override
    public void enter() {
        currentIndex = 0;
        revealedChars = 0.0;
        elapsedTime = 0.0;
    }

    @Override
    public void exit() {
    }

    @Override
    public void update(double deltaTime) {
        if (deltaTime > 0) {
            elapsedTime += deltaTime;
        }
        StorySlide current = slides.get(currentIndex);
        if (revealedChars < current.narrative.length()) {
            revealedChars = Math.min(current.narrative.length(), revealedChars + Math.max(0.0, deltaTime) * 55.0);
        }
    }

    @Override
    public void render(GraphicsContext gc) {
        double w = gc.getCanvas().getWidth();
        double h = gc.getCanvas().getHeight();

        // 1. Nền tối kẻ lưới kỹ thuật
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

        StorySlide slide = slides.get(currentIndex);
        double marginX = Math.max(36.0, w * 0.03);

        // 2. Thanh tiêu đề trên cùng
        double topY = 22.0;
        double topH = 40.0;
        skipBtnW = 168.0;
        skipBtnH = topH;
        skipBtnX = w - marginX - skipBtnW;
        skipBtnY = topY;

        double dotsTotalW = slides.size() * 24.0 - 10.0;
        double headerBoxW = Math.min(580.0, skipBtnX - marginX - dotsTotalW - 48.0);
        drawPixelFrame(gc, marginX, topY, headerBoxW, topH, Color.web("#141936"), Color.web("#DC2626"), Color.web("#FDE047"));

        gc.setTextAlign(TextAlignment.LEFT);
        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 13.5));
        gc.setFill(Color.web("#FACC15"));
        String headerLine = "◆  " + slide.timeTag + "   •   " + slide.eventTag + "   |   " + slide.locationTag;
        gc.fillText(headerLine, marginX + 16, topY + 25);

        // 5 ô tiến độ
        double dotsStartX = marginX + headerBoxW + 24.0;
        for (int i = 0; i < slides.size(); i++) {
            double dx = dotsStartX + i * 24.0;
            double dy = topY + 13.0;
            if (i == currentIndex) {
                gc.setFill(Color.web("#FACC15"));
                gc.fillRect(dx - 2, dy - 2, 16, 16);
            } else if (i < currentIndex) {
                gc.setFill(Color.web("#DC2626"));
                gc.fillRect(dx, dy, 12, 12);
            } else {
                gc.setFill(Color.web("#334155"));
                gc.fillRect(dx, dy, 12, 12);
            }
        }

        // Nút BỎ QUA [ESC] »
        drawPixelFrame(gc, skipBtnX, skipBtnY, skipBtnW, skipBtnH, Color.web("#111827"), Color.web("#64748B"), Color.web("#FDE047"));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 13));
        gc.setFill(Color.web("#E2E8F0"));
        gc.fillText("BỎ QUA [ESC]  »", skipBtnX + skipBtnW * 0.5, skipBtnY + 25);

        // 3. Khung minh họa trung tâm (luôn đảm bảo gc.restore() trong finally)
        double artW = Math.min(w - marginX * 2 - 140.0, 980.0);
        double artH = Math.max(260.0, h * 0.48);
        double artX = (w - artW) * 0.5;
        double artY = topY + topH + 24.0;

        drawPixelFrame(gc, artX - 4, artY - 4, artW + 8, artH + 8, Color.web("#050811"), Color.web("#F59E0B"), Color.web("#FEF08A"));

        gc.save();
        try {
            gc.beginPath();
            gc.rect(artX, artY, artW, artH);
            gc.clip();
            renderArtworkScene(gc, currentIndex, artX, artY, artW, artH, elapsedTime);
        } finally {
            gc.restore();
        }

        // 4. Hộp thoại dẫn truyện bên dưới
        double boxX = marginX + 70.0;
        double boxW = w - (marginX + 70.0) * 2;
        double boxY = artY + artH + 26.0;
        double boxH = Math.max(172.0, h - boxY - 22.0);

        drawPixelFrame(gc, boxX, boxY, boxW, boxH, Color.web("#0B101D"), Color.web("#DC2626"), Color.web("#FEF08A"));

        gc.setTextAlign(TextAlignment.LEFT);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 21));
        gc.setFill(Color.web("#FACC15"));
        gc.fillText(slide.title, boxX + 32.0, boxY + 34.0);

        gc.setStroke(Color.web("#1E293B"));
        gc.setLineWidth(1.5);
        gc.strokeLine(boxX + 32.0, boxY + 48.0, boxX + boxW - 32.0, boxY + 48.0);

        int visibleLen = Math.max(0, Math.min((int) Math.floor(revealedChars), slide.narrative.length()));
        String visibleText = slide.narrative.substring(0, visibleLen);
        gc.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 17));
        gc.setFill(Color.web("#F1F5F9"));
        drawWrappedText(gc, visibleText, boxX + 32.0, boxY + 78.0, boxW - 64.0, 27.0);

        gc.setTextAlign(TextAlignment.RIGHT);
        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 13));
        gc.setFill(Color.web("#FACC15"));
        String prompt = (currentIndex == slides.size() - 1)
                ? "Nhấn ENTER / SPACE để vào Bách Khoa  ▶"
                : "Nhấn ENTER / SPACE để tiếp tục  ▶";
        gc.fillText(prompt, boxX + boxW - 32.0, boxY + boxH - 16.0);
    }

    @Override
    public void handleKeyPressed(KeyEvent e) {
        KeyCode code = e.getCode();
        if (code == KeyCode.ESCAPE) {
            finishIntro();
            return;
        }
        if (code == KeyCode.ENTER || code == KeyCode.SPACE || code == KeyCode.RIGHT || code == KeyCode.D) {
            advanceSlide();
        } else if (code == KeyCode.LEFT || code == KeyCode.A) {
            if (currentIndex > 0) {
                currentIndex--;
                revealedChars = slides.get(currentIndex).narrative.length();
            }
        }
    }

    @Override
    public void handleMouseClicked(MouseEvent e) {
        double mx = e.getX();
        double my = e.getY();
        if (mx >= skipBtnX && mx <= skipBtnX + skipBtnW && my >= skipBtnY && my <= skipBtnY + skipBtnH) {
            finishIntro();
            return;
        }
        advanceSlide();
    }

    private void advanceSlide() {
        StorySlide current = slides.get(currentIndex);
        if (revealedChars < current.narrative.length()) {
            revealedChars = current.narrative.length();
            return;
        }
        if (currentIndex < slides.size() - 1) {
            currentIndex++;
            revealedChars = 0.0;
        } else {
            finishIntro();
        }
    }

    private void finishIntro() {
        gsm.setState(nextState);
    }

    private static Color rgba(int r, int g, int b, double alpha) {
        double clamped = Math.max(0.0, Math.min(1.0, alpha));
        return Color.rgb(r, g, b, clamped);
    }

    private static double frac01(double value) {
        double mod = value % 1.0;
        return mod < 0.0 ? mod + 1.0 : mod;
    }

    private void drawPixelFrame(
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

    private void drawWrappedText(GraphicsContext gc, String text, double x, double y, double maxWidth, double lineHeight) {
        if (text.isEmpty()) return;
        String[] words = text.split(" ");
        StringBuilder line = new StringBuilder();
        double curY = y;

        for (String word : words) {
            String test = line.length() == 0 ? word : line + " " + word;
            if (test.length() * 8.4 > maxWidth && line.length() > 0) {
                gc.fillText(line.toString(), x, curY);
                line = new StringBuilder(word);
                curY += lineHeight;
            } else {
                line = new StringBuilder(test);
            }
        }
        if (line.length() > 0) {
            gc.fillText(line.toString(), x, curY);
        }
    }

    // =========================================================================
    // ĐỒ HỌA MINH HỌA CHI TIẾT 5 CẢNH MỞ ĐẦU
    // =========================================================================
    private void renderArtworkScene(GraphicsContext gc, int index, double x, double y, double w, double h, double t) {
        switch (index) {
            case 0 -> renderScene01CanteenD3(gc, x, y, w, h);
            case 1 -> renderScene02ParabolGate(gc, x, y, w, h, t);
            case 2 -> renderScene03TaQuangBuuFWraiths(gc, x, y, w, h, t);
            case 3 -> renderScene04StadiumHust(gc, x, y, w, h, t);
            default -> renderScene05RoadToB1(gc, x, y, w, h, t);
        }
        RadialGradient vignette = new RadialGradient(
                0, 0, x + w * 0.5, y + h * 0.5, Math.max(w, h) * 0.72, false, CycleMethod.NO_CYCLE,
                new Stop(0.70, Color.TRANSPARENT),
                new Stop(1.0, rgba(3, 6, 14, 0.45))
        );
        gc.setFill(vignette);
        gc.fillRect(x, y, w, h);
    }

    // -------------------------------------------------------------------------
    // CẢNH 01: CĂN TIN D3 LÚC 23:45 — ÁNH ĐÈN MUỘN Ở BÁCH KHOA
    // -------------------------------------------------------------------------
    private void renderScene01CanteenD3(GraphicsContext gc, double x, double y, double w, double h) {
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

        // Bảng thực đơn điện tử trên tường trái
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
        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 11));
        gc.setFill(Color.web("#FBBF24"));
        gc.fillText("CĂN TIN D3 • THỰC ĐƠN ĐÊM", menuX + 10, menuY + 17);
        gc.setFill(Color.web("#38BDF8"));
        gc.fillText("Cơm sườn nướng   Trà đá", menuX + 10, menuY + 32);
        gc.setFill(Color.web("#F87171"));
        gc.fillText("Bánh mì chảo     Cà phê", menuX + 10, menuY + 46);

        // Kệ inox đựng bát đĩa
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

        // Quầy gỗ căn tin & tủ kính khay thức ăn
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

        // Bảng thông báo thi cử
        double boardX = x + w * 0.365;
        double boardY = y + h * 0.32;
        gc.setFill(Color.web("#78350F"));
        gc.fillRect(boardX, boardY, 96, 46);
        gc.setFill(Color.web("#FEF3C7"));
        gc.fillRect(boardX + 8, boardY + 7, 34, 24);
        gc.setFill(Color.web("#E0F2FE"));
        gc.fillRect(boardX + 50, boardY + 10, 38, 28);

        // Đồng hồ LED đỏ treo tường hiển thị 23:45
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

        // Bộ bàn ghế trống phía xa bên phải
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

        // Đèn thả trần & nón ánh sáng vàng ấm rọi xuống bàn học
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

        // Bàn gỗ Minh ngồi ôn bài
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

        // Ghế tựa sau lưng Minh
        double chairX = tableX - 38;
        gc.setFill(Color.web("#1E293B"));
        gc.fillRoundRect(chairX, tableY - 28, 9, 36, 3, 3);
        gc.fillRoundRect(chairX + 2, tableY + 4, 38, 6, 3, 3);
        gc.fillRect(chairX + 5, tableY + 10, 5, floorY - (tableY + 10) + 2);
        gc.fillRect(chairX + 28, tableY + 10, 5, floorY - (tableY + 10) + 2);

        // Nhân vật Minh ngồi học
        WritableImage sittingSprite = getMinhSittingSprite();
        double spriteScale = 1.95;
        double sw = sittingSprite.getWidth() * spriteScale;
        double sh = sittingSprite.getHeight() * spriteScale;
        boolean prevSmooth = gc.isImageSmoothing();
        gc.setImageSmoothing(false);
        gc.drawImage(sittingSprite, Math.round(chairX + 2), Math.round(floorY - sh + 2), Math.round(sw), Math.round(sh));
        gc.setImageSmoothing(prevSmooth);

        // Sách đề cương CTDL & GT, vở ghi chép, laptop, hộp bút và cốc sứ trên bàn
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

    // -------------------------------------------------------------------------
    // CẢNH 02: CỔNG PARABOL ĐƯỜNG GIẢI PHÓNG LÚC 00:00 (BỎ VÒNG CUNG, THÊM 3 VẾT NỨT NHẤP NHÁY)
    // -------------------------------------------------------------------------
    private void renderScene02ParabolGate(GraphicsContext gc, double x, double y, double w, double h, double t) {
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
        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 10));
        gc.setFill(Color.web("#FEF08A"));
        gc.fillText("HUST", signX + 27, signY + 18);

        // CỔNG PARABOL BÁCH KHOA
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

        // Mặt vỉa hè lát gạch (không còn vòng cung sóng lan ra, thêm 3 vết nứt nhấp nháy)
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
        double blinkC = 0.35 + 0.65 * (0.5 + 0.5 * Math.sin(t * 6.2 + 3.6));
        double floorH = Math.max(24.0, floorBottomY - groundY);

        // 2 vết nứt chính xuất phát từ chân cổng
        drawSeismicFissure(gc,
                new double[]{archCx - 12, archCx - 28, archCx - 22, archCx - 48, archCx - 64},
                new double[]{groundY + 3, groundY + floorH * 0.28, groundY + floorH * 0.52, groundY + floorH * 0.80, floorBottomY},
                surgePulse * blinkA
        );
        drawSeismicFissure(gc,
                new double[]{archCx + 18, archCx + 34, archCx + 28, archCx + 56, archCx + 78},
                new double[]{groundY + 3, groundY + floorH * 0.26, groundY + floorH * 0.50, groundY + floorH * 0.78, floorBottomY},
                surgePulse * blinkB
        );

        // 3 vết nứt mới nhấp nháy rải trên vỉa hè
        drawSeismicFissure(gc,
                new double[]{archCx - 28, archCx - 58, archCx - 86, archCx - 114},
                new double[]{groundY + floorH * 0.28, groundY + floorH * 0.42, groundY + floorH * 0.68, floorBottomY - 4},
                blinkB
        );
        drawSeismicFissure(gc,
                new double[]{archCx + 34, archCx + 66, archCx + 98, archCx + 126},
                new double[]{groundY + floorH * 0.26, groundY + floorH * 0.40, groundY + floorH * 0.64, floorBottomY - 6},
                blinkC
        );
        drawSeismicFissure(gc,
                new double[]{archCx + 4, archCx - 6, archCx + 12, archCx - 4},
                new double[]{groundY + floorH * 0.36, groundY + floorH * 0.56, groundY + floorH * 0.78, floorBottomY},
                blinkA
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

    // -------------------------------------------------------------------------
    // CẢNH 03: THƯ VIỆN TẠ QUANG BỬU (MÀU TRẮNG CHỦ ĐẠO) & BÓNG MA ĐIỂM F
    // -------------------------------------------------------------------------
    private void renderScene03TaQuangBuuFWraiths(GraphicsContext gc, double x, double y, double w, double h, double t) {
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

    // -------------------------------------------------------------------------
    // CẢNH 04: SÂN VẬN ĐỘNG BÁCH KHOA LÚC 00:12
    // -------------------------------------------------------------------------
    private void renderScene04StadiumHust(GraphicsContext gc, double x, double y, double w, double h, double t) {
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

    // -------------------------------------------------------------------------
    // CẢNH 05: TÒA NHÀ B1 (MÀU TRẮNG, PHÒNG SÁNG ĐÈN VÀNG) LÚC 00:20
    // -------------------------------------------------------------------------
    private void renderScene05RoadToB1(GraphicsContext gc, double x, double y, double w, double h, double t) {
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

        double b1W = w * 0.50;
        double b1X = centerX - b1W * 0.5;
        double b1TopY = y + h * 0.16;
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

        gc.setFill(Color.web("#991B1B"));
        gc.fillRoundRect(centerX - 42, b1TopY - 14, 84, 14, 3, 3);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 11));
        gc.setFill(Color.web("#FEF08A"));
        gc.fillText("TÒA NHÀ B1", centerX, b1TopY - 3);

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

        drawRealisticTree(gc, x + w * 0.08, groundY, 1.08);
        drawRealisticTree(gc, x + w * 0.19, groundY, 0.82);
        drawRealisticTree(gc, x + w * 0.81, groundY, 0.82);
        drawRealisticTree(gc, x + w * 0.92, groundY, 1.08);

        drawCampusStreetLamp(gc, x + w * 0.25, groundY, h * 0.36);
        drawCampusStreetLamp(gc, x + w * 0.75, groundY, h * 0.36);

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
    // SPRITE PIXEL-ART NHÂN VẬT CHÍNH MINH
    // =========================================================================
    private static WritableImage getMinhSittingSprite() {
        if (minhSittingSprite == null) {
            minhSittingSprite = buildMinhSideSprite(true);
        }
        return minhSittingSprite;
    }

    private static WritableImage getMinhStandingSprite() {
        if (minhStandingSprite == null) {
            minhStandingSprite = buildMinhSideSprite(false);
        }
        return minhStandingSprite;
    }

    private static WritableImage getMinhBackSprite() {
        if (minhBackSprite == null) {
            minhBackSprite = buildMinhBackSprite();
        }
        return minhBackSprite;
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
    // CÁC HÀM VẼ KIẾN TRÚC & CẢNH QUAN CHI TIẾT DÙNG CHUNG
    // =========================================================================
    private void drawCleanNightWindow(GraphicsContext gc, double x, double y, double w, double h) {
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

    private void strokeParabolCurve(GraphicsContext gc, double cx, double topY, double baseY, double halfSpan) {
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

    private void drawSeismicFissure(GraphicsContext gc, double[] xs, double[] ys, double intensity) {
        gc.setStroke(rgba(220, 38, 38, 0.36 * intensity));
        gc.setLineWidth(6.5);
        gc.strokePolyline(xs, ys, xs.length);

        gc.setStroke(Color.web("#090D16"));
        gc.setLineWidth(2.6);
        gc.strokePolyline(xs, ys, xs.length);

        gc.setStroke(rgba(252, 165, 165, 0.82 * intensity));
        gc.setLineWidth(1.4);
        gc.strokePolyline(xs, ys, xs.length);
    }

    private void drawStadiumFloodlightTower(GraphicsContext gc, double x, double groundY, double height) {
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

    private void drawCampusStreetLamp(GraphicsContext gc, double x, double groundY, double height) {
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

    private void drawStoneBench(GraphicsContext gc, double x, double groundY) {
        gc.setFill(Color.web("#64748B"));
        gc.fillRect(x + 6, groundY - 12, 5, 12);
        gc.fillRect(x + 41, groundY - 12, 5, 12);
        gc.setFill(Color.web("#CBD5E1"));
        gc.fillRect(x, groundY - 15, 52, 4);
        gc.fillRect(x + 2, groundY - 26, 48, 6);
    }

    private void drawRealisticTree(GraphicsContext gc, double centerX, double groundY, double scale) {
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

    private void drawSmoothStars(GraphicsContext gc, double x, double y, double w, double h, int count) {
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

    private void drawDiemFWraith(GraphicsContext gc, double cx, double cy, double scale, double t) {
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

    private void drawFloatingZeroPaper(GraphicsContext gc, double cx, double cy, double angleRad) {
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