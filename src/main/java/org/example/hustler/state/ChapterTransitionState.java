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

import java.util.List;
import java.util.function.Supplier;

/**
 * State cắt cảnh chuyển chương (2–3 slide) giữa các năm học trong cốt truyện
 * "HUSTler: Học Kỳ Cuối (The Last Semester)".
 */
public class ChapterTransitionState implements GameState {

    public enum SceneMood {
        YEAR2_PRESSURE_NIGHT,
        YEAR3_RAIN_COLLAPSE,
        YEAR3_KTX_MIRROR,
        YEAR4_WARM_REUNION,
        YEAR5_FINAL_DEFENSE
    }

    public record TransitionSlide(
            String timeTag,
            String eventTag,
            String locationTag,
            String title,
            String narrative,
            SceneMood mood
    ) {
    }

    private final GameStateManager gsm;
    private final List<TransitionSlide> slides;
    private final Supplier<GameState> nextStateFactory;

    private int currentIndex = 0;
    private double elapsedTime = 0.0;
    private double revealedChars = 0.0;
    private double skipBtnX, skipBtnY, skipBtnW, skipBtnH;

    public ChapterTransitionState(
            GameStateManager gsm,
            List<TransitionSlide> slides,
            Supplier<GameState> nextStateFactory) {
        this.gsm = gsm;
        this.slides = (slides == null || slides.isEmpty())
                ? List.of(new TransitionSlide("HUST", "CHUYỂN CHƯƠNG", "BÁCH KHOA", "HÀNH TRÌNH TIẾP TỤC",
                "Nguyễn Minh Khôi hít sâu và bước tiếp sang năm học mới.", SceneMood.YEAR4_WARM_REUNION))
                : List.copyOf(slides);
        this.nextStateFactory = nextStateFactory;
    }

    public static ChapterTransitionState createYear2PressureTransition(
            GameStateManager gsm, Supplier<GameState> nextStateFactory) {
        return new ChapterTransitionState(gsm, List.of(
                new TransitionSlide(
                        "NĂM HAI • HỌC KỲ CHUYÊN NGÀNH",
                        "CHƯƠNG II — THE PRESSURE",
                        "THƯ VIỆN TẠ QUANG BỬU",
                        "KHI THỰC TẾ BẮT ĐẦU NGHIỀN NÁT ƯỚC MƠ",
                        "Năm hai ập tới cùng hàng loạt bài tập lớn, đồ án môn học và những đêm thức trắng. Xung quanh Khôi, ai cũng dường như giỏi hơn: người nhận học bổng, người vào lab nghiên cứu, người đã đi thực tập.",
                        SceneMood.YEAR2_PRESSURE_NIGHT
                ),
                new TransitionSlide(
                        "23:30 • ĐÊM TRƯỚC DEADLINE",
                        "ÁP LỰC ĐỒNG TRANG LỨA",
                        "TẦNG ĐỌC SÁCH • TQB",
                        "LẦN ĐẦU HOÀI NGHI BẢN THÂN",
                        "Khôi nhìn đồng hồ điểm 23:30 trên bàn Thư viện Tạ Quang Bửu. Giữa ánh đèn huỳnh quang lạnh ngắt, cậu chợt cảm thấy mình đang bị bỏ lại phía sau...",
                        SceneMood.YEAR2_PRESSURE_NIGHT
                )
        ), nextStateFactory);
    }

    public static ChapterTransitionState createYear3CollapseTransition(
            GameStateManager gsm, Supplier<GameState> nextStateFactory) {
        return new ChapterTransitionState(gsm, List.of(
                new TransitionSlide(
                        "NĂM BA • BƯỚC NGOẶT ĐEN TỐI NHẤT",
                        "CHƯƠNG III — THE COLLAPSE",
                        "SÂN VẬN ĐỘNG BÁCH KHOA",
                        "SỰ SỤP ĐỔ",
                        "Dự án quan trọng mà Khôi dồn hết tâm huyết đổ bể ngay trước ngày báo cáo. Nhóm bạn thân cãi nhau rồi dần xa cách. Nam xin bảo lưu một kỳ, Tuấn chuyển sang hướng khác.",
                        SceneMood.YEAR3_RAIN_COLLAPSE
                ),
                new TransitionSlide(
                        "01:15 • CƠN MƯA TRÊN KHÁN ĐÀI",
                        "ĐÁY SÂU CỦA CÔ ĐỘC",
                        "KHÁN ĐÀI SVĐ BÁCH KHOA",
                        "MÌNH ĐANG CỐ GẮNG VÌ ĐIỀU GÌ?",
                        "Dưới cơn mưa đêm trên Sân vận động Bách Khoa, Khôi nhìn dòng thông báo điểm trượt trên màn hình điện thoại. Cậu nhận ra mình đã đánh mất hoàn toàn sự nhiệt huyết của cậu nhóc 18 tuổi ngày nào.",
                        SceneMood.YEAR3_RAIN_COLLAPSE
                )
        ), nextStateFactory);
    }

    public static ChapterTransitionState createYear3DoubtMirrorTransition(
            GameStateManager gsm, Supplier<GameState> nextStateFactory) {
        return new ChapterTransitionState(gsm, List.of(
                new TransitionSlide(
                        "02:47 • PHÒNG KÝ TÚC XÁ TRỐNG",
                        "ĐỐI DIỆN CHÍNH MÌNH",
                        "MÊ CUNG CODE • KTX BÁCH KHOA",
                        "BẢN NGÃ HOÀI NGHI (THE DOUBT)",
                        "Chỉ còn ánh sáng xanh lạnh từ màn hình máy tính và hàng trăm dòng lỗi đỏ rực. Trong góc tối của căn phòng ký túc xá, một bóng người giống hệt Minh Khôi chậm rãi quay lại...",
                        SceneMood.YEAR3_KTX_MIRROR
                )
        ), nextStateFactory);
    }

    public static ChapterTransitionState createYear4AwakeningTransition(
            GameStateManager gsm, Supplier<GameState> nextStateFactory) {
        return new ChapterTransitionState(gsm, List.of(
                new TransitionSlide(
                        "NĂM TƯ • SAU CƠN MƯA",
                        "CHƯƠNG IV — THE AWAKENING",
                        "KHUÔN VIÊN C1 • ĐHBK HÀ NỘI",
                        "ĐỨNG DẬY SAU THẤT BẠI",
                        "Mưa tạnh. Khôi chủ động nhắn tin hẹn gặp lại Linh và Tuấn trước sân C1. Không ai trách móc điều gì — Tuấn chỉ cười đấm nhẹ vai Khôi: \"Tưởng mày định làm anh hùng cô độc tới ra trường luôn chứ?\"",
                        SceneMood.YEAR4_WARM_REUNION
                ),
                new TransitionSlide(
                        "NẮNG CHIỀU SÂN C1",
                        "TÀI NĂNG & SỰ KIÊN TRÌ",
                        "PHÒNG LAB NGHIÊN CỨU C1",
                        "KHÔNG AI ĐI MỘT MÌNH",
                        "Khôi không còn là cậu sinh viên ngây thơ năm nhất. Cậu hiểu rằng tài năng không phải thứ duy nhất quyết định thành công — sự kiên trì và khả năng đứng dậy mới là điều đưa mình đi tiếp.",
                        SceneMood.YEAR4_WARM_REUNION
                )
        ), nextStateFactory);
    }

    public static ChapterTransitionState createYear5FinalTransition(
            GameStateManager gsm, Supplier<GameState> nextStateFactory) {
        return new ChapterTransitionState(gsm, List.of(
                new TransitionSlide(
                        "NĂM CUỐI • HỌC KỲ CUỐI",
                        "CHƯƠNG V — THE LAST SEMESTER",
                        "GIẢNG ĐƯỜNG B1 • HỘI TRƯỜNG BẢO VỆ",
                        "TRẬN CHIẾN CUỐI CÙNG",
                        "Ngày tốt nghiệp đang đến rất gần, chỉ còn một thử thách cuối cùng: Đồ án Tốt nghiệp tại Giảng đường B1. Lần này, Khôi không còn chiến đấu để chứng minh mình giỏi hơn ai nữa.",
                        SceneMood.YEAR5_FINAL_DEFENSE
                ),
                new TransitionSlide(
                        "TRƯỚC CỬA HỘI TRƯỜNG B1",
                        "LỜI HỨA 5 NĂM",
                        "GIẢNG ĐƯỜNG B1 • HỘI TRƯỜNG",
                        "CHO CẬU NHÓC 18 TUỔI NGÀY ĐÓ",
                        "Cậu chỉ muốn hoàn thành trọn vẹn lời hứa với chính bản thân mình 5 năm trước trước Cổng Parabol. Khôi đẩy cửa bước vào Giảng đường B1.",
                        SceneMood.YEAR5_FINAL_DEFENSE
                )
        ), nextStateFactory);
    }

    @Override
    public void enter() {
        currentIndex = 0;
        elapsedTime = 0.0;
        revealedChars = 0.0;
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
        TransitionSlide current = slides.get(currentIndex);
        if (revealedChars < current.narrative().length()) {
            revealedChars = Math.min(current.narrative().length(), revealedChars + Math.max(0.0, deltaTime) * 58.0);
        }
    }

    @Override
    public void render(GraphicsContext gc) {
        double w = gc.getCanvas().getWidth();
        double h = gc.getCanvas().getHeight();
        StoryCutsceneRenderer.renderBackdropGrid(gc, w, h);

        TransitionSlide slide = slides.get(currentIndex);
        Color accent = getAccentColor(slide.mood());
        double marginX = Math.max(36.0, w * 0.03);

        double topY = 22.0;
        double topH = 40.0;
        skipBtnW = 168.0;
        skipBtnH = topH;
        skipBtnX = w - marginX - skipBtnW;
        skipBtnY = topY;

        double dotsTotalW = slides.size() * 24.0 - 10.0;
        double headerBoxW = Math.min(620.0, skipBtnX - marginX - dotsTotalW - 48.0);
        StoryCutsceneRenderer.drawPixelFrame(gc, marginX, topY, headerBoxW, topH,
                Color.web("#0F172A"), accent, Color.web("#FDE047"));

        gc.setTextAlign(TextAlignment.LEFT);
        gc.setFont(Font.font("Consolas", FontWeight.BOLD, 13.5));
        gc.setFill(Color.web("#FEF08A"));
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
                gc.setFill(accent);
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
                Color.web("#050811"), accent, Color.web("#FEF08A"));

        gc.save();
        try {
            gc.beginPath();
            gc.rect(artX, artY, artW, artH);
            gc.clip();
            renderMoodArtwork(gc, slide.mood(), artX, artY, artW, artH, elapsedTime);
        } finally {
            gc.restore();
        }

        double boxX = marginX + 70.0;
        double boxW = w - (marginX + 70.0) * 2;
        double boxY = artY + artH + 26.0;
        double boxH = Math.max(172.0, h - boxY - 22.0);

        StoryCutsceneRenderer.drawPixelFrame(gc, boxX, boxY, boxW, boxH,
                Color.web("#0B101D"), accent, Color.web("#FEF08A"));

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
                ? "Nhấn ENTER / SPACE để bước vào chương mới  ▶"
                : "Nhấn ENTER / SPACE để tiếp tục  ▶";
        gc.fillText(prompt, boxX + boxW - 32.0, boxY + boxH - 16.0);
    }

    private Color getAccentColor(SceneMood mood) {
        return switch (mood) {
            case YEAR2_PRESSURE_NIGHT -> Color.web("#38BDF8");
            case YEAR3_RAIN_COLLAPSE -> Color.web("#64748B");
            case YEAR3_KTX_MIRROR -> Color.web("#A855F7");
            case YEAR4_WARM_REUNION -> Color.web("#F97316");
            case YEAR5_FINAL_DEFENSE -> Color.web("#FACC15");
        };
    }

    private void renderMoodArtwork(GraphicsContext gc, SceneMood mood, double x, double y, double w, double h, double t) {
        LastSemesterCutsceneRenderer.renderTransitionScene(gc, mood.name(), x, y, w, h, t);
    }

    @Override
    public void handleKeyPressed(KeyEvent e) {
        KeyCode code = e.getCode();
        if (code == KeyCode.ESCAPE) {
            finishTransition();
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
            finishTransition();
            return;
        }
        advanceSlide();
    }

    private void advanceSlide() {
        TransitionSlide current = slides.get(currentIndex);
        if (revealedChars < current.narrative().length()) {
            revealedChars = current.narrative().length();
            return;
        }
        if (currentIndex < slides.size() - 1) {
            currentIndex++;
            revealedChars = 0.0;
        } else {
            finishTransition();
        }
    }

    private void finishTransition() {
        GameState next = (nextStateFactory != null) ? nextStateFactory.get() : new MainMenuState(gsm);
        gsm.setState(next);
    }
}
