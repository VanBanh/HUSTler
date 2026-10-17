# HUSTler — OOP Project

Dự án game 2D được phát triển bằng Java của nhóm 10 môn học Lập trình hướng đối tượng (OOP).

Repository này lưu trữ mã nguồn, tài nguyên, tài liệu và các cấu hình cần thiết để các thành viên cùng phát triển dự án.

## 1. Công nghệ sử dụng

- **Ngôn ngữ:** Java
- **JDK mục tiêu:** javac 27 (mở powershell gõ "java --version", "javac --version" để check)
- **Build tool:** Apache Maven
- **IDE khuyến nghị:** IntelliJ IDEA
- **Quản lý mã nguồn:** Git và GitHub

> Tất cả thành viên cần sử dụng cùng phiên bản JDK và tuân thủ cấu hình Maven của repository. Không tự ý thay đổi phiên bản Java hoặc các thư viện dùng chung.

## 2. Cài đặt môi trường

Trước khi làm việc, hãy cài đặt:

1. **JDK:** Cài đúng phiên bản Java được nhóm thống nhất.
2. **IntelliJ IDEA:** Dùng để mở, chỉnh sửa, build và chạy project.
3. **Git:** Dùng để quản lý mã nguồn và đồng bộ với GitHub.
4. **Tài khoản GitHub:** Được cấp quyền truy cập repository.

Kiểm tra Git và Java bằng terminal:

```bash
git --version
java -version
javac -version
```

Các lệnh trên dùng được trong terminal Linux và Windows nếu công cụ đã được cài đặt và cấu hình đúng.

Thành viên cần khai báo tên và email để Git ghi nhận tác giả của các commit.

Mở Terminal và chạy:

```bash
git config --global user.name "Tên của bạn"
git config --global user.email "email-cua-ban@example.com"
```

Ví dụ:

```bash
git config --global user.name "Nguyen Van A"
git config --global user.email "nguyenvana@example.com"
```

**Lưu ý:**
- Thay tên và email ví dụ bằng thông tin của bạn.
- Nên dùng email đã liên kết với tài khoản GitHub để commit được hiển thị đúng tác giả trên GitHub.
- Nếu muốn giữ riêng tư, có thể dùng địa chỉ email `noreply` do GitHub cung cấp trong Settings → Emails.
- Tùy chọn `--global` áp dụng cấu hình cho tất cả repository của người dùng trên máy hiện tại. Mỗi thành viên tự cấu hình trên máy mình.

Kiểm tra cấu hình:

```bash
git config --global user.name
git config --global user.email
```

Lưu ý rằng `user.name` và `user.email` chỉ xác định thông tin tác giả của commit, **không phải** thông tin đăng nhập GitHub. Bạn vẫn cần xác thực riêng khi push lên GitHub nếu được yêu cầu.

## 3. Clone và mở project

### Bước 1. Clone repository

Mở terminal tại thư mục muốn lưu dự án và chạy:

```bash
git clone <https://github.com/VanBanh/HUSTler.git>
cd <REPOSITORY_FOLDER>
```
- git clone sẽ tạo thư mục repo ngay trong thư mục hiện tại

### Bước 2. Mở bằng IntelliJ IDEA

1. Mở IntelliJ IDEA.
2. Chọn **Open** và chọn thư mục vừa clone.
3. Chọn file `pom.xml` ở thư mục gốc nếu IntelliJ yêu cầu nhận diện Maven project.
4. Chờ IntelliJ đồng bộ và tải các thư viện Maven.
5. Vào **File → Project Structure → Project**, kiểm tra Project SDK và Java language level theo cấu hình nhóm.
6. Kiểm tra Maven đang sử dụng đúng JDK trong phần cài đặt Maven của IntelliJ.

Không tự tạo lại project mới bên trong thư mục đã clone. Không xóa hoặc thay thế `pom.xml` để khắc phục lỗi đồng bộ khi chưa xác định nguyên nhân.

### Bước 3. Kiểm tra project

Sau khi mở project:

- Đảm bảo IntelliJ nhận diện đúng project Maven.
- Chờ quá trình tải dependency hoàn tất.
- Kiểm tra các file có lỗi biên dịch.
- Khi bộ khung game đã được bổ sung, chạy ứng dụng theo hướng dẫn trong phần README tương ứng.

Nếu gặp lỗi môi trường, hãy gửi thông báo lỗi và thông tin JDK/Maven cho nhóm để cùng xử lý.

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