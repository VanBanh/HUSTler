package org.example.hustler.ui;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import org.example.hustler.entity.Player;
import org.example.hustler.entity.npc.GiangVienHuongDan;
import org.example.hustler.item.EquipmentItem;
import org.example.hustler.item.Item;

/**
 * Quản lý và vẽ toàn bộ giao diện HUD (Heads-Up Display) của trò chơi chuẩn 1280×720:
 * 1. Bảng trạng thái sinh viên gọn góc trên trái (nhường vùng giữa trên cho thanh máu Boss & góc trên phải cho bảng nhiệm vụ).
 * 2. Trạng thái kỹ năng (Dash [L], Đỡ đòn [S], Bão khí [U], Siêu chiêu cuối [I]).
 * 3. Túi đồ (Inventory HUD 6 ô cố định) đặt gọn ở đáy giữa màn hình.
 * 4. Hộp thoại hội thoại NPC (Dialogue Box).
 * 5. Thanh hướng dẫn phím gọn gàng sát mép đáy (không cắt ngang mặt đất).
 * 6. Thông báo tạm thời căn giữa màn hình.
 */
public class GameHUD {

    public static final double LOGIC_WIDTH = 1280.0;
    public static final double LOGIC_HEIGHT = 720.0;

    private String studentYearLabel = "NĂM 1";

    public String getStudentYearLabel() {
        return studentYearLabel;
    }

    public void setStudentYearLabel(String studentYearLabel) {
        if (studentYearLabel != null && !studentYearLabel.isBlank()) {
            this.studentYearLabel = studentYearLabel.trim();
        }
    }

    /**
     * Vẽ toàn bộ các thành phần HUD lên Canvas.
     */
    public void render(GraphicsContext gc, Player player, GiangVienHuongDan teacher,
                       String notificationMessage, double notificationTimer) {
        if (gc == null || player == null) {
            return;
        }

        double canvasW = (gc.getCanvas() != null && gc.getCanvas().getWidth() > 0) ? gc.getCanvas().getWidth() : LOGIC_WIDTH;
        double canvasH = (gc.getCanvas() != null && gc.getCanvas().getHeight() > 0) ? gc.getCanvas().getHeight() : LOGIC_HEIGHT;

        gc.save();
        try {
            // 1. Bảng chỉ số người chơi gọn góc trên bên trái
            renderPlayerStatus(gc, player);

            // 2. Bảng túi đồ (Inventory) 6 ô cố định ở đáy giữa màn hình
            renderInventoryHUD(gc, player);

            // 3. Hộp thoại NPC (nếu đang trò chuyện)
            if (teacher != null && teacher.isTalking()) {
                renderDialogueBox(gc, teacher);
            }

            // 4. Thanh hướng dẫn phím điều khiển sát mép đáy
            renderControlGuide(gc);

            // 5. Thông báo tạm thời căn giữa phía trên sân đấu
            if (notificationTimer > 0 && notificationMessage != null && !notificationMessage.isEmpty()) {
                gc.setTextAlign(TextAlignment.CENTER);
                gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
                gc.setFill(Color.color(0.05, 0.08, 0.14, 0.85));
                gc.fillRoundRect(canvasW * 0.5 - 240.0, 186.0, 480.0, 32.0, 8, 8);
                gc.setStroke(Color.web("#50E3C2"));
                gc.setLineWidth(1.2);
                gc.strokeRoundRect(canvasW * 0.5 - 240.0, 186.0, 480.0, 32.0, 8, 8);
                gc.setFill(Color.web("#50E3C2"));
                gc.fillText(notificationMessage, canvasW * 0.5, 207.0, 456.0);
            }
        } finally {
            gc.restore();
        }
    }

    /**
     * Vẽ bảng trạng thái người chơi gọn góc trên trái (không che thanh máu Boss ở giữa trên).
     */
    public void renderPlayerStatus(GraphicsContext gc, Player player) {
        double panelX = 18.0;
        double panelY = 14.0;
        double panelW = 372.0;
        double panelH = 164.0;

        gc.save();
        try {
            gc.setTextAlign(TextAlignment.LEFT);
            gc.setFill(Color.color(0.06, 0.08, 0.14, 0.88));
            gc.fillRoundRect(panelX, panelY, panelW, panelH, 10, 10);
            gc.setStroke(player.isShieldBroken() ? Color.web("#F97316") : Color.web("#4E95FF"));
            gc.setLineWidth(1.5);
            gc.strokeRoundRect(panelX, panelY, panelW, panelH, 10, 10);

            // Tiêu đề & Cấp độ theo từng năm học
            gc.setFill(Color.web("#50E3C2"));
            gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14.5));
            gc.fillText("MINH KHÔI (" + studentYearLabel + ") — CẤP " + player.getLvl(),
                    panelX + 14, panelY + 22, panelW - 28);

            // 1. THANH MÁU (HP)
            gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11.5));
            gc.setFill(Color.web("#E0E0EC"));
            gc.fillText(String.format("HP: %.0f / %.0f", player.getHp(), player.getMaxHp()), panelX + 14, panelY + 44);

            double barX = panelX + 114;
            double barW = panelW - 128;
            gc.setFill(Color.web("#2C2C3E"));
            gc.fillRoundRect(barX, panelY + 34, barW, 12, 6, 6);
            double hpRatio = player.getMaxHp() > 0 ? Math.max(0.0, Math.min(1.0, player.getHp() / player.getMaxHp())) : 0.0;
            gc.setFill(Color.web("#E74C3C"));
            gc.fillRoundRect(barX, panelY + 34, barW * hpRatio, 12, 6, 6);

            // 2. THANH NĂNG LƯỢNG (Dành cho Siêu Chiêu Cuối [I])
            gc.setFill(Color.web("#38BDF8"));
            gc.fillText(String.format("MP: %.0f%%", player.getEnergy()), panelX + 14, panelY + 64);

            gc.setFill(Color.web("#2C2C3E"));
            gc.fillRoundRect(barX, panelY + 54, barW, 12, 6, 6);
            double energyRatio = player.getMaxEnergy() > 0
                    ? Math.max(0.0, Math.min(1.0, player.getEnergy() / player.getMaxEnergy())) : 0.0;
            gc.setFill(player.getEnergy() >= 100.0 ? Color.web("#FACC15") : Color.web("#00D2D3"));
            gc.fillRoundRect(barX, panelY + 54, barW * energyRatio, 12, 6, 6);

            // 3. THANH ĐỘ BỀN KHIÊN [S] (Hấp thụ sát thương & chống choáng cho đến khi vỡ)
            gc.setFill(Color.web("#2C2C3E"));
            gc.fillRoundRect(barX, panelY + 74, barW, 12, 6, 6);
            if (player.isShieldBroken() && Player.SHIELD_BREAK_COOLDOWN > 0.0) {
                gc.setFill(Color.web("#F97316"));
                gc.fillText(String.format("VỠ: %.1fs", player.getShieldBreakTimer()), panelX + 14, panelY + 84);
                double recoverRatio = Math.max(0.0, Math.min(1.0,
                        1.0 - (player.getShieldBreakTimer() / Player.SHIELD_BREAK_COOLDOWN)));
                gc.setFill(Color.web("#EF4444"));
                gc.fillRoundRect(barX, panelY + 74, barW * recoverRatio, 12, 6, 6);
            } else {
                double shieldRatio = player.getShieldRatio();
                Color shieldColor = shieldRatio <= 0.35 ? Color.web("#F59E0B") : Color.web("#38BDF8");
                gc.setFill(shieldColor);
                gc.fillText(String.format("KHIÊN: %.0f/%.0f", player.getShieldHp(), player.getMaxShieldHp()), panelX + 14, panelY + 84);
                gc.fillRoundRect(barX, panelY + 74, barW * shieldRatio, 12, 6, 6);
            }

            // 4. CHỈ SỐ CƠ BẢN
            gc.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 11.5));
            gc.setFill(Color.web("#CBD5E1"));
            gc.fillText(String.format("ATK: %.0f  |  DEF: %.0f  |  SPD: %.0f px/s",
                    player.getAtk(), player.getDef(), player.getSpd()), panelX + 14, panelY + 108, panelW - 28);

            // 5. TRẠNG THÁI KỸ NĂNG & ĐỠ ĐÒN
            String dashStatus = player.getDashCooldownTimer() <= 0 ? "Sẵn sàng" : String.format("%.1fs", player.getDashCooldownTimer());
            String blockStatus = player.isShieldBroken()
                    ? String.format("VỠ (%.1fs)", player.getShieldBreakTimer())
                    : (player.isBlocking() ? "ĐANG BẬT" : "Sẵn sàng [S]");
            String superUlti = player.getEnergy() >= 100.0 ? "Chưởng [I]: SẴN SÀNG!" : String.format("Chưởng [I]: %.0f/100", player.getEnergy());

            gc.setFill(player.isShieldBroken() ? Color.web("#FDBA74") : Color.web("#E2E8F0"));
            gc.fillText("Dash [L]: " + dashStatus + "  |  Khiên: " + blockStatus, panelX + 14, panelY + 128, panelW - 28);

            gc.setFill(player.getEnergy() >= 100.0 ? Color.web("#FACC15") : Color.web("#94A3B8"));
            gc.fillText(superUlti + "  |  Bão [U]: Chậm 50%", panelX + 14, panelY + 148, panelW - 28);
        } finally {
            gc.restore();
        }
    }

    /**
     * Vẽ túi đồ 6 ô cố định gọn gàng ở đáy giữa màn hình (không đè thanh máu Boss hay bảng nhiệm vụ).
     */
    public void renderInventoryHUD(GraphicsContext gc, Player player) {
        double canvasW = (gc.getCanvas() != null && gc.getCanvas().getWidth() > 0) ? gc.getCanvas().getWidth() : LOGIC_WIDTH;
        double canvasH = (gc.getCanvas() != null && gc.getCanvas().getHeight() > 0) ? gc.getCanvas().getHeight() : LOGIC_HEIGHT;

        double slotSize = 46.0;
        double slotGap = 10.0;
        double panelW = 16.0 * 2 + 6 * slotSize + 5 * slotGap; // 358px
        double panelH = 76.0;
        double startX = (canvasW - panelW) * 0.5;
        double startY = canvasH - panelH - 26.0;

        gc.save();
        try {
            gc.setTextAlign(TextAlignment.LEFT);
            gc.setFill(Color.color(0.06, 0.08, 0.14, 0.88));
            gc.fillRoundRect(startX, startY, panelW, panelH, 10, 10);
            gc.setStroke(Color.web("#50E3C2"));
            gc.setLineWidth(1.4);
            gc.strokeRoundRect(startX, startY, panelW, panelH, 10, 10);

            gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11.5));
            gc.setFill(Color.web("#50E3C2"));
            gc.fillText("TÚI ĐỒ [1..6] + [J] để dùng hoặc trang bị", startX + 16, startY + 17, panelW - 32);

            for (int i = 0; i < 6; i++) {
                double slotX = startX + 16 + i * (slotSize + slotGap);
                double slotY = startY + 23;

                gc.setFill(Color.web("#1C1C2A"));
                gc.fillRoundRect(slotX, slotY, slotSize, slotSize, 7, 7);

                Item item = player.getInventory().getItem(i);
                boolean isEquipped = (item instanceof EquipmentItem eq && eq.isEquipped());

                gc.setStroke(isEquipped ? Color.web("#2ECC71") : Color.web("#3A3A54"));
                gc.setLineWidth(isEquipped ? 2.0 : 1.2);
                gc.strokeRoundRect(slotX, slotY, slotSize, slotSize, 7, 7);

                gc.setFill(Color.web("#FACC15"));
                gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 10));
                gc.fillText(String.valueOf(i + 1), slotX + 4, slotY + 11);

                if (item != null) {
                    double originalX = item.getX();
                    double originalY = item.getY();
                    item.setX(slotX + 7);
                    item.setY(slotY + 8);
                    item.render(gc);
                    item.setX(originalX);
                    item.setY(originalY);

                    if (isEquipped) {
                        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 8.5));
                        gc.setFill(Color.web("#2ECC71"));
                        gc.fillText("MẶC", slotX + 20, slotY + 42);
                    }
                }
            }
        } finally {
            gc.restore();
        }
    }

    /**
     * Vẽ hộp thoại trò chuyện RPG của NPC.
     */
    public void renderDialogueBox(GraphicsContext gc, GiangVienHuongDan teacher) {
        if (teacher == null) return;
        double canvasW = (gc.getCanvas() != null && gc.getCanvas().getWidth() > 0) ? gc.getCanvas().getWidth() : LOGIC_WIDTH;
        double boxW = Math.min(840.0, canvasW - 80.0);
        double boxH = 116.0;
        double boxX = (canvasW - boxW) * 0.5;
        double boxY = 470.0;

        gc.save();
        try {
            gc.setTextAlign(TextAlignment.LEFT);
            gc.setFill(Color.color(0.06, 0.06, 0.12, 0.94));
            gc.fillRoundRect(boxX, boxY, boxW, boxH, 14, 14);
            gc.setStroke(Color.web("#50E3C2"));
            gc.setLineWidth(2.0);
            gc.strokeRoundRect(boxX, boxY, boxW, boxH, 14, 14);

            gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
            gc.setFill(Color.web("#FACC15"));
            gc.fillText(teacher.getName() + " — " + teacher.getTitle(), boxX + 24, boxY + 28, boxW - 48);

            gc.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 14));
            gc.setFill(Color.web("#ECF0F1"));
            gc.fillText(teacher.getCurrentDialogue(), boxX + 24, boxY + 62, boxW - 48);

            gc.setTextAlign(TextAlignment.RIGHT);
            gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
            gc.setFill(Color.web("#50E3C2"));
            gc.fillText("Bấm [E] Để Tiếp Tục ➔", boxX + boxW - 22, boxY + boxH - 16);
        } finally {
            gc.restore();
        }
    }

    /**
     * Vẽ thanh hướng dẫn phím gọn sát mép đáy màn hình (không cắt ngang mặt đất ở y = 620).
     */
    public void renderControlGuide(GraphicsContext gc) {
        double canvasW = (gc.getCanvas() != null && gc.getCanvas().getWidth() > 0) ? gc.getCanvas().getWidth() : LOGIC_WIDTH;
        double canvasH = (gc.getCanvas() != null && gc.getCanvas().getHeight() > 0) ? gc.getCanvas().getHeight() : LOGIC_HEIGHT;

        gc.save();
        try {
            gc.setFill(Color.color(0.04, 0.06, 0.11, 0.78));
            gc.fillRect(0, canvasH - 22.0, canvasW, 22.0);
            gc.setTextAlign(TextAlignment.CENTER);
            gc.setFill(Color.web("#CBD5E1"));
            gc.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 11.5));
            gc.fillText("[A/D] Di chuyển  |  [W/SPACE] Nhảy  |  [L] Dash  |  [J] Combo 3 đòn / Đá xoáy  |  [K] Bắn Auto-Aim  |  [S] Khiên 360°  |  [U] Bão Chậm  |  [I] Chưởng Choáng  |  [1..6+J] Đồ  |  [E] Tương tác",
                    canvasW * 0.5, canvasH - 7.0, canvasW - 32.0);
        } finally {
            gc.restore();
        }
    }
}
