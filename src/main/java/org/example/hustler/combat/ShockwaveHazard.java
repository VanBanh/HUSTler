package org.example.hustler.combat;

import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.hustler.entity.Player;
import org.example.hustler.world.Platform;

import java.util.List;

/**
 * Sóng Xung Kích Mặt Đất ({@code ShockwaveHazard}) sinh ra từ cú lướt cận chiến liên hoàn ở Pha Nước Rút (Màn 4).
 * Hai luồng sóng lan sang trái và phải sát mặt đất, buộc người chơi bật nhảy lên bục để tránh.
 */
public class ShockwaveHazard extends CombatHazard {

    private static final Color TELEGRAPH_COLOR = Color.web("#FF80AB");
    private static final Color WAVE_COLOR = Color.web("#FF1744");
    private static final Color WAVE_BORDER = Color.web("#FFD740");
    private static final Font WARN_FONT = Font.font("SansSerif", FontWeight.BOLD, 12);

    private final double originX;
    private final double waveSpeed;
    private final double waveDamage;
    private final double waveWidth = 46.0;
    private final double waveHeight = 48.0;
    private boolean hitPlayerLeft = false;
    private boolean hitPlayerRight = false;

    public ShockwaveHazard(double originX, double groundY,
                           double baseTelegraphSeconds, double activeDurationSeconds,
                           double waveSpeed, double waveDamage) {
        super(originX - 40.0, groundY - 48.0, 80.0, 48.0, baseTelegraphSeconds, activeDurationSeconds);
        this.originX = originX;
        this.waveSpeed = Math.max(180.0, waveSpeed);
        this.waveDamage = Math.max(1.0, waveDamage);
    }

    @Override
    protected void onActiveUpdate(double deltaTime, List<Platform> platforms,
                                  double groundY, double roomWidth, Player player) {
        this.y = groundY - waveHeight;
        double activeTime = Math.max(0.0, elapsed - telegraphDuration);
        double travel = activeTime * waveSpeed;

        double leftX = originX - travel - waveWidth;
        double rightX = originX + travel;

        if (player != null && !player.isDead()) {
            Rectangle2D pBounds = player.getBounds();
            if (!hitPlayerLeft && leftX > 20.0) {
                Rectangle2D leftWave = new Rectangle2D(leftX, y, waveWidth, waveHeight);
                if (leftWave.intersects(pBounds)) {
                    hitPlayerLeft = true;
                    player.takeDamage(waveDamage);
                }
            }
            if (!hitPlayerRight && rightX + waveWidth < roomWidth - 20.0) {
                Rectangle2D rightWave = new Rectangle2D(rightX, y, waveWidth, waveHeight);
                if (rightWave.intersects(pBounds)) {
                    hitPlayerRight = true;
                    player.takeDamage(waveDamage);
                }
            }
        }
    }

    @Override
    public String getWarningLabel() {
        return "⚠ SÓNG XUNG KÍCH!";
    }

    @Override
    public void render(GraphicsContext gc) {
        if (!active || gc == null) {
            return;
        }
        if (isTelegraphing()) {
            gc.setStroke(TELEGRAPH_COLOR);
            gc.setLineWidth(2.5);
            gc.strokeOval(originX - 54.0, y + waveHeight - 16.0, 108.0, 18.0);
            gc.setFill(TELEGRAPH_COLOR);
            gc.setFont(WARN_FONT);
            gc.fillText(getWarningLabel(), originX - 54.0, y - 4.0);
        } else {
            double activeTime = Math.max(0.0, elapsed - telegraphDuration);
            double travel = activeTime * waveSpeed;
            double leftX = originX - travel - waveWidth;
            double rightX = originX + travel;

            gc.setFill(WAVE_COLOR);
            gc.setStroke(WAVE_BORDER);
            gc.setLineWidth(2.0);
            if (leftX > 16.0) {
                gc.fillRoundRect(leftX, y, waveWidth, waveHeight, 10, 10);
                gc.strokeRoundRect(leftX, y, waveWidth, waveHeight, 10, 10);
            }
            if (rightX < 1880.0) {
                gc.fillRoundRect(rightX, y, waveWidth, waveHeight, 10, 10);
                gc.strokeRoundRect(rightX, y, waveWidth, waveHeight, 10, 10);
            }
        }
    }
}
