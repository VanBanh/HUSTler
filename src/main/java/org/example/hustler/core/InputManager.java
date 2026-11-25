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

    // Cờ báo hiệu đang chờ phím hướng W hoặc S sau khi bấm U (chờ tối đa 220ms)
    private double pendingUTimer = 0.0;
    private double pendingITimer = 0.0;

    /**
     * Cập nhật bộ đếm thời gian chọn ô kho đồ và xả đòn U/I cơ bản nếu không bấm W/S theo từng khung hình (delta-time).
     */
    public void update(double deltaTime, GameEngine engine) {
        if (selectedSlotTimer > 0) {
            selectedSlotTimer -= deltaTime;
            if (selectedSlotTimer <= 0) {
                selectedInventorySlot = -1;
            }
        }

        if (pendingUTimer > 0) {
            pendingUTimer -= deltaTime;
            if (pendingUTimer <= 0) {
                // Người chơi bấm U đơn lẻ mà KHÔNG bấm tiếp W hay S -> xả đòn U bão khí diện rộng bình thường
                if (engine != null && engine.getPlayer() != null) {
                    engine.getPlayer().executeComboAttack(false, false, "U");
                }
            }
        }

        if (pendingITimer > 0) {
            pendingITimer -= deltaTime;
            if (pendingITimer <= 0) {
                // Người chơi bấm I đơn lẻ mà KHÔNG bấm tiếp W hay S -> xả đòn I chưởng lực tối thượng
                if (engine != null && engine.getPlayer() != null) {
                    engine.getPlayer().executeComboAttack(false, false, "I");
                }
            }
        }
    }

    public void update(double deltaTime) {
        update(deltaTime, null);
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
        // Edge-detection: activeKeys.add() trả về false nếu phím đã có trong set (key repeat của OS).
        // Chỉ xử lý chiêu thức DUY NHẤT 1 LẦN mỗi lần nhấn — phải nhả rồi bấm lại mới kích hoạt được lần 2.
        if (!activeKeys.add(code)) {
            return; // Key repeat — bỏ qua hoàn toàn
        }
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
        long COMBO_WINDOW_MS = 350; // Cửa sổ đệm nối tiếp: 350ms cực kỳ thoải mái và dễ bấm khi bấm U/I trước rồi S/W liền kề

        // 3. Kỹ năng Dash (Lướt né đòn): Phím [L]
        if (code == KeyCode.L) {
            player.triggerDash();
            return;
        }

        // 4. Phím [J]: Đòn chém thường 3 đòn liên hoàn hoặc dùng vật phẩm (đã xóa combo J+S và J+W)
        if (code == KeyCode.J) {
            int heldNumberSlot = getCurrentlyHeldNumberSlot();
            int targetSlot = (heldNumberSlot >= 0) ? heldNumberSlot : (selectedSlotTimer > 0 ? selectedInventorySlot : -1);
            if (targetSlot >= 0) {
                engine.useInventoryItem(targetSlot);
                selectedInventorySlot = -1;
                selectedSlotTimer = 0.0;
                return; // Đã dùng vật phẩm chỉ định, không tung đòn chém
            }
            player.executeComboAttack(false, false, "J");
            return;
        }

        // 5. Phím [K]: Bắn Auto-Aim (khóa mục tiêu, tốc độ cao - cho phép cả trên đất lẫn trên không)
        if (code == KeyCode.K) {
            player.executeComboAttack(false, false, "K");
            return;
        }

        // 6. Phím [U]: Thi triển chiêu U diện rộng hoặc đệm chờ bấm W/S liền kề để ra combo U+W / U+S mà KHÔNG hiện vòng tròn U trước
        if (code == KeyCode.U) {
            lastUPressedTime = now;
            // Nếu đang giữ sẵn phím W hoặc S thì kích hoạt ngay tổ hợp
            if (downHeld) {
                pendingUTimer = 0.0;
                player.setBlocking(false);
                player.executeComboAttack(false, true, "U");
            } else if (upHeld) {
                pendingUTimer = 0.0;
                player.executeComboAttack(true, false, "U");
            } else {
                // Đệm chờ 0.22s: Nếu người chơi bấm W hoặc S liền kề sau U, sẽ kích hoạt thẳng U+W/U+S mà không bao giờ hiện vòng tròn U trước!
                pendingUTimer = 0.22;
            }
            return;
        }

        // 7. Phím [I]: Thi triển chiêu I chưởng lực hoặc đệm chờ bấm W/S liền kề để ra combo I+W / I+S mà KHÔNG hiện chưởng I trước
        if (code == KeyCode.I) {
            lastIPressedTime = now;
            // Nếu đang giữ sẵn phím W hoặc S thì kích hoạt ngay tổ hợp
            if (downHeld) {
                pendingITimer = 0.0;
                player.setBlocking(false);
                player.executeComboAttack(false, true, "I");
            } else if (upHeld) {
                pendingITimer = 0.0;
                player.executeComboAttack(true, false, "I");
            } else {
                // Đệm chờ 0.22s: Nếu người chơi bấm W hoặc S liền kề sau I, sẽ kích hoạt thẳng I+W/I+S mà không xả 100% nội năng của I trước!
                pendingITimer = 0.22;
            }
            return;
        }

        // 8. Phím Nhảy W / UP: Hỗ trợ BẤM U/I TRƯỚC RỒI BẤM LIỀN KỀ W ĐỂ RA COMBO [U+W] / [I+W] DỄ DÀNG!
        if (code == KeyCode.W || code == KeyCode.UP) {
            boolean recentU = (pendingUTimer > 0) || (now - lastUPressedTime < COMBO_WINDOW_MS) || isKeyDown(KeyCode.U);
            boolean recentI = (pendingITimer > 0) || (now - lastIPressedTime < COMBO_WINDOW_MS) || isKeyDown(KeyCode.I);

            if (recentU) {
                pendingUTimer = 0.0; // Hủy đệm U đơn lẻ, kích hoạt thẳng U+W không hiện chiêu U trước!
                player.executeComboAttack(true, false, "U");
                return;
            } else if (recentI) {
                pendingITimer = 0.0; // Hủy đệm I đơn lẻ, kích hoạt thẳng I+W không hiện chưởng I trước!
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

        // 9. Phím [S] / DOWN: Hỗ trợ BẤM U/I TRƯỚC RỒI BẤM LIỀN KỀ S ĐỂ RA COMBO [U+S] / [I+S] DỄ DÀNG!
        if (code == KeyCode.S || code == KeyCode.DOWN) {
            boolean recentU = (pendingUTimer > 0) || (now - lastUPressedTime < COMBO_WINDOW_MS) || isKeyDown(KeyCode.U);
            boolean recentI = (pendingITimer > 0) || (now - lastIPressedTime < COMBO_WINDOW_MS) || isKeyDown(KeyCode.I);

            if (recentU) {
                pendingUTimer = 0.0; // Hủy đệm U đơn lẻ, kích hoạt thẳng U+S sóng sin!
                player.setBlocking(false);
                player.executeComboAttack(false, true, "U");
                return;
            } else if (recentI) {
                pendingITimer = 0.0; // Hủy đệm I đơn lẻ, kích hoạt thẳng I+S tích phân mặt!
                player.setBlocking(false);
                player.executeComboAttack(false, true, "I");
                return;
            } else {
                // ĐỠ ĐÒN: Chỉ được đỡ đòn khi đứng trên mặt đất
                if (player.isOnGround()) {
                    player.setBlocking(true);
                }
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
