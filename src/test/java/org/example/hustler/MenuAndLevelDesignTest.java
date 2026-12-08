package org.example.hustler;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import org.example.hustler.state.ChapterTransitionState;
import org.example.hustler.state.GameOverState;
import org.example.hustler.state.GameState;
import org.example.hustler.state.GameStateManager;
import org.example.hustler.state.IntroStoryState;
import org.example.hustler.state.MainMenuState;
import org.example.hustler.state.OutroStoryState;
import org.example.hustler.ui.BossIntroBanner;
import org.example.hustler.ui.DialogueBox;
import org.example.hustler.ui.DialogueNode;
import org.example.hustler.ui.DialogueOption;
import org.example.hustler.ui.StoryBanner;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

public class MenuAndLevelDesignTest {

    private final ObjectMapper mapper = new ObjectMapper();

    // Lớp Mock GameState phục vụ kiểm thử State Pattern
    static class MockGameState implements GameState {
        int enterCount = 0;
        int exitCount = 0;
        double updatedDelta = 0;

        @Override
        public void enter() {
            enterCount++;
        }

        @Override
        public void exit() {
            exitCount++;
        }

        @Override
        public void update(double deltaTime) {
            updatedDelta += deltaTime;
        }

        @Override
        public void handleKeyPressed(KeyEvent e) {}

        @Override
        public void handleMouseClicked(MouseEvent e) {}

        @Override
        public void render(GraphicsContext gc) {}
    }

    @Test
    void testGameStateManagerTransitionsAndVolumeClamp() {
        GameStateManager gsm = new GameStateManager();

        // 1. Kiểm tra giới hạn âm lượng (Volume Clamping 0% - 100%)
        assertEquals(80, gsm.getVolumePercent(), "Âm lượng mặc định ban đầu là 80%");
        gsm.setVolumePercent(150);
        assertEquals(100, gsm.getVolumePercent(), "Âm lượng tối đa bị chặn ở 100%");
        gsm.setVolumePercent(-30);
        assertEquals(0, gsm.getVolumePercent(), "Âm lượng tối thiểu bị chặn ở 0%");
        gsm.setVolumePercent(65);
        assertEquals(65, gsm.getVolumePercent());

        // 2. Kiểm tra State Pattern Lifecycle (enter, exit, update)
        MockGameState state1 = new MockGameState();
        MockGameState state2 = new MockGameState();

        gsm.setState(state1);
        assertEquals(1, state1.enterCount, "Khi chuyển sang state1 thì enter() phải được gọi");
        assertSame(state1, gsm.getCurrentState());

        gsm.update(0.016);
        assertEquals(0.016, state1.updatedDelta, 0.0001, "gsm.update() phải chuyển tiếp tới currentState");

        gsm.setState(state2);
        assertEquals(1, state1.exitCount, "Khi rời state1 thì exit() phải được gọi");
        assertEquals(1, state2.enterCount, "Khi vào state2 thì enter() phải được gọi");
        assertSame(state2, gsm.getCurrentState());
    }

    @Test
    void testDialogueBoxBranchingAndActionTrigger() {
        DialogueBox dialogueBox = new DialogueBox();

        // Tạo cây hội thoại 2 nhánh:
        // root -> Option 1: nhận nhiệm vụ (action: UNLOCK_CH1, next: node_agree)
        //      -> Option 2: từ chối (action: NONE, next: node_refuse)
        DialogueOption opt1 = new DialogueOption("Đồng ý nhận quest", "node_agree", "UNLOCK_CH1");
        DialogueOption opt2 = new DialogueOption("Từ chối / Suy nghĩ lại", "node_refuse", "NONE");
        DialogueNode root = new DialogueNode("root", "SV Tình Nguyện", "Cổng Parabol bị khóa rồi, đi cùng tớ không?", List.of(opt1, opt2));

        DialogueOption agreeOpt = new DialogueOption("Đi thôi!", null, "NONE");
        DialogueNode nodeAgree = new DialogueNode("node_agree", "SV Tình Nguyện", "Tuyệt vời, ta đi ngay!", List.of(agreeOpt));

        DialogueOption refuseOpt = new DialogueOption("Để tớ xem lại.", null, "NONE");
        DialogueNode nodeRefuse = new DialogueNode("node_refuse", "SV Tình Nguyện", "Không sao, khi nào cần thì gọi tớ.", List.of(refuseOpt));

        dialogueBox.registerNode(root);
        dialogueBox.registerNode(nodeAgree);
        dialogueBox.registerNode(nodeRefuse);

        AtomicReference<String> triggeredAction = new AtomicReference<>("INIT");

        // 1. Khởi động hội thoại
        dialogueBox.startDialogue("root", triggeredAction::set);
        assertTrue(dialogueBox.isActive());
        assertEquals("root", dialogueBox.getCurrentNode().getId());

        // 2. Chọn Option 1 (kích hoạt UNLOCK_CH1 và chuyển sang node_agree)
        dialogueBox.selectOption(0);
        assertEquals("UNLOCK_CH1", triggeredAction.get(), "Lựa chọn 1 phải kích hoạt action UNLOCK_CH1");
        assertTrue(dialogueBox.isActive());
        assertEquals("node_agree", dialogueBox.getCurrentNode().getId());

        // 3. Kết thúc hội thoại ở node_agree
        dialogueBox.selectOption(0);
        assertFalse(dialogueBox.isActive(), "Khi nextNodeId là null, hộp thoại phải tự đóng");
        assertNull(dialogueBox.getCurrentNode());

        // 4. Kiểm tra nhánh 2 (Từ chối)
        triggeredAction.set("INIT");
        dialogueBox.startDialogue("root", triggeredAction::set);
        dialogueBox.selectOption(1); // Chọn option 2
        assertEquals("NONE", triggeredAction.get());
        assertTrue(dialogueBox.isActive());
        assertEquals("node_refuse", dialogueBox.getCurrentNode().getId());
    }

    @Test
    void testDialogueBoxKeyboardNavigation() {
        DialogueBox dialogueBox = new DialogueBox();
        DialogueOption opt1 = new DialogueOption("Lựa chọn A", "node_a", "ACTION_A");
        DialogueOption opt2 = new DialogueOption("Lựa chọn B", "node_b", "ACTION_B");
        DialogueNode root = new DialogueNode("root", "NPC", "Chào bạn", List.of(opt1, opt2));
        dialogueBox.registerNode(root);

        AtomicReference<String> action = new AtomicReference<>("NONE");
        dialogueBox.startDialogue("root", action::set);

        // Chưa đọc xong lời thoại -> khóa hoàn toàn ENTER / SPACE / phím số / điều hướng
        assertFalse(dialogueBox.isTextFullyRevealed(), "Mới mở hội thoại chưa được coi là đã đọc xong");
        dialogueBox.handleKeyPressed(KeyCode.ENTER);
        dialogueBox.handleKeyPressed(KeyCode.SPACE);
        dialogueBox.handleKeyPressed(KeyCode.DIGIT1);
        dialogueBox.handleKeyPressed(KeyCode.DOWN);
        assertEquals("NONE", action.get(), "Không được phép bỏ qua hoặc chọn đáp án trước khi hội thoại chạy hết chữ");
        assertTrue(dialogueBox.isActive());

        // Chạy thời gian cho hội thoại hiện xong toàn bộ nội dung
        dialogueBox.update(1.0);
        assertTrue(dialogueBox.isTextFullyRevealed(), "Sau khi chạy hết chữ mới mở khóa chọn lựa");
        assertEquals(0, dialogueBox.getHoveredOptionIndex());

        // Bấm mũi tên xuống (DOWN) chuyển sang option 1
        dialogueBox.handleKeyPressed(KeyCode.DOWN);
        assertEquals(1, dialogueBox.getHoveredOptionIndex());

        // Bấm ENTER để chọn option 1 -> kích hoạt ACTION_B
        dialogueBox.handleKeyPressed(KeyCode.ENTER);
        assertEquals("ACTION_B", action.get());
    }

    @Test
    void testStoryBannerRequiresFullReadingBeforeContinue() {
        StoryBanner banner = new StoryBanner();
        banner.setWaitForUserAdvance(true);
        banner.showChapter("CHƯƠNG I", "KHỞI ĐẦU", "Đây là một đoạn dẫn truyện đủ dài để người chơi dành thời gian đọc hiểu cốt truyện.");

        assertTrue(banner.isActive());
        assertFalse(banner.isTextFullyRevealed());

        // Chưa hiện hết chữ: ENTER / SPACE / Click đều không được hiện nhanh hay đóng banner
        banner.handleAdvanceInput(KeyCode.ENTER);
        banner.handleAdvanceInput(KeyCode.SPACE);
        banner.handleMouseClick();
        assertTrue(banner.isActive(), "Chưa đọc xong cốt truyện thì không được đóng StoryBanner");
        assertFalse(banner.isTextFullyRevealed(), "ENTER/SPACE không được bỏ qua hiệu ứng chạy chữ");

        // Sau khi thời gian trôi đủ để hiện hết chữ -> nhấn SPACE mới đóng được
        banner.update(5.0);
        assertTrue(banner.isTextFullyRevealed());
        banner.handleAdvanceInput(KeyCode.SPACE);
        assertFalse(banner.isActive(), "Sau khi đọc xong cốt truyện thì nhấn SPACE phải đóng được StoryBanner");
    }

    @Test
    void testDialoguesJsonIntegrity() throws Exception {
        try (InputStream is = getClass().getResourceAsStream("/data/dialogues.json")) {
            assertNotNull(is, "File dialogues.json phải tồn tại trong classpath /data/dialogues.json");
            JsonNode root = mapper.readTree(is);
            JsonNode nodes = root.path("nodes");
            assertTrue(nodes.isArray() && nodes.size() > 0, "dialogues.json phải chứa mảng 'nodes'");

            Set<String> nodeIds = new HashSet<>();
            for (JsonNode n : nodes) {
                String id = n.path("id").asText();
                assertFalse(id.isBlank(), "Mỗi dialogue node phải có id");
                assertFalse(n.path("speaker").asText().isBlank(), "Mỗi dialogue node phải có speaker");
                assertFalse(n.path("text").asText().isBlank(), "Mỗi dialogue node phải có text nội dung");
                nodeIds.add(id);
            }

            // Kiểm tra các nextNodeId tham chiếu hợp lệ (không có liên kết gãy)
            for (JsonNode n : nodes) {
                for (JsonNode opt : n.path("options")) {
                    assertFalse(opt.path("label").asText().isBlank(), "Mỗi option phải có nhãn hiển thị");
                    if (opt.hasNonNull("nextNodeId")) {
                        String nextId = opt.path("nextNodeId").asText();
                        assertTrue(nodeIds.contains(nextId),
                                "Node " + n.path("id").asText() + " tham chiếu nextNodeId không tồn tại: " + nextId);
                    }
                }
            }
        }
    }

    @Test
    void testWorldGraphAndRoomsIntegrity() throws Exception {
        try (InputStream is = getClass().getResourceAsStream("/data/world_graph.json")) {
            assertNotNull(is, "File world_graph.json phải tồn tại trong classpath /data/world_graph.json");
            JsonNode graph = mapper.readTree(is);

            String startRoom = graph.path("startRoom").asText();
            assertFalse(startRoom.isBlank(), "world_graph.json phải có startRoom");

            JsonNode rooms = graph.path("rooms");
            assertTrue(rooms.isArray() && rooms.size() >= 3, "Đồ thị thế giới phải có ít nhất 3 phòng");

            Set<String> graphRoomIds = new HashSet<>();
            for (JsonNode r : rooms) {
                graphRoomIds.add(r.path("id").asText());
            }
            assertTrue(graphRoomIds.contains(startRoom), "startRoom phải nằm trong danh sách các phòng của đồ thị");

            // Nạp và kiểm tra từng phòng trong resources
            for (String roomId : graphRoomIds) {
                String roomPath = "/data/rooms/" + roomId + ".json";
                try (InputStream roomIs = getClass().getResourceAsStream(roomPath)) {
                    assertNotNull(roomIs, "Phòng " + roomId + " được khai báo trong đồ thị nhưng không tìm thấy file " + roomPath);
                    JsonNode roomJson = mapper.readTree(roomIs);

                    assertEquals(roomId, roomJson.path("id").asText(), "id trong file JSON phải khớp với tên phòng");
                    assertFalse(roomJson.path("name").asText().isBlank(), "Phòng " + roomId + " phải có tên hiển thị");

                    assertTrue(roomJson.has("spawnPoint"), "Phòng " + roomId + " phải có spawnPoint");
                    assertTrue(roomJson.path("platforms").isArray() && roomJson.path("platforms").size() > 0,
                            "Phòng " + roomId + " phải có ít nhất 1 sàn platform");

                    // Kiểm tra tất cả cổng (portals) phải dẫn tới phòng hợp lệ trong thế giới
                    JsonNode portals = roomJson.path("portals");
                    if (portals.isArray()) {
                        for (JsonNode portal : portals) {
                            String targetRoom = portal.path("targetRoom").asText();
                            assertTrue(graphRoomIds.contains(targetRoom),
                                    "Phòng " + roomId + " có portal trỏ tới targetRoom không tồn tại: " + targetRoom);
                        }
                    }
                }
            }
        }
    }

    @Test
    void testCantinD3AndStadiumHustDeliverables() throws Exception {
        // 1. Kiểm tra Cổng Parabol mở đầu (Safe Zone Năm Nhất) & Căn tin D3 (có Cô Bán Cơm)
        try (InputStream is = getClass().getResourceAsStream("/data/rooms/cong_parabol.json")) {
            assertNotNull(is, "File cong_parabol.json phải tồn tại");
            JsonNode parabol = mapper.readTree(is);
            assertTrue(parabol.path("safeZone").asBoolean(), "Cổng Parabol ngày nhập học phải là khu an toàn (safeZone: true)");
        }

        try (InputStream is = getClass().getResourceAsStream("/data/rooms/cantin_d3.json")) {
            assertNotNull(is, "File cantin_d3.json phải tồn tại");
            JsonNode cantin = mapper.readTree(is);

            boolean foundCoBanCom = false;
            for (JsonNode npc : cantin.path("npcs")) {
                if ("npc_co_ban_com".equals(npc.path("id").asText())) {
                    foundCoBanCom = true;
                    assertEquals("dialogue_co_ban_com", npc.path("dialogueId").asText());
                }
            }
            assertTrue(foundCoBanCom, "Căn tin D3 phải có NPC Cô Bán Cơm (npc_co_ban_com)");
        }

        // 2. Kiểm tra nghiệm thu Sân vận động Bách Khoa (khu vực đêm mưa Năm Ba)
        try (InputStream is = getClass().getResourceAsStream("/data/rooms/stadium_hust.json")) {
            assertNotNull(is, "File stadium_hust.json phải tồn tại");
            JsonNode stadium = mapper.readTree(is);

            assertFalse(stadium.path("safeZone").asBoolean(true), "Sân vận động Bách Khoa là khu vực chiến đấu");

            boolean foundTeacher = false;
            for (JsonNode npc : stadium.path("npcs")) {
                if ("npc_giang_vien_the_chat".equals(npc.path("id").asText())) {
                    foundTeacher = true;
                }
            }
            assertTrue(foundTeacher, "Sân vận động phải có NPC Thầy Giáo Thể Chất");

            assertTrue(stadium.path("enemies").isArray() && stadium.path("enemies").size() > 0,
                    "Sân vận động phải có quái vật học đường xuất hiện");
        }
    }

    @Test
    void testAllNpcsHaveValidDialogueNodes() throws Exception {
        // Đọc danh sách tất cả dialogue node id
        Set<String> allDialogueIds = new HashSet<>();
        try (InputStream is = getClass().getResourceAsStream("/data/dialogues.json")) {
            assertNotNull(is);
            JsonNode root = mapper.readTree(is);
            for (JsonNode n : root.path("nodes")) {
                allDialogueIds.add(n.path("id").asText());
            }
        }

        // Kiểm tra toàn bộ phòng khai báo trong world_graph.json (bao gồm cả giang_duong_b1.json)
        Set<String> allEnemyTypes = new HashSet<>();
        try (InputStream graphIs = getClass().getResourceAsStream("/data/world_graph.json")) {
            assertNotNull(graphIs);
            JsonNode graph = mapper.readTree(graphIs);
            for (JsonNode r : graph.path("rooms")) {
                String roomId = r.path("id").asText();
                try (InputStream is = getClass().getResourceAsStream("/data/rooms/" + roomId + ".json")) {
                    assertNotNull(is, "Thiếu file phòng: " + roomId + ".json");
                    JsonNode room = mapper.readTree(is);
                    for (JsonNode npc : room.path("npcs")) {
                        if (npc.hasNonNull("dialogueId")) {
                            String dlgId = npc.path("dialogueId").asText();
                            assertTrue(allDialogueIds.contains(dlgId),
                                    "NPC " + npc.path("name").asText() + " trong phòng " + roomId + " có dialogueId không tồn tại: " + dlgId);
                        }
                    }
                    for (JsonNode enemy : room.path("enemies")) {
                        allEnemyTypes.add(enemy.path("type").asText());
                    }
                }
            }
        }

        // Xác minh đủ 11 phòng và 6 Boss cốt truyện "HUSTler: Học Kỳ Cuối (The Last Semester)"
        assertTrue(allEnemyTypes.contains("BossDaiSo"), "Chiến dịch phải có BossDaiSo (Chương I — Giảng Đường D3 Đợt 1)");
        assertTrue(allEnemyTypes.contains("BossGiaiTich"), "Chiến dịch phải có BossGiaiTich (Chương I — Giảng Đường D3 Đợt 2)");
        assertTrue(allEnemyTypes.contains("BossCTDLGT"), "Chiến dịch phải có BossCTDLGT (Chương II — Phòng Máy Tính & Lab)");
        assertTrue(allEnemyTypes.contains("DoubtBoss"), "Chiến dịch phải có DoubtBoss — Bản Ngã Hoài Nghi (Chương III-B)");
        assertTrue(allEnemyTypes.contains("PerfectionistBoss"), "Chiến dịch phải có PerfectionistBoss — Kẻ Cầu Toàn (Chương IV)");
        assertTrue(allEnemyTypes.contains("ThesisBoss"), "Chiến dịch phải có ThesisBoss — Cánh Cửa Tốt Nghiệp (Chương V)");
    }

    @Test
    void testTheLastSemesterTenMapsRelicMonologuesAndChapterTransitions() throws Exception {
        // 1. Xác minh đủ 11 phòng (gồm Giảng Đường D3 Toán Đại Cương), bắt đầu ở cong_parabol, kết ở hanh_lang_tot_nghiep
        try (InputStream is = getClass().getResourceAsStream("/data/world_graph.json")) {
            assertNotNull(is);
            JsonNode graph = mapper.readTree(is);
            assertEquals("cong_parabol", graph.path("startRoom").asText(), "Hành trình phải bắt đầu tại Cổng Parabol ngày nhập học");
            assertEquals(11, graph.path("rooms").size(), "Cốt truyện The Last Semester (Phương án 1) phải có đủ 11 phòng");
            for (JsonNode r : graph.path("rooms")) {
                String id = r.path("id").asText();
                try (InputStream roomIs = getClass().getResourceAsStream("/data/rooms/" + id + ".json")) {
                    assertNotNull(roomIs);
                    JsonNode room = mapper.readTree(roomIs);
                    assertFalse(room.path("relic").path("monologue").asText().isBlank(),
                            "Relic của phòng " + id + " phải có lời độc thoại nội tâm (monologue)");
                }
            }
        }

        // Kiểm tra Căn Tin D3 là trạm nghỉ an toàn & Giảng Đường D3 có ảnh map + 2 đợt Boss Đại Cương
        try (InputStream cantinIs = getClass().getResourceAsStream("/data/rooms/cantin_d3.json")) {
            assertNotNull(cantinIs);
            JsonNode cantinRoom = mapper.readTree(cantinIs);
            assertTrue(cantinRoom.path("safeZone").asBoolean(), "Căn Tin D3 phải là khu nghỉ chân an toàn (safeZone: true)");
            assertEquals(0, cantinRoom.path("enemies").size(), "Căn Tin D3 không có quái để người chơi hồi máu trước khi đấu Boss");
        }
        try (InputStream d3MapImg = getClass().getResourceAsStream("/images/maps/giang_duong_d3.png")) {
            assertNotNull(d3MapImg, "Ảnh pixel map Giảng Đường D3 phải tồn tại tại /images/maps/giang_duong_d3.png");
        }
        try (InputStream d3RoomIs = getClass().getResourceAsStream("/data/rooms/giang_duong_d3.json")) {
            assertNotNull(d3RoomIs);
            JsonNode d3Room = mapper.readTree(d3RoomIs);
            assertFalse(d3Room.path("safeZone").asBoolean(true));
            boolean hasWave1Algebra = false;
            boolean hasWave2Calculus = false;
            for (JsonNode enemy : d3Room.path("enemies")) {
                if ("BossDaiSo".equals(enemy.path("type").asText()) && enemy.path("wave").asInt(1) == 1) {
                    hasWave1Algebra = true;
                }
                if ("BossGiaiTich".equals(enemy.path("type").asText()) && enemy.path("wave").asInt(1) == 2) {
                    hasWave2Calculus = true;
                }
            }
            assertTrue(hasWave1Algebra, "Giảng Đường D3 phải có BossDaiSo ở Đợt 1");
            assertTrue(hasWave2Calculus, "Giảng Đường D3 phải có BossGiaiTich ở Đợt 2");
        }

        // Kiểm tra Hành Lang Lễ Tốt Nghiệp là khu an toàn có đủ Nam, Linh, Tuấn, Thầy Hướng Dẫn
        try (InputStream gradIs = getClass().getResourceAsStream("/data/rooms/hanh_lang_tot_nghiep.json")) {
            assertNotNull(gradIs);
            JsonNode gradRoom = mapper.readTree(gradIs);
            assertTrue(gradRoom.path("safeZone").asBoolean());
            assertEquals(0, gradRoom.path("enemies").size(), "Hành Lang Lễ Tốt Nghiệp không có quái");
            assertEquals(4, gradRoom.path("npcs").size(), "Hành Lang Lễ Tốt Nghiệp phải có đủ 4 NPC (Nam, Linh, Tuấn, Thầy Hướng Dẫn)");
        }

        // 2. Xác minh ChapterTransitionState (không cho bỏ qua bằng ESC, chỉ đi tiếp khi đọc xong) & BossIntroBanner
        GameStateManager gsm = new GameStateManager();
        MockGameState nextRoomState = new MockGameState();
        ChapterTransitionState year3Transition = ChapterTransitionState.createYear3CollapseTransition(gsm, () -> nextRoomState);
        gsm.setState(year3Transition);
        assertEquals(2, year3Transition.getSlideCount());

        year3Transition.handleKeyPressed(keyPressed(KeyCode.ESCAPE));
        year3Transition.handleKeyPressed(keyPressed(KeyCode.ENTER));
        year3Transition.handleKeyPressed(keyPressed(KeyCode.SPACE));
        assertSame(year3Transition, gsm.getCurrentState(), "Không được bỏ qua cắt cảnh chuyển chương bằng ESC hoặc ENTER/SPACE sớm");
        assertEquals(0, year3Transition.getCurrentIndex());

        year3Transition.update(10.0);
        assertTrue(year3Transition.isCurrentSlideFullyRevealed());
        year3Transition.handleKeyPressed(keyPressed(KeyCode.ENTER));
        assertEquals(1, year3Transition.getCurrentIndex());

        year3Transition.handleKeyPressed(keyPressed(KeyCode.SPACE));
        assertSame(year3Transition, gsm.getCurrentState(), "Slide 2 chưa chạy hết chữ thì SPACE không được kết thúc cắt cảnh");
        year3Transition.update(10.0);
        year3Transition.handleKeyPressed(keyPressed(KeyCode.SPACE));
        assertSame(nextRoomState, gsm.getCurrentState());

        BossIntroBanner banner = new BossIntroBanner();
        banner.showBossIntro("CHƯƠNG III", "THE DOUBT — BẢN NGÃ HOÀI NGHI", "Mày thực sự nghĩ mình có thể tốt nghiệp sao?", null);
        assertTrue(banner.isBossIntroActive());
        banner.update(3.0);
        assertFalse(banner.isBossIntroActive(), "BossIntroBanner phải tự ẩn sau khi hết thời lượng");

        banner.showRelicMonologue("Mảnh Gương Ký Ức", "Kẻ thù lớn nhất nằm trong chính đầu mình.");
        assertTrue(banner.isMonologueActive());
        banner.update(6.0);
        assertFalse(banner.isMonologueActive());

        // 3. Xác minh OutroStoryState (The Last Day) có đủ 5 slide vẽ riêng
        OutroStoryState outro = new OutroStoryState(gsm, () -> nextRoomState);
        assertEquals(5, outro.getSlideCount(), "Outro The Last Day phải gồm đủ 5 slide (Nền đen -> Lễ tốt nghiệp -> Parabol -> Tin nhắn Tuấn -> Ảnh nhóm)");
    }

    private static KeyEvent keyPressed(KeyCode code) {
        return new KeyEvent(KeyEvent.KEY_PRESSED, "", "", code, false, false, false, false);
    }

    @Test
    void testMainMenuAndCutsceneStatesLifecycle() {
        GameStateManager gsm = new GameStateManager();
        MockGameState customPlayState = new MockGameState();
        MockGameState retryState = new MockGameState();
        MockGameState menuFallback = new MockGameState();

        // 1. MainMenuState với Supplier<GameState> tùy chỉnh (hỗ trợ TV1 tích hợp PlayingState)
        MainMenuState menu = new MainMenuState(gsm, () -> new IntroStoryState(gsm, () -> customPlayState));
        gsm.setState(menu);
        assertEquals(0, menu.getSelectedIndex());

        menu.handleKeyPressed(keyPressed(KeyCode.DOWN));
        assertEquals(1, menu.getSelectedIndex());
        menu.handleKeyPressed(keyPressed(KeyCode.ENTER));
        assertTrue(menu.isShowingInstructions());
        menu.handleKeyPressed(keyPressed(KeyCode.ESCAPE));
        assertFalse(menu.isShowingInstructions());

        menu.handleKeyPressed(keyPressed(KeyCode.UP));
        assertEquals(0, menu.getSelectedIndex());
        menu.handleKeyPressed(keyPressed(KeyCode.ENTER));
        assertInstanceOf(IntroStoryState.class, gsm.getCurrentState());

        // 2. IntroStoryState: tắt bỏ qua ESC, chỉ cho nhấn ENTER/SPACE sau khi chạy hết từng slide
        IntroStoryState intro = (IntroStoryState) gsm.getCurrentState();
        assertEquals(5, intro.getSlideCount());
        intro.handleKeyPressed(keyPressed(KeyCode.ESCAPE));
        intro.handleKeyPressed(keyPressed(KeyCode.ENTER));
        intro.handleKeyPressed(keyPressed(KeyCode.SPACE));
        assertSame(intro, gsm.getCurrentState(), "Không được bỏ qua Intro bằng ESC hoặc nhấn ENTER/SPACE trước khi đọc xong");
        assertEquals(0, intro.getCurrentIndex());
        assertFalse(intro.isCurrentSlideFullyRevealed());

        for (int i = 0; i < intro.getSlideCount(); i++) {
            assertEquals(i, intro.getCurrentIndex());
            intro.update(10.0);
            assertTrue(intro.isCurrentSlideFullyRevealed());
            intro.handleKeyPressed(keyPressed(i % 2 == 0 ? KeyCode.ENTER : KeyCode.SPACE));
        }
        assertSame(customPlayState, gsm.getCurrentState());
        assertEquals(1, customPlayState.enterCount);

        // 3. OutroStoryState: tắt bỏ qua ESC, chỉ cho tiếp tục sau khi chạy hết chữ từng slide -> về menuFallback
        OutroStoryState outro = new OutroStoryState(gsm, () -> menuFallback);
        gsm.setState(outro);
        assertEquals(0, outro.getCurrentIndex());
        outro.handleKeyPressed(keyPressed(KeyCode.ESCAPE));
        outro.handleKeyPressed(keyPressed(KeyCode.ENTER));
        assertSame(outro, gsm.getCurrentState(), "Không được bỏ qua Outro bằng ESC");
        assertEquals(0, outro.getCurrentIndex(), "Chưa đọc xong slide 0 thì ENTER không được chuyển slide");

        for (int i = 0; i < outro.getSlideCount(); i++) {
            assertEquals(i, outro.getCurrentIndex());
            outro.update(10.0);
            assertTrue(outro.isCurrentSlideFullyRevealed());
            outro.handleKeyPressed(keyPressed(KeyCode.ENTER));
        }
        assertSame(menuFallback, gsm.getCurrentState());

        // 4. GameOverState: tắt bỏ qua ESC/R sớm, đọc xong từng slide -> ở slide cuối chọn Chơi lại -> gọi retryState
        GameOverState gameOver = new GameOverState(gsm, "GIẢNG ĐƯỜNG B1", () -> retryState, () -> menuFallback);
        gsm.setState(gameOver);
        gameOver.handleKeyPressed(keyPressed(KeyCode.ESCAPE));
        gameOver.handleKeyPressed(keyPressed(KeyCode.R));
        gameOver.handleKeyPressed(keyPressed(KeyCode.ENTER));
        assertSame(gameOver, gsm.getCurrentState());
        assertEquals(0, gameOver.getCurrentIndex(), "Không được bỏ qua các slide GameOver bằng ESC/R/ENTER sớm");

        for (int i = 0; i < gameOver.getSlideCount() - 1; i++) {
            gameOver.update(10.0);
            gameOver.handleKeyPressed(keyPressed(KeyCode.SPACE));
        }
        assertEquals(gameOver.getSlideCount() - 1, gameOver.getCurrentIndex());
        assertEquals(0, gameOver.getSelectedOption());

        // Slide cuối chưa đọc xong thì ENTER / R cũng chưa được kích hoạt
        gameOver.handleKeyPressed(keyPressed(KeyCode.ENTER));
        gameOver.handleKeyPressed(keyPressed(KeyCode.R));
        assertSame(gameOver, gsm.getCurrentState());

        gameOver.update(10.0);
        assertTrue(gameOver.isCurrentSlideFullyRevealed());
        gameOver.handleKeyPressed(keyPressed(KeyCode.ENTER));
        assertSame(retryState, gsm.getCurrentState());
    }
}
