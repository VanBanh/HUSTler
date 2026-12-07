package org.example.hustler.combat;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.hustler.entity.Player;
import org.example.hustler.world.Platform;

import java.util.List;

/**
 * Tuyệt kỹ Màn 2 (Giải Tích 1): <b>Mưa Tích Phân ({@code IntegralRainHazard})</b>.
 * <p>
 * Các dòng tích phân rơi dày đặc từ trần giảng đường xuống mặt đất. Các bục địa hình ({@link Platform})
 * sẽ chắn đứng luồng mưa phía trên chúng, buộc người chơi phải nấp bên dưới bục nhảy để an toàn.
 */
public class IntegralRainHazard extends CombatHazard {

    private static final Color TELEGRAPH_SKY_LANE = Color.rgb(0, 229, 255, 0.12);
    private static final Color RAIN_STREAK_COLOR = Color.web("#40C4FF");
    private static final Color SHELTER_SAFE_FILL = Color.rgb(105, 240, 174, 0.14);
    private static final Color SHELTER_SAFE_TEXT = Color.web("#69F0AE");
    private static final Color WARNING_TEXT_COLOR = Color.web("#80D8FF");
    private static final Font WARNING_FONT = Font.font("SansSerif", FontWeight.EXTRA_BOLD, 16);
    private static final Font SYMBOL_FONT = Font.font("Monospaced", FontWeight.BOLD, 14);
    private static final Font SAFE_FONT = Font.font("SansSerif", FontWeight.BOLD, 12);

    private final double damagePerSecond;
    private double tickCooldown = 0.0;
    private List<Platform> lastPlatforms = List.of();
    private double lastGroundY = 620.0;

    public IntegralRainHazard(double roomWidth, double groundY,
                              double baseTelegraphSeconds, double activeDurationSeconds,
                              double damagePerSecond) {
        super(0.0, 0.0, roomWidth, groundY, baseTelegraphSeconds, activeDurationSeconds);
        this.damagePerSecond = Math.max(1.0, damagePerSecond);
        this.lastGroundY = groundY;
    }

    @Override
    protected void onTelegraphUpdate(double deltaTime, List<Platform> platforms,
                                     double groundY, double roomWidth, Player player) {
        this.lastPlatforms = platforms != null ? platforms : List.of();
        this.lastGroundY = groundY;
        this.width = roomWidth;
    }

    @Override
    protected void onActiveUpdate(double deltaTime, List<Platform> platforms,
                                  double groundY, double roomWidth, Player player) {
        this.lastPlatforms = platforms != null ? platforms : List.of();
        this.lastGroundY = groundY;
        this.width = roomWidth;

        if (tickCooldown > 0) {
            tickCooldown = Math.max(0.0, tickCooldown - deltaTime);
        }

        if (player != null && player.isAlive() && !isShelteredUnderPlatform(player, this.lastPlatforms)) {
            if (tickCooldown <= 0) {
                player.takeDamage(damagePerSecond * 0.25, 0.0, 0.0);
                player.applySlow(0.30, 0.75);
                tickCooldown = 0.22;
            }
        }
    }

    /**
     * Kiểm tra người chơi có đang đứng nấp bên dưới ít nhất một bục địa hình ({@link Platform}) hay không.
     * Đứng TRÊN mặt bục sẽ KHÔNG được che chắn; phải đứng DƯỚI gầm bục mới tránh được Mưa Tích Phân.
     */
    public static boolean isShelteredUnderPlatform(Player player, List<Platform> platforms) {
        if (player == null || platforms == null || platforms.isEmpty()) {
            return false;
        }
        double px = player.getCenterX();
        double playerTop = player.getY();
        for (Platform p : platforms) {
            boolean horizontallyCovered = (px >= p.getX() + 4.0) && (px <= p.getX() + p.getWidth() - 4.0);
            boolean belowPlatformCeiling = playerTop >= (p.getY() + p.getHeight() - 6.0);
            if (horizontallyCovered && belowPlatformCeiling) {
                return true;
            }
        }
        return false;
    }

    private double computeRainBlockingY(double columnX) {
        double stopY = lastGroundY;
        for (Platform p : lastPlatforms) {
            if (columnX >= p.getX() && columnX <= p.getX() + p.getWidth()) {
                stopY = Math.min(stopY, p.getY());
            }
        }
        return stopY;
    }

    @Override
    public String getWarningLabel() {
        return "⚠ MƯA TÍCH PHÂN ∫f(x)dx — CHUI XUỐNG DƯỚI BỤC ĐỂ TRÚ ẨN!";
    }

    @Override
    public void render(GraphicsContext gc) {
        if (!active || gc == null) {
            return;
        }

        // Vẽ vùng trú ẩn an toàn màu xanh ngọc ngay dưới các bục nhảy
        for (Platform p : lastPlatforms) {
            double shelterTop = p.getY() + p.getHeight();
            double shelterH = Math.max(0.0, lastGroundY - shelterTop);
            if (shelterH > 20.0) {
                gc.setFill(SHELTER_SAFE_FILL);
                gc.fillRect(p.getX(), shelterTop, p.getWidth(), shelterH);
                gc.setFill(SHELTER_SAFE_TEXT);
                gc.setFont(SAFE_FONT);
                gc.fillText("🛡 VÙNG CHE MƯA", p.getX() + 18, lastGroundY - 12);
            }
        }

        if (isTelegraphing()) {
            gc.setFill(TELEGRAPH_SKY_LANE);
            for (double colX = 60.0; colX < width - 40.0; colX += 80.0) {
                double stopY = computeRainBlockingY(colX + 18.0);
                gc.fillRect(colX, 68.0, 36.0, Math.max(0.0, stopY - 68.0));
            }
            gc.setFill(WARNING_TEXT_COLOR);
            gc.setFont(WARNING_FONT);
            gc.fillText(String.format("%s (%.1fs)", getWarningLabel(), getTelegraphRemaining()),
                    width * 0.5 - 290.0, 122.0);
        } else {
            gc.setStroke(RAIN_STREAK_COLOR);
            gc.setLineWidth(2.6);
            gc.setFill(Color.WHITE);
            gc.setFont(SYMBOL_FONT);

            double fallOffset = (elapsed * 620.0) % 120.0;
            for (double colX = 56.0; colX < width - 40.0; colX += 64.0) {
                double stopY = computeRainBlockingY(colX);
                for (double dropY = 70.0 + fallOffset; dropY < stopY - 16.0; dropY += 120.0) {
                    gc.strokeLine(colX, dropY - 22.0, colX, dropY);
                    gc.fillText("∫", colX - 4.0, dropY + 4.0);
                }
            }
        }
    }
}
