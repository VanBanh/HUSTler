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
import org.example.hustler.entity.GiangVienHuongDan;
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
 * <p>
 * Tính năng nâng cấp:
 * 1. Hỗ trợ kích hoạt tổ hợp combo mượt mà theo cả hai chiều: [W+U] hoặc [U+W] đều phóng Thiên Trụ Khí.
 * 2. Chiêu [U] và các biến thể tự do không cần nội năng.
 * 3. Hoạt ảnh Dash bóng mờ (Phantom Afterimages) xé gió tốc độ cao.
 * 4. Hệ thống tương tác chuẩn OOP với NPC (Thầy Hướng Dẫn) qua giao diện Interactable.
 */
public class App extends Application {

    public static final double LOGIC_WIDTH = 1280;
    public static final double LOGIC_HEIGHT = 720;
    public static final double FLOOR_Y = 560.0;

    private Player player;
    private TrainingDummy dummy;
    private GiangVienHuongDan teacher;
    private ItemDropManager dropManager;
    private final Set<KeyCode> activeKeys = new HashSet<>();
    private final List<DamagePopup> damagePopups = new ArrayList<>();
    private long lastNanoTime;
    private String notificationMessage = "";
    private double notificationTimer = 0.0;

    // Bộ nhớ đệm thời gian bấm phím hỗ trợ Combo bất kể thứ tự nhấn
    private long lastWPressedTime = 0;
    private long lastSPressedTime = 0;
    private long lastUPressedTime = 0;
    private long lastJPressedTime = 0;
    private long lastKPressedTime = 0;
    private long lastIPressedTime = 0;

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
        primaryStage.setTitle("HUSTler: Con Đường Bách Khoa — Combo: [U/I/J/K] Trước + Phím Di Chuyển [W/S] Sau");

        Canvas canvas = new Canvas(LOGIC_WIDTH, LOGIC_HEIGHT);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        // Khởi tạo các thực thể
        player = new Player(120, FLOOR_Y - 64);
        teacher = new GiangVienHuongDan(440, FLOOR_Y - 70);
        dummy = new TrainingDummy(960, FLOOR_Y - 68);
        dropManager = new ItemDropManager();

        // Sinh vật phẩm mẫu trên sàn
        dropManager.spawnDrop(new BanhMiD3(260, FLOOR_Y - 32), 260, FLOOR_Y - 32);
        dropManager.spawnDrop(new LonBoHuc(340, FLOOR_Y - 32), 340, FLOOR_Y - 32);
        dropManager.spawnDrop(new TheSinhVien(620, FLOOR_Y - 32), 620, FLOOR_Y - 32);
        dropManager.spawnDrop(new ButChi2B(720, FLOOR_Y - 32), 720, FLOOR_Y - 32);

        StackPane root = new StackPane(canvas);
        Scene scene = new Scene(root, LOGIC_WIDTH, LOGIC_HEIGHT);

        // Xử lý Input
        scene.setOnKeyPressed(event -> {
            KeyCode code = event.getCode();
            activeKeys.add(code);
            long now = System.currentTimeMillis();

            // Ghi nhận mốc thời gian bấm các phím
            if (code == KeyCode.W || code == KeyCode.UP) lastWPressedTime = now;
            if (code == KeyCode.S || code == KeyCode.DOWN) lastSPressedTime = now;
            if (code == KeyCode.U) lastUPressedTime = now;
            if (code == KeyCode.J) lastJPressedTime = now;
            if (code == KeyCode.K) lastKPressedTime = now;
            if (code == KeyCode.I) lastIPressedTime = now;

            // 1. Phím [E]: Tương tác với NPC
            if (code == KeyCode.E) {
                if (teacher.isPlayerInRange(player)) {
                    teacher.onInteract(player);
                }
            }

            // 2. Kỹ năng Dash (Lướt né đòn): Phím L
            if (code == KeyCode.L) {
                player.triggerDash();
            }

            // 3. Phím Hành Động Tấn Công: U, I, J, K (BẤM TRƯỚC)
            // Nếu người chơi đang giữ sẵn W/S thì tung chiêu combo ngay;
            // Nếu không giữ W/S thì tung chiêu cơ bản và mở cửa sổ đệm chờ nút di chuyển tiếp theo!
            boolean upHeld = activeKeys.contains(KeyCode.W) || activeKeys.contains(KeyCode.UP);
            boolean downHeld = activeKeys.contains(KeyCode.S) || activeKeys.contains(KeyCode.DOWN);

            if (code == KeyCode.U) {
                player.executeComboAttack(upHeld, downHeld, "U");
            } else if (code == KeyCode.J) {
                player.executeComboAttack(upHeld, downHeld, "J");
            } else if (code == KeyCode.K) {
                player.executeComboAttack(upHeld, downHeld, "K");
            } else if (code == KeyCode.I) {
                player.executeComboAttack(upHeld, downHeld, "I");
            }

            // 4. Phím Di Chuyển W / UP (BẤM SAU để tung combo hướng lên):
            // - Nếu vừa bấm phím tấn công U/I/J/K trước đó hoặc đang giữ:
            //   -> Kích hoạt Combo Hướng Lên ([U+W] Thiên Trụ Khí, [J+W] Hất tung...) và TUYỆT ĐỐI KHÔNG NHẢY!
            // - Nếu không trong chuỗi combo: Nhảy bình thường!
            if (code == KeyCode.W || code == KeyCode.UP) {
                boolean uActive = activeKeys.contains(KeyCode.U) || (now - lastUPressedTime < 750) || (player.canBranchCombo() && "U".equalsIgnoreCase(player.getLastBaseActionKey()));
                boolean jActive = activeKeys.contains(KeyCode.J) || (now - lastJPressedTime < 750) || (player.canBranchCombo() && "J".equalsIgnoreCase(player.getLastBaseActionKey()));
                boolean kActive = activeKeys.contains(KeyCode.K) || (now - lastKPressedTime < 750) || (player.canBranchCombo() && "K".equalsIgnoreCase(player.getLastBaseActionKey()));
                boolean iActive = activeKeys.contains(KeyCode.I) || (now - lastIPressedTime < 750) || (player.canBranchCombo() && "I".equalsIgnoreCase(player.getLastBaseActionKey()));

                if (uActive) {
                    player.executeComboAttack(true, false, "U");
                } else if (jActive) {
                    player.executeComboAttack(true, false, "J");
                } else if (kActive) {
                    player.executeComboAttack(true, false, "K");
                } else if (iActive) {
                    player.executeComboAttack(true, false, "I");
                } else {
                    player.triggerJump();
                }
            } else if (code == KeyCode.SPACE) {
                player.triggerJump();
            }

            // 5. Phím Di Chuyển S / DOWN (BẤM SAU để tung combo hướng xuống):
            // - Nếu vừa bấm phím tấn công U/I/J/K trước đó hoặc đang giữ:
            //   -> Kích hoạt Combo Hướng Xuống ([U+S] Hải Triều, [J+S] Quét chân...) và KHÔNG NHẶT ĐỒ!
            if (code == KeyCode.S || code == KeyCode.DOWN) {
                boolean uActive = activeKeys.contains(KeyCode.U) || (now - lastUPressedTime < 750) || (player.canBranchCombo() && "U".equalsIgnoreCase(player.getLastBaseActionKey()));
                boolean jActive = activeKeys.contains(KeyCode.J) || (now - lastJPressedTime < 750) || (player.canBranchCombo() && "J".equalsIgnoreCase(player.getLastBaseActionKey()));
                boolean kActive = activeKeys.contains(KeyCode.K) || (now - lastKPressedTime < 750) || (player.canBranchCombo() && "K".equalsIgnoreCase(player.getLastBaseActionKey()));
                boolean iActive = activeKeys.contains(KeyCode.I) || (now - lastIPressedTime < 750) || (player.canBranchCombo() && "I".equalsIgnoreCase(player.getLastBaseActionKey()));

                if (uActive) {
                    player.executeComboAttack(false, true, "U");
                } else if (jActive) {
                    player.executeComboAttack(false, true, "J");
                } else if (kActive) {
                    player.executeComboAttack(false, true, "K");
                } else if (iActive) {
                    player.executeComboAttack(false, true, "I");
                }
            }

            // 7. Phím dùng đồ trong túi (1..6)
            int itemSlotIndex = getItemSlotFromKey(code);
            if (itemSlotIndex >= 0) {
                useInventoryItem(itemSlotIndex);
            }

            // 8. Phím T: Thử đòn
            if (code == KeyCode.T) {
                player.takeDamage(22.0, -280.0, -180.0);
                showDamagePopup(player.getX() + 10, player.getY() - 10, "-22 HP (Thử đòn)", Color.web("#FF5252"));
            }

            // Phím ESC
            if (code == KeyCode.ESCAPE) {
                if (teacher.isTalking()) {
                    teacher.stopTalking();
                } else {
                    primaryStage.close();
                }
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
        // 1. Di chuyển ngang: dừng tức thời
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

        // Va chạm sàn
        if (player.getY() + player.getHeight() >= FLOOR_Y) {
            player.setOnGround(true, FLOOR_Y);
        } else {
            if (player.isOnGround()) {
                player.setOnGround(false, FLOOR_Y);
            }
        }

        // 3. Cập nhật NPC & Dummy
        teacher.update(deltaTime);
        dummy.update(deltaTime, FLOOR_Y);

        if (teacher.isTalking() && !teacher.isPlayerInRange(player)) {
            teacher.stopTalking();
        }

        // 4. Va chạm đòn đánh lên Dummy
        AttackHitbox attack = player.getCurrentAttack();
        if (attack != null && attack.isActive() && !attack.hasHitTarget()) {
            double damageDealt = CombatManager.resolveAttack(attack, dummy);
            if (damageDealt > 0) {
                double energyGain = attack.getEnergyGenerated() + (damageDealt * 0.15);
                player.addEnergy(energyGain);

                Color damageColor = attack.getType().isSuperUltimateI() ? Color.web("#F1C40F") :
                                   (attack.getType().isSpecialSkillU() ? Color.web("#00E5FF") : Color.web("#FF7675"));
                showDamagePopup(dummy.getX() + 10, dummy.getY() - 12, String.format("-%.0f", damageDealt), damageColor);
            }
        }

        // 5. Nhặt đồ thủ công bằng [S] (chỉ nhặt khi nhấn S và KHÔNG đang thực hiện đòn đánh/combo)
        boolean pressingPickup = (activeKeys.contains(KeyCode.S) || activeKeys.contains(KeyCode.DOWN)) && !player.isAttacking() && !player.canBranchCombo();
        dropManager.update(deltaTime, player, pressingPickup);

        // 6. Cập nhật chữ sát thương bay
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
        // Nền
        gc.setFill(Color.web("#101018"));
        gc.fillRect(0, 0, LOGIC_WIDTH, LOGIC_HEIGHT);

        gc.setStroke(Color.web("#2E2E42"));
        gc.setLineWidth(3);
        gc.strokeRect(10, 10, LOGIC_WIDTH - 20, LOGIC_HEIGHT - 20);

        // Mặt sàn
        gc.setFill(Color.web("#222230"));
        gc.fillRect(0, FLOOR_Y, LOGIC_WIDTH, LOGIC_HEIGHT - FLOOR_Y);
        gc.setStroke(Color.web("#4E95FF"));
        gc.setLineWidth(2.5);
        gc.strokeLine(0, FLOOR_Y, LOGIC_WIDTH, FLOOR_Y);

        gc.setStroke(Color.web("#303046"));
        gc.setLineWidth(1.0);
        for (double gx = 0; gx < LOGIC_WIDTH; gx += 64) {
            gc.strokeLine(gx, FLOOR_Y, gx, LOGIC_HEIGHT);
        }

        // Vẽ vật phẩm rơi
        dropManager.render(gc, player);

        // Vẽ NPC Giảng viên
        teacher.render(gc, player);

        // Vẽ Dummy
        dummy.render(gc);

        // Vẽ Player
        player.render(gc);

        // Vẽ chữ sát thương
        for (DamagePopup popup : damagePopups) {
            popup.render(gc);
        }

        // Hộp thoại NPC
        if (teacher.isTalking()) {
            renderDialogueBox(gc);
        }

        // HUD
        renderHUD(gc);

        if (notificationTimer > 0 && !notificationMessage.isEmpty()) {
            gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 15));
            gc.setFill(Color.web("#50E3C2"));
            gc.fillText(notificationMessage, 450, 235);
        }
    }

    private void renderDialogueBox(GraphicsContext gc) {
        double boxX = 220;
        double boxY = 480;
        double boxW = 840;
        double boxH = 120;

        gc.setFill(Color.color(0.06, 0.06, 0.12, 0.94));
        gc.fillRoundRect(boxX, boxY, boxW, boxH, 14, 14);
        gc.setStroke(Color.web("#50E3C2"));
        gc.setLineWidth(2.0);
        gc.strokeRoundRect(boxX, boxY, boxW, boxH, 14, 14);

        gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 15));
        gc.setFill(Color.web("#F1C40F"));
        gc.fillText(teacher.getName() + " — " + teacher.getTitle(), boxX + 24, boxY + 30);

        gc.setFont(Font.font("SansSerif", FontWeight.NORMAL, 14));
        gc.setFill(Color.web("#ECF0F1"));
        gc.fillText(teacher.getCurrentDialogue(), boxX + 24, boxY + 65);

        gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 12));
        gc.setFill(Color.web("#50E3C2"));
        gc.fillText("Bấm [E] Để Tiếp Tục ➔", boxX + boxW - 170, boxY + boxH - 18);
    }

    private void renderHUD(GraphicsContext gc) {
        // Bảng thông số góc trên trái
        gc.setFill(Color.color(0.08, 0.08, 0.14, 0.90));
        gc.fillRoundRect(24, 20, 480, 195, 12, 12);
        gc.setStroke(Color.web("#4E95FF"));
        gc.setLineWidth(1.5);
        gc.strokeRoundRect(24, 20, 480, 195, 12, 12);

        gc.setFill(Color.web("#50E3C2"));
        gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 17));
        gc.fillText("SINH VIÊN HUST (NĂM 2) — CẤP ĐỘ " + player.getLvl(), 40, 46);

        // 1. MÁU
        gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 12));
        gc.setFill(Color.web("#E0E0EC"));
        gc.fillText(String.format("MÁU (HP): %.0f / %.0f", player.getHp(), player.getMaxHp()), 40, 72);

        gc.setFill(Color.web("#2C2C3E"));
        gc.fillRoundRect(165, 61, 230, 14, 6, 6);
        double hpRatio = Math.max(0.0, player.getHp() / player.getMaxHp());
        gc.setFill(Color.web("#E74C3C"));
        gc.fillRoundRect(165, 61, 230 * hpRatio, 14, 6, 6);

        // 2. NĂNG LƯỢNG (Dành riêng cho Super Ulti [I])
        gc.setFill(Color.web("#00E5FF"));
        gc.fillText(String.format("NĂNG LƯỢNG: %.0f%%", player.getEnergy()), 40, 97);

        gc.setFill(Color.web("#2C2C3E"));
        gc.fillRoundRect(165, 86, 230, 14, 6, 6);
        double energyRatio = Math.max(0.0, Math.min(player.getEnergy() / player.getMaxEnergy(), 1.0));
        gc.setFill(player.getEnergy() >= 100.0 ? Color.web("#F1C40F") : Color.web("#00D2D3"));
        gc.fillRoundRect(165, 86, 230 * energyRatio, 14, 6, 6);

        // 3. CHỈ SỐ
        gc.setFont(Font.font("SansSerif", FontWeight.NORMAL, 12));
        gc.setFill(Color.web("#A0A0B8"));
        gc.fillText(String.format("ATK: %.0f   |   DEF: %.0f   |   SPD: %.0f px/s",
                player.getAtk(), player.getDef(), player.getSpd()), 40, 125);

        // 4. TRẠNG THÁI COMBO [W+U]/[U+W]
        String dash = player.getDashCooldownTimer() <= 0 ? "SẴN SÀNG" : String.format("%.1fs", player.getDashCooldownTimer());
        String superUlti = player.getEnergy() >= 100 ? "SUPER ULTI [I] ĐÃ SẴN SÀNG!" : "Sạc năng lượng bằng [J][K][U]";

        gc.fillText("Dash [L]: " + dash + "   |   Combo: Bấm [U/I/J/K] trước rồi bấm [W]/[S]", 40, 148);
        gc.setFill(player.getEnergy() >= 100 ? Color.web("#F1C40F") : Color.web("#888899"));
        gc.fillText(superUlti, 40, 172);

        // 5. THANH HƯỚNG DẪN ĐIỀU KHIỂN & COMBO
        gc.setFill(Color.web("#9999AA"));
        gc.setFont(Font.font("SansSerif", FontWeight.NORMAL, 12));
        gc.fillText("Phím: [A][D] Đi | [SPACE] Nhảy | [E] Nói chuyện | [S] Nhặt đồ | [L] Dash | [J] Thường | [K] Mạnh | [U] Kỹ năng | [I] Siêu Chiêu | COMBO: Bấm [U/I/J/K] trước rồi bấm [W](Lên)/[S](Xuống)", 16, 615);

        // 6. TÚI ĐỒ (INVENTORY)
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

            gc.setFill(Color.web("#1C1C2A"));
            gc.fillRoundRect(slotX, slotY, slotSize, slotSize, 8, 8);

            boolean isEquipped = false;
            if (i < items.size() && items.get(i) instanceof EquipmentItem eq && eq.isEquipped()) {
                isEquipped = true;
            }

            gc.setStroke(isEquipped ? Color.web("#2ECC71") : Color.web("#3A3A54"));
            gc.setLineWidth(isEquipped ? 2.2 : 1.2);
            gc.strokeRoundRect(slotX, slotY, slotSize, slotSize, 8, 8);

            gc.setFill(Color.web("#F1C40F"));
            gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 11));
            gc.fillText(String.valueOf(i + 1), slotX + 4, slotY + 12);

            if (i < items.size()) {
                Item item = items.get(i);
                double originalX = item.getX();
                double originalY = item.getY();
                item.setX(slotX + 11);
                item.setY(slotY + 12);
                item.render(gc);
                item.setX(originalX);
                item.setY(originalY);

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
