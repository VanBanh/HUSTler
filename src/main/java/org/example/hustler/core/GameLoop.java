package org.example.hustler.core;

import javafx.animation.AnimationTimer;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.hustler.combat.Projectile;
import org.example.hustler.data.RoomLoader;
import org.example.hustler.entity.Npc;
import org.example.hustler.entity.Player;
import org.example.hustler.entity.enemy.Enemy;
import org.example.hustler.entity.enemy.EnemyFactory;
import org.example.hustler.world.Room;
import org.example.hustler.world.WorldGraph;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Vòng lặp Game (Game Loop) Side-Scrolling 2D tập trung vào:
 * <ul>
 *   <li>Tách riêng điều khiển tấn công của nhân vật & tương tác khống chế Boss:
 *     <ul>
 *       <li><b>Chuột trái (hoặc phím {@code J})</b>: Đánh cận chiến (Melee Slash) sát thương cao ({@link #PLAYER_MELEE_DAMAGE})
 *           kèm hiệu ứng <b>gây choáng Boss</b> ({@link #PLAYER_MELEE_BOSS_STUN_DURATION}).</li>
 *       <li><b>Chuột phải (hoặc phím {@code K})</b>: Bắn đạn tầm xa (Ranged Shot) sát thương thấp ({@link #PLAYER_BULLET_DAMAGE})
 *           kèm hiệu ứng <b>làm chậm Boss</b> ({@link #PLAYER_BULLET_SLOW_FACTOR}, {@link #PLAYER_BULLET_SLOW_DURATION}).</li>
 *     </ul>
 *   </li>
 *   <li>Bảng Cài Đặt Độ Khó trực tiếp trong game ({@code [P]} hoặc {@code [TAB]}): chỉ bao gồm <b>1 thanh điều chỉnh duy nhất</b>
 *       với 4 mức độ từ <b>Dễ — Bình Thường — Khó — Ác Mộng</b> (ở mức Ác Mộng, Boss định kỳ sinh thêm quái nhỏ như ở nhánh cũ).</li>
 * </ul>
 */
public class GameLoop extends AnimationTimer {

    public static final double VIEWPORT_WIDTH = 1920.0;
    public static final double VIEWPORT_HEIGHT = 1080.0;

    public static final double PLAYER_MELEE_INTERVAL = 0.22;
    public static final double PLAYER_RANGED_INTERVAL = 0.24;
    public static final double PLAYER_BULLET_SPEED = 680.0;
    // Giảm sát thương đòn tầm xa (16.0) + Làm chậm Boss | Tăng sát thương đòn cận chiến (56.0) + Gây choáng Boss
    public static final double PLAYER_BULLET_DAMAGE = 16.0;
    public static final double PLAYER_MELEE_DAMAGE = 56.0;
    public static final double PLAYER_MELEE_BOSS_STUN_DURATION = 0.42;
    public static final double PLAYER_BULLET_SLOW_FACTOR = 0.55;
    public static final double PLAYER_BULLET_SLOW_DURATION = 1.50;

    private final GraphicsContext gc;
    private final RoomLoader roomLoader = new RoomLoader();
    private final Set<KeyCode> activeKeys = new HashSet<>();

    private WorldGraph worldGraph;
    private Player player;

    private long lastFrameNanos = 0L;
    private double meleeCooldown = 0.0;
    private double rangedCooldown = 0.0;
    private boolean mouseLeftDown = false;
    private boolean mouseRightDown = false;
    private double mouseX = VIEWPORT_WIDTH / 2.0;
    private double mouseY = VIEWPORT_HEIGHT / 2.0;

    // Trạng thái Menu Cài Đặt Độ Khó (chỉ gồm 1 thanh 4 mức độ: Dễ - Bình Thường - Khó - Ác Mộng)
    private boolean settingsOpen = false;

    private String dialogueBanner = "Nhấn [P] Cài đặt Độ khó | [Chuột trái/J] Cận chiến (56 ST + Choáng Boss) | [Chuột phải/K] Tầm xa (16 ST + Làm chậm Boss)!";
    private double fadeAlpha = 0.0;

    public GameLoop(GraphicsContext gc, Scene scene) {
        this.gc = gc;
        bindInputs(scene);
        resetCampaign();
    }

    private void bindInputs(Scene scene) {
        Canvas canvas = gc.getCanvas();
        if (canvas != null) {
            canvas.setFocusTraversable(true);
        }

        scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            KeyCode normalized = resolveKeyCode(e);
            if (normalized != null) {
                boolean firstPress = activeKeys.add(normalized);
                if (firstPress) {
                    handleSingleKeyPress(normalized);
                }
            }
        });

        scene.addEventFilter(KeyEvent.KEY_RELEASED, e -> {
            KeyCode normalized = resolveKeyCode(e);
            if (normalized != null) {
                activeKeys.remove(normalized);
                if (normalized == KeyCode.W) {
                    activeKeys.remove(KeyCode.UP);
                }
            }
        });

        scene.setOnMouseMoved(e -> {
            mouseX = e.getX();
            mouseY = e.getY();
        });

        scene.setOnMouseDragged(e -> {
            mouseX = e.getX();
            mouseY = e.getY();
        });

        scene.setOnMousePressed(e -> {
            if (canvas != null) {
                canvas.requestFocus();
            }
            mouseX = e.getX();
            mouseY = e.getY();
            if (settingsOpen) {
                handleSettingsMouseClick(mouseX, mouseY);
                return;
            }
            if (e.getButton() == MouseButton.PRIMARY) {
                // Chuột trái: Đánh cận chiến (kèm gây choáng Boss)
                mouseLeftDown = true;
                performPlayerMeleeAttack(true);
            } else if (e.getButton() == MouseButton.SECONDARY) {
                // Chuột phải: Bắn tầm xa (kèm làm chậm Boss)
                mouseRightDown = true;
                performPlayerRangedAttack(true);
            }
        });

        scene.setOnMouseReleased(e -> {
            if (e.getButton() == MouseButton.PRIMARY) {
                mouseLeftDown = false;
            } else if (e.getButton() == MouseButton.SECONDARY) {
                mouseRightDown = false;
            }
        });
    }

    private KeyCode resolveKeyCode(KeyEvent e) {
        KeyCode code = e.getCode();
        if (code != null && code != KeyCode.UNDEFINED) {
            return code;
        }
        String text = e.getText();
        if (text == null || text.isEmpty()) {
            return code;
        }
        char ch = Character.toLowerCase(text.charAt(0));
        return switch (ch) {
            case 'a', 'ă', 'â', 'á', 'à', 'ả', 'ã', 'ạ' -> KeyCode.A;
            case 'd', 'đ' -> KeyCode.D;
            case 'w', 'ư', 'ơ' -> KeyCode.W;
            case 's' -> KeyCode.S;
            case 'e', 'ê' -> KeyCode.E;
            case 'j' -> KeyCode.J;
            case 'k' -> KeyCode.K;
            case 'p' -> KeyCode.P;
            case 'r' -> KeyCode.R;
            case ' ' -> KeyCode.SPACE;
            case '1' -> KeyCode.DIGIT1;
            case '2' -> KeyCode.DIGIT2;
            case '3' -> KeyCode.DIGIT3;
            case '4' -> KeyCode.DIGIT4;
            case '5' -> KeyCode.DIGIT5;
            default -> code;
        };
    }

    private void handleSingleKeyPress(KeyCode code) {
        // Bật/Tắt bảng Cài đặt Độ khó bằng phím P hoặc TAB
        if (code == KeyCode.P || code == KeyCode.TAB) {
            settingsOpen = !settingsOpen;
            return;
        }

        // Nếu đang mở bảng Cài đặt Độ khó, xử lý phím Trái/Phải để chỉnh thanh 4 mức độ
        if (settingsOpen) {
            handleSettingsMenuInput(code);
            return;
        }

        Room room = worldGraph != null ? worldGraph.getCurrentRoom() : null;
        if (code == KeyCode.R) {
            resetCampaign();
            return;
        }
        if (room == null || player == null) {
            return;
        }

        if (code == KeyCode.W || code == KeyCode.UP || code == KeyCode.SPACE) {
            player.jump();
        } else if (code == KeyCode.S || code == KeyCode.DOWN) {
            player.dropDownFromPlatform(room.getGroundY());
        } else if (code == KeyCode.J) {
            performPlayerMeleeAttack(false);
        } else if (code == KeyCode.K) {
            performPlayerRangedAttack(false);
        } else if (code == KeyCode.E) {
            interactWithNearestNpc(room);
        } else if (code == KeyCode.DIGIT1 || code == KeyCode.NUMPAD1) {
            room.addEnemy(EnemyFactory.createEnemy("DIEM_F", 600 + Math.random() * 800, 260));
        } else if (code == KeyCode.DIGIT2 || code == KeyCode.NUMPAD2) {
            room.addEnemy(EnemyFactory.createEnemy("TRUOT_MON", 600 + Math.random() * 800, room.getGroundY() - 60));
        } else if (code == KeyCode.DIGIT3 || code == KeyCode.NUMPAD3) {
            room.addEnemy(EnemyFactory.createEnemy("BOSS_DAI_SO", 1320, room.getGroundY() - 112));
        } else if (code == KeyCode.DIGIT4 || code == KeyCode.NUMPAD4) {
            room.addEnemy(EnemyFactory.createEnemy("BOSS_GIAI_TICH_1", 1320, room.getGroundY() - 112));
        } else if (code == KeyCode.DIGIT5 || code == KeyCode.NUMPAD5) {
            room.addEnemy(EnemyFactory.createEnemy("BOSS_DSA", 1320, room.getGroundY() - 112));
        }
    }

    private void handleSettingsMenuInput(KeyCode code) {
        if (code == KeyCode.A || code == KeyCode.LEFT) {
            adjustDifficultyBar(-1);
        } else if (code == KeyCode.D || code == KeyCode.RIGHT) {
            adjustDifficultyBar(1);
        } else if (code == KeyCode.DIGIT1 || code == KeyCode.NUMPAD1) {
            applyDifficultyAndRefresh(GameSettings.Difficulty.EASY);
        } else if (code == KeyCode.DIGIT2 || code == KeyCode.NUMPAD2) {
            applyDifficultyAndRefresh(GameSettings.Difficulty.NORMAL);
        } else if (code == KeyCode.DIGIT3 || code == KeyCode.NUMPAD3) {
            applyDifficultyAndRefresh(GameSettings.Difficulty.HARD);
        } else if (code == KeyCode.DIGIT4 || code == KeyCode.NUMPAD4) {
            applyDifficultyAndRefresh(GameSettings.Difficulty.NIGHTMARE);
        } else if (code == KeyCode.ENTER || code == KeyCode.SPACE) {
            settingsOpen = false;
        }
    }

    private void handleSettingsMouseClick(double clickX, double clickY) {
        double boxW = 860;
        double boxH = 340;
        double boxX = (VIEWPORT_WIDTH - boxW) / 2.0;
        double boxY = (VIEWPORT_HEIGHT - boxH) / 2.0;
        double barX = boxX + 70;
        double barY = boxY + 148;
        double barW = boxW - 140;
        double barH = 54;

        if (clickX >= barX && clickX <= barX + barW && clickY >= barY - 20 && clickY <= barY + barH + 20) {
            GameSettings.Difficulty[] levels = GameSettings.Difficulty.getBarLevels();
            int idx = (int) Math.min(levels.length - 1, Math.max(0, Math.floor(((clickX - barX) / barW) * levels.length)));
            applyDifficultyAndRefresh(levels[idx]);
        }
    }

    private void adjustDifficultyBar(int step) {
        GameSettings.shiftDifficulty(step);
        refreshRoomsDifficultyAndBanner();
    }

    private void applyDifficultyAndRefresh(GameSettings.Difficulty difficulty) {
        GameSettings.setDifficulty(difficulty);
        refreshRoomsDifficultyAndBanner();
    }

    private void refreshRoomsDifficultyAndBanner() {
        if (worldGraph != null) {
            for (Room room : worldGraph.getNodes().values()) {
                room.refreshDifficultyForAllEnemies();
            }
        }
        String nightmareExtra = GameSettings.isNightmareMinionSpawnEnabled()
                ? " | [ÁC MỘNG: Boss tự động triệu hồi thêm quái nhỏ!]"
                : "";
        dialogueBanner = String.format("Đã chọn mức Độ khó [%s]: Hồi chiêu Boss x%.2f | ST Quái %.0f%% | Máu Quái %.0f%%%s",
                GameSettings.getCurrentDifficulty().getDisplayName(),
                GameSettings.getBossCooldownMultiplier(),
                GameSettings.getEnemyDamageMultiplier() * 100.0,
                GameSettings.getEnemyHealthMultiplier() * 100.0,
                nightmareExtra);
    }

    private void interactWithNearestNpc(Room room) {
        Npc nearest = null;
        double minDist = 220.0;
        for (Npc npc : room.getNpcs()) {
            double d = player.distanceTo(npc);
            if (d <= minDist) {
                minDist = d;
                nearest = npc;
            }
        }
        if (nearest != null) {
            boolean wasCompleted = nearest.isQuestCompleted();
            dialogueBanner = nearest.getName() + ": \"" + nearest.interact(room.isCleared()) + "\"";
            if (!wasCompleted && nearest.isQuestCompleted()) {
                player.addCredits(4);
            }
        } else {
            dialogueBanner = "Hãy di chuyển lại gần NPC (có dấu ! hoặc ?) rồi nhấn phím [E]!";
        }
    }

    public void resetCampaign() {
        player = new Player(180, Room.DEFAULT_GROUND_Y - 68);
        player.setGravityEnabled(true);
        player.setOnGround(true);
        try {
            worldGraph = WorldGraph.loadDefaultHustCampus(roomLoader);
            worldGraph.setCurrentRoom("parabol_gate_year1", player);
        } catch (IOException e) {
            worldGraph = new WorldGraph();
            Room fallback = new Room("d3_algebra_year1", "Giảng Đường D3 — Đại Số & Giải Tích 1", 1, VIEWPORT_WIDTH, VIEWPORT_HEIGHT);
            fallback.initDefaultPlatforms();
            fallback.addEnemy(EnemyFactory.createEnemy("DIEM_F", 700, 260));
            fallback.addEnemy(EnemyFactory.createEnemy("TRUOT_MON", 950, fallback.getGroundY() - 60));
            fallback.addEnemy(EnemyFactory.createEnemy("BOSS_DAI_SO", 1360, fallback.getGroundY() - 112));
            worldGraph.addRoom(fallback);
            worldGraph.setCurrentRoom(fallback.getId(), player);
        }
        lastFrameNanos = 0L;
        fadeAlpha = 0.0;
    }

    @Override
    public void handle(long now) {
        if (lastFrameNanos == 0L) {
            lastFrameNanos = now;
            return;
        }
        double deltaTime = (now - lastFrameNanos) / 1_000_000_000.0;
        lastFrameNanos = now;
        deltaTime = Math.min(deltaTime, 0.05);

        if (!settingsOpen) {
            updateGame(deltaTime);
        }
        renderGame();
    }

    private void updateGame(double deltaTime) {
        if (meleeCooldown > 0) {
            meleeCooldown = Math.max(0.0, meleeCooldown - deltaTime);
        }
        if (rangedCooldown > 0) {
            rangedCooldown = Math.max(0.0, rangedCooldown - deltaTime);
        }
        if (fadeAlpha > 0) {
            fadeAlpha = Math.max(0.0, fadeAlpha - deltaTime * 2.5);
        }

        Room currentRoom = worldGraph.getCurrentRoom();
        if (currentRoom == null) {
            return;
        }

        if (player != null && !player.isDead()) {
            if (!player.isStunned()) {
                double moveX = 0.0;
                if (activeKeys.contains(KeyCode.A) || activeKeys.contains(KeyCode.LEFT)) {
                    moveX -= 1.0;
                }
                if (activeKeys.contains(KeyCode.D) || activeKeys.contains(KeyCode.RIGHT)) {
                    moveX += 1.0;
                }
                player.setVx(moveX * player.getBaseSpeed());

                if (activeKeys.contains(KeyCode.W) || activeKeys.contains(KeyCode.UP)) {
                    player.jump();
                }

                // Tách riêng: Chuột trái (hoặc J) = Cận chiến + Choáng Boss | Chuột phải (hoặc K) = Tầm xa + Làm chậm Boss
                if (mouseLeftDown) {
                    performPlayerMeleeAttack(true);
                } else if (activeKeys.contains(KeyCode.J)) {
                    performPlayerMeleeAttack(false);
                }

                if (mouseRightDown) {
                    performPlayerRangedAttack(true);
                } else if (activeKeys.contains(KeyCode.K)) {
                    performPlayerRangedAttack(false);
                }
            } else {
                player.setVx(0);
            }
        }

        currentRoom.update(deltaTime);

        if (worldGraph.checkAndTransition(player)) {
            fadeAlpha = 0.55;
            player.healFull();
            Room newRoom = worldGraph.getCurrentRoom();
            dialogueBanner = "Đã qua Map mới: " + newRoom.getName() + " — Nhấn [E] gần NPC hoặc chiến đấu với Boss!";
        }
    }

    /**
     * Đòn đánh Cận Chiến (Chuột trái / Phím J) với sát thương cao ({@link #PLAYER_MELEE_DAMAGE})
     * và gây choáng Boss ({@link #PLAYER_MELEE_BOSS_STUN_DURATION}).
     */
    public boolean performPlayerMeleeAttack(boolean aimAtMouse) {
        Room room = worldGraph != null ? worldGraph.getCurrentRoom() : null;
        if (room == null || player == null || player.isDead() || player.isStunned() || meleeCooldown > 0) {
            return false;
        }
        meleeCooldown = PLAYER_MELEE_INTERVAL;

        if (aimAtMouse) {
            player.setFacingDirection(mouseX >= player.getCenterX() ? 1 : -1);
        }

        Rectangle2D meleeHitbox = player.triggerAttackAnimation();
        room.applyPlayerMeleeHitbox(meleeHitbox, PLAYER_MELEE_DAMAGE, PLAYER_MELEE_BOSS_STUN_DURATION);
        return true;
    }

    /**
     * Đòn bắn Tầm Xa (Chuột phải / Phím K) với sát thương thấp hơn ({@link #PLAYER_BULLET_DAMAGE})
     * nhưng làm chậm Boss ({@link #PLAYER_BULLET_SLOW_FACTOR}, {@link #PLAYER_BULLET_SLOW_DURATION}).
     */
    public Projectile performPlayerRangedAttack(boolean aimAtMouse) {
        Room room = worldGraph != null ? worldGraph.getCurrentRoom() : null;
        if (room == null || player == null || player.isDead() || player.isStunned() || rangedCooldown > 0) {
            return null;
        }
        rangedCooldown = PLAYER_RANGED_INTERVAL;

        double dirX;
        double dirY;
        if (aimAtMouse) {
            player.setFacingDirection(mouseX >= player.getCenterX() ? 1 : -1);
            double dx = mouseX - player.getCenterX();
            double dy = mouseY - player.getCenterY();
            double len = Math.hypot(dx, dy);
            if (len > 1e-4) {
                dirX = dx / len;
                dirY = dy / len;
            } else {
                dirX = player.getFacingDirection();
                dirY = 0.0;
            }
        } else {
            Enemy nearest = findNearestEnemy(room);
            if (nearest != null) {
                double dx = nearest.getCenterX() - player.getCenterX();
                double dy = nearest.getCenterY() - player.getCenterY();
                double len = Math.hypot(dx, dy);
                dirX = len > 1e-4 ? dx / len : player.getFacingDirection();
                dirY = len > 1e-4 ? dy / len : 0.0;
                player.setFacingDirection(dirX >= 0 ? 1 : -1);
            } else {
                dirX = player.getFacingDirection();
                dirY = 0.0;
            }
        }

        Projectile bullet = new Projectile(
                player.getCenterX() - 6,
                player.getCenterY() - 6,
                12, 12,
                dirX * PLAYER_BULLET_SPEED,
                dirY * PLAYER_BULLET_SPEED,
                PLAYER_BULLET_DAMAGE,
                false,
                2.6,
                Color.web("#50E3C2")
        ).withSlowEffect(PLAYER_BULLET_SLOW_FACTOR, PLAYER_BULLET_SLOW_DURATION);
        room.addProjectile(bullet);
        return bullet;
    }

    private Enemy findNearestEnemy(Room room) {
        List<Enemy> enemies = room.getEnemies();
        Enemy closest = null;
        double minDistance = Double.MAX_VALUE;
        for (Enemy e : enemies) {
            if (e.isActive() && !e.isDead()) {
                double dist = player.distanceTo(e);
                if (dist < minDistance) {
                    minDistance = dist;
                    closest = e;
                }
            }
        }
        return closest;
    }

    private void renderGame() {
        Room currentRoom = worldGraph.getCurrentRoom();
        if (currentRoom == null) {
            return;
        }

        gc.setFill(Color.web("#141622"));
        gc.fillRect(0, 0, VIEWPORT_WIDTH, VIEWPORT_HEIGHT);

        currentRoom.render(gc);
        renderHud(currentRoom);

        if (settingsOpen) {
            renderSettingsModal();
        }

        if (fadeAlpha > 0) {
            gc.setFill(Color.rgb(10, 10, 18, Math.min(1.0, fadeAlpha)));
            gc.fillRect(0, 0, VIEWPORT_WIDTH, VIEWPORT_HEIGHT);
        }
    }

    private void renderHud(Room room) {
        gc.setFill(Color.rgb(20, 20, 32, 0.88));
        gc.fillRoundRect(24, 20, 480, 106, 10, 10);

        gc.setFill(Color.web("#FF5252"));
        gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 15));
        String ccStatus = "";
        if (player.isStunned()) {
            ccStatus = " [BỊ CHOÁNG!]";
        } else if (player.isRooted()) {
            ccStatus = " [BỊ KHÓA CHÂN!]";
        } else if (player.isSlowed()) {
            ccStatus = " [BỊ LÀM CHẬM!]";
        }
        gc.fillText(String.format("SINH VIÊN HUST — NĂM %d (%d TC)%s",
                player.getStudentYear(), player.getCreditsEarned(), ccStatus), 38, 42);

        gc.setFill(Color.web("#90CAF9"));
        gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 13));
        gc.fillText("Map: " + room.getName(), 38, 62);

        gc.setFill(Color.web("#FFD740"));
        gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 12));
        gc.fillText(String.format("Độ khó: %s (Hồi chiêu Boss x%.2f | ST Quái %.0f%% | Máu Quái %.0f%%)",
                GameSettings.getCurrentDifficulty().getDisplayName(),
                GameSettings.getBossCooldownMultiplier(),
                GameSettings.getEnemyDamageMultiplier() * 100.0,
                GameSettings.getEnemyHealthMultiplier() * 100.0), 38, 82);

        double hpRatio = player.getMaxHealth() > 0 ? player.getHealth() / player.getMaxHealth() : 0;
        gc.setFill(Color.web("#262638"));
        gc.fillRoundRect(38, 92, 380, 16, 6, 6);
        gc.setFill(Color.web("#4E95FF"));
        gc.fillRoundRect(38, 92, Math.max(0, 380 * hpRatio), 16, 6, 6);
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(1.0);
        gc.strokeRoundRect(38, 92, 380, 16, 6, 6);

        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Monospaced", FontWeight.BOLD, 12));
        gc.fillText(String.format("%.0f / %.0f HP", player.getHealth(), player.getMaxHealth()), 185, 104);

        for (Npc npc : room.getNpcs()) {
            if (player.distanceTo(npc) <= 220.0) {
                gc.setFill(Color.rgb(16, 28, 36, 0.92));
                gc.fillRoundRect(npc.getX() - 60, npc.getY() - 56, 360, 26, 6, 6);
                gc.setFill(Color.web("#69F0AE"));
                gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 12));
                gc.fillText(npc.getCurrentPrompt(room.isCleared()), npc.getX() - 48, npc.getY() - 38);
            }
        }

        gc.setFill(Color.rgb(16, 18, 28, 0.92));
        gc.fillRoundRect(24, 940, VIEWPORT_WIDTH - 48, 110, 10, 10);

        gc.setFill(Color.web("#FFD740"));
        gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 15));
        gc.fillText("💬 " + dialogueBanner, 44, 972);

        gc.setFill(Color.web("#CFD8DC"));
        gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 14));
        gc.fillText("ĐIỀU KHIỂN: [A/D] Chạy | [W/SPACE] Nhảy | [S] Tụt bục | [Chuột trái/J] CẬN CHIẾN (56 ST + Choáng) | [Chuột phải/K] TẦM XA (16 ST + Chậm) | [P/TAB] ĐỘ KHÓ",
                44, 1002);

        gc.setFill(Color.web("#90A4AE"));
        gc.setFont(Font.font("SansSerif", FontWeight.NORMAL, 13));
        gc.fillText("TEST NHANH AI & BOSS: Phím [1] +Điểm F | [2] +Trượt Môn | [3] +Boss Đại Số | [4] +Boss Giải Tích 1 | [5] +Boss CTDL&GT | [R] Reset | [ESC] Thoát",
                44, 1030);

        if (player.isDead()) {
            renderCenterBanner("BẠN ĐÃ HỌC LẠI! Nhấn phím [R] để bắt đầu lại hoặc [P] để giảm độ khó.", Color.web("#FF5252"));
        } else if (room.isCleared()) {
            String nextRoomId = room.getNeighbor(org.example.hustler.world.EdgeDirection.RIGHT);
            if (nextRoomId != null) {
                renderCenterBanner("QUA MÔN! Hãy nhấn [E] báo cáo NPC rồi chạy chạm CỔNG MỞ bên PHẢI -> " + nextRoomId, Color.web("#50E3C2"));
            } else {
                renderCenterBanner("🎓 CHÚC MỪNG TÂN KỸ SƯ BÁCH KHOA! Bạn đã hoàn thành cả 4 năm học!", Color.web("#FFD740"));
            }
        }
    }

    /**
     * Hiển thị bảng Cài Đặt Độ Khó chỉ bao gồm 1 thanh gồm 4 mức độ: Dễ — Bình Thường — Khó — Ác Mộng.
     */
    private void renderSettingsModal() {
        gc.setFill(Color.rgb(8, 10, 18, 0.80));
        gc.fillRect(0, 0, VIEWPORT_WIDTH, VIEWPORT_HEIGHT);

        double boxW = 860;
        double boxH = 340;
        double boxX = (VIEWPORT_WIDTH - boxW) / 2.0;
        double boxY = (VIEWPORT_HEIGHT - boxH) / 2.0;

        gc.setFill(Color.web("#1C2033"));
        gc.fillRoundRect(boxX, boxY, boxW, boxH, 16, 16);
        gc.setStroke(Color.web("#50E3C2"));
        gc.setLineWidth(3.0);
        gc.strokeRoundRect(boxX, boxY, boxW, boxH, 16, 16);

        gc.setFill(Color.web("#50E3C2"));
        gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 24));
        gc.fillText("⚙ CÀI ĐẶT ĐỘ KHÓ (DIFFICULTY BAR)", boxX + 44, boxY + 52);

        gc.setFill(Color.web("#B0BEC5"));
        gc.setFont(Font.font("SansSerif", FontWeight.NORMAL, 15));
        gc.fillText("Dùng phím [A / D], [Trái / Phải], phím số [1 - 4] hoặc click chuột lên thanh để chọn mức độ khó. Nhấn [P / ENTER] để đóng.",
                boxX + 44, boxY + 86);

        // Vẽ 1 thanh gồm 4 mức độ: Dễ - Bình Thường - Khó - Ác Mộng
        GameSettings.Difficulty[] levels = GameSettings.Difficulty.getBarLevels();
        int activeIdx = GameSettings.getCurrentBarIndex();

        double barX = boxX + 70;
        double barY = boxY + 148;
        double barW = boxW - 140;
        double barH = 54;
        double segmentW = barW / levels.length;

        Color[] levelColors = {
                Color.web("#4CAF50"), // Dễ
                Color.web("#29B6F6"), // Bình Thường
                Color.web("#FF9800"), // Khó
                Color.web("#FF1744")  // Ác Mộng
        };

        // Khung nền thanh độ khó
        gc.setFill(Color.web("#121522"));
        gc.fillRoundRect(barX - 4, barY - 4, barW + 8, barH + 8, 12, 12);

        for (int i = 0; i < levels.length; i++) {
            double segX = barX + i * segmentW;
            boolean isSelected = (i == activeIdx);
            boolean isFilled = (i <= activeIdx);

            gc.setFill(isFilled
                    ? levelColors[i].deriveColor(0, 1.0, isSelected ? 1.05 : 0.72, isSelected ? 0.95 : 0.55)
                    : Color.web("#262B40"));
            gc.fillRoundRect(segX + 3, barY, segmentW - 6, barH, 8, 8);

            gc.setStroke(isSelected ? Color.WHITE : Color.web("#455A64"));
            gc.setLineWidth(isSelected ? 3.0 : 1.5);
            gc.strokeRoundRect(segX + 3, barY, segmentW - 6, barH, 8, 8);

            gc.setFill(isSelected ? Color.WHITE : Color.web("#CFD8DC"));
            gc.setFont(Font.font("SansSerif", FontWeight.BOLD, isSelected ? 18 : 16));
            String label = (i + 1) + ". " + levels[i].getDisplayName().toUpperCase();
            gc.fillText(label, segX + 26, barY + 33);
        }

        // Mô tả chi tiết của mức độ đang chọn trên thanh
        GameSettings.Difficulty current = levels[activeIdx];
        gc.setFill(levelColors[activeIdx]);
        gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 16));
        String detailText = String.format("Mức hiện tại: %s — Hồi chiêu Boss x%.2f | Sát thương Quái %.0f%% | Máu Quái %.0f%%",
                current.getDisplayName(),
                current.getDefaultBossCooldownMultiplier(),
                current.getDefaultEnemyDamageMultiplier() * 100.0,
                current.getDefaultEnemyHealthMultiplier() * 100.0);
        gc.fillText(detailText, boxX + 44, boxY + 252);

        gc.setFill(Color.web("#FFD54F"));
        gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 14));
        String modeNote = (current == GameSettings.Difficulty.NIGHTMARE)
                ? "🔥 CHẾ ĐỘ ÁC MỘNG: Boss ngoài việc gọi Boss phụ Giữa Kỳ còn định kỳ triệu hồi thêm đàn quái nhỏ (Điểm F, Trượt Môn, Deadline)!"
                : "💡 Mẹo: Chuyển sang mức 'Ác Mộng' ở cuối thanh nếu muốn Boss vừa gọi Boss phụ vừa sinh thêm đàn quái nhỏ như nhánh cũ.";
        gc.fillText(modeNote, boxX + 44, boxY + 292);
    }

    private void renderCenterBanner(String message, Color color) {
        gc.setFill(Color.rgb(15, 15, 25, 0.90));
        gc.fillRoundRect(360, 130, 1200, 50, 10, 10);
        gc.setStroke(color);
        gc.setLineWidth(2.0);
        gc.strokeRoundRect(360, 130, 1200, 50, 10, 10);

        gc.setFill(color);
        gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 17));
        gc.fillText(message, 390, 161);
    }
}
