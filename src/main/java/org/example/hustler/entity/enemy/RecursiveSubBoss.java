package org.example.hustler.entity.enemy;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.hustler.entity.Player;
import org.example.hustler.entity.enemy.boss.GuardSquadProfile;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Boss phụ Màn 3 (CTDL &amp; GT): <b>Boss Phụ Phân Thân Đệ Quy ({@code RecursiveSubBoss})</b>.
 * <ul>
 *   <li>Khi bản thể gốc bị hạ gục ({@code remainingSplits > 0}), nó tách thành <b>2 bản sao nhỏ hơn</b>
 *       (ít máu hơn nhưng chạy nhanh hơn đáng kể).</li>
 *   <li>Boss chính chỉ mất trạng thái Bất Tử khi toàn bộ cây phân thân đệ quy bị tiêu diệt hoàn toàn.</li>
 * </ul>
 */
public class RecursiveSubBoss extends MidtermSubBoss {

    public static final int DEFAULT_SPLIT_DEPTH = 1;
    public static final double CLONE_SCALE_FACTOR = 0.78;
    public static final double CLONE_HEALTH_RATIO = 0.45;
    public static final double CLONE_DAMAGE_RATIO = 0.75;
    public static final double CLONE_SPEED_BOOST = 1.32;

    private static final Color CLONE_BORDER_COLOR = Color.web("#EA80FC");
    private static final Font DEPTH_FONT = Font.font("Monospaced", FontWeight.EXTRA_BOLD, 11);

    private final int generation;
    private final int remainingSplits;
    private final boolean summonsGuards;
    private boolean splitTriggered = false;
    private final List<RecursiveSubBoss> childClones = new ArrayList<>(2);

    public RecursiveSubBoss(double x, double y) {
        this("CTDL & GT", "IT3011", x, y, DEFAULT_MAX_HEALTH, DEFAULT_DAMAGE, 155.0, 0, DEFAULT_SPLIT_DEPTH);
    }

    public RecursiveSubBoss(String parentCourseName, String courseCode, double x, double y,
                            double baseMaxHealth, double baseDamage, double speed,
                            int generation, int remainingSplits) {
        super(parentCourseName, courseCode, x, y,
                DEFAULT_WIDTH * Math.pow(CLONE_SCALE_FACTOR, generation),
                DEFAULT_HEIGHT * Math.pow(CLONE_SCALE_FACTOR, generation),
                baseMaxHealth, baseDamage, speed,
                GuardSquadProfile.dsaSuicideBomber());
        this.generation = Math.max(0, generation);
        this.remainingSplits = Math.max(0, remainingSplits);
        this.summonsGuards = (generation == 0);
        setName(generation == 0
                ? "Đệ Quy Gốc T(n)"
                : "Bản Sao Đệ Quy T(n/" + (1 << generation) + ")");
    }

    @Override
    protected void onAfterStrategyUpdate(double deltaTime, Player player) {
        if (summonsGuards) {
            super.onAfterStrategyUpdate(deltaTime, player);
        }
    }

    @Override
    protected void onDeath() {
        super.onDeath();
        if (remainingSplits > 0 && !splitTriggered) {
            splitTriggered = true;
            spawnRecursiveChildren();
        }
    }

    private void spawnRecursiveChildren() {
        double nextBaseHp = Math.max(60.0, this.baseMaxHealth * CLONE_HEALTH_RATIO);
        double nextBaseDmg = Math.max(8.0, this.baseDamage * CLONE_DAMAGE_RATIO);
        double nextSpeed = this.speed * CLONE_SPEED_BOOST;
        double childHeight = DEFAULT_HEIGHT * Math.pow(CLONE_SCALE_FACTOR, generation + 1);
        double spawnY = this.y + (this.height - childHeight);
        double offset = Math.max(36.0, this.width * 0.70);

        double minX = 70.0;
        double maxX = Math.max(minX, roomWidth - 110.0);

        RecursiveSubBoss leftClone = new RecursiveSubBoss(
                "CTDL & GT", courseCode,
                Math.clamp(this.x - offset, minX, maxX), spawnY,
                nextBaseHp, nextBaseDmg, nextSpeed,
                generation + 1, remainingSplits - 1
        );
        RecursiveSubBoss rightClone = new RecursiveSubBoss(
                "CTDL & GT", courseCode,
                Math.clamp(this.x + offset, minX, maxX), spawnY,
                nextBaseHp, nextBaseDmg, nextSpeed,
                generation + 1, remainingSplits - 1
        );

        for (RecursiveSubBoss clone : List.of(leftClone, rightClone)) {
            clone.setRoomWidth(this.roomWidth);
            clone.setTarget(this.target);
            if (this.knownPlatforms != null) {
                clone.setKnownPlatforms(this.knownPlatforms);
            }
            childClones.add(clone);
            spawnMinion(clone);
        }
    }

    /**
     * Kiểm tra toàn bộ cây đệ quy bắt đầu từ nút này đã bị tiêu diệt hết chưa.
     */
    public boolean isEntireTreeDefeated() {
        if (!isDead() && isActive()) {
            return false;
        }
        for (RecursiveSubBoss child : childClones) {
            if (!child.isEntireTreeDefeated()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Trả về một bản thể đang sống bất kỳ trong cây đệ quy (phục vụ hiển thị HUD hoặc hoán đổi vị trí với Boss).
     */
    public RecursiveSubBoss findFirstAliveNode() {
        if (isActive() && !isDead()) {
            return this;
        }
        for (RecursiveSubBoss child : childClones) {
            RecursiveSubBoss found = child.findFirstAliveNode();
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    public int countAliveNodes() {
        int count = (isActive() && !isDead()) ? 1 : 0;
        for (RecursiveSubBoss child : childClones) {
            count += child.countAliveNodes();
        }
        return count;
    }

    public List<RecursiveSubBoss> getChildClones() {
        return Collections.unmodifiableList(childClones);
    }

    public int getGeneration() {
        return generation;
    }

    @Override
    public void render(GraphicsContext gc) {
        if (!active || isDead() || gc == null) {
            return;
        }
        super.render(gc);

        gc.setStroke(CLONE_BORDER_COLOR);
        gc.setLineWidth(2.0);
        gc.strokeRoundRect(x + 2, y + 2, width - 4, height - 4, 12, 12);

        gc.setFill(CLONE_BORDER_COLOR);
        gc.setFont(DEPTH_FONT);
        String tag = generation == 0 ? "T(n) [TÁCH x2]" : "CLONE #" + generation;
        gc.fillText(tag, getCenterX() - tag.length() * 3.6, y - 22);
    }
}
