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
 *   <li>Điều khiển nhân vật mượt mà trên mặt đất và nhảy lên các bục địa hình ({@code A/D} chạy, {@code W/SPACE} nhảy,
 *       {@code S} tụt xuống bục, {@code J / Chuột trái} đánh cận chiến + bắn đạn, {@code E} tương tác NPC).</li>
 *   <li>Bảng Cài Đặt Độ Khó trực tiếp trong game ({@code [P]} hoặc {@code [TAB]}): cho phép chọn mức Độ Khó
 *       (Dễ / Bình Thường / Khó) hoặc tinh chỉnh từng thông số: Tăng thời gian hồi chiêu của Boss,
 *       Giảm sát thương của Quái, Giảm máu của Quái.</li>
 * </ul>
 */
public class GameLoop extends AnimationTimer {

    public static final double VIEWPORT_WIDTH = 1920.0;
    public static final double VIEWPORT_HEIGHT = 1080.0;

    private static final double PLAYER_FIRE_INTERVAL = 0.20;
    private static final double PLAYER_BULLET_SPEED = 680.0;
    private static final double PLAYER_BULLET_DAMAGE = 28.0;
    private static final double PLAYER_MELEE_DAMAGE = 35.0;

    private final GraphicsContext gc;
    private final RoomLoader roomLoader = new RoomLoader();
    private final Set<KeyCode> activeKeys = new HashSet<>();

    private WorldGraph worldGraph;
    private Player player;

    private long lastFrameNanos = 0L;
    private double fireCooldown = 0.0;
    private boolean mouseLeftDown = false;
    private double mouseX = VIEWPORT_WIDTH / 2.0;
    private double mouseY = VIEWPORT_HEIGHT / 2.0;

    // Trạng thái Menu Cài Đặt Độ Khó (Settings Overlay)
    private boolean settingsOpen = false;
    private int selectedSettingRow = 0; // 0: Preset Độ khó, 1: Hồi chiêu Boss, 2: Sát thương Quái, 3: Máu Quái

    private String dialogueBanner = "Nhấn [P] mở Cài đặt Độ khó | [A/D] Chạy, [W/SPACE] Nhảy, [J/Chuột trái] Đánh, [E] Gặp NPC!";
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
            if (e.getButton() == MouseButton.PRIMARY && !settingsOpen) {
                mouseLeftDown = true;
                performPlayerAttack(true);
            }
        });

        scene.setOnMouseReleased(e -> {
            if (e.getButton() == MouseButton.PRIMARY) {
                mouseLeftDown = false;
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

        // Nếu đang mở bảng Cài đặt Độ khó, xử lý phím điều hướng và chỉnh thông số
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
        } else if (code == KeyCode.J || code == KeyCode.K) {
            performPlayerAttack(false);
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
        if (code == KeyCode.W || code == KeyCode.UP) {
            selectedSettingRow = (selectedSettingRow + 3) % 4;
        } else if (code == KeyCode.S || code == KeyCode.DOWN) {
            selectedSettingRow = (selectedSettingRow + 1) % 4;
        } else if (code == KeyCode.A || code == KeyCode.LEFT) {
            adjustSelectedSetting(-1);
        } else if (code == KeyCode.D || code == KeyCode.RIGHT) {
            adjustSelectedSetting(1);
        } else if (code == KeyCode.ENTER || code == KeyCode.SPACE) {
            settingsOpen = false;
        }
    }

    private void adjustSelectedSetting(int dir) {
        switch (selectedSettingRow) {
            case 0 -> {
                GameSettings.Difficulty[] presets = {
                        GameSettings.Difficulty.EASY,
                        GameSettings.Difficulty.NORMAL,
                        GameSettings.Difficulty.HARD
                };
                int idx = switch (GameSettings.getCurrentDifficulty()) {
                    case EASY -> 0;
                    case NORMAL, CUSTOM -> 1;
                    case HARD -> 2;
                };
                int nextIdx = (idx + dir + presets.length) % presets.length;
                GameSettings.setDifficulty(presets[nextIdx]);
            }
            case 1 -> {
                // Tăng/Giảm thời gian hồi chiêu của Boss (mỗi nấc 15%)
                double current = GameSettings.getBossCooldownMultiplier();
                GameSettings.setBossCooldownMultiplier(Math.round((current + dir * 0.15) * 100.0) / 100.0);
            }
            case 2 -> {
                // Tăng/Giảm sát thương của Quái & Boss (mỗi nấc 10%)
                double current = GameSettings.getEnemyDamageMultiplier();
                GameSettings.setEnemyDamageMultiplier(Math.round((current + dir * 0.10) * 100.0) / 100.0);
            }
            case 3 -> {
                // Tăng/Giảm máu tối đa của Quái & Boss (mỗi nấc 10%)
                double current = GameSettings.getEnemyHealthMultiplier();
                GameSettings.setEnemyHealthMultiplier(Math.round((current + dir * 0.10) * 100.0) / 100.0);
            }
        }
        // Áp dụng ngay lập tức cho tất cả Quái/Boss đang có mặt trong các phòng
        if (worldGraph != null) {
            for (Room room : worldGraph.getNodes().values()) {
                room.refreshDifficultyForAllEnemies();
            }
        }
        dialogueBanner = String.format("Đã cập nhật Độ khó [%s]: Hồi chiêu Boss x%.2f | Sát thương Quái %.0f%% | Máu Quái %.0f%%",
                GameSettings.getCurrentDifficulty().getDisplayName(),
                GameSettings.getBossCooldownMultiplier(),
                GameSettings.getEnemyDamageMultiplier() * 100.0,
                GameSettings.getEnemyHealthMultiplier() * 100.0);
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
        if (fireCooldown > 0) {
            fireCooldown = Math.max(0.0, fireCooldown - deltaTime);
        }
        if (fadeAlpha > 0) {
            fadeAlpha = Math.max(0.0, fadeAlpha - deltaTime * 2.5);
        }

        Room currentRoom = worldGraph.getCurrentRoom();
        if (currentRoom == null) {
            return;
        }

        if (player != null && !player.isDead()) {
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

            if (mouseLeftDown) {
                performPlayerAttack(true);
            } else if (activeKeys.contains(KeyCode.J) || activeKeys.contains(KeyCode.K)) {
                performPlayerAttack(false);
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

    private void performPlayerAttack(boolean aimAtMouse) {
        Room room = worldGraph.getCurrentRoom();
        if (room == null || player == null || player.isDead() || fireCooldown > 0) {
            return;
        }
        fireCooldown = PLAYER_FIRE_INTERVAL;

        if (aimAtMouse) {
            player.setFacingDirection(mouseX >= player.getCenterX() ? 1 : -1);
        }

        Rectangle2D meleeHitbox = player.triggerAttackAnimation();
        room.applyPlayerMeleeHitbox(meleeHitbox, PLAYER_MELEE_DAMAGE);

        double dirX;
        double dirY;
        if (aimAtMouse) {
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
        );
        room.addProjectile(bullet);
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
        gc.fillRoundRect(24, 20, 460, 106, 10, 10);

        gc.setFill(Color.web("#FF5252"));
        gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 15));
        String ccStatus = "";
        if (player.isRooted()) {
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
        gc.fillText("ĐIỀU KHIỂN: [A/D] Chạy | [W/SPACE] Nhảy bục | [S] Tụt bục | [J/Chuột trái] Chém & Bắn | [E] Gặp NPC | [P / TAB] CÀI ĐẶT ĐỘ KHÓ",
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

    private void renderSettingsModal() {
        gc.setFill(Color.rgb(8, 10, 18, 0.78));
        gc.fillRect(0, 0, VIEWPORT_WIDTH, VIEWPORT_HEIGHT);

        double boxW = 820;
        double boxH = 420;
        double boxX = (VIEWPORT_WIDTH - boxW) / 2.0;
        double boxY = (VIEWPORT_HEIGHT - boxH) / 2.0;

        gc.setFill(Color.web("#1C2033"));
        gc.fillRoundRect(boxX, boxY, boxW, boxH, 16, 16);
        gc.setStroke(Color.web("#50E3C2"));
        gc.setLineWidth(3.0);
        gc.strokeRoundRect(boxX, boxY, boxW, boxH, 16, 16);

        gc.setFill(Color.web("#50E3C2"));
        gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 24));
        gc.fillText("⚙ CÀI ĐẶT ĐỘ KHÓ GAME (GAME DIFFICULTY SETTINGS)", boxX + 40, boxY + 52);

        gc.setFill(Color.web("#B0BEC5"));
        gc.setFont(Font.font("SansSerif", FontWeight.NORMAL, 15));
        gc.fillText("Dùng phím [W / S] hoặc [Lên / Xuống] để chọn mục, [A / D] hoặc [Trái / Phải] để điều chỉnh, [P / ENTER] để đóng.",
                boxX + 40, boxY + 86);

        String[] labels = {
                "1. Chế độ Độ khó tổng (Preset):",
                "2. Thời gian hồi chiêu của Boss:",
                "3. Sát thương của Quái & Boss:",
                "4. Lượng máu tối đa của Quái & Boss:"
        };

        String[] values = {
                "<  " + GameSettings.getCurrentDifficulty().getDisplayName() + "  >",
                String.format("<  x%.2f lần (%.0f%% thời gian chờ giữa các chiêu)  >",
                        GameSettings.getBossCooldownMultiplier(), GameSettings.getBossCooldownMultiplier() * 100.0),
                String.format("<  %.0f%% sát thương gốc  >", GameSettings.getEnemyDamageMultiplier() * 100.0),
                String.format("<  %.0f%% máu gốc  >", GameSettings.getEnemyHealthMultiplier() * 100.0)
        };

        for (int i = 0; i < labels.length; i++) {
            double rowY = boxY + 135 + i * 56;
            boolean selected = (i == selectedSettingRow);

            if (selected) {
                gc.setFill(Color.rgb(80, 227, 194, 0.18));
                gc.fillRoundRect(boxX + 32, rowY - 28, boxW - 64, 42, 8, 8);
                gc.setStroke(Color.web("#50E3C2"));
                gc.setLineWidth(1.5);
                gc.strokeRoundRect(boxX + 32, rowY - 28, boxW - 64, 42, 8, 8);
            }

            gc.setFill(selected ? Color.web("#FFD740") : Color.web("#E0E0EC"));
            gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 17));
            gc.fillText(labels[i], boxX + 48, rowY);

            gc.setFill(selected ? Color.web("#69F0AE") : Color.web("#90CAF9"));
            gc.setFont(Font.font("Monospaced", FontWeight.BOLD, 17));
            gc.fillText(values[i], boxX + 390, rowY);
        }

        gc.setFill(Color.web("#FFD54F"));
        gc.setFont(Font.font("SansSerif", FontWeight.BOLD, 14));
        gc.fillText("💡 Mẹo: Chọn chế độ 'Dễ' sẽ tự động tăng 75% thời gian hồi chiêu Boss, giảm 45% sát thương và giảm 40% máu của Quái!",
                boxX + 40, boxY + boxH - 28);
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
