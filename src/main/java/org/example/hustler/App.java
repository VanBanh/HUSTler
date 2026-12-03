package org.example.hustler;

import javafx.application.Application;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.NumberBinding;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Screen;
import javafx.stage.Stage;
import org.example.hustler.core.GameLoop;

/**
 * Ứng dụng JavaFX chính của dự án HUSTler: Con Đường Bách Khoa.
 */
public class App extends Application {

    public static final double LOGIC_WIDTH = GameLoop.VIEWPORT_WIDTH;
    public static final double LOGIC_HEIGHT = GameLoop.VIEWPORT_HEIGHT;

    private GameLoop gameLoop;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("HUSTler: Con Đường Bách Khoa — Side-Scrolling Action & Boss AI (1920x1080)");

        Canvas canvas = new Canvas(LOGIC_WIDTH, LOGIC_HEIGHT);
        canvas.setFocusTraversable(true);

        StackPane root = new StackPane(canvas);
        root.setMinSize(0, 0);
        root.setStyle("-fx-background-color: #0E101A;");

        Rectangle2D visualBounds = Screen.getPrimary().getVisualBounds();
        double initialW = Math.min(LOGIC_WIDTH, Math.max(960.0, visualBounds.getWidth() * 0.94));
        double initialH = Math.min(LOGIC_HEIGHT, Math.max(540.0, visualBounds.getHeight() * 0.90));
        if (initialW < LOGIC_WIDTH || initialH < LOGIC_HEIGHT) {
            double fitScale = Math.min(initialW / LOGIC_WIDTH, initialH / LOGIC_HEIGHT);
            initialW = Math.floor(LOGIC_WIDTH * fitScale);
            initialH = Math.floor(LOGIC_HEIGHT * fitScale);
        }

        Scene scene = new Scene(root, initialW, initialH, Color.web("#0E101A"));

        // Tự động co giãn khung vẽ 16:9 (1920x1080) theo kích thước cửa sổ và màn hình DPI scaling
        NumberBinding viewportScale = Bindings.min(
                scene.widthProperty().divide(LOGIC_WIDTH),
                scene.heightProperty().divide(LOGIC_HEIGHT)
        );
        canvas.scaleXProperty().bind(viewportScale);
        canvas.scaleYProperty().bind(viewportScale);

        gameLoop = new GameLoop(canvas.getGraphicsContext2D(), scene);

        // Bắt phím ESC bằng EventFilter để không ghi đè bất kỳ bộ lắng nghe phím nào của GameLoop
        scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                gameLoop.stop();
                primaryStage.close();
            }
        });

        primaryStage.setScene(scene);
        primaryStage.setResizable(true);
        primaryStage.show();

        canvas.requestFocus();
        gameLoop.start();
    }

    @Override
    public void stop() {
        if (gameLoop != null) {
            gameLoop.stop();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
