---
tags: [moc, week1, w1]
aliases: [W1 Index, Week 1 - Mục lục]
---
# 📚 Week 1 — Mục lục

> [!abstract] Tuần này học gì?
> 1. Môn học & cách làm **Squad Project**
> 2. **Kiến trúc phần mềm** là gì, vì sao khó
> 3. **C4 Model** — cách vẽ kiến trúc theo 4 mức zoom
> 4. **Hướng dẫn chuyên sâu: vẽ Component diagram**
> 5. **Lab 1** — Lazy Loading trong React
> 6. Kiến thức nền **React** (hooks, Tailwind) & **Business tools** (ERP, WMS)

**Điều hướng:** ⬆ [[00-index|🏠 Vault Home]] · Next → [[w2/00-index|W2 – Backend Architecture]]

## 🧭 Bản đồ kiến thức

```mermaid
flowchart TD
    C["01 · Course"] --> A["02 · Software Architecture"]
    A --> O["03 · C4 Overview"]
    O --> L1["L1 Context"] --> L2["L2 Container"] --> L3["L3 Component"] --> L4["L4 Code"]
    L1 -.-> MS["Microservice ownership"]
    L3 ==> G["04 · Component Guide<br/>(8 bài)"]
    L4 --> P["Design process & bài tập"]
    G --> LAB["05 · Lab 1 Lazy Loading"]
    LAB -.-> G
    R["06 · React Learning"] -.nền tảng.-> LAB
    B["07 · Business Tools<br/>ERP · WMS"] -.domain.-> A
    style G fill:#85bbf0,color:#000000,stroke-width:3px
```

## 📚 Danh sách

| # | Folder | Mục lục | Nội dung |
|---|---|---|---|
| 01 | `01-course` | [[w1/01-course/00-index\|Course]] | Giới thiệu môn học, Squad Project |
| 02 | `02-software-architecture` | [[w1/02-software-architecture/00-index\|Software Architecture]] | Định nghĩa, Perry–Wolf, các góc nhìn |
| 03 | `03-c4-model` | [[w1/03-c4-model/00-index\|C4 Model]] | 4 level + sơ đồ bổ trợ + quy ước nét vẽ |
| 04 | `04-component-guide` | [[w1/04-component-guide/00-index\|Component Guide]] | 8 bài hướng dẫn vẽ Component diagram |
| 05 | `05-labs` | [[w1/05-labs/00-index\|Labs]] | Lab 1 — Lazy Loading |
| 06 | `06-react-learning` | [[w1/06-react-learning/00-index\|React Learning]] | Snippets, setup, Tailwind, Hooks |
| 07 | `07-business-tools` | [[w1/07-business-tools/00-index\|Business Tools]] | ERP, WMS |

## 01 · Môn học
- [[course-01-introduction|Giới thiệu môn học & Squad Project]]

## 02 · Kiến trúc phần mềm
- [[arch-01-software-architecture-basics|Nhập môn Kiến trúc Phần mềm]]

## 03 · C4 Model
| # | Ghi chú | Nội dung |
|---|---|---|
| 1 | [[c4-01-overview]] | Ẩn dụ bản đồ, 5 phần tử, cây quyết định, cheat sheet |
| 2 | [[c4-02-L1-system-context]] | Level 1 + ví dụ |
| 3 | [[c4-03-microservice-ownership]] | Microservice là System hay Container? |
| 4 | [[c4-04-L2-container]] | Level 2 + FAQ |
| 5 | [[c4-05-L3-component]] | Level 3 — khái niệm |
| 6 | [[c4-06-L4-code-and-supplementary]] | Level 4 + Dynamic, Deployment |
| 7 | [[c4-07-design-process-and-practice]] | Quy trình system design + bài tập |
| 8 | [[c4-08-line-types]] | Nét liền (sync) vs nét đứt (async) |

## 04 · Hướng dẫn vẽ Component Diagram
➡️ Bắt đầu tại [[w1/04-component-guide/00-index|Component Guide — Mục lục]]

| # | Bài |
|---|---|
| 01 | [[comp-01-component-mindset]] |
| 02 | [[comp-02-seven-step-process]] |
| 03 | [[comp-03-finding-components]] |
| 04 | [[comp-04-notation-and-templates]] |
| 05 | [[comp-05-walkthrough-internet-banking]] |
| 06 | [[comp-06-example-react-lazy-loading]] |
| 07 | [[comp-07-mistakes-and-checklist]] |
| 08 | [[comp-08-exercises]] |

## 05 · Labs
- [[lab-01-lazy-loading|Lab 1 — Lazy Loading]]

## 06 · React Learning
- [[w1/06-react-learning/01-react-snippets|React snippets (ES7+)]] · [[w1/06-react-learning/02-quick-setup|Quick setup]] · [[w1/06-react-learning/03-tailwind|TailwindCSS]] · [[w1/06-react-learning/04-react-hooks/00-index|React Hooks]]

## 07 · Business Tools
- [[w1/07-business-tools/01-erp|ERP]] · [[w1/07-business-tools/02-wms|WMS]]
