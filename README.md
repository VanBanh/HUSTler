# HUSTler — OOP Project

[![Tải bản mới nhất trên GitHub Releases](https://img.shields.io/badge/Download-HUSTler%20v1.0.0%20(.exe)-B82925?style=for-the-badge&logo=github)](https://github.com/VanBanh/HUSTler/releases/latest)

Dự án game 2D được phát triển bằng Java của nhóm 10 môn học Lập trình hướng đối tượng (OOP).

Repository này lưu trữ mã nguồn, tài nguyên, tài liệu và các cấu hình cần thiết để các thành viên cùng phát triển dự án.

> 📐 **QUY CHUẨN KIẾN TRÚC & PHÂN CÔNG NHIỆM VỤ**:  
> Đọc kỹ tài liệu **[ARCHITECTURE.md](ARCHITECTURE.md)** trước khi viết code. Tài liệu này quy định cấu trúc package chuẩn OOP, ranh giới trách nhiệm cho từng thành viên trong nhóm 5 người, và chỉ dẫn cho các trợ lý AI để tránh xung đột mã nguồn.

## 1. Công nghệ sử dụng

- **Ngôn ngữ:** Java (JDK mục tiêu: **Java 21 LTS**)
- **Thư viện đồ họa & GUI:** JavaFX 21 (`javafx-controls`, `javafx-fxml`)
- **Xử lý dữ liệu:** Jackson Databind 2.18 (đọc/ghi dữ liệu JSON cho Game Map, Room, Quest)
- **Kiểm thử:** JUnit 5 (`junit-jupiter`)
- **Build tool:** Apache Maven 3.9+ thông qua **Maven Wrapper** tích hợp sẵn (`mvnw`, `mvnw.cmd`)
- **IDE khuyến nghị:** IntelliJ IDEA
- **Quản lý mã nguồn:** Git và GitHub

> **Lưu ý:** Dự án đã tích hợp sẵn **Maven Wrapper**. Thành viên **không cần cài đặt Maven thủ công** lên máy tính mà sẽ dùng script `mvnw` (Linux/macOS) hoặc `mvnw.cmd` (Windows) để đảm bảo 100% đồng nhất môi trường build.

## 2. Cài đặt môi trường

Trước khi làm việc, mỗi thành viên cần chuẩn bị:

1. **JDK 21 LTS:** Cài đặt Java 21 LTS (khuyến nghị [Eclipse Temurin 21](https://adoptium.net/temurin/releases/?version=21) hoặc [Amazon Corretto 21](https://aws.amazon.com/corretto/)).
2. **IntelliJ IDEA:** Dùng để mở, chỉnh sửa, build và chạy project.
3. **Git:** Dùng để quản lý mã nguồn và đồng bộ với GitHub.
4. **Tài khoản GitHub:** Được cấp quyền truy cập repository của nhóm.

Kiểm tra Git và Java bằng terminal (PowerShell trên Windows hoặc Terminal trên Linux):

```bash
git --version
java -version
javac -version
```

Kết quả `java -version` và `javac -version` cần hiển thị phiên bản `21.x.x`.

Thành viên cần khai báo tên và email để Git ghi nhận tác giả của các commit:

```bash
git config --global user.name "Tên của bạn"
git config --global user.email "email-cua-ban@example.com"
```

Ví dụ:

```bash
git config --global user.name "Nguyen Van A"
git config --global user.email "nguyenvana@example.com"
```

## 3. Clone, mở và chạy project

### Bước 1. Clone repository

Mở terminal tại thư mục muốn lưu dự án và chạy:

```bash
git clone https://github.com/VanBanh/HUSTler.git
cd HUSTler
```

### Bước 2. Mở bằng IntelliJ IDEA

1. Mở IntelliJ IDEA.
2. Chọn **Open** và chọn thư mục `HUSTler` vừa clone.
3. IntelliJ sẽ tự động nhận diện `pom.xml` và tải các thư viện Maven (chờ thanh tiến trình dưới cùng hoàn tất).
4. Vào **File → Project Structure → Project**:
   - **SDK:** Chọn JDK 21 đã cài trên máy.
   - **Language level:** Chọn `21 - Pattern matching for switch, record patterns, etc.`
5. Vào **Settings / Preferences → Build, Execution, Deployment → Build Tools → Maven**:
   - Mục **Maven home path**: Chọn `Use Maven wrapper` (IntelliJ sẽ dùng đúng cấu hình wrapper của nhóm).

### Bước 3. Chạy kiểm thử và khởi động ứng dụng

#### Cách 1: Chạy bằng dòng lệnh qua Maven Wrapper (Khuyên dùng)

- **Trên Linux / macOS:**
  ```bash
  ./mvnw test          # Chạy kiểm thử tự động (Unit Tests)
  ./mvnw javafx:run    # Khởi chạy cửa sổ game (1920x1080)
  ```
  *(Nếu dùng Linux Wayland thuần, bạn có thể gõ `DISPLAY=:0 ./mvnw javafx:run` nếu cần).*

- **Trên Windows (PowerShell / Command Prompt):**
  ```powershell
  .\mvnw.cmd test          # Chạy kiểm thử tự động (Unit Tests)
  .\mvnw.cmd javafx:run    # Khởi chạy cửa sổ game (1920x1080)
  ```

#### Cách 2: Chạy trực tiếp bên trong IntelliJ IDEA

1. Điều hướng đến file [`src/main/java/org/example/hustler/Main.java`](src/main/java/org/example/hustler/Main.java).
2. Nhấn vào biểu tượng tam giác màu xanh lá cây (**Run**) ở lề trái cạnh dòng `public class Main` hoặc `public static void main(...)`.
3. Cửa sổ game độ phân giải logic $1920 \times 1080$ (tự co giãn vừa màn hình) sẽ xuất hiện. Nhấn phím `ESC` hoặc nút $X$ để đóng cửa sổ.

### Bước 4. Lưu ý quan trọng khi phát triển đa nền tảng (Linux & Windows)

Nhóm phát triển kết hợp giữa Linux và Windows, vì vậy mọi người cần tuyệt đối tuân thủ 2 nguyên tắc sau để tránh lỗi sập game (crash):

1. **Phân biệt chữ HOA / chữ thường trong tên file (Case Sensitivity):**
   - Hệ thống file trên Linux phân biệt hoa/thường (`Player.png` khác `player.png`), trong khi Windows thì không.
   - Code chạy được trên Windows nhưng có thể **crash ngay lập tức trên Linux** nếu gõ sai chữ hoa/thường.
   - **Quy ước:** Tất cả tên file tài nguyên (ảnh, âm thanh, map JSON) đặt trong `src/main/resources/` phải viết **chữ thường**, dùng dấu gạch dưới (ví dụ: `player_idle.png`, `d3_corridor.json`).
2. **Quy tắc nạp tài nguyên (Asset Loading):**
   - Tuyệt đối **không** dùng đường dẫn tuyệt đối (như `C:\Users\...` hoặc `/home/...`) và **không** dùng dấu gạch chéo ngược `\` của Windows.
   - Luôn nạp tài nguyên thông qua Classpath của Java:
     ```java
     // Chuẩn cho cả Windows và Linux:
     InputStream is = getClass().getResourceAsStream("/data/rooms/d3_lobby.json");
     Image sprite = new Image(getClass().getResourceAsStream("/images/player.png"));
     ```

## 4. Quy tắc làm việc với Git và GitHub

### 4.1. Nguyên tắc chung

- `main` là nhánh chính, chỉ chứa code đã được kiểm tra và tương đối ổn định.
- Không tự ý push trực tiếp lên `main`.
- Mỗi tính năng, bugfix hoặc nhiệm vụ nên được thực hiện trên một nhánh riêng.
- Không chỉnh sửa code trực tiếp trên nhánh của thành viên khác nếu chưa thống nhất.
- Trước khi bắt đầu công việc mới, hãy đồng bộ với repository mới nhất.
- Không commit các file build, cấu hình cá nhân, thông tin bí mật hoặc những file không thuộc mã nguồn dự án.
- Không tự ý đổi cấu trúc kiến trúc, phiên bản JDK, dependency hoặc build system khi chưa trao đổi với nhóm.

### 4.2. Quy trình làm việc cho mỗi nhiệm vụ

**Bước 1 — Cập nhật nhánh chính**

```bash
git switch main
git pull origin main
```

**Bước 2 — Tạo nhánh riêng**

```bash
git switch -c feature/ten-tinh-nang
```

Ví dụ:

```bash
git switch -c feature/player-movement
```

Một số quy ước đặt tên nhánh:

- `feature/...`: Phát triển tính năng mới.
- `fix/...`: Sửa lỗi.
- `refactor/...`: Tái cấu trúc code.
- `docs/...`: Cập nhật tài liệu.

**Bước 3 — Code và kiểm tra**

- Chỉ sửa những phần liên quan đến nhiệm vụ được giao.
- Kiểm tra code biên dịch và chạy được trong phạm vi có thể.
- Không đưa code chưa hoàn thiện hoặc không rõ nguồn gốc vào nhánh chính.
- Không commit file tạm, file build hoặc thông tin nhạy cảm.

**Bước 4 — Commit thay đổi**

Intellij: Ctrl + K -> tích vào các thư mục cần đổi -> viết comment -> commit / commit and .

```bash
git add <FILES_TO_COMMIT>
git add . (add toan bo file da chinh sua)
git commit -m "feat: add player movement"
```

Thay `<FILES_TO_COMMIT>` bằng những file thực sự cần commit.

Quy ước commit message:

- `feat:` Thêm tính năng.
- `fix:` Sửa lỗi.
- `refactor:` Cải thiện cấu trúc code.
- `docs:` Cập nhật tài liệu.
- `test:` Thêm hoặc sửa kiểm thử.
- `chore:` Công việc cấu hình hoặc bảo trì.

Commit message cần ngắn gọn, mô tả đúng thay đổi. Không sử dụng những nội dung chung chung như `update`, `fix code`, `test` nếu không có mô tả cụ thể.

**Bước 5 — Push nhánh lên GitHub**

```bash
git push -u origin feature/ten-tinh-nang
```

**Bước 6 — Tạo Pull Request**

1. Mở repository trên GitHub.
2. Tạo Pull Request từ nhánh vừa làm vào `main`.
3. Mô tả nội dung đã thực hiện, cách kiểm thử và những vấn đề còn tồn tại.
4. Chờ trưởng nhóm hoặc thành viên được phân công review.
5. Chỉ merge sau khi các vấn đề quan trọng đã được giải quyết.

Sau khi Pull Request được merge, cập nhật `main` và tạo nhánh mới cho nhiệm vụ tiếp theo.

## 5. Quy tắc code Java

- Đặt tên class theo `PascalCase`, ví dụ `PlayerController`.
- Đặt tên biến và method theo `camelCase`, ví dụ `playerPosition`.
- Hằng số dùng `UPPER_SNAKE_CASE` khi phù hợp, ví dụ `MAX_HEALTH`.
- Mỗi class nên có trách nhiệm rõ ràng; tránh gom toàn bộ logic game vào một class duy nhất.
- Tách biệt các phần như xử lý input, logic game, hiển thị, tài nguyên và quản lý trạng thái khi kiến trúc dự án yêu cầu.
- Giữ code dễ đọc, nhất quán về format và có comment khi logic khó hiểu.
- Không tự ý đổi tên hoặc xóa class, method, package đang được các phần khác sử dụng.
- Khi thay đổi interface hoặc cấu trúc dùng chung, cần trao đổi với các thành viên liên quan.

## 6. Quy tắc phối hợp và phân công

- Mỗi nhiệm vụ cần có người phụ trách và phạm vi công việc rõ ràng.
- Trước khi code một module mới, hãy trao đổi về interface và cách module đó tương tác với các phần khác.
- Nếu cần sửa file đang được nhiều thành viên sử dụng, hãy thông báo trước để tránh xung đột.
- Khi gặp lỗi hoặc bị chặn, hãy thông báo sớm thay vì âm thầm thay đổi kiến trúc.
- Thành viên hoàn thành nhiệm vụ cần cập nhật trạng thái công việc và mô tả kết quả.
- Trưởng nhóm chịu trách nhiệm thống nhất kiến trúc, xử lý các thay đổi ảnh hưởng nhiều module và kiểm soát việc merge vào `main`.

## 7. Sử dụng AI hỗ trợ lập trình

AI coding assistant được phép sử dụng để hỗ trợ phân tích, thiết kế, viết code, tìm lỗi và tạo kiểm thử.

Tuy nhiên, mỗi thành viên phải:

- Hiểu được code do AI tạo ra trước khi đưa vào nhánh chung.
- Kiểm tra tính đúng đắn, khả năng tương thích và ảnh hưởng đến các module khác.
- Không chấp nhận một thay đổi lớn chỉ vì AI cho rằng nó đúng.
- Không để AI tự ý thay đổi kiến trúc, build system hoặc code của thành viên khác khi chưa thống nhất.
- Không đưa token, mật khẩu, khóa API hoặc dữ liệu nhạy cảm vào prompt.

AI là công cụ hỗ trợ, không thay thế trách nhiệm kiểm tra và hiểu mã nguồn của người viết.

## 8. Xử lý conflict và lỗi Git

Khi xảy ra conflict:

1. Dừng các thao tác có thể ghi đè thay đổi.
2. Kiểm tra file bị conflict và nội dung của từng phía.
3. Trao đổi với thành viên liên quan nếu chưa hiểu ý nghĩa của thay đổi.
4. Giải quyết conflict, kiểm tra lại code và tiếp tục quy trình Git.

Không sử dụng các lệnh như `git reset --hard` hoặc `git push --force` một cách tùy tiện. Không xóa thay đổi của người khác chỉ để làm cho Git hết báo lỗi.

Nếu không chắc chắn, hãy gửi trạng thái Git và thông báo lỗi cho trưởng nhóm trước khi tiếp tục.

## 9. Các file không được đưa lên GitHub

Không commit:

- Thư mục build Maven như `target/`.
- Cache, file tạm và log không thuộc dự án.
- Cấu hình cá nhân của IDE.
- File chứa mật khẩu, token, khóa API hoặc thông tin nhạy cảm.
- Thư viện đã tải về mà Maven có thể tự quản lý.
- Các file hệ điều hành không cần thiết.

Trước khi commit, kiểm tra:

```bash
git status
git diff
```

Nếu một file đã được Git theo dõi từ trước, việc thêm nó vào `.gitignore` không tự động ngừng theo dõi file đó.

## 10. Quy trình cập nhật và đóng góp

Mỗi thành viên chịu trách nhiệm cập nhật code của mình, kiểm thử trước khi tạo Pull Request và phản hồi các yêu cầu review.

Mọi thay đổi ảnh hưởng đến cấu trúc chung của dự án cần được trao đổi trước khi thực hiện.

**Mục tiêu chung:** giữ repository sạch, code dễ đọc, các module có thể tích hợp với nhau và mọi thành viên đều hiểu phần việc mình đóng góp.

---

*README này sẽ tiếp tục được cập nhật khi kiến trúc game, cách chạy ứng dụng và quy trình phát triển được thống nhất đầy đủ.*
