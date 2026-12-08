package org.example.hustler.state;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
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
import org.example.hustler.graphics.AmbientWeatherRenderer;
import org.example.hustler.graphics.HustCharacterRenderer;
import org.example.hustler.graphics.HustWorldRenderer;
import org.example.hustler.ui.BossIntroBanner;
import org.example.hustler.ui.DialogueBox;
import org.example.hustler.ui.DialogueNode;
import org.example.hustler.ui.DialogueOption;
import org.example.hustler.ui.StoryBanner;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class PlayingDemoState implements GameState {
    private final GameStateManager gsm;
    private final DialogueBox dialogueBox = new DialogueBox();
    private final StoryBanner storyBanner = new StoryBanner();
    private final BossIntroBanner bossIntroBanner = new BossIntroBanner();
    private final ObjectMapper mapper = new ObjectMapper();
    private final Set<KeyCode> pressedKeys = new HashSet<>();
    private final Set<String> collectedRelics = new HashSet<>();
    private final Set<String> talkedNpcs = new HashSet<>();
    private final Set<String> shownChapterIntros = new HashSet<>();
    private final Set<String> shownTransitions = new HashSet<>();

    private static final Map<String, WritableImage> PLATFORM_SPRITE_CACHE = new HashMap<>();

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

    private int playerHp = 100;

    private boolean ch1aParabolCleared = false;
    private boolean ch1bD3Cleared = false;
    private boolean ch2aTqbCleared = false;
    private boolean ch2bLabCleared = false;
    private boolean ch3aStadiumCleared = false;
    private boolean ch3bKtxCleared = false;
    private boolean ch4aC1Cleared = false;
    private boolean ch4bResearchCleared = false;
    private boolean ch5aB1Cleared = false;
    private boolean graduationReached = false;
    private double promiseFlashTimer = -1.0;

    private String questStatus = "Nhặt [Giấy Báo Trúng Tuyển ĐHBK] trên cao và nói chuyện với Tuấn";
    private String statusMessage = "A/D: Di chuyển | SPACE: Nhảy | E: Trò chuyện / Vào cổng | ESC: Tạm dừng";

    private static final double P = 4.0;
    private static final double PLAYER_W = 46;
    private static final double PLAYER_H = 76;
    private static final double MAX_RUN_SPEED = 365.0;
    private static final double GRAVITY = 1480.0;
    private static final double JUMP_FORCE = -625.0;

    public PlayingDemoState(GameStateManager gsm) {
        this.gsm = gsm;
        setupProgressiveDialogues();
        loadStartRoomFromWorldGraph();
    }

    private void loadStartRoomFromWorldGraph() {
        try (InputStream is = getClass().getResourceAsStream("/data/world_graph.json")) {
            if (is != null) {
                JsonNode graph = mapper.readTree(is);
                String startRoomId = graph.path("startRoom").asText("cong_parabol");
                loadRoom(startRoomId, -1, -1);
                return;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        loadRoom("cong_parabol", -1, -1);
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
            updateRoomQuestSummary(roomId);
            statusMessage = "Địa điểm: " + currentRoom.path("name").asText(getRoomDisplayName(roomId));

            if (!shownChapterIntros.contains(roomId)) {
                shownChapterIntros.add(roomId);
                triggerRoomEntrancePresentation(roomId);
            }
        } catch (Exception e) {
            statusMessage = "Lỗi đọc JSON: " + e.getMessage();
        }
    }

    private void triggerRoomEntrancePresentation(String roomId) {
        switch (roomId) {
            case "cong_parabol" -> storyBanner.showChapter(
                    "CHƯƠNG I  •  CỔNG PARABOL (NĂM NHẤT)",
                    "NGÀY NHẬP HỌC — GIẤC MƠ MÀU HỒNG",
                    "Nắng thu rực rỡ trước Cổng Parabol. Tuấn đang đứng vẫy tay phía trước, còn [Giấy Báo Trúng Tuyển ĐHBK] lấp lánh trên bệ đá cao — hãy trò chuyện với Tuấn để bắt đầu Năm Nhất!"
            );
            case "cantin_d3" -> {
                bossIntroBanner.showBossIntro(
                        "CHƯƠNG I • KẺ GÁC CỔNG ĐẠI CƯƠNG",
                        "THE GATEKEEPER — ĐẠI SỐ TUYẾN TÍNH",
                        "Điểm 10 cấp 3 của cậu ở đây chẳng có nghĩa lý gì!",
                        Color.web("#EF4444")
                );
                storyBanner.showChapter(
                        "CHƯƠNG I  •  GIẢNG ĐƯỜNG & CĂN TIN D3",
                        "CÚ SỐC ĐẠI HỌC ĐẦU TIÊN",
                        "Cô Bán Cơm D3 luôn sẵn sàng hồi đầy 100 HP cho Khôi. Hãy vượt qua Kẻ Gác Cổng Đại Số, lấy [Sổ Tay Tư Duy Đại Cương] và gặp Nam ở tầng trên!"
                );
            }
            case "thu_vien_tqb" -> storyBanner.showChapter(
                    "CHƯƠNG II  •  THƯ VIỆN TQB 23:30 (NĂM HAI)",
                    "KHI THỰC TẾ BẮT ĐẦU NGHIỀN NÁT ƯỚC MƠ",
                    "Ánh đèn huỳnh quang lạnh hắt lên bàn đọc sách. Linh đang ôn bài tập lớn ở tầng giữa, còn [Ly Cà Phê Đá Tan] nằm trên tầng đọc sách cao."
            );
            case "phong_may_lab" -> {
                bossIntroBanner.showBossIntro(
                        "CHƯƠNG II • ÁP LỰC THỜI GIAN",
                        "THE DEADLINE — ÁC MỘNG GIẢI TÍCH & CODE LỖI",
                        "Đồng hồ đang đếm ngược từng giây. Bạn cậu đi thực tập hết rồi — cậu vẫn đứng yên à?",
                        Color.web("#38BDF8")
                );
                storyBanner.showChapter(
                        "CHƯƠNG II  •  PHÒNG MÁY TÍNH & LAB",
                        "ĐỒNG HỒ ĐẾM NGƯỢC ĐỎ RỰC",
                        "Nam đang vùi đầu fix lỗi trong Phòng Máy Tính. Hãy lấy [Dòng Code Lúc 3 Giờ Sáng] trên kệ cao và chốt đồ án cùng Nam để sang Năm Ba!"
                );
            }
            case "stadium_hust" -> {
                bossIntroBanner.showBossIntro(
                        "CHƯƠNG III • SỰ SỤP ĐỔ TRONG MƯA",
                        "VÒNG LẶP VÔ HẠN — CTDL & GIẢI THUẬT",
                        "Càng cố bước đi, vòng lặp thất bại càng kéo cậu quay lại vạch xuất phát.",
                        Color.web("#A855F7")
                );
                storyBanner.showChapter(
                        "CHƯƠNG III  •  SVĐ BÁCH KHOA ĐÊM MƯA (NĂM BA)",
                        "ĐÁY SÂU CỦA CÔ ĐỘC",
                        "Nhóm đồ án tan rã, mưa rơi nặng hạt trên đường chạy. Hãy nhặt [Tin Nhắn Chưa Gửi] và gặp Thầy Giáo Thể Chất trên khán đài cao."
                );
            }
            case "ktx_me_cung" -> {
                bossIntroBanner.showBossIntro(
                        "CHƯƠNG III • ĐỐI DIỆN CHÍNH BẢN THÂN",
                        "THE DOUBT — BẢN NGÃ HOÀI NGHI",
                        "Mày thực sự nghĩ mình có thể tốt nghiệp sao?",
                        Color.web("#C084FC")
                );
                storyBanner.showChapter(
                        "CHƯƠNG III  •  KTX U ÁM & MÊ CUNG CODE",
                        "BÓNG ĐEN GIỐNG HỆT MINH KHÔI",
                        "Không còn ai xung quanh nữa — chỉ còn tiếng nói tự ti mang hình hài của chính cậu. Hãy đọc [Bức Thư Của Nam] và nhặt [Mảnh Gương Ký Ức] để phá vỡ bóng tối!"
                );
            }
            case "khuon_vien_c1" -> storyBanner.showChapter(
                    "CHƯƠNG IV  •  KHUÔN VIÊN C1 NẮNG CHIỀU (NĂM TƯ)",
                    "THE AWAKENING — ĐỨNG DẬY SAU THẤT BẠI",
                    "Nắng chiều ấm áp trở lại trên sân C1! Tuấn và Linh đang đợi Minh Khôi ở tầng giữa để cùng làm dự án lớn. Hãy nhặt [Bản Vẽ Dự Án Chung] nhé!"
            );
            case "phong_nghien_cuu" -> {
                bossIntroBanner.showBossIntro(
                        "CHƯƠNG IV • CẠM BẪY CỦA SỰ CẦU TOÀN",
                        "THE PERFECTIONIST — CỖ MÁY CẦU TOÀN",
                        "99% vẫn là thất bại! Xóa hết đi làm lại từ đầu!",
                        Color.web("#14B8A6")
                );
                storyBanner.showChapter(
                        "CHƯƠNG IV  •  PHÒNG NGHIÊN CỨU & TRIỂN LÃM",
                        "TÀI NĂNG KHÔNG BẰNG SỰ KIÊN TRÌ",
                        "Thầy Hướng Dẫn đang chờ bên cạnh khu mô hình công nghệ. Hãy lấy [Nguyên Mẫu Dự Án Năm Tư] và trò chuyện cùng thầy để bước vào Học Kỳ Cuối!"
                );
            }
            case "giang_duong_b1" -> {
                bossIntroBanner.showBossIntro(
                        "CHƯƠNG V • HỌC KỲ CUỐI (THE LAST SEMESTER)",
                        "THE GRADUATION — CÁNH CỬA TỐT NGHIỆP",
                        "Năm năm trước, cậu đã hứa gì trước Cổng Parabol?",
                        Color.web("#FACC15")
                );
                storyBanner.showChapter(
                        "CHƯƠNG V  •  GIẢNG ĐƯỜNG B1 — HỘI TRƯỜNG BẢO VỆ",
                        "TRẬN CHIẾN CUỐI CÙNG",
                        "Giảng đường B1 ngập ánh nắng vàng. Hãy lấy [Báo Cáo Đồ Án Tốt Nghiệp] ở tầng trên và gặp Thầy Hướng Dẫn để mở lối sang Hành Lang Lễ Tốt Nghiệp!"
                );
            }
            case "hanh_lang_tot_nghiep" -> {
                graduationReached = true;
                storyBanner.showChapter(
                        "THE LAST DAY  •  HÀNH LANG LỄ TỐT NGHIỆP",
                        "MỌI NGƯỜI ĐỀU ĐANG CHỜ CẬU",
                        "Không còn áp lực hay quái vật nào nữa. Nam, Linh, Tuấn và Thầy Hướng Dẫn đang đứng chúc mừng dọc hành lang. Hãy bước tới gặp hình bóng Minh Khôi (18 tuổi) ở cuối vòm sáng và nhấn [E]!"
                );
            }
            default -> {
            }
        }
    }

    private void updateRoomQuestSummary(String roomId) {
        switch (roomId) {
            case "cong_parabol" -> questStatus = canEnterRoom("cantin_d3")
                    ? "Bắt đầu Năm Nhất! Qua cổng phải vào Giảng Đường & Căn Tin D3"
                    : (collectedRelics.contains("relic_giay_bao") ? "✔ Giấy Báo" : "○ Nhặt [Giấy Báo Trúng Tuyển]")
                    + "  |  " + (ch1aParabolCleared ? "✔ Tuấn K69" : "○ Gặp Tuấn K69");
            case "cantin_d3" -> questStatus = canEnterRoom("giang_duong_d3")
                    ? "Đã hồi sức ở Căn Tin D3! Qua cổng phải sang Giảng Đường D3"
                    : (collectedRelics.contains("relic_suat_com_d3") ? "✔ Cơm Sườn D3" : "○ Nhặt [Suất Cơm Sườn D3]")
                    + "  |  " + (ch1bD3Cleared ? "✔ Nam" : "○ Gặp Nam (tầng trên)");
            case "giang_duong_d3" -> questStatus = canEnterRoom("thu_vien_tqb")
                    ? "Vượt Toán Đại Cương! Qua cổng phải sang Thư Viện TQB (Năm Hai)"
                    : (collectedRelics.contains("relic_so_tay_tu_duy") ? "✔ Sổ Tay" : "○ Nhặt [Sổ Tay Tư Duy Đại Cương]");
            case "thu_vien_tqb" -> questStatus = canEnterRoom("phong_may_lab")
                    ? "Sang Phòng Máy Tính & Lab đối mặt Ác Mộng Deadline!"
                    : (collectedRelics.contains("relic_ca_phe_tan") ? "✔ Cà Phê" : "○ Nhặt [Ly Cà Phê Đá Tan]")
                    + "  |  " + (ch2aTqbCleared ? "✔ Linh" : "○ Gặp Linh");
            case "phong_may_lab" -> questStatus = canEnterRoom("stadium_hust")
                    ? "Qua Năm Hai! Qua cổng phải bước sang Chương III (Năm Ba)"
                    : (collectedRelics.contains("relic_dong_code_3h") ? "✔ Dòng Code 3h" : "○ Nhặt [Dòng Code 3 Giờ Sáng]")
                    + "  |  " + (ch2bLabCleared ? "✔ Nam (Lab)" : "○ Gặp Nam (Lab)");
            case "stadium_hust" -> questStatus = canEnterRoom("ktx_me_cung")
                    ? "Về Phòng KTX U Ám — Đối diện Bản Ngã Hoài Nghi!"
                    : (collectedRelics.contains("relic_tin_nhan_chua_gui") ? "✔ Tin Nhắn" : "○ Nhặt [Tin Nhắn Chưa Gửi]")
                    + "  |  " + (ch3aStadiumCleared ? "✔ Thầy Thể Chất" : "○ Gặp Thầy Thể Chất");
            case "ktx_me_cung" -> questStatus = canEnterRoom("khuon_vien_c1")
                    ? "Vượt bóng tối Năm Ba! Bước ra Khuôn Viên C1 (Năm Tư)"
                    : (collectedRelics.contains("relic_guong_ky_uc") ? "✔ Mảnh Gương" : "○ Nhặt [Mảnh Gương Ký Ức]")
                    + "  |  " + (ch3bKtxCleared ? "✔ Thư Nam" : "○ Đọc [Bức Thư Của Nam]");
            case "khuon_vien_c1" -> questStatus = canEnterRoom("phong_nghien_cuu")
                    ? "Cùng cả nhóm tiến vào Phòng Nghiên Cứu & Triển Lãm!"
                    : (collectedRelics.contains("relic_ban_ve_c1") ? "✔ Bản Vẽ" : "○ Nhặt [Bản Vẽ Dự Án Chung]")
                    + "  |  " + (ch4aC1Cleared ? "✔ Tuấn & Linh" : "○ Gặp Tuấn & Linh");
            case "phong_nghien_cuu" -> questStatus = canEnterRoom("giang_duong_b1")
                    ? "Qua Năm Tư! Bước vào Học Kỳ Cuối tại Giảng Đường B1"
                    : (collectedRelics.contains("relic_nguyen_mau_c1") ? "✔ Nguyên Mẫu" : "○ Nhặt [Nguyên Mẫu Năm Tư]")
                    + "  |  " + (ch4bResearchCleared ? "✔ Thầy Hướng Dẫn" : "○ Gặp Thầy Hướng Dẫn");
            case "giang_duong_b1" -> questStatus = canEnterRoom("hanh_lang_tot_nghiep")
                    ? "Cánh Cửa Tốt Nghiệp đã mở! Qua cổng phải vào Hành Lang Lễ Tốt Nghiệp"
                    : (collectedRelics.contains("relic_bao_cao_do_an") ? "✔ Báo Cáo Đồ Án" : "○ Lấy [Báo Cáo Đồ Án]")
                    + "  |  " + (ch5aB1Cleared ? "✔ Hội Đồng B1" : "○ Gặp Thầy Hướng Dẫn B1");
            case "hanh_lang_tot_nghiep" ->
                    questStatus = "★ GẶP BẠN BÈ & BƯỚC TỚI HÌNH BÓNG KHÔI (18 TUỔI) Ở CUỐI HÀNH LANG NHẤN [E]!";
        }
    }

    private String getRoomDisplayName(String roomId) {
        return switch (roomId) {
            case "cong_parabol" -> "Cổng Parabol";
            case "cantin_d3" -> "Căn Tin D3";
            case "giang_duong_d3" -> "Giảng Đường D3";
            case "thu_vien_tqb" -> "Thư Viện Tạ Quang Bửu";
            case "phong_may_lab" -> "Phòng Máy Tính & Lab";
            case "stadium_hust" -> "SVĐ Bách Khoa";
            case "ktx_me_cung" -> "Phòng KTX U Ám";
            case "khuon_vien_c1" -> "Khuôn Viên C1";
            case "phong_nghien_cuu" -> "Phòng Nghiên Cứu & Lab";
            case "giang_duong_b1" -> "Giảng Đường B1";
            case "hanh_lang_tot_nghiep" -> "Hành Lang Lễ Tốt Nghiệp";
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
        String roomId = currentRoom.path("id").asText("cong_parabol");

        // Khoảnh khắc cuối cùng tại Hành Lang Lễ Tốt Nghiệp: nhấn [E] gặp Minh Khôi (18 tuổi) ở cuối hành lang!
        if ("hanh_lang_tot_nghiep".equals(roomId) && promiseFlashTimer < 0) {
            double ghostX = 1068.0;
            double ghostY = 544.0;
            if (Math.abs(playerX - ghostX) < 115 && Math.abs(playerY - ghostY) < 115) {
                pressedKeys.clear();
                promiseFlashTimer = 0.0;
                statusMessage = "\"Chúng ta... đã làm được rồi!\" — Bước vào The Last Day...";
                return;
            }
        }

        String alreadyTalkedNpcName = null;
        for (JsonNode npc : currentRoom.path("npcs")) {
            double npcX = npc.path("x").asDouble();
            double npcY = npc.path("y").asDouble();
            if (Math.abs(playerX - npcX) < 115 && Math.abs(playerY - npcY) < 115) {
                String dialogueId = npc.path("dialogueId").asText("dialogue_tuan_parabol");
                String npcId = npc.path("id").asText("");
                String npcKey = npcId.isBlank() ? dialogueId : npcId;
                if (talkedNpcs.contains(npcKey)) {
                    if ("npc_co_ban_com".equals(npcKey) && playerHp < 100) {
                        playerHp = 100;
                        statusMessage = "Cô Bán Cơm D3: Ăn thêm suất cơm nhé! Hồi đầy 100/100 HP!";
                        return;
                    }
                    alreadyTalkedNpcName = npc.path("name").asText("NPC");
                    continue;
                }
                talkedNpcs.add(npcKey);
                pressedKeys.clear();
                dialogueBox.startDialogue(dialogueId, action -> {
                    switch (action) {
                        case "HEAL_ONLY" -> {
                            playerHp = 100;
                            statusMessage = "Hồi đầy 100/100 HP!";
                        }
                        case "UNLOCK_CH1A" -> {
                            ch1aParabolCleared = true;
                            updateRoomQuestSummary(roomId);
                            statusMessage = collectedRelics.contains("relic_giay_bao")
                                    ? "Lối vào Giảng Đường & Căn Tin D3 đã mở!"
                                    : "Hãy nhảy lên bục cao nhặt [Giấy Báo Trúng Tuyển ĐHBK] nữa nhé!";
                        }
                        case "UNLOCK_CH1B" -> {
                            ch1bD3Cleared = true;
                            updateRoomQuestSummary(roomId);
                            statusMessage = collectedRelics.contains("relic_so_tay_tu_duy")
                                    ? "Vượt Năm Nhất! Cổng sang Năm Hai (Thư Viện TQB) đã mở."
                                    : "Hãy lấy [Sổ Tay Tư Duy Đại Cương] ở tầng trên để qua Năm Nhất.";
                        }
                        case "UNLOCK_CH2A" -> {
                            ch2aTqbCleared = true;
                            playerHp = Math.min(100, playerHp + 20);
                            updateRoomQuestSummary(roomId);
                            statusMessage = collectedRelics.contains("relic_ca_phe_tan")
                                    ? "Hồi +20 HP! Cổng sang Phòng Máy Tính & Lab đã mở."
                                    : "Hồi +20 HP! Hãy lấy [Ly Cà Phê Đá Tan] tầng trên.";
                        }
                        case "UNLOCK_CH2B" -> {
                            ch2bLabCleared = true;
                            playerHp = Math.min(100, playerHp + 20);
                            updateRoomQuestSummary(roomId);
                            statusMessage = collectedRelics.contains("relic_dong_code_3h")
                                    ? "Chốt bài tập lớn Năm Hai! Lối sang Năm Ba (SVĐ Bách Khoa) đã mở."
                                    : "Hãy lấy [Dòng Code Lúc 3 Giờ Sáng] trên kệ cao để qua Năm Hai.";
                        }
                        case "UNLOCK_CH3A" -> {
                            ch3aStadiumCleared = true;
                            playerHp = Math.min(100, playerHp + 20);
                            updateRoomQuestSummary(roomId);
                            statusMessage = collectedRelics.contains("relic_tin_nhan_chua_gui")
                                    ? "Hồi +20 HP! Lối về Phòng KTX U Ám đã mở."
                                    : "Hồi +20 HP! Hãy nhặt [Tin Nhắn Chưa Gửi] phía đông.";
                        }
                        case "UNLOCK_CH3B" -> {
                            ch3bKtxCleared = true;
                            playerHp = Math.min(100, playerHp + 25);
                            updateRoomQuestSummary(roomId);
                            statusMessage = collectedRelics.contains("relic_guong_ky_uc")
                                    ? "Vượt qua sự sụp đổ Năm Ba! Cổng ra Khuôn Viên C1 (Năm Tư) đã mở."
                                    : "Hãy nhặt [Mảnh Gương Ký Ức] giữa phòng để bước ra ánh sáng.";
                        }
                        case "UNLOCK_CH4A" -> {
                            ch4aC1Cleared = true;
                            playerHp = 100;
                            updateRoomQuestSummary(roomId);
                            statusMessage = collectedRelics.contains("relic_ban_ve_c1")
                                    ? "Hồi đầy 100 HP! Lối vào Phòng Nghiên Cứu & Triển Lãm đã mở."
                                    : "Hồi đầy 100 HP! Hãy nhặt [Bản Vẽ Dự Án Chung] trên cao.";
                        }
                        case "UNLOCK_CH4B" -> {
                            ch4bResearchCleared = true;
                            playerHp = 100;
                            updateRoomQuestSummary(roomId);
                            statusMessage = collectedRelics.contains("relic_nguyen_mau_c1")
                                    ? "Hồi đầy 100 HP! Cánh cửa Học Kỳ Cuối (Giảng Đường B1) đã mở!"
                                    : "Hồi đầy 100 HP! Hãy nhặt [Nguyên Mẫu Dự Án Năm Tư] trên bục cao.";
                        }
                        case "UNLOCK_CH5A" -> {
                            ch5aB1Cleared = true;
                            updateRoomQuestSummary(roomId);
                            statusMessage = collectedRelics.contains("relic_bao_cao_do_an")
                                    ? "Bảo vệ thành công! Bước qua cổng phải vào Hành Lang Lễ Tốt Nghiệp!"
                                    : "Hãy lấy [Báo Cáo Đồ Án Tốt Nghiệp] ở tầng trên rồi bước sang Hành Lang Lễ Tốt Nghiệp.";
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
                    statusMessage = "Cổng đang khóa! Hoàn thành đủ 2 mục tiêu ở khu vực này trước.";
                    return;
                }
                double targetX = portal.path("targetX").asDouble(130);
                double targetY = portal.path("targetY").asDouble(544);
                transitionToRoomWithStory(targetRoom, targetX, targetY);
                return;
            }
        }

        if (alreadyTalkedNpcName != null) {
            statusMessage = "Bạn đã trò chuyện với " + alreadyTalkedNpcName + " rồi.";
        }
    }

    private void transitionToRoomWithStory(String targetRoom, double targetX, double targetY) {
        if (!shownTransitions.contains(targetRoom)) {
            ChapterTransitionState cutscene = switch (targetRoom) {
                case "thu_vien_tqb" -> ChapterTransitionState.createYear2PressureTransition(gsm, () -> {
                    loadRoom(targetRoom, targetX, targetY);
                    return this;
                });
                case "stadium_hust" -> ChapterTransitionState.createYear3CollapseTransition(gsm, () -> {
                    loadRoom(targetRoom, targetX, targetY);
                    return this;
                });
                case "ktx_me_cung" -> ChapterTransitionState.createYear3DoubtMirrorTransition(gsm, () -> {
                    loadRoom(targetRoom, targetX, targetY);
                    return this;
                });
                case "khuon_vien_c1" -> ChapterTransitionState.createYear4AwakeningTransition(gsm, () -> {
                    loadRoom(targetRoom, targetX, targetY);
                    return this;
                });
                case "giang_duong_b1" -> ChapterTransitionState.createYear5FinalTransition(gsm, () -> {
                    loadRoom(targetRoom, targetX, targetY);
                    return this;
                });
                default -> null;
            };
            if (cutscene != null) {
                shownTransitions.add(targetRoom);
                pressedKeys.clear();
                gsm.setState(cutscene);
                return;
            }
        }
        loadRoom(targetRoom, targetX, targetY);
    }

    private boolean canEnterRoom(String targetRoom) {
        return switch (targetRoom) {
            case "cantin_d3" -> ch1aParabolCleared && collectedRelics.contains("relic_giay_bao");
            case "giang_duong_d3" -> ch1bD3Cleared;
            case "thu_vien_tqb" -> ch1bD3Cleared && collectedRelics.contains("relic_so_tay_tu_duy");
            case "phong_may_lab" -> ch2aTqbCleared && collectedRelics.contains("relic_ca_phe_tan");
            case "stadium_hust" -> ch2bLabCleared && collectedRelics.contains("relic_dong_code_3h");
            case "ktx_me_cung" -> ch3aStadiumCleared && collectedRelics.contains("relic_tin_nhan_chua_gui");
            case "khuon_vien_c1" -> ch3bKtxCleared && collectedRelics.contains("relic_guong_ky_uc");
            case "phong_nghien_cuu" -> ch4aC1Cleared && collectedRelics.contains("relic_ban_ve_c1");
            case "giang_duong_b1" -> ch4bResearchCleared && collectedRelics.contains("relic_nguyen_mau_c1");
            case "hanh_lang_tot_nghiep" -> ch5aB1Cleared && collectedRelics.contains("relic_bao_cao_do_an");
            default -> true;
        };
    }

    @Override
    public void update(double deltaTime) {
        animTime += deltaTime;
        storyBanner.update(deltaTime);
        dialogueBox.update(deltaTime);
        bossIntroBanner.update(deltaTime);

        if (promiseFlashTimer >= 0) {
            promiseFlashTimer += Math.max(0.0, deltaTime);
            if (promiseFlashTimer >= 1.15) {
                promiseFlashTimer = -1.0;
                pressedKeys.clear();
                gsm.setState(new OutroStoryState(gsm));
            }
            return;
        }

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

        checkRelicCollection();
        checkEnemyPreviewCollision();
    }

    private void checkRelicCollection() {
        if (currentRoom == null || !currentRoom.has("relic")) return;
        JsonNode relic = currentRoom.path("relic");
        String relicId = relic.path("id").asText();
        if (relicId.isEmpty() || collectedRelics.contains(relicId)) return;

        double rx = relic.path("x").asDouble();
        double ry = relic.path("y").asDouble();
        double playerCenterX = playerX + PLAYER_W * 0.5;
        double playerCenterY = playerY + PLAYER_H * 0.5;

        if (Math.abs(playerCenterX - (rx + 16)) < 38 && Math.abs(playerCenterY - (ry + 16)) < 46) {
            collectedRelics.add(relicId);
            String relicName = relic.path("name").asText("Ký ức");
            String monologue = relic.path("monologue").asText("");
            String roomId = currentRoom.path("id").asText("cantin_d3");
            updateRoomQuestSummary(roomId);
            statusMessage = "Đã thu thập [" + relicName + "]!";
            if (!monologue.isBlank()) {
                bossIntroBanner.showRelicMonologue(relicName, monologue);
            }
        }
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
                int dmg = ch2aTqbCleared ? 10 : 15;
                playerHp = Math.max(0, playerHp - dmg);
                if (playerHp <= 0) {
                    pressedKeys.clear();
                    String roomId = currentRoom.path("id").asText("cantin_d3");
                    String roomName = currentRoom.path("name").asText(getRoomDisplayName(roomId)).toUpperCase();
                    gsm.setState(new GameOverState(gsm, roomName, () -> new PlayingDemoState(gsm)));
                    return;
                }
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
            case "BossDaiSo" -> "Kẻ Gác Cổng • Đại Số";
            case "BossGiaiTich" -> "Áp Lực • Giải Tích";
            case "BossCTDLGT" -> "Vòng Lặp • CTDL & GT";
            case "DoubtBoss" -> "Bản Ngã Hoài Nghi (The Doubt)";
            case "PerfectionistBoss" -> "Kẻ Cầu Toàn (The Perfectionist)";
            case "ThesisBoss" -> "Cánh Cửa Tốt Nghiệp (ThesisBoss)";
            default -> type;
        };
    }

    private boolean isBossType(String type) {
        return "BossDaiSo".equals(type)
                || "BossGiaiTich".equals(type)
                || "BossCTDLGT".equals(type)
                || "DoubtBoss".equals(type)
                || "PerfectionistBoss".equals(type)
                || "ThesisBoss".equals(type);
    }

    private double getAnimatedEnemyX(String type, double baseX, int idx) {
        if ("DiemF".equals(type)) {
            return baseX + Math.sin(animTime * 2.4 + idx) * 60;
        } else if (isBossType(type)) {
            return baseX + Math.sin(animTime * 1.3 + idx) * 32;
        }
        return baseX + Math.sin(animTime * 1.8 + idx) * 45;
    }

    private double getAnimatedEnemyY(String type, double baseY, int idx) {
        if ("DiemF".equals(type)) {
            return baseY + Math.cos(animTime * 4.2 + idx) * 24;
        } else if (isBossType(type)) {
            return baseY + Math.sin(animTime * 2.5) * 6;
        }
        return baseY;
    }

    @Override
    public void render(GraphicsContext gc) {
        if (currentRoom == null) return;
        gc.setImageSmoothing(false);

        String roomId = currentRoom.path("id").asText("cantin_d3");
        boolean safeZone = currentRoom.path("safeZone").asBoolean(false);

        switch (roomId) {
            case "cong_parabol" -> HustWorldRenderer.renderParabolGateScene(gc, 640, 620, 265, 425, animTime, false);
            case "cantin_d3" -> HustWorldRenderer.renderCantinD3Scene(gc, animTime);
            case "giang_duong_d3" -> HustWorldRenderer.renderGiangDuongD3Scene(gc, animTime);
            case "thu_vien_tqb" -> HustWorldRenderer.renderTaQuangBuuScene(gc, animTime);
            case "phong_may_lab" -> HustWorldRenderer.renderComputerLabScene(gc, animTime);
            case "stadium_hust" -> HustWorldRenderer.renderStadiumScene(gc, animTime);
            case "ktx_me_cung" -> HustWorldRenderer.renderKtxMazeScene(gc, animTime);
            case "khuon_vien_c1" -> HustWorldRenderer.renderKhuonVienC1Scene(gc, animTime);
            case "phong_nghien_cuu" -> HustWorldRenderer.renderResearchHallScene(gc, animTime);
            case "giang_duong_b1" -> HustWorldRenderer.renderGiangDuongB1Scene(gc, animTime);
            case "hanh_lang_tot_nghiep" -> HustWorldRenderer.renderGraduationCorridorScene(gc, animTime);
            default -> HustWorldRenderer.renderParabolGateScene(gc, 640, 620, 265, 425, animTime, false);
        }

        renderThemedPlatforms(gc, roomId);
        renderRelic(gc, roomId);
        renderPortals(gc);
        renderNpcs(gc);
        renderEnemies(gc);
        if ("hanh_lang_tot_nghiep".equals(roomId)) {
            renderAge18PromiseGhost(gc);
        }

        if (!(invulnTimer > 0 && ((int) (animTime * 16) % 2 == 0))) {
            boolean isRunning = Math.abs(velocityX) > 25 && onGround;
            HustCharacterRenderer.render(gc, playerX, playerY, PLAYER_W, PLAYER_H,
                    facingDir, isRunning, onGround, animTime);
        }

        AmbientWeatherRenderer.render(gc, roomId, animTime, "hanh_lang_tot_nghiep".equals(roomId));

        if (promiseFlashTimer >= 0) {
            double flashAlpha = Math.min(1.0, promiseFlashTimer / 1.0);
            gc.setFill(Color.rgb(255, 251, 235, flashAlpha));
            gc.fillRect(0, 0, 1280, 720);
        }

        renderHudCard(gc, safeZone);
        storyBanner.render(gc);
        bossIntroBanner.render(gc);
        dialogueBox.render(gc);
    }

    private void renderAge18PromiseGhost(GraphicsContext gc) {
        double gx = 1068.0;
        double gy = 544.0 + Math.sin(animTime * 2.4) * 3.0;

        RadialGradient halo = new RadialGradient(0, 0, gx + 23, gy + 38, 130, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.rgb(254, 249, 195, 0.78)),
                new Stop(0.55, Color.rgb(250, 204, 21, 0.30)),
                new Stop(1.0, Color.TRANSPARENT));
        gc.setFill(halo);
        gc.fillOval(gx - 107, gy - 92, 260, 260);

        gc.save();
        gc.setGlobalAlpha(0.88);
        HustCharacterRenderer.render(gc, gx, gy, PLAYER_W, PLAYER_H, -1, false, true, animTime);
        gc.restore();

        boolean near = Math.abs(playerX - gx) < 115 && Math.abs(playerY - gy) < 115;
        double bubbleCenterX = Math.min(1050.0, gx + 23);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Color.rgb(15, 23, 42, 0.92));
        gc.fillRoundRect(bubbleCenterX - 210, gy - 72, 420, 56, 12, 12);
        gc.setStroke(Color.web("#FACC15"));
        gc.setLineWidth(1.8);
        gc.strokeRoundRect(bubbleCenterX - 210, gy - 72, 420, 56, 12, 12);

        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13.5));
        gc.setFill(Color.web("#FEF08A"));
        gc.fillText("Minh Khôi (18 tuổi): \"Chúng ta... đã làm được rồi phải không?\"", bubbleCenterX, gy - 48, 396);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12.5));
        gc.setFill(near ? Color.web("#4ADE80") : Color.web("#E2E8F0"));
        gc.fillText(near ? "★ NHẤN [E] ĐỂ HOÀN THÀNH LỜI HỨA 5 NĂM ★" : "Bước tới Cánh Cửa Tốt Nghiệp...", bubbleCenterX, gy - 26, 396);
    }

    private void renderThemedPlatforms(GraphicsContext gc, String roomId) {
        for (JsonNode plat : currentRoom.path("platforms")) {
            double px = plat.path("x").asDouble();
            double py = plat.path("y").asDouble();
            double pw = plat.path("width").asDouble();
            double ph = plat.path("height").asDouble();

            if (py >= 600) {
                renderPixelGroundFloor(gc, px, py, pw, ph, roomId);
            } else {
                renderPixelArtPlatform(gc, px, py, pw, ph, roomId);
            }
        }
    }

    private void renderPixelGroundFloor(GraphicsContext gc, double px, double py, double pw, double ph, String roomId) {
        if ("stadium_hust".equals(roomId)) {
            gc.setFill(Color.web("#E2E8F0"));
            gc.fillRect(px, py, pw, P * 2);
            gc.setFill(Color.web("#DC2626"));
            for (double kx = px; kx < px + pw; kx += P * 16) {
                gc.fillRect(kx, py, P * 8, P * 2);
            }

            gc.setFill(Color.web("#475569"));
            gc.fillRect(px, py + P * 2, pw, ph - P * 2);

            gc.setFill(Color.rgb(248, 250, 252, 0.85));
            gc.fillRect(px, py + P * 8, pw, P);
            gc.fillRect(px, py + P * 15, pw, P);
            gc.fillRect(px, py + P * 22, pw, P);

            gc.setTextAlign(TextAlignment.LEFT);
            gc.setFill(Color.rgb(255, 255, 255, 0.45));
            gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
            gc.fillText("LÀN 1", px + 145, py + 26);
            gc.fillText("LÀN 2", px + 135, py + 55);
            gc.fillText("LÀN 3", px + 125, py + 85);
        } else if ("hanh_lang_tot_nghiep".equals(roomId)) {
            // Thảm đỏ viền vàng lễ tốt nghiệp
            gc.setFill(Color.web("#FACC15"));
            gc.fillRect(px, py, pw, P * 2);
            gc.setFill(Color.web("#991B1B"));
            gc.fillRect(px, py + P * 2, pw, ph - P * 2);
            gc.setFill(Color.web("#FDE047"));
            gc.fillRect(px, py + P * 5, pw, P);
            gc.fillRect(px, py + P * 20, pw, P);
        } else if ("cantin_d3".equals(roomId)) {
            gc.setFill(Color.web("#D97706"));
            gc.fillRect(px, py, pw, P * 2);
            gc.setFill(Color.web("#451A03"));
            gc.fillRect(px, py + P * 2, pw, ph - P * 2);

            gc.setFill(Color.web("#78350F"));
            for (double gx = px; gx < px + pw; gx += P * 16) {
                gc.fillRect(gx, py + P * 3, P * 14, P * 6);
                gc.fillRect(gx + P * 8, py + P * 11, P * 14, P * 6);
            }
        } else {
            gc.setFill(Color.web("#CBD5E1"));
            gc.fillRect(px, py, pw, P);
            gc.setFill(Color.web("#94A3B8"));
            gc.fillRect(px, py + P, pw, P);
            gc.setFill(Color.web("#475569"));
            gc.fillRect(px, py + P * 2, pw, ph - P * 2);

            gc.setFill(Color.web("#334155"));
            for (double gx = px; gx < px + pw; gx += P * 14) {
                gc.fillRect(gx, py + P * 2, P, ph - P * 2);
            }
            gc.setFill(Color.web("#334155"));
            gc.fillRect(px, py + P * 9, pw, P);
            gc.fillRect(px, py + P * 17, pw, P);
        }
    }

    // =========================================================================
    // BỆ NHẢY PIXEL ART ĐỒNG BỘ BỐI CẢNH TỪNG MAP (LƯỚI 2x2 PX + CACHE)
    // =========================================================================
    private void renderPixelArtPlatform(GraphicsContext gc, double rawX, double rawY, double rawW, double rawH, String roomId) {
        double x = Math.round(rawX / P) * P;
        double y = Math.round(rawY / P) * P;
        double w = Math.max(P * 12, Math.round(rawW / P) * P);

        final int pxScale = 2; // 1 art pixel = 2x2 px màn hình
        int artW = (int) Math.round(w / pxScale);
        int artH = 15; // 30px chiều dày bệ, mặt trên giữ đúng tọa độ y của hitbox

        String theme = switch (roomId) {
            case "cantin_d3" -> "cantin";
            case "cong_parabol" -> "parabol";
            case "thu_vien_tqb" -> "tqb";
            case "stadium_hust" -> "stadium";
            default -> "building_b1";
        };

        String cacheKey = theme + "_" + artW + "x" + artH;
        WritableImage sprite = PLATFORM_SPRITE_CACHE.computeIfAbsent(cacheKey, k -> buildPlatformSprite(theme, artW, artH));

        boolean prevSmooth = gc.isImageSmoothing();
        gc.setImageSmoothing(false);
        gc.drawImage(sprite, x, y, artW * pxScale, artH * pxScale);
        gc.setImageSmoothing(prevSmooth);
    }

    private WritableImage buildPlatformSprite(String theme, int w, int h) {
        WritableImage img = new WritableImage(w, h);
        PixelWriter pw = img.getPixelWriter();

        switch (theme) {
            case "cantin" -> buildCantinD3PlatformSprite(pw, w, h);
            case "parabol" -> buildParabolGatePlatformSprite(pw, w, h);
            case "tqb" -> buildLibraryTqbPlatformSprite(pw, w, h);
            case "stadium" -> buildStadiumPlatformSprite(pw, w, h);
            default -> buildBuildingB1PlatformSprite(pw, w, h);
        }
        return img;
    }

    // 1. Căn tin D3: Mặt bàn inox sáng có vệt phản quang + thân quầy ốp gỗ nâu ấm + ke thép đỡ góc
    private void buildCantinD3PlatformSprite(PixelWriter pw, int w, int h) {
        Color outline    = Color.web("#14110F");
        Color steelTop   = Color.web("#F8FAFC");
        Color steelMid   = Color.web("#CBD5E1");
        Color steelDark  = Color.web("#64748B");
        Color woodLight  = Color.web("#B45309");
        Color woodMid    = Color.web("#92400E");
        Color woodDark   = Color.web("#5C240C");
        Color bracket    = Color.web("#334155");

        int deckH = 5;
        int bodyH = Math.max(6, h - deckH - 3);

        // Mặt bàn inox trên cùng
        sprRect(pw, w, h, 1, 0, w - 2, 1, outline);
        sprRect(pw, w, h, 0, 1, w, deckH, outline);
        sprRect(pw, w, h, 1, 1, w - 2, 1, steelTop);
        sprRect(pw, w, h, 1, 2, w - 2, 2, steelMid);
        sprRect(pw, w, h, 1, 4, w - 2, 1, steelDark);

        // Vệt phản quang chéo trên mặt inox
        for (int x = 6; x < w - 8; x += 22) {
            sprPixel(pw, w, h, x, 1, Color.WHITE);
            sprPixel(pw, w, h, x + 1, 1, Color.WHITE);
            sprPixel(pw, w, h, x + 1, 2, steelTop);
            sprPixel(pw, w, h, x + 2, 3, steelTop);
        }

        // Thân quầy gỗ căn tin
        int bodyY = deckH + 1;
        sprRect(pw, w, h, 2, bodyY, w - 4, bodyH, outline);
        sprRect(pw, w, h, 3, bodyY, w - 6, bodyH - 1, woodMid);
        sprRect(pw, w, h, 3, bodyY, w - 6, 1, woodDark);

        // Các ô pano gỗ chia nhịp
        for (int x = 6; x < w - 10; x += 14) {
            int panelW = Math.min(10, w - 6 - x);
            if (panelW >= 5) {
                sprRect(pw, w, h, x, bodyY + 2, panelW, Math.max(2, bodyH - 4), woodLight);
                sprRect(pw, w, h, x, bodyY + Math.max(2, bodyH - 3), panelW, 1, woodDark);
            }
        }

        // Ke thép đỡ góc trái & phải
        int footY = bodyY + bodyH;
        drawCornerBracket(pw, w, h, 4, footY, bracket, steelDark);
        drawCornerBracket(pw, w, h, w - 9, footY, bracket, steelDark);
    }

    // 2. Cổng Parabol: Bệ đá trắng trụ cổng + dải phù hiệu đỏ Bách Khoa + rêu xanh
    private void buildParabolGatePlatformSprite(PixelWriter pw, int w, int h) {
        Color outline     = Color.web("#18202C");
        Color stoneLight  = Color.web("#F8FAFC");
        Color stoneMid    = Color.web("#E2E8F0");
        Color stoneShade  = Color.web("#94A3B8");
        Color stoneDeep   = Color.web("#64748B");
        Color hustRed     = Color.web("#DC2626");
        Color hustRedDark = Color.web("#991B1B");
        Color goldAccent  = Color.web("#FACC15");
        Color mossDark    = Color.web("#15803D");
        Color mossLight   = Color.web("#4ADE80");

        int deckH = 5;
        int bodyH = Math.max(6, h - deckH - 3);

        // Mặt đá trắng vát góc
        sprRect(pw, w, h, 1, 0, w - 2, 1, outline);
        sprRect(pw, w, h, 0, 1, w, deckH, outline);
        sprRect(pw, w, h, 2, 1, w - 4, 1, stoneLight);
        sprRect(pw, w, h, 1, 2, w - 2, 2, stoneMid);
        sprRect(pw, w, h, 1, 4, w - 2, 1, stoneShade);

        // Thân đá & dải phù hiệu đỏ Bách Khoa
        int bodyY = deckH + 1;
        sprRect(pw, w, h, 2, bodyY, w - 4, bodyH, outline);
        sprRect(pw, w, h, 3, bodyY, w - 6, bodyH - 1, stoneShade);

        int bandH = Math.max(3, bodyH - 3);
        sprRect(pw, w, h, 4, bodyY + 1, w - 8, bandH, hustRed);
        sprRect(pw, w, h, 4, bodyY + bandH, w - 8, 1, hustRedDark);

        // Trụ đá chia nhịp & đinh tán vàng đồng bộ kiến trúc Cổng Parabol
        for (int x = 10; x < w - 10; x += 16) {
            sprRect(pw, w, h, x, bodyY, 3, bodyH - 1, stoneMid);
            sprPixel(pw, w, h, x + 2, bodyY + 1, stoneDeep);
            if (x + 8 < w - 8) {
                sprPixel(pw, w, h, x + 8, bodyY + 2, goldAccent);
            }
        }

        // Chân đá vát đáy
        int footY = bodyY + bodyH;
        sprRect(pw, w, h, 5, footY, w - 10, 2, outline);
        sprRect(pw, w, h, 6, footY, w - 12, 1, stoneDeep);

        // Điểm lá/rêu xanh ở mép bệ hòa với hàng cây xanh sau Cổng Parabol
        sprPixel(pw, w, h, 2, 1, mossLight);
        sprPixel(pw, w, h, 3, 1, mossDark);
        sprPixel(pw, w, h, 2, 2, mossDark);
        sprPixel(pw, w, h, w - 4, 1, mossLight);
        sprPixel(pw, w, h, w - 3, 2, mossDark);
    }

    // 3. Thư viện Tạ Quang Bửu: Bệ đá trắng + lam nhôm + gáy sách thư viện + đèn hắt sáng
    private void buildLibraryTqbPlatformSprite(PixelWriter pw, int w, int h) {
        Color outline    = Color.web("#0F172A");
        Color whiteTop   = Color.web("#FFFFFF");
        Color whiteMid   = Color.web("#E2E8F0");
        Color alumDark   = Color.web("#475569");
        Color shelfBack  = Color.web("#1E293B");
        Color ledCyan    = Color.web("#7DD3FC");
        Color[] bookColors = new Color[]{
                Color.web("#EF4444"),
                Color.web("#38BDF8"),
                Color.web("#FACC15"),
                Color.web("#34D399"),
                Color.web("#F97316")
        };

        int deckH = 5;
        int bodyH = Math.max(6, h - deckH - 3);

        // Mặt đá trắng Tạ Quang Bửu
        sprRect(pw, w, h, 1, 0, w - 2, 1, outline);
        sprRect(pw, w, h, 0, 1, w, deckH, outline);
        sprRect(pw, w, h, 1, 1, w - 2, 2, whiteTop);
        sprRect(pw, w, h, 1, 3, w - 2, 2, whiteMid);

        // Khoang kệ sách âm tường & lam nhôm
        int bodyY = deckH + 1;
        sprRect(pw, w, h, 2, bodyY, w - 4, bodyH, outline);
        sprRect(pw, w, h, 3, bodyY, w - 6, bodyH - 1, shelfBack);

        int idx = 0;
        for (int x = 5; x < w - 7; x += 3) {
            if ((x - 5) % 15 == 0) {
                sprRect(pw, w, h, x, bodyY, 2, bodyH - 1, whiteMid);
            } else {
                Color bc = bookColors[idx % bookColors.length];
                int bookTop = bodyY + (idx % 2);
                sprRect(pw, w, h, x, bookTop, 2, Math.max(2, bodyH - 1 - (idx % 2)), bc);
                idx++;
            }
        }

        // Dải đèn hắt sáng dưới gầm kệ
        int footY = bodyY + bodyH;
        sprRect(pw, w, h, 4, footY, w - 8, 2, outline);
        sprRect(pw, w, h, 5, footY, w - 10, 1, ledCyan);
        sprPixel(pw, w, h, 3, footY, alumDark);
        sprPixel(pw, w, h, w - 4, footY, alumDark);
    }

    // 4. Sân vận động Bách Khoa: Bờ bê tông vạch trắng + đường piste đỏ gạch + khung giàn thép
    private void buildStadiumPlatformSprite(PixelWriter pw, int w, int h) {
        Color outline    = Color.web("#111827");
        Color curbTop    = Color.web("#F8FAFC");
        Color curbMid    = Color.web("#CBD5E1");
        Color trackRed   = Color.web("#B91C1C");
        Color trackDark  = Color.web("#7F1D1D");
        Color steelFrame = Color.web("#475569");
        Color steelLight = Color.web("#94A3B8");

        int deckH = 5;
        int bodyH = Math.max(6, h - deckH - 3);

        // Bờ bê tông sơn trắng & đường piste đỏ gạch
        sprRect(pw, w, h, 1, 0, w - 2, 1, outline);
        sprRect(pw, w, h, 0, 1, w, deckH, outline);
        sprRect(pw, w, h, 1, 1, w - 2, 1, curbTop);
        sprRect(pw, w, h, 1, 2, w - 2, 1, curbMid);
        sprRect(pw, w, h, 1, 3, w - 2, 2, trackRed);

        // Vạch chia làn chạy màu trắng đứt đoạn
        for (int x = 5; x < w - 7; x += 10) {
            sprRect(pw, w, h, x, 3, 5, 1, curbTop);
        }

        // Khung giàn thép khán đài / cột đèn pha bên dưới
        int bodyY = deckH + 1;
        sprRect(pw, w, h, 2, bodyY, w - 4, bodyH, outline);
        sprRect(pw, w, h, 3, bodyY, w - 6, bodyH - 1, trackDark);

        int step = Math.max(8, bodyH + 2);
        for (int x = 3; x < w - 4; x += step) {
            sprRect(pw, w, h, x, bodyY, 2, bodyH - 1, steelFrame);
            for (int d = 0; d < bodyH - 1 && x + d + 2 < w - 3; d++) {
                sprPixel(pw, w, h, x + d + 1, bodyY + d, steelLight);
                sprPixel(pw, w, h, x + d + 1, bodyY + (bodyH - 2 - d), steelFrame);
            }
        }

        int footY = bodyY + bodyH;
        drawCornerBracket(pw, w, h, 5, footY, steelFrame, steelLight);
        drawCornerBracket(pw, w, h, w - 10, footY, steelFrame, steelLight);
    }

    // 5. Tòa nhà B1: Bệ hành lang trắng kem + tường gạch đỏ xếp so le + trụ cột trắng
    private void buildBuildingB1PlatformSprite(PixelWriter pw, int w, int h) {
        Color outline     = Color.web("#1C1917");
        Color ledgeLight  = Color.web("#FFFBEB");
        Color ledgeMid    = Color.web("#E7E5E4");
        Color mortar      = Color.web("#D6D3D1");
        Color brickLight  = Color.web("#DC2626");
        Color brickMid    = Color.web("#B91C1C");
        Color brickDark   = Color.web("#7F1D1D");

        int deckH = 5;
        int bodyH = Math.max(6, h - deckH - 3);

        // Mặt đá hành lang trắng kem
        sprRect(pw, w, h, 1, 0, w - 2, 1, outline);
        sprRect(pw, w, h, 0, 1, w, deckH, outline);
        sprRect(pw, w, h, 1, 1, w - 2, 2, ledgeLight);
        sprRect(pw, w, h, 1, 3, w - 2, 2, ledgeMid);

        // Tường gạch đỏ xếp so le
        int bodyY = deckH + 1;
        sprRect(pw, w, h, 2, bodyY, w - 4, bodyH, outline);
        sprRect(pw, w, h, 3, bodyY, w - 6, bodyH - 1, mortar);

        int row = 0;
        for (int py = bodyY; py < bodyY + bodyH - 1; py += 3) {
            int rowH = Math.min(2, bodyY + bodyH - 1 - py);
            int offset = (row % 2 == 0) ? 0 : 4;
            for (int px = 3 + offset; px < w - 3; px += 8) {
                int bw = Math.min(7, w - 3 - px);
                if (bw > 0 && rowH > 0) {
                    sprRect(pw, w, h, px, py, bw, 1, (row % 2 == 0) ? brickLight : brickMid);
                    if (rowH > 1) {
                        sprRect(pw, w, h, px, py + 1, bw, 1, brickDark);
                    }
                }
            }
            row++;
        }

        // Trụ cột trắng đỡ bệ hành lang B1
        for (int x = 8; x < w - 9; x += 18) {
            sprRect(pw, w, h, x, bodyY, 3, bodyH - 1, ledgeLight);
            sprRect(pw, w, h, x + 2, bodyY, 1, bodyH - 1, ledgeMid);
        }

        int footY = bodyY + bodyH;
        sprRect(pw, w, h, 5, footY, w - 10, 2, outline);
        sprRect(pw, w, h, 6, footY, w - 12, 1, ledgeMid);
    }

    private void drawCornerBracket(
            PixelWriter pw, int maxW, int maxH, int x, int y, Color mainColor, Color highlight) {
        Color outline = Color.web("#0F172A");
        sprRect(pw, maxW, maxH, x, y, 5, 2, outline);
        sprRect(pw, maxW, maxH, x + 1, y, 3, 1, highlight);
        sprRect(pw, maxW, maxH, x + 1, y + 1, 3, 1, mainColor);
    }

    private void sprRect(PixelWriter pw, int maxW, int maxH, int x, int y, int w, int h, Color c) {
        int x0 = Math.max(0, x);
        int y0 = Math.max(0, y);
        int x1 = Math.min(maxW, x + w);
        int y1 = Math.min(maxH, y + h);
        for (int py = y0; py < y1; py++) {
            for (int px = x0; px < x1; px++) {
                pw.setColor(px, py, c);
            }
        }
    }

    private void sprPixel(PixelWriter pw, int maxW, int maxH, int x, int y, Color c) {
        if (x >= 0 && y >= 0 && x < maxW && y < maxH) {
            pw.setColor(x, y, c);
        }
    }

    private void renderRelic(GraphicsContext gc, String roomId) {
        if (currentRoom == null || !currentRoom.has("relic")) return;
        JsonNode relic = currentRoom.path("relic");
        String relicId = relic.path("id").asText();
        if (relicId.isEmpty() || collectedRelics.contains(relicId)) return;

        double rx = Math.round(relic.path("x").asDouble() / P) * P;
        double bob = Math.round(Math.sin(animTime * 4.2) * 1.5) * P;
        double ry = Math.round(relic.path("y").asDouble() / P) * P + bob;
        String relicName = relic.path("name").asText("Manh mối");

        gc.setFill(Color.rgb(250, 204, 21, 0.25));
        gc.fillRect(rx - P * 2, ry - P * 2, P * 12, P * 12);

        gc.setFill(Color.web("#090D16"));
        gc.fillRect(rx, ry, P * 8, P * 8);
        gc.setFill(Color.web("#FACC15"));
        gc.fillRect(rx + P, ry + P, P * 6, P * 6);

        if ("cantin_d3".equals(roomId)) {
            gc.setFill(Color.web("#1E293B"));
            gc.fillRect(rx + P * 2, ry + P * 3, P * 3, P * 2);
            gc.setFill(Color.WHITE);
            gc.fillRect(rx + P * 5, ry + P * 2, P, P * 4);
        } else if ("cong_parabol".equals(roomId)) {
            gc.setFill(Color.web("#DC2626"));
            gc.fillRect(rx + P * 2, ry + P * 2, P * 4, P * 4);
            gc.setFill(Color.WHITE);
            gc.fillRect(rx + P * 3, ry + P * 3, P * 2, P * 2);
        } else {
            gc.setFill(Color.web("#0284C7"));
            gc.fillRect(rx + P * 2, ry + P * 2, P * 4, P * 4);
            gc.setFill(Color.web("#FEF08A"));
            gc.fillRect(rx + P * 2, ry + P * 3, P * 4, P);
        }

        String tag = "★ " + relicName;
        double tagW = Math.max(136, tag.length() * 7.2 + 20);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Color.rgb(15, 23, 42, 0.92));
        gc.fillRect(rx + 16 - tagW * 0.5, ry - 30, tagW, 22);
        gc.setStroke(Color.web("#FACC15"));
        gc.setLineWidth(1.5);
        gc.strokeRect(rx + 16 - tagW * 0.5, ry - 30, tagW, 22);

        gc.setFill(Color.web("#FEF08A"));
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11.5));
        gc.fillText(tag, rx + 16, ry - 15);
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

            if ("npc_sv_tinh_nguyen".equals(id) || "npc_tuan_parabol".equals(id) || "npc_tuan_linh_c1".equals(id) || "npc_tuan_grad".equals(id)) {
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
            } else if ("npc_thu_thu".equals(id) || "npc_linh_tqb".equals(id) || "npc_linh_grad".equals(id)) {
                gc.setFill(Color.web("#6D28D9"));
                gc.fillRoundRect(nx + 7, bodyY, 36, 36, 10, 10);
                gc.setFill(Color.web("#DDD6FE"));
                gc.fillPolygon(new double[]{nx + 21, nx + 29, nx + 25}, new double[]{bodyY, bodyY, bodyY + 10}, 3);
                gc.setFill(Color.web("#B45309"));
                gc.fillRoundRect(nx + 31, bodyY + 10, 15, 19, 3, 3);
                gc.setFill(Color.web("#FEF08A"));
                gc.fillRect(nx + 33, bodyY + 12, 11, 15);
            } else if ("npc_co_van_b1".equals(id) || "npc_thay_huong_dan".equals(id) || "npc_thay_grad".equals(id)) {
                gc.setFill(Color.web("#1E3A8A"));
                gc.fillRoundRect(nx + 7, bodyY, 36, 34, 10, 10);
                gc.setFill(Color.web("#F8FAFC"));
                gc.fillPolygon(new double[]{nx + 20, nx + 30, nx + 25}, new double[]{bodyY, bodyY, bodyY + 12}, 3);
                gc.setFill(Color.web("#DC2626"));
                gc.fillRect(nx + 23.5, bodyY + 5, 3, 13);
                gc.setFill(Color.web("#FACC15"));
                gc.fillRoundRect(nx + 32, bodyY + 11, 13, 17, 3, 3);
            } else if ("npc_nam_d3".equals(id) || "npc_nam_lab".equals(id) || "npc_nam_ktx".equals(id) || "npc_nam_grad".equals(id)) {
                gc.setFill(Color.web("#0F766E"));
                gc.fillRoundRect(nx + 7, bodyY, 36, 32, 10, 10);
                gc.setFill(Color.web("#CCFBF1"));
                gc.fillRect(nx + 18, bodyY + 4, 14, 4);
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

            String dialogueId = npc.path("dialogueId").asText("");
            String npcKey = id.isBlank() ? dialogueId : id;
            boolean alreadyTalked = talkedNpcs.contains(npcKey);
            boolean near = Math.abs(playerX - nx) < 115 && Math.abs(playerY - ny) < 115;
            String baseName = npc.path("name").asText();
            String npcName;
            Color borderColor;
            Color textColor;
            if (alreadyTalked) {
                boolean isHealStation = "npc_co_ban_com".equals(id);
                npcName = "✔ " + baseName + (near && isHealStation ? " [E Hồi HP]" : "");
                borderColor = near && isHealStation ? Color.web("#4ADE80") : Color.web("#334155");
                textColor = near && isHealStation ? Color.web("#4ADE80") : Color.web("#94A3B8");
            } else {
                npcName = baseName + (near ? " [E]" : "");
                borderColor = near ? Color.web("#FBBF24") : Color.web("#475569");
                textColor = near ? Color.web("#FBBF24") : Color.WHITE;
            }
            double tagW = Math.max(150, npcName.length() * 7.2 + 24);
            gc.setFill(Color.rgb(15, 23, 42, 0.90));
            gc.fillRoundRect(nx + 25 - tagW * 0.5, ny - 34, tagW, 24, 8, 8);
            gc.setStroke(borderColor);
            gc.setLineWidth(1.2);
            gc.strokeRoundRect(nx + 25 - tagW * 0.5, ny - 34, tagW, 24, 8, 8);

            gc.setFill(textColor);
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
            } else if (isBossType(type)) {
                double pulse = 1.0 + 0.07 * Math.sin(animTime * 4.0);
                Color topColor;
                Color botColor;
                Color auraRgb;
                String shortTag;
                switch (type) {
                    case "BossDaiSo" -> {
                        topColor = Color.web("#B91C1C");
                        botColor = Color.web("#450A0A");
                        auraRgb = Color.rgb(239, 68, 68, 0.50);
                        shortTag = "ĐẠI SỐ";
                    }
                    case "BossGiaiTich" -> {
                        topColor = Color.web("#0284C7");
                        botColor = Color.web("#0C4A6E");
                        auraRgb = Color.rgb(56, 189, 248, 0.50);
                        shortTag = "GIẢI TÍCH";
                    }
                    case "DoubtBoss" -> {
                        topColor = Color.web("#312E81");
                        botColor = Color.web("#090717");
                        auraRgb = Color.rgb(192, 132, 252, 0.58);
                        shortTag = "THE DOUBT";
                    }
                    case "PerfectionistBoss" -> {
                        topColor = Color.web("#0D9488");
                        botColor = Color.web("#134E4A");
                        auraRgb = Color.rgb(45, 212, 191, 0.52);
                        shortTag = "CẦU TOÀN";
                    }
                    case "ThesisBoss" -> {
                        topColor = Color.web("#D97706");
                        botColor = Color.web("#7F1D1D");
                        auraRgb = Color.rgb(250, 204, 21, 0.55);
                        shortTag = "ĐỒ ÁN";
                    }
                    default -> {
                        topColor = Color.web("#6D28D9");
                        botColor = Color.web("#2E1065");
                        auraRgb = Color.rgb(168, 85, 247, 0.55);
                        shortTag = "CTDL&GT";
                    }
                }
                RadialGradient bossAura = new RadialGradient(0, 0, ex + 23, ey + 10, 66 * pulse, false, CycleMethod.NO_CYCLE,
                        new Stop(0.0, auraRgb),
                        new Stop(0.6, auraRgb.deriveColor(0, 1.0, 0.6, 0.45)),
                        new Stop(1.0, Color.TRANSPARENT));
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
                        new Stop(0.0, topColor),
                        new Stop(1.0, botColor));
                gc.setFill(bossGrad);
                gc.fillRoundRect(ex - 14, ey - 26, 74, 72, 16, 16);
                gc.setStroke(Color.web("#FBBF24"));
                gc.setLineWidth(2.6);
                gc.strokeRoundRect(ex - 14, ey - 26, 74, 72, 16, 16);

                gc.setFill(Color.web("#FDE68A"));
                gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
                gc.fillText("BOSS", ex + 23, ey + 6);
                gc.setFill(Color.WHITE);
                gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12.5));
                gc.fillText(shortTag, ex + 23, ey + 24);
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
            double tagY = isBossType(type) ? ey - 64 : ey - 30;
            gc.setFill(Color.rgb(15, 23, 42, 0.90));
            gc.fillRoundRect(ex + 23 - tagW * 0.5, tagY, tagW, 20, 6, 6);
            gc.setFill(isBossType(type) ? Color.web("#FDE68A") : Color.web("#FCA5A5"));
            gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11.5));
            gc.fillText(label, ex + 23, tagY + 14);
            idx++;
        }
    }

    private void renderHudCard(GraphicsContext gc, boolean safeZone) {
        gc.setFill(Color.rgb(15, 23, 42, 0.90));
        gc.fillRoundRect(24, 20, 740, 98, 14, 14);
        gc.setStroke(graduationReached ? Color.web("#22C55E") : Color.web("#B82925"));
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

        gc.setFill(graduationReached ? Color.web("#4ADE80") : Color.web("#FBBF24"));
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