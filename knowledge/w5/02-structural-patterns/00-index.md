---
tags: [moc, design-pattern, structural-pattern, w5]
aliases: [Structural Patterns, Mẫu cấu trúc]
---
# 🧱 Structural Patterns — Index

> [!abstract] Nhóm Structural làm gì?
> Trả lời câu hỏi **"ghép các class/object lại với nhau thế nào"** để tạo cấu trúc lớn hơn mà vẫn **linh hoạt và hiệu quả**. Hầu hết dựa trên **composition** + **wrapping**.

**Điều hướng:** [[w5/00-index|🏠 W5 Index]] · [[w5/01-overview|📘 Overview]] · Bắt đầu → [[w5/02-structural-patterns/01-adapter|Adapter]]

## 📚 Danh sách

| # | Pattern | Một câu để nhớ |
|---|---|---|
| 01 | [[w5/02-structural-patterns/01-adapter\|🔌 Adapter]] | Đổi interface để 2 thứ không tương thích làm việc được với nhau |
| 02 | [[w5/02-structural-patterns/02-bridge\|🌉 Bridge]] | Tách Abstraction ↔ Implementation thành 2 cây phát triển độc lập |
| 03 | [[w5/02-structural-patterns/03-composite\|🌳 Composite]] | Cây phần–tổng thể, xử lý lá và nhánh như nhau |
| 04 | [[w5/02-structural-patterns/04-decorator\|🎁 Decorator]] | Bọc nhiều lớp để thêm hành vi lúc runtime, giữ nguyên interface |
| 05 | [[w5/02-structural-patterns/05-facade\|🏛️ Facade]] | Một "mặt tiền" đơn giản cho hệ thống con phức tạp |
| 06 | [[w5/02-structural-patterns/06-flyweight\|🪶 Flyweight]] | Chia sẻ trạng thái chung (intrinsic) để tiết kiệm RAM |
| 07 | [[w5/02-structural-patterns/07-proxy\|🛡️ Proxy]] | Vật thay thế cùng interface để kiểm soát truy cập / lazy / cache |

## 🧬 "Họ wrapper" — dễ nhầm nhất

```mermaid
flowchart TB
    W(("Wrapper<br/>bọc 1 object"))
    W --> AD["🔌 Adapter<br/>ĐỔI interface"]
    W --> DE["🎁 Decorator<br/>GIỮ interface, THÊM hành vi"]
    W --> PR["🛡️ Proxy<br/>GIỮ interface, KIỂM SOÁT truy cập"]
    FA["🏛️ Facade<br/>interface MỚI cho CẢ hệ thống con"] -. "khác: bọc nhiều object" .- W
    style AD fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
    style DE fill:#e8daef,stroke:#8e44ad,color:#1a1a1a
    style PR fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
    style FA fill:#d5f5e3,stroke:#27ae60,color:#1a1a1a
```

| | Adapter | Decorator | Proxy | Facade |
|---|---|---|---|---|
| **Interface so với object gốc** | Khác | Giống | Giống | Mới, đơn giản hơn |
| **Số object được bọc** | 1 | 1 (lồng được nhiều lớp) | 1 | Nhiều |
| **Mục đích** | Tương thích | Thêm tính năng | Kiểm soát | Đơn giản hóa |
| **Ai tạo object gốc?** | Client | Client | Thường là Proxy | Facade |

## 📊 So sánh nhanh (thang 1–5, lấy từ radar chart của từng note)

```chart
type: bar
labels: [Adapter, Bridge, Composite, Decorator, Facade, Flyweight, Proxy]
series:
  - title: Phổ biến
    data: [5, 2, 4, 4, 5, 1, 4]
  - title: Linh hoạt
    data: [3, 5, 4, 5, 3, 2, 3]
  - title: Ít phức tạp
    data: [4, 2, 3, 3, 5, 2, 4]
width: 85%
beginAtZero: true
```

## 🔗 Liên hệ kiến trúc
- API Gateway = Facade + Proxy → [[w2/06-backend-architecture-style|W2 – Backend Styles]]
- Anti-Corruption Layer = Adapter → [[w3/02-modularizing-react-applications|W3 – React]]
- Headless hook + nhiều UI = Bridge → [[w3/03-headless-component|W3 – Headless]]
