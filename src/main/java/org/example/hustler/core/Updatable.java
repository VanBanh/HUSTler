package org.example.hustler.core;

/**
 * Interface cho các đối tượng có thể cập nhật trạng thái theo thời gian thực (delta time).
 */
public interface Updatable {
    /**
     * Cập nhật trạng thái của đối tượng.
     *
     * @param deltaTime Thời gian trôi qua giữa 2 khung hình (tính bằng giây).
     */
    void update(double deltaTime);
}
