package org.example.hustler.core;

import javafx.animation.PauseTransition;
import javafx.beans.value.ChangeListener;
import javafx.geometry.Point2D;
import javafx.scene.CacheHint;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.transform.Scale;
import javafx.stage.Stage;
import javafx.util.Duration;

public class GameWindow {

    public static final double LOGICAL_WIDTH = 1280.0;
    public static final double LOGICAL_HEIGHT = 720.0;
    public static final double TARGET_WIDTH = LOGICAL_WIDTH;
    public static final double TARGET_HEIGHT = LOGICAL_HEIGHT;
    public static final double ASPECT_RATIO = LOGICAL_WIDTH / LOGICAL_HEIGHT;
    public static final String DEFAULT_TITLE = "HUSTler: Con Đường Bách Khoa — Đại học Bách Khoa Hà Nội";

    private static final Color LETTERBOX_COLOR = Color.web("#0B0B12");

    private final Stage stage;
    private final Canvas canvas;
    private final GraphicsContext gc;
    private final Scene scene;
    private final Pane root;
    private final Scale scaleTransform;

    // Debouncer ngăn gọi các hàm OS nặng (setTitle, resize Stage) hàng trăm lần/giây
    private final PauseTransition titleUpdateDebouncer;
    private final PauseTransition aspectSnapDebouncer;

    private double currentScale = 1.0;
    private String baseTitle;
    private boolean showDebugHudInTitle = true;

    private boolean enforceAspectRatio = false;
    private boolean adjustingRatio = false;
    private double lastSceneWidth;
    private double lastSceneHeight;

    private double dragOffsetX = 0.0;
    private double dragOffsetY = 0.0;
    private boolean isDraggingWindow = false;

    public GameWindow(Stage stage) {
        this(stage, DEFAULT_TITLE, LOGICAL_WIDTH, LOGICAL_HEIGHT);
    }

    public GameWindow(Stage stage, String title, double initialWidth, double initialHeight) {
        this.stage = stage;
        this.baseTitle = (title != null && !title.isBlank()) ? title : DEFAULT_TITLE;
        this.lastSceneWidth = initialWidth;
        this.lastSceneHeight = initialHeight;

        // 1. Khởi tạo Canvas cố định 1280x720 và tối ưu GPU cache khi scale
        this.canvas = new Canvas(LOGICAL_WIDTH, LOGICAL_HEIGHT);
        this.canvas.setCache(true);
        this.canvas.setCacheHint(CacheHint.SPEED);
        this.gc = canvas.getGraphicsContext2D();

        // Dùng Scale transform với tâm (0, 0) để tính vị trí chính xác mà không tốn chi phí layout
        this.scaleTransform = new Scale(1.0, 1.0, 0.0, 0.0);
        this.canvas.getTransforms().add(scaleTransform);

        // 2. Dùng Pane thường thay cho StackPane để tránh re-layout mỗi pixel khi resize
        this.root = new Pane(canvas);
        this.root.setStyle("-fx-background-color: #0B0B12;");

        // 3. Khởi tạo Scene
        this.scene = new Scene(root, initialWidth, initialHeight, LETTERBOX_COLOR);

        // 4. Cấu hình Stage
        this.stage.setTitle(baseTitle);
        this.stage.setScene(scene);
        this.stage.setMinWidth(640.0);
        this.stage.setMinHeight(360.0);
        this.stage.setResizable(true);
        this.stage.setFullScreenExitHint("");
        this.stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);

        // 5. Khởi tạo bộ trì hoãn (Debounce) cho các thao tác nặng của OS
        this.titleUpdateDebouncer = new PauseTransition(Duration.millis(150));
        this.titleUpdateDebouncer.setOnFinished(e -> updateWindowTitleNow());

        this.aspectSnapDebouncer = new PauseTransition(Duration.millis(120));
        this.aspectSnapDebouncer.setOnFinished(e -> adjustStageAspectRatio());

        setupAutoResolutionScaling();
        setupAspectRatioConstraint();
        setupResolutionShortcuts();
        setupWindowDragging();

        this.stage.centerOnScreen();
    }

    private void setupAutoResolutionScaling() {
        ChangeListener<Number> resizeListener = (obs, oldVal, newVal) -> updateScale();
        scene.widthProperty().addListener(resizeListener);
        scene.heightProperty().addListener(resizeListener);
    }

    private void setupAspectRatioConstraint() {
        ChangeListener<Number> aspectListener = (obs, oldVal, newVal) -> {
            if (!enforceAspectRatio || adjustingRatio || stage.isFullScreen() || stage.isMaximized()) {
                return;
            }
            // Chỉ snap lại tỷ lệ 16:9 sau khi tay người dùng dừng kéo 120ms để tránh giằng co với OS
            aspectSnapDebouncer.playFromStart();
        };

        stage.widthProperty().addListener(aspectListener);
        stage.heightProperty().addListener(aspectListener);
    }

    private void adjustStageAspectRatio() {
        if (!enforceAspectRatio || adjustingRatio || stage.isFullScreen() || stage.isMaximized()) {
            return;
        }

        double currentStageW = stage.getWidth();
        double currentStageH = stage.getHeight();
        double currentSceneW = scene.getWidth();
        double currentSceneH = scene.getHeight();

        if (currentSceneW <= 0 || currentSceneH <= 0 || currentStageW <= 0 || currentStageH <= 0) {
            return;
        }

        double expectedSceneH = currentSceneW / ASPECT_RATIO;
        if (Math.abs(currentSceneH - expectedSceneH) <= 2.0) {
            lastSceneWidth = currentSceneW;
            lastSceneHeight = currentSceneH;
            return;
        }

        double decorW = Math.max(0.0, currentStageW - currentSceneW);
        double decorH = Math.max(0.0, currentStageH - currentSceneH);

        double deltaW = Math.abs(currentSceneW - lastSceneWidth);
        double deltaH = Math.abs(currentSceneH - lastSceneHeight);

        adjustingRatio = true;
        try {
            if (deltaW >= deltaH * ASPECT_RATIO) {
                double targetSceneH = Math.round(currentSceneW / ASPECT_RATIO);
                lastSceneWidth = currentSceneW;
                lastSceneHeight = targetSceneH;
                stage.setHeight(targetSceneH + decorH);
            } else {
                double targetSceneW = Math.round(currentSceneH * ASPECT_RATIO);
                lastSceneWidth = targetSceneW;
                lastSceneHeight = currentSceneH;
                stage.setWidth(targetSceneW + decorW);
            }
        } finally {
            adjustingRatio = false;
        }
    }

    /**
     * Hàm này chạy cực nhẹ (dưới 0.05ms) ở tốc độ 60-144Hz khi đang kéo cửa sổ.
     */
    public void updateScale() {
        double sceneWidth = scene.getWidth();
        double sceneHeight = scene.getHeight();

        if (sceneWidth <= 0 || sceneHeight <= 0) {
            return;
        }

        double scaleX = sceneWidth / LOGICAL_WIDTH;
        double scaleY = sceneHeight / LOGICAL_HEIGHT;
        this.currentScale = Math.min(scaleX, scaleY);

        // Cập nhật ma trận phóng đại quanh gốc (0, 0)
        scaleTransform.setX(currentScale);
        scaleTransform.setY(currentScale);

        // Căn giữa thủ công để tạo Letterbox mà không tốn chi phí layout của StackPane
        double scaledW = LOGICAL_WIDTH * currentScale;
        double scaledH = LOGICAL_HEIGHT * currentScale;
        canvas.setTranslateX((sceneWidth - scaledW) / 2.0);
        canvas.setTranslateY((sceneHeight - scaledH) / 2.0);

        // Trì hoãn việc đổi Title của OS để tránh nghẽn luồng UI
        titleUpdateDebouncer.playFromStart();
    }

    private void updateWindowTitleNow() {
        if (!showDebugHudInTitle) {
            stage.setTitle(baseTitle);
            return;
        }
        String ratioStatus = enforceAspectRatio ? "Khóa 16:9: BẬT" : "Khóa 16:9: TẮT";
        String resText = String.format(" [%.0fx%.0f | Scale: %.2fx | %s | F4: Khóa/Mở | F1..F3: Res | F11: Fullscreen]",
                scene.getWidth(), scene.getHeight(), currentScale, ratioStatus);
        stage.setTitle(baseTitle + resText);
    }

    private void setupResolutionShortcuts() {
        scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            KeyCode code = event.getCode();
            switch (code) {
                case F1 -> { setResolution(1280, 720); event.consume(); }
                case F2 -> { setResolution(1600, 900); event.consume(); }
                case F3 -> { setResolution(1920, 1080); event.consume(); }
                case F4 -> { setEnforceAspectRatio(!enforceAspectRatio); event.consume(); }
                case F11 -> { toggleFullScreen(); event.consume(); }
                default -> {}
            }
        });
    }

    public void setResolution(double targetWidth, double targetHeight) {
        if (stage.isFullScreen()) {
            stage.setFullScreen(false);
        }

        double decorW = Math.max(0.0, stage.getWidth() - scene.getWidth());
        double decorH = Math.max(0.0, stage.getHeight() - scene.getHeight());

        adjustingRatio = true;
        try {
            lastSceneWidth = targetWidth;
            lastSceneHeight = targetHeight;
            stage.setWidth(targetWidth + decorW);
            stage.setHeight(targetHeight + decorH);
            stage.centerOnScreen();
        } finally {
            adjustingRatio = false;
        }
        updateScale();
        updateWindowTitleNow();
    }

    public void toggleFullScreen() {
        stage.setFullScreen(!stage.isFullScreen());
    }

    private void setupWindowDragging() {
        scene.addEventFilter(MouseEvent.MOUSE_PRESSED, event -> {
            if (event.isPrimaryButtonDown() && event.isAltDown() && !stage.isFullScreen()) {
                isDraggingWindow = true;
                dragOffsetX = stage.getX() - event.getScreenX();
                dragOffsetY = stage.getY() - event.getScreenY();
                event.consume();
            }
        });

        scene.addEventFilter(MouseEvent.MOUSE_DRAGGED, event -> {
            if (isDraggingWindow && event.isPrimaryButtonDown()) {
                stage.setX(event.getScreenX() + dragOffsetX);
                stage.setY(event.getScreenY() + dragOffsetY);
                event.consume();
            }
        });

        scene.addEventFilter(MouseEvent.MOUSE_RELEASED, event -> {
            if (isDraggingWindow) {
                isDraggingWindow = false;
                event.consume();
            }
        });
    }

    public void setEnforceAspectRatio(boolean enforce) {
        this.enforceAspectRatio = enforce;
        if (enforce) {
            adjustStageAspectRatio();
        }
        updateScale();
        updateWindowTitleNow();
    }

    public boolean isEnforceAspectRatio() {
        return enforceAspectRatio;
    }

    public void setShowDebugHudInTitle(boolean show) {
        this.showDebugHudInTitle = show;
        updateWindowTitleNow();
    }

    public double toLogicalX(double sceneX) {
        if (currentScale <= 0.0) return 0.0;
        double actualRenderW = LOGICAL_WIDTH * currentScale;
        double offsetX = (scene.getWidth() - actualRenderW) / 2.0;
        return (sceneX - offsetX) / currentScale;
    }

    public double toLogicalY(double sceneY) {
        if (currentScale <= 0.0) return 0.0;
        double actualRenderH = LOGICAL_HEIGHT * currentScale;
        double offsetY = (scene.getHeight() - actualRenderH) / 2.0;
        return (sceneY - offsetY) / currentScale;
    }

    public Point2D toLogicalPoint(double sceneX, double sceneY) {
        return new Point2D(toLogicalX(sceneX), toLogicalY(sceneY));
    }

    public boolean isInsideGameViewport(double sceneX, double sceneY) {
        double lx = toLogicalX(sceneX);
        double ly = toLogicalY(sceneY);
        return lx >= 0.0 && lx <= LOGICAL_WIDTH && ly >= 0.0 && ly <= LOGICAL_HEIGHT;
    }

    public void show() {
        stage.show();
        updateScale();
        updateWindowTitleNow();
    }

    public void setTitle(String title) {
        this.baseTitle = title;
        updateWindowTitleNow();
    }

    public Stage getStage() { return stage; }
    public Scene getScene() { return scene; }
    public Canvas getCanvas() { return canvas; }
    public GraphicsContext getGraphicsContext() { return gc; }
    public Pane getRoot() { return root; }
    public double getLogicalWidth() { return LOGICAL_WIDTH; }
    public double getLogicalHeight() { return LOGICAL_HEIGHT; }
    public double getCurrentScale() { return currentScale; }
}