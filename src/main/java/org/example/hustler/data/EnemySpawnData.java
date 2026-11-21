package org.example.hustler.data;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * DTO biểu diễn thông tin sinh quái/boss (Enemy Spawn) trong file cấu hình phòng JSON.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class EnemySpawnData {

    @JsonAlias({"name", "enemyType", "id"})
    private String type;

    private double x;
    private double y;

    public EnemySpawnData() {
    }

    public EnemySpawnData(String type, double x, double y) {
        this.type = type;
        this.x = x;
        this.y = y;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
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
}
