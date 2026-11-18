package org.example.hustler;

import javafx.animation.AnimationTimer;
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
import org.example.hustler.entity.Player;
import org.example.hustler.item.BanhMiD3;
import org.example.hustler.item.ButChi2B;
import org.example.hustler.item.Item;
import org.example.hustler.item.ItemDropManager;
import org.example.hustler.item.LonBoHuc;
import org.example.hustler.item.TheSinhVien;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Ứng dụng game HUSTler: Con Đường Bách Khoa.
 * Tích hợp trọn vẹn các module của Thành viên 2:
 * - Player Controller (Coyote Time, Jump Buffering, Double Jump, Encapsulation).
 * - Combat Phản xạ (Hitbox, Cooldown, i-frames, Knockback).
 * - Vật phẩm Rơi & Kho đồ (Item Hierarchy, Polymorphism, Drop & Pickup).
 */
public class App extends Application {

    public static final double LOGIC_WIDTH = 1280;
    public static final double LOGIC_HEIGHT = 720;
    public static final double FLOOR_Y = 560.0;

    private Player player;
    private ItemDropManager dropManager;
    private final Set<KeyCode> activeKeys = new HashSet<>();
    private long lastNanoTime;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("HUSTler: Con Đường Bách Khoa — Thành Viên 2 (Player, Combat, Items)");

        Canvas canvas = new Canvas(LOGIC_WIDTH, LOGIC_HEIGHT);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        // Khởi tạo các hệ thống của Thành viên 2
        player = new Player(160, FLOOR_Y - 64);
        dropManager = new ItemDropManager();

        // Rải một số vật phẩm rơi trên mặt sàn làm mẫu
        dropManager.spawnDrop(new BanhMiD3(340, FLOOR_Y - 32), 340, FLOOR_Y - 32);
        dropManager.spawnDrop(new LonBoHuc(460, FLOOR_Y - 32), 460, FLOOR_Y - 32);
        dropManager.spawnDrop(new TheSinhVien(580, FLOOR_Y - 32), 580, FLOOR_Y - 32);
        dropManager.spawnDrop(new ButChi2B(700, FLOOR_Y - 32), 700, FLOOR_Y - 32);

        StackPane root = new StackPane(canvas);
        Scene scene = new Scene(root, LOGIC_WIDTH, LOGIC_HEIGHT);

        // Xử lý Input bàn phím
        scene.setOnKeyPressed(event -> {
            KeyCode code = event.getCode();
            activeKeys.add(code);

            // Bấm nhảy
            if (code == KeyCode.W || code == KeyCode.UP || code == KeyCode.SPACE) {
                player.triggerJump();
            }

            // Bấm đánh (Tấn công thường)
            if (code == KeyCode.J || code == KeyCode.K) {
                player.performAttack();
            }

            // Phím tắt dùng đồ trong túi (Phím 1, 2, 3, 4)
            if (code == KeyCode.DIGIT1) {
                player.getInventory().useItem(0, player);
            } else if (code == KeyCode.DIGIT2) {
                player.getInventory().useItem(1, player);
            } else if (code == KeyCode.DIGIT3) {
                player.getInventory().useItem(2, player);
            } else if (code == KeyCode.DIGIT4) {
                player.getInventory().useItem(3, player);
            }

            // Phím thử nghiệm kiểm thử: L (Nhận EXP để test Double Jump ở Lv 2)
            if (code == KeyCode.L) {
                player.addExp(60);
            }

            // Phím thử nghiệm kiểm thử: T (Tự nhận sát thương để test i-frames và knockback)
            if (code == KeyCode.T) {
                player.takeDamage(25.0, -260.0, -220.0);
            }

            // Thoát game
            if (code == KeyCode.ESCAPE) {
                primaryStage.close();
            }
        });

        scene.setOnKeyReleased(event -> activeKeys.remove(event.getCode()));

        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();

        // Game Loop theo Delta-Time
        lastNanoTime = System.nanoTime();
        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long currentNanoTime) {
                double deltaTime = (currentNanoTime - lastNanoTime) / 1_000_000_000.0;
                // Giới hạn max delta-time tránh giật lag đột ngột
                if (deltaTime > 0.05) {
                    deltaTime = 0.05;
                }
                lastNanoTime = currentNanoTime;

                update(deltaTime);
                render(gc);
            }
        };
        timer.start();
    }

    private void update(double deltaTime) {
        // Điều khiển di chuyển ngang
        double moveDir = 0.0;
        if (activeKeys.contains(KeyCode.A) || activeKeys.contains(KeyCode.LEFT)) {
            moveDir -= 1.0;
        }
        if (activeKeys.contains(KeyCode.D) || activeKeys.contains(KeyCode.RIGHT)) {
            moveDir += 1.0;
        }
        if (moveDir != 0.0) {
            player.moveHorizontal(moveDir);
        }

        // Cập nhật Player
        player.update(deltaTime);

        // Kiểm tra va chạm sàn (Floor Collision)
        if (player.getY() + player.getHeight() >= FLOOR_Y) {
            player.setOnGround(true, FLOOR_Y);
        } else {
            // Đang rơi lơ lửng trên không
            if (player.isOnGround()) {
                player.setOnGround(false, FLOOR_Y);
            }
        }

        // Cập nhật va chạm nhặt vật phẩm
        dropManager.update(deltaTime, player);
    }

    private void render(GraphicsContext gc) {
        // 1. Nền Canvas 1280x720
        gc.setFill(Color.web("#14141E"));
        gc.fillRect(0, 0, LOGIC_WIDTH, LOGIC_HEIGHT);

        // Khung viền thế giới
        gc.setStroke(Color.web("#2E2E42"));
        gc.setLineWidth(3);
        gc.strokeRect(10, 10, LOGIC_WIDTH - 20, LOGIC_HEIGHT - 20);

        // 2. Vẽ mặt sàn (Floor)
        gc.setFill(Color.web("#2B2B3D"));
        gc.fillRect(0, FLOOR_Y, LOGIC_WIDTH, LOGIC_HEIGHT - FLOOR_Y);
        gc.setStroke(Color.web("#4E95FF"));
        gc.setLineWidth(2.5);
        gc.strokeLine(0, FLOOR_Y, LOGIC_WIDTH, FLOOR_Y);

        // Lưới gạch sàn hành lang D3
        gc.setStroke(Color.web("#3A3A54"));
        gc.setLineWidth(1.0);
        for (double gx = 0; gx < LOGIC_WIDTH; gx += 64) {
            gc.strokeLine(gx, FLOOR_Y, gx, LOGIC_HEIGHT);
        }

        // 3. Vẽ vật phẩm rơi
        dropManager.render(gc);

        // 4. Vẽ Player & Attack Hitbox
        player.render(gc);

        // 5. Vẽ HUD thông số nhân vật (Stats & Game Feel Indicators)
        renderHUD(gc);
    }

    private void renderHUD(GraphicsContext gc) {
        // Bảng thông số góc trên trái
        gc.setFill(Color.color(0.1, 0.1, 0.16, 0.85));
        gc.fillRoundRect(24, 24, 460, 175, 12, 12);
        gc.setStroke(Color.web("#4E95FF"));
        gc.setLineWidth(1.5);
        gc.strokeRoundRect(24, 24, 460, 175, 12, 12);

        // Tiêu đề & Cấp độ
        gc.setFill(Color.web("#50E3C2"));
        gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 18));
        gc.fillText("SINH VIÊN HUST — CẤP ĐỘ " + player.getLvl(), 40, 52);

        // Thanh HP
        gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 13));
        gc.setFill(Color.web("#E0E0EC"));
        gc.fillText(String.format("HP: %.0f / %.0f", player.getHp(), player.getMaxHp()), 40, 75);

        gc.setFill(Color.web("#333344"));
        gc.fillRoundRect(150, 64, 220, 14, 6, 6);
        double hpRatio = Math.max(0.0, player.getHp() / player.getMaxHp());
        gc.setFill(Color.web("#E74C3C"));
        gc.fillRoundRect(150, 64, 220 * hpRatio, 14, 6, 6);

        // Thanh EXP
        gc.fillText(String.format("EXP: %.0f / %.0f", player.getExp(), player.getMaxExp()), 40, 100);
        gc.setFill(Color.web("#333344"));
        gc.fillRoundRect(150, 89, 220, 14, 6, 6);
        double expRatio = Math.max(0.0, player.getExp() / player.getMaxExp());
        gc.setFill(Color.web("#F1C40F"));
        gc.fillRoundRect(150, 89, 220 * expRatio, 14, 6, 6);

        // Các chỉ số phụ
        gc.setFont(Font.font("SansSerif", FontWeight.NORMAL, 13));
        gc.setFill(Color.web("#A0A0B8"));
        gc.fillText(String.format("ATK: %.0f   |   DEF: %.0f   |   SPD: %.0f px/s",
                player.getAtk(), player.getDef(), player.getSpd()), 40, 128);

        // Trạng thái Game Feel
        String doubleJumpStatus = (player.getLvl() >= 2)
                ? (player.canDoubleJump() ? "SẴN SÀNG" : "ĐÃ DÙNG")
                : "KHÓA (Cần Lv 2)";
        String coyoteStatus = player.getCoyoteTimer() > 0 ? "HOẠT ĐỘNG" : "HẾT";
        String iFrameStatus = player.isInvincible() ? "BẤT TỬ" : "BÌNH THƯỜNG";

        gc.fillText("Double Jump: " + doubleJumpStatus + "   |   Coyote: " + coyoteStatus + "   |   Phản xạ: " + iFrameStatus, 40, 152);

        // Thanh hướng dẫn điều khiển góc dưới
        gc.setFill(Color.web("#808098"));
        gc.setFont(Font.font("SansSerif", FontWeight.NORMAL, 13));
        gc.fillText("Phím: [A][D] Di chuyển | [W]/[SPACE] Nhảy (Coyote Time & Double Jump) | [J] Đánh thường | [1..4] Dùng Item | [L] +60 EXP | [T] Thử đòn", 40, 595);

        // Hiển thị Túi đồ (Inventory)
        renderInventoryHUD(gc);
    }

    private void renderInventoryHUD(GraphicsContext gc) {
        List<Item> items = player.getInventory().getItems();
        double startX = 720;
        double startY = 24;
        double slotSize = 48;
        double slotGap = 10;

        gc.setFill(Color.color(0.1, 0.1, 0.16, 0.85));
        gc.fillRoundRect(startX, startY, 530, 95, 12, 12);
        gc.setStroke(Color.web("#50E3C2"));
        gc.setLineWidth(1.5);
        gc.strokeRoundRect(startX, startY, 530, 95, 12, 12);

        gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 14));
        gc.setFill(Color.web("#50E3C2"));
        gc.fillText("TÚI ĐỒ (INVENTORY) — Bấm phím 1..4 để kích hoạt", startX + 16, startY + 24);

        for (int i = 0; i < 6; i++) {
            double slotX = startX + 16 + i * (slotSize + slotGap);
            double slotY = startY + 34;

            // Ô đồ
            gc.setFill(Color.web("#1E1E2C"));
            gc.fillRoundRect(slotX, slotY, slotSize, slotSize, 8, 8);
            gc.setStroke(Color.web("#3A3A54"));
            gc.setLineWidth(1.2);
            gc.strokeRoundRect(slotX, slotY, slotSize, slotSize, 8, 8);

            // Số thứ tự phím
            gc.setFill(Color.web("#666688"));
            gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 10));
            gc.fillText(String.valueOf(i + 1), slotX + 4, slotY + 12);

            // Nếu ô có vật phẩm thì vẽ icon
            if (i < items.size()) {
                Item item = items.get(i);
                double originalX = item.getX();
                double originalY = item.getY();
                item.setX(slotX + 8);
                item.setY(slotY + 10);
                item.render(gc);
                item.setX(originalX);
                item.setY(originalY);
            }
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
