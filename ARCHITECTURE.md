# HUSTler: Con Đường Bách Khoa — Bản Thiết Kế Kiến Trúc & Tiêu Chuẩn Phát Triển
> **Tài liệu chuẩn kiến trúc (Single Source of Truth) dành cho 5 thành viên nhóm và các trợ lý AI (Antigravity, Cursor, GitHub Copilot, ChatGPT...)**
> 
> *Dự án: Đồ án Lập trình Hướng đối tượng (OOP) — Đại học Bách Khoa Hà Nội (HUST)*  
> *Phiên bản: 1.0 — Cập nhật: 2026-11-20*

---

## 1. Mục tiêu & Nguyên lý thiết kế cốt lõi

1. **Thể loại**: 2D Action Side-Scrolling / Beat 'em up kết hợp ARPG nhẹ. Nhân vật là sinh viên HUST chiến đấu vượt qua các môn học (Giải Tích, Đại Số, Triết Học...).
2. **Cơ chế chuyển cảnh Đồ thị (Screen-to-Screen Graph Transition)**:
   - Bản đồ game tổ chức theo cấu trúc **Đồ thị (Graph)**: mỗi đỉnh (Node) là một căn phòng/map cố định kích thước chuẩn $1280 \times 720$ (hoặc $1920 \times 1080$).
   - Mép trái, phải, trên, dưới là các **Cổng ranh giới (Portal / Edge Trigger Zone)**. Chạm vào mép sẽ kích hoạt chuyển sang phòng kế tiếp (fade hoặc dịch chuyển tức thời sang mép đối diện).
3. **Tiêu chuẩn lập trình OOP (Bắt buộc tuân thủ)**:
   - **SOLID**: Mỗi lớp chỉ có một lý do để thay đổi (SRP); phân tách rõ ràng tầng View/UI, Model/Entity, và Controller/Engine.
   - **Tuyệt đối KHÔNG viết "God Class"**: Không được nhồi nhét xử lý bàn phím, vẽ UI, cập nhật va chạm vào [`App.java`](src/main/java/org/example/hustler/App.java).
   - **Đa hình (Polymorphism)**: Mọi đối tượng trong phòng đều kế thừa từ [`Entity`](src/main/java/org/example/hustler/entity/Entity.java) để duyệt cập nhật (`update`) và vẽ (`render`) tập trung.

---

## 2. Sơ đồ cấu trúc thư mục & Phân lớp Package

```
src/main/java/org/example/hustler/
│
├── core/                               # [TẦNG LÕI ĐIỀU PHỐI - ENGINE & INPUT]
│   ├── GameEngine.java                 # Quản lý vòng lặp AnimationTimer, trạng thái game (PLAYING, PAUSE, GAME_OVER)
│   ├── InputManager.java               # Quản lý sự kiện bàn phím, active keys, bộ đệm phím combo linh hoạt
│   └── GameState.java                  # Enum các trạng thái của trò chơi
│
├── world/                              # [TẦNG THẾ GIỚI & CHUYỂN PHÒNG ĐỒ THỊ]
│   ├── WorldGraph.java                 # Đồ thị các phòng (Graph: Quản lý Node, Edge, tìm đường, chuyển phòng)
│   ├── Room.java                       # Một căn phòng đơn vị: chứa danh sách Entity, Portals, Sàn đấu, Vật phẩm rơi
│   ├── Portal.java                     # Cổng ranh giới mép màn hình (Trigger Zone chuyển sang phòng kề)
│   └── Direction.java                  # Enum hướng chuyển cảnh (LEFT, RIGHT, UP, DOWN)
│
├── entity/                             # [TẦNG THỰC THỂ TRÒ CHƠI]
│   ├── Entity.java                     # LỚP CƠ SỞ TRỪU TƯỢNG (x, y, w, h, vx, vy, update, render, getHitbox)
│   ├── Player.java                     # Nhân vật sinh viên Bách Khoa (Kế thừa Entity, implements Combatable)
│   │
│   ├── enemy/                          # Phân hệ Quái vật & Boss môn học
│   │   ├── Enemy.java                  # Lớp cơ sở trừu tượng cho quái (kế thừa Entity, implements Combatable)
│   │   ├── TrainingDummy.java          # Bù nhìn rơm luyện tập
│   │   ├── CalculusBoss.java           # Boss Môn Giải Tích 1 (Tích phân, Đạo hàm)
│   │   ├── AlgebraBoss.java            # Boss Môn Đại Số Tuyến Tính (Ma trận, Định thức)
│   │   └── BossState.java              # State Machine hành vi của Boss (Tuần tra, Tấn công, Nộ)
│   │
│   └── npc/                            # Phân hệ Nhân vật tương tác
│       ├── Interactable.java           # Interface cho mọi đối tượng có thể bấm [E] để tương tác
│       ├── NPC.java                    # Lớp trừu tượng cho NPC (hộp thoại, bán kính nhận diện)
│       └── GiangVienHuongDan.java      # Thầy Hướng Dẫn KLTN (nhiệm vụ, truyền lore HUST)
│
├── combat/                             # [TẦNG CHIẾN ĐẤU & VA CHẠM ĐÒN ĐÁNH]
│   ├── Hitbox.java                     # Hộp va chạm AABB hình học và thuật toán intersects()
│   ├── AttackHitbox.java               # Vùng sát thương đòn đánh: damage, knockback, duration, type
│   ├── AttackType.java                 # Phân loại chiêu: Thường [J], Nặng [K], Xoay [U], Super [I], Combo [W/S]
│   ├── Combatable.java                 # Interface cho thực thể có máu, phòng ngự, nhận sát thương
│   └── CombatManager.java              # Bộ máy tính toán sát thương trừ giáp, knockback và i-frames
│
├── item/                               # [TẦNG VẬT PHẨM & TÚI ĐỒ]
│   ├── Item.java                       # Lớp trừu tượng: tên, mô tả, ký hiệu, độ hiếm
│   ├── ConsumableItem.java             # Vật phẩm dùng 1 lần (BanhMiD3, LonBoHuc...)
│   ├── EquipmentItem.java              # Trang bị tăng chỉ số (ButChi2B, TheSinhVien...)
│   ├── Inventory.java                  # Túi đồ 6-8 ô cố định, không bị dồn ô khi sử dụng
│   └── ItemDropManager.java            # Quản lý vật phẩm rơi trên sàn, nhặt thủ công bằng [E]
│
├── ui/                                 # [TẦNG GIAO DIỆN HIỂN THỊ - HUD & POPUPS]
│   ├── GameHUD.java                    # Vẽ thanh máu HP, Năng lượng, Trạng thái Dash, Đỡ đòn [S], Hotbar túi đồ
│   ├── DamagePopup.java                # Chữ số sát thương bay lên khi đánh trúng
│   ├── DialogueOverlay.java            # Khung hiển thị lời thoại NPC chuẩn RPG
│   └── MainMenu.java                   # Màn hình Menu bắt đầu / Tạm dừng
│
├── audio/                              # [TẦNG ÂM THANH & HIỆU ỨNG]
│   └── AudioManager.java               # Singleton/Service nạp và phát AudioClip BGM và SFX
│
├── data/                               # [TẦNG DỮ LIỆU & LƯU TRỮ]
│   ├── LevelLoader.java                # Nạp cấu hình phòng, quái, chướng ngại vật từ file JSON
│   └── SaveManager.java                # Lưu/Tải tiến độ người chơi (Jackson Databind)
│
├── App.java                            # Điểm neo JavaFX Application (CHỈ khởi tạo Stage, Canvas & chuyển quyền cho GameEngine)
└── Main.java                           # Bootstrap launcher (tránh lỗi JavaFX module path trên đa nền tảng)
```

---

## 3. Ma trận phân công trách nhiệm nhóm 5 người (5-Member Delegation Matrix)

Mỗi thành viên sở hữu các package riêng biệt để tránh xung đột mã nguồn (Git Conflict) khi làm việc đồng thời:

| Thành viên | Vai trò & Nhiệm vụ chính | Package phụ trách | File bàn giao cốt lõi |
| :--- | :--- | :--- | :--- |
| **Thành viên 1** *(Lead / Core)* | **Hệ thống Lõi & Đồ thị phòng**<br>- Vòng lặp `GameEngine`, GameState<br>- `WorldGraph`, `Room`, chuyển cảnh `Portal`<br>- Hệ thống lưu game | `org.example.hustler.core`<br>`org.example.hustler.world`<br>`org.example.hustler.data` | `GameEngine.java`<br>`WorldGraph.java`<br>`Room.java`<br>`Portal.java` |
| **Thành viên 2** *(Combat & Player)* | **Nhân vật, Chiến đấu & Túi đồ**<br>- Điều khiển Player (Vật lý, Dash, Đỡ đòn, Combo)<br>- Hệ thống va chạm `CombatManager`<br>- Túi đồ `Inventory`, `ItemDropManager` | `org.example.hustler.combat`<br>`org.example.hustler.item`<br>`org.example.hustler.entity.Player` | `Player.java`<br>`CombatManager.java`<br>`Inventory.java`<br>`Hitbox.java` |
| **Thành viên 3** *(AI & Monsters)* | **Trí tuệ nhân tạo Quái & Boss môn học**<br>- Kế thừa `Entity` & `Combatable`<br>- State Machine cho Boss Giải Tích, Đại Số<br>- NPC & Hệ thống hội thoại | `org.example.hustler.entity.enemy`<br>`org.example.hustler.entity.npc` | `Enemy.java`<br>`CalculusBoss.java`<br>`AlgebraBoss.java`<br>`NPC.java` |
| **Thành viên 4** *(Audio & VFX)* | **Âm thanh & Hoạt họa Sprite**<br>- Quản lý SFX (chém, dash, đỡ đòn) & BGM<br>- Sprite Sheet Animation pipeline<br>- Hiệu ứng hạt bụi, tàn ảnh xé gió | `org.example.hustler.audio`<br>`src/main/resources/audio`<br>`src/main/resources/sprites` | `AudioManager.java`<br>`Animation.java`<br>Thư mục Assets |
| **Thành viên 5** *(UI & Level Design)* | **Giao diện người dùng & Dữ liệu Map**<br>- Thiết kế Menu, Bảng điểm, Bảng chết (Game Over)<br>- Vẽ HUD máu/nội năng sắc nét<br>- Viết file JSON mô tả đồ thị phòng & quái | `org.example.hustler.ui`<br>`src/main/resources/data/rooms/` | `GameHUD.java`<br>`MainMenu.java`<br>`room_d3_101.json`<br>`world_map.json` |

---

## 4. Các Interface & Abstract Class nền tảng (Interface Contracts)

Bất kỳ thành viên nào (hoặc AI nào) viết code mở rộng **BẮT BUỘC** phải tuân theo các hợp đồng giao tiếp sau:

### 4.1. Lớp cơ sở thực thể: `Entity`
```java
package org.example.hustler.entity;

import javafx.scene.canvas.GraphicsContext;
import org.example.hustler.combat.Hitbox;

public abstract class Entity {
    protected double x, y;
    protected double width, height;
    protected double vx, vy;
    protected boolean alive = true;

    public abstract void update(double deltaTime);
    public abstract void render(GraphicsContext gc);

    public Hitbox getHitbox() {
        return new Hitbox(x, y, width, height);
    }
    // getters & setters...
}
```

### 4.2. Giao diện chiến đấu: `Combatable`
```java
package org.example.hustler.combat;

public interface Combatable {
    void takeDamage(double damage, double knockbackX, double knockbackY);
    boolean isAlive();
    boolean isInvincible();
    Hitbox getHitbox();
    double getHp();
    double getMaxHp();
}
```

### 4.3. Giao diện tương tác: `Interactable`
```java
package org.example.hustler.entity.npc;

import javafx.scene.canvas.GraphicsContext;
import org.example.hustler.combat.Hitbox;
import org.example.hustler.entity.Player;

public interface Interactable {
    Hitbox getInteractionBounds();
    boolean isPlayerInRange(Player player);
    void onInteract(Player player);
    String getPromptText(); // Gợi ý: "[E] Nói chuyện", "[E] Nhặt đồ"
    void render(GraphicsContext gc, Player player);
}
```

### 4.4. Đơn vị phòng chơi: `Room`
```java
package org.example.hustler.world;

import javafx.scene.canvas.GraphicsContext;
import org.example.hustler.entity.Entity;
import org.example.hustler.entity.Player;
import java.util.List;

public class Room {
    private final String id;
    private final String name; // Ví dụ: "Giảng đường D3-201"
    private final List<Entity> entities;
    private final List<Portal> portals;
    private final double floorY;

    public void update(double dt, Player player) {
        // Cập nhật đa hình toàn bộ quái vật, NPC, vật phẩm trong phòng
        for (Entity e : entities) e.update(dt);
    }

    public void render(GraphicsContext gc, Player player) {
        // Vẽ sàn, bối cảnh, quái, NPC
        for (Entity e : entities) e.render(gc);
    }
}
```

---

## 5. Quy chuẩn bắt buộc cho Người và AI Coder

1. **Không sửa đổi `App.java` ngoài nhiệm vụ khởi tạo**:
   - `App.java` chỉ được phép chứa dưới **60 dòng code**. Toàn bộ logic bàn phím phải đưa vào `InputManager`, logic vẽ đưa vào `GameHUD`/`Room`, logic lặp đưa vào `GameEngine`.
2. **Không dùng tọa độ tuyệt đối "Hardcode"**:
   - Sử dụng các hằng số hoặc lấy từ cấu hình phòng (`Room.getFloorY()`).
3. **Cross-Platform Parity (Linux & Windows)**:
   - Linux phân biệt hoa thường (`Case-Sensitive`), Windows thì không. Mọi đường dẫn file và tên tài nguyên trong code Java phải viết chính xác từng chữ hoa/thường.
   - Nạp file qua classpath: `getClass().getResourceAsStream("/audio/...")`, tuyệt đối không dùng đường dẫn tuyệt đối như `C:\Users\...` hay `/home/...`.
4. **Giữ vững kiểm thử tự động (Unit Test)**:
   - Mỗi tính năng chiến đấu, túi đồ, chuyển phòng mới được thêm vào đều phải có test case trong `src/test/java/org/example/hustler/` và đảm bảo lệnh `./mvnw test` luôn **BUILD SUCCESS**.
