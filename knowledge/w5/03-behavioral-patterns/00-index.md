---
tags: [moc, design-pattern, behavioral-pattern, w5]
aliases: [Behavioral Patterns, Mẫu hành vi]
---
# 🧠 Behavioral Patterns — Index

> [!abstract] Nhóm Behavioral làm gì?
> Trả lời câu hỏi **"ai chịu trách nhiệm việc gì, và các object giao tiếp với nhau ra sao"**. Mục tiêu chung: **giảm coupling** giữa bên gửi và bên nhận, đóng gói thứ hay thay đổi (thuật toán, trạng thái, request).

**Điều hướng:** [[w5/00-index|🏠 W5 Index]] · [[w5/01-overview|📘 Overview]] · Bắt đầu → [[w5/03-behavioral-patterns/01-chain-of-responsibility|Chain of Responsibility]]

## 📚 Danh sách

| # | Pattern | Một câu để nhớ |
|---|---|---|
| 01 | [[w5/03-behavioral-patterns/01-chain-of-responsibility\|⛓️ Chain of Responsibility]] | Chuyền request qua chuỗi handler, ai xử lý được thì xử lý |
| 02 | [[w5/03-behavioral-patterns/02-command\|🎮 Command]] | Biến request thành object → queue, log, undo |
| 03 | [[w5/03-behavioral-patterns/03-iterator\|🔁 Iterator]] | Duyệt collection mà không lộ cấu trúc bên trong |
| 04 | [[w5/03-behavioral-patterns/04-mediator\|🗼 Mediator]] | Mọi object nói chuyện qua một trung gian |
| 05 | [[w5/03-behavioral-patterns/05-memento\|💾 Memento]] | Chụp snapshot để khôi phục, không phá encapsulation |
| 06 | [[w5/03-behavioral-patterns/06-observer\|🔔 Observer]] | Subscribe để được thông báo khi có thay đổi (1 → nhiều) |
| 07 | [[w5/03-behavioral-patterns/07-state\|🚦 State]] | Mỗi trạng thái là một class, hành vi đổi theo trạng thái |
| 08 | [[w5/03-behavioral-patterns/08-strategy\|🧭 Strategy]] | Họ thuật toán hoán đổi được lúc runtime |
| 09 | [[w5/03-behavioral-patterns/09-template-method\|📋 Template Method]] | Khung thuật toán ở lớp cha, lớp con override từng bước |
| 10 | [[w5/03-behavioral-patterns/10-visitor\|🧳 Visitor]] | Thêm thao tác mới mà không sửa class của các element |

## 🧬 Nhóm theo câu hỏi thiết kế

```mermaid
flowchart LR
    subgraph C1["📨 Ai gửi – ai nhận?"]
        CR["Chain of Responsibility"]
        CM["Command"]
        ME["Mediator"]
        OB["Observer"]
    end
    subgraph C2["🔄 Hành vi thay đổi thế nào?"]
        ST["State"]
        SG["Strategy"]
        TM["Template Method"]
    end
    subgraph C3["📦 Thao tác trên dữ liệu / trạng thái"]
        IT["Iterator"]
        MO["Memento"]
        VI["Visitor"]
    end
    CM -. "undo dùng snapshot" .-> MO
    ST -. "class diagram giống nhau" .- SG
    SG -. "composition vs inheritance" .- TM
    ME -. "đều tách sender/receiver" .- OB
```

| Cặp dễ nhầm | Khác biệt cốt lõi |
|---|---|
| **State vs Strategy** | State: các state *biết nhau* và tự chuyển trạng thái. Strategy: client *chọn* thuật toán, các strategy độc lập. |
| **Strategy vs Template Method** | Strategy dùng **composition** (đổi lúc runtime). Template Method dùng **inheritance** (cố định lúc compile). |
| **Observer vs Mediator** | Observer: kết nối động 1 → nhiều. Mediator: tập trung logic phối hợp nhiều ↔ nhiều vào một chỗ. |
| **Command vs Strategy** | Command: *đóng gói một hành động* (cái gì cần làm). Strategy: *nhiều cách để làm cùng một việc*. |

## 📊 So sánh nhanh (thang 1–5, lấy từ radar chart của từng note)

```chart
type: bar
labels: [Chain, Command, Iterator, Mediator, Memento, Observer, State, Strategy, Template, Visitor]
series:
  - title: Phổ biến
    data: [4, 5, 5, 3, 3, 5, 4, 5, 5, 2]
  - title: Giảm coupling
    data: [4, 5, 4, 5, 3, 5, 3, 4, 2, 3]
  - title: Ít phức tạp
    data: [3, 3, 4, 3, 4, 3, 3, 4, 5, 2]
width: 90%
beginAtZero: true
```

## 🔗 Liên hệ kiến trúc
- Observer → Pub-Sub → EDA → [[w2/07-eda-event-driven-architecture|W2 – EDA]]
- Mediator ≈ Event Broker; Chain ≈ Gateway filters → [[w2/06-backend-architecture-style|W2 – Backend Styles]]
- Strategy = `PaymentStrategy` → [[w3/02-modularizing-react-applications|W3 – React]]
- State / Iterator trong dropdown headless → [[w3/03-headless-component|W3 – Headless]]
