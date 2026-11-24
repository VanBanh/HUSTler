package org.example.hustler.ui;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.hustler.entity.GiangVienHuongDan;
import org.example.hustler.entity.Player;
import org.example.hustler.item.EquipmentItem;
import org.example.hustler.item.Item;

/**
 * Quản lý và vẽ toàn bộ giao diện HUD (Heads-Up Display) của trò chơi:
 * 1. Bảng trạng thái sinh viên (Máu HP, Thanh Năng Lượng, ATK, DEF, SPD).
 * 2. Trạng thái kỹ năng (Hồi chiêu Lướt Dash, Siêu chiêu cuối [I], Trạng thái Đỡ đòn [S]).
 * 3. Túi đồ (Inventory HUD 6 ô cố định, hiển thị huy hiệu [MẶC]).
 * 4. Hộp thoại hội thoại NPC (Dialogue Box).
 * 5. Bảng hướng dẫn phím bấm điều khiển ở đáy màn hình.
 * 6. Thông báo tạm thời trên màn hình.
 */
public class GameHUD {

    public static final double LOGIC_WIDTH = 1280.0;
    public static final double LOGIC_HEIGHT = 720.0;

    /**
     * Vẽ toàn bộ các thành phần HUD lên Canvas.
     */
    public void render(GraphicsContext gc, Player player, GiangVienHuongDan teacher,
                       String notificationMessage, double notificationTimer) {
        if (gc == null || player == null) {
            return;
        }

        // 1. Bảng chỉ số người chơi góc trên bên trái
        renderPlayerStatus(gc, player);

        // 2. Bảng túi đồ (Inventory) 6 ô cố định góc trên bên phải
        renderInventoryHUD(gc, player);

        // 3. Hộp thoại NPC (nếu đang trò chuyện)
        if (teacher != null && teacher.isTalking()) {
            renderDialogueBox(gc, teacher);
        }

        // 4. Thanh hướng dẫn phím điều khiển ở đáy màn hình
        renderControlGuide(gc);

        // 5. Thông báo tạm thời ở giữa màn hình
        if (notificationTimer > 0 && notificationMessage != null && !notificationMessage.isEmpty()) {
            gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 15));
            gc.setFill(Color.web("#50E3C2"));
            gc.fillText(notificationMessage, 450, 235);
        }
    }

    /**
     * Vẽ bảng trạng thái người chơi (Máu, Năng lượng, Chỉ số, Trạng thái Lướt/Đỡ đòn).
     */
    public void renderPlayerStatus(GraphicsContext gc, Player player) {
        double panelX = 24.0;
        double panelY = 20.0;
        double panelW = 490.0;
        double panelH = 195.0;

        gc.setFill(Color.color(0.08, 0.08, 0.14, 0.90));
        gc.fillRoundRect(panelX, panelY, panelW, panelH, 12, 12);
        gc.setStroke(Color.web("#4E95FF"));
        gc.setLineWidth(1.5);
        gc.strokeRoundRect(panelX, panelY, panelW, panelH, 12, 12);

        // Tiêu đề & Cấp độ
        gc.setFill(Color.web("#50E3C2"));
        gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 17));
        gc.fillText("SINH VIÊN HUST (NĂM 2) — CẤP ĐỘ " + player.getLvl(), panelX + 16, panelY + 26);

        // 1. THANH MÁU (HP)
        gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 12));
        gc.setFill(Color.web("#E0E0EC"));
        gc.fillText(String.format("MÁU (HP): %.0f / %.0f", player.getHp(), player.getMaxHp()), panelX + 16, panelY + 52);

        gc.setFill(Color.web("#2C2C3E"));
        gc.fillRoundRect(panelX + 145, panelY + 41, 230, 14, 6, 6);
        double hpRatio = Math.max(0.0, player.getHp() / player.getMaxHp());
        gc.setFill(Color.web("#E74C3C"));
        gc.fillRoundRect(panelX + 145, panelY + 41, 230 * hpRatio, 14, 6, 6);

        // 2. THANH NĂNG LƯỢNG (Dành cho Siêu Chiêu Cuối [I])
        gc.setFill(Color.web("#00E5FF"));
        gc.fillText(String.format("NĂNG LƯỢNG: %.0f%%", player.getEnergy()), panelX + 16, panelY + 77);

        gc.setFill(Color.web("#2C2C3E"));
        gc.fillRoundRect(panelX + 145, panelY + 66, 230, 14, 6, 6);
        double energyRatio = Math.max(0.0, Math.min(player.getEnergy() / player.getMaxEnergy(), 1.0));
        gc.setFill(player.getEnergy() >= 100.0 ? Color.web("#F1C40F") : Color.web("#00D2D3"));
        gc.fillRoundRect(panelX + 145, panelY + 66, 230 * energyRatio, 14, 6, 6);

        // 3. CHỈ SỐ CƠ BẢN
        gc.setFont(Font.font("SansSerif", FontWeight.NORMAL, 12));
        gc.setFill(Color.web("#A0A0B8"));
        gc.fillText(String.format("ATK: %.0f   |   DEF: %.0f   |   SPD: %.0f px/s",
                player.getAtk(), player.getDef(), player.getSpd()), panelX + 16, panelY + 105);

        // 4. TRẠNG THÁI KỸ NĂNG & ĐỠ ĐÒN
        String dashStatus = player.getDashCooldownTimer() <= 0 ? "SẴN SÀNG" : String.format("%.1fs", player.getDashCooldownTimer());
        String blockStatus = player.isBlocking() ? "KHIÊN 360° ĐANG BẬT" : "PHÍM [S]";
        String superUlti = player.getEnergy() >= 100.0 ? "CHƯỞNG LỰC [I] SẴN SÀNG (LÀM CHOÁNG)!" : String.format("Chưởng lực [I]: %.0f/100 MP", player.getEnergy());

        gc.setFill(Color.web("#E0E0EC"));
        gc.fillText("Dash [L]: " + dashStatus + "   |   Đỡ đòn: " + blockStatus, panelX + 16, panelY + 128);

        gc.setFill(player.getEnergy() >= 100.0 ? Color.web("#F1C40F") : Color.web("#888899"));
        gc.fillText(superUlti + "   |   AoE [U]: Làm chậm 50%", panelX + 16, panelY + 152);
    }

    /**
     * Vẽ túi đồ 6 ô cố định góc trên bên phải.
     */
    public void renderInventoryHUD(GraphicsContext gc, Player player) {
        double startX = 690.0;
        double startY = 20.0;
        double slotSize = 54.0;
        double slotGap = 12.0;

        gc.setFill(Color.color(0.08, 0.08, 0.14, 0.90));
        gc.fillRoundRect(startX, startY, 560, 105, 12, 12);
        gc.setStroke(Color.web("#50E3C2"));
        gc.setLineWidth(1.5);
        gc.strokeRoundRect(startX, startY, 560, 105, 12, 12);

        gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 13));
        gc.setFill(Color.web("#50E3C2"));
        gc.fillText("TÚI ĐỒ (INVENTORY) — [1..6] + [J] để sử dụng hoặc trang bị", startX + 16, startY + 22);

        for (int i = 0; i < 6; i++) {
            double slotX = startX + 16 + i * (slotSize + slotGap);
            double slotY = startY + 34;

            gc.setFill(Color.web("#1C1C2A"));
            gc.fillRoundRect(slotX, slotY, slotSize, slotSize, 8, 8);

            Item item = player.getInventory().getItem(i);
            boolean isEquipped = (item instanceof EquipmentItem eq && eq.isEquipped());

            gc.setStroke(isEquipped ? Color.web("#2ECC71") : Color.web("#3A3A54"));
            gc.setLineWidth(isEquipped ? 2.2 : 1.2);
            gc.strokeRoundRect(slotX, slotY, slotSize, slotSize, 8, 8);

            gc.setFill(Color.web("#F1C40F"));
            gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 11));
            gc.fillText(String.valueOf(i + 1), slotX + 4, slotY + 12);

            if (item != null) {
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

    /**
     * Vẽ hộp thoại trò chuyện RPG của NPC.
     */
    public void renderDialogueBox(GraphicsContext gc, GiangVienHuongDan teacher) {
        if (teacher == null) return;
        double boxX = 220.0;
        double boxY = 480.0;
        double boxW = 840.0;
        double boxH = 120.0;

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

    /**
     * Vẽ bảng hướng dẫn phím ở đáy màn hình.
     */
    public void renderControlGuide(GraphicsContext gc) {
        gc.setFill(Color.web("#9999AA"));
        gc.setFont(Font.font("SansSerif", FontWeight.NORMAL, 11));
        gc.fillText("Phím: [A][D] Đi | [SPACE/W] Nhảy | [L] Dash | [J] Chém 3 đòn / Đá xoáy | [K] Bắn Auto-Aim | [S] Khiên 360° | [U] AoE Chậm | [I] Chưởng Choáng (100% MP) | COMBO: [J+S] Quẹt chân | [J+W] Đá cao | [U+S] Sóng sin | [U+W] Lơ lửng 3s bắn 45° | [I+W/S] Địa trụ / Tích phân mặt hút địch (50% MP) | [1..6+J] Dùng đồ | [E] Nhặt", 10, 615);
    }
}
