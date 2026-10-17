package org.example.hustler;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Kiểm thử khói (Smoke Test) xác minh môi trường biên dịch,
 * thư viện JUnit 5 và Jackson Databind hoạt động đồng bộ.
 */
class SmokeTest {

    @Test
    @DisplayName("Kiểm tra môi trường kiểm thử JUnit 5")
    void testJunitEnvironment() {
        assertTrue(true, "Môi trường JUnit 5 hoạt động bình thường.");
    }

    @Test
    @DisplayName("Kiểm tra thư viện Jackson Databind khả dụng")
    void testJacksonAvailability() {
        ObjectMapper mapper = new ObjectMapper();
        assertNotNull(mapper, "Jackson ObjectMapper được khởi tạo thành công.");
    }
}
