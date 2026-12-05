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
 * Tia Laser / Sóng Quét Phân Tầng tận dụng hệ thống Bục Nhảy ({@link Platform}):
 * <ul>
 *   <li>{@link SweepMode#GROUND_LOW}: Quét sát mặt đất — buộc người chơi nhấn {@code [W/SPACE]} nhảy lên bục để né.</li>
 *   <li>{@link SweepMode#UPPER_PLATFORM}: Quét ngang qua tầng bục cao — buộc người chơi nhấn {@code [S]} tụt bục để né.</li>
 *   <li>{@link SweepMode#VERTICAL_COLUMN}: Cột laser quét ngang qua các bục nhảy — ép người chơi di chuyển liên tục.</li>
 * </ul>
 */
public class LaserSweepHazard extends CombatHazard {

    public enum SweepMode {
        GROUND_LOW,
        UPPER_PLATFORM,
        VERTICAL_COLUMN
    }

    private static final Color TELEGRAPH_FILL = Color.rgb(255, 215, 64, 0.18);
    private static final Color TELEGRAPH_STROKE = Color.web("#FFD740");
    private static final Color BEAM_OUTER_COLOR = Color.rgb(255, 23, 68, 0.52);
    private static final Color BEAM_CORE_COLOR = Color.web("#FFF59D");
    private static final Color WARNING_TEXT_COLOR = Color.web("#FFEA00");
    private static final Font WARNING_FONT = Font.font("SansSerif", FontWeight.EXTRA_BOLD, 14);

    private final SweepMode mode;
    private final double damagePerSecond;
    private final double sweepSpeedX;
    private final String customTitle;
    private double damageTickCooldown = 0.0;

    public LaserSweepHazard(SweepMode mode, double x, double y, double width, double height,
                            double baseTelegraphSeconds, double activeDurationSeconds,
                            double damagePerSecond, double sweepSpeedX, String customTitle) {
        super(x, y, width, height, baseTelegraphSeconds, activeDurationSeconds);
        this.mode = mode != null ? mode : SweepMode.GROUND_LOW;
        this.damagePerSecond = Math.max(1.0, damagePerSecond);
        this.sweepSpeedX = sweepSpeedX;
        this.customTitle = (customTitle != null && !customTitle.isBlank()) ? customTitle : "LASER";
    }

    public static LaserSweepHazard createGroundSweep(double roomWidth, double groundY,
                                                     double baseTelegraphSeconds, double activeSeconds,
                                                     double dps, String title) {
        double beamHeight = 46.0;
        return new LaserSweepHazard(
                SweepMode.GROUND_LOW,
                32.0, groundY - beamHeight, Math.max(200.0, roomWidth - 64.0), beamHeight,
                baseTelegraphSeconds, activeSeconds, dps, 0.0, title
        );
    }

    public static LaserSweepHazard createUpperPlatformSweep(double roomWidth, double bandCenterY,
                                                            double baseTelegraphSeconds, double activeSeconds,
                                                            double dps, String title) {
        double beamHeight = 56.0;
        return new LaserSweepHazard(
                SweepMode.UPPER_PLATFORM,
                32.0, bandCenterY - beamHeight * 0.5, Math.max(200.0, roomWidth - 64.0), beamHeight,
                baseTelegraphSeconds, activeSeconds, dps, 0.0, title
        );
    }

    public static LaserSweepHazard createVerticalColumnSweep(double startX, double groundY, double sweepSpeedX,
                                                             double baseTelegraphSeconds, double activeSeconds,
                                                             double dps, String title) {
        double topY = 96.0;
        return new LaserSweepHazard(
                SweepMode.VERTICAL_COLUMN,
                startX, topY, 58.0, Math.max(200.0, groundY - topY),
                baseTelegraphSeconds, activeSeconds, dps, sweepSpeedX, title
        );
    }

    @Override
    protected void onActiveUpdate(double deltaTime, List<Platform> platforms,
                                  double groundY, double roomWidth, Player player) {
        if (damageTickCooldown > 0) {
            damageTickCooldown = Math.max(0.0, damageTickCooldown - deltaTime);
        }

        if (mode == SweepMode.VERTICAL_COLUMN && Math.abs(sweepSpeedX) > 1e-3) {
            x += sweepSpeedX * deltaTime;
            double maxX = Math.max(40.0, roomWidth - 40.0 - width);
            if (x < 40.0) {
                x = 40.0;
            } else if (x > maxX) {
                x = maxX;
            }
        }

        if (player != null && !player.isDead() && getBounds().intersects(player.getBounds())) {
            if (damageTickCooldown <= 0) {
                player.takeDamage(damagePerSecond * 0.25);
                player.applySlow(0.70, 0.35);
                damageTickCooldown = 0.22;
            }
        }
    }

    public SweepMode getMode() {
        return mode;
    }

    @Override
    public String getWarningLabel() {
        return switch (mode) {
            case GROUND_LOW -> "⚠ " + customTitle + " QUÉT MẶT ĐẤT — NHẢY LÊN BỤC [W/SPACE]!";
            case UPPER_PLATFORM -> "⚠ " + customTitle + " QUÉT TẦNG TRÊN — TỤT BỤC [S]!";
            case VERTICAL_COLUMN -> "⚠ " + customTitle + " QUÉT DỌC — DI CHUYỂN KHỎI CỘT TIA!";
        };
    }

    @Override
    public void render(GraphicsContext gc) {
        if (!active || gc == null) {
            return;
        }
        Rectangle2D rect = getBounds();
        if (isTelegraphing()) {
            double pulse = 0.5 + 0.5 * Math.sin(elapsed * 22.0);
            gc.setFill(TELEGRAPH_FILL);
            gc.fillRect(rect.getMinX(), rect.getMinY(), rect.getWidth(), rect.getHeight());

            gc.setStroke(TELEGRAPH_STROKE.deriveColor(0, 1.0, 1.0, 0.55 + 0.45 * pulse));
            gc.setLineWidth(2.5);
            gc.setLineDashes(12.0, 8.0);
            gc.strokeRect(rect.getMinX(), rect.getMinY(), rect.getWidth(), rect.getHeight());
            gc.setLineDashes(null);

            gc.setFill(WARNING_TEXT_COLOR);
            gc.setFont(WARNING_FONT);
            double tx = (mode == SweepMode.VERTICAL_COLUMN)
                    ? Math.clamp(rect.getMinX() - 120.0, 40.0, 1460.0)
                    : rect.getMinX() + rect.getWidth() * 0.34;
            double ty = (mode == SweepMode.VERTICAL_COLUMN)
                    ? 130.0
                    : Math.max(115.0, rect.getMinY() - 8.0);
            gc.fillText(String.format("%s (%.1fs)", getWarningLabel(), getTelegraphRemaining()), tx, ty);
        } else {
            gc.setFill(BEAM_OUTER_COLOR);
            gc.fillRect(rect.getMinX(), rect.getMinY(), rect.getWidth(), rect.getHeight());

            gc.setFill(BEAM_CORE_COLOR);
            if (mode == SweepMode.VERTICAL_COLUMN) {
                gc.fillRect(rect.getMinX() + rect.getWidth() * 0.28, rect.getMinY(),
                        rect.getWidth() * 0.44, rect.getHeight());
            } else {
                gc.fillRect(rect.getMinX(), rect.getMinY() + rect.getHeight() * 0.28,
                        rect.getWidth(), rect.getHeight() * 0.44);
            }
        }
    }
}
