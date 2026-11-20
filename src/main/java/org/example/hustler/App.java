package org.example.hustler;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import org.example.hustler.combat.AttackHitbox;
import org.example.hustler.combat.CombatManager;
import org.example.hustler.combat.DamagePopup;
import org.example.hustler.entity.GameHUD;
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
 * Tính năng điều khiển & chiến đấu:
 * 1. Phím [E]: Nhặt đồ thủ công & Tương tác trò chuyện với NPC Thầy Hướng Dẫn.
 * 2. Phím [S]: ĐỠ ĐÒN (Giảm 75% sát thương, giảm 80% knockback, tích lũy năng lượng phản đòn).
 *    Đồng thời kết hợp [U/I/J/K] + [S] để tạo Combo hướng xuống.
 * 3. Tốc độ di chuyển nhân vật: Nâng cấp nhanh nhẹn (350 px/s).
 * 4. Hệ thống Combo linh hoạt: Hỗ trợ bấm [U/I/J/K] trước rồi bấm [W]/[S] sau.
 * 5. Tách biệt kiến trúc: GameHUD và DamagePopup được module hóa thành các lớp riêng biệt.
 */
public class App extends Application {

    public static final double LOGIC_WIDTH = 1280.0;
    public static final double LOGIC_HEIGHT = 720.0;
    public static final double FLOOR_Y = 560.0;

    private Player player;
    private TrainingDummy dummy;
    private GiangVienHuongDan teacher;
    private ItemDropManager dropManager;
    private final GameHUD gameHUD = new GameHUD();
    private final Set<KeyCode> activeKeys = new HashSet<>();
    private final List<DamagePopup> damagePopups = new ArrayList<>();
    private long lastNanoTime;
    private String notificationMessage = "";
    private double notificationTimer = 0.0;

    // Bộ nhớ đệm thời gian bấm phím hỗ trợ Combo
    private long lastWPressedTime = 0;
    private long lastSPressedTime = 0;
    private long lastUPressedTime = 0;
    private long lastJPressedTime = 0;
    private long lastKPressedTime = 0;
    private long lastIPressedTime = 0;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("HUSTler: Con Đường Bách Khoa — [E] Nhặt đồ / Nói chuyện | [S] Đỡ đòn | Combo Đa Hướng");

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

        // Xử lý Input Bấm Phím (Key Pressed)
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

            // 1. Phím [E]: Nhặt đồ & Tương tác NPC
            if (code == KeyCode.E) {
                if (teacher.isPlayerInRange(player)) {
                    teacher.onInteract(player);
                }
                // Đồng thời nhặt vật phẩm nếu đứng cạnh
                dropManager.update(0.016, player, true);
            }

            // 2. Kỹ năng Dash (Lướt né đòn): Phím L
            if (code == KeyCode.L) {
                player.triggerDash();
            }

            // 3. Phím Hành Động Tấn Công: U, I, J, K (BẤM TRƯỚC)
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

            // 5. Phím [S] / DOWN: ĐỠ ĐÒN (Block) hoặc Kích hoạt Combo hướng xuống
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
                } else {
                    // KÍCH HOẠT ĐỠ ĐÒN (GUARD / BLOCK)
                    player.setBlocking(true);
                }
            }

            // 6. Phím dùng đồ trong túi (1..6)
            int itemSlotIndex = getItemSlotFromKey(code);
            if (itemSlotIndex >= 0) {
                useInventoryItem(itemSlotIndex);
            }

            // 7. Phím T: Thử đòn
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

        // Xử lý Input Nhả Phím (Key Released)
        scene.setOnKeyReleased(event -> {
            KeyCode code = event.getCode();
            activeKeys.remove(code);
            // Khi nhả phím S: ngừng đỡ đòn
            if (code == KeyCode.S || code == KeyCode.DOWN) {
                player.setBlocking(false);
            }
        });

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
        Item item = player.getInventory().getItem(index);
        if (item == null) {
            return;
        }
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

        // 5. Nhặt đồ thủ công bằng [E] (chỉ nhặt khi nhấn E và không đang trò chuyện với NPC)
        boolean pressingPickup = activeKeys.contains(KeyCode.E) && !teacher.isPlayerInRange(player);
        dropManager.update(deltaTime, player, pressingPickup);

        // 6. Cập nhật chữ sát thương bay
        Iterator<DamagePopup> iterator = damagePopups.iterator();
        while (iterator.hasNext()) {
            DamagePopup popup = iterator.next();
            popup.update(deltaTime);
            if (!popup.isAlive()) {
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

        // Vẽ HUD thông qua GameHUD tách rời
        gameHUD.render(gc, player, teacher, notificationMessage, notificationTimer);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
