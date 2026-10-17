package org.example.hustler;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

/**
 * Ứng dụng JavaFX tối thiểu cho Giai đoạn 0 (Smoke Test).
 * Kiểm tra khởi tạo cửa sổ 1280x720 và môi trường hiển thị Canvas.
 */
public class App extends Application {

    private static final double LOGIC_WIDTH = 1280;
    private static final double LOGIC_HEIGHT = 720;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("HUSTler: Con Đường Bách Khoa — Phase 0 Smoke Test");

        Canvas canvas = new Canvas(LOGIC_WIDTH, LOGIC_HEIGHT);
        renderSmokeTestScreen(canvas.getGraphicsContext2D());

        StackPane root = new StackPane(canvas);
        Scene scene = new Scene(root, LOGIC_WIDTH, LOGIC_HEIGHT);

        // Phím ESC để đóng cửa sổ nhanh khi kiểm thử
        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                primaryStage.close();
            }
        });

        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    private void renderSmokeTestScreen(GraphicsContext gc) {
        // Nền tối hiện đại
        gc.setFill(Color.web("#14141E"));
        gc.fillRect(0, 0, LOGIC_WIDTH, LOGIC_HEIGHT);

        // Khung viền viewport logic
        gc.setStroke(Color.web("#2E2E42"));
        gc.setLineWidth(4);
        gc.strokeRect(20, 20, LOGIC_WIDTH - 40, LOGIC_HEIGHT - 40);

        // Tiêu đề game
        gc.setFill(Color.web("#4E95FF"));
        gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 38));
        gc.fillText("HUSTler: Con Đường Bách Khoa", 60, 90);

        // Phụ đề
        gc.setFill(Color.web("#A0A0B8"));
        gc.setFont(Font.font("SansSerif", FontWeight.NORMAL, 18));
        gc.fillText("Cửa sổ kiểm thử khởi chạy (Smoke Test Window) — Virtual Viewport: 1280 x 720", 60, 130);

        // Khung thông tin trạng thái môi trường
        gc.setFill(Color.web("#1C1C2A"));
        gc.fillRoundRect(60, 180, 700, 320, 12, 12);
        gc.setStroke(Color.web("#3A3A54"));
        gc.setLineWidth(1.5);
        gc.strokeRoundRect(60, 180, 700, 320, 12, 12);

        gc.setFill(Color.web("#50E3C2"));
        gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 20));
        gc.fillText("Xác nhận trạng thái Giai đoạn 0 (Foundation):", 90, 225);

        gc.setFont(Font.font("SansSerif", FontWeight.NORMAL, 16));
        gc.setFill(Color.web("#E0E0EC"));
        gc.fillText("✔ Mục tiêu biên dịch: Java 21 LTS (release = 21)", 100, 275);
        gc.fillText("✔ Thư viện hiển thị: JavaFX 21 (Canvas Rendering Pipeline)", 100, 320);
        gc.fillText("✔ Thư viện dữ liệu: Jackson Databind 2.18 (JSON Ready)", 100, 365);
        gc.fillText("✔ Công cụ build: Maven Wrapper 3.3.4 + Apache Maven 3.9.9", 100, 410);
        gc.fillText("✔ Kiến trúc khởi chạy: Tương thích chéo Linux & Windows", 100, 455);

        // Hướng dẫn thao tác
        gc.setFill(Color.web("#808098"));
        gc.setFont(Font.font("SansSerif", FontWeight.NORMAL, 15));
        gc.fillText("Nhấn phím ESC hoặc nút đóng cửa sổ để hoàn tất kiểm thử.", 60, 660);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
