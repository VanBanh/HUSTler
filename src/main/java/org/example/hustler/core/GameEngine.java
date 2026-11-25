package org.example.hustler.core;

import javafx.animation.AnimationTimer;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import org.example.hustler.combat.AttackHitbox;
import org.example.hustler.combat.CombatManager;
import org.example.hustler.combat.Combatable;
import org.example.hustler.combat.DamagePopup;
import org.example.hustler.entity.Entity;
import org.example.hustler.entity.GiangVienHuongDan;
import org.example.hustler.entity.Interactable;
import org.example.hustler.entity.Player;
import org.example.hustler.entity.TrainingDummy;
import org.example.hustler.item.BanhMiD3;
import org.example.hustler.item.ButChi2B;
import org.example.hustler.item.EquipmentItem;
import org.example.hustler.item.Item;
import org.example.hustler.item.ItemDropManager;
import org.example.hustler.item.LonBoHuc;
import org.example.hustler.item.TheSinhVien;
import org.example.hustler.ui.GameHUD;
import org.example.hustler.world.Direction;
import org.example.hustler.world.Room;
import org.example.hustler.world.WorldGraph;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Động cơ điều phối trò chơi (Game Engine Controller) kết nối Đồ thị thế giới (WorldGraph).
 * <p>
 * Đảm nhiệm:
 * 1. Quản lý vòng lặp thời gian thực (AnimationTimer Game Loop) theo chuẩn Delta-Time.
 * 2. Điều phối chuyển cảnh giữa các phòng trên Đồ thị Bản đồ (Screen-to-Screen Graph Transition).
 * 3. Phân giải va chạm chiến đấu đa hình giữa Player và các thực thể Combatable trong phòng.
 * 4. Quản lý tương tác NPC và nhặt vật phẩm theo từng phòng độc lập.
 */
public class GameEngine {

    public static final double FLOOR_Y = 560.0;

    private final GameWindow window;
    private final InputManager inputManager;
    private final GameHUD gameHUD;
    private final WorldGraph worldGraph;

    private Player player;
    private GiangVienHuongDan teacher;
    private TrainingDummy dummy;

    private final List<DamagePopup> damagePopups = new ArrayList<>();
    private AnimationTimer gameLoop;
    private long lastNanoTime;
    private String notificationMessage = "";
    private double notificationTimer = 0.0;

    public GameEngine(GameWindow window) {
        this.window = window;
        this.inputManager = new InputManager();
        this.gameHUD = new GameHUD();
        this.worldGraph = new WorldGraph();
        init();
    }

    /**
     * Khởi tạo thế giới trò chơi dạng Đồ thị gồm các phòng tại Đại Học Bách Khoa Hà Nội.
     */
    private void init() {
        // 1. Khởi tạo nhân vật chính
        this.player = new Player(120, FLOOR_Y - 64);
        this.teacher = new GiangVienHuongDan(440, FLOOR_Y - 70);
        this.dummy = new TrainingDummy(960, FLOOR_Y - 68);

        // 2. Khởi tạo Đồ thị 3 phòng mẫu tại HUST
        buildWorldGraph();

        // 3. Gắn InputManager vào Scene của GameWindow
        inputManager.attach(window.getScene(), this);
    }

    /**
     * Xây dựng Đồ thị bản đồ kết nối các phòng của HUST.
     */
    private void buildWorldGraph() {
        // --- Phòng 1: Quảng Trường C1 — Cổng Parabol ---
        Room room1 = new Room("san_c1", "Quảng Trường C1 — Cổng Parabol",
                "Nơi sinh viên nhập trường và gặp Thầy Hướng Dẫn KLTN", FLOOR_Y);
        room1.setBackgroundColor(Color.web("#101018"));
        room1.setFloorColor(Color.web("#222230"));
        room1.setFloorBorderColor(Color.web("#4E95FF"));
        room1.addEntity(teacher);
        room1.getDropManager().spawnDrop(new BanhMiD3(260, FLOOR_Y - 32), 260, FLOOR_Y - 32);
        room1.getDropManager().spawnDrop(new LonBoHuc(340, FLOOR_Y - 32), 340, FLOOR_Y - 32);
        worldGraph.addRoom(room1);

        // --- Phòng 2: Giảng Đường D3 — Khu Thí Nghiệm ---
        Room room2 = new Room("giang_duong_d3", "Giảng Đường D3 — Khu Thí Nghiệm",
                "Phòng học thực hành với Bù nhìn luyện thi Bách Khoa", FLOOR_Y);
        room2.setBackgroundColor(Color.web("#0D131A"));
        room2.setFloorColor(Color.web("#1A2433"));
        room2.setFloorBorderColor(Color.web("#38BDF8"));
        room2.addEntity(dummy);
        room2.getDropManager().spawnDrop(new TheSinhVien(420, FLOOR_Y - 32), 420, FLOOR_Y - 32);
        room2.getDropManager().spawnDrop(new ButChi2B(540, FLOOR_Y - 32), 540, FLOOR_Y - 32);
        worldGraph.addRoom(room2);

        // --- Phòng 3: Viện CNTT C7 — Đấu Trường Môn Học ---
        Room room3 = new Room("vien_cntt_c7", "Viện CNTT C7 — Đấu Trường Môn Học",
                "Nơi diễn ra các bài thi đồ án và Boss môn học", FLOOR_Y);
        room3.setBackgroundColor(Color.web("#170F1A"));
        room3.setFloorColor(Color.web("#28172B"));
        room3.setFloorBorderColor(Color.web("#F43F5E"));
        room3.getDropManager().spawnDrop(new LonBoHuc(640, FLOOR_Y - 32), 640, FLOOR_Y - 32);
        worldGraph.addRoom(room3);

        // --- Kết nối các phòng trên Đồ thị (Edges) ---
        // Phòng 1 <-> Phòng 2 (Qua mép Phải / Trái)
        worldGraph.connectRooms("san_c1", Direction.RIGHT, "giang_duong_d3", true);

        // Phòng 2 <-> Phòng 3 (Qua mép Phải / Trái)
        worldGraph.connectRooms("giang_duong_d3", Direction.RIGHT, "vien_cntt_c7", true);
    }

    /**
     * Bắt đầu vòng lặp game loop.
     */
    public void start() {
        lastNanoTime = System.nanoTime();
        gameLoop = new AnimationTimer() {
            @Override
            public void handle(long currentNanoTime) {
                double deltaTime = (currentNanoTime - lastNanoTime) / 1_000_000_000.0;
                if (deltaTime > 0.05) deltaTime = 0.05; // Giới hạn deltaTime tránh giật lag khi chuyển tab
                lastNanoTime = currentNanoTime;

                update(deltaTime);
                render(window.getGraphicsContext());
            }
        };
        gameLoop.start();
    }

    /**
     * Dừng vòng lặp game loop.
     */
    public void stop() {
        if (gameLoop != null) {
            gameLoop.stop();
        }
    }

    /**
     * Cập nhật toàn bộ logic thế giới theo từng khung hình (Delta-Time).
     */
    public void update(double deltaTime) {
        Room currentRoom = worldGraph.getCurrentRoom();
        if (currentRoom == null) return;

        // Cập nhật bộ đếm chọn phím kho đồ (number + J) và bộ đệm tổ hợp phím U/I
        inputManager.update(deltaTime, this);

        // 1. Cập nhật di chuyển ngang của Player theo Input
        double moveDir = inputManager.getHorizontalAxis();
        player.moveHorizontal(moveDir);

        // Tìm mục tiêu sống gần nhất trong phòng để hỗ trợ Auto-Aim cho chiêu ném [K]
        Combatable nearestTarget = null;
        double minDistanceSq = 900.0 * 900.0;
        double playerCenterX = player.getX() + player.getWidth() / 2.0;
        double playerCenterY = player.getY() + player.getHeight() / 2.0;
        for (Entity entity : currentRoom.getEntities()) {
            if (entity instanceof Combatable target && target.isAlive() && target != player) {
                double ecX = entity.getX() + entity.getWidth() / 2.0;
                double ecY = entity.getY() + entity.getHeight() / 2.0;
                double distSq = (ecX - playerCenterX) * (ecX - playerCenterX) + (ecY - playerCenterY) * (ecY - playerCenterY);
                if (distSq < minDistanceSq) {
                    minDistanceSq = distSq;
                    nearestTarget = target;
                }
            }
        }
        player.setNearestTarget(nearestTarget);

        // 2. Cập nhật Player & Xử lý va chạm sàn đấu theo phòng hiện tại
        player.update(deltaTime);
        double floorY = currentRoom.getFloorY();
        if (player.getY() + player.getHeight() >= floorY) {
            player.setOnGround(true, floorY);
        } else {
            if (player.isOnGround()) {
                player.setOnGround(false, floorY);
            }
        }

        // 3. Cập nhật Đồ thị phòng & Kiểm tra chuyển cảnh ranh giới (Screen-to-Screen)
        worldGraph.update(deltaTime, player, this);

        // 4. Phân giải va chạm chiến đấu (Combat Resolution) & Hiệu ứng hút của Tích phân mặt [I+S]
        for (AttackHitbox attack : player.getActiveAttacks()) {
            if (attack != null && attack.isActive()) {
                // Hiệu ứng hút nhẹ của Tích phân mặt [I+S]: Kéo đối thủ về tâm trong bán kính 180px và làm chậm
                if (attack.getType().isSurfaceIntegral()) {
                    double vortexCenterX = attack.getBounds().x() + attack.getBounds().width() / 2.0;
                    double vortexCenterY = attack.getBounds().y() + attack.getBounds().height() / 2.0;
                    for (Entity entity : currentRoom.getEntities()) {
                        if (entity instanceof Combatable target && target.isAlive() && target != player) {
                            double targetCenterX = entity.getX() + entity.getWidth() / 2.0;
                            double targetCenterY = entity.getY() + entity.getHeight() / 2.0;
                            double dx = vortexCenterX - targetCenterX;
                            double dy = vortexCenterY - targetCenterY;
                            double dist = Math.hypot(dx, dy);
                            if (dist > 5.0 && dist < 180.0) {
                                double pullSpeed = 95.0 * deltaTime;
                                entity.setX(entity.getX() + (dx / dist) * pullSpeed);
                                target.applySlow(0.4, 0.4); // Hạn chế di chuyển
                            }
                        }
                    }
                }

                // AIR_DART_45: biến mất khi chạm đất (tọa độ Y vượt qua sàn)
                if (attack.getType().isAirDart45()) {
                    double dartBottom = attack.getBounds().y() + attack.getBounds().height();
                    if (dartBottom >= floorY) {
                        attack.deactivate();
                        continue;
                    }
                }

                for (Entity entity : currentRoom.getEntities()) {
                    if (entity instanceof Combatable target && target.isAlive() && target != player) {
                        if (attack.canHitTarget(target)) {
                            double damageDealt = CombatManager.resolveAttack(attack, target);
                            if (damageDealt > 0) {
                                double energyGain = attack.getEnergyGenerated() + (damageDealt * 0.15);
                                player.addEnergy(energyGain);

                                Color damageColor = attack.getType().isSuperUltimateI() ? Color.web("#F1C40F") :
                                        (attack.getType().isSpecialSkillU() ? Color.web("#00E5FF") :
                                        (attack.getType().isRanged() ? Color.web("#A29BFE") : Color.web("#FF7675")));
                                showDamagePopup(entity.getX() + 10, entity.getY() - 12,
                                        String.format("-%.0f", damageDealt), damageColor);

                                // AIR_DART_45: biến mất ngay khi trúng địch (không đẩy lùi)
                                if (attack.getType().isAirDart45()) {
                                    attack.deactivate();
                                    break; // Chỉ trúng 1 mục tiêu rồi biến mất
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Cập nhật nhặt đồ rơi trong phòng hiện tại
        boolean pressingPickup = inputManager.isKeyDown(KeyCode.E);
        currentRoom.getDropManager().update(deltaTime, player, pressingPickup);

        // 6. Cập nhật chữ số sát thương bay
        Iterator<DamagePopup> iterator = damagePopups.iterator();
        while (iterator.hasNext()) {
            DamagePopup popup = iterator.next();
            popup.update(deltaTime);
            if (!popup.isAlive()) {
                iterator.remove();
            }
        }

        // 7. Cập nhật bộ đếm thông báo
        if (notificationTimer > 0) {
            notificationTimer -= deltaTime;
        }
    }

    /**
     * Vẽ toàn bộ thế giới và giao diện lên Canvas của cửa sổ.
     */
    public void render(GraphicsContext gc) {
        // 1. Vẽ phòng hiện tại trên Đồ thị (sàn, bối cảnh, thực thể, vật phẩm, cổng ranh giới)
        worldGraph.render(gc, player);

        // 2. Vẽ Player
        player.render(gc);

        // 3. Vẽ chữ số sát thương
        for (DamagePopup popup : damagePopups) {
            popup.render(gc);
        }

        // 4. Vẽ Giao diện người dùng (HUD)
        GiangVienHuongDan activeTeacher = getActiveTeacherInRoom();
        gameHUD.render(gc, player, activeTeacher, notificationMessage, notificationTimer);
    }

    /**
     * Xử lý tương tác phím [E]: nói chuyện với NPC gần nhất hoặc nhặt đồ dưới chân.
     */
    public void handleInteractionAndPickup() {
        Room currentRoom = worldGraph.getCurrentRoom();
        if (currentRoom == null || player == null || !player.isAlive()) {
            return;
        }

        // 1. Tương tác với bất kỳ NPC / đối tượng tương tác nào trong phòng
        for (Entity entity : currentRoom.getEntities()) {
            if (entity instanceof Interactable interactable && interactable.isPlayerInRange(player)) {
                interactable.onInteract(player);
            }
        }

        // 2. Nhặt đồ rơi trong phòng hiện tại
        currentRoom.getDropManager().update(0.016, player, true);
    }

    /**
     * Xử lý phím ESC: đóng hội thoại nếu đang nói chuyện, hoặc đóng cửa sổ.
     */
    public void handleEscapeKey() {
        Room currentRoom = worldGraph.getCurrentRoom();
        if (currentRoom != null) {
            for (Entity entity : currentRoom.getEntities()) {
                if (entity instanceof GiangVienHuongDan t && t.isTalking()) {
                    t.stopTalking();
                    return;
                }
            }
        }
        window.getStage().close();
    }

    /**
     * Tìm Thầy Hướng Dẫn nếu đang có mặt trong phòng hiện tại.
     */
    private GiangVienHuongDan getActiveTeacherInRoom() {
        Room currentRoom = worldGraph.getCurrentRoom();
        if (currentRoom != null) {
            for (Entity entity : currentRoom.getEntities()) {
                if (entity instanceof GiangVienHuongDan t) {
                    return t;
                }
            }
        }
        return null;
    }

    /**
     * Sử dụng hoặc trang bị vật phẩm trong túi đồ.
     */
    public void useInventoryItem(int index) {
        if (player == null) return;
        Item item = player.getInventory().getItem(index);
        if (item == null) {
            return;
        }

        String name = item.getName();
        boolean success = player.getInventory().useItem(index, player);

        if (success) {
            if (item instanceof EquipmentItem eq) {
                String status = eq.isEquipped() ? "ĐÃ TRANG BỊ" : "ĐÃ THÁO";
                showNotification(status + ": " + name, 1.2);
            } else {
                showNotification("ĐÃ SỬ DỤNG: " + name, 1.2);
            }
        }
    }

    public void showDamagePopup(double x, double y, String text, Color color) {
        damagePopups.add(new DamagePopup(x, y, text, color));
    }

    public void showNotification(String message, double duration) {
        this.notificationMessage = message;
        this.notificationTimer = duration;
    }

    // --- Getters ---

    public GameWindow getWindow() {
        return window;
    }

    public Player getPlayer() {
        return player;
    }

    public WorldGraph getWorldGraph() {
        return worldGraph;
    }

    public GiangVienHuongDan getTeacher() {
        return teacher;
    }

    public TrainingDummy getDummy() {
        return dummy;
    }

    public ItemDropManager getDropManager() {
        Room r = worldGraph.getCurrentRoom();
        return r != null ? r.getDropManager() : null;
    }

    public InputManager getInputManager() {
        return inputManager;
    }

    public GameHUD getGameHUD() {
        return gameHUD;
    }
}
