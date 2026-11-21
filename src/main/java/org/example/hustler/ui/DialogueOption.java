package org.example.hustler.ui;

public class DialogueOption {
    private final String text;
    private final String nextNodeId;
    private final String action;

    public DialogueOption(String text, String nextNodeId, String action) {
        this.text = text;
        this.nextNodeId = nextNodeId;
        this.action = action;
    }

    public String getText() { return text; }
    public String getNextNodeId() { return nextNodeId; }
    public String getAction() { return action; }
}