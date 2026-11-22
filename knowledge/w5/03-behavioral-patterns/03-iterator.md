---
tags: [design-pattern, gof, behavioral-pattern, w5]
aliases: [Iterator, Cursor, Iterator Pattern]
pattern-group: Behavioral
---
# 🔁 Iterator Pattern

> [!abstract] TL;DR
> **Iterator** tách **cách duyệt** ra khỏi **collection**: client chỉ cần gọi `hasNext()` / `next()` để lần lượt lấy từng phần tử — dù bên dưới là array, linked list, tree hay dữ liệu tải từ API — mà **không cần biết cấu trúc dữ liệu bên trong**.

**Điều hướng:** [[w5/00-index|🏠 W5 Index]] · [[w5/01-overview|📘 Overview]] · [[w5/03-behavioral-patterns/00-index|🧠 Behavioral Patterns]] · ← Prev [[w5/03-behavioral-patterns/02-command|Command]] · Next → [[w5/03-behavioral-patterns/04-mediator|Mediator]]

---

## 1. Overview — Định nghĩa & Phân loại

| Thuộc tính | Nội dung |
|---|---|
| **Định nghĩa** | Cung cấp cách truy cập tuần tự các phần tử của một collection mà không để lộ cấu trúc biểu diễn bên dưới (list, stack, tree...). |
| **Tên khác** | Cursor |
| **Nhóm (GoF)** | Behavioral — tách **thuật toán duyệt** khỏi **cấu trúc dữ liệu** |
| **Phạm vi** | Object — mỗi iterator là một object riêng giữ **trạng thái duyệt** (vị trí hiện tại), nên nhiều iterator có thể chạy song song trên cùng collection |
| **Từ khóa nhận diện** | "duyệt qua", "for-each", "phân trang (pagination)", "nhiều cách duyệt: DFS/BFS, xuôi/ngược", "không muốn lộ cấu trúc nội bộ" |

```mermaid
%%{init: {"theme": "base", "themeVariables": {"git0": "#2C3E50", "gitBranchLabel0": "#ffffff", "cScale0": "#1F618D", "cScaleLabel0": "#ffffff", "cScale1": "#1E8449", "cScaleLabel1": "#ffffff", "cScale2": "#935116", "cScaleLabel2": "#ffffff", "cScale3": "#922B21", "cScaleLabel3": "#ffffff", "cScale4": "#6C3483", "cScaleLabel4": "#ffffff", "cScale5": "#117A65", "cScaleLabel5": "#ffffff", "cScale6": "#A04000", "cScaleLabel6": "#ffffff", "cScale7": "#1A5276", "cScaleLabel7": "#ffffff", "cScale8": "#7D6608", "cScaleLabel8": "#ffffff", "cScale9": "#4A235A", "cScaleLabel9": "#ffffff", "cScale10": "#0E6655", "cScaleLabel10": "#ffffff", "cScale11": "#2C3E50", "cScaleLabel11": "#ffffff"}}}%%
mindmap
  root((Design Patterns GoF))
    Creational
    Structural
    Behavioral
      Chain of Responsibility
      Command
      [⭐ Iterator]
      Mediator
      Memento
      Observer
      State
      Strategy
      Template Method
      Visitor
```

---

## 2. Problem — Vấn đề

Bạn làm app nghe nhạc. `Playlist` lưu bài hát trong một **array**. Mọi chỗ trong UI đều viết `for (int i = 0; i < playlist.songs.length; i++)`. Rồi:

- Team đổi sang lưu bằng **linked list** (để chèn nhanh) → **mọi vòng lặp** trong app phải sửa.
- Sản phẩm muốn thêm chế độ **phát ngẫu nhiên (shuffle)** và **phát ngược** → code duyệt bị copy khắp nơi.
- Collection phải **lộ** cấu trúc nội bộ (`songs` public) → vi phạm đóng gói.

```mermaid
flowchart TB
    UI1["🖥️ PlayerScreen<br/>for i in songs[]"] --> P["🎵 Playlist<br/>Song[] songs (public)"]
    UI2["📃 QueueView<br/>for i in songs[]"] --> P
    UI3["🔀 ShuffleMode<br/>random index..."] --> P
    P --> X["❌ Đổi sang LinkedList<br/>= sửa mọi nơi"]

    style P fill:#fadbd8,stroke:#c0392b,color:#1a1a1a
    style X fill:#fdedec,stroke:#c0392b,color:#1a1a1a
```

---

## 3. Solution — Giải pháp

1. Tạo interface `Iterator` với `hasNext()` và `next()`.
2. Collection implement `IterableCollection` với method **factory** `createIterator()` trả về iterator phù hợp.
3. Mỗi **cách duyệt** là một `ConcreteIterator` riêng (`SequentialIterator`, `ShuffleIterator`...), tự giữ vị trí hiện tại.
4. Client chỉ làm việc với interface `Iterator` → đổi cấu trúc dữ liệu hay cách duyệt **không ảnh hưởng client**.

```mermaid
sequenceDiagram
    autonumber
    participant C as Client
    participant P as Playlist (Collection)
    participant It as ShuffleIterator

    C->>P: createShuffleIterator()
    P-->>C: iterator
    loop while hasNext()
        C->>It: hasNext()
        It-->>C: true
        C->>It: next()
        It-->>C: Song
    end
    C->>It: hasNext()
    It-->>C: false
```

> [!tip] Ý tưởng cốt lõi
> Trong Java, bạn đã dùng Iterator **hằng ngày**: mọi `Collection` implement `Iterable`, và vòng `for (Song s : playlist)` thực chất được compiler dịch thành `iterator().hasNext()` / `next()`. Trong JavaScript là `Symbol.iterator` và `for...of`.

---

## 4. Real-world Analogy — Minh họa đời thực

Bạn đi du lịch Rome và muốn **tham quan các địa danh**. Bạn có thể tự **đi lang thang**, dùng **app bản đồ** gợi ý tuyến, hoặc thuê **hướng dẫn viên** dẫn theo lộ trình tối ưu. Thành phố (collection) **không đổi**, chỉ có **cách duyệt** khác nhau — và bạn không cần biết bản đồ quy hoạch thành phố.

```mermaid
flowchart LR
    T["🧳 Du khách"] --> G["🧭 Hướng dẫn viên /<br/>App bản đồ"] --> R["🏛️ Các địa danh<br/>ở Rome"]

    T -.tương ứng.-> C["Client"]
    G -.tương ứng.-> I["Iterator<br/>(mỗi người dẫn 1 kiểu)"]
    R -.tương ứng.-> COL["Collection"]

    style G fill:#fdebd0,stroke:#e67e22,stroke-width:2px,color:#1a1a1a
    style I fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
```

---

## 5. Structure — Cấu trúc

### 5.1 Class Diagram

```mermaid
classDiagram
    direction LR
    class Client
    class IterableCollection {
        <<interface>>
        +createIterator() SongIterator
    }
    class Playlist {
        -List songs
        +add(Song s)
        +createIterator() SongIterator
        +createShuffleIterator() SongIterator
    }
    class SongIterator {
        <<interface>>
        +hasNext() boolean
        +next() Song
    }
    class SequentialIterator {
        -Playlist playlist
        -int position
        +hasNext() boolean
        +next() Song
    }
    class ShuffleIterator {
        -List order
        -int position
        +hasNext() boolean
        +next() Song
    }

    Client --> IterableCollection
    Client --> SongIterator
    IterableCollection <|.. Playlist
    SongIterator <|.. SequentialIterator
    SongIterator <|.. ShuffleIterator
    Playlist ..> SequentialIterator : tạo
    Playlist ..> ShuffleIterator : tạo
    SequentialIterator --> Playlist
```

### 5.2 Vai trò các thành phần

| Thành phần | Vai trò | Trong ví dụ |
|---|---|---|
| **Iterator** | Interface khai báo thao tác duyệt: `hasNext()`, `next()` (có thể thêm `reset()`, `current()`) | `SongIterator` (≈ `java.util.Iterator`) |
| **Concrete Iterator** | Cài đặt thuật toán duyệt cụ thể, **giữ trạng thái duyệt** | `SequentialIterator`, `ShuffleIterator` |
| **Iterable Collection** | Interface khai báo method trả về iterator | `IterableCollection` (≈ `java.lang.Iterable`) |
| **Concrete Collection** | Trả về instance của ConcreteIterator phù hợp | `Playlist` |
| **Client** | Chỉ làm việc qua 2 interface trên | `PlayerScreen` |

### 5.3 Trạng thái của một iterator

```mermaid
stateDiagram-v2
    direction LR
    [*] --> BeforeFirst : createIterator()
    BeforeFirst --> AtElement : next()
    AtElement --> AtElement : next() — còn phần tử
    AtElement --> Exhausted : hasNext() = false
    BeforeFirst --> Exhausted : collection rỗng
    Exhausted --> [*]
```

---

## 6. Code mẫu (Java)

```java
import java.util.*;

// 1. Iterator interface (tự định nghĩa cho rõ ý, thực tế dùng java.util.Iterator)
interface SongIterator {
    boolean hasNext();
    String next();
}

// 2. Concrete Collection — giấu cấu trúc bên trong
class Playlist {
    private final List<String> songs = new ArrayList<>();   // có thể đổi sang LinkedList
    void add(String song) { songs.add(song); }

    SongIterator createIterator()        { return new SequentialIterator(); }
    SongIterator createReverseIterator() { return new ReverseIterator(); }

    // 3. Concrete Iterators — inner class để truy cập songs mà không public nó
    private class SequentialIterator implements SongIterator {
        private int pos = 0;
        public boolean hasNext() { return pos < songs.size(); }
        public String next()     { return songs.get(pos++); }
    }

    private class ReverseIterator implements SongIterator {
        private int pos = songs.size() - 1;
        public boolean hasNext() { return pos >= 0; }
        public String next()     { return songs.get(pos--); }
    }
}

// 4. Client — không biết Playlist dùng ArrayList
public class Main {
    static void play(SongIterator it) {
        while (it.hasNext()) System.out.print(it.next() + " ");
        System.out.println();
    }

    public static void main(String[] args) {
        Playlist p = new Playlist();
        p.add("A"); p.add("B"); p.add("C");

        play(p.createIterator());          // Output: A B C
        play(p.createReverseIterator());   // Output: C B A
    }
}
```

---

## 7. Đánh giá & Liên kết kiến thức

| ✅ Ưu điểm | ❌ Nhược điểm |
|---|---|
| **Single Responsibility:** tách thuật toán duyệt khỏi collection | **Thừa** nếu app chỉ dùng collection đơn giản (array/list có sẵn) |
| **Open/Closed:** thêm collection/cách duyệt mới không sửa client | Có thể **chậm hơn** truy cập trực tiếp với collection đặc thù |
| Duyệt **song song** nhiều iterator; có thể **tạm dừng** và tiếp tục (lazy, pagination) | Cẩn thận khi collection bị **sửa trong lúc duyệt** (`ConcurrentModificationException`) |

```chart
type: radar
labels: [Phổ biến, Dễ hiểu, Linh hoạt, Giảm coupling, Ít phức tạp]
series:
  - title: Iterator
    data: [5, 5, 3, 4, 4]
width: 55%
beginAtZero: true
```

```mermaid
flowchart LR
    IT((Iterator))
    IT -- "duyệt cây Composite" --- CP[["Composite"]]
    IT -- "lưu vị trí duyệt để quay lại" --- MEM[["Memento"]]
    IT -- "duyệt + áp thao tác lên từng phần tử" --- VIS[["Visitor"]]
    IT -- "createIterator() là<br/>Factory Method" --- FM[["Factory Method"]]
    IT -. "ở mức kiến trúc" .-> PG["Cursor-based<br/>pagination API"]
```

**Liên kết kiến thức:**
- [[w3/03-headless-component|W3 – Headless Component]]: **keyboard navigation** trong dropdown/listbox headless (↑/↓ để di chuyển `activeIndex`, wrap-around khi tới cuối) là một Iterator trên danh sách option — logic duyệt tách khỏi UI render.
- [[w3/02-modularizing-react-applications|W3 – Modularizing React]]: tách logic (hook) khỏi view — cùng tinh thần "client không cần biết cấu trúc dữ liệu bên trong".
- Thực tế: **cursor-based pagination** (`?cursor=abc&limit=20`) của REST/GraphQL API là Iterator ở quy mô hệ thống.
- So sánh: [[w5/02-structural-patterns/03-composite|Composite]] · [[w5/03-behavioral-patterns/10-visitor|Visitor]] · [[w5/03-behavioral-patterns/05-memento|Memento]]

## 🔗 Liên kết kiến thức
- [[knowledge/w5/03-behavioral-patterns/00-index|Mục lục thư mục]]
