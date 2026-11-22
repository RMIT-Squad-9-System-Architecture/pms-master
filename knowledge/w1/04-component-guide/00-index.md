---
tags: [moc, week1, c4-model, component-guide]
up: "[[w1/00-index|Week 1 — Mục lục]]"
---
# 🧭 Bộ hướng dẫn vẽ Component Diagram (C4 Level 3)

> [!abstract] Bộ này dành cho ai?
> Bạn đã hiểu C4 ở mức khái niệm ([[c4-01-overview]], [[c4-05-L3-component]]) nhưng khi cầm bút **không biết bắt đầu chia component từ đâu**, đặt tên gì, vẽ mũi tên thế nào. Đọc lần lượt 8 bài dưới đây.

**Điều hướng:** ⬆ [[knowledge/w1/00-index|Week 1]]

## 📚 Danh sách

```mermaid
flowchart TD
    A["01 · Tư duy component<br/>Component là gì, tốt/xấu ra sao"] --> B["02 · Quy trình 7 bước<br/>Vẽ từ con số 0"]
    B --> C["03 · Tìm component<br/>từ code & từ yêu cầu"]
    C --> D["04 · Ký hiệu & template<br/>Mermaid, PlantUML, Structurizr"]
    D --> E["05 · Phân tích mẫu<br/>Internet Banking"]
    E --> F["06 · Tự vẽ<br/>Frontend Lab 1 Lazy Loading"]
    F --> G["07 · Lỗi thường gặp<br/>& checklist"]
    G --> H["08 · Bài tập<br/>có đáp án"]
    classDef learn fill:#e3f2fd,stroke:#1565c0,color:#0d47a1
    classDef do fill:#e8f5e9,stroke:#2e7d32,color:#1b5e20
    class A,B,C,D learn
    class E,F,G,H do
```

| # | Bài | Bạn sẽ làm được |
|---|---|---|
| 01 | [[comp-01-component-mindset]] | Phân biệt component tốt / xấu; biết khi nào **không** cần vẽ |
| 02 | [[comp-02-seven-step-process]] | Có quy trình cố định để vẽ bất kỳ component diagram nào |
| 03 | [[comp-03-finding-components]] | Tách component theo layered, feature, hexagonal, React, hoặc từ use case khi chưa có code |
| 04 | [[comp-04-notation-and-templates]] | Vẽ đúng ký hiệu; copy template Mermaid / PlantUML / Structurizr |
| 05 | [[comp-05-walkthrough-internet-banking]] | Đọc hiểu từng hộp, từng mũi tên của sơ đồ mẫu chính thức |
| 06 | [[comp-06-example-react-lazy-loading]] | Áp dụng cho container **frontend** (Lab 1) |
| 07 | [[comp-07-mistakes-and-checklist]] | Tự review sơ đồ trước khi nộp |
| 08 | [[comp-08-exercises]] | Luyện tập có đáp án |

> [!tip] Cách học hiệu quả
> Đọc 01–04 (lý thuyết, ~40 phút) → mở 05 song song với ảnh sơ đồ gốc → **tự vẽ** 06 trước khi xem đáp án → làm 08.

---
⬅️ [[c4-07-design-process-and-practice]] · ➡️ [[comp-01-component-mindset]]
