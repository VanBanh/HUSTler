# HUSTler: Học Kỳ Cuối — Con Đường Bách Khoa

> **Bài tập lớn môn Lập trình Hướng đối tượng (OOP) — Nhóm 10 (Đại học Bách Khoa Hà Nội)**  
> Game hành động đi cảnh 2D (*Action-Platformer*) viết bằng **Java 21 & JavaFX 21**, đưa người chơi hóa thân thành sinh viên **Minh Khôi** chinh phục 5 năm học tại khuôn viên Bách Khoa — từ đại cương cho tới lễ bảo vệ Đồ Án Tốt Nghiệp.

[![Tải bản mới nhất trên GitHub Releases](https://img.shields.io/badge/Download-HUSTler%20v1.0.0%20(.exe)-B82925?style=for-the-badge&logo=github)](https://github.com/VanBanh/HUSTler/releases/latest)

---

## 🎮 Tải game & Chơi ngay (Windows 10 / 11 — 64-bit)

Bạn **không cần cài Java**, không cần giải nén và không cần cài đặt công cụ lập trình:

1. Nhấn vào nút đỏ ở trên hoặc vào mục **[Releases](https://github.com/VanBanh/HUSTler/releases)** *(bên phải trang chủ GitHub)*.
2. Kéo xuống phần **Assets** và tải về file **`HUSTler.exe`**.
3. **Nhấn đúp vào `HUSTler.exe`** để mở game ngay lập tức!
   - Lần mở đầu tiên game tự chuẩn bị trong khoảng **~2 giây**; từ các lần sau sẽ vào game tức thì.
   - **Lưu ý Windows SmartScreen:** Vì file `.exe` của dự án sinh viên chưa có chữ ký số thương mại, nếu Windows hiện cảnh báo *"Windows protected your PC"*, bạn chỉ cần chọn **More info** (Thông tin thêm) → **Run anyway** (Vẫn chạy).

*(Người dùng **macOS / Linux** có thể chạy trực tiếp từ mã nguồn bằng JDK 21 qua `./mvnw javafx:run` ở mục bên dưới.)*

---

## ✨ Giới thiệu & Các yếu tố cơ bản của game

- **Chiến dịch 5 Chương — 11 Bản đồ Bách Khoa:** Phiêu lưu qua các địa danh quen thuộc: *Cổng Parabol, Căn Tin D3, Giảng Đường D3, Thư Viện Tạ Quang Bửu, Phòng Máy Lab, SVĐ Bách Khoa, Phòng KTX B9, Khuôn Viên C1, Phòng Nghiên Cứu LAB 104, Giảng Đường B1* và *Hành Lang Tốt Nghiệp*.
- **Hệ thống Boss, Sub-Boss & Quái vật học đường:**
  - **6 Boss chính:** *Đại Số Tuyến Tính, Giải Tích 1, CTDL & GT, Bản Ngã Hoài Nghi (The Doubt), Kẻ Cầu Toàn (The Perfectionist)* và Trùm Cuối *Hội Đồng Đồ Án Tốt Nghiệp (Thesis Boss)*.
  - **3 Sub-Boss mở khiên:** *Kỳ Thi Giữa Kỳ*, *Đạo Hàm Bậc Cao*, *Bản Thể Đệ Quy*, đi kèm đội **Lính Hộ Vệ** (*Lính Gác, Lính Bay, Lính Cảm Tử, Lính Hồi Máu, Lính Làm Chậm*) cùng quái **Điểm F**, **Trượt Môn**.
- **Chỉ số chiến đấu & 4 Mức độ khó động:** Quản lý **HP** (Máu), **MP** (Năng lượng dùng chiêu `U`/`I`) và **Shield HP** (Độ bền khiên `S`). Có thể đổi nóng giữa **4 mức độ khó** (*Dễ → Bình Thường → Khó → Ác Mộng*) ngay trong menu `ESC`.
- **Vật phẩm & Trang bị đặc trưng Bách Khoa (Túi đồ 6 ô):**

| Vật phẩm | Loại | Hiệu ứng |
| :--- | :---: | :--- |
| **Bánh Mì D3** | Tiêu hao | Hồi phục **+30 HP** tức thì |
| **Lon Bò Húc** | Tiêu hao | Tăng **+60 tốc độ chạy (SPD)** *(tối đa 480)* và hồi **+15 HP** |
| **Bút Chì 2B** | Trang bị | Tăng **+15 sức tấn công (ATK)** |
| **Thẻ Sinh Viên HUST** | Trang bị | Tăng **+8 phòng thủ (DEF)** và **+20 Max HP** |

---

## 🕹️ Hướng dẫn chơi & Phím điều khiển

| Phím | Chức năng |
| :---: | :--- |
| **`A` / `D`** hoặc **`←` / `→`** | Di chuyển trái / phải |
| **`W` / `Space` / `↑`** | Nhảy / Nhảy kép (*Double Jump*) |
| **`↓`** | Tụt xuống xuyên qua các bục cao |
| **`J`** | Combo 3 đòn cận chiến trên đất / **Đá xoáy 360°** khi đang trên không |
| **`K`** | Chưởng tầm xa tự nhắm (bắn đạn **π**) |
| **`L`** | Lướt nhanh **Dash** (có khung hình bất tử né đòn) |
| **`Giữ S`** | Bật **Khiên năng lượng 360°** (chặn sát thương theo thanh *Shield HP*) |
| **`U`** | **Bão Khí** diện rộng — gây sát thương & làm chậm kẻ địch |
| **`I`** | **Siêu Chưởng** — tiêu hao năng lượng MP, gây sát thương lớn & **làm choáng Boss** |
| **`E`** | Trò chuyện với NPC, nhặt vật phẩm / Kỷ vật (*Relic*) & đi qua cổng sang bản đồ mới |
| **`1` – `6`** | Dùng vật phẩm tiêu hao hoặc trang bị trong Túi đồ 6 ô |
| **`ESC`** | Tạm dừng, chỉnh âm lượng & đổi nóng **4 mức độ khó** |

### Mẹo chơi nhanh
- **Phá Khiên Bất Tử của Boss:** Khi Boss bật khiên bất tử (đầu trận hoặc theo chu kỳ), hãy **hạ Sub-Boss hoặc Bug mục tiêu** xuất hiện trên sân trước để phá khiên rồi mới dồn sát thương vào Boss chính.
- **Khám phá cốt truyện:** Nói chuyện với NPC (bạn bè, thầy hướng dẫn, giảng viên) và thu thập **Kỷ vật (*Relic*)** ở mỗi bản đồ để theo dõi trọn vẹn câu chuyện *Học Kỳ Cuối*.
- **Tận dụng địa hình & phòng thủ:** Kết hợp nhảy kép (`Space`), tụt bục (`↓`), lướt `L` và giữ khiên `S` để né các đòn đặc trưng của Boss (tia laser quét, mưa tích phân, vòng lặp tua ngược, sóng xung kích).

---

## 🛠️ Công nghệ, Kiến trúc OOP & Chạy từ mã nguồn

### Công nghệ sử dụng
- **Ngôn ngữ & Runtime:** Java 21 LTS
- **Đồ họa & Âm thanh:** JavaFX 21 (`javafx-controls`, `javafx-fxml`, `javafx-media`)
- **Dữ liệu & Bản đồ:** Jackson Databind 2.18 (Data-Driven JSON cho 11 phòng, hội thoại & đồ thị bản đồ)
- **Kiểm thử & Đóng gói:** JUnit 5 (**81 unit tests**), Maven Wrapper (`mvnw` / `mvnw.cmd`), `maven-shade-plugin` & `jpackage`

### Điểm nổi bật về Thiết kế Hướng đối tượng (OOP)
- **State Pattern:** Quản lý chuyển đổi mượt giữa các màn hình (`MainMenuState`, `IntroStoryState`, `IntegratedPlayingState`, `ChapterTransitionState`, `PauseMenuState`, `GameOverState`, `OutroStoryState`).
- **Strategy Pattern:** Tách biệt AI di chuyển/tấn công của quái (`ZigZagDiveStrategy`, `SplitBehaviorStrategy`, `GuardPatrolStrategy`, `DsaPhaseStrategy`) và cơ chế khiên/vùng hỗ trợ/pha của từng Boss.
- **Factory Pattern:** Khởi tạo linh hoạt toàn bộ Boss, Sub-Boss và Lính Hộ Vệ từ dữ liệu JSON qua `EnemyFactory`.
- **Singleton & Defensive Programming:** `SoundManager` và `AssetManager` quản lý cache tập trung, tự động bỏ qua an toàn khi thiếu âm thanh và chuyển sang *Fallback Rendering* nếu thiếu ảnh.

### Chạy từ mã nguồn (Dành cho giảng viên & lập trình viên)

Yêu cầu **JDK 21 LTS** *(không cần cài Maven — dự án đã tích hợp sẵn Maven Wrapper)*:

```bash
git clone https://github.com/VanBanh/HUSTler.git
cd HUSTler
```

- **Windows (PowerShell / CMD):**
  ```powershell
  .\mvnw.cmd test        # Chạy toàn bộ 81 unit tests
  .\mvnw.cmd javafx:run  # Khởi chạy game (1280x720)
  ```
- **Linux / macOS:**
  ```bash
  chmod +x mvnw
  ./mvnw test            # Chạy toàn bộ 81 unit tests
  ./mvnw javafx:run      # Khởi chạy game (1280x720)
  ```

---

## 📚 Tài liệu dự án

- 📐 **[ARCHITECTURE.md](ARCHITECTURE.md)** — Quy chuẩn kiến trúc OOP, cấu trúc package và phân công nhiệm vụ 5 thành viên.
- 🤝 **[CONTRIBUTING.md](CONTRIBUTING.md)** — Hướng dẫn cài đặt IntelliJ IDEA, lưu ý đa nền tảng Linux/Windows, quy tắc Git/PR và quy chuẩn code của nhóm.
