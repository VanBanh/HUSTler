package org.example.hustler;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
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
        Scene scene = new Scene(root, LOGIC_WIDTH, LOGIC_HEIGHT);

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
