---
tags: [moc, w3, architecture-style]
aliases: [Architectural Styles Index]
---
# 🏛️ Architectural Styles — Index

> [!abstract] Folder này là gì?
> Phong cách kiến trúc tổng quát (slide *2. Architectural Styles*): định nghĩa, 6 nhóm / 13 style, Modular Monolith, Client-server, câu hỏi thảo luận.

**Điều hướng:** ⬆ [[w3/00-index|🏠 W3 Index]] · Nội dung → [[w3/01-architectural-styles/01-overview|Overview]]

## 📚 Danh sách

| # | Note | Nội dung |
|---|---|---|
| 01 | [[w3/01-architectural-styles/01-overview\|Architectural Styles – Overview]] | Toàn bộ slide: khung mô tả style, từng style (Qualities / Uses / Cautions), bảng so sánh, gợi ý trả lời câu hỏi |

## 🧭 Bản đồ

```mermaid
%%{init: {"theme": "base", "themeVariables": {"git0": "#2C3E50", "gitBranchLabel0": "#ffffff", "cScale0": "#1F618D", "cScaleLabel0": "#ffffff", "cScale1": "#1E8449", "cScaleLabel1": "#ffffff", "cScale2": "#935116", "cScaleLabel2": "#ffffff", "cScale3": "#922B21", "cScaleLabel3": "#ffffff", "cScale4": "#6C3483", "cScaleLabel4": "#ffffff", "cScale5": "#117A65", "cScaleLabel5": "#ffffff", "cScale6": "#A04000", "cScaleLabel6": "#ffffff", "cScale7": "#1A5276", "cScaleLabel7": "#ffffff", "cScale8": "#7D6608", "cScaleLabel8": "#ffffff", "cScale9": "#4A235A", "cScaleLabel9": "#ffffff", "cScale10": "#0E6655", "cScaleLabel10": "#ffffff", "cScale11": "#2C3E50", "cScaleLabel11": "#ffffff"}}}%%
mindmap
  root((Architectural Styles))
    Language-based
      Main & Subroutines
      Object-oriented
    Dataflow
      Batch-sequential
      Pipe-and-filter
    Layered
      Layered
      Virtual machine
      Client-server
    Shared-state
      Blackboard
      Rule-based
    Implicit invocation
      Publish-subscribe
      Event-based
    Peer-to-peer
```

| Nhóm | Style | Đọc tại | Liên hệ |
|---|---|---|---|
| Language-based | Main & Subroutines, OO | [[w3/01-architectural-styles/01-overview#3. Language-based styles\|§3]] | OO là nền tảng của [[w5/00-index\|Design Patterns]] |
| Dataflow | Batch, Pipe-and-filter | [[w3/01-architectural-styles/01-overview#4. Dataflow styles\|§4]] | Pipe-and-filter ≈ [[w5/03-behavioral-patterns/01-chain-of-responsibility\|Chain of Responsibility]] |
| Layered | Layered, Modular Monolith, Client-server | [[w3/01-architectural-styles/01-overview#5. Layered styles\|§5]] | [[w2/01-n-tier-architecture\|N-tier]], [[w3/04-frontend-architecture-styles\|Frontend styles]] |
| Shared-state | Blackboard, Rule-based | [[w3/01-architectural-styles/01-overview#6. Shared-state styles\|§6]] | — |
| Implicit invocation | Pub-sub, Event-based | [[w3/01-architectural-styles/01-overview#7. Implicit invocation styles\|§7]] | [[w2/07-eda-event-driven-architecture\|EDA]], [[w5/03-behavioral-patterns/06-observer\|Observer]] |
| Network | Peer-to-peer | [[w3/01-architectural-styles/01-overview#8. Peer-to-peer style\|§8]] | — |
