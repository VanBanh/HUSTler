package org.example.hustler.entity.enemy;

import javafx.scene.paint.Color;

import java.text.Normalizer;
import java.util.Collections;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

/**
 * Factory Pattern ({@code EnemyFactory}) quản lý việc đăng ký và khởi tạo tất cả các loại Quái vật, Boss phụ và Boss chính
 * xuyên suốt 4 năm học tại Đại Học Bách Khoa Hà Nội (HUST).
 * <p>
 * Hỗ trợ:
 * <ul>
 *   <li>Quái đặc trưng: {@code "DIEM_F"} ({@link FGradeEnemy}), {@code "TRUOT_MON"} ({@link FailedCourseEnemy}),
 *       {@code "MINI_TRUOT_MON"} ({@link MiniFailedCourseEnemy}), {@code "DEADLINE"} ({@link BasicEnemy}).</li>
 *   <li>Boss phụ (Kỳ Thi Giữa Kỳ): {@code "BOSS_GIUA_KY"} / {@code "MIDTERM_SUB_BOSS"} ({@link MidtermSubBoss}).</li>
 *   <li>Boss các môn học 4 năm:
 *     <ul>
 *       <li>Năm 1: {@code "BOSS_DAI_SO"} ({@link AlgebraBoss}), {@code "BOSS_GIAI_TICH_1"} ({@link CalculusBoss})</li>
 *       <li>Năm 2: {@code "BOSS_DSA"} ({@link DsaBoss} - Cấu Trúc Dữ Liệu & Giải Thuật)</li>
 *       <li>Năm 3: {@code "BOSS_HE_DIEU_HANH"} ({@link CourseBoss} - Hệ Điều Hành & Mạng)</li>
 *       <li>Năm 4: {@code "BOSS_DO_AN"} ({@link CourseBoss} - Đồ Án Tốt Nghiệp)</li>
 *     </ul>
 *   </li>
 *   <li>Hỗ trợ đầy đủ alias tiếng Việt (có dấu/không dấu) và tiếng Anh không phân biệt hoa thường.</li>
 * </ul>
 */
public final class EnemyFactory {

    @FunctionalInterface
    public interface EnemyCreator {
        Enemy create(double x, double y);
    }

    private static final Pattern DIACRITICS_PATTERN = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");
    private static final Map<String, EnemyCreator> REGISTRY = new ConcurrentHashMap<>();

    static {
        registerDefaults();
    }

    private EnemyFactory() {
    }

    private static void registerDefaults() {
        // 1. Quái "Điểm F" (FGradeEnemy - ZigZagDiveStrategy)
        registerAliases(FGradeEnemy::new,
                "DIEM_F",
                "F_GRADE",
                "F_GRADE_ENEMY",
                "FGRADE",
                "QUAI_DIEM_F",
                "GRADE_F"
        );

        // 2. Quái "Trượt Môn" (FailedCourseEnemy - SplitBehaviorStrategy)
        registerAliases(FailedCourseEnemy::new,
                "TRUOT_MON",
                "FAILED_COURSE",
                "FAILED_COURSE_ENEMY",
                "FAILEDCOURSE",
                "QUAI_TRUOT_MON",
                "HOC_LAI"
        );

        // 2b. Bản thể nhỏ của Quái "Trượt Môn" (MiniFailedCourseEnemy)
        registerAliases(MiniFailedCourseEnemy::new,
                "MINI_TRUOT_MON",
                "MINI_FAILED_COURSE",
                "MINI_FAILED_COURSE_ENEMY"
        );

        // 2c. Boss phụ "Kỳ Thi Giữa Kỳ" (MidtermSubBoss - Bleach vs Naruto Assist Sub-Boss)
        registerAliases(MidtermSubBoss::new,
                "BOSS_GIUA_KY",
                "KI_THI_GIUA_KI",
                "KY_THI_GIUA_KY",
                "GIUA_KY",
                "GIUA_KI",
                "MIDTERM_BOSS",
                "MIDTERM_SUB_BOSS",
                "SUB_BOSS"
        );

        // 3. Boss Năm 1: Đại Số (MI1141) & Giải Tích 1 (MI1111)
        registerAliases(AlgebraBoss::new,
                "BOSS_DAI_SO",
                "DAI_SO",
                "ALGEBRA",
                "ALGEBRA_BOSS",
                "BOSS_ALGEBRA",
                "MI1141"
        );

        registerAliases(CalculusBoss::new,
                "BOSS_GIAI_TICH_1",
                "BOSS_GIAI_TICH",
                "GIAI_TICH_1",
                "GIAI_TICH",
                "CALCULUS_1",
                "CALCULUS",
                "CALCULUS_BOSS",
                "BOSS_CALCULUS",
                "MI1111"
        );

        // 4. Boss Năm 2: Cấu Trúc Dữ Liệu & Giải Thuật (DsaBoss - IT3011)
        registerAliases(DsaBoss::new,
                "BOSS_DSA",
                "DSA_BOSS",
                "DSABOSS",
                "CAU_TRUC_DU_LIEU",
                "CAU_TRUC_DU_LIEU_VA_GIAI_THUAT",
                "CAU_TRUC_DU_LIEU_&_GIAI_THUAT",
                "CTDL_GT",
                "CTDL&GT",
                "BOSS_NAM_2",
                "YEAR_2_BOSS",
                "IT3011"
        );

        // 5. Boss Năm 3: Hệ Điều Hành & Mạng Máy Tính (IT3070)
        registerAliases((x, y) -> new CourseBoss(
                        "Hệ Điều Hành & Mạng", 3, "IT3070", "OS", "DEADLOCK!", x, y, 780.0, 28.0, 305.0),
                "BOSS_HE_DIEU_HANH",
                "HE_DIEU_HANH",
                "BOSS_OS",
                "OS_BOSS",
                "IT3070"
        );

        // 6. Boss Năm 4: Đồ Án Tốt Nghiệp (IT4995)
        registerAliases((x, y) -> new CourseBoss(
                        "Hội Đồng Đồ Án Tốt Nghiệp", 4, "IT4995", "ĐATN", "DEFENSE()", x, y, 950.0, 32.0, 315.0),
                "BOSS_DO_AN",
                "DO_AN_TOT_NGHIEP",
                "BOSS_THESIS",
                "THESIS_BOSS",
                "GRADUATION_BOSS",
                "IT4995"
        );

        // 7. Quái thường trong các tòa giảng đường (Deadline, Bug, Quái Thường)
        registerAliases((x, y) -> new BasicEnemy(
                        "Quái Thường", x, y, 42, 42, 65.0, 12.0, 130.0, Color.web("#7C4DFF"), "E"),
                "BASIC",
                "BASIC_ENEMY",
                "NORMAL",
                "QUAI_THUONG",
                "SLIME",
                "GOBLIN"
        );

        registerAliases((x, y) -> new BasicEnemy(
                        "Deadline", x, y, 40, 40, 60.0, 14.0, 160.0, Color.web("#FF4081"), "DL"),
                "DEADLINE",
                "DEADLINE_ENEMY",
                "QUAI_DEADLINE",
                "BUG",
                "BUG_ENEMY",
                "BAI_TAP_LON"
        );
    }

    public static void registerAliases(EnemyCreator creator, String... aliases) {
        if (creator == null || aliases == null) {
            return;
        }
        for (String alias : aliases) {
            register(alias, creator);
        }
    }

    public static void register(String typeKey, EnemyCreator creator) {
        if (typeKey == null || typeKey.isBlank() || creator == null) {
            throw new IllegalArgumentException("typeKey và creator không được phép null hoặc rỗng.");
        }
        REGISTRY.put(normalizeKey(typeKey), creator);
    }

    public static Enemy createEnemy(String type, double x, double y) {
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("Loại quái (enemy type) không được null hoặc để trống.");
        }
        String normalized = normalizeKey(type);
        EnemyCreator creator = REGISTRY.get(normalized);
        if (creator == null) {
            throw new IllegalArgumentException("Loại quái không hợp lệ hoặc chưa được đăng ký: '" + type
                    + "' (chuẩn hóa: '" + normalized + "').");
        }
        return creator.create(x, y);
    }

    public static Enemy create(String type, double x, double y) {
        return createEnemy(type, x, y);
    }

    public static boolean isRegistered(String type) {
        if (type == null || type.isBlank()) {
            return false;
        }
        return REGISTRY.containsKey(normalizeKey(type));
    }

    public static Set<String> getRegisteredTypes() {
        return Collections.unmodifiableSet(REGISTRY.keySet());
    }

    public static String normalizeKey(String rawKey) {
        if (rawKey == null) {
            return "";
        }
        String trimmed = rawKey.trim();
        String decomposed = Normalizer.normalize(trimmed, Normalizer.Form.NFD);
        String withoutDiacritics = DIACRITICS_PATTERN.matcher(decomposed).replaceAll("")
                .replace('đ', 'd')
                .replace('Đ', 'D');
        return withoutDiacritics
                .toUpperCase(Locale.ROOT)
                .replaceAll("[\\s\\-]+", "_")
                .replaceAll("_+", "_");
    }
}
