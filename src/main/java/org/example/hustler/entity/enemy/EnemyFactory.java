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
 * Factory Pattern ({@code EnemyFactory}) quản lý việc đăng ký và khởi tạo tất cả các loại Quái vật, Lính Gác, Boss phụ và Boss chính
 * xuyên suốt 4 màn chơi tại Đại Học Bách Khoa Hà Nội (HUST).
 */
public final class EnemyFactory {

    @FunctionalInterface
    public interface EnemyCreator {
        Enemy create(double x, double y);
    }

    private static final Pattern DIACRITICS_PATTERN = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");
    private static final Pattern WHITESPACE_DASH_PATTERN = Pattern.compile("[\\s\\-]+");
    private static final Pattern MULTI_UNDERSCORE_PATTERN = Pattern.compile("_+");
    private static final Color BASIC_ENEMY_COLOR = Color.web("#7C4DFF");
    private static final Color DEADLINE_ENEMY_COLOR = Color.web("#FF4081");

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
                "DIEMF",
                "F_GRADE",
                "F_GRADE_ENEMY",
                "FGRADE",
                "QUAI_DIEM_F",
                "GRADE_F"
        );

        // 2. Quái "Trượt Môn" (FailedCourseEnemy - SplitBehaviorStrategy)
        registerAliases(FailedCourseEnemy::new,
                "TRUOT_MON",
                "TRUOTMON",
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

        // 2c. Lính Gác Màn 1: Lính cận chiến đi bộ cơ bản (GuardMinionEnemy)
        registerAliases(GuardMinionEnemy::new,
                "LINH_GAC",
                "GUARD",
                "GUARD_MINION",
                "GUARD_ENEMY",
                "GIAM_THI"
        );

        // 2d. Lính Gác Màn 2: Lính bay cận chiến bổ nhào (CalculusDiveGuardEnemy - KHÔNG bắn đạn)
        registerAliases(CalculusDiveGuardEnemy::new,
                "LINH_BAY_GIAI_TICH",
                "LINH_BAY_BO_NHAO",
                "CALCULUS_DIVE_GUARD",
                "FLYING_GUARD"
        );

        // 2e. Lính Gác Màn 3: Lính cảm tử tự nổ (BomberGuardEnemy - KHÔNG bắn đạn)
        registerAliases(BomberGuardEnemy::new,
                "LINH_CAM_TU",
                "BOMBER_GUARD",
                "SUICIDE_GUARD"
        );

        // 2f. Lính Gác Màn 4: Lính cận chiến hào quang làm chậm & Lính hộ vệ hồi máu (KHÔNG bắn đạn)
        registerAliases(SlowAuraGuardEnemy::new,
                "LINH_LAM_CHAM",
                "LINH_HAO_QUANG_CHAM",
                "SLOW_AURA_GUARD"
        );

        registerAliases(HealerGuardEnemy::new,
                "LINH_HO_VE",
                "LINH_HOI_MAU",
                "HEALER_GUARD"
        );

        // 2g. Các loại Boss phụ & Mục tiêu cơ chế đặc thù theo màn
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

        registerAliases(DerivativeSubBoss::new,
                "BOSS_PHU_DAO_HAM",
                "DAO_HAM",
                "DERIVATIVE_SUB_BOSS"
        );

        registerAliases(RecursiveSubBoss::new,
                "BOSS_PHU_DE_QUY",
                "PHAN_THAN_DE_QUY",
                "RECURSIVE_SUB_BOSS"
        );

        registerAliases(BugTargetEnemy::new,
                "MUC_TIEU_BUG",
                "DEADLINE_BUG",
                "SHIELD_BUG"
        );

        registerAliases(PointerNodeEnemy::new,
                "CON_TRO",
                "CON_TRO_HOI_MAU",
                "POINTER_NODE"
        );

        // 3. Boss Màn 1: Đại Số Tuyến Tính (MI1141)
        registerAliases(AlgebraBoss::new,
                "BOSS_DAI_SO",
                "BOSSDAISO",
                "DAI_SO",
                "ALGEBRA",
                "ALGEBRA_BOSS",
                "ALGEBRABOSS",
                "BOSS_ALGEBRA",
                "MI1141"
        );

        // 4. Boss Màn 2: Giải Tích 1 (MI1111)
        registerAliases(CalculusBoss::new,
                "BOSS_GIAI_TICH_1",
                "BOSS_GIAI_TICH",
                "BOSSGIAITICH",
                "GIAI_TICH_1",
                "GIAI_TICH",
                "CALCULUS_1",
                "CALCULUS",
                "CALCULUS_BOSS",
                "CALCULUSBOSS",
                "BOSS_CALCULUS",
                "MI1111"
        );

        // 5. Boss Màn 3: Cấu Trúc Dữ Liệu & Giải Thuật (DsaBoss - IT3011)
        registerAliases(DsaBoss::new,
                "BOSS_DSA",
                "DSA_BOSS",
                "DSABOSS",
                "BOSSCTDLGT",
                "BOSS_CTDLGT",
                "BOSS_CTDL_GT",
                "CAU_TRUC_DU_LIEU",
                "CAU_TRUC_DU_LIEU_VA_GIAI_THUAT",
                "CAU_TRUC_DU_LIEU_&_GIAI_THUAT",
                "CTDL_GT",
                "CTDL&GT",
                "BOSS_NAM_2",
                "YEAR_2_BOSS",
                "IT3011"
        );

        // 5b. Boss phụ trợ dự phòng (Hệ Điều Hành - giữ đăng ký trong Factory cho khả năng mở rộng)
        registerAliases((x, y) -> new CourseBoss(
                        "Hệ Điều Hành & Mạng", 3, "IT3070", "OS", "DEADLOCK!", x, y, 1100.0, 28.0, 168.0),
                "BOSS_HE_DIEU_HANH",
                "HE_DIEU_HANH",
                "BOSS_OS",
                "OS_BOSS",
                "IT3070"
        );

        // 6. Boss Màn 4 (Trùm Cuối): Hội Đồng Đồ Án Tốt Nghiệp (ThesisBoss - IT4995)
        registerAliases(ThesisBoss::new,
                "BOSS_DO_AN",
                "BOSSDOAN",
                "DO_AN_TOT_NGHIEP",
                "BOSS_THESIS",
                "THESIS_BOSS",
                "THESISBOSS",
                "GRADUATION_BOSS",
                "THE_GRADUATION",
                "IT4995"
        );

        // 6b. Boss Chương III-B (Cốt truyện The Last Semester): Bản Ngã Hoài Nghi (DoubtBoss)
        registerAliases(DoubtBoss::new,
                "DOUBT_BOSS",
                "DOUBTBOSS",
                "THE_DOUBT",
                "BOSS_DOUBT",
                "BAN_NGA_HOAI_NGHI",
                "BOSS_BAN_NGA"
        );

        // 6c. Boss Chương IV-B (Cốt truyện The Last Semester): Kẻ Cầu Toàn (PerfectionistBoss)
        registerAliases(PerfectionistBoss::new,
                "PERFECTIONIST_BOSS",
                "PERFECTIONISTBOSS",
                "THE_PERFECTIONIST",
                "BOSS_PERFECTIONIST",
                "KE_CAU_TOAN",
                "BOSS_CAU_TOAN"
        );

        // 7. Quái thường trong các tòa giảng đường
        registerAliases((x, y) -> new BasicEnemy(
                        "Quái Thường", x, y, 42, 42, 65.0, 12.0, 130.0, BASIC_ENEMY_COLOR, "E"),
                "BASIC",
                "BASIC_ENEMY",
                "NORMAL",
                "QUAI_THUONG",
                "SLIME",
                "GOBLIN"
        );

        registerAliases((x, y) -> new BasicEnemy(
                        "Deadline", x, y, 40, 40, 60.0, 14.0, 160.0, DEADLINE_ENEMY_COLOR, "DL"),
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
        String upper = withoutDiacritics.toUpperCase(Locale.ROOT);
        String dashedReplaced = WHITESPACE_DASH_PATTERN.matcher(upper).replaceAll("_");
        return MULTI_UNDERSCORE_PATTERN.matcher(dashedReplaced).replaceAll("_");
    }
}
