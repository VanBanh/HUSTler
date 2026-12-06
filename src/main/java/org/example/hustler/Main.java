package org.example.hustler;

import org.example.hustler.graphics.AudioAssetsShowcaseApp;

/**
 * Entry point độc lập cho dự án HUSTler.
 * <p>
 * Áp dụng JavaFX Bootstrap Pattern (không kế thừa trực tiếp từ {@link javafx.application.Application})
 * giúp khởi chạy ứng dụng trơn tru trên cả Linux và Windows, tránh lỗi thiếu JavaFX runtime modules
 * khi chạy từ dòng lệnh hoặc đóng gói file JAR.
 */
public class Main {
    public static void main(String[] args) {
        AudioAssetsShowcaseApp.main(args);
    }
}
