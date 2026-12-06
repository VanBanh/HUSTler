package org.example.hustler.state;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import org.example.hustler.graphics.StoryCutsceneRenderer;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class IntroStoryState implements GameState {

    private record StorySlide(String timeTag, String eventTag, String locationTag, String title, String narrative) {
    }

    private final GameStateManager gsm;
    private final Supplier<GameState> nextStateFactory;
    private final List<StorySlide> slides = new ArrayList<>();

    private int currentIndex = 0;
    private double elapsedTime = 0.0;
    private double revealedChars = 0.0;
    private double skipBtnX, skipBtnY, skipBtnW, skipBtnH;

    public IntroStoryState(GameStateManager gsm, GameState nextState) {
        this(gsm, () -> nextState);
    }

    public IntroStoryState(GameStateManager gsm, Supplier<GameState> nextStateFactory) {
        this.gsm = gsm;
        this.nextStateFactory = nextStateFactory;
        initSlides();
    }

    public IntroStoryState(GameStateManager gsm) {
        this(gsm, () -> new PlayingDemoState(gsm));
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

    public int getCurrentIndex() {
        return currentIndex;
    }

    public int getSlideCount() {
        return slides.size();
    }

    @Override
    public void update(double deltaTime) {
        if (deltaTime > 0) {
            elapsedTime += deltaTime;
        }
        StorySlide current = slides.get(currentIndex);
        if (revealedChars < current.narrative().length()) {
            revealedChars = Math.min(current.narrative().length(), revealedChars + Math.max(0.0, deltaTime) * 55.0);
        }
    }

    @Override
    public void render(GraphicsContext gc) {
        double w = gc.getCanvas().getWidth();
        double h = gc.getCanvas().getHeight();
        StoryCutsceneRenderer.renderBackdropGrid(gc, w, h);

        StorySlide slide = slides.get(currentIndex);
        double marginX = Math.max(36.0, w * 0.03);

        double topY = 22.0;
        double topH = 40.0;
        skipBtnW = 168.0;
        skipBtnH = topH;
        skipBtnX = w - marginX - skipBtnW;
        skipBtnY = topY;

        double dotsTotalW = slides.size() * 24.0 - 10.0;
        double headerBoxW = Math.min(580.0, skipBtnX - marginX - dotsTotalW - 48.0);
        StoryCutsceneRenderer.drawPixelFrame(gc, marginX, topY, headerBoxW, topH,
                Color.web("#141936"), Color.web("#DC2626"), Color.web("#FDE047"));

        gc.setTextAlign(TextAlignment.LEFT);
        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 13.5));
        gc.setFill(Color.web("#FACC15"));
        gc.fillText("◆  " + slide.timeTag() + "   •   " + slide.eventTag() + "   |   " + slide.locationTag(),
                marginX + 16, topY + 25);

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

        StoryCutsceneRenderer.drawPixelFrame(gc, skipBtnX, skipBtnY, skipBtnW, skipBtnH,
                Color.web("#111827"), Color.web("#64748B"), Color.web("#FDE047"));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 13));
        gc.setFill(Color.web("#E2E8F0"));
        gc.fillText("BỎ QUA [ESC]  »", skipBtnX + skipBtnW * 0.5, skipBtnY + 25);

        double artW = Math.min(w - marginX * 2 - 140.0, 980.0);
        double artH = Math.max(260.0, h * 0.48);
        double artX = (w - artW) * 0.5;
        double artY = topY + topH + 24.0;

        StoryCutsceneRenderer.drawPixelFrame(gc, artX - 4, artY - 4, artW + 8, artH + 8,
                Color.web("#050811"), Color.web("#F59E0B"), Color.web("#FEF08A"));

        gc.save();
        try {
            gc.beginPath();
            gc.rect(artX, artY, artW, artH);
            gc.clip();
            StoryCutsceneRenderer.renderIntroScene(gc, currentIndex, artX, artY, artW, artH, elapsedTime);
        } finally {
            gc.restore();
        }

        double boxX = marginX + 70.0;
        double boxW = w - (marginX + 70.0) * 2;
        double boxY = artY + artH + 26.0;
        double boxH = Math.max(172.0, h - boxY - 22.0);

        StoryCutsceneRenderer.drawPixelFrame(gc, boxX, boxY, boxW, boxH,
                Color.web("#0B101D"), Color.web("#DC2626"), Color.web("#FEF08A"));

        gc.setTextAlign(TextAlignment.LEFT);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 21));
        gc.setFill(Color.web("#FACC15"));
        gc.fillText(slide.title(), boxX + 32.0, boxY + 34.0);

        gc.setStroke(Color.web("#1E293B"));
        gc.setLineWidth(1.5);
        gc.strokeLine(boxX + 32.0, boxY + 48.0, boxX + boxW - 32.0, boxY + 48.0);

        int visibleLen = Math.max(0, Math.min((int) Math.floor(revealedChars), slide.narrative().length()));
        gc.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 17));
        gc.setFill(Color.web("#F1F5F9"));
        StoryCutsceneRenderer.drawWrappedText(gc, slide.narrative().substring(0, visibleLen),
                boxX + 32.0, boxY + 78.0, boxW - 64.0, 27.0);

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
                revealedChars = slides.get(currentIndex).narrative().length();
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
        if (revealedChars < current.narrative().length()) {
            revealedChars = current.narrative().length();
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
        GameState next = (nextStateFactory != null) ? nextStateFactory.get() : new PlayingDemoState(gsm);
        gsm.setState(next);
    }
}
