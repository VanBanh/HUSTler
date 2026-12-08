package org.example.hustler.item;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import org.example.hustler.entity.Player;

/**
 * Vật phẩm tiêu hao: Lon Bò Húc (Nước tăng lực qua đêm mùa thi cử).
 * Tăng tốc chạy (+60 SPD) và hồi phục 15 HP cho người chơi.
 */
public class LonBoHuc extends ConsumableItem {

    private static final double SPEED_BOOST = 60.0;
    private static final double HEAL_AMOUNT = 15.0;
    public static final double MAX_BOOSTED_SPEED = 480.0;

    public LonBoHuc(double x, double y) {
        super("item_lon_bo_huc", "Lon Bò Húc", "Nước tăng lực thức đêm ôn thi giải tích, tăng 60 SPD (tối đa 480) và hồi 15 HP.", x, y);
    }

    @Override
    public void applyEffect(Player player) {
        if (player != null) {
            player.heal(HEAL_AMOUNT);
            double currentSpd = player.getSpd();
            double boostedSpd = Math.min(MAX_BOOSTED_SPEED, currentSpd + SPEED_BOOST);
            player.setSpd(Math.max(currentSpd, boostedSpd));
        }
    }

    @Override
    public void render(GraphicsContext gc) {
        if (renderSpriteIcon(gc, "items/item_lon_bo_huc.png")) {
            return;
        }
        double currentY = getY() + getFloatOffset();
        // Vẽ lon màu vàng kim đặc trưng
        gc.setFill(Color.web("#F5B041"));
        gc.fillRoundRect(getX() + 6, currentY + 2, getWidth() - 12, getHeight() - 4, 4, 4);
        // Dải xanh dương / đỏ thương hiệu
        gc.setFill(Color.web("#2980B9"));
        gc.fillRect(getX() + 6, currentY + 12, getWidth() - 12, 6);
        gc.setFill(Color.web("#C0392B"));
        gc.fillRect(getX() + 6, currentY + 18, getWidth() - 12, 4);
        // Viền bạc
        gc.setStroke(Color.web("#BDC3C7"));
        gc.setLineWidth(1.5);
        gc.strokeRoundRect(getX() + 6, currentY + 2, getWidth() - 12, getHeight() - 4, 4, 4);
    }
}
