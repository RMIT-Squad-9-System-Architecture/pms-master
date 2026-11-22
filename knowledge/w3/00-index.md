---
tags: [moc, w3, frontend-architecture]
aliases: [W3 Index, Week 3 - Frontend Architecture]
---
# 🗂️ Week 3 — Architecture Styles & Frontend Architecture (MOC)

> [!abstract] Mục tiêu tuần
> Nắm **bảng phân loại các architectural style** (language-based, dataflow, layered, shared-state, implicit invocation, P2P) và áp dụng tư duy **phân tầng / tách logic khỏi UI** cho React: **Layer-based → Modularized Component → Headless UI**, vẽ được **C4 Container/Component** cho frontend, làm được **CRUD update/delete** trong React.

**Điều hướng:** ⬆ [[00-index|🏠 Vault Home]] · ← [[w2/00-index|W2]] · → [[w4/00-index|W4]]

## 🧭 Bản đồ kiến thức

```mermaid
flowchart TB
    AS["01 · Architectural Styles<br/>phân loại tổng quát"]
    MR["02 · Modularizing React<br/>view vs non-view, layered"]
    HC["03 · Headless Component<br/>tách logic khỏi UI"]
    FE["04 · Frontend Architecture Styles<br/>Layer-based · Modularized · Headless UI"]
    DC["05 · Demo code"]
    LB["06 · Interactive C4 labs<br/>+ Reuse Towers"]
    TU["07 · Tutorial VietRice"]
    WE["08 · Worked example"]
    LAB["09 · Lab Update & Delete"]
    CS["10 · Cheat sheet ôn thi"]
    AS -- "Layered style cho FE" --> MR
    MR -- "tách View / Non-view<br/>ở mức component" --> HC
    MR --> FE
    HC --> FE
    FE --> DC
    FE --> LB
    FE --> TU --> WE
    DC --> LAB
    AS & FE & LAB --> CS
    W2["⬅️ W2: Backend Styles"] -. "Layered / Modular Monolith / EDA" .-> AS
    MR -. "Strategy, Adapter (ACL)" .-> W5["➡️ W5: Design Patterns"]
    style AS fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
    style MR fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style HC fill:#f4ecf7,stroke:#8e44ad,color:#1a1a1a
    style FE fill:#1F618D,stroke:#154360,color:#ffffff
    style CS fill:#1E8449,stroke:#145A32,color:#ffffff
```

**Thứ tự đọc gợi ý:** 01 → 02 → 03 (lý thuyết preclass) → 04 (bài in-class) → 05, 06 (code + lab tương tác) → 07, 08 (tutorial) → 09 (lab) → 10 (ôn thi).

## 📚 Danh sách note

| # | Note | Ý chính | Nguồn |
|---|---|---|---|
| 01 | [[w3/01-architectural-styles/00-index\|Architectural Styles – Index]] | Thư mục phong cách kiến trúc | — |
| 01.1 | [[w3/01-architectural-styles/01-overview\|Architectural Styles – Overview]] | 13 style, Modular Monolith, Client-server (a)–(e), câu hỏi thảo luận | `01-Architecture Styles.pdf` |
| 02 | [[w3/02-modularizing-react-applications\|Modularizing React Applications]] | 5 giai đoạn tiến hóa, 9 bước refactor Payment, 5 lợi ích layering | `02-Modularizing React….pdf` |
| 03 | [[w3/03-headless-component\|Headless Component]] | useDropdown, testing, Context API, useService, MVVM | `03-Headless Component….pdf` |
| 04 | [[w3/04-frontend-architecture-styles\|Frontend Architecture Styles]] | Layer-based / Modularized / Headless UI, sơ đồ C4, pros/cons | `W3 In-Class - Frontend Architecture Styles.pdf` |
| 05 | [[w3/05-demo-code-walkthrough\|Demo code walkthrough]] | 3 project demo, GridTable headless, Headless Carousel | `W3-Frontend-*`, zip tutorial |
| 06 | [[w3/06-interactive-c4-labs\|Interactive C4 labs]] | Lab Modularized (Customer Portal), lab Headless (Student portal), game Reuse Towers | 3 file `.html` in-class |
| 07 | [[w3/07-tutorial-vietrice-frontend\|Tutorial VietRice — đề + checklist]] | Yêu cầu, user, hệ ngoài, key considerations | `Week 3 Tutorial….pdf` |
| 08 | [[w3/08-vietrice-frontend-worked-example\|VietRice — worked example]] | Lời giải tham khảo C4 Container + Component | tự soạn |
| 09 | [[w3/09-lab-update-delete-user\|Lab Update & Delete]] | 6 bước update, 4 bước delete, code UserCard | `Week3LabDescription.pdf` |
| 10 | [[w3/10-exam-cheat-sheet\|Cheat sheet ôn thi]] | Tóm tắt + 22 câu tự luyện | tổng hợp |

## 📁 Tài nguyên
| Đường dẫn | Nội dung |
|---|---|
| `learning-materials/w3/` | PDF slide, demo React, lab HTML |
| `assets/w3/` | Ảnh các slide sơ đồ (C4 frontend, client-server, Spring Boot) |

## 🔗 Liên kết chéo
- Backend tương ứng (layer, module, EDA) → [[w2/00-index|W2 Index]] · [[w2/02-modular-monolith-architecture|Modular Monolith]]
- Pattern ở mức code → [[w5/00-index|W5 – Design Patterns]]
- C4 → [[w1/03-c4-model/00-index|C4 Model]] · VietRice backend → [[tutorials/vietrice-design-notes|VietRice design notes]]
