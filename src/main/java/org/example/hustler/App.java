package org.example.hustler;

import javafx.application.Application;
import javafx.stage.Stage;
import org.example.hustler.core.GameEngine;
import org.example.hustler.core.GameWindow;

/**
 * Lớp khởi chạy ứng dụng JavaFX cho HUSTler: Con Đường Bách Khoa.
 * <p>
 * Tuân thủ nghiêm ngặt nguyên lý Single Responsibility Principle (SRP):
 * Lớp này chỉ chịu trách nhiệm khởi tạo cửa sổ GameWindow và chuyển giao
 * toàn quyền điều phối game loop cho GameEngine.
 */
public class App extends Application {

    @Override
    public void start(Stage primaryStage) {
        // 1. Khởi tạo cửa sổ game hỗ trợ khóa tỷ lệ 16:9, auto-scale và phím tắt độ phân giải
        GameWindow gameWindow = new GameWindow(primaryStage);

        // 2. Khởi tạo động cơ điều phối game và bắt đầu vòng lặp
        GameEngine gameEngine = new GameEngine(gameWindow);
        gameEngine.start();

        // 3. Hiển thị cửa sổ
        gameWindow.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
