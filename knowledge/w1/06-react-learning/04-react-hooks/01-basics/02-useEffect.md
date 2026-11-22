---
tags: [knowledge]
aliases: [useEffect]
---
# useEffect

> [!abstract] Tóm tắt
> Ghi chú về **useEffect**; nội dung này tổng hợp kiến thức và hướng dẫn liên quan.

**Điều hướng:** [[knowledge/w1/06-react-learning/04-react-hooks/01-basics/00-index|Mục lục thư mục]]

---

Nếu `useState` là **"cuốn sổ tay"** giúp Component ghi nhớ dữ liệu, thì **`useEffect` là một "người quản gia"** chuyên đi làm những công việc lặt vặt (Side effects) _sau khi_ giao diện đã được vẽ ra màn hình.

___
## 1. "Side effect" (Tác dụng phụ) là cái quái gì?

Nhiệm vụ chính của React là: **Nhận dữ liệu -> Vẽ ra HTML hiển thị lên màn hình**. Bất cứ hành động nào **nằm ngoài** việc vẽ HTML này đều được gọi là "Side effect". Ví dụ:

- Gọi điện thoại lên server để xin dữ liệu (Fetch API).
    
- Cài đặt một đồng hồ đếm ngược (setTimeout, setInterval).
    
- Lắng nghe người dùng cuộn chuột hay gõ phím.
    
- Thay đổi tiêu đề của tab trình duyệt (`document.title`).
    

Bạn KHÔNG ĐƯỢC viết các hành động này trực tiếp bên trong Component, vì mỗi lần React vẽ lại giao diện, nó sẽ gọi lại các hành động này liên tục gây lỗi hoặc treo máy. Bạn phải giao nó cho "người quản gia" `useEffect`.

```mermaid
graph TD
    Data[Nhận Dữ Liệu <br> Props / State] --> ReactCore(React Component)
    
    ReactCore -->|Nhiệm vụ chính <br> Đồng bộ, nhanh chóng| HTML[Vẽ ra HTML lên màn hình]

    ReactCore -.-x|❌ KHÔNG ĐƯỢC LÀM TRỰC TIẾP| SE_Direct[Làm Side Effects trực tiếp]

    ReactCore ===>|✅ Giao việc cho quản gia| UseEffect{useEffect}
    UseEffect -->|Tác vụ 1| SE1(Gọi API xin dữ liệu)
    UseEffect -->|Tác vụ 2| SE2(Cài đặt đồng hồ setTimeout)
    UseEffect -->|Tác vụ 3| SE3(Lắng nghe sự kiện chuột/phím)
    UseEffect -->|Tác vụ 4| SE4(Đổi document.title)
    
    style ReactCore fill:#61dafb,stroke:#333,stroke-width:2px,color:black
    style UseEffect fill:#f9a826,stroke:#333,stroke-width:2px,color:black
    style SE_Direct fill:#ff4d4f,stroke:#333,stroke-width:2px,color:#1a1a1a
```

**(SAI)** *Nếu không dùng UseEffect()*
```mermaid
sequenceDiagram
    participant C as Component
    participant API as Server (Side Effect)
    participant UI as Màn hình

    Note over C,UI: ❌ CHUYỆN GÌ XẢY RA NẾU KHÔNG DÙNG useEffect?
    
    C->>UI: 1. Vẽ giao diện lần đầu
    C->>API: 2. Gọi API xin dữ liệu (Viết trực tiếp)
    API-->>C: 3. Trả về dữ liệu
    C->>C: 4. Cập nhật dữ liệu mới (State thay đổi)
    
    Note right of C: State thay đổi -> Bắt buộc Re-render!
    
    C->>UI: 5. Vẽ lại giao diện (Re-render)
    C->>API: 6. LẠI gọi API xin dữ liệu...
    API-->>C: 7. Trả về dữ liệu
    C->>C: 8. Cập nhật dữ liệu mới
    
    Note right of C: State lại thay đổi -> Lại Re-render!
    
    C->>UI: 9. Vẽ lại giao diện lần 3...
    Note over C,API: 💥 VÒNG LẶP VÔ TẬN (Infinite Loop) - Trình duyệt bị treo!
```

____
## 2. Cú pháp của useEffect

`useEffect` nhận vào 2 thứ: Một cái **hàm chứa việc cần làm**, và một cái **mảng điều kiện**.

JavaScript

```
import { useEffect } from 'react';

useEffect(() => {
  // 1. Công việc bạn muốn quản gia làm (Gọi API, đếm giờ...)
}, [mảng_điều_kiện]); // 2. Khi nào thì được làm?
```

____

## 3. Ba (03) "câu thần chú" của Mảng điều kiện (Dependency Array)

Đây là phần quan trọng nhất của `useEffect`. Cách bạn truyền mảng điều kiện sẽ quyết định khi nào "quản gia" đi làm việc.

**Kịch bản 1: KHÔNG truyền mảng (Rất ít dùng, cẩn thận toang)**

JavaScript

```
useEffect(() => {
  console.log("Tôi chạy lại rồi này!");
}); // Không có dấu [] ở cuối
```

- **Ý nghĩa:** Quản gia sẽ chạy làm việc **SAU MỖI LẦN** giao diện được cập nhật (re-render). Rất dễ gây ra vòng lặp vô tận (Infinite loop) làm đơ trình duyệt.
    

**Kịch bản 2: Truyền mảng rỗng `[]` (Dùng cực kỳ nhiều)**

JavaScript

```
useEffect(() => {
  console.log("Tôi chỉ chạy đúng 1 lần duy nhất thôi");
}, []); // Có dấu [] nhưng bên trong trống rỗng
```

- **Ý nghĩa:** Quản gia chỉ làm việc **ĐÚNG MỘT LẦN DUY NHẤT** ngay sau khi Component xuất hiện lần đầu tiên trên màn hình.
    
- **Ứng dụng:** Thường dùng để gọi API lấy dữ liệu từ server khi mới mở trang.
    

**Kịch bản 3: Truyền mảng có chứa biến `[biến_a, biến_b]` (Rất hay dùng)**

JavaScript

```
const [search, setSearch] = useState("");

useEffect(() => {
  console.log("Bạn vừa tìm kiếm từ khóa mới!");
}, [search]); // Mảng chứa biến search
```

- **Ý nghĩa:** Quản gia sẽ làm việc lần đầu tiên khi mở trang, VÀ làm việc lại **MỖI KHI** cái biến `search` kia bị thay đổi.
    
___

## 4. Hành động "Dọn dẹp" (Cleanup function)

Hãy tưởng tượng bạn bảo quản gia bật tivi (mở nhạc, đếm giờ). Khi bạn rời khỏi phòng (Component biến mất - unmount), tivi vẫn chạy ngầm gây hao tốn bộ nhớ. Bạn phải bảo quản gia tắt nó đi.

Cách làm là **trả về (return) một cái hàm** ở cuối `useEffect`:

JavaScript

```
useEffect(() => {
  // 1. Hành động: Bắt đầu bật đồng hồ đếm giây
  const dongHo = setInterval(() => {
    console.log("Tích tắc...");
  }, 1000);

  // 2. Dọn dẹp: Tắt đồng hồ khi Component bị hủy
  return () => {
    clearInterval(dongHo);
    console.log("Đã tắt đồng hồ!");
  };
}, []);
```

## 5. Tóm tắt chu trình sống (Mental Model)

1. React vẽ giao diện lên màn hình (Lần đầu).
    
2. `useEffect` chạy lần 1.
    
3. Người dùng bấm nút làm state thay đổi -> React vẽ lại giao diện (Lần 2).
    
4. `useEffect` kiểm tra cái mảng `[]`:
    
    - Nếu mảng rỗng `[]` -> Ngồi chơi không làm gì.
        
    - Nếu mảng có biến `[state]` mà state vừa đổi -> Chạy tính năng **Dọn dẹp** (của lần cũ) -> Chạy lại `useEffect` lần 2.
        
5. Người dùng tắt trang -> Chạy tính năng **Dọn dẹp** lần cuối.

```mermaid
graph TD
    Start((Bắt đầu Mở Trang)) --> B[1. React vẽ giao diện lên màn hình <br> <i>Lần đầu</i>]
    
    B --> C[2. useEffect chạy <br> <i>Lần 1</i>]
    
    C --> D[3. Người dùng tương tác làm State thay đổi <br> <b>React vẽ lại giao diện Lần 2</b>]
    
    D --> E{4. useEffect kiểm tra <br> mảng điều kiện}
    
    E -- "Mảng rỗng [ ]" --> F[Ngồi chơi không làm gì]
    E -- "Mảng có biến [state] <br> và state vừa đổi" --> G[Chạy tính năng <b>Dọn dẹp</b> <br> <i>của lần cũ</i>]
    
    G --> H[Chạy lại useEffect <br> <i>Lần 2</i>]
    
    F -.->|Tiếp tục tương tác| D
    H -.->|Tiếp tục tương tác| D
    
    C ====> I[5. Người dùng tắt trang <br> <i>Hoặc Component biến mất</i>]
    F ====> I
    H ====> I
    
    I --> J[Chạy tính năng <b>Dọn dẹp</b> <br> <i>Lần cuối</i>]
    
    J --> End((Kết thúc))

    style B fill:#61dafb,stroke:#333,color:#1a1a1a
    style C fill:#f9a826,stroke:#333,color:#1a1a1a
    style D fill:#61dafb,stroke:#333,color:#1a1a1a
    style E fill:#e0e0e0,stroke:#333,color:#1a1a1a
    style G fill:#ff4d4f,stroke:#333,color:#1a1a1a
    style J fill:#ff4d4f,stroke:#333,color:#1a1a1a
```
____
***Vậy useEffect() có tự đi dọn hộ mình?***
**Không, `useEffect` KHÔNG tự biết phải dọn dẹp cái gì.** Bạn bắt buộc phải tự viết code hướng dẫn nó dọn dẹp.

Để hướng dẫn `useEffect` dọn dẹp, bạn chỉ cần **`return` về một function** nằm ở dưới cùng bên trong `useEffect`.

Cú pháp chuẩn sẽ như thế này:

JavaScript

```
useEffect(() => {
  // 1. HÀNH ĐỘNG: Quản gia đi làm việc
  console.log("Bật tivi...");

  // 2. HƯỚNG DẪN DỌN DẸP: Bạn trả về (return) một cái hàm
  return () => {
    console.log("Tắt tivi đi!"); 
  };
}, []);
```

## 🔗 Liên kết kiến thức
- [[knowledge/w1/06-react-learning/04-react-hooks/01-basics/00-index|Mục lục thư mục]]

## ?? Li?n k?t ki?n th?c
- [[knowledge/w1/06-react-learning/04-react-hooks/01-basics/00-index|M?c l?c th? m?c]]
