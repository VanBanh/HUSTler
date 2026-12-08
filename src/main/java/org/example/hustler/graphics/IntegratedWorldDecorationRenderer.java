package org.example.hustler.graphics;

import com.fasterxml.jackson.databind.JsonNode;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.ArcType;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Bộ vẽ các thành phần bối cảnh tương tác trong màn chơi tích hợp:
 * bệ nhảy theo chủ đề 11 map Bách Khoa, mặt sàn, vật phẩm ký ức (Memory Relics),
 * cổng dịch chuyển ma thuật, NPC cốt truyện (kết hợp sprite Thầy Hướng Dẫn TV4) và hình bóng tuổi 18.
 */
public final class IntegratedWorldDecorationRenderer {

    private static final double P = 4.0;
    private static final Font TAG_FONT = Font.font("Segoe UI", FontWeight.BOLD, 12);
    private static final Font SMALL_TAG_FONT = Font.font("Segoe UI", FontWeight.BOLD, 11.5);

    private IntegratedWorldDecorationRenderer() {
    }

    public static void renderRoomBackground(GraphicsContext gc, String roomId, double animTime) {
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
    }

    public static void renderPlatforms(GraphicsContext gc, JsonNode currentRoom, String roomId) {
        if (gc == null || currentRoom == null) {
            return;
        }
        for (JsonNode plat : currentRoom.path("platforms")) {
            double px = plat.path("x").asDouble();
            double py = plat.path("y").asDouble();
            double pw = plat.path("width").asDouble();
            double ph = plat.path("height").asDouble();
            if (py >= 600.0) {
                renderGroundFloor(gc, px, py, pw, ph, roomId);
            } else {
                renderThemedPlatform(gc, px, py, pw, Math.max(24.0, ph), roomId);
            }
        }
    }

    private static void renderGroundFloor(GraphicsContext gc, double px, double py, double pw, double ph, String roomId) {
        if ("stadium_hust".equals(roomId)) {
            gc.setFill(Color.web("#E2E8F0"));
            gc.fillRect(px, py, pw, P * 2);
            gc.setFill(Color.web("#DC2626"));
            for (double kx = px; kx < px + pw; kx += P * 16) {
                gc.fillRect(kx, py, P * 8, P * 2);
            }
            gc.setFill(Color.web("#475569"));
            gc.fillRect(px, py + P * 2, pw, ph - P * 2);
            gc.setFill(Color.rgb(248, 250, 252, 0.80));
            gc.fillRect(px, py + P * 8, pw, P);
            gc.fillRect(px, py + P * 15, pw, P);
        } else if ("hanh_lang_tot_nghiep".equals(roomId)) {
            gc.setFill(Color.web("#FACC15"));
            gc.fillRect(px, py, pw, P * 2);
            gc.setFill(Color.web("#991B1B"));
            gc.fillRect(px, py + P * 2, pw, ph - P * 2);
            gc.setFill(Color.web("#FDE047"));
            gc.fillRect(px, py + P * 6, pw, P);
            gc.fillRect(px, py + P * 18, pw, P);
        } else if ("cantin_d3".equals(roomId)) {
            gc.setFill(Color.web("#D97706"));
            gc.fillRect(px, py, pw, P * 2);
            gc.setFill(Color.web("#451A03"));
            gc.fillRect(px, py + P * 2, pw, ph - P * 2);
            gc.setFill(Color.web("#78350F"));
            for (double gx = px; gx < px + pw; gx += P * 16) {
                gc.fillRect(gx, py + P * 3, P * 14, P * 6);
            }
        } else if ("giang_duong_d3".equals(roomId)) {
            // Bục giảng bê tông kem-xám & viền gỗ giảng đường D3 Bách Khoa
            gc.setFill(Color.web("#E2DDD2"));
            gc.fillRect(px, py, pw, P * 2);
            gc.setFill(Color.web("#7C7468"));
            gc.fillRect(px, py + P * 2, pw, P);
            gc.setFill(Color.web("#5B544A"));
            gc.fillRect(px, py + P * 3, pw, ph - P * 3);
            gc.setFill(Color.web("#474139"));
            for (double gx = px; gx < px + pw; gx += P * 18) {
                gc.fillRect(gx, py + P * 3, P, ph - P * 3);
            }
        } else if ("phong_may_lab".equals(roomId) || "ktx_me_cung".equals(roomId)) {
            gc.setFill(Color.web("#38BDF8"));
            gc.fillRect(px, py, pw, P);
            gc.setFill(Color.web("#1E293B"));
            gc.fillRect(px, py + P, pw, ph - P);
            gc.setFill(Color.web("#0F172A"));
            for (double gx = px; gx < px + pw; gx += P * 16) {
                gc.fillRect(gx, py + P * 2, P, ph - P * 2);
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
        }
    }

    private static void renderThemedPlatform(GraphicsContext gc, double x, double y, double w, double h, String roomId) {
        Color topColor;
        Color bodyTop;
        Color bodyBot;
        Color accent;
        switch (roomId) {
            case "cantin_d3" -> {
                topColor = Color.web("#F8FAFC");
                bodyTop = Color.web("#B45309");
                bodyBot = Color.web("#78350F");
                accent = Color.web("#FDE68A");
            }
            case "giang_duong_d3" -> {
                topColor = Color.web("#F1F5F9");
                bodyTop = Color.web("#1F5C48");
                bodyBot = Color.web("#133A2E");
                accent = Color.web("#FDE68A");
            }
            case "cong_parabol", "khuon_vien_c1" -> {
                topColor = Color.web("#F8FAFC");
                bodyTop = Color.web("#DC2626");
                bodyBot = Color.web("#7F1D1D");
                accent = Color.web("#FACC15");
            }
            case "thu_vien_tqb", "phong_nghien_cuu" -> {
                topColor = Color.web("#F1F5F9");
                bodyTop = Color.web("#334155");
                bodyBot = Color.web("#0F172A");
                accent = Color.web("#38BDF8");
            }
            case "phong_may_lab", "ktx_me_cung" -> {
                topColor = Color.web("#7DD3FC");
                bodyTop = Color.web("#1E1B4B");
                bodyBot = Color.web("#0F172A");
                accent = Color.web("#C084FC");
            }
            case "stadium_hust" -> {
                topColor = Color.web("#F8FAFC");
                bodyTop = Color.web("#B91C1C");
                bodyBot = Color.web("#450A0A");
                accent = Color.web("#CBD5E1");
            }
            default -> {
                topColor = Color.web("#FEF3C7");
                bodyTop = Color.web("#B91C1C");
                bodyBot = Color.web("#7F1D1D");
                accent = Color.web("#FACC15");
            }
        }

        // Đổ bóng mềm dưới bệ
        gc.setFill(Color.rgb(9, 13, 22, 0.35));
        gc.fillRoundRect(x + 3, y + 6, w, h, 6, 6);

        // Thân bệ gradient sắc nét
        LinearGradient bodyGrad = new LinearGradient(0, y, 0, y + h, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, bodyTop), new Stop(1.0, bodyBot));
        gc.setFill(bodyGrad);
        gc.fillRoundRect(x, y, w, h, 5, 5);

        // Mặt bệ sáng giúp nhận diện rõ điểm đáp khi nhảy/tụt bục
        gc.setFill(topColor);
        gc.fillRoundRect(x + 1, y, w - 2, 7, 4, 4);

        // Đường nhấn phát sáng
        gc.setFill(accent);
        gc.fillRect(x + 8, y + h - 4, w - 16, 2);

        gc.setStroke(Color.web("#0F172A"));
        gc.setLineWidth(1.6);
        gc.strokeRoundRect(x, y, w, h, 5, 5);
    }

    public static void renderRelic(GraphicsContext gc, JsonNode currentRoom, Set<String> collectedRelics,
                                   String roomId, double animTime) {
        if (gc == null || currentRoom == null || !currentRoom.has("relic")) {
            return;
        }
        JsonNode relic = currentRoom.path("relic");
        String relicId = relic.path("id").asText();
        if (relicId.isEmpty() || collectedRelics.contains(relicId)) {
            return;
        }

        double rx = Math.round(relic.path("x").asDouble() / P) * P;
        double bob = Math.sin(animTime * 4.2) * 5.0;
        double ry = Math.round(relic.path("y").asDouble() / P) * P + bob;
        String relicName = relic.path("name").asText("Ký ức");

        RadialGradient glow = new RadialGradient(0, 0, rx + 16, ry + 16, 36, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.rgb(250, 204, 21, 0.55)),
                new Stop(1.0, Color.TRANSPARENT));
        gc.setFill(glow);
        gc.fillOval(rx - 20, ry - 20, 72, 72);

        gc.setFill(Color.web("#090D16"));
        gc.fillRoundRect(rx, ry, 32, 32, 6, 6);
        gc.setFill(Color.web("#FACC15"));
        gc.fillRoundRect(rx + 4, ry + 4, 24, 24, 4, 4);
        gc.setFill("cong_parabol".equals(roomId) ? Color.web("#DC2626") : Color.web("#0284C7"));
        gc.fillRect(rx + 8, ry + 8, 16, 16);
        gc.setFill(Color.WHITE);
        gc.fillRect(rx + 12, ry + 12, 8, 8);

        String tag = "★ " + relicName;
        double tagW = Math.max(148, tag.length() * 7.2 + 22);
        gc.save();
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Color.rgb(15, 23, 42, 0.92));
        gc.fillRoundRect(rx + 16 - tagW * 0.5, ry - 30, tagW, 22, 6, 6);
        gc.setStroke(Color.web("#FACC15"));
        gc.setLineWidth(1.4);
        gc.strokeRoundRect(rx + 16 - tagW * 0.5, ry - 30, tagW, 22, 6, 6);
        gc.setFill(Color.web("#FEF08A"));
        gc.setFont(SMALL_TAG_FONT);
        gc.fillText(tag, rx + 16, ry - 15, tagW - 12);
        gc.restore();
    }

    public static void renderPortals(GraphicsContext gc, JsonNode currentRoom,
                                     Predicate<String> canEnterTarget,
                                     Function<String, String> roomDisplayNameResolver,
                                     double animTime) {
        if (gc == null || currentRoom == null) {
            return;
        }
        gc.save();
        gc.setTextAlign(TextAlignment.CENTER);
        for (JsonNode portal : currentRoom.path("portals")) {
            double px = portal.path("x").asDouble();
            double py = portal.path("y").asDouble();
            double pw = portal.path("width").asDouble(65);
            double ph = portal.path("height").asDouble(105);
            String targetRoom = portal.path("targetRoom").asText();
            String displayName = portal.hasNonNull("label")
                    ? portal.path("label").asText()
                    : roomDisplayNameResolver.apply(targetRoom);
            boolean unlocked = canEnterTarget.test(targetRoom);

            double cx = px + pw * 0.5;
            double cy = py + ph * 0.48;
            double bottomY = py + ph;
            double pulse = 1.0 + 0.08 * Math.sin(animTime * 4.2);

            RadialGradient aura = unlocked
                    ? new RadialGradient(0, 0, cx, cy, 86 * pulse, false, CycleMethod.NO_CYCLE,
                    new Stop(0.0, Color.rgb(56, 189, 248, 0.62)),
                    new Stop(0.50, Color.rgb(139, 92, 246, 0.30)),
                    new Stop(1.0, Color.TRANSPARENT))
                    : new RadialGradient(0, 0, cx, cy, 70, false, CycleMethod.NO_CYCLE,
                    new Stop(0.0, Color.rgb(220, 38, 38, 0.34)),
                    new Stop(1.0, Color.TRANSPARENT));
            gc.setFill(aura);
            gc.fillOval(cx - 86 * pulse, cy - 86 * pulse, 172 * pulse, 172 * pulse);

            gc.setFill(Color.web("#0F172A"));
            gc.fillPolygon(
                    new double[]{cx - 38, cx + 38, cx + 48, cx - 48},
                    new double[]{bottomY - 8, bottomY - 8, bottomY + 3, bottomY + 3}, 4);

            double rx = 30 * pulse;
            double ry = 49;
            RadialGradient core = unlocked
                    ? new RadialGradient(0, 0, cx, cy, ry, false, CycleMethod.NO_CYCLE,
                    new Stop(0.0, Color.web("#F0F9FF")),
                    new Stop(0.28, Color.web("#38BDF8")),
                    new Stop(0.68, Color.web("#6D28D9")),
                    new Stop(1.0, Color.rgb(30, 27, 75, 0.85)))
                    : new RadialGradient(0, 0, cx, cy, ry, false, CycleMethod.NO_CYCLE,
                    new Stop(0.0, Color.web("#450A0A")),
                    new Stop(1.0, Color.web("#0F172A")));
            gc.setFill(core);
            gc.fillOval(cx - rx, cy - ry, rx * 2, ry * 2);

            gc.setStroke(unlocked ? Color.web("#7DD3FC") : Color.web("#F87171"));
            gc.setLineWidth(2.0);
            gc.strokeOval(cx - rx - 4, cy - ry - 4, (rx + 4) * 2, (ry + 4) * 2);

            if (!unlocked) {
                gc.setStroke(Color.rgb(248, 113, 113, 0.80));
                gc.setLineWidth(2.4);
                gc.strokeLine(cx - 14, cy - 18, cx + 14, cy + 18);
                gc.strokeLine(cx + 14, cy - 18, cx - 14, cy + 18);
            }

            double boxW = Math.max(158, displayName.length() * 7.4 + 28);
            double boxX = Math.max(12, Math.min(1280 - boxW - 12, cx - boxW * 0.5));
            double textCenterX = boxX + boxW * 0.5;

            gc.setFill(Color.rgb(15, 23, 42, 0.93));
            gc.fillRoundRect(boxX, py - 56, boxW, 40, 10, 10);
            gc.setStroke(unlocked ? Color.web("#38BDF8") : Color.web("#EF4444"));
            gc.setLineWidth(1.5);
            gc.strokeRoundRect(boxX, py - 56, boxW, 40, 10, 10);

            gc.setFill(unlocked ? Color.web("#7DD3FC") : Color.web("#FCA5A5"));
            gc.setFont(SMALL_TAG_FONT);
            gc.fillText(unlocked ? "✦ CỔNG [E] ✦" : "❖ ĐANG KHÓA ❖", textCenterX, py - 39, boxW - 12);
            gc.setFill(Color.WHITE);
            gc.setFont(TAG_FONT);
            gc.fillText(displayName, textCenterX, py - 23, boxW - 12);
        }
        gc.restore();
    }

    public static void renderNpcs(GraphicsContext gc, JsonNode currentRoom,
                                  double playerCenterX, double playerCenterY,
                                  IntegratedSpriteRenderer spriteRenderer, double animTime) {
        renderNpcs(gc, currentRoom, playerCenterX, playerCenterY, spriteRenderer, animTime, Set.of());
    }

    public static void renderNpcs(GraphicsContext gc, JsonNode currentRoom,
                                  double playerCenterX, double playerCenterY,
                                  IntegratedSpriteRenderer spriteRenderer, double animTime,
                                  Set<String> talkedNpcs) {
        if (gc == null || currentRoom == null) {
            return;
        }
        gc.save();
        gc.setTextAlign(TextAlignment.CENTER);
        for (JsonNode npc : currentRoom.path("npcs")) {
            String id = npc.path("id").asText();
            String dialogueId = npc.path("dialogueId").asText("");
            String npcKey = id.isBlank() ? dialogueId : id;
            boolean alreadyTalked = talkedNpcs != null && talkedNpcs.contains(npcKey);
            double nx = npc.path("x").asDouble();
            double ny = npc.path("y").asDouble();

            boolean isTeacher = "npc_co_van_b1".equals(id) || "npc_thay_huong_dan".equals(id) || "npc_thay_grad".equals(id);
            boolean faceLeft = playerCenterX < (nx + 25.0);

            boolean drawnTeacherSprite = isTeacher && spriteRenderer != null
                    && spriteRenderer.renderTeacherNpc(gc, nx, ny, faceLeft);

            if (!drawnTeacherSprite) {
                renderStylizedNpc(gc, id, nx, ny, animTime);
            }

            boolean near = Math.abs(playerCenterX - (nx + 25.0)) < 115 && Math.abs(playerCenterY - (ny + 40.0)) < 115;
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
            double tagW = Math.max(152, npcName.length() * 7.2 + 24);
            double tagX = Math.max(12, Math.min(1280 - tagW - 12, nx + 25 - tagW * 0.5));
            double tagY = ny - 34;

            gc.setFill(Color.rgb(15, 23, 42, 0.90));
            gc.fillRoundRect(tagX, tagY, tagW, 24, 8, 8);
            gc.setStroke(borderColor);
            gc.setLineWidth(1.3);
            gc.strokeRoundRect(tagX, tagY, tagW, 24, 8, 8);

            gc.setFill(textColor);
            gc.setFont(TAG_FONT);
            gc.fillText(npcName, tagX + tagW * 0.5, tagY + 16, tagW - 12);
        }
        gc.restore();
    }

    private static void renderStylizedNpc(GraphicsContext gc, String id, double nx, double ny, double animTime) {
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
        if ("npc_sv_tinh_nguyen".equals(id) || "npc_tuan_parabol".equals(id)
                || "npc_tuan_linh_c1".equals(id) || "npc_tuan_grad".equals(id)) {
            gc.setFill(Color.web("#0284C7"));
            gc.fillRoundRect(nx + 7, bodyY, 36, 32, 10, 10);
            gc.setFill(Color.WHITE);
            gc.fillRect(nx + 22, bodyY + 14, 7, 9);
        } else if ("npc_thu_thu".equals(id) || "npc_linh_tqb".equals(id) || "npc_linh_grad".equals(id)) {
            gc.setFill(Color.web("#6D28D9"));
            gc.fillRoundRect(nx + 7, bodyY, 36, 36, 10, 10);
            gc.setFill(Color.web("#FEF08A"));
            gc.fillRect(nx + 33, bodyY + 12, 11, 15);
        } else if ("npc_nam_d3".equals(id) || "npc_nam_lab".equals(id)
                || "npc_nam_ktx".equals(id) || "npc_nam_grad".equals(id)) {
            gc.setFill(Color.web("#0F766E"));
            gc.fillRoundRect(nx + 7, bodyY, 36, 32, 10, 10);
            gc.setFill(Color.web("#CCFBF1"));
            gc.fillRect(nx + 18, bodyY + 4, 14, 4);
        } else if ("npc_giang_vien_the_chat".equals(id)) {
            gc.setFill(Color.web("#B82925"));
            gc.fillRoundRect(nx + 6, bodyY, 38, 32, 10, 10);
            gc.setFill(Color.WHITE);
            gc.fillRect(nx + 10, bodyY + 4, 30, 3.5);
        } else if ("npc_co_van_b1".equals(id) || "npc_thay_huong_dan".equals(id) || "npc_thay_grad".equals(id)) {
            gc.setFill(Color.web("#1E3A8A"));
            gc.fillRoundRect(nx + 7, bodyY, 36, 34, 10, 10);
            gc.setFill(Color.web("#DC2626"));
            gc.fillRect(nx + 23.5, bodyY + 5, 3, 13);
        } else {
            gc.setFill(Color.web("#D97706"));
            gc.fillRoundRect(nx + 7, bodyY, 36, 32, 10, 10);
            gc.setFill(Color.web("#F8FAFC"));
            gc.fillRoundRect(nx + 13, bodyY + 7, 24, 26, 4, 4);
        }

        double headY = ny + 2 + breathe;
        gc.setFill(Color.web("#FDE68A"));
        gc.fillOval(nx + 11, headY, 28, 27);
        gc.setFill(Color.web("#0F172A"));
        gc.fillOval(nx + 18, headY + 13, 3.2, 3.6);
        gc.fillOval(nx + 28, headY + 13, 3.2, 3.6);
        gc.setFill(Color.web("#1E293B"));
        gc.fillArc(nx + 10, headY - 2, 30, 21, 0, 180, ArcType.ROUND);
    }

    public static void renderAge18PromiseGhost(GraphicsContext gc, double playerCenterX, double playerCenterY,
                                               double animTime) {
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
        HustCharacterRenderer.render(gc, gx, gy, 46, 76, -1, false, true, animTime);
        gc.restore();

        boolean near = Math.abs(playerCenterX - (gx + 23)) < 120 && Math.abs(playerCenterY - (gy + 38)) < 120;
        double bubbleCenterX = Math.min(1050.0, gx + 23);
        gc.save();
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
        gc.fillText(near ? "★ NHẤN [E] ĐỂ HOÀN THÀNH LỜI HỨA 5 NĂM ★" : "Bước tới Cánh Cửa Tốt Nghiệp...",
                bubbleCenterX, gy - 26, 396);
        gc.restore();
    }
}
