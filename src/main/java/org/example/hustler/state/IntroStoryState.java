package org.example.hustler.state;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import org.example.hustler.graphics.LastSemesterCutsceneRenderer;
import org.example.hustler.graphics.StoryCutsceneRenderer;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Cảnh mở đầu cốt truyện "HUSTler: Học Kỳ Cuối (The Last Semester)" — 5 slide vẽ riêng.
 */
public class IntroStoryState implements GameState {

    private record StorySlide(String timeTag, String eventTag, String locationTag, String title, String narrative, Color accent) {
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
                "THÁNG 9 • NĂM NHẤT",
                "NGÀY NHẬP HỌC",
                "CỔNG PARABOL • ĐHBK HÀ NỘI",
                "LỜI HỨA TUỔI 18 TRƯỚC CỔNG TRƯỜNG",
                "Nguyễn Minh Khôi — cậu học sinh vừa đỗ vào Đại học Bách Khoa Hà Nội — đứng trước Cổng Parabol rực nắng, tay cầm giấy báo trúng tuyển và tự nhủ: \"Năm năm nữa thôi. Mình sẽ trở thành một kỹ sư thực thụ. Mình sẽ làm được những điều lớn lao.\"",
                Color.web("#F59E0B")
        ));
        slides.add(new StorySlide(
                "CHƯƠNG I • GIẤC MƠ MÀU HỒNG",
                "NHỮNG NGƯỜI BẠN ĐỒNG HÀNH",
                "KHUÔN VIÊN BÁCH KHOA",
                "ĐẠI HỌC TRONG SUY NGHĨ CỦA KHÔI",
                "Trong mắt Khôi, đại học là một thế giới tuyệt đẹp: có Tuấn lạc quan, có Linh giỏi giang, có Nam cùng phòng KTX, có những dự án công nghệ lớn lao, những cuộc thi đáng tự hào và một tương lai rộng mở.",
                Color.web("#38BDF8")
        ));
        slides.add(new StorySlide(
                "5 NĂM • 5 CHƯƠNG HÀNH TRÌNH",
                "HÁO HỨC → ÁP LỰC → SỤP ĐỔ → TRƯỞNG THÀNH",
                "ĐẠI HỌC BÁCH KHOA HÀ NỘI",
                "CUỘC CHIẾN KHÓ KHĂN NHẤT",
                "Nhưng Khôi không biết rằng, năm năm tiếp theo sẽ là cuộc chiến khó khăn nhất mà cậu từng trải qua — đi qua cú sốc đại cương, những đêm deadline trắng mắt, những lần sụp đổ đến muốn bỏ cuộc, rồi lặng lẽ đứng dậy.",
                Color.web("#A855F7")
        ));
        slides.add(new StorySlide(
                "KHÔNG CHỈ LÀ QUÁI VẬT",
                "CHIẾN ĐẤU VỚI ÁP LỰC & CHÍNH BẢN THÂN",
                "THE GATEKEEPER • DEADLINE • DOUBT • PERFECTIONIST",
                "KẺ THÙ MANG TÊN NỖI SỢ",
                "Trên hành trình này, Khôi không đơn thuần đánh với những điểm số vô hồn — mà đối mặt trực diện với cú sốc đại học, áp lực thời gian, nỗi hoài nghi chính mình và căn bệnh cầu toàn.",
                Color.web("#EF4444")
        ));
        slides.add(new StorySlide(
                "THE LAST SEMESTER",
                "HỌC KỲ CUỐI CÙNG",
                "CỔNG PARABOL → GIẢNG ĐƯỜNG B1",
                "BẮT ĐẦU HÀNH TRÌNH 5 NĂM",
                "Và ở cuối con đường là Cánh Cửa Tốt Nghiệp tại Giảng đường B1. Khôi siết chặt tay, bước qua Cổng Parabol ngày khai giảng: hành trình trở thành kỹ sư Bách Khoa chính thức bắt đầu!",
                Color.web("#FACC15")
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
            revealedChars = Math.min(current.narrative().length(), revealedChars + Math.max(0.0, deltaTime) * 56.0);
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
        double headerBoxW = Math.min(600.0, skipBtnX - marginX - dotsTotalW - 48.0);
        StoryCutsceneRenderer.drawPixelFrame(gc, marginX, topY, headerBoxW, topH,
                Color.web("#141936"), slide.accent(), Color.web("#FDE047"));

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
                gc.setFill(slide.accent());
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
                Color.web("#050811"), slide.accent(), Color.web("#FEF08A"));

        gc.save();
        try {
            gc.beginPath();
            gc.rect(artX, artY, artW, artH);
            gc.clip();
            LastSemesterCutsceneRenderer.renderIntroScene(gc, currentIndex, artX, artY, artW, artH, elapsedTime);
        } finally {
            gc.restore();
        }

        double boxX = marginX + 70.0;
        double boxW = w - (marginX + 70.0) * 2;
        double boxY = artY + artH + 26.0;
        double boxH = Math.max(172.0, h - boxY - 22.0);

        StoryCutsceneRenderer.drawPixelFrame(gc, boxX, boxY, boxW, boxH,
                Color.web("#0B101D"), slide.accent(), Color.web("#FEF08A"));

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
                ? "Nhấn ENTER / SPACE để bước qua Cổng Parabol (Năm Nhất)  ▶"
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
