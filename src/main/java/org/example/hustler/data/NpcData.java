package org.example.hustler.data;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * DTO khai báo NPC giao nhiệm vụ (Quest) trong file cấu hình phòng JSON.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class NpcData {

    private String id;
    private String name;
    private String title;
    private double x;
    private double y;
    private String questTitle;
    private String dialogueIdle;
    private String dialogueInProgress;
    private String dialogueCompleted;

    public NpcData() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public String getQuestTitle() {
        return questTitle;
    }

    public void setQuestTitle(String questTitle) {
        this.questTitle = questTitle;
    }

    public String getDialogueIdle() {
        return dialogueIdle;
    }

    public void setDialogueIdle(String dialogueIdle) {
        this.dialogueIdle = dialogueIdle;
    }

    public String getDialogueInProgress() {
        return dialogueInProgress;
    }

    public void setDialogueInProgress(String dialogueInProgress) {
        this.dialogueInProgress = dialogueInProgress;
    }

    public String getDialogueCompleted() {
        return dialogueCompleted;
    }

    public void setDialogueCompleted(String dialogueCompleted) {
        this.dialogueCompleted = dialogueCompleted;
    }
}
