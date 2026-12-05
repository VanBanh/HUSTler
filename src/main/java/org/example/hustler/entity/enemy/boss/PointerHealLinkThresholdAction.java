package org.example.hustler.entity.enemy.boss;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.hustler.core.GameSettings;
import org.example.hustler.entity.Player;
import org.example.hustler.entity.enemy.CourseBoss;
import org.example.hustler.entity.enemy.PointerNodeEnemy;
import org.example.hustler.world.Platform;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Hành động Pha Độ Khó Cao Màn 3 (CTDL &amp; GT):
 * Triệu hồi <b>2 thực thể Con Trỏ ({@link PointerNodeEnemy})</b> nối dây liên kết hồi máu liên tục và giảm sát thương nhận vào
 * cho Boss; buộc người chơi phải phá hủy 2 Con Trỏ trước khi dứt điểm Boss.
 */
public class PointerHealLinkThresholdAction implements PhaseThresholdAction {

    private static final Color LINK_SHIELD_AURA = Color.rgb(0, 230, 118, 0.18);
    private static final Color LINK_SHIELD_TEXT = Color.web("#69F0AE");
    private static final Font LINK_FONT = Font.font("Monospaced", FontWeight.EXTRA_BOLD, 13);

    private boolean hardTriggered = false;
    private boolean nightmare1Triggered = false;
    private boolean nightmare2Triggered = false;
    private int triggerCount = 0;
    private double summonCastTimer = 0.0;
    private final List<PointerNodeEnemy> activePointers = new ArrayList<>();

    @Override
    public void checkAndTrigger(CourseBoss boss, Player target) {
        if (boss == null || boss.isDead() || !boss.isActive() || boss.isInvulnerableUntilMinionsSpawned()) {
            return;
        }
        pruneDeadPointers();
        if (summonCastTimer > 0 || !GameSettings.isHighDifficulty()) {
            return;
        }

        GameSettings.Difficulty diff = GameSettings.getCurrentDifficulty();
        double hpRatio = boss.getHealthPercentage();

        if (diff == GameSettings.Difficulty.HARD) {
            if (!hardTriggered && hpRatio < CourseBoss.HARD_TELEPORT_HP_THRESHOLD) {
                hardTriggered = true;
                summonPointerPair(boss);
            }
        } else if (diff == GameSettings.Difficulty.NIGHTMARE) {
            if (!nightmare1Triggered && hpRatio <= CourseBoss.NIGHTMARE_FIRST_TELEPORT_HP_THRESHOLD + 1e-9) {
                nightmare1Triggered = true;
                summonPointerPair(boss);
            } else if (nightmare1Triggered && !nightmare2Triggered
                    && hpRatio <= CourseBoss.NIGHTMARE_SECOND_TELEPORT_HP_THRESHOLD + 1e-9) {
                nightmare2Triggered = true;
                summonPointerPair(boss);
            }
        }
    }

    private void summonPointerPair(CourseBoss boss) {
        pruneDeadPointers();
        double leftX = 360.0;
        double leftY = 670.0;
        double rightX = Math.max(900.0, boss.getRoomWidth() - 420.0);
        double rightY = 670.0;

        List<Platform> platforms = boss.getKnownPlatforms();
        if (platforms != null && platforms.size() >= 2) {
            Platform pLeft = platforms.getFirst();
            Platform pRight = platforms.get(Math.min(2, platforms.size() - 1));
            leftX = pLeft.getX() + (pLeft.getWidth() - PointerNodeEnemy.DEFAULT_WIDTH) * 0.5;
            leftY = pLeft.getY() - PointerNodeEnemy.DEFAULT_HEIGHT - 16.0;
            rightX = pRight.getX() + (pRight.getWidth() - PointerNodeEnemy.DEFAULT_WIDTH) * 0.5;
            rightY = pRight.getY() - PointerNodeEnemy.DEFAULT_HEIGHT - 16.0;
        }

        PointerNodeEnemy ptrLeft = new PointerNodeEnemy(leftX, leftY, boss, "*ptr_L");
        PointerNodeEnemy ptrRight = new PointerNodeEnemy(rightX, rightY, boss, "*ptr_R");
        for (PointerNodeEnemy ptr : List.of(ptrLeft, ptrRight)) {
            ptr.setRoomWidth(boss.getRoomWidth());
            ptr.setTarget(boss.getTarget());
            activePointers.add(ptr);
            boss.spawnMinion(ptr);
        }

        triggerCount++;
        summonCastTimer = Math.max(0.20, 0.45 * GameSettings.getTelegraphDurationMultiplier());
        boss.triggerAttackAnimation();
    }

    private void pruneDeadPointers() {
        activePointers.removeIf(p -> p == null || p.isDead() || !p.isActive());
    }

    public List<PointerNodeEnemy> getActivePointers() {
        pruneDeadPointers();
        return Collections.unmodifiableList(activePointers);
    }

    public boolean hasAlivePointers() {
        pruneDeadPointers();
        return !activePointers.isEmpty();
    }

    @Override
    public boolean updateActiveAction(CourseBoss boss, Player target, double deltaTime) {
        pruneDeadPointers();
        if (summonCastTimer > 0 && deltaTime > 0) {
            summonCastTimer = Math.max(0.0, summonCastTimer - deltaTime);
            boss.setVx(0.0);
            return summonCastTimer > 0;
        }
        return false;
    }

    @Override
    public boolean isActionActive() {
        return summonCastTimer > 0 || hasAlivePointers();
    }

    @Override
    public boolean blocksStandardMovement() {
        return summonCastTimer > 0;
    }

    @Override
    public boolean shouldHaltGuardSummoning(CourseBoss boss) {
        return hasAlivePointers();
    }

    @Override
    public double modifyIncomingDamage(CourseBoss boss, double rawDamage) {
        if (hasAlivePointers()) {
            // Giảm 70% sát thương khi còn Con Trỏ liên kết hồi máu để buộc người chơi phá Con Trỏ trước
            return rawDamage * 0.30;
        }
        return rawDamage;
    }

    @Override
    public int getTriggerCount() {
        return triggerCount;
    }

    @Override
    public String getActiveStatusText() {
        pruneDeadPointers();
        return String.format("LIÊN KẾT CON TRỎ HỒI MÁU (*ptr còn %d/2) — Phá Con Trỏ trước!", activePointers.size());
    }

    @Override
    public void renderOverlay(CourseBoss boss, GraphicsContext gc) {
        if (!hasAlivePointers() || gc == null) {
            return;
        }
        gc.setFill(LINK_SHIELD_AURA);
        gc.fillOval(boss.getX() - 20, boss.getY() - 14, boss.getWidth() + 40, boss.getHeight() + 28);
        gc.setFill(LINK_SHIELD_TEXT);
        gc.setFont(LINK_FONT);
        gc.fillText("✚ LIÊN KẾT *PTR HỒI MÁU", boss.getCenterX() - 88, boss.getY() - 24);
    }
}
