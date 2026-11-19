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
import org.example.hustler.combat.AttackHitbox;
import org.example.hustler.combat.CombatManager;
import org.example.hustler.entity.Player;
import org.example.hustler.entity.TrainingDummy;
import org.example.hustler.item.BanhMiD3;
import org.example.hustler.item.ButChi2B;
import org.example.hustler.item.EquipmentItem;
import org.example.hustler.item.Item;
import org.example.hustler.item.ItemDropManager;
import org.example.hustler.item.LonBoHuc;
import org.example.hustler.item.TheSinhVien;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

/**
 * Ứng dụng game HUSTler: Con Đường Bách Khoa.
 * Tích hợp trọn vẹn toàn bộ các tính năng nâng cấp:
 * 1. Di chuyển chuẩn xác, triệt tiêu trôi quán tính khi dừng.
 * 2. Double Jump hoạt động mượt mà và trực quan.
 * 3. Phím [S] để nhặt đồ thủ công (không tự động nhặt).
 * 4. Kỹ năng Dash (phím [L]) lướt né đòn.
 * 5. Hệ thống Combo đa dạng: [J] Đánh thường, [K] Đánh mạnh, [W/S] + [J/K].
 * 6. Chiêu cuối [U] (50 Năng lượng), [I] (100 Năng lượng) và combo [W/S] + [U/I].
 * 7. Thanh năng lượng sạc theo sát thương khi đánh quái hoặc khi dính đòn.
 * 8. Kho đồ nâng cấp với phản hồi trực quan khi tiêu hao hoặc trang bị.
 */
public class App extends Application {

    public static final double LOGIC_WIDTH = 1280;
    public static final double LOGIC_HEIGHT = 720;
    public static final double FLOOR_Y = 560.0;

    private Player player;
    private TrainingDummy dummy;
    private ItemDropManager dropManager;
    private final Set<KeyCode> activeKeys = new HashSet<>();
    private final List<DamagePopup> damagePopups = new ArrayList<>();
    private long lastNanoTime;
    private String notificationMessage = "";
    private double notificationTimer = 0.0;

    // Lớp hiển thị số sát thương nhảy lên khi đánh trúng mục tiêu
    private static class DamagePopup {
        double x, y;
        final String text;
        final Color color;
        double life = 0.6;

        DamagePopup(double x, double y, String text, Color color) {
            this.x = x;
            this.y = y;
            this.text = text;
            this.color = color;
        }

        void update(double dt) {
            y -= 45.0 * dt;
            life -= dt;
        }

        void render(GraphicsContext gc) {
            if (life <= 0) return;
            gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 15));
            gc.setFill(color);
            gc.fillText(text, x, y);
        }
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("HUSTler: Con Đường Bách Khoa — Hệ Thống Combat, Combo & Năng Lượng");

        Canvas canvas = new Canvas(LOGIC_WIDTH, LOGIC_HEIGHT);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        // Khởi tạo các thực thể
        player = new Player(140, FLOOR_Y - 64);
        dummy = new TrainingDummy(820, FLOOR_Y - 68);
        dropManager = new ItemDropManager();

        // Sinh các vật phẩm mẫu trên mặt sàn
        dropManager.spawnDrop(new BanhMiD3(320, FLOOR_Y - 32), 320, FLOOR_Y - 32);
        dropManager.spawnDrop(new LonBoHuc(430, FLOOR_Y - 32), 430, FLOOR_Y - 32);
        dropManager.spawnDrop(new TheSinhVien(540, FLOOR_Y - 32), 540, FLOOR_Y - 32);
        dropManager.spawnDrop(new ButChi2B(650, FLOOR_Y - 32), 650, FLOOR_Y - 32);

        StackPane root = new StackPane(canvas);
        Scene scene = new Scene(root, LOGIC_WIDTH, LOGIC_HEIGHT);

        // Xử lý Input phím bấm
        scene.setOnKeyPressed(event -> {
            KeyCode code = event.getCode();
            activeKeys.add(code);

            boolean upHeld = activeKeys.contains(KeyCode.W) || activeKeys.contains(KeyCode.UP);
            boolean downHeld = activeKeys.contains(KeyCode.S) || activeKeys.contains(KeyCode.DOWN);

            // 1. Phím Nhảy & Double Jump: Phím SPACE hoặc phím W (khi không giữ cùng tổ hợp tấn công)
            if (code == KeyCode.SPACE) {
                player.triggerJump();
            } else if (code == KeyCode.W && !isCombatKeyJustPressed(code)) {
                player.triggerJump();
            }

            // 2. Kỹ năng Dash (Lướt né đòn): Phím L
            if (code == KeyCode.L) {
                player.triggerDash();
            }

            // 3. Hệ thống Đòn đánh & Combo: Phím J, K, U, I
            if (code == KeyCode.J) {
                player.executeComboAttack(upHeld, downHeld, "J");
            } else if (code == KeyCode.K) {
                player.executeComboAttack(upHeld, downHeld, "K");
            } else if (code == KeyCode.U) {
                player.executeComboAttack(upHeld, downHeld, "U");
            } else if (code == KeyCode.I) {
                player.executeComboAttack(upHeld, downHeld, "I");
            }

            // 4. Phím tắt sử dụng vật phẩm trong túi đồ (1..6 cả phím số thường và Numpad)
            int itemSlotIndex = getItemSlotFromKey(code);
            if (itemSlotIndex >= 0) {
                useInventoryItem(itemSlotIndex);
            }

            // 5. Phím T: Thử nghiệm nhận đòn để kiểm tra Knockback, i-frames và sạc năng lượng
            if (code == KeyCode.T) {
                player.takeDamage(22.0, -280.0, -180.0);
                showDamagePopup(player.getX() + 10, player.getY() - 10, "-22 HP (Thử đòn)", Color.web("#FF5252"));
            }

            // Phím ESC: Thoát game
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
                if (deltaTime > 0.05) deltaTime = 0.05;
                lastNanoTime = currentNanoTime;

                update(deltaTime);
                render(gc);
            }
        };
        timer.start();
    }

    private boolean isCombatKeyJustPressed(KeyCode code) {
        return code == KeyCode.J || code == KeyCode.K || code == KeyCode.U || code == KeyCode.I;
    }

    private int getItemSlotFromKey(KeyCode code) {
        return switch (code) {
            case DIGIT1, NUMPAD1 -> 0;
            case DIGIT2, NUMPAD2 -> 1;
            case DIGIT3, NUMPAD3 -> 2;
            case DIGIT4, NUMPAD4 -> 3;
            case DIGIT5, NUMPAD5 -> 4;
            case DIGIT6, NUMPAD6 -> 5;
            default -> -1;
        };
    }

    private void useInventoryItem(int index) {
        List<Item> items = player.getInventory().getItems();
        if (index < 0 || index >= items.size()) {
            return;
        }
        Item item = items.get(index);
        String name = item.getName();
        boolean success = player.getInventory().useItem(index, player);

        if (success) {
            if (item instanceof EquipmentItem eq) {
                String status = eq.isEquipped() ? "ĐÃ TRANG BỊ" : "ĐÃ THÁO";
                notificationMessage = status + ": " + name;
            } else {
                notificationMessage = "ĐÃ SỬ DỤNG: " + name;
            }
            notificationTimer = 1.2;
        }
    }

    private void update(double deltaTime) {
        // 1. Di chuyển ngang: Nếu không ấn A hoặc D thì DỪNG NGAY, không trôi
        double moveDir = 0.0;
        if (activeKeys.contains(KeyCode.A) || activeKeys.contains(KeyCode.LEFT)) {
            moveDir -= 1.0;
        }
        if (activeKeys.contains(KeyCode.D) || activeKeys.contains(KeyCode.RIGHT)) {
            moveDir += 1.0;
        }
        player.moveHorizontal(moveDir);

        // 2. Cập nhật Player
        player.update(deltaTime);

        // Kiểm tra va chạm sàn cho Player
        if (player.getY() + player.getHeight() >= FLOOR_Y) {
            player.setOnGround(true, FLOOR_Y);
        } else {
            if (player.isOnGround()) {
                player.setOnGround(false, FLOOR_Y);
            }
        }

        // 3. Cập nhật Quái vật / Hình nộm luyện tập
        dummy.update(deltaTime, FLOOR_Y);

        // 4. Xử lý va chạm Đòn đánh của Player lên Dummy
        AttackHitbox attack = player.getCurrentAttack();
        if (attack != null && attack.isActive() && !attack.hasHitTarget()) {
            double damageDealt = CombatManager.resolveAttack(attack, dummy);
            if (damageDealt > 0) {
                // SẠC NĂNG LƯỢNG CHO PLAYER: Tăng theo năng lượng cơ bản của kỹ năng + lượng sát thương gây ra
                double energyGain = attack.getEnergyGenerated() + (damageDealt * 0.15);
                player.addEnergy(energyGain);

                // Hiển thị số sát thương nhảy lên
                Color damageColor = attack.getType().isSuperUltimate() ? Color.web("#F1C40F") :
                                   (attack.getType().isUltimate() ? Color.web("#00E5FF") : Color.web("#FF7675"));
                showDamagePopup(dummy.getX() + 10, dummy.getY() - 12, String.format("-%.0f", damageDealt), damageColor);
            }
        }

        // 5. Cập nhật nhặt đồ thủ công bằng phím [S]
        boolean pressingPickup = activeKeys.contains(KeyCode.S) || activeKeys.contains(KeyCode.DOWN);
        dropManager.update(deltaTime, player, pressingPickup);

        // 6. Cập nhật các hiệu ứng chữ bay (Damage popups)
        Iterator<DamagePopup> iterator = damagePopups.iterator();
        while (iterator.hasNext()) {
            DamagePopup popup = iterator.next();
            popup.update(deltaTime);
            if (popup.life <= 0) {
                iterator.remove();
            }
        }

        if (notificationTimer > 0) {
            notificationTimer -= deltaTime;
        }
    }

    private void showDamagePopup(double x, double y, String text, Color color) {
        damagePopups.add(new DamagePopup(x, y, text, color));
    }

    private void render(GraphicsContext gc) {
        // 1. Nền Canvas 1280x720
        gc.setFill(Color.web("#12121C"));
        gc.fillRect(0, 0, LOGIC_WIDTH, LOGIC_HEIGHT);

        // Khung viền thế giới
        gc.setStroke(Color.web("#2E2E42"));
        gc.setLineWidth(3);
        gc.strokeRect(10, 10, LOGIC_WIDTH - 20, LOGIC_HEIGHT - 20);

        // 2. Vẽ mặt sàn (Floor)
        gc.setFill(Color.web("#232332"));
        gc.fillRect(0, FLOOR_Y, LOGIC_WIDTH, LOGIC_HEIGHT - FLOOR_Y);
        gc.setStroke(Color.web("#4E95FF"));
        gc.setLineWidth(2.5);
        gc.strokeLine(0, FLOOR_Y, LOGIC_WIDTH, FLOOR_Y);

        // Lưới sàn hành lang
        gc.setStroke(Color.web("#32324A"));
        gc.setLineWidth(1.0);
        for (double gx = 0; gx < LOGIC_WIDTH; gx += 64) {
            gc.strokeLine(gx, FLOOR_Y, gx, LOGIC_HEIGHT);
        }

        // 3. Vẽ vật phẩm rơi (kèm gợi ý [S] Nhặt)
        dropManager.render(gc, player);

        // 4. Vẽ Quái vật / Hình nộm Dummy
        dummy.render(gc);

        // 5. Vẽ Player & Attack Hitbox
        player.render(gc);

        // 6. Vẽ các số sát thương bay lên
        for (DamagePopup popup : damagePopups) {
            popup.render(gc);
        }

        // 7. Vẽ HUD thông số nhân vật & Thanh Năng Lượng
        renderHUD(gc);

        // 8. Vẽ thông báo tương tác nếu có
        if (notificationTimer > 0 && !notificationMessage.isEmpty()) {
            gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 15));
            gc.setFill(Color.web("#50E3C2"));
            gc.fillText(notificationMessage, 450, 235);
        }
    }

    private void renderHUD(GraphicsContext gc) {
        // --- BẢNG THÔNG SỐ VÀ THANH NĂNG LƯỢNG GÓC TRÊN TRÁI ---
        gc.setFill(Color.color(0.08, 0.08, 0.14, 0.90));
        gc.fillRoundRect(24, 20, 480, 195, 12, 12);
        gc.setStroke(Color.web("#4E95FF"));
        gc.setLineWidth(1.5);
        gc.strokeRoundRect(24, 20, 480, 195, 12, 12);

        // Tiêu đề & Cấp độ
        gc.setFill(Color.web("#50E3C2"));
        gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 17));
        gc.fillText("SINH VIÊN HUST (NĂM 2) — CẤP ĐỘ " + player.getLvl(), 40, 46);

        // 1. THANH MÁU (HP)
        gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 12));
        gc.setFill(Color.web("#E0E0EC"));
        gc.fillText(String.format("MÁU (HP): %.0f / %.0f", player.getHp(), player.getMaxHp()), 40, 72);

        gc.setFill(Color.web("#2C2C3E"));
        gc.fillRoundRect(165, 61, 230, 14, 6, 6);
        double hpRatio = Math.max(0.0, player.getHp() / player.getMaxHp());
        gc.setFill(Color.web("#E74C3C"));
        gc.fillRoundRect(165, 61, 230 * hpRatio, 14, 6, 6);

        // 2. THANH NĂNG LƯỢNG (ENERGY) — Sạc khi gây hoặc nhận sát thương
        gc.setFill(Color.web("#00E5FF"));
        gc.fillText(String.format("NĂNG LƯỢNG: %.0f%%", player.getEnergy()), 40, 97);

        gc.setFill(Color.web("#2C2C3E"));
        gc.fillRoundRect(165, 86, 230, 14, 6, 6);
        double energyRatio = Math.max(0.0, Math.min(player.getEnergy() / player.getMaxEnergy(), 1.0));
        // Đổi màu vàng hoàng kim khi đầy 100%
        gc.setFill(player.getEnergy() >= 100.0 ? Color.web("#F1C40F") : Color.web("#00D2D3"));
        gc.fillRoundRect(165, 86, 230 * energyRatio, 14, 6, 6);

        // Vạch mốc 50% kích hoạt Ultimate [U]
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(1.2);
        gc.strokeLine(165 + 115, 86, 165 + 115, 100);

        // 3. CÁC CHỈ SỐ CƠ BẢN
        gc.setFont(Font.font("SansSerif", FontWeight.NORMAL, 12));
        gc.setFill(Color.web("#A0A0B8"));
        gc.fillText(String.format("ATK: %.0f   |   DEF: %.0f   |   SPD: %.0f px/s",
                player.getAtk(), player.getDef(), player.getSpd()), 40, 125);

        // 4. TRẠNG THÁI SKILL & GAME FEEL
        String dj = player.canDoubleJump() ? "SẴN SÀNG" : "ĐÃ NHẢY";
        String dash = player.getDashCooldownTimer() <= 0 ? "SẴN SÀNG" : String.format("%.1fs", player.getDashCooldownTimer());
        String ultiStatus = player.getEnergy() >= 100 ? "SUPER ULTI [I] SẴN SÀNG!" :
                           (player.getEnergy() >= 50 ? "ULTI [U] SẴN SÀNG" : "CHƯA ĐỦ NĂNG LƯỢNG");

        gc.fillText("Double Jump: " + dj + "   |   Dash [L]: " + dash, 40, 148);
        gc.setFill(player.getEnergy() >= 50 ? Color.web("#50E3C2") : Color.web("#888899"));
        gc.fillText("Trạng thái Chiêu Cuối: " + ultiStatus, 40, 172);

        // 5. THANH HƯỚNG DẪN ĐIỀU KHIỂN & COMBO GÓC DƯỚI
        gc.setFill(Color.web("#9999AA"));
        gc.setFont(Font.font("SansSerif", FontWeight.NORMAL, 12));
        gc.fillText("Di chuyển: [A][D] | Nhảy: [SPACE]/[W] | Nhặt đồ: [S] | Dash: [L] | Đánh: [J] Thường, [K] Mạnh | Combo: [W/S]+[J/K/U/I] | Dùng đồ: [1..4] | Thử đòn: [T]", 28, 600);

        // 6. HIỂN THỊ TÚI ĐỒ (INVENTORY)
        renderInventoryHUD(gc);
    }

    private void renderInventoryHUD(GraphicsContext gc) {
        List<Item> items = player.getInventory().getItems();
        double startX = 690;
        double startY = 20;
        double slotSize = 54;
        double slotGap = 12;

        gc.setFill(Color.color(0.08, 0.08, 0.14, 0.90));
        gc.fillRoundRect(startX, startY, 560, 105, 12, 12);
        gc.setStroke(Color.web("#50E3C2"));
        gc.setLineWidth(1.5);
        gc.strokeRoundRect(startX, startY, 560, 105, 12, 12);

        gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 13));
        gc.setFill(Color.web("#50E3C2"));
        gc.fillText("TÚI ĐỒ (INVENTORY) — Bấm phím 1..6 để sử dụng hoặc trang bị", startX + 16, startY + 22);

        for (int i = 0; i < 6; i++) {
            double slotX = startX + 16 + i * (slotSize + slotGap);
            double slotY = startY + 34;

            // Nền ô đồ
            gc.setFill(Color.web("#1C1C2A"));
            gc.fillRoundRect(slotX, slotY, slotSize, slotSize, 8, 8);

            // Viền ô đồ (sáng lên nếu là trang bị đang mặc)
            boolean isEquipped = false;
            if (i < items.size() && items.get(i) instanceof EquipmentItem eq && eq.isEquipped()) {
                isEquipped = true;
            }

            gc.setStroke(isEquipped ? Color.web("#2ECC71") : Color.web("#3A3A54"));
            gc.setLineWidth(isEquipped ? 2.2 : 1.2);
            gc.strokeRoundRect(slotX, slotY, slotSize, slotSize, 8, 8);

            // Số thứ tự phím kích hoạt (1, 2, 3...)
            gc.setFill(Color.web("#F1C40F"));
            gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 11));
            gc.fillText(String.valueOf(i + 1), slotX + 4, slotY + 12);

            // Vẽ icon vật phẩm nếu ô có đồ
            if (i < items.size()) {
                Item item = items.get(i);
                double originalX = item.getX();
                double originalY = item.getY();
                item.setX(slotX + 11);
                item.setY(slotY + 12);
                item.render(gc);
                item.setX(originalX);
                item.setY(originalY);

                // Nếu đang trang bị thì vẽ chữ [MẶC]
                if (isEquipped) {
                    gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 9));
                    gc.setFill(Color.web("#2ECC71"));
                    gc.fillText("MẶC", slotX + 28, slotY + 50);
                }
            }
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
