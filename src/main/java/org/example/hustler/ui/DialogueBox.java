package org.example.hustler.ui;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class DialogueBox {
    private final Map<String, DialogueNode> nodes = new HashMap<>();
    private DialogueNode currentNode;
    private boolean active = false;
    private Consumer<String> onActionTriggered;
    private int hoveredOptionIndex = -1;

    private static final double BOX_X = 160;
    private static final double BOX_Y = 445;
    private static final double BOX_W = 960;
    private static final double BOX_H = 240;
    private static final double PADDING_X = 34;

    private static final Font SPEAKER_FONT = Font.font("Segoe UI", FontWeight.BOLD, 18);
    private static final Font CONTENT_FONT = Font.font("Segoe UI", 18);
    private static final Font OPTION_FONT = Font.font("Segoe UI", FontWeight.BOLD, 16);

    public void registerNode(DialogueNode node) {
        nodes.put(node.getId(), node);
    }

    public void startDialogue(String startNodeId, Consumer<String> onActionTriggered) {
        this.currentNode = nodes.get(startNodeId);
        this.onActionTriggered = onActionTriggered;
        this.hoveredOptionIndex = -1;
        this.active = (this.currentNode != null);
    }

    public boolean isActive() {
        return active;
    }

    public void handleKeyPressed(KeyCode code) {
        if (!active || currentNode == null) return;

        int choiceIndex = -1;
        if (code == KeyCode.DIGIT1 || code == KeyCode.NUMPAD1) choiceIndex = 0;
        else if (code == KeyCode.DIGIT2 || code == KeyCode.NUMPAD2) choiceIndex = 1;

        if (choiceIndex >= 0) {
            selectOption(choiceIndex);
        }
    }

    public void handleMouseMoved(double mx, double my) {
        if (!active || currentNode == null) return;
        hoveredOptionIndex = -1;
        List<DialogueOption> options = currentNode.getOptions();
        double optStartY = getOptionsStartY();

        for (int i = 0; i < options.size(); i++) {
            double oy = optStartY + i * 44;
            if (mx >= BOX_X + PADDING_X && mx <= BOX_X + BOX_W - PADDING_X
                    && my >= oy && my <= oy + 36) {
                hoveredOptionIndex = i;
                break;
            }
        }
    }

    public void handleMouseClicked(double mx, double my) {
        if (!active || currentNode == null) return;
        handleMouseMoved(mx, my);
        if (hoveredOptionIndex >= 0) {
            selectOption(hoveredOptionIndex);
        }
    }

    private void selectOption(int choiceIndex) {
        List<DialogueOption> options = currentNode.getOptions();
        if (choiceIndex < 0 || choiceIndex >= options.size()) return;

        DialogueOption chosen = options.get(choiceIndex);
        if (onActionTriggered != null && chosen.getAction() != null) {
            onActionTriggered.accept(chosen.getAction());
        }
        if (chosen.getNextNodeId() == null) {
            active = false;
            currentNode = null;
        } else {
            currentNode = nodes.get(chosen.getNextNodeId());
            hoveredOptionIndex = -1;
            if (currentNode == null) active = false;
        }
    }

    private double getOptionsStartY() {
        List<String> lines = wrapText(currentNode.getContent(), CONTENT_FONT, BOX_W - PADDING_X * 2);
        return BOX_Y + 46 + lines.size() * 26 + 12;
    }

    public void render(GraphicsContext gc) {
        if (!active || currentNode == null) return;

        // Đổ bóng hộp thoại
        gc.setFill(Color.rgb(0, 0, 0, 0.55));
        gc.fillRoundRect(BOX_X + 6, BOX_Y + 6, BOX_W, BOX_H, 18, 18);

        // Nền hộp thoại chính
        gc.setFill(Color.rgb(15, 23, 42, 0.96));
        gc.fillRoundRect(BOX_X, BOX_Y, BOX_W, BOX_H, 18, 18);

        // Viền ngoài & viền chỉ trang trí bên trong
        gc.setStroke(Color.web("#B91C1C"));
        gc.setLineWidth(2.5);
        gc.strokeRoundRect(BOX_X, BOX_Y, BOX_W, BOX_H, 18, 18);

        gc.setStroke(Color.rgb(255, 255, 255, 0.08));
        gc.setLineWidth(1);
        gc.strokeRoundRect(BOX_X + 6, BOX_Y + 6, BOX_W - 12, BOX_H - 12, 14, 14);

        // Thẻ tên NPC nằm nổi ở mép trên bên trái khung thoại
        double badgeW = computeTextWidth(currentNode.getSpeaker(), SPEAKER_FONT) + 44;
        gc.setFill(Color.web("#991B1B"));
        gc.fillRoundRect(BOX_X + 28, BOX_Y - 20, badgeW, 38, 12, 12);
        gc.setStroke(Color.web("#FBBF24"));
        gc.setLineWidth(1.8);
        gc.strokeRoundRect(BOX_X + 28, BOX_Y - 20, badgeW, 38, 12, 12);

        gc.setTextAlign(TextAlignment.LEFT);
        gc.setFill(Color.web("#FDE68A"));
        gc.setFont(SPEAKER_FONT);
        gc.fillText(currentNode.getSpeaker(), BOX_X + 50, BOX_Y + 5);

        // Nội dung lời thoại đã tự động ngắt dòng vừa khít khung
        gc.setFill(Color.web("#F1F5F9"));
        gc.setFont(CONTENT_FONT);
        List<String> wrappedLines = wrapText(currentNode.getContent(), CONTENT_FONT, BOX_W - PADDING_X * 2);
        double textY = BOX_Y + 46;
        for (String line : wrappedLines) {
            gc.fillText(line, BOX_X + PADDING_X, textY);
            textY += 26;
        }

        // Các ô lựa chọn câu trả lời [1], [2]
        List<DialogueOption> options = currentNode.getOptions();
        double optStartY = textY + 10;
        for (int i = 0; i < options.size(); i++) {
            double oy = optStartY + i * 44;
            double ow = BOX_W - PADDING_X * 2;
            boolean hovered = (i == hoveredOptionIndex);

            gc.setFill(hovered ? Color.web("#1E3A8A") : Color.web("#1E293B"));
            gc.fillRoundRect(BOX_X + PADDING_X, oy, ow, 36, 10, 10);

            gc.setStroke(hovered ? Color.web("#60A5FA") : Color.web("#334155"));
            gc.setLineWidth(1.4);
            gc.strokeRoundRect(BOX_X + PADDING_X, oy, ow, 36, 10, 10);

            // Huy hiệu số [1] / [2]
            gc.setFill(hovered ? Color.web("#FBBF24") : Color.web("#B91C1C"));
            gc.fillRoundRect(BOX_X + PADDING_X + 8, oy + 5, 34, 26, 6, 6);

            gc.setTextAlign(TextAlignment.CENTER);
            gc.setFill(hovered ? Color.web("#0F172A") : Color.WHITE);
            gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
            gc.fillText(String.valueOf(i + 1), BOX_X + PADDING_X + 25, oy + 23);

            // Nội dung lựa chọn
            gc.setTextAlign(TextAlignment.LEFT);
            gc.setFill(hovered ? Color.WHITE : Color.web("#CBD5E1"));
            gc.setFont(OPTION_FONT);
            String optText = trimToWidth(options.get(i).getText(), OPTION_FONT, ow - 64);
            gc.fillText(optText, BOX_X + PADDING_X + 52, oy + 24);
        }
    }

    private List<String> wrapText(String text, Font font, double maxWidth) {
        List<String> lines = new ArrayList<>();
        if (text == null || text.isEmpty()) return lines;

        String[] words = text.split("\\s+");
        StringBuilder currentLine = new StringBuilder();

        for (String word : words) {
            String candidate = currentLine.isEmpty() ? word : currentLine + " " + word;
            if (computeTextWidth(candidate, font) <= maxWidth) {
                currentLine = new StringBuilder(candidate);
            } else {
                if (!currentLine.isEmpty()) {
                    lines.add(currentLine.toString());
                }
                currentLine = new StringBuilder(word);
            }
        }
        if (!currentLine.isEmpty()) {
            lines.add(currentLine.toString());
        }
        return lines;
    }

    private String trimToWidth(String text, Font font, double maxWidth) {
        if (computeTextWidth(text, font) <= maxWidth) return text;
        String suffix = "...";
        StringBuilder sb = new StringBuilder(text);
        while (sb.length() > 0 && computeTextWidth(sb + suffix, font) > maxWidth) {
            sb.deleteCharAt(sb.length() - 1);
        }
        return sb + suffix;
    }

    private double computeTextWidth(String text, Font font) {
        Text helper = new Text(text);
        helper.setFont(font);
        return helper.getLayoutBounds().getWidth();
    }
}