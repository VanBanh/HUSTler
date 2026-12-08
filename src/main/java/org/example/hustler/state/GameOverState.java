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

public class GameOverState implements GameState {

    private record DefeatSlide(String timeTag, String eventTag, String locationTag, String title, String narrative) {
    }

    private static final double TYPE_SPEED = 63.0;

    private final GameStateManager gsm;
    private final String defeatedLocation;
    private final Supplier<GameState> retryStateFactory;
    private final Supplier<GameState> menuStateFactory;
    private final List<DefeatSlide> slides = new ArrayList<>();

    private int currentIndex = 0;
    private int highestCompletedSlide = -1;
    private int selectedOption = 0; // 0: Chơi lại màn hiện tại, 1: Về Menu chính
    private double elapsedTime = 0.0;
    private double revealedChars = 0.0;

    private double quickRetryBtnX, quickRetryBtnY, quickRetryBtnW, quickRetryBtnH;
    private double retryBtnX, retryBtnY, retryBtnW, retryBtnH;
    private double menuBtnX, menuBtnY, menuBtnW, menuBtnH;

    public GameOverState(GameStateManager gsm) {
        this(gsm, "KHUÔN VIÊN BÁCH KHOA", gsm::createMainMenuState, gsm::createMainMenuState);
    }

    public GameOverState(GameStateManager gsm, Supplier<GameState> retryStateFactory) {
        this(gsm, "KHUÔN VIÊN BÁCH KHOA", retryStateFactory, gsm::createMainMenuState);
    }

    public GameOverState(GameStateManager gsm, String defeatedLocation, Supplier<GameState> retryStateFactory) {
        this(gsm, defeatedLocation, retryStateFactory, gsm::createMainMenuState);
    }

    public GameOverState(
            GameStateManager gsm,
            String defeatedLocation,
            Supplier<GameState> retryStateFactory,
            Supplier<GameState> menuStateFactory) {
        this.gsm = gsm;
        this.defeatedLocation = (defeatedLocation == null || defeatedLocation.isBlank())
                ? "KHUÔN VIÊN BÁCH KHOA"
                : defeatedLocation.trim().toUpperCase();
        this.retryStateFactory = retryStateFactory;
        this.menuStateFactory = menuStateFactory;
        initSlides();
    }

    private void initSlides() {
        slides.clear();
        slides.add(new DefeatSlide(
                "03:15",
                "THỬ THÁCH THẤT BẠI",
                defeatedLocation,
                "KIỆT SỨC GIỮA HÀNH TRÌNH",
                "Trước vòng vây dồn dập của những áp lực và nỗi lo tại " + defeatedLocation
                        + ", Minh Khôi hoàn toàn kiệt sức. Cậu khuỵu xuống giữa màn đêm lạnh buốt."
        ));
        slides.add(new DefeatSlide(
                "04:45",
                "ÁP LỰC BAO TRÙM",
                "GIẢNG ĐƯỜNG B1 • ĐHBK HÀ NỘI",
                "LỜI HỨA 5 NĂM TẠM DỪNG",
                "Những dòng lỗi đỏ và nỗi hoài nghi tạm thời lấn át ý chí của Khôi. Cánh cửa Giảng đường B1 phía xa dường như lùi lại sau màn sương."
        ));
        slides.add(new DefeatSlide(
                "ĐỨNG DẬY",
                "KHÔNG BỎ CUỘC",
                "CỔNG PARABOL • BÁCH KHOA",
                "MỘT LẦN NGÃ KHÔNG PHẢI DẤU CHẤM HẾT",
                "Trưởng thành ở Bách Khoa không phải là chưa từng vấp ngã, mà là dám đứng dậy sau thất bại. Minh Khôi hít sâu và sẵn sàng thử lại ngay."
        ));
    }

    @Override
    public void enter() {
        currentIndex = 0;
        highestCompletedSlide = -1;
        selectedOption = 0;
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

    public int getSelectedOption() {
        return selectedOption;
    }

    public boolean isCurrentSlideFullyRevealed() {
        DefeatSlide current = slides.get(currentIndex);
        return revealedChars >= current.narrative().length();
    }

    @Override
    public void update(double deltaTime) {
        if (deltaTime > 0) {
            elapsedTime += deltaTime;
        }
        DefeatSlide current = slides.get(currentIndex);
        if (revealedChars < current.narrative().length()) {
            revealedChars = Math.min(current.narrative().length(), revealedChars + Math.max(0.0, deltaTime) * TYPE_SPEED);
        }
        if (revealedChars >= current.narrative().length() && currentIndex > highestCompletedSlide) {
            highestCompletedSlide = currentIndex;
        }
    }

    @Override
    public void render(GraphicsContext gc) {
        double w = gc.getCanvas().getWidth();
        double h = gc.getCanvas().getHeight();
        StoryCutsceneRenderer.renderBackdropGrid(gc, w, h);

        DefeatSlide slide = slides.get(currentIndex);
        boolean ready = isCurrentSlideFullyRevealed();
        double marginX = Math.max(36.0, w * 0.03);
        double topY = 20.0;
        double topH = 38.0;

        boolean showQuickRetry = isFinalSlide() && ready;
        if (showQuickRetry) {
            quickRetryBtnW = 168.0;
            quickRetryBtnH = topH;
            quickRetryBtnX = w - marginX - quickRetryBtnW;
            quickRetryBtnY = topY;
        } else {
            quickRetryBtnW = 0.0;
            quickRetryBtnH = 0.0;
        }

        double dotsTotalW = slides.size() * 24.0 - 10.0;
        double maxHeaderW = showQuickRetry
                ? (quickRetryBtnX - marginX - dotsTotalW - 44.0)
                : (w - marginX * 2 - dotsTotalW - 28.0);
        String headerText = "✕  " + slide.timeTag() + "   •   " + slide.eventTag() + "   |   " + slide.locationTag();
        double headerBoxW = StoryCutsceneRenderer.drawCutsceneHeader(
                gc, marginX, topY, topH, maxHeaderW,
                headerText, Color.web("#2B0912"), Color.web("#EF4444"), Color.web("#FACC15"), Color.web("#FECACA"));

        double dotsStartX = marginX + headerBoxW + 22.0;
        for (int i = 0; i < slides.size(); i++) {
            double dx = dotsStartX + i * 24.0;
            double dy = topY + 12.0;
            if (i == currentIndex) {
                gc.setFill(Color.web("#FACC15"));
                gc.fillRect(dx - 2, dy - 2, 16, 16);
            } else if (i < currentIndex) {
                gc.setFill(Color.web("#EF4444"));
                gc.fillRect(dx, dy, 12, 12);
            } else {
                gc.setFill(Color.web("#334155"));
                gc.fillRect(dx, dy, 12, 12);
            }
        }

        if (showQuickRetry) {
            StoryCutsceneRenderer.drawPixelFrame(gc, quickRetryBtnX, quickRetryBtnY, quickRetryBtnW, quickRetryBtnH,
                    Color.web("#111827"), Color.web("#64748B"), Color.web("#FACC15"));
            gc.setTextAlign(TextAlignment.CENTER);
            gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
            gc.setFill(Color.web("#E2E8F0"));
            gc.fillText("CHƠI LẠI [R]  ↻", quickRetryBtnX + quickRetryBtnW * 0.5, quickRetryBtnY + 24);
        }

        // Khung minh họa cốt truyện
        double artW = Math.min(w - marginX * 2 - 140.0, 980.0);
        double artH = Math.max(245.0, h * 0.44);
        double artX = (w - artW) * 0.5;
        double artY = topY + topH + 20.0;

        StoryCutsceneRenderer.drawPixelFrame(gc, artX - 4, artY - 4, artW + 8, artH + 8,
                Color.web("#050811"), Color.web("#EF4444"), Color.web("#FACC15"));

        gc.save();
        try {
            gc.beginPath();
            gc.rect(artX, artY, artW, artH);
            gc.clip();
            StoryCutsceneRenderer.renderGameOverScene(gc, currentIndex, defeatedLocation, artX, artY, artW, artH, elapsedTime);
        } finally {
            gc.restore();
        }

        // Khung lời dẫn truyện + nút lựa chọn ở cảnh cuối (chỉ hiện sau khi đọc xong)
        double boxX = marginX + 70.0;
        double boxW = w - (marginX + 70.0) * 2;
        double boxY = artY + artH + 20.0;
        double boxH = Math.max(198.0, h - boxY - 18.0);

        StoryCutsceneRenderer.drawPixelFrame(gc, boxX, boxY, boxW, boxH,
                Color.web("#0B101D"), Color.web("#EF4444"), Color.web("#FACC15"));

        gc.setTextAlign(TextAlignment.LEFT);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        gc.setFill(Color.web("#F87171"));
        gc.fillText(slide.title(), boxX + 32.0, boxY + 30.0);

        gc.setStroke(Color.web("#2D1520"));
        gc.setLineWidth(1.5);
        gc.strokeLine(boxX + 32.0, boxY + 42.0, boxX + boxW - 32.0, boxY + 42.0);

        int visibleLen = Math.max(0, Math.min((int) Math.floor(revealedChars), slide.narrative().length()));
        gc.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 16));
        gc.setFill(Color.web("#F1F5F9"));
        StoryCutsceneRenderer.drawWrappedTextRevealed(gc, slide.narrative(), visibleLen,
                boxX + 32.0, boxY + 66.0, boxW - 64.0, 24.0);

        if (isFinalSlide() && ready) {
            double btnW = Math.min(360.0, boxW - 64.0);
            double btnH = 34.0;
            retryBtnW = btnW;
            retryBtnH = btnH;
            retryBtnX = boxX + (boxW - btnW) * 0.5;
            retryBtnY = boxY + 114.0;

            menuBtnW = btnW;
            menuBtnH = btnH;
            menuBtnX = retryBtnX;
            menuBtnY = retryBtnY + btnH + 9.0;

            drawChoiceButton(gc, retryBtnX, retryBtnY, retryBtnW, retryBtnH,
                    "▶   ↻   CHƠI LẠI MÀN HIỆN TẠI", selectedOption == 0);
            drawChoiceButton(gc, menuBtnX, menuBtnY, menuBtnW, menuBtnH,
                    "⌂   VỀ MENU CHÍNH", selectedOption == 1);

            gc.setTextAlign(TextAlignment.CENTER);
            gc.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 12.5));
            gc.setFill(Color.web("#94A3B8"));
            gc.fillText("↑ / ↓ : Chọn   •   ENTER / SPACE : Xác nhận   •   R : Chơi lại",
                    boxX + boxW * 0.5, boxY + boxH - 12.0);
        } else {
            retryBtnW = 0;
            menuBtnW = 0;
            gc.setTextAlign(TextAlignment.RIGHT);
            if (ready) {
                gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13.5));
                gc.setFill(Color.web("#FACC15"));
                gc.fillText("Nhấn ENTER / SPACE để tiếp tục  ▶",
                        boxX + boxW - 32.0, boxY + boxH - 14.0);
            } else {
                gc.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 12.5));
                gc.setFill(Color.web("#64748B"));
                gc.fillText("Đang kể cốt truyện...", boxX + boxW - 32.0, boxY + boxH - 14.0);
            }
        }
    }

    private void drawChoiceButton(GraphicsContext gc, double x, double y, double w, double h, String label, boolean selected) {
        Color bg = selected ? Color.web("#7F1D1D") : Color.web("#111827");
        Color border = selected ? Color.web("#FACC15") : Color.web("#475569");
        Color dot = selected ? Color.web("#FACC15") : Color.web("#94A3B8");
        StoryCutsceneRenderer.drawPixelFrame(gc, x, y, w, h, bg, border, dot);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        gc.setFill(selected ? Color.web("#FEF08A") : Color.web("#E2E8F0"));
        gc.fillText(label, x + w * 0.5, y + 22.0);
    }

    @Override
    public void handleKeyPressed(KeyEvent e) {
        KeyCode code = e.getCode();
        if (code == KeyCode.LEFT || code == KeyCode.A) {
            if (currentIndex > 0) {
                currentIndex--;
                revealedChars = (currentIndex <= highestCompletedSlide)
                        ? slides.get(currentIndex).narrative().length()
                        : 0.0;
            }
            return;
        }
        if (!isCurrentSlideFullyRevealed()) {
            return;
        }
        if (isFinalSlide()) {
            if (code == KeyCode.R) {
                triggerRetry();
            } else if (code == KeyCode.UP || code == KeyCode.W) {
                selectedOption = 0;
            } else if (code == KeyCode.DOWN || code == KeyCode.S) {
                selectedOption = 1;
            } else if (code == KeyCode.ENTER || code == KeyCode.SPACE) {
                if (selectedOption == 0) {
                    triggerRetry();
                } else {
                    triggerMainMenu();
                }
            }
        } else if (code == KeyCode.ENTER || code == KeyCode.SPACE || code == KeyCode.RIGHT || code == KeyCode.D) {
            advanceSlide();
        }
    }

    @Override
    public void handleMouseClicked(MouseEvent e) {
        if (!isCurrentSlideFullyRevealed()) {
            return;
        }
        double mx = e.getX();
        double my = e.getY();

        if (isFinalSlide()) {
            if (quickRetryBtnW > 0 && mx >= quickRetryBtnX && mx <= quickRetryBtnX + quickRetryBtnW
                    && my >= quickRetryBtnY && my <= quickRetryBtnY + quickRetryBtnH) {
                triggerRetry();
                return;
            }
            if (retryBtnW > 0 && mx >= retryBtnX && mx <= retryBtnX + retryBtnW && my >= retryBtnY && my <= retryBtnY + retryBtnH) {
                selectedOption = 0;
                triggerRetry();
                return;
            }
            if (menuBtnW > 0 && mx >= menuBtnX && mx <= menuBtnX + menuBtnW && my >= menuBtnY && my <= menuBtnY + menuBtnH) {
                selectedOption = 1;
                triggerMainMenu();
            }
        } else {
            advanceSlide();
        }
    }

    private boolean isFinalSlide() {
        return currentIndex == slides.size() - 1;
    }

    private void advanceSlide() {
        if (!isCurrentSlideFullyRevealed()) {
            return;
        }
        if (currentIndex < slides.size() - 1) {
            currentIndex++;
            revealedChars = (currentIndex <= highestCompletedSlide)
                    ? slides.get(currentIndex).narrative().length()
                    : 0.0;
        }
    }

    private void triggerRetry() {
        GameState next = (retryStateFactory != null) ? retryStateFactory.get() : new MainMenuState(gsm);
        gsm.setState(next);
    }

    private void triggerMainMenu() {
        GameState menu = (menuStateFactory != null) ? menuStateFactory.get() : new MainMenuState(gsm);
        gsm.setState(menu);
    }
}