package org.example.hustler.data;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * DTO khai báo địa hình / bục đứng (Platform) trong phòng JSON để nhân vật và quái
 * có thể đứng hoặc nhảy lên.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class PlatformData {

    private double x;
    private double y;
    private double width;
    private double height;
    private String label;

    public PlatformData() {
    }

    public PlatformData(double x, double y, double width, double height, String label) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.label = label;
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

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }
}
