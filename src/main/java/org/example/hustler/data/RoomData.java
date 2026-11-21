package org.example.hustler.data;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * DTO ánh xạ cấu trúc JSON của một căn phòng / bản đồ (Node trong Graph Map của ĐH Bách Khoa Hà Nội).
 * Độ phân giải mặc định: 1920 x 1080.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class RoomData {

    @JsonAlias({"roomId", "room_id"})
    private String id;

    @JsonAlias({"roomName", "title"})
    private String name;

    private int academicYear = 1;
    private double width = 1920.0;
    private double height = 1080.0;

    @JsonAlias({"spawns", "enemySpawns", "monsters"})
    private List<EnemySpawnData> enemies = new ArrayList<>();

    private List<NpcData> npcs = new ArrayList<>();

    private List<PlatformData> platforms = new ArrayList<>();

    /**
     * Các cạnh kề (Edges / Trigger Zones) kết nối sang phòng khác theo hướng:
     * "LEFT", "RIGHT", "UP", "DOWN" -> ID của phòng đích.
     */
    @JsonAlias({"edges", "exits", "connections"})
    private Map<String, String> neighbors = new HashMap<>();

    public RoomData() {
    }

    public RoomData(String id, String name, List<EnemySpawnData> enemies) {
        this.id = id;
        this.name = name;
        if (enemies != null) {
            this.enemies = new ArrayList<>(enemies);
        }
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

    public int getAcademicYear() {
        return academicYear;
    }

    public void setAcademicYear(int academicYear) {
        this.academicYear = academicYear;
    }

    public double getWidth() {
        return width;
    }

    public void setWidth(double width) {
        this.width = width;
    }

    public double getHeight() {
        return height;
    }

    public void setHeight(double height) {
        this.height = height;
    }

    public List<EnemySpawnData> getEnemies() {
        return enemies;
    }

    public void setEnemies(List<EnemySpawnData> enemies) {
        this.enemies = enemies != null ? enemies : new ArrayList<>();
    }

    public List<NpcData> getNpcs() {
        return npcs;
    }

    public void setNpcs(List<NpcData> npcs) {
        this.npcs = npcs != null ? npcs : new ArrayList<>();
    }

    public List<PlatformData> getPlatforms() {
        return platforms;
    }

    public void setPlatforms(List<PlatformData> platforms) {
        this.platforms = platforms != null ? platforms : new ArrayList<>();
    }

    public Map<String, String> getNeighbors() {
        return neighbors;
    }

    public void setNeighbors(Map<String, String> neighbors) {
        this.neighbors = neighbors != null ? neighbors : new HashMap<>();
    }
}
