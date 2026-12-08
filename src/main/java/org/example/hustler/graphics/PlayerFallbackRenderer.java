package org.example.hustler.graphics;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.hustler.combat.AttackHitbox;
import org.example.hustler.entity.Player;

/**
 * Bộ vẽ đồ họa dự phòng (procedural fallback) cho nhân vật {@link Player}.
 * <p>
 * Tách phần vẽ JavaFX {@link GraphicsContext} ra khỏi {@link Player} nhằm tuân thủ
 * nguyên lý Đơn trách nhiệm (SRP) theo ARCHITECTURE.md v2.1.
 */
public final class PlayerFallbackRenderer {

    private PlayerFallbackRenderer() {
    }

    public static void render(GraphicsContext gc, Player player) {
        if (gc == null || player == null) {
            return;
        }

        for (Player.DashGhost ghost : player.getDashGhosts()) {
            double alpha = ghost.getAlpha();
            if (alpha <= 0) {
                continue;
            }
            gc.setFill(Color.color(0.0, 0.85, 1.0, alpha * 0.40));
            gc.fillRoundRect(ghost.getX(), ghost.getY(), ghost.getWidth(), ghost.getHeight(), 8, 8);

            gc.setStroke(Color.color(1.0, 1.0, 1.0, alpha * 0.60));
            gc.setLineWidth(1.2);
            gc.strokeRoundRect(ghost.getX(), ghost.getY(), ghost.getWidth(), ghost.getHeight(), 8, 8);
        }

        double dashBurstTimer = player.getDashBurstTimer();
        if (dashBurstTimer > 0) {
            double ringRadius = (0.22 - dashBurstTimer) * 160.0;
            double alpha = Math.max(0.0, dashBurstTimer / 0.22);
            gc.setStroke(Color.color(0.0, 0.9, 1.0, alpha));
            gc.setLineWidth(3.0 * alpha);
            gc.strokeOval(
                    player.getDashBurstX() - ringRadius,
                    player.getDashBurstY() - ringRadius,
                    ringRadius * 2,
                    ringRadius * 2
            );
        }

        double x = player.getX();
        double y = player.getY();
        double width = player.getWidth();
        double height = player.getHeight();

        if (!player.isAlive()) {
            gc.setFill(Color.web("#555566"));
            gc.fillRect(x, y + height - 16, width, 16);
            return;
        }

        double dashTimer = player.getDashTimer();
        boolean facingRight = player.isFacingRight();

        if (dashTimer > 0) {
            double streakAlpha = Math.max(0.2, dashTimer / Player.DASH_DURATION);
            gc.setStroke(Color.color(0.4, 0.9, 1.0, streakAlpha * 0.8));
            gc.setLineWidth(2.5);

            double tailX = facingRight ? x - 40 : x + width + 40;
            double frontX = facingRight ? x + 10 : x + width - 10;

            gc.strokeLine(tailX, y + 14, frontX, y + 14);
            gc.strokeLine(tailX - (facingRight ? 15 : -15), y + 28, frontX, y + 28);
            gc.strokeLine(tailX, y + 44, frontX, y + 44);
            gc.strokeLine(tailX - (facingRight ? 10 : -10), y + 54, frontX, y + 54);
        }

        if (player.getDoubleJumpEffectTimer() > 0) {
            gc.setStroke(Color.web("#50E3C2"));
            gc.setLineWidth(2.5);
            gc.strokeOval(x - 8, y + height - 10, width + 16, 12);
        }

        if (player.isInvincible() && dashTimer <= 0 && ((int) (player.getInvincibilityTimer() * 20) % 2 == 0)) {
            return;
        }

        double renderW = width;
        double renderH = height;
        double renderX = x;
        double renderY = y;

        if (dashTimer > 0) {
            renderW = width * 1.25;
            renderH = height * 0.88;
            renderY = y + (height - renderH);
            if (!facingRight) {
                renderX = x - (renderW - width);
            }
        }

        // Thân nhân vật
        gc.setFill(Color.web("#2980B9"));
        gc.fillRoundRect(renderX, renderY, renderW, renderH, 8, 8);

        // Mặt và mắt
        gc.setFill(Color.web("#F5CBA7"));
        gc.fillRoundRect(renderX + 4, renderY + 4, renderW - 8, 22, 6, 6);

        gc.setFill(Color.web("#1A252F"));
        double eyeX = facingRight ? (renderX + renderW - 12) : (renderX + 8);
        gc.fillOval(eyeX, renderY + 10, 4, 4);

        // Áo đồng phục HUST (Đỏ & Trắng)
        gc.setFill(Color.web("#C0392B"));
        gc.fillRect(renderX + 4, renderY + 26, renderW - 8, renderH - 28);
        gc.setFill(Color.WHITE);
        gc.fillRect(renderX + (renderW / 2) - 2, renderY + 26, 4, renderH - 28);

        if (dashTimer > 0) {
            gc.setStroke(Color.web("#00E5FF"));
            gc.setLineWidth(2.5);
        } else {
            gc.setStroke(Color.web("#1B4F72"));
            gc.setLineWidth(1.5);
        }
        gc.strokeRoundRect(renderX, renderY, renderW, renderH, 8, 8);

        // Thanh máu mini trên đầu
        double barWidth = width + 10.0;
        double barHeight = 6.0;
        double barX = x - 5.0;
        double barY = y - 14.0;

        gc.setFill(Color.web("#333333"));
        gc.fillRect(barX, barY, barWidth, barHeight);

        double healthPercent = Math.max(0.0, player.getHp() / player.getMaxHp());
        gc.setFill(healthPercent > 0.3 ? Color.web("#2ECC71") : Color.web("#E74C3C"));
        gc.fillRect(barX, barY, barWidth * healthPercent, barHeight);

        gc.setStroke(Color.BLACK);
        gc.setLineWidth(0.8);
        gc.strokeRect(barX, barY, barWidth, barHeight);

        // Banner tên chiêu thức
        String lastExecutedSkill = player.getLastExecutedSkill();
        if (player.getSkillBannerTimer() > 0 && lastExecutedSkill != null && !lastExecutedSkill.isEmpty()) {
            gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 13));
            gc.setFill(Color.web("#FFEAA7"));
            gc.fillText(lastExecutedSkill, x - 18, y - 24);
        }

        // Hiệu ứng Đỡ đòn (Guard Shield & Block Sparks)
        if (player.isBlocking()) {
            double shieldRadius = 64.0;
            double shieldCenterX = x + (width / 2.0);
            double shieldCenterY = y + (height / 2.0);

            gc.setFill(Color.color(0.0, 0.85, 1.0, 0.20));
            gc.fillOval(shieldCenterX - shieldRadius, shieldCenterY - shieldRadius, shieldRadius * 2, shieldRadius * 2);

            gc.setStroke(Color.color(0.0, 0.9, 1.0, 0.85));
            gc.setLineWidth(3.5);
            gc.strokeOval(shieldCenterX - shieldRadius, shieldCenterY - shieldRadius, shieldRadius * 2, shieldRadius * 2);

            gc.setStroke(Color.color(0.95, 0.77, 0.06, 0.40));
            gc.setLineWidth(6.0);
            gc.strokeOval(
                    shieldCenterX - shieldRadius - 2,
                    shieldCenterY - shieldRadius - 2,
                    (shieldRadius + 2) * 2,
                    (shieldRadius + 2) * 2
            );

            if (player.getBlockSparkTimer() > 0) {
                gc.setStroke(Color.WHITE);
                gc.setLineWidth(2.0);
                gc.strokeLine(shieldCenterX - 20, shieldCenterY - 14, shieldCenterX - 35, shieldCenterY - 24);
                gc.strokeLine(shieldCenterX + 20, shieldCenterY, shieldCenterX + 35, shieldCenterY);
                gc.strokeLine(shieldCenterX, shieldCenterY + 20, shieldCenterX, shieldCenterY + 35);
            }

            gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 11));
            gc.setFill(player.getShieldRatio() <= 0.35 ? Color.web("#F97316") : Color.web("#38BDF8"));
            gc.fillText(String.format("[KHIÊN %.0f/%.0f]", player.getShieldHp(), player.getMaxShieldHp()), x - 16, y - 26);
        }

        // Hiển thị trạng thái khống chế (Stun / Slow)
        if (player.isStunned()) {
            gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 11));
            gc.setFill(Color.web("#F1C40F"));
            gc.fillText("[CHOÁNG]", x - 4, y - 38);
        } else if (player.isSlowed()) {
            gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 11));
            gc.setFill(Color.web("#00E5FF"));
            gc.fillText("[LÀM CHẬM]", x - 8, y - 38);
        }

        // Vẽ toàn bộ các đòn đánh & phi tiêu đang hoạt động
        for (AttackHitbox atk : player.getActiveAttacks()) {
            atk.render(gc);
        }
    }
}
