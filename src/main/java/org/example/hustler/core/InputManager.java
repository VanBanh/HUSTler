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

    private static final long COMBO_BUFFER_WINDOW_MS = 250; // Dung sai đệm combo chuẩn 250ms

    private final Set<KeyCode> activeKeys = new HashSet<>();

    // Bộ nhớ đệm thời gian bấm phím hỗ trợ Combo bất kể thứ tự nhấn
    private long lastWPressedTime = 0;
    private long lastSPressedTime = 0;
    private long lastUPressedTime = 0;
    private long lastJPressedTime = 0;
    private long lastKPressedTime = 0;
    private long lastIPressedTime = 0;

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
        }

        // 2. Kỹ năng Dash (Lướt né đòn): Phím [L]
        if (code == KeyCode.L) {
            player.triggerDash();
        }

        // 3. Phím Hành Động Tấn Công: U, I, J, K (Trường hợp BẤM TRƯỚC)
        boolean upHeld = isKeyDown(KeyCode.W) || isKeyDown(KeyCode.UP);
        boolean downHeld = isKeyDown(KeyCode.S) || isKeyDown(KeyCode.DOWN);

        if (code == KeyCode.U) {
            player.executeComboAttack(upHeld, downHeld, "U");
        } else if (code == KeyCode.J) {
            player.executeComboAttack(upHeld, downHeld, "J");
        } else if (code == KeyCode.K) {
            player.executeComboAttack(upHeld, downHeld, "K");
        } else if (code == KeyCode.I) {
            player.executeComboAttack(upHeld, downHeld, "I");
        }

        // 4. Phím Di Chuyển W / UP (Trường hợp BẤM SAU để kích hoạt Combo hướng lên):
        if (code == KeyCode.W || code == KeyCode.UP) {
            boolean uActive = isKeyDown(KeyCode.U) || (now - lastUPressedTime < COMBO_BUFFER_WINDOW_MS)
                    || (player.canBranchCombo() && "U".equalsIgnoreCase(player.getLastBaseActionKey()));
            boolean jActive = isKeyDown(KeyCode.J) || (now - lastJPressedTime < COMBO_BUFFER_WINDOW_MS)
                    || (player.canBranchCombo() && "J".equalsIgnoreCase(player.getLastBaseActionKey()));
            boolean kActive = isKeyDown(KeyCode.K) || (now - lastKPressedTime < COMBO_BUFFER_WINDOW_MS)
                    || (player.canBranchCombo() && "K".equalsIgnoreCase(player.getLastBaseActionKey()));
            boolean iActive = isKeyDown(KeyCode.I) || (now - lastIPressedTime < COMBO_BUFFER_WINDOW_MS)
                    || (player.canBranchCombo() && "I".equalsIgnoreCase(player.getLastBaseActionKey()));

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
            boolean uActive = isKeyDown(KeyCode.U) || (now - lastUPressedTime < COMBO_BUFFER_WINDOW_MS)
                    || (player.canBranchCombo() && "U".equalsIgnoreCase(player.getLastBaseActionKey()));
            boolean jActive = isKeyDown(KeyCode.J) || (now - lastJPressedTime < COMBO_BUFFER_WINDOW_MS)
                    || (player.canBranchCombo() && "J".equalsIgnoreCase(player.getLastBaseActionKey()));
            boolean kActive = isKeyDown(KeyCode.K) || (now - lastKPressedTime < COMBO_BUFFER_WINDOW_MS)
                    || (player.canBranchCombo() && "K".equalsIgnoreCase(player.getLastBaseActionKey()));
            boolean iActive = isKeyDown(KeyCode.I) || (now - lastIPressedTime < COMBO_BUFFER_WINDOW_MS)
                    || (player.canBranchCombo() && "I".equalsIgnoreCase(player.getLastBaseActionKey()));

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
            engine.useInventoryItem(itemSlotIndex);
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
