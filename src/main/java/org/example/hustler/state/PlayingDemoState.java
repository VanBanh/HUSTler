package org.example.hustler.state;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.ArcType;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import org.example.hustler.ui.DialogueBox;
import org.example.hustler.ui.DialogueNode;
import org.example.hustler.ui.DialogueOption;
import org.example.hustler.ui.HustCharacterRenderer;
import org.example.hustler.ui.HustWorldRenderer;
import org.example.hustler.ui.StoryBanner;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PlayingDemoState implements GameState {
    private final GameStateManager gsm;
    private final DialogueBox dialogueBox = new DialogueBox();
    private final StoryBanner storyBanner = new StoryBanner();
    private final ObjectMapper mapper = new ObjectMapper();
    private final Set<KeyCode> pressedKeys = new HashSet<>();

    private JsonNode currentRoom;
    private double playerX = 130;
    private double playerY = 544;
    private double velocityX = 0;
    private double velocityY = 0;
    private boolean onGround = true;
    private int facingDir = 1;

    private double coyoteTimer = 0;
    private double jumpBufferTimer = 0;
    private double invulnTimer = 0;
    private double animTime = 0;

    private int playerHp = 80;

    // Tiến trình 5 map: 1 Map Giới Thiệu + 4 Map Đánh
    private boolean introCantinCompleted = false;
    private boolean ch1ParabolCleared = false;
    private boolean ch2TqbCleared = false;
    private boolean ch3StadiumCleared = false;
    private boolean ch4FinaleCompleted = false;

    private boolean ch1IntroShown = false;
    private boolean ch2IntroShown = false;
    private boolean ch3IntroShown = false;
    private boolean ch4IntroShown = false;

    private String questStatus = "Màn Giới Thiệu: Trò chuyện với Cô Bán Cơm tại Căn tin D3";
    private String statusMessage = "A/D: Di chuyển | SPACE: Nhảy | E: Trò chuyện / Vào cổng | ESC: Tạm dừng";

    private static final double PLAYER_W = 46;
    private static final double PLAYER_H = 76;
    private static final double MAX_RUN_SPEED = 365.0;
    private static final double GRAVITY = 1480.0;
    private static final double JUMP_FORCE = -625.0;

    public PlayingDemoState(GameStateManager gsm) {
        this.gsm = gsm;
        setupProgressiveDialogues();
        loadStartRoomFromWorldGraph();

        storyBanner.showChapter(
                "MÀN GIỚI THIỆU  •  CĂN TIN D3 (KHU AN TOÀN)",
                "ĐÊM TRƯỚC GIỜ THI CUỐI KỲ",
                "Gần nửa đêm trước ngày thi cuối kỳ, Minh vẫn còn ngồi ôn bài ở Căn tin D3 thì cả khu giảng đường bỗng rung lên bần bật. Ngoài sân, một màn sương đỏ tràn xuống khóa chặt toàn bộ cổng trường Bách Khoa. Trong quầy bếp sáng đèn, Cô Bán Cơm đang vẫy tay gọi cậu lại..."
        );
    }

    private void loadStartRoomFromWorldGraph() {
        try (InputStream is = getClass().getResourceAsStream("/data/world_graph.json")) {
            if (is != null) {
                JsonNode graph = mapper.readTree(is);
                String startRoomId = graph.path("startRoom").asText("cantin_d3");
                loadRoom(startRoomId, -1, -1);
                return;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        loadRoom("cantin_d3", -1, -1);
    }

    private void loadRoom(String roomId, double spawnX, double spawnY) {
        try (InputStream is = getClass().getResourceAsStream("/data/rooms/" + roomId + ".json")) {
            if (is == null) {
                statusMessage = "Không tìm thấy file phòng: " + roomId + ".json";
                return;
            }
            currentRoom = mapper.readTree(is);
            if (spawnX >= 0 && spawnY >= 0) {
                playerX = spawnX;
                playerY = spawnY;
            } else {
                playerX = currentRoom.path("spawnPoint").path("x").asDouble(130);
                playerY = currentRoom.path("spawnPoint").path("y").asDouble(544);
            }
            velocityX = 0;
            velocityY = 0;
            statusMessage = "Địa điểm: " + currentRoom.path("name").asText(getRoomDisplayName(roomId));

            if ("cong_parabol".equals(roomId) && !ch1IntroShown) {
                ch1IntroShown = true;
                storyBanner.showChapter(
                        "MÀN 1 / 4  •  CỔNG PARABOL",
                        "CÁNH CỔNG BỊ PHONG ẤN",
                        "Rời Căn tin D3, Minh chạy thẳng ra Cổng Parabol với hy vọng tìm đường về ký túc xá nhưng cánh cổng biểu tượng đã bị lớp sương đỏ khóa cứng. Ngoài sân, những bóng ma mang dấu chữ F đỏ lòm lượn lờ khắp lối đi, còn một cậu bạn sinh viên tình nguyện đang đứng gần bốt bảo vệ."
                );
            } else if ("thu_vien_tqb".equals(roomId) && !ch2IntroShown) {
                ch2IntroShown = true;
                storyBanner.showChapter(
                        "MÀN 2 / 4  •  THƯ VIỆN TẠ QUANG BỬU",
                        "SẢNH ĐỒNG HỒ GIỮA ĐÊM KHUYA",
                        "Băng qua quảng trường vắng lặng, Minh đặt chân tới bậc thềm Thư viện Tạ Quang Bửu. Cả tòa nhà chìm trong ánh đèn mờ, từng chồng bài thi 0 điểm lơ lửng chặn ngang lối lên sảnh đồng hồ nơi cô Thủ thư đang đứng chờ."
                );
            } else if ("stadium_hust".equals(roomId) && !ch3IntroShown) {
                ch3IntroShown = true;
                storyBanner.showChapter(
                        "MÀN 3 / 4  •  SÂN VẬN ĐỘNG BÁCH KHOA",
                        "ĐƯỜNG CHẠY GIỮA MÀN SƯƠNG",
                        "Bước ra đường chạy Sân vận động Bách Khoa, mặt đất vẫn còn dư chấn rung nhẹ dội lại từ phía giảng đường trung tâm. Đám bóng ma Điểm F và bài thi Trượt Môn đang tuần tra dày đặc quanh đường piste, chắn ngay lối thông sang Tòa nhà B1."
                );
            } else if ("toa_nha_b1".equals(roomId) && !ch4IntroShown) {
                ch4IntroShown = true;
                storyBanner.showChapter(
                        "MÀN 4 / 4 (CHẶNG CUỐI)  •  TÒA NHÀ B1",
                        "TÂM CHẤN GIẢNG ĐƯỜNG TRUNG TÂM",
                        "Minh đã đứng trước sân gạch rộng của Tòa nhà B1 — giảng đường lớn nhất Đại học Bách Khoa Hà Nội và cũng là nơi phát ra đợt rung chấn lúc nửa đêm. Ngay trước sảnh chính, thực thể khổng lồ mang hình hài môn Cấu Trúc Dữ Liệu & Giải Thuật đang án ngữ lối vào."
                );
            }
        } catch (Exception e) {
            statusMessage = "Lỗi đọc JSON: " + e.getMessage();
        }
    }

    private String getRoomDisplayName(String roomId) {
        return switch (roomId) {
            case "cantin_d3" -> "Căn tin D3 (Giới thiệu)";
            case "cong_parabol" -> "Cổng Parabol (Màn 1/4)";
            case "thu_vien_tqb" -> "Thư viện Tạ Quang Bửu (Màn 2/4)";
            case "stadium_hust" -> "Sân vận động Bách Khoa (Màn 3/4)";
            case "toa_nha_b1" -> "Tòa nhà B1 (Màn 4/4)";
            default -> roomId.replace('_', ' ');
        };
    }

    private void setupProgressiveDialogues() {
        try (InputStream is = getClass().getResourceAsStream("/data/dialogues.json")) {
            if (is == null) {
                statusMessage = "Không tìm thấy file dialogues.json";
                return;
            }
            JsonNode root = mapper.readTree(is);
            for (JsonNode node : root.path("nodes")) {
                String id = node.path("id").asText();
                String speaker = node.path("speaker").asText();
                String text = node.path("text").asText();
                List<DialogueOption> options = new ArrayList<>();
                for (JsonNode opt : node.path("options")) {
                    options.add(new DialogueOption(
                            opt.path("label").asText(),
                            opt.path("nextNodeId").isNull() ? null : opt.path("nextNodeId").asText(),
                            opt.path("action").asText("NONE")
                    ));
                }
                dialogueBox.registerNode(new DialogueNode(id, speaker, text, options));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void enter() {
        pressedKeys.clear();
    }

    @Override
    public void handleKeyPressed(KeyEvent e) {
        KeyCode code = e.getCode();

        if (storyBanner.isActive() && (code == KeyCode.ENTER || code == KeyCode.SPACE)) {
            storyBanner.handleAdvanceInput(code);
            return;
        }

        if (dialogueBox.isActive()) {
            pressedKeys.clear();
            dialogueBox.handleKeyPressed(code);
            return;
        }

        pressedKeys.add(code);

        if (code == KeyCode.ESCAPE) {
            pressedKeys.clear();
            gsm.setState(new PauseMenuState(gsm, this));
        } else if (code == KeyCode.SPACE || code == KeyCode.W || code == KeyCode.UP) {
            jumpBufferTimer = 0.12;
        } else if (code == KeyCode.E) {
            handleInteract();
        }
    }

    @Override
    public void handleKeyReleased(KeyEvent e) {
        KeyCode code = e.getCode();
        pressedKeys.remove(code);

        if ((code == KeyCode.SPACE || code == KeyCode.W || code == KeyCode.UP) && velocityY < -220) {
            velocityY *= 0.55;
        }
    }

    @Override
    public void handleMouseMoved(MouseEvent e) {
        if (dialogueBox.isActive()) {
            dialogueBox.handleMouseMoved(e.getX(), e.getY());
        }
    }

    @Override
    public void handleMouseClicked(MouseEvent e) {
        if (storyBanner.isActive()) {
            storyBanner.handleMouseClick();
            return;
        }
        if (dialogueBox.isActive()) {
            dialogueBox.handleMouseClicked(e.getX(), e.getY());
        }
    }

    private void handleInteract() {
        if (currentRoom == null) return;

        for (JsonNode npc : currentRoom.path("npcs")) {
            double npcX = npc.path("x").asDouble();
            double npcY = npc.path("y").asDouble();
            if (Math.abs(playerX - npcX) < 115 && Math.abs(playerY - npcY) < 115) {
                pressedKeys.clear();
                String dialogueId = npc.path("dialogueId").asText("dialogue_co_ban_com");
                dialogueBox.startDialogue(dialogueId, action -> {
                    switch (action) {
                        case "UNLOCK_INTRO" -> {
                            introCantinCompleted = true;
                            playerHp = 100;
                            questStatus = "Màn 1/4: Đi ra Cổng Parabol xem tình hình";
                            statusMessage = "Ăn bát cơm nóng hồi đầy 100 HP! Lối ra Cổng Parabol đã mở.";
                        }
                        case "HEAL_ONLY" -> {
                            playerHp = 100;
                            statusMessage = "Ăn bát cơm sườn nóng hồi đầy 100/100 HP!";
                        }
                        case "UNLOCK_CH1" -> {
                            ch1ParabolCleared = true;
                            questStatus = "Màn 2/4: Tiến sang Thư viện Tạ Quang Bửu";
                            statusMessage = "Đã nhận đồ phòng thân! Lối sang Thư viện Tạ Quang Bửu đã mở.";
                        }
                        case "UNLOCK_CH2" -> {
                            ch2TqbCleared = true;
                            playerHp = Math.min(100, playerHp + 20);
                            questStatus = "Màn 3/4: Băng qua Sân vận động Bách Khoa";
                            statusMessage = "Đã nhận thẻ nội bộ (+20 HP)! Lối ra Sân vận động đã mở.";
                        }
                        case "UNLOCK_CH3" -> {
                            ch3StadiumCleared = true;
                            playerHp = Math.min(100, playerHp + 20);
                            questStatus = "Màn 4/4 (Cuối): Tiến vào Tòa nhà B1 giải trừ phong ấn";
                            statusMessage = "Đã mở chốt cổng vào Tòa nhà B1 (+20 HP)!";
                        }
                        case "UNLOCK_CH4" -> {
                            ch4FinaleCompleted = true;
                            questStatus = "HOÀN THÀNH: Giải cứu Tòa nhà B1 trước giờ thi";
                            statusMessage = "Chúc mừng! Toàn bộ cổng trường Bách Khoa đã mở lại.";
                            storyBanner.showChapter(
                                    "HỒI KẾT  •  BÌNH MINH TRÊN TÒA NHÀ B1",
                                    "TRỜI SÁNG Ở BÁCH KHOA",
                                    "Cầu dao điều hành tại tầng 1 Tòa nhà B1 vừa được ngắt, màn sương đỏ lập tức tan biến khỏi khuôn viên trường. Tiếng chuông đồng hồ Thư viện Tạ Quang Bửu ngân vang báo hiệu trời sáng, Minh xách cặp bước vào phòng thi với tâm thế nhẹ nhõm."
                            );
                        }
                    }
                });
                return;
            }
        }

        for (JsonNode portal : currentRoom.path("portals")) {
            double px = portal.path("x").asDouble();
            double pw = portal.path("width").asDouble(65);
            if (playerX + PLAYER_W >= px - 15 && playerX <= px + pw + 15) {
                String targetRoom = portal.path("targetRoom").asText();
                if (!canEnterRoom(targetRoom)) {
                    statusMessage = "Lối đi đang khóa! Hãy trò chuyện với nhân vật ở khu vực này trước.";
                    return;
                }
                double targetX = portal.path("targetX").asDouble(130);
                double targetY = portal.path("targetY").asDouble(544);
                loadRoom(targetRoom, targetX, targetY);
                return;
            }
        }
    }

    private boolean canEnterRoom(String targetRoom) {
        return switch (targetRoom) {
            case "cong_parabol" -> introCantinCompleted;
            case "thu_vien_tqb" -> ch1ParabolCleared;
            case "stadium_hust" -> ch2TqbCleared;
            case "toa_nha_b1" -> ch3StadiumCleared;
            default -> true;
        };
    }

    @Override
    public void update(double deltaTime) {
        animTime += deltaTime;
        storyBanner.update(deltaTime);

        if (invulnTimer > 0) {
            invulnTimer = Math.max(0, invulnTimer - deltaTime);
        }
        if (currentRoom == null || dialogueBox.isActive()) return;

        double moveInput = 0;
        if (pressedKeys.contains(KeyCode.A) || pressedKeys.contains(KeyCode.LEFT)) moveInput -= 1;
        if (pressedKeys.contains(KeyCode.D) || pressedKeys.contains(KeyCode.RIGHT)) moveInput += 1;

        if (moveInput != 0) {
            facingDir = (int) moveInput;
        }

        double targetVx = moveInput * MAX_RUN_SPEED;
        double accel = onGround ? 2800.0 : 2100.0;
        if (velocityX < targetVx) {
            velocityX = Math.min(targetVx, velocityX + accel * deltaTime);
        } else if (velocityX > targetVx) {
            velocityX = Math.max(targetVx, velocityX - accel * deltaTime);
        }

        playerX += velocityX * deltaTime;
        playerX = Math.max(20, Math.min(1280 - PLAYER_W - 20, playerX));

        if (onGround) {
            coyoteTimer = 0.10;
        } else {
            coyoteTimer = Math.max(0, coyoteTimer - deltaTime);
        }

        if (jumpBufferTimer > 0) {
            jumpBufferTimer = Math.max(0, jumpBufferTimer - deltaTime);
        }

        if (jumpBufferTimer > 0 && coyoteTimer > 0) {
            velocityY = JUMP_FORCE;
            onGround = false;
            coyoteTimer = 0;
            jumpBufferTimer = 0;
        }

        double prevBottom = playerY + PLAYER_H;
        velocityY += GRAVITY * deltaTime;
        playerY += velocityY * deltaTime;
        onGround = false;

        for (JsonNode plat : currentRoom.path("platforms")) {
            double px = plat.path("x").asDouble();
            double py = plat.path("y").asDouble();
            double pw = plat.path("width").asDouble();

            if (playerX + PLAYER_W > px && playerX < px + pw && velocityY >= 0) {
                if (prevBottom <= py + 16 && playerY + PLAYER_H >= py) {
                    playerY = py - PLAYER_H;
                    velocityY = 0;
                    onGround = true;
                }
            }
        }

        checkEnemyPreviewCollision();
    }

    private void checkEnemyPreviewCollision() {
        if (invulnTimer > 0 || currentRoom == null) return;

        int idx = 0;
        for (JsonNode enemy : currentRoom.path("enemies")) {
            String type = enemy.path("type").asText("Enemy");
            double baseX = enemy.path("x").asDouble();
            double baseY = enemy.path("y").asDouble();
            double ex = getAnimatedEnemyX(type, baseX, idx);
            double ey = getAnimatedEnemyY(type, baseY, idx);

            boolean overlap = playerX < ex + 46 && playerX + PLAYER_W > ex
                    && playerY < ey + 46 && playerY + PLAYER_H > ey;

            if (overlap) {
                int dmg = ch2TqbCleared ? 10 : 15;
                playerHp = Math.max(15, playerHp - dmg);
                invulnTimer = 1.1;
                velocityY = -280;
                velocityX = (playerX < ex) ? -260 : 260;
                String displayName = getEnemyDisplayName(type);
                statusMessage = "Va phải [" + displayName + "] (-" + dmg + " HP)! Có thể quay lại Căn tin D3 để hồi máu.";
                break;
            }
            idx++;
        }
    }

    private String getEnemyDisplayName(String type) {
        return switch (type) {
            case "DiemF" -> "Điểm F";
            case "TruotMon" -> "Trượt Môn";
            case "BossCTDLGT" -> "Boss CTDL & GT";
            default -> type;
        };
    }

    private double getAnimatedEnemyX(String type, double baseX, int idx) {
        if ("DiemF".equals(type)) {
            return baseX + Math.sin(animTime * 2.4 + idx) * 60;
        } else if ("BossCTDLGT".equals(type)) {
            return baseX + Math.sin(animTime * 1.3 + idx) * 32;
        }
        return baseX + Math.sin(animTime * 1.8 + idx) * 45;
    }

    private double getAnimatedEnemyY(String type, double baseY, int idx) {
        if ("DiemF".equals(type)) {
            return baseY + Math.cos(animTime * 4.2 + idx) * 24;
        } else if ("BossCTDLGT".equals(type)) {
            return baseY + Math.sin(animTime * 2.5) * 6;
        }
        return baseY;
    }

    @Override
    public void render(GraphicsContext gc) {
        if (currentRoom == null) return;

        String roomId = currentRoom.path("id").asText("cantin_d3");
        boolean safeZone = currentRoom.path("safeZone").asBoolean(false);

        switch (roomId) {
            case "cantin_d3" -> HustWorldRenderer.renderCantinD3Scene(gc, animTime);
            case "cong_parabol" -> HustWorldRenderer.renderParabolGateScene(gc, 640, 620, 265, 425, animTime, false);
            case "thu_vien_tqb" -> HustWorldRenderer.renderTaQuangBuuScene(gc, animTime);
            case "stadium_hust" -> HustWorldRenderer.renderStadiumScene(gc, animTime);
            case "toa_nha_b1" -> HustWorldRenderer.renderToaNhaB1Scene(gc, animTime);
            default -> HustWorldRenderer.renderCantinD3Scene(gc, animTime);
        }

        renderThemedPlatforms(gc, roomId);
        renderPortals(gc);
        renderNpcs(gc);
        renderEnemies(gc);

        if (!(invulnTimer > 0 && ((int) (animTime * 16) % 2 == 0))) {
            boolean isRunning = Math.abs(velocityX) > 25 && onGround;
            HustCharacterRenderer.render(gc, playerX, playerY, PLAYER_W, PLAYER_H,
                    facingDir, isRunning, onGround, animTime);
        }

        renderHudCard(gc, safeZone);
        storyBanner.render(gc);
        dialogueBox.render(gc);
    }

    private void renderThemedPlatforms(GraphicsContext gc, String roomId) {
        for (JsonNode plat : currentRoom.path("platforms")) {
            double px = plat.path("x").asDouble();
            double py = plat.path("y").asDouble();
            double pw = plat.path("width").asDouble();
            double ph = plat.path("height").asDouble();

            if (py >= 600) {
                if ("stadium_hust".equals(roomId)) {
                    gc.setFill(Color.web("#CBD5E1"));
                    gc.fillRect(px, py, pw, 9);
                    gc.setFill(Color.web("#DC2626"));
                    for (double kx = px; kx < px + pw; kx += 64) {
                        gc.fillRect(kx, py, 32, 9);
                    }

                    LinearGradient trackGrad = new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                            new Stop(0.0, Color.web("#64748B")),
                            new Stop(1.0, Color.web("#475569")));
                    gc.setFill(trackGrad);
                    gc.fillRect(px, py + 9, pw, ph - 9);

                    gc.setStroke(Color.rgb(255, 255, 255, 0.88));
                    gc.setLineWidth(2.2);
                    gc.strokeLine(px, py + 32, px + pw, py + 32);
                    gc.strokeLine(px, py + 62, px + pw, py + 62);
                    gc.strokeLine(px, py + 92, px + pw, py + 92);

                    gc.setTextAlign(TextAlignment.LEFT);
                    gc.setFill(Color.rgb(255, 255, 255, 0.45));
                    gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
                    gc.fillText("LÀN 1", px + 145, py + 26);
                    gc.fillText("LÀN 2", px + 135, py + 55);
                    gc.fillText("LÀN 3", px + 125, py + 85);
                } else if ("cantin_d3".equals(roomId)) {
                    gc.setFill(Color.web("#B45309"));
                    gc.fillRect(px, py, pw, 8);
                    gc.setFill(Color.web("#451A03"));
                    gc.fillRect(px, py + 8, pw, ph - 8);
                    gc.setStroke(Color.rgb(254, 243, 199, 0.22));
                    gc.setLineWidth(1.2);
                    for (double tx = 20; tx < pw; tx += 75) {
                        gc.strokeLine(px + tx, py + 8, px + tx - 24, py + ph);
                    }
                } else {
                    gc.setFill(Color.web("#9CA3AF"));
                    gc.fillRect(px, py, pw, 10);
                    gc.setFill(Color.web("#4B5563"));
                    gc.fillRect(px, py + 10, pw, ph - 10);

                    gc.setStroke(Color.rgb(209, 213, 219, 0.55));
                    gc.setLineWidth(1.2);
                    for (double tx = 24; tx < pw; tx += 56) {
                        gc.strokeLine(px + tx, py + 10, px + tx - 20, py + ph);
                    }
                    gc.strokeLine(px, py + 38, px + pw, py + 38);
                    gc.strokeLine(px, py + 68, px + pw, py + 68);
                }
            } else {
                renderArcaneHustPlatform(gc, px, py, pw, ph);
            }
        }
    }

    private void renderArcaneHustPlatform(GraphicsContext gc, double x, double y, double w, double h) {
        double pulse = 1.0 + 0.08 * Math.sin(animTime * 4.4 + x * 0.03);
        double centerX = x + w * 0.5;
        double centerY = y + h * 0.52;
        double offset = Math.min(34.0, w * 0.24);

        double auraRx = Math.max(85.0, w * 0.62) * pulse;
        double auraRy = 44.0 * pulse;
        gc.save();
        gc.translate(centerX, centerY);
        gc.scale(auraRx / 60.0, auraRy / 60.0);
        RadialGradient platformAura = new RadialGradient(
                0, 0, 0, 0, 60, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.rgb(56, 189, 248, 0.45)),
                new Stop(0.45, Color.rgb(139, 92, 246, 0.26)),
                new Stop(0.75, Color.rgb(245, 158, 11, 0.14)),
                new Stop(1.0, Color.TRANSPARENT)
        );
        gc.setFill(platformAura);
        gc.fillOval(-60, -60, 120, 120);
        gc.restore();

        drawHorizontalArcaneRing(gc, centerX, centerY + 3, 42, animTime * 1.45 + x * 0.02,
                Color.rgb(125, 211, 252, 0.78), 6, true);
        drawHorizontalArcaneRing(gc, centerX, centerY + 3, 29, -animTime * 2.15 - x * 0.02,
                Color.rgb(192, 132, 252, 0.85), 4, false);

        gc.setStroke(Color.rgb(56, 189, 248, 0.18));
        gc.setLineWidth(1.4);
        gc.strokeArc(x + 12, y - 16, Math.max(20, w - 24), 32, 0, 180, ArcType.OPEN);
        gc.setStroke(Color.rgb(250, 204, 21, 0.22));
        gc.setLineWidth(1.0);
        gc.strokeArc(x + 26, y - 10, Math.max(16, w - 52), 20, 15, 150, ArcType.OPEN);

        double[] thrusterXs = {x + offset, x + w - offset};
        for (double tx : thrusterXs) {
            gc.setFill(Color.web("#0F172A"));
            gc.fillPolygon(
                    new double[]{tx - 12, tx + 12, tx + 8, tx - 8},
                    new double[]{y + h - 1, y + h - 1, y + h + 6, y + h + 6},
                    4
            );
            gc.setStroke(Color.web("#F59E0B"));
            gc.setLineWidth(1.2);
            gc.strokeLine(tx - 9, y + h + 5, tx + 9, y + h + 5);

            LinearGradient outerBeam = new LinearGradient(
                    tx, y + h + 5, tx, y + h + 38, false, CycleMethod.NO_CYCLE,
                    new Stop(0.0, Color.rgb(56, 189, 248, 0.65)),
                    new Stop(0.55, Color.rgb(139, 92, 246, 0.28)),
                    new Stop(1.0, Color.TRANSPARENT)
            );
            gc.setFill(outerBeam);
            gc.fillPolygon(
                    new double[]{tx - 8, tx + 8, tx + 21, tx - 21},
                    new double[]{y + h + 5, y + h + 5, y + h + 36, y + h + 36},
                    4
            );

            LinearGradient innerBeam = new LinearGradient(
                    tx, y + h + 5, tx, y + h + 24, false, CycleMethod.NO_CYCLE,
                    new Stop(0.0, Color.rgb(254, 240, 138, 0.85)),
                    new Stop(1.0, Color.TRANSPARENT)
            );
            gc.setFill(innerBeam);
            gc.fillPolygon(
                    new double[]{tx - 3.5, tx + 3.5, tx + 8, tx - 8},
                    new double[]{y + h + 5, y + h + 5, y + h + 23, y + h + 23},
                    4
            );

            for (int r = 0; r < 2; r++) {
                double ringPhase = (animTime * 1.55 + r * 0.5 + tx * 0.01) % 1.0;
                double ringY = y + h + 7 + ringPhase * 26;
                double ringW = 14 + ringPhase * 24;
                gc.setStroke(r == 0
                        ? Color.rgb(125, 211, 252, (1.0 - ringPhase) * 0.85)
                        : Color.rgb(250, 204, 21, (1.0 - ringPhase) * 0.70));
                gc.setLineWidth(1.3);
                gc.strokeOval(tx - ringW * 0.5, ringY, ringW, 4.5);
            }
        }

        double spireTopY = y + h;
        double spireTipY = y + h + 22;
        gc.setFill(Color.web("#0F172A"));
        gc.fillPolygon(
                new double[]{centerX - 18, centerX + 18, centerX},
                new double[]{spireTopY, spireTopY, spireTipY},
                3
        );
        gc.setStroke(Color.web("#F59E0B"));
        gc.setLineWidth(1.3);
        gc.strokePolygon(
                new double[]{centerX - 18, centerX + 18, centerX},
                new double[]{spireTopY, spireTopY, spireTipY},
                3
        );
        gc.setFill(Color.web("#38BDF8"));
        gc.fillOval(centerX - 3.5, spireTopY + 5, 7, 7);

        double cut = Math.min(11.0, h * 0.5);
        LinearGradient hullGrad = new LinearGradient(
                x, y, x, y + h, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#1E293B")),
                new Stop(0.45, Color.web("#0F172A")),
                new Stop(1.0, Color.web("#060913"))
        );
        gc.setFill(hullGrad);
        gc.fillPolygon(
                new double[]{x + cut, x + w - cut, x + w + 4, x + w - cut, x + cut, x - 4},
                new double[]{y, y, y + h * 0.5, y + h, y + h, y + h * 0.5},
                6
        );

        gc.setFill(Color.rgb(127, 29, 29, 0.55));
        gc.fillPolygon(
                new double[]{x + cut + 6, x + w - cut - 6, x + w - 4, x + w - cut - 6, x + cut + 6, x + 4},
                new double[]{y + 4, y + 4, y + h * 0.5, y + h - 4, y + h - 4, y + h * 0.5},
                6
        );

        gc.setStroke(Color.rgb(56, 189, 248, 0.52));
        gc.setLineWidth(1.4);
        double midY = y + h * 0.52;
        for (double cx = x + 26; cx < centerX - 24; cx += 22) {
            gc.strokeLine(cx, midY - 4, cx + 6, midY);
            gc.strokeLine(cx, midY + 4, cx + 6, midY);
        }
        for (double cx = x + w - 26; cx > centerX + 24; cx -= 22) {
            gc.strokeLine(cx, midY - 4, cx - 6, midY);
            gc.strokeLine(cx, midY + 4, cx - 6, midY);
        }

        gc.setStroke(Color.rgb(245, 158, 11, 0.70));
        gc.setLineWidth(1.6);
        gc.strokeLine(x + 14, midY, x + w - 14, midY);

        double span = Math.max(20.0, w - 32.0);
        double pulseLeft = x + 16 + ((animTime * 165 + x) % span);
        double pulseRight = x + w - 16 - ((animTime * 165 + x) % span);
        gc.setFill(Color.web("#FEF08A"));
        gc.fillOval(pulseLeft - 4, midY - 2.3, 8, 4.6);
        gc.setFill(Color.web("#38BDF8"));
        gc.fillOval(pulseRight - 4, midY - 2.3, 8, 4.6);

        gc.setStroke(Color.web("#F59E0B"));
        gc.setLineWidth(1.7);
        gc.strokePolygon(
                new double[]{x + cut, x + w - cut, x + w + 4, x + w - cut, x + cut, x - 4},
                new double[]{y, y, y + h * 0.5, y + h, y + h, y + h * 0.5},
                6
        );

        double coreR = 12.5;
        gc.setFill(Color.web("#090D16"));
        gc.fillOval(centerX - coreR, midY - coreR, coreR * 2, coreR * 2);
        gc.setStroke(Color.web("#FACC15"));
        gc.setLineWidth(1.8);
        gc.strokeOval(centerX - coreR, midY - coreR, coreR * 2, coreR * 2);

        RadialGradient reactorCore = new RadialGradient(
                0, 0, centerX, midY, coreR - 2, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#FFFFFF")),
                new Stop(0.45, Color.web("#38BDF8")),
                new Stop(0.85, Color.web("#7C3AED")),
                new Stop(1.0, Color.web("#1E1B4B"))
        );
        gc.setFill(reactorCore);
        gc.fillOval(centerX - (coreR - 2.5), midY - (coreR - 2.5), (coreR - 2.5) * 2, (coreR - 2.5) * 2);

        LinearGradient deckGrad = new LinearGradient(
                x, 0, x + w, 0, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#DC2626")),
                new Stop(0.22, Color.web("#F59E0B")),
                new Stop(0.50, Color.web("#7DD3FC")),
                new Stop(0.78, Color.web("#F59E0B")),
                new Stop(1.0, Color.web("#DC2626"))
        );
        gc.setFill(deckGrad);
        gc.fillRoundRect(x + 4, y, w - 8, 5.0, 3, 3);

        gc.setFill(Color.rgb(255, 255, 255, 0.78));
        gc.fillRect(x + 14, y + 1.2, w - 28, 1.4);

        for (double nx = x + 16; nx <= x + w - 16; nx += 28) {
            gc.setFill(Color.web("#FEF08A"));
            gc.fillOval(nx - 2, y + 0.5, 4, 4);
        }

        double bobLeft = Math.sin(animTime * 4.2 + x) * 3.5;
        double bobRight = Math.cos(animTime * 4.2 + x) * 3.5;
        double leftCrystalX = x - 6;
        double leftCrystalY = y - 10 + bobLeft;
        double rightCrystalX = x + w + 6;
        double rightCrystalY = y - 10 + bobRight;

        drawPylonWingAndCrystal(gc, x, y, h, leftCrystalX, leftCrystalY, -1, pulse);
        drawPylonWingAndCrystal(gc, x + w, y, h, rightCrystalX, rightCrystalY, 1, pulse);

        drawEnergyTetherArc(gc, leftCrystalX, leftCrystalY, centerX, midY, -1);
        drawEnergyTetherArc(gc, rightCrystalX, rightCrystalY, centerX, midY, 1);

        for (int i = 0; i < 7; i++) {
            double p = (animTime * 0.85 + i * 0.143 + x * 0.01) % 1.0;
            double mx = x + 12 + ((i + 0.5) / 7.0) * Math.max(12.0, w - 24.0) + Math.sin(p * 6.5 + i * 1.3) * 7.0;
            double my = y - 2 - p * 26.0;
            double alpha = Math.sin(p * Math.PI) * 0.90;
            if (i % 3 == 0) {
                gc.setFill(Color.rgb(125, 211, 252, alpha));
            } else if (i % 3 == 1) {
                gc.setFill(Color.rgb(216, 180, 254, alpha));
            } else {
                gc.setFill(Color.rgb(253, 224, 71, alpha));
            }
            gc.fillOval(mx - 2.0, my - 2.0, 4.0, 4.0);
        }
    }

    private void drawHorizontalArcaneRing(GraphicsContext gc, double cx, double cy, double radius,
                                          double angleRad, Color color, int vertices, boolean outerTicks) {
        gc.save();
        gc.translate(cx, cy);
        gc.scale(1.35, 0.58);
        gc.rotate(Math.toDegrees(angleRad));

        gc.setStroke(color);
        gc.setLineWidth(1.3);
        gc.strokeOval(-radius, -radius, radius * 2, radius * 2);

        gc.beginPath();
        for (int i = 0; i <= vertices; i++) {
            double a = i * (2.0 * Math.PI / vertices);
            double vx = Math.cos(a) * radius;
            double vy = Math.sin(a) * radius;
            if (i == 0) gc.moveTo(vx, vy);
            else gc.lineTo(vx, vy);
        }
        gc.stroke();

        gc.setFill(Color.WHITE);
        for (int i = 0; i < vertices; i++) {
            double a = i * (2.0 * Math.PI / vertices);
            double vx = Math.cos(a) * radius;
            double vy = Math.sin(a) * radius;
            gc.fillOval(vx - 2.2, vy - 2.2, 4.4, 4.4);
            if (outerTicks) {
                gc.strokeLine(vx * 1.04, vy * 1.04, vx * 1.18, vy * 1.18);
            }
        }
        gc.restore();
    }

    private void drawPylonWingAndCrystal(GraphicsContext gc, double edgeX, double y, double h,
                                         double cx, double cy, int dir, double pulse) {
        gc.setFill(Color.web("#0F172A"));
        gc.fillPolygon(
                new double[]{edgeX, edgeX + dir * 13, edgeX + dir * 9, edgeX},
                new double[]{y + 2, y - 3, y + h - 2, y + h},
                4
        );
        gc.setStroke(Color.web("#FACC15"));
        gc.setLineWidth(1.3);
        gc.strokePolygon(
                new double[]{edgeX, edgeX + dir * 13, edgeX + dir * 9, edgeX},
                new double[]{y + 2, y - 3, y + h - 2, y + h},
                4
        );

        RadialGradient crystalAura = new RadialGradient(
                0, 0, cx, cy, 18 * pulse, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.rgb(56, 189, 248, 0.65)),
                new Stop(0.55, Color.rgb(168, 85, 247, 0.28)),
                new Stop(1.0, Color.TRANSPARENT)
        );
        gc.setFill(crystalAura);
        gc.fillOval(cx - 18 * pulse, cy - 18 * pulse, 36 * pulse, 36 * pulse);

        gc.save();
        gc.translate(cx, cy);
        gc.scale(1.15, 0.48);
        gc.rotate(Math.toDegrees(animTime * 3.0 * dir));
        gc.setStroke(Color.rgb(253, 224, 71, 0.85));
        gc.setLineWidth(1.2);
        gc.strokeOval(-11, -11, 22, 22);
        gc.restore();

        gc.setFill(Color.web("#38BDF8"));
        gc.fillPolygon(
                new double[]{cx, cx + 6.5, cx, cx - 6.5},
                new double[]{cy - 11, cy, cy + 11, cy},
                4
        );
        gc.setFill(Color.web("#E0F2FE"));
        gc.fillPolygon(
                new double[]{cx, cx + 3.2, cx},
                new double[]{cy - 8.5, cy, cy + 8.5},
                3
        );
        gc.setStroke(Color.web("#FEF08A"));
        gc.setLineWidth(1.1);
        gc.strokePolygon(
                new double[]{cx, cx + 6.5, cx, cx - 6.5},
                new double[]{cy - 11, cy, cy + 11, cy},
                4
        );
    }

    private void drawEnergyTetherArc(GraphicsContext gc, double x0, double y0, double x1, double y1, int dir) {
        gc.setStroke(Color.rgb(125, 211, 252, 0.68));
        gc.setLineWidth(1.3);
        gc.beginPath();
        int steps = 6;
        for (int i = 0; i <= steps; i++) {
            double t = i / (double) steps;
            double px = x0 + (x1 - x0) * t;
            double py = y0 + (y1 - y0) * t;
            if (i > 0 && i < steps) {
                py += Math.sin(animTime * 14.0 + i * 2.1 + dir) * 3.2;
            }
            if (i == 0) gc.moveTo(px, py);
            else gc.lineTo(px, py);
        }
        gc.stroke();
    }

    private void renderPortals(GraphicsContext gc) {
        gc.setTextAlign(TextAlignment.CENTER);
        for (JsonNode portal : currentRoom.path("portals")) {
            double px = portal.path("x").asDouble();
            double py = portal.path("y").asDouble();
            double pw = portal.path("width").asDouble(65);
            double ph = portal.path("height").asDouble(105);
            String targetRoom = portal.path("targetRoom").asText();
            String displayName = portal.hasNonNull("label")
                    ? portal.path("label").asText()
                    : getRoomDisplayName(targetRoom);
            boolean unlocked = canEnterRoom(targetRoom);

            double cx = px + pw * 0.5;
            double cy = py + ph * 0.48;
            double bottomY = py + ph;

            double pulse = 1.0 + 0.08 * Math.sin(animTime * 4.2);
            RadialGradient aura = unlocked
                    ? new RadialGradient(0, 0, cx, cy, 88 * pulse, false, CycleMethod.NO_CYCLE,
                    new Stop(0.0, Color.rgb(56, 189, 248, 0.65)),
                    new Stop(0.45, Color.rgb(139, 92, 246, 0.35)),
                    new Stop(0.78, Color.rgb(79, 70, 229, 0.14)),
                    new Stop(1.0, Color.rgb(79, 70, 229, 0.0)))
                    : new RadialGradient(0, 0, cx, cy, 74, false, CycleMethod.NO_CYCLE,
                    new Stop(0.0, Color.rgb(220, 38, 38, 0.32)),
                    new Stop(0.6, Color.rgb(127, 29, 29, 0.14)),
                    new Stop(1.0, Color.rgb(127, 29, 29, 0.0)));
            gc.setFill(aura);
            gc.fillOval(cx - 88 * pulse, cy - 88 * pulse, 176 * pulse, 176 * pulse);

            gc.setFill(Color.web("#0F172A"));
            gc.fillPolygon(
                    new double[]{cx - 38, cx + 38, cx + 48, cx - 48},
                    new double[]{bottomY - 8, bottomY - 8, bottomY + 3, bottomY + 3},
                    4
            );
            gc.setStroke(unlocked ? Color.web("#38BDF8") : Color.web("#EF4444"));
            gc.setLineWidth(1.6);
            gc.strokeLine(cx - 34, bottomY - 4, cx + 34, bottomY - 4);

            double rx = 31 * pulse;
            double ry = 50;
            RadialGradient vortexCore = unlocked
                    ? new RadialGradient(0, 0, cx, cy, ry, false, CycleMethod.NO_CYCLE,
                    new Stop(0.0, Color.web("#F0F9FF")),
                    new Stop(0.22, Color.web("#38BDF8")),
                    new Stop(0.58, Color.web("#6D28D9")),
                    new Stop(0.88, Color.web("#1E1B4B")),
                    new Stop(1.0, Color.rgb(30, 27, 75, 0.85)))
                    : new RadialGradient(0, 0, cx, cy, ry, false, CycleMethod.NO_CYCLE,
                    new Stop(0.0, Color.web("#450A0A")),
                    new Stop(0.55, Color.web("#1E1B4B")),
                    new Stop(1.0, Color.web("#0F172A")));
            gc.setFill(vortexCore);
            gc.fillOval(cx - rx, cy - ry, rx * 2, ry * 2);

            gc.save();
            gc.translate(cx, cy);
            for (int s = 0; s < 3; s++) {
                double baseAngle = animTime * (unlocked ? 3.2 : 0.6) + s * (Math.PI * 2.0 / 3.0);
                gc.setStroke(unlocked ? Color.rgb(186, 230, 253, 0.72) : Color.rgb(248, 113, 113, 0.35));
                gc.setLineWidth(1.7);
                gc.beginPath();
                for (double t = 0.15; t <= 1.0; t += 0.08) {
                    double angle = baseAngle + t * 3.4;
                    double sx = Math.cos(angle) * (rx * 0.85 * t);
                    double sy = Math.sin(angle) * (ry * 0.85 * t);
                    if (t <= 0.16) gc.moveTo(sx, sy);
                    else gc.lineTo(sx, sy);
                }
                gc.stroke();
            }
            gc.restore();

            drawArcaneMagicRing(gc, cx, cy, 43, animTime * (unlocked ? 1.4 : 0.2),
                    unlocked ? Color.web("#7DD3FC") : Color.web("#F87171"), 6, true);
            drawArcaneMagicRing(gc, cx, cy, 34, -animTime * (unlocked ? 2.1 : 0.3),
                    unlocked ? Color.web("#C084FC") : Color.web("#DC2626"), 4, false);

            double floatLeft = Math.sin(animTime * 3.5) * 4.5;
            double floatRight = Math.cos(animTime * 3.5) * 4.5;
            drawFloatingRuneCrystal(gc, cx - 44, cy - 6 + floatLeft, unlocked);
            drawFloatingRuneCrystal(gc, cx + 44, cy - 6 + floatRight, unlocked);

            if (unlocked) {
                for (int i = 0; i < 10; i++) {
                    double progress = ((animTime * 0.75) + i * 0.1) % 1.0;
                    double sparkY = bottomY - 8 - progress * 105;
                    double sparkX = cx + Math.sin(progress * 7.0 + i * 1.4) * (24 * (1.0 - progress * 0.4));
                    double alpha = Math.sin(progress * Math.PI) * 0.9;
                    gc.setFill(i % 2 == 0 ? Color.rgb(125, 211, 252, alpha) : Color.rgb(216, 180, 254, alpha));
                    gc.fillOval(sparkX - 2.2, sparkY - 2.2, 4.4, 4.4);
                }
            } else {
                gc.setStroke(Color.rgb(248, 113, 113, 0.75));
                gc.setLineWidth(2.2);
                gc.strokeLine(cx - 14, cy - 18, cx + 14, cy + 18);
                gc.strokeLine(cx + 14, cy - 18, cx - 14, cy + 18);
            }

            double boxW = Math.max(156, displayName.length() * 7.4 + 28);
            double boxX = Math.max(12, Math.min(1280 - boxW - 12, cx - boxW * 0.5));
            double textCenterX = boxX + boxW * 0.5;

            gc.setFill(Color.rgb(15, 23, 42, 0.93));
            gc.fillRoundRect(boxX, py - 56, boxW, 40, 10, 10);
            gc.setStroke(unlocked ? Color.web("#38BDF8") : Color.web("#EF4444"));
            gc.setLineWidth(1.5);
            gc.strokeRoundRect(boxX, py - 56, boxW, 40, 10, 10);

            gc.setFill(unlocked ? Color.web("#7DD3FC") : Color.web("#FCA5A5"));
            gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11.5));
            gc.fillText(unlocked ? "✦ CỔNG [E] ✦" : "❖ ĐANG KHÓA ❖", textCenterX, py - 39);
            gc.setFill(Color.WHITE);
            gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
            gc.fillText(displayName, textCenterX, py - 23);
        }
    }

    private void drawArcaneMagicRing(GraphicsContext gc, double cx, double cy, double radius,
                                     double angleRad, Color color, int vertices, boolean outerTicks) {
        gc.save();
        gc.translate(cx, cy);
        gc.scale(0.68, 1.15);
        gc.rotate(Math.toDegrees(angleRad));

        gc.setStroke(color);
        gc.setLineWidth(1.35);
        gc.strokeOval(-radius, -radius, radius * 2, radius * 2);

        gc.beginPath();
        for (int i = 0; i <= vertices; i++) {
            double a = i * (2.0 * Math.PI / vertices);
            double vx = Math.cos(a) * radius;
            double vy = Math.sin(a) * radius;
            if (i == 0) gc.moveTo(vx, vy);
            else gc.lineTo(vx, vy);
        }
        gc.stroke();

        gc.setFill(Color.WHITE);
        for (int i = 0; i < vertices; i++) {
            double a = i * (2.0 * Math.PI / vertices);
            double vx = Math.cos(a) * radius;
            double vy = Math.sin(a) * radius;
            gc.fillOval(vx - 2.3, vy - 2.3, 4.6, 4.6);

            if (outerTicks) {
                gc.strokeLine(vx * 1.03, vy * 1.03, vx * 1.16, vy * 1.16);
            }
        }
        gc.restore();
    }

    private void drawFloatingRuneCrystal(GraphicsContext gc, double cx, double cy, boolean unlocked) {
        Color mainC = unlocked ? Color.web("#38BDF8") : Color.web("#991B1B");
        Color highlightC = unlocked ? Color.web("#E0F2FE") : Color.web("#FCA5A5");

        gc.setFill(mainC);
        gc.fillPolygon(
                new double[]{cx, cx + 6, cx, cx - 6},
                new double[]{cy - 13, cy, cy + 13, cy},
                4
        );
        gc.setFill(highlightC);
        gc.fillPolygon(
                new double[]{cx, cx + 3, cx},
                new double[]{cy - 10, cy, cy + 10},
                3
        );
    }

    private void renderNpcs(GraphicsContext gc) {
        gc.setTextAlign(TextAlignment.CENTER);
        for (JsonNode npc : currentRoom.path("npcs")) {
            String id = npc.path("id").asText();
            double nx = npc.path("x").asDouble();
            double ny = npc.path("y").asDouble();
            double breathe = Math.sin(animTime * 2.6) * 1.0;

            gc.setFill(Color.rgb(15, 23, 42, 0.28));
            gc.fillOval(nx + 7, ny + 76, 36, 8);

            gc.setFill(Color.web("#1E293B"));
            gc.fillRoundRect(nx + 13, ny + 55, 9, 23, 4, 4);
            gc.fillRoundRect(nx + 28, ny + 55, 9, 23, 4, 4);
            gc.setFill(Color.web("#F8FAFC"));
            gc.fillRoundRect(nx + 11, ny + 74, 12, 5, 2, 2);
            gc.fillRoundRect(nx + 27, ny + 74, 12, 5, 2, 2);

            double bodyY = ny + 26 + breathe;

            if ("npc_sv_tinh_nguyen".equals(id)) {
                gc.setFill(Color.web("#0284C7"));
                gc.fillRoundRect(nx + 7, bodyY, 36, 32, 10, 10);
                gc.setFill(Color.WHITE);
                gc.fillPolygon(new double[]{nx + 20, nx + 30, nx + 25}, new double[]{bodyY, bodyY, bodyY + 8}, 3);
                gc.setStroke(Color.web("#B82925"));
                gc.setLineWidth(1.5);
                gc.strokeLine(nx + 21, bodyY + 1, nx + 25, bodyY + 15);
                gc.strokeLine(nx + 29, bodyY + 1, nx + 25, bodyY + 15);
                gc.setFill(Color.WHITE);
                gc.fillRect(nx + 22, bodyY + 14, 7, 9);
            } else if ("npc_thu_thu".equals(id)) {
                gc.setFill(Color.web("#6D28D9"));
                gc.fillRoundRect(nx + 7, bodyY, 36, 36, 10, 10);
                gc.setFill(Color.web("#DDD6FE"));
                gc.fillPolygon(new double[]{nx + 21, nx + 29, nx + 25}, new double[]{bodyY, bodyY, bodyY + 10}, 3);
                gc.setFill(Color.web("#B45309"));
                gc.fillRoundRect(nx + 31, bodyY + 10, 15, 19, 3, 3);
                gc.setFill(Color.web("#FEF08A"));
                gc.fillRect(nx + 33, bodyY + 12, 11, 15);
            } else if ("npc_co_van_b1".equals(id)) {
                gc.setFill(Color.web("#1E3A8A"));
                gc.fillRoundRect(nx + 7, bodyY, 36, 34, 10, 10);
                gc.setFill(Color.web("#F8FAFC"));
                gc.fillPolygon(new double[]{nx + 20, nx + 30, nx + 25}, new double[]{bodyY, bodyY, bodyY + 12}, 3);
                gc.setFill(Color.web("#DC2626"));
                gc.fillRect(nx + 23.5, bodyY + 5, 3, 13);
                gc.setFill(Color.web("#FACC15"));
                gc.fillRoundRect(nx + 32, bodyY + 11, 13, 17, 3, 3);
            } else if ("npc_giang_vien_the_chat".equals(id)) {
                gc.setFill(Color.web("#B82925"));
                gc.fillRoundRect(nx + 6, bodyY, 38, 32, 10, 10);
                gc.setFill(Color.WHITE);
                gc.fillRect(nx + 10, bodyY + 4, 30, 3.5);
                gc.strokeLine(nx + 25, bodyY, nx + 25, bodyY + 32);
                gc.setStroke(Color.web("#0F172A"));
                gc.setLineWidth(1.4);
                gc.strokeLine(nx + 20, bodyY + 1, nx + 25, bodyY + 14);
                gc.strokeLine(nx + 30, bodyY + 1, nx + 25, bodyY + 14);
                gc.setFill(Color.web("#E2E8F0"));
                gc.fillOval(nx + 22, bodyY + 13, 6, 5);
            } else {
                gc.setFill(Color.web("#D97706"));
                gc.fillRoundRect(nx + 7, bodyY, 36, 32, 10, 10);
                gc.setFill(Color.web("#F8FAFC"));
                gc.fillRoundRect(nx + 13, bodyY + 7, 24, 26, 4, 4);
                gc.setStroke(Color.web("#CBD5E1"));
                gc.setLineWidth(1);
                gc.strokeRoundRect(nx + 13, bodyY + 7, 24, 26, 4, 4);
            }

            double headY = ny + 2 + breathe;
            gc.setFill(Color.web("#FDE68A"));
            gc.fillOval(nx + 11, headY, 28, 27);
            gc.setFill(Color.web("#0F172A"));
            gc.fillOval(nx + 18, headY + 13, 3.2, 3.6);
            gc.fillOval(nx + 28, headY + 13, 3.2, 3.6);

            if ("npc_thu_thu".equals(id) || "npc_co_van_b1".equals(id)) {
                gc.setStroke(Color.web("#1E293B"));
                gc.setLineWidth(1.2);
                gc.strokeRect(nx + 16, headY + 11, 7, 6);
                gc.strokeRect(nx + 26, headY + 11, 7, 6);
                gc.strokeLine(nx + 23, headY + 14, nx + 26, headY + 14);
                if ("npc_thu_thu".equals(id)) {
                    gc.setFill(Color.web("#1E293B"));
                    gc.fillOval(nx + 18, headY - 6, 14, 10);
                }
            }

            gc.setFill(Color.web("#1E293B"));
            gc.fillArc(nx + 10, headY - 2, 30, 21, 0, 180, ArcType.ROUND);

            boolean near = Math.abs(playerX - nx) < 115 && Math.abs(playerY - ny) < 115;
            String npcName = npc.path("name").asText() + (near ? " [E]" : "");
            double tagW = Math.max(150, npcName.length() * 7.2 + 24);
            gc.setFill(Color.rgb(15, 23, 42, 0.90));
            gc.fillRoundRect(nx + 25 - tagW * 0.5, ny - 34, tagW, 24, 8, 8);
            gc.setStroke(near ? Color.web("#FBBF24") : Color.web("#475569"));
            gc.setLineWidth(1.2);
            gc.strokeRoundRect(nx + 25 - tagW * 0.5, ny - 34, tagW, 24, 8, 8);

            gc.setFill(near ? Color.web("#FBBF24") : Color.WHITE);
            gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
            gc.fillText(npcName, nx + 25, ny - 18);
        }
    }

    private void renderEnemies(GraphicsContext gc) {
        gc.setTextAlign(TextAlignment.CENTER);
        int idx = 0;
        for (JsonNode enemy : currentRoom.path("enemies")) {
            String type = enemy.path("type").asText("Enemy");
            double ex = getAnimatedEnemyX(type, enemy.path("x").asDouble(), idx);
            double ey = getAnimatedEnemyY(type, enemy.path("y").asDouble(), idx);

            if ("DiemF".equals(type)) {
                double flap = Math.sin(animTime * 13 + idx) * 11;

                RadialGradient fAura = new RadialGradient(0, 0, ex + 23, ey + 23, 42, false, CycleMethod.NO_CYCLE,
                        new Stop(0.0, Color.rgb(239, 68, 68, 0.45)),
                        new Stop(1.0, Color.rgb(239, 68, 68, 0.0)));
                gc.setFill(fAura);
                gc.fillOval(ex - 19, ey - 19, 84, 84);

                gc.setFill(Color.web("#7F1D1D"));
                gc.fillPolygon(new double[]{ex + 2, ex - 24, ex - 12, ex + 2},
                        new double[]{ey + 14, ey + 2 + flap, ey + 24 + flap * 0.5, ey + 34}, 4);
                gc.fillPolygon(new double[]{ex + 44, ex + 70, ex + 58, ex + 44},
                        new double[]{ey + 14, ey + 2 + flap, ey + 24 + flap * 0.5, ey + 34}, 4);

                gc.setFill(Color.web("#F59E0B"));
                gc.fillPolygon(new double[]{ex + 8, ex + 14, ex + 18}, new double[]{ey + 2, ey - 9, ey + 2}, 3);
                gc.fillPolygon(new double[]{ex + 28, ex + 32, ex + 38}, new double[]{ey + 2, ey - 9, ey + 2}, 3);

                LinearGradient fGrad = new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                        new Stop(0.0, Color.web("#EF4444")),
                        new Stop(1.0, Color.web("#991B1B")));
                gc.setFill(fGrad);
                gc.fillRoundRect(ex, ey, 46, 46, 12, 12);
                gc.setStroke(Color.web("#FBBF24"));
                gc.setLineWidth(2);
                gc.strokeRoundRect(ex, ey, 46, 46, 12, 12);

                gc.setFill(Color.WHITE);
                gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 25));
                gc.fillText("F", ex + 23, ey + 32);
            } else if ("BossCTDLGT".equals(type)) {
                double pulse = 1.0 + 0.07 * Math.sin(animTime * 4.0);
                RadialGradient bossAura = new RadialGradient(0, 0, ex + 23, ey + 10, 66 * pulse, false, CycleMethod.NO_CYCLE,
                        new Stop(0.0, Color.rgb(168, 85, 247, 0.55)),
                        new Stop(0.6, Color.rgb(88, 28, 135, 0.25)),
                        new Stop(1.0, Color.rgb(88, 28, 135, 0.0)));
                gc.setFill(bossAura);
                gc.fillOval(ex + 23 - 66 * pulse, ey + 10 - 66 * pulse, 132 * pulse, 132 * pulse);

                gc.setStroke(Color.rgb(250, 204, 21, 0.75));
                gc.setLineWidth(1.8);
                gc.strokeLine(ex + 23, ey - 36, ex - 6, ey - 16);
                gc.strokeLine(ex + 23, ey - 36, ex + 52, ey - 16);
                gc.setFill(Color.web("#FACC15"));
                gc.fillOval(ex + 19, ey - 40, 8, 8);
                gc.fillOval(ex - 10, ey - 20, 8, 8);
                gc.fillOval(ex + 48, ey - 20, 8, 8);

                LinearGradient bossGrad = new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                        new Stop(0.0, Color.web("#6D28D9")),
                        new Stop(1.0, Color.web("#2E1065")));
                gc.setFill(bossGrad);
                gc.fillRoundRect(ex - 14, ey - 26, 74, 72, 16, 16);
                gc.setStroke(Color.web("#FBBF24"));
                gc.setLineWidth(2.6);
                gc.strokeRoundRect(ex - 14, ey - 26, 74, 72, 16, 16);

                gc.setFill(Color.web("#FDE68A"));
                gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
                gc.fillText("BOSS", ex + 23, ey + 6);
                gc.setFill(Color.WHITE);
                gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
                gc.fillText("CTDL&GT", ex + 23, ey + 24);
            } else {
                double tilt = Math.sin(animTime * 4.5 + idx) * 3.0;
                gc.save();
                gc.translate(ex + 23, ey + 24);
                gc.rotate(tilt);

                gc.setFill(Color.rgb(15, 23, 42, 0.25));
                gc.fillRoundRect(-21, -21, 46, 50, 6, 6);

                gc.setFill(Color.web("#FFFBEB"));
                gc.fillRoundRect(-23, -24, 46, 50, 6, 6);
                gc.setStroke(Color.web("#DC2626"));
                gc.setLineWidth(2.2);
                gc.strokeRoundRect(-23, -24, 46, 50, 6, 6);

                gc.setStroke(Color.web("#CBD5E1"));
                gc.setLineWidth(1);
                gc.strokeLine(-16, -14, 16, -14);
                gc.strokeLine(-16, 14, 16, 14);

                gc.setFill(Color.web("#DC2626"));
                gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 17));
                gc.fillText("0đ", 0, 6);
                gc.restore();
            }

            String label = getEnemyDisplayName(type);
            double tagW = Math.max(86, label.length() * 7.5 + 18);
            double tagY = "BossCTDLGT".equals(type) ? ey - 64 : ey - 30;
            gc.setFill(Color.rgb(15, 23, 42, 0.90));
            gc.fillRoundRect(ex + 23 - tagW * 0.5, tagY, tagW, 20, 6, 6);
            gc.setFill("BossCTDLGT".equals(type) ? Color.web("#FDE68A") : Color.web("#FCA5A5"));
            gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11.5));
            gc.fillText(label, ex + 23, tagY + 14);
            idx++;
        }
    }

    private void renderHudCard(GraphicsContext gc, boolean safeZone) {
        gc.setFill(Color.rgb(15, 23, 42, 0.90));
        gc.fillRoundRect(24, 20, 740, 98, 14, 14);
        gc.setStroke(ch4FinaleCompleted ? Color.web("#22C55E") : Color.web("#B82925"));
        gc.setLineWidth(1.8);
        gc.strokeRoundRect(24, 20, 740, 98, 14, 14);

        gc.setTextAlign(TextAlignment.LEFT);
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 17));
        String roomName = currentRoom.path("name").asText();
        gc.fillText(roomName + (safeZone ? "  •  Khu an toàn" : "  •  Khu chiến đấu"), 42, 46);

        gc.setFill(Color.web("#94A3B8"));
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        gc.fillText("HP: " + playerHp + "/100", 42, 72);

        gc.setFill(Color.web("#1E293B"));
        gc.fillRoundRect(122, 59, 165, 14, 7, 7);
        gc.setFill(playerHp > 40 ? Color.web("#22C55E") : Color.web("#EF4444"));
        gc.fillRoundRect(122, 59, 165 * (playerHp / 100.0), 14, 7, 7);

        gc.setFill(ch4FinaleCompleted ? Color.web("#4ADE80") : Color.web("#FBBF24"));
        gc.fillText(questStatus, 305, 72);

        gc.setFill(Color.web("#CBD5E1"));
        gc.setFont(Font.font("Segoe UI", 13));
        gc.fillText(statusMessage, 42, 100);
    }

    @Override
    public void exit() {
        pressedKeys.clear();
    }
}