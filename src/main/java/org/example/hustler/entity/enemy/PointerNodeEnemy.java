package org.example.hustler.entity.enemy;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.hustler.core.GameSettings;
import org.example.hustler.entity.Player;

/**
 * Thực thể Pha Độ Khó Cao Màn 3 (CTDL &amp; GT): <b>Thực Thể Con Trỏ ({@code PointerNodeEnemy})</b>.
 * <p>
 * Nối dây tham chiếu trực tiếp tới Boss chính ({@code *ptr -> Boss}), liên tục hồi máu cho Boss cho đến khi bị phá hủy.
 * TUYỆT ĐỐI KHÔNG bắn đạn.
 */
public class PointerNodeEnemy extends Enemy {

    public static final double DEFAULT_WIDTH = 50.0;
    public static final double DEFAULT_HEIGHT = 50.0;
    public static final double DEFAULT_MAX_HEALTH = 95.0;
    public static final double BASE_HEAL_PER_SECOND = 24.0;

    private static final Color NODE_FILL = Color.web("#004D40");
    private static final Color NODE_STROKE = Color.web("#69F0AE");
    private static final Color BEAM_OUTER = Color.rgb(105, 240, 174, 0.35);
    private static final Color BEAM_CORE = Color.web("#00E676");
    private static final Font PTR_FONT = Font.font("Monospaced", FontWeight.EXTRA_BOLD, 11);

    private final Enemy linkedBoss;
    private final double anchorY;
    private final String pointerLabel;

    public PointerNodeEnemy(double x, double y) {
        this(x, y, null, "*ptr");
    }

    public PointerNodeEnemy(double x, double y, Enemy linkedBoss, String pointerLabel) {
        super("Con Trỏ Hồi Máu", x, y, DEFAULT_WIDTH, DEFAULT_HEIGHT,
                DEFAULT_MAX_HEALTH, 10.0, 0.0, null);
        this.linkedBoss = linkedBoss;
        this.anchorY = y;
        this.pointerLabel = (pointerLabel != null && !pointerLabel.isBlank()) ? pointerLabel : "*ptr";
    }

    @Override
    protected void onBeforeStrategyUpdate(double deltaTime, Player player) {
        this.vx = 0.0;
        this.vy = 0.0;
        this.y = anchorY + Math.sin(animTimer * 1.6) * 5.0;

        if (deltaTime > 0 && !isStunned() && linkedBoss != null && linkedBoss.isActive() && !linkedBoss.isDead()) {
            double healAmount = BASE_HEAL_PER_SECOND * GameSettings.getEnemyHealthMultiplier() * deltaTime;
            linkedBoss.heal(healAmount);
        }
    }

    public Enemy getLinkedBoss() {
        return linkedBoss;
    }

    @Override
    public void render(GraphicsContext gc) {
        if (!active || isDead() || gc == null) {
            return;
        }

        double cx = getCenterX();
        double cy = getCenterY();

        if (linkedBoss != null && linkedBoss.isActive() && !linkedBoss.isDead()) {
            gc.setStroke(BEAM_OUTER);
            gc.setLineWidth(7.0);
            gc.strokeLine(cx, cy, linkedBoss.getCenterX(), linkedBoss.getCenterY());

            gc.setStroke(BEAM_CORE);
            gc.setLineWidth(2.5);
            gc.setLineDashes(10.0, 6.0);
            gc.strokeLine(cx, cy, linkedBoss.getCenterX(), linkedBoss.getCenterY());
            gc.setLineDashes(null);
        }

        renderHealthBar(gc, NODE_STROKE);

        gc.setFill(NODE_FILL);
        gc.fillOval(x + 3, y + 3, width - 6, height - 6);
        gc.setStroke(NODE_STROKE);
        gc.setLineWidth(2.5);
        gc.strokeOval(x + 3, y + 3, width - 6, height - 6);

        gc.setFill(Color.WHITE);
        gc.setFont(PTR_FONT);
        gc.fillText(pointerLabel, cx - pointerLabel.length() * 3.4, cy + 4);
    }
}
