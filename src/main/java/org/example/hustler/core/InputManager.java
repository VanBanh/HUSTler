package org.example.hustler.core;

import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.paint.Color;
import org.example.hustler.entity.GiangVienHuongDan;
import org.example.hustler.entity.Player;
import org.example.hustler.item.ItemDropManager;

import java.util.HashSet;
import java.util.Set;

/**
 * Quản trị toàn bộ cơ chế Nhập liệu & Bàn phím (Input Management) trong game.
 * <p>
 * Tính năng chính:
 * 1. Theo dõi các phím đang được giữ (activeKeys) để xử lý chuyển động mượt mà.
 * 2. Bộ đệm thời gian đa chiều (Bi-directional Combo Buffering) cho phép:
 *    - Bấm [W/S] trước rồi bấm [U/I/J/K] sau.
 *    - Bấm [U/I/J/K] trước rồi bấm [W/S] sau (trong cửa sổ đệm chuẩn 250ms).
 * 3. Tách biệt hoàn toàn khỏi App.java, tuân thủ nguyên lý Đơn trách nhiệm (SRP).
 */
public class InputManager {

    private final Set<KeyCode> activeKeys = new HashSet<>();

    // Bộ chọn ô kho đồ khi bấm phím số (number + J để sử dụng)
    private int selectedInventorySlot = -1;
    private double selectedSlotTimer = 0.0;

    // Bộ nhớ đệm thời gian bấm phím
    private long lastWPressedTime = 0;
    private long lastSPressedTime = 0;
    private long lastUPressedTime = 0;
    private long lastJPressedTime = 0;
    private long lastKPressedTime = 0;
    private long lastIPressedTime = 0;

    /**
     * Cập nhật bộ đếm thời gian chọn ô kho đồ theo từng khung hình (delta-time).
     */
    public void update(double deltaTime) {
        if (selectedSlotTimer > 0) {
            selectedSlotTimer -= deltaTime;
            if (selectedSlotTimer <= 0) {
                selectedInventorySlot = -1;
            }
        }
    }

    public int getSelectedInventorySlot() {
        return selectedInventorySlot;
    }

    /**
     * Gắn bộ lắng nghe sự kiện phím vào Scene của cửa sổ game.
     */
    public void attach(Scene scene, GameEngine engine) {
        if (scene == null || engine == null) {
            return;
        }

        scene.setOnKeyPressed(event -> handleKeyPressed(event.getCode(), engine));
        scene.setOnKeyReleased(event -> handleKeyReleased(event.getCode(), engine));
    }

    /**
     * Xử lý sự kiện khi một phím được nhấn xuống.
     */
    public void handleKeyPressed(KeyCode code, GameEngine engine) {
        activeKeys.add(code);
        long now = System.currentTimeMillis();

        Player player = engine.getPlayer();
        if (player == null || !player.isAlive()) {
            return;
        }

        // Ghi nhận mốc thời gian bấm phím
        if (code == KeyCode.W || code == KeyCode.UP) lastWPressedTime = now;
        if (code == KeyCode.S || code == KeyCode.DOWN) lastSPressedTime = now;
        if (code == KeyCode.U) lastUPressedTime = now;
        if (code == KeyCode.J) lastJPressedTime = now;
        if (code == KeyCode.K) lastKPressedTime = now;
        if (code == KeyCode.I) lastIPressedTime = now;

        // 1. Phím [E]: Tương tác NPC & Nhặt đồ rơi trên sàn
        if (code == KeyCode.E) {
            engine.handleInteractionAndPickup();
            return;
        }

        // 2. Phím số (1..6): Chọn ô vật phẩm để chuẩn bị dùng bằng phím [J] (number + J)
        int itemSlotIndex = getItemSlotFromKey(code);
        if (itemSlotIndex >= 0) {
            selectedInventorySlot = itemSlotIndex;
            selectedSlotTimer = 2.0; // Lưu đệm trong 2.0s
            engine.showNotification("Đã chọn ô " + (itemSlotIndex + 1) + ": Bấm [J] để sử dụng!", 1.2);
            return;
        }

        // Hủy trạng thái đỡ đòn khi bấm bất kỳ chiêu thức tấn công hoặc di chuyển nhảy/lướt
        if (code == KeyCode.J || code == KeyCode.K || code == KeyCode.U || code == KeyCode.I
                || code == KeyCode.L || code == KeyCode.W || code == KeyCode.SPACE) {
            if (player.isBlocking()) {
                player.setBlocking(false);
            }
        }

        boolean upHeld = isKeyDown(KeyCode.W) || isKeyDown(KeyCode.UP);
        boolean downHeld = isKeyDown(KeyCode.S) || isKeyDown(KeyCode.DOWN);
        long COMBO_WINDOW_MS = 250; // Cửa sổ đệm bấm nối tiếp combo

        // 3. Kỹ năng Dash (Lướt né đòn): Phím [L]
        if (code == KeyCode.L) {
            player.triggerDash();
            return;
        }

        // 4. Phím [J]: Kiểm tra cú pháp (number + J) để dùng đồ, hoặc thực hiện đòn đánh/combo
        if (code == KeyCode.J) {
            int heldNumberSlot = getCurrentlyHeldNumberSlot();
            int targetSlot = (heldNumberSlot >= 0) ? heldNumberSlot : (selectedSlotTimer > 0 ? selectedInventorySlot : -1);
            if (targetSlot >= 0) {
                engine.useInventoryItem(targetSlot);
                selectedInventorySlot = -1;
                selectedSlotTimer = 0.0;
                return; // Đã dùng vật phẩm chỉ định, không tung đòn chém
            }
            player.executeComboAttack(upHeld, downHeld, "J");
            return;
        }

        // 5. Phím [K]: Bắn Auto-Aim (khóa mục tiêu, tốc độ cao)
        if (code == KeyCode.K) {
            player.executeComboAttack(false, false, "K");
            return;
        }

        // 6. Phím [U]: Diện rộng hoặc Combo [U+W] (Vũ điệu trên không) / [U+S] (Sóng hình sin)
        if (code == KeyCode.U) {
            player.executeComboAttack(upHeld, downHeld, "U");
            return;
        }

        // 7. Phím [I]: Chưởng lực hoặc Combo [I+W] (Địa trụ) / [I+S] (Tích phân mặt hút địch)
        if (code == KeyCode.I) {
            player.executeComboAttack(upHeld, downHeld, "I");
            return;
        }

        // 8. Phím Nhảy W / UP (hoặc kích hoạt combo hướng lên nếu vừa bấm J/U/I trước đó):
        if (code == KeyCode.W || code == KeyCode.UP) {
            boolean jActive = (now - lastJPressedTime < COMBO_WINDOW_MS)
                    || (player.canBranchCombo() && "J".equalsIgnoreCase(player.getLastBaseActionKey()));
            boolean uActive = (now - lastUPressedTime < COMBO_WINDOW_MS)
                    || (player.canBranchCombo() && "U".equalsIgnoreCase(player.getLastBaseActionKey()));
            boolean iActive = (now - lastIPressedTime < COMBO_WINDOW_MS)
                    || (player.canBranchCombo() && "I".equalsIgnoreCase(player.getLastBaseActionKey()));

            if (jActive) {
                player.executeComboAttack(true, false, "J");
                return;
            } else if (uActive) {
                player.executeComboAttack(true, false, "U");
                return;
            } else if (iActive) {
                player.executeComboAttack(true, false, "I");
                return;
            } else {
                player.triggerJump();
                return;
            }
        } else if (code == KeyCode.SPACE) {
            player.triggerJump();
            return;
        }

        // 9. Phím [S] / DOWN: ĐỠ ĐÒN hoặc kích hoạt combo hướng xuống nếu vừa bấm J/U/I trước đó:
        if (code == KeyCode.S || code == KeyCode.DOWN) {
            boolean jActive = (now - lastJPressedTime < COMBO_WINDOW_MS)
                    || (player.canBranchCombo() && "J".equalsIgnoreCase(player.getLastBaseActionKey()));
            boolean uActive = (now - lastUPressedTime < COMBO_WINDOW_MS)
                    || (player.canBranchCombo() && "U".equalsIgnoreCase(player.getLastBaseActionKey()));
            boolean iActive = (now - lastIPressedTime < COMBO_WINDOW_MS)
                    || (player.canBranchCombo() && "I".equalsIgnoreCase(player.getLastBaseActionKey()));

            if (jActive) {
                player.setBlocking(false);
                player.executeComboAttack(false, true, "J");
                return;
            } else if (uActive) {
                player.setBlocking(false);
                player.executeComboAttack(false, true, "U");
                return;
            } else if (iActive) {
                player.setBlocking(false);
                player.executeComboAttack(false, true, "I");
                return;
            } else {
                // ĐỠ ĐÒN: Khiên bảo vệ 360 độ
                player.setBlocking(true);
                return;
            }
        }

        // 7. Phím [T]: Thử đòn debug sát thương
        if (code == KeyCode.T) {
            player.takeDamage(22.0, -280.0, -180.0);
            engine.showDamagePopup(player.getX() + 10, player.getY() - 10, "-22 HP (Thử đòn)", Color.web("#FF5252"));
        }

        // Phím ESC
        if (code == KeyCode.ESCAPE) {
            engine.handleEscapeKey();
        }
    }

    /**
     * Xử lý sự kiện khi một phím được nhả ra.
     */
    public void handleKeyReleased(KeyCode code, GameEngine engine) {
        activeKeys.remove(code);
        Player player = engine.getPlayer();

        if (player != null) {
            // Khi nhả phím S: ngừng đỡ đòn
            if (code == KeyCode.S || code == KeyCode.DOWN) {
                player.setBlocking(false);
            }
        }
    }

    /**
     * Lấy hướng di chuyển trục ngang dựa trên các phím đang được giữ (-1.0: Trái, +1.0: Phải, 0.0: Đứng yên).
     */
    public double getHorizontalAxis() {
        double moveDir = 0.0;
        if (isKeyDown(KeyCode.A) || isKeyDown(KeyCode.LEFT)) {
            moveDir -= 1.0;
        }
        if (isKeyDown(KeyCode.D) || isKeyDown(KeyCode.RIGHT)) {
            moveDir += 1.0;
        }
        return moveDir;
    }

    public boolean isKeyDown(KeyCode code) {
        return activeKeys.contains(code);
    }

    public int getCurrentlyHeldNumberSlot() {
        if (isKeyDown(KeyCode.DIGIT1) || isKeyDown(KeyCode.NUMPAD1)) return 0;
        if (isKeyDown(KeyCode.DIGIT2) || isKeyDown(KeyCode.NUMPAD2)) return 1;
        if (isKeyDown(KeyCode.DIGIT3) || isKeyDown(KeyCode.NUMPAD3)) return 2;
        if (isKeyDown(KeyCode.DIGIT4) || isKeyDown(KeyCode.NUMPAD4)) return 3;
        if (isKeyDown(KeyCode.DIGIT5) || isKeyDown(KeyCode.NUMPAD5)) return 4;
        if (isKeyDown(KeyCode.DIGIT6) || isKeyDown(KeyCode.NUMPAD6)) return 5;
        return -1;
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
}
