package org.example.hustler;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import org.example.hustler.audio.SoundManager;
import org.example.hustler.state.GameStateManager;
import org.example.hustler.state.IntegratedPlayingState;
import org.example.hustler.state.IntroStoryState;
import org.example.hustler.state.MainMenuState;

public class App extends Application {

    private static final double LOGIC_WIDTH = 1280;
    private static final double LOGIC_HEIGHT = 720;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("HUSTler: Học Kỳ Cuối");

        Canvas canvas = new Canvas(LOGIC_WIDTH, LOGIC_HEIGHT);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        GameStateManager gsm = new GameStateManager();
        gsm.setMainMenuFactory(() -> new MainMenuState(
                gsm,
                () -> new IntroStoryState(gsm, () -> new IntegratedPlayingState(gsm))
        ));
        gsm.setState(gsm.createMainMenuState());

        StackPane root = new StackPane(canvas);
        Scene scene = new Scene(root, LOGIC_WIDTH, LOGIC_HEIGHT);

        scene.setOnKeyPressed(gsm::handleKeyPressed);
        scene.setOnKeyReleased(gsm::handleKeyReleased);
        scene.setOnMouseMoved(gsm::handleMouseMoved);
        scene.setOnMouseClicked(gsm::handleMouseClicked);

        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.focusedProperty().addListener((obs, wasFocused, isFocused) -> {
            if (!isFocused) {
                gsm.onWindowFocusLost();
            }
        });
        primaryStage.setOnCloseRequest(event -> SoundManager.getInstance().dispose());
        primaryStage.show();

        new AnimationTimer() {
            private long lastTime = System.nanoTime();

            @Override
            public void handle(long now) {
                double deltaTime = Math.min((now - lastTime) / 1_000_000_000.0, 0.05);
                lastTime = now;

                gsm.update(deltaTime);
                gsm.render(gc);
            }
        }.start();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
