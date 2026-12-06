# HUSTler: Con Đường Bách Khoa — Bản Thiết Kế Kiến Trúc & Tiêu Chuẩn Phát Triển
> **Tài liệu chuẩn kiến trúc (Single Source of Truth) dành cho 5 thành viên nhóm và các trợ lý AI (Antigravity, Cursor, GitHub Copilot, ChatGPT...)**
>
> *Dự án: Đồ án Lập trình Hướng đối tượng (OOP) — Đại học Bách Khoa Hà Nội (HUST)*  
> *Phiên bản: 2.1 — Cập nhật: 2026-12-06*

---

## 1. Mục tiêu, Độ phân giải chuẩn & Nguyên lý thiết kế cốt lõi

1. **Thể loại**: 2D Action Side-Scrolling / Beat 'em up kết hợp ARPG nhẹ. Nhân vật là sinh viên HUST chiến đấu vượt qua 4 thử thách môn học lớn (Đại Số Tuyến Tính, Giải Tích, Cấu trúc Dữ liệu & Giải thuật, Đồ Án Tốt Nghiệp).
2. **Độ phân giải logic chuẩn (Cố định duy nhất)**:
   - Toàn bộ bản đồ, tọa độ sàn/platform, kích thước nhân vật, quái, boss, hazard và UI **BẮT BUỘC** thiết kế trên hệ tọa độ logic **`1280 × 720` (tỷ lệ 16:9)**.
   - Không dùng hệ tọa độ `1920 × 1080` trong bất kỳ file map hay class thực thể nào. Khi người dùng thay đổi kích thước cửa sổ hoặc bật toàn màn hình, `core/GameWindow` chịu trách nhiệm tự co giãn giữ đúng tỷ lệ 16:9 (letterbox).
3. **Cơ chế chuyển cảnh Đồ thị (Screen-to-Screen Graph Transition)**:
   - Bản đồ game tổ chức theo cấu trúc **Đồ thị (Graph)**: mỗi đỉnh (Node) là một căn phòng cố định kích thước `1280 × 720` cấu hình bằng JSON; mỗi cạnh (Edge) là liên kết chuyển cảnh qua **Cổng (`Portal`)** mở khóa theo tiến trình cốt truyện (tương tác NPC, nhặt vật phẩm manh mối `relic` trên bục nhảy, hoặc hạ Boss).
   - Hệ bản đồ chuẩn gồm **5 phòng cốt truyện** gắn với 4 chặng Boss:
     - Màn mở đầu: `cong_parabol` (Cổng trường Parabol)
     - Màn 1: `khuon_vien_c1` (Khuôn viên C1 — Boss Đại Số Tuyến Tính: `AlgebraBoss`)
     - Màn 2: `thu_vien_tqb` (Thư viện Tạ Quang Bửu — Boss Giải Tích: `CalculusBoss`)
     - Màn 3: `stadium_hust` (Sân vận động Bách Khoa — Boss CTDL & GT: `DsaBoss`)
     - Màn 4: `toa_nha_b1` (Tòa nhà B1 — Boss Đồ Án Tốt Nghiệp: `ThesisBoss`)
4. **Tiêu chuẩn lập trình OOP & Design Patterns (Bắt buộc tuân thủ)**:
   - **SOLID (đặc biệt SRP)**: Tách biệt rõ ràng tầng Điều phối (`core/`, `state/`), Tầng Dữ liệu & Thế giới (`data/`, `world/`), Tầng Thực thể & Chiến đấu (`entity/`, `combat/`, `item/`), Tầng Đồ họa (`graphics/`), Tầng Giao diện (`ui/`) và Tầng Âm thanh (`audio/`).
   - **Tuyệt đối KHÔNG viết "God Class"**: [`App.java`](src/main/java/org/example/hustler/App.java) chỉ khởi tạo cửa sổ và chạy engine (< 60 dòng); tránh để bất kỳ class nghiệp vụ nào vượt ~500 dòng hoặc ôm nhiều trách nhiệm (I/O JSON, vẽ hình, xử lý combat).
   - **Đa hình (Polymorphism)**: Mọi thực thể kế thừa `Entity`; mọi thực thể tham gia chiến đấu implement `Combatable`; mọi đối tượng tương tác bằng `[E]` implement `Interactable`; mọi kỹ năng địa hình có cảnh báo kế thừa `CombatHazard`.
   - **Design Patterns áp dụng chuẩn**:
     - **State Pattern**: `state/GameState` + `GameStateManager` quản lý chuyển đổi màn hình (`MainMenuState`, `IntroStoryState`, `PlayingState`, `PauseMenuState`, `OutroStoryState`, `GameOverState`).
     - **Strategy Pattern**: `entity/enemy/ai/EnemyAIStrategy` tách hành vi AI quái thường và `entity/enemy/boss/` (`InvulnerabilityRule`, `PhaseThresholdAction`, `SupportZoneBehavior`, `GuardSquadProfile`) tách cơ chế Boss 4 màn chơi.
     - **Factory Pattern**: `entity/enemy/EnemyFactory` khởi tạo quái/boss theo chuỗi loại (`type`) đọc từ JSON.
     - **Singleton Pattern**: `audio/SoundManager`, `graphics/AssetManager` quản lý tập trung tài nguyên âm thanh & hình ảnh.

---

## 2. Sơ đồ cấu trúc thư mục & Phân lớp Package

### 2.1. Mã nguồn Java (`src/main/java/org/example/hustler/`)

```text
src/main/java/org/example/hustler/
│
├── core/                               # [TẦNG LÕI ĐIỀU PHỐI - WINDOW, ENGINE, INPUT & SETTINGS]
│   ├── GameWindow.java                 # Khởi tạo Stage/Scene/Canvas, khóa tỷ lệ 16:9 (1280x720) & auto-scale
│   ├── GameEngine.java                 # Vòng lặp AnimationTimer duy nhất, kết nối InputManager, SoundManager & GameStateManager
│   ├── InputManager.java               # Quản lý phím đang nhấn, bộ đệm combo và chuyển tiếp sự kiện chuột/phím
│   └── GameSettings.java               # Cấu hình độ khó, hệ số máu/sát thương quái, âm lượng
│
├── state/                              # [TẦNG TRẠNG THÁI MÀN HÌNH - STATE PATTERN]
│   ├── GameState.java                  # Interface trạng thái màn hình (enter, handleInput, update, render, exit)
│   ├── GameStateManager.java           # Quản lý chuyển đổi giữa các màn hình (Stack/Active State)
│   ├── MainMenuState.java              # Màn hình Menu chính, hướng dẫn, cài đặt
│   ├── IntroStoryState.java            # Màn hình cắt cảnh cốt truyện mở đầu (MainMenu -> IntroStory -> Playing)
│   ├── PlayingState.java               # Màn hình chơi game chính (điều phối Room, Player, Combat, Relic, HUD, Dialogue)
│   ├── PauseMenuState.java             # Màn hình Tạm dừng (Tiếp tục, Cài đặt, Về Menu)
│   ├── OutroStoryState.java            # Màn hình cắt cảnh kết truyện khi hoàn thành Màn 4 (B1 / ThesisBoss)
│   └── GameOverState.java              # Màn hình Thất bại (Chơi lại màn / Về Menu)
│
├── world/                              # [TẦNG THẾ GIỚI & ĐỒ THỊ PHÒNG]
│   ├── WorldGraph.java                 # Đồ thị các phòng (Node, Edge, điều kiện mở khóa, chuyển phòng)
│   ├── Room.java                       # Một căn phòng đơn vị: Platforms, Portals, Entities, floorY, pendingSpawns
│   ├── Portal.java                     # Cổng chuyển cảnh (vùng kích hoạt, phòng đích, tọa độ đích, trạng thái khóa)
│   ├── Platform.java                   # Sàn đứng & bệ nhảy nhiều tầng trong phòng
│   └── Direction.java                  # Enum hướng duy nhất (LEFT, RIGHT, UP, DOWN) — KHÔNG tạo EdgeDirection
│
├── entity/                             # [TẦNG THỰC THỂ TRÒ CHƠI]
│   ├── Entity.java                     # LỚP CƠ SỞ TRỪU TƯỢNG (x, y, w, h, vx, vy, alive, update, render, getHitbox)
│   ├── Player.java                     # Nhân vật sinh viên HUST (kế thừa Entity, implements Combatable)
│   ├── Interactable.java               # Interface chung cho mọi đối tượng tương tác [E] (NPC, Vật phẩm, Cổng)
│   │
│   ├── enemy/                          # Phân hệ Quái vật & Boss môn học
│   │   ├── Enemy.java                  # Lớp trừu tượng gốc cho quái/boss (kế thừa Entity, implements Combatable)
│   │   ├── EnemyFactory.java           # Factory khởi tạo quái/boss từ mã loại trong JSON
│   │   ├── TrainingDummy.java          # Bù nhìn luyện tập
│   │   ├── BasicEnemy.java             # Quái cơ bản
│   │   ├── FGradeEnemy.java            # Quái bay "Điểm F"
│   │   ├── FailedCourseEnemy.java      # Quái "Học Phần Rớt" (tách đôi khi chết)
│   │   ├── MiniFailedCourseEnemy.java  # Phân thân nhỏ từ FailedCourseEnemy
│   │   ├── PlatformEnemy.java          # Quái tuần tra trên bệ nhảy (Platform)
│   │   ├── GuardSquadSummoner.java     # Kẻ triệu hồi đội cận vệ theo GuardSquadProfile
│   │   ├── GuardMinionEnemy.java       # Lính gác cận chiến (Màn 1)
│   │   ├── CalculusDiveGuardEnemy.java # Lính gác lao bổ nhào (Màn 2)
│   │   ├── SlowAuraGuardEnemy.java     # Lính gác tỏa hào quang làm chậm
│   │   ├── HealerGuardEnemy.java       # Lính gác hồi máu hỗ trợ
│   │   ├── BomberGuardEnemy.java       # Lính gác cảm tử tự nổ
│   │   ├── PointerNodeEnemy.java       # Thực thể Con Trỏ nối dây hồi máu cho Boss (Màn 3)
│   │   ├── BugTargetEnemy.java         # Mục tiêu Bug trên bục nhảy để phá Khiên Deadline (Màn 4)
│   │   ├── MidtermSubBoss.java         # Boss phụ Giữa Kỳ (Màn 1)
│   │   ├── DerivativeSubBoss.java      # Boss phụ Đạo Hàm gia tốc (Màn 2)
│   │   ├── RecursiveSubBoss.java       # Boss phụ Phân thân Đệ quy (Màn 3)
│   │   ├── CourseBoss.java             # Lớp cha cho 4 Boss môn học
│   │   ├── AlgebraBoss.java            # Boss Màn 1: Đại Số Tuyến Tính
│   │   ├── CalculusBoss.java           # Boss Màn 2: Giải Tích
│   │   ├── DsaBoss.java                # Boss Màn 3: Cấu Trúc Dữ Liệu & Giải Thuật
│   │   ├── ThesisBoss.java             # Boss Màn 4: Đồ Án Tốt Nghiệp
│   │   │
│   │   ├── ai/                         # Strategy Pattern cho AI quái thường & chuyển pha
│   │   │   ├── EnemyAIStrategy.java    # Interface chiến lược hành vi AI
│   │   │   ├── ChaseStrategy.java      # Chiến lược đuổi theo mục tiêu
│   │   │   ├── ZigZagDiveStrategy.java # Chiến lược bay zic-zac lao xuống
│   │   │   ├── SplitBehaviorStrategy.java # Chiến lược phân thân
│   │   │   ├── GuardPatrolStrategy.java   # Chiến lược tuần tra bảo vệ trên sàn
│   │   │   ├── DsaPhaseStrategy.java      # Chiến lược chuyển pha Boss DSA
│   │   │   └── DesperateAttackStrategy.java # Chiến lược tấn công cuồng nộ khi thấp máu
│   │   │
│   │   └── boss/                       # Strategy Pattern phân hóa cơ chế 4 màn Boss
│   │       ├── InvulnerabilityRule.java          # Interface quy tắc Bất tử / Phá khiên (Midterm, Derivative, Recursive, Deadline)
│   │       ├── PhaseThresholdAction.java         # Interface tuyệt chiêu tụt mốc HP (KnockbackAoE, IntegralRain, PointerHealLink, SprintDash, WideBarrage)
│   │       ├── SupportZoneBehavior.java          # Interface vùng hỗ trợ / tia quét (MatrixLaser, AsymptotePull, InfiniteLoopRewind, DeadlineHybrid)
│   │       ├── GuardSquadProfile.java            # Strategy/Factory đội hình lính gác từng màn (100% không bắn đạn xa)
│   │       └── *Rule / *Action / *Behavior.java  # 13 lớp cài đặt cụ thể cho 4 màn Boss
│   │
│   └── npc/                            # Phân hệ Nhân vật NPC
│       ├── NPC.java                    # Lớp NPC thống nhất (kế thừa Entity, implements Interactable) — bỏ Npc/QuestNpc
│       └── GiangVienHuongDan.java      # NPC đặc thù (giảng viên hướng dẫn / nhiệm vụ cốt truyện)
│
├── combat/                             # [TẦNG CHIẾN ĐẤU, VA CHẠM & HAZARD ĐỊA HÌNH]
│   ├── Hitbox.java                     # Hộp va chạm AABB hình học & thuật toán intersects()
│   ├── AttackHitbox.java               # Vùng sát thương đòn đánh: damage, knockback, duration, AttackType
│   ├── AttackType.java                 # Enum phân loại chiêu: Thường [J], Nặng [K], Xoay [U], Super [I]...
│   ├── Combatable.java                 # Interface chiến đấu duy nhất (nhận sát thương, i-frames, CC) — KHÔNG tạo Damageable
│   ├── CombatManager.java              # Bộ máy tính sát thương, trừ giáp/đỡ đòn, knockback, CC & i-frames
│   ├── Projectile.java                 # Đạn / vật thể bay gây sát thương
│   ├── InfiniteLoopZone.java           # Lớp gốc vùng bẫy tròn trên sàn (làm chậm / rút máu)
│   ├── AsymptoteZone.java              # Kế thừa InfiniteLoopZone: Vùng Tiệm Cận hút vào tâm (Màn 2)
│   ├── RewindLoopZone.java             # Kế thừa InfiniteLoopZone: Vòng lặp while(true) giật ngược sau 2s + choáng (Màn 3)
│   ├── CombatHazard.java               # Lớp trừu tượng gốc cho mối nguy địa hình có pha Cảnh báo (Telegraph -> Active)
│   ├── LaserSweepHazard.java           # Kế thừa CombatHazard: Tia Laser quét sàn/bục/cột dọc (Màn 1 & 4)
│   ├── IntegralRainHazard.java         # Kế thừa CombatHazard: Mưa Tích Phân toàn phòng, nấp dưới gầm bục (Màn 2)
│   └── ShockwaveHazard.java            # Kế thừa CombatHazard: Sóng xung kích mặt đất 2 chiều (Màn 4)
│
├── item/                               # [TẦNG VẬT PHẨM & TÚI ĐỒ]
│   ├── Item.java                       # Lớp trừu tượng gốc của vật phẩm
│   ├── ConsumableItem.java             # Vật phẩm tiêu hao (hồi HP/MP)
│   ├── EquipmentItem.java              # Trang bị tăng chỉ số
│   ├── BanhMiD3.java                   # Vật phẩm hồi HP
│   ├── LonBoHuc.java                   # Vật phẩm hồi MP
│   ├── ButChi2B.java                   # Trang bị tăng sát thương
│   ├── TheSinhVien.java                # Trang bị tăng phòng thủ / máu tối đa
│   ├── Inventory.java                  # Túi đồ cố định ô (không bị dồn ô khi sử dụng)
│   └── ItemDropManager.java            # Quản lý vật phẩm rơi trên sàn & nhặt bằng [E]
│
├── graphics/                           # [TẦNG ĐỒ HỌA, SPRITE & RENDER CẢNH]
│   ├── AssetManager.java               # Singleton nạp & cache hình ảnh (hỗ trợ cả PNG & WebP)
│   ├── SpriteAnimation.java            # Bộ chạy hoạt ảnh cắt frame từ Sprite Sheet
│   ├── PlayerSpriteSet.java            # Tập hoạt ảnh các trạng thái của Player
│   ├── EnemySpriteSet.java             # Tập hoạt ảnh các loại Quái & 4 Boss môn học
│   ├── VfxSpriteSet.java               # Tập hiệu ứng kỹ năng, đạn, khiên, choáng
│   ├── HustWorldRenderer.java          # Vẽ nền bản đồ 5 khu vực HUST & cổng dịch chuyển
│   ├── HustCharacterRenderer.java      # Vẽ nhân vật/NPC dự phòng (procedural fallback khi thiếu sprite)
│   └── StoryCutsceneRenderer.java      # Vẽ cảnh minh họa & pixel art cho IntroStoryState và OutroStoryState (chống God Class)
│
├── ui/                                 # [TẦNG GIAO DIỆN NGƯỜI DÙNG - HUD, HỘI THOẠI & POPUPS]
│   ├── GameHUD.java                    # Thanh máu HP, năng lượng MP, trạng thái Dash/Block, thanh túi đồ
│   ├── DamagePopup.java                # Chữ số sát thương bay lên khi đánh trúng (KHÔNG đặt ở combat/)
│   ├── DialogueBox.java                # Khung hiển thị lời thoại phân nhánh kiểu RPG
│   ├── DialogueNode.java               # Nút nội dung một lượt thoại
│   ├── DialogueOption.java             # Lựa chọn trả lời & hành động kích hoạt (action)
│   └── StoryBanner.java                # Biểu ngữ giới thiệu tên chương & địa điểm khi vào phòng
│
├── audio/                              # [TẦNG ÂM THANH]
│   └── SoundManager.java               # Singleton quản lý BGM (MediaPlayer) & SFX (AudioClip), an toàn headless
│
├── data/                               # [TẦNG DỮ LIỆU JSON & LƯU TRỮ]
│   ├── LevelLoader.java                # Đọc tập trung world_graph.json, rooms/*.json & dialogues.json bằng Jackson
│   ├── WorldGraphData.java             # DTO cấu trúc đồ thị phòng
│   ├── RoomData.java                   # DTO cấu hình một phòng
│   ├── PlatformData.java               # DTO bệ nhảy / sàn
│   ├── PortalData.java                 # DTO cổng chuyển cảnh
│   ├── RelicData.java                  # DTO vật phẩm manh mối (relic) đặt trên bục nhảy của phòng
│   ├── EnemySpawnData.java             # DTO điểm xuất hiện quái/boss
│   ├── NpcData.java                    # DTO điểm xuất hiện NPC
│   ├── DialogueData.java               # DTO danh sách nút hội thoại
│   └── SaveManager.java                # [OPTIONAL — Mở rộng sau] Lưu/Tải tiến độ người chơi ra JSON
│
├── App.java                            # Điểm neo JavaFX Application (< 60 dòng: dựng GameWindow & chạy GameEngine)
└── Main.java                           # Bootstrap launcher (tránh lỗi JavaFX module path trên Windows/Linux)
```

> **Lưu ý về luồng chạy duy nhất:**
> `Main` → `App` → `core/GameWindow` + `core/GameEngine` (`AnimationTimer`, `InputManager`, `SoundManager`) → `state/GameStateManager` → `MainMenuState` → `IntroStoryState` → `PlayingState` ↔ `PauseMenuState` → `OutroStoryState` *(chiến thắng)* / `GameOverState` *(thất bại)*.  
> **Không** tạo thêm `core/GameLoop.java` hay `AnimationTimer` trực tiếp trong `App.java`.

---

### 2.2. Cấu trúc thư mục tài nguyên (`src/main/resources/`)

Tất cả tên file tài nguyên **bắt buộc viết chữ thường `snake_case`** (không dấu, không khoảng trắng, không chữ hoa):

```text
src/main/resources/
├── audio/
│   ├── bgm/                            # Nhạc nền (.mp3) — phát bằng MediaPlayer
│   │   └── bgm_menu.mp3                # (và các file bgm_* khác)
│   └── sfx/                            # Hiệu ứng âm thanh ngắn (.mp3 / .wav) — phát bằng AudioClip
│       ├── sfx_punch_normal.mp3
│       ├── sfx_punch_hard.mp3
│       ├── sfx_kick.mp3
│       ├── sfx_whoosh.mp3
│       ├── sfx_energy_shield.mp3
│       ├── sfx_force_field.mp3
│       ├── sfx_pick_up.mp3
│       └── sfx_collectable.mp3
│
├── data/                               # Bộ dữ liệu bản đồ & hội thoại chuẩn (5 map cốt truyện)
│   ├── world_graph.json                # Đồ thị liên kết 5 phòng & startRoom
│   ├── dialogues.json                  # Toàn bộ cây hội thoại phân nhánh NPC
│   └── rooms/                          # Chi tiết từng phòng (1280x720) — bỏ bộ 6 file *_year*.json cũ
│       ├── cong_parabol.json           # Cổng trường Parabol (Màn mở đầu)
│       ├── khuon_vien_c1.json          # Khuôn viên C1
│       ├── thu_vien_tqb.json           # Thư viện Tạ Quang Bửu
│       ├── stadium_hust.json           # Sân vận động Bách Khoa
│       └── toa_nha_b1.json             # Tòa nhà B1
│
└── images/                             # Thống nhất dùng images/ (không dùng sprites/)
    ├── characters/                     # Sprite nhân vật chính (player_*.png)
    ├── enemies/                        # Sprite quái & boss (enemy_*.png, boss_*.png)
    ├── items/                          # Biểu tượng vật phẩm (book_*.png, ...)
    ├── maps/                           # Ảnh nền 5 bản đồ 1280x720 (.webp / .png)
    └── vfx/                            # Hiệu ứng kỹ năng, đạn, khiên, choáng (vfx_*.png)
```

---

### 2.3. Cấu trúc kiểm thử tự động (`src/test/java/org/example/hustler/`)

```text
src/test/java/org/example/hustler/
├── SmokeTest.java                      # Kiểm tra khởi tạo cơ bản
├── WorldGraphTest.java                 # Kiểm thử đồ thị phòng & chuyển cảnh Portal
├── Member2FeaturesTest.java            # Kiểm thử Player, CombatManager, Inventory, ItemDrop
├── AudioAndAssetsTest.java             # Kiểm thử SoundManager & nạp ảnh/sprite an toàn headless
├── MenuAndLevelDesignTest.java         # Kiểm thử State, DialogueBox & đọc dữ liệu 5 map JSON
└── entity/
    └── enemy/
        ├── EnemyAndAiStrategyTest.java      # Kiểm thử EnemyFactory, Boss & các chiến lược AI
        └── StageBossDifferentiationTest.java # Kiểm thử phân hóa cơ chế 4 màn Boss & CombatHazard
```

---

### 2.4. Chuẩn Schema JSON (Tầng `data/`)

Mọi file JSON trong `src/main/resources/data/` được nạp duy nhất qua `data/LevelLoader` và tuân theo cấu trúc chuẩn sau:

1. **`world_graph.json`**:
   ```json
   {
     "startRoom": "cong_parabol",
     "rooms": [
       { "id": "cong_parabol", "file": "data/rooms/cong_parabol.json", "neighbors": ["khuon_vien_c1"] },
       { "id": "khuon_vien_c1", "file": "data/rooms/khuon_vien_c1.json", "neighbors": ["cong_parabol", "thu_vien_tqb"] }
     ]
   }
   ```
2. **`rooms/<room_id>.json`** (tọa độ luôn theo khung `1280 × 720`):
   ```json
   {
     "id": "khuon_vien_c1",
     "name": "Khuôn viên C1 - Màn 1/4",
     "width": 1280,
     "height": 720,
     "safeZone": false,
     "bgm": "corridor_action",
     "spawnPoint": { "x": 130, "y": 544 },
     "platforms": [
       { "x": 0, "y": 620, "width": 1280, "height": 100 }
     ],
     "relic": {
       "id": "relic_phu_hieu",
       "name": "Mảnh Phù Hiệu C1",
       "x": 884,
       "y": 316
     },
     "npcs": [
       { "id": "npc_sv_tinh_nguyen", "name": "SV Tình Nguyện K69", "x": 220, "y": 540, "action": "UNLOCK_TQB", "dialogueId": "dialogue_sv_tinh_nguyen" }
     ],
     "enemies": [
       { "type": "DiemF", "x": 540, "y": 310 },
       { "type": "BOSS_DAI_SO", "x": 860, "y": 510 }
     ],
     "portals": [
       { "id": "portal_c1_to_tqb", "x": 1165, "y": 515, "width": 65, "height": 105, "targetRoom": "thu_vien_tqb", "targetX": 130, "targetY": 544 }
     ]
   }
   ```
3. **`dialogues.json`**:
   ```json
   {
     "nodes": [
       {
         "id": "dialogue_cong_parabol",
         "speaker": "SV Tình Nguyện K69",
         "text": "Nội dung lời thoại...",
         "options": [
           { "label": "Lựa chọn trả lời", "nextNodeId": "parabol_minh_agree", "action": "UNLOCK_C1" }
         ]
       }
     ]
   }
   ```

---

## 3. Ma trận phân công trách nhiệm nhóm 5 người (5-Member Delegation Matrix)

Mỗi thành viên sở hữu rõ phạm vi package để giảm tối đa xung đột Git khi làm việc song song:

| Thành viên | Vai trò & Nhiệm vụ chính | Package & Thư mục phụ trách | File bàn giao cốt lõi |
| :--- | :--- | :--- | :--- |
| **Thành viên 1** *(Lead / Core, Combat Integration & Merge)* | **Hệ thống Lõi, Tương tác Player ↔ Quái & Tích hợp**<br>- Khởi tạo khung interface nền trên `main` (`Entity`, `Combatable`, `Interactable`)<br>- `GameWindow`, `GameEngine`, `InputManager`, `WorldGraph`, `Room`, `LevelLoader`<br>- Đấu nối & điều phối toàn bộ tương tác `Player` ↔ `Enemy`/`Boss`/`Projectile`/`CombatHazard`/`InfiniteLoopZone` ↔ `ItemDrop`/`Relic`/`Portal`/`Audio`/`VFX` qua `CombatManager` và `PlayingState` (va chạm, sát thương, CC Stun/Slow, khiên boss, rơi đồ, nhặt relic mở khóa phòng)<br>- Rà soát PR, giải quyết xung đột & kiểm soát merge về `main` | `org.example.hustler.core`<br>`org.example.hustler.world`<br>`org.example.hustler.data`<br>`entity/{Entity,Interactable}`<br>`combat/{Combatable,CombatManager}`<br>`state/PlayingState.java` | `GameEngine.java`<br>`WorldGraph.java`<br>`Room.java`<br>`CombatManager.java`<br>`PlayingState.java`<br>`LevelLoader.java` |
| **Thành viên 2** *(Player Mechanics & Items)* | **Nhân vật, Cấu trúc Đòn đánh & Túi đồ**<br>- Vật lý, điều khiển & bộ kỹ năng `Player` (Jump, Dash, Block, Combo)<br>- Định nghĩa hình học va chạm & đòn đánh (`Hitbox`, `AttackHitbox`, `AttackType`)<br>- Hệ thống vật phẩm, `Inventory`, `ItemDropManager` | `org.example.hustler.item`<br>`entity/Player.java`<br>`combat/{Hitbox,AttackHitbox,AttackType}` | `Player.java`<br>`Hitbox.java`<br>`AttackHitbox.java`<br>`Inventory.java`<br>`ItemDropManager.java` |
| **Thành viên 3** *(Enemy AI, Bosses & NPC Entity)* | **Quái vật, 4 Boss môn học, Hazard & Thực thể NPC**<br>- Quái, Boss phụ, 4 Boss môn học kế thừa `Enemy` (`Combatable`)<br>- Hệ Strategy AI (`entity/enemy/ai/`), cơ chế 4 màn Boss (`entity/enemy/boss/`) & `EnemyFactory`<br>- Đạn, vùng bẫy & mối nguy địa hình (`Projectile`, `InfiniteLoopZone`, `CombatHazard` + 5 lớp con)<br>- Thực thể `NPC` trong phòng (không viết khung UI hội thoại) | `org.example.hustler.entity.enemy`<br>`org.example.hustler.entity.enemy.ai`<br>`org.example.hustler.entity.enemy.boss`<br>`org.example.hustler.entity.npc`<br>`combat/{Projectile,InfiniteLoopZone,CombatHazard,*Zone,*Hazard}` | `Enemy.java`<br>`CourseBoss.java`<br>`EnemyFactory.java`<br>`InvulnerabilityRule.java`<br>`CombatHazard.java`<br>`NPC.java` |
| **Thành viên 4** *(Audio, Sprites & VFX)* | **Âm thanh & Hoạt họa Đồ họa**<br>- `SoundManager` (BGM `MediaPlayer` + SFX `AudioClip`)<br>- `AssetManager` (hỗ trợ PNG & WebP), `SpriteAnimation`, bộ SpriteSet nhân vật/quái/VFX<br>- Quản lý thư mục tài nguyên âm thanh & hình ảnh | `org.example.hustler.audio`<br>`org.example.hustler.graphics` *(trừ World/Character/StoryRenderer)*<br>`resources/audio/`<br>`resources/images/{characters,enemies,items,vfx}/` | `SoundManager.java`<br>`AssetManager.java`<br>`SpriteAnimation.java`<br>`PlayerSpriteSet.java`<br>`EnemySpriteSet.java` |
| **Thành viên 5** *(UI, States, Cutscenes & Level Design)* | **Giao diện, Trạng thái màn hình, Cắt cảnh & Thiết kế 5 Map**<br>- State Pattern màn hình (`MainMenuState`, `IntroStoryState`, `PauseMenuState`, `OutroStoryState`, `GameOverState`)<br>- HUD, `DamagePopup`, `DialogueBox` (hội thoại phân nhánh), `StoryBanner`<br>- Renderer cảnh HUST & cắt cảnh (`Hust*Renderer`, `StoryCutsceneRenderer`); 5 map JSON (kèm `"relic"`) + `dialogues.json` + ảnh nền map | `org.example.hustler.ui`<br>`org.example.hustler.state` *(Menu/Intro/Pause/Outro/GameOver)*<br>`graphics/{Hust*,StoryCutscene}Renderer.java`<br>`resources/data/`<br>`resources/images/maps/` | `GameStateManager.java`<br>`MainMenuState.java`<br>`IntroStoryState.java`<br>`OutroStoryState.java`<br>`DialogueBox.java`<br>`world_graph.json` & 5 map |

---

## 4. Các Interface & Abstract Class nền tảng (Interface Contracts)

Mọi thành viên (và trợ lý AI) khi viết hoặc mở rộng code **BẮT BUỘC** tuân thủ đúng chữ ký các hợp đồng sau:

### 4.1. Lớp cơ sở thực thể: `Entity`
Chỉ dùng **1 cờ sống duy nhất (`alive`)** và thống nhất vùng va chạm bằng **`Hitbox`**:

```java
package org.example.hustler.entity;

import javafx.scene.canvas.GraphicsContext;
import org.example.hustler.combat.Hitbox;

public abstract class Entity {
    protected double x, y;
    protected double width, height;
    protected double vx, vy;
    protected boolean alive = true;

    protected Entity(double x, double y, double width, double height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public abstract void update(double deltaTime);
    public abstract void render(GraphicsContext gc);

    public Hitbox getHitbox() {
        return new Hitbox(x, y, width, height);
    }

    public boolean isAlive() { return alive; }
    public void setAlive(boolean alive) { this.alive = alive; }
    // getters & setters (x, y, width, height, vx, vy)...
}
```

### 4.2. Giao diện chiến đấu duy nhất: `Combatable`
Thay thế hoàn toàn `Damageable`. Trả về sát thương thực tế (`double`) để hiển thị `DamagePopup` và cung cấp sẵn hook khống chế (CC):

```java
package org.example.hustler.combat;

public interface Combatable {
    double takeDamage(double incomingDamage, double knockbackX, double knockbackY);
    boolean isAlive();
    boolean isInvincible();
    Hitbox getHitbox();
    double getHp();
    double getMaxHp();

    default void applySlow(double duration, double slowFactor) {}
    default void applyStun(double duration) {}
    default boolean isSlowed() { return false; }
    default boolean isStunned() { return false; }
}
```

### 4.3. Giao diện tương tác dùng chung: `Interactable`
Đặt tại `org.example.hustler.entity` để cả `entity/npc/NPC`, `item/ItemDropManager` và `world/Portal` đều sử dụng được mà không phụ thuộc chéo package; dùng `renderPrompt(...)` để tránh trùng tên với `Entity.render(gc)`:

```java
package org.example.hustler.entity;

import javafx.scene.canvas.GraphicsContext;
import org.example.hustler.combat.Hitbox;

public interface Interactable {
    Hitbox getInteractionBounds();
    boolean isPlayerInRange(Player player);
    void onInteract(Player player);
    String getPromptText(); // Ví dụ: "[E] Nói chuyện", "[E] Nhặt đồ", "[E] Qua cổng"
    void renderPrompt(GraphicsContext gc, Player player);
}
```

### 4.4. Giao diện trạng thái màn hình: `GameState`
```java
package org.example.hustler.state;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;

public interface GameState {
    void enter();
    void handleKeyPressed(KeyEvent e);
    default void handleKeyReleased(KeyEvent e) {}
    default void handleMouseMoved(MouseEvent e) {}
    void handleMouseClicked(MouseEvent e);
    void update(double deltaTime);
    void render(GraphicsContext gc);
    void exit();
}
```

### 4.5. Đơn vị phòng chơi: `Room`
Hỗ trợ nhiều tầng sàn (`Platform`) và hàng đợi sinh thực thể (`pendingSpawns`) giúp Boss triệu hồi quái/đạn an toàn ngay trong lúc `update()` mà không gây `ConcurrentModificationException`:

```java
package org.example.hustler.world;

import javafx.scene.canvas.GraphicsContext;
import org.example.hustler.entity.Entity;
import org.example.hustler.entity.Player;
import java.util.ArrayList;
import java.util.List;

public class Room {
    private final String id;
    private final String name;
    private final double floorY;
    private final List<Platform> platforms = new ArrayList<>();
    private final List<Portal> portals = new ArrayList<>();
    private final List<Entity> entities = new ArrayList<>();
    private final List<Entity> pendingSpawns = new ArrayList<>();

    public void spawnEntity(Entity entity) {
        if (entity != null) pendingSpawns.add(entity);
    }

    public void update(double dt, Player player) {
        for (Entity e : entities) {
            if (e.isAlive()) e.update(dt);
        }
        if (!pendingSpawns.isEmpty()) {
            entities.addAll(pendingSpawns);
            pendingSpawns.clear();
        }
        entities.removeIf(e -> !e.isAlive());
    }

    public void render(GraphicsContext gc, Player player) {
        for (Entity e : entities) {
            if (e.isAlive()) e.render(gc);
        }
    }
}
```

---

## 5. Quy chuẩn bắt buộc cho Người và AI Coder

1. **Chống God Class (`App.java` & các lớp nghiệp vụ)**:
   - `App.java` chỉ được chứa **dưới 60 dòng code** (khởi tạo `GameWindow` + `GameEngine`). Không viết `AnimationTimer`, xử lý phím hay logic vẽ vào `App.java`.
   - Khuyến nghị tách class phụ ngay khi một class vượt **~500 dòng** hoặc ôm quá 2 trách nhiệm (ví dụ: không để `PlayingState` tự parse JSON — phải gọi `data/LevelLoader`; không để `ui/` vẽ bản đồ — phải gọi `graphics/HustWorldRenderer`; không để `IntroStoryState`/`OutroStoryState` tự vẽ pixel art — phải gọi `graphics/StoryCutsceneRenderer`).
2. **Không hardcode tọa độ ngoài chuẩn `1280 × 720`**:
   - Mọi vị trí sàn, bệ nhảy, cổng, điểm spawn phải đọc từ file JSON qua `LevelLoader` hoặc hằng số logic của `GameWindow` / `Room.getFloorY()`.
3. **Cross-Platform Parity (Linux & Windows)**:
   - Tên file trong `src/main/resources/` phải là chữ thường `snake_case` và khớp chính xác từng chữ hoa/thường trong code Java.
   - Luôn nạp tài nguyên qua classpath (`getClass().getResourceAsStream("/images/...")`, `getResource("/audio/...")`); tuyệt đối không dùng đường dẫn tuyệt đối OS (`C:\...`, `/home/...`) hay `new File(...)`.
4. **Cấm đưa file Demo/Showcase vào `src/main/java/` khi merge**:
   - Không merge các file thử nghiệm riêng như `*Demo*`, `*Showcase*`, `PlayingDemoState.java`, `AudioAssetsDemoLauncher.java`, `AudioAssetsShowcaseApp.java` vào nhánh tích hợp hoặc `main`. Nếu cần màn hình test nhanh, đặt ở nhánh cá nhân hoặc trong `src/test/`.
5. **Thống nhất Dependency trong `pom.xml`**:
   - Nền tảng chuẩn: **Java 21 LTS**, Maven Wrapper (`mvnw` / `mvnw.cmd`).
   - Bộ thư viện chuẩn: `javafx-controls`, `javafx-fxml`, `javafx-media` (cho BGM `MediaPlayer`), `jackson-databind` (đọc JSON), `webp-imageio` (đọc ảnh map `.webp`), `junit-jupiter` (Unit Test). Không tự ý thêm/đổi phiên bản thư viện khi chưa thống nhất nhóm.
6. **Quy trình nhánh Git & Kiểm thử tự động (Unit Test)**:
   - Mọi nhánh tính năng mới phải tách từ `main` (sau khi đã cập nhật `ARCHITECTURE.md` v2.1); dọn dẹp các nhánh cũ bị thay thế sau khi đồng bộ xong.
   - Mọi tính năng mới đều phải có Unit Test tương ứng trong `src/test/java/org/example/hustler/` và đảm bảo `./mvnw test` (Linux/macOS) hoặc `.\mvnw.cmd test` (Windows) luôn **BUILD SUCCESS**.
