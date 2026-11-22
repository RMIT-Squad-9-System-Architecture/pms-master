---
tags: [week1, course]
up: "[[w1/00-index|Week 1 — Mục lục]]"
aliases: [Course 01 Introduction]
---
# Giới thiệu môn học & Squad Project

> [!abstract] Tóm tắt
> Môn học làm **Squad Project**: **2 nhóm × 5 người** cùng xây và **tích hợp** thành một hệ thống hoàn chỉnh. Thành công phụ thuộc vào việc theo dõi tiến độ sát sao (mốc **48 giờ**) và họp với giảng viên **2 tuần/lần**.

**Điều hướng:** [[knowledge/w1/01-course/00-index|Mục lục thư mục]]

## 1. Cấu trúc Squad

```mermaid
flowchart LR
    subgraph SQ["Squad Project"]
        direction LR
        subgraph T1["Team A — 5 người"]
            a["Phần hệ thống A"]
        end
        subgraph T2["Team B — 5 người"]
            b["Phần hệ thống B"]
        end
        a <-- "Tích hợp" --> b
    end
    SQ -- "Feedback 2 tuần/lần" --- L["👨‍🏫 Giảng viên"]
```

> [!tip] Liên hệ C4
> Hai team sở hữu hai phần khác nhau → theo **Conway's Law**, trong sơ đồ C4 của team A, phần của team B có thể được vẽ như một **External System**. Xem [[c4-03-microservice-ownership]].

## 2. Những hạng mục cần theo dõi

| Hạng mục | Làm gì | Mốc thời gian |
|---|---|---|
| **Milestones** | Đặt mốc ngắn, bám sát kế hoạch dự án | Mỗi mốc ≤ **48 giờ** |
| **Độ khó & phân việc** | Ước lượng độ khó trước khi làm; giao việc nhẹ cho người mới (apprentice) giai đoạn đầu | Suốt dự án |
| **Cam kết thành viên** | Theo dõi việc hoàn thành đúng hạn, tôn trọng deadline | Suốt dự án |
| **Xung đột nội bộ** | Tự giải quyết trong nhóm trước; theo dõi người trễ/không phản hồi | Báo giảng viên nếu còn xung đột **48 giờ sau deadline** |
| **Họp với giảng viên** | Nhận feedback và đánh giá điểm | **Bi-weekly** |

## 3. Quy trình xử lý thành viên trễ hạn

```mermaid
flowchart TD
    A["Thành viên trễ deadline"] --> B["Nhóm trao đổi nội bộ"]
    B --> C{"Giải quyết được<br/>trong 48 giờ?"}
    C -- Có --> D["✅ Tiếp tục"]
    C -- Không --> E["Báo giảng viên"]
    E --> F["Lập biên bản<br/>(có thể chuyển thành viên sang nhóm khác)"]
```

## 4. Vì sao phải theo dõi chặt?

> [!info] Ba lý do
> 1. **Tích hợp hệ thống:** hai nhóm phải khớp tiến độ thì mới ghép được sản phẩm.
> 2. **Rủi ro lan truyền:** một người không đóng góp ảnh hưởng **cả Squad**, không chỉ một cá nhân.
> 3. **Điểm HD:** nhóm HD thường có kế hoạch kỹ, cam kết vững, hợp tác chặt, tôn trọng deadline.

---
⬅️ [[w1/00-index|Mục lục]] · ➡️ [[arch-01-software-architecture-basics]]


## 🔗 Liên kết kiến thức
- [[knowledge/w1/01-course/00-index|Mục lục thư mục]]