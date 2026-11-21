package org.example.hustler.ui;

import java.util.List;

public class DialogueNode {
    private final String id;
    private final String speaker;
    private final String content;
    private final List<DialogueOption> options;

    public DialogueNode(String id, String speaker, String content, List<DialogueOption> options) {
        this.id = id;
        this.speaker = speaker;
        this.content = content;
        this.options = options;
    }

    public String getId() { return id; }
    public String getSpeaker() { return speaker; }
    public String getContent() { return content; }
    public List<DialogueOption> getOptions() { return options; }
}