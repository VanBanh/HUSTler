package org.example.hustler.data;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.hustler.world.Room;

import java.io.IOException;
import java.io.InputStream;

/**
 * Bộ nạp dữ liệu phòng từ JSON (Jackson Databind) và đấu nối trực tiếp với
 * {@link org.example.hustler.entity.enemy.EnemyFactory} thông qua {@link Room#fromRoomData(RoomData)}.
 */
public class RoomLoader {

    private final ObjectMapper objectMapper;

    public RoomLoader() {
        this.objectMapper = new ObjectMapper();
    }

    public RoomLoader(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper != null ? objectMapper : new ObjectMapper();
    }

    public Room loadFromResource(String resourcePath) throws IOException {
        if (resourcePath == null || resourcePath.isBlank()) {
            throw new IllegalArgumentException("Đường dẫn resourcePath không được null hoặc trống.");
        }
        String normalizedPath = resourcePath.startsWith("/") ? resourcePath : "/" + resourcePath;
        try (InputStream is = RoomLoader.class.getResourceAsStream(normalizedPath)) {
            if (is == null) {
                throw new IOException("Không tìm thấy file phòng trong classpath: " + normalizedPath);
            }
            RoomData data = objectMapper.readValue(is, RoomData.class);
            return Room.fromRoomData(data);
        }
    }

    public Room loadFromJsonString(String jsonContent) throws IOException {
        if (jsonContent == null || jsonContent.isBlank()) {
            throw new IllegalArgumentException("Nội dung JSON không được null hoặc trống.");
        }
        RoomData data = objectMapper.readValue(jsonContent, RoomData.class);
        return Room.fromRoomData(data);
    }
}
