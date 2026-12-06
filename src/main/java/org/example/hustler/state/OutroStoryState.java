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
 * Phân cảnh kết thúc "THE LAST DAY" cho cốt truyện HUSTler: Học Kỳ Cuối (5 slide vẽ mới hoàn toàn).
 */
public class OutroStoryState implements GameState {

    private record OutroSlide(String timeTag, String eventTag, String locationTag, String title, String narrative, Color border) {
    }

    private final GameStateManager gsm;
    private final Supplier<GameState> nextStateFactory;
    private final List<OutroSlide> slides = new ArrayList<>();

    private int currentIndex = 0;
    private double elapsedTime = 0.0;
    private double revealedChars = 0.0;
    private double skipBtnX, skipBtnY, skipBtnW, skipBtnH;

    public OutroStoryState(GameStateManager gsm) {
        this(gsm, () -> new MainMenuState(gsm));
    }

    public OutroStoryState(GameStateManager gsm, GameState nextState) {
        this(gsm, () -> nextState);
    }

    public OutroStoryState(GameStateManager gsm, Supplier<GameState> nextStateFactory) {
        this.gsm = gsm;
        this.nextStateFactory = nextStateFactory;
        initSlides();
    }

    private void initSlides() {
        slides.clear();
        slides.add(new OutroSlide(
                "THE LAST DAY",
                "NHÌN LẠI 5 NĂM",
                "KÝ ỨC BÁCH KHOA",
                "NHƯNG CUỐI CÙNG, CẬU VẪN Ở ĐÂY",
                "\"Năm năm trước, cậu bước qua cánh cổng này với một giấc mơ. Cậu từng nghĩ chỉ cần đủ thông minh, mọi thứ sẽ trở nên dễ dàng. Nhưng cậu đã sai. Cậu đã thất bại, đã từng muốn bỏ cuộc. Nhưng cuối cùng, cậu vẫn ở đây.\"",
                Color.web("#FACC15")
        ));
        slides.add(new OutroSlide(
                "LỄ TỐT NGHIỆP",
                "TÂN KỸ SƯ BÁCH KHOA",
                "HỘI TRƯỜNG LỄ TỐT NGHIỆP",
                "HOÀN THÀNH LỜI HỨA TUỔI 18",
                "Khoác lên mình tấm áo cử nhân xanh Bách Khoa, Nguyễn Minh Khôi bước lên bục nhận tấm bằng đỏ từ tay Thầy Hướng Dẫn. Tiếng vỗ tay vang lên khắp hội trường — lời hứa năm năm trước cuối cùng đã trở thành sự thật.",
                Color.web("#F59E0B")
        ));
        slides.add(new OutroSlide(
                "HOÀNG HÔN ẤM ÁP",
                "BƯỚC RA KHỎI CỔNG TRƯỜNG",
                "CỔNG PARABOL • ĐƯỜNG GIẢI PHÓNG",
                "NGOÁI NHÌN LẠI LẦN CUỐI",
                "Khôi bước ra khỏi Cổng Parabol, trên tay cầm tấm bằng tốt nghiệp trong ánh nắng chiều dịu dàng. Cậu ngoái nhìn lại hàng cây và giảng đường lần cuối — nơi từng làm cậu bật khóc nhưng cũng dạy cậu cách trưởng thành.",
                Color.web("#FB923C")
        ));
        slides.add(new OutroSlide(
                "TING! • TIN NHẮN MỚI",
                "TỪ TUẤN (BẠN THÂN K69)",
                "CỔNG TRẦN ĐẠI NGHĨA",
                "KHÔNG CÒN SỢ BẮT ĐẦU LẠI NỮA",
                "Điện thoại rung lên với tin nhắn của Tuấn: \"Ê, tốt nghiệp rồi. Giờ đi đâu tiếp?\" Khôi mỉm cười nhắn lại: \"Không biết. Nhưng lần này, tao không còn sợ bắt đầu lại nữa.\"",
                Color.web("#4ADE80")
        ));
        slides.add(new OutroSlide(
                "THE END",
                "HUSTler: THE LAST SEMESTER",
                "KỶ NIỆM 5 NĂM ĐẠI HỌC BÁCH KHOA",
                "CẢM ƠN VÌ ĐÃ ĐỒNG HÀNH CÙNG MINH KHÔI",
                "Dưới Cổng Parabol, Minh Khôi chụp bức ảnh kỷ niệm cuối cùng bên Tuấn, Linh, Nam và Thầy Hướng Dẫn. Một chương đã khép lại thật đẹp — và một hành trình mới đang mở ra phía trước.",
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
        OutroSlide current = slides.get(currentIndex);
        if (revealedChars < current.narrative().length()) {
            revealedChars = Math.min(current.narrative().length(), revealedChars + Math.max(0.0, deltaTime) * 52.0);
        }
    }

    @Override
    public void render(GraphicsContext gc) {
        double w = gc.getCanvas().getWidth();
        double h = gc.getCanvas().getHeight();
        StoryCutsceneRenderer.renderBackdropGrid(gc, w, h);

        OutroSlide slide = slides.get(currentIndex);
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
                Color.web("#0F2922"), slide.border(), Color.web("#FDE047"));

        gc.setTextAlign(TextAlignment.LEFT);
        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 13.5));
        gc.setFill(Color.web("#FEF08A"));
        gc.fillText("★  " + slide.timeTag() + "   •   " + slide.eventTag() + "   |   " + slide.locationTag(),
                marginX + 16, topY + 25);

        double dotsStartX = marginX + headerBoxW + 24.0;
        for (int i = 0; i < slides.size(); i++) {
            double dx = dotsStartX + i * 24.0;
            double dy = topY + 13.0;
            if (i == currentIndex) {
                gc.setFill(Color.web("#FACC15"));
                gc.fillRect(dx - 2, dy - 2, 16, 16);
            } else if (i < currentIndex) {
                gc.setFill(Color.web("#22C55E"));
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
                Color.web("#050811"), slide.border(), Color.web("#FEF08A"));

        gc.save();
        try {
            gc.beginPath();
            gc.rect(artX, artY, artW, artH);
            gc.clip();
            LastSemesterCutsceneRenderer.renderOutroScene(gc, currentIndex, artX, artY, artW, artH, elapsedTime);
        } finally {
            gc.restore();
        }

        double boxX = marginX + 70.0;
        double boxW = w - (marginX + 70.0) * 2;
        double boxY = artY + artH + 26.0;
        double boxH = Math.max(172.0, h - boxY - 22.0);

        StoryCutsceneRenderer.drawPixelFrame(gc, boxX, boxY, boxW, boxH,
                Color.web("#0B101D"), slide.border(), Color.web("#FEF08A"));

        gc.setTextAlign(TextAlignment.LEFT);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 21));
        gc.setFill(Color.web("#4ADE80"));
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
                ? "THE END — Nhấn ENTER / SPACE để về Menu chính  ▶"
                : "Nhấn ENTER / SPACE để tiếp tục  ▶";
        gc.fillText(prompt, boxX + boxW - 32.0, boxY + boxH - 16.0);
    }

    @Override
    public void handleKeyPressed(KeyEvent e) {
        KeyCode code = e.getCode();
        if (code == KeyCode.ESCAPE) {
            finishOutro();
        } else if (code == KeyCode.ENTER || code == KeyCode.SPACE || code == KeyCode.RIGHT || code == KeyCode.D) {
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
            finishOutro();
            return;
        }
        advanceSlide();
    }

    private void advanceSlide() {
        OutroSlide current = slides.get(currentIndex);
        if (revealedChars < current.narrative().length()) {
            revealedChars = current.narrative().length();
            return;
        }
        if (currentIndex < slides.size() - 1) {
            currentIndex++;
            revealedChars = 0.0;
        } else {
            finishOutro();
        }
    }

    private void finishOutro() {
        GameState next = (nextStateFactory != null) ? nextStateFactory.get() : new MainMenuState(gsm);
        gsm.setState(next);
    }
}
