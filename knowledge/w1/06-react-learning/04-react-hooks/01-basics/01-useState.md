---
tags: [knowledge]
aliases: [useState]
---
# useState

> [!abstract] Tóm tắt
> Ghi chú về **useState**; nội dung này tổng hợp kiến thức và hướng dẫn liên quan.

**Điều hướng:** [[knowledge/w1/06-react-learning/04-react-hooks/01-basics/00-index|Mục lục thư mục]]

---

Để hiểu **`useState`** một cách dễ nhất, hãy tưởng tượng Component trong React giống như một người có "trí nhớ cá vàng". Mỗi lần màn hình cập nhật (re-render), Component sẽ quên sạch mọi thứ trước đó.

**`useState` chính là một "cuốn sổ tay"** giúp Component ghi nhớ lại dữ liệu (trạng thái) của nó giữa những lần cập nhật, và quan trọng nhất: **khi bạn viết cái mới vào sổ, React sẽ tự động vẽ lại giao diện để hiển thị cái mới đó.**

Dưới đây là giải thích từ A-Z về `useState`.

____
## 1. Tại sao không dùng biến bình thường (let, var)?

Nếu bạn dùng biến bình thường:

JavaScript

```
let count = 0;
count = count + 1; // Giá trị có tăng, nhưng màn hình KHÔNG đổi!
```

React sẽ không biết biến `count` đã thay đổi để cập nhật lại màn hình (UI). Khi dùng `useState`, bạn nói với React rằng: _"Này, khi giá trị này thay đổi, hãy làm mới lại giao diện cho tôi nhé!"_.

___
## 2. Cú pháp của useState

Bạn luôn khai báo `useState` bằng cách viết như sau:

JavaScript

```
const [giaTri, setGiaTri] = useState(giaTriBanDau);
```

Nghe có vẻ hơi lạ với cặp ngoặc vuông `[]`, nhưng thực chất nó là:

1. **`giaTriBanDau`**: Bỏ gì vào ngoặc tròn cũng được (số `0`, chữ `""`, mảng `[]`, boolean `false`...). Đây là giá trị khởi điểm.
    
2. **`giaTri`**: Là cái biến để bạn lấy ra xem/hiển thị lên màn hình.
    
3. **`setGiaTri`**: Là cái "bút" (một hàm) dùng để thay đổi `giaTri`. **Bạn chỉ được phép dùng cái bút này để sửa giá trị, không được sửa trực tiếp.**

___
## 3. Ví dụ thực tế: Nút bấm đếm số

Hãy xem một Component đơn giản, mỗi lần bấm nút thì số tăng lên 1:

JavaScript

```
import { useState } from 'react'; // Bắt buộc phải import

function MayDemSo() {
  // 1. Khai báo state: Tên là 'count', hàm cập nhật là 'setCount', ban đầu bằng 0
  const [count, setCount] = useState(0);

  // Hàm xử lý khi click nút
  const tangSo = () => {
    setCount(count + 1); // 2. Dùng 'setCount' để báo React tăng số lên
  };

  return (
    <div>
      <p>Bạn đã bấm {count} lần</p>
      <button onClick={tangSo}>Bấm vào đây</button>
    </div>
  );
}
```

**Quá trình diễn ra như sau:**

- Lần đầu chạy: `count` là `0`. Giao diện hiện "Bạn đã bấm 0 lần".
    
- Bạn bấm nút: Hàm `setCount(0 + 1)` được gọi. React ghi nhớ giá trị mới là `1`.
    
- React tự động load lại màn hình: Giao diện hiện "Bạn đã bấm 1 lần".
    

## 4. Ba (03) quy tắc "sống còn" khi dùng useState

- **Quy tắc 1: Gọi ở trên cùng.** Chỉ được khai báo `useState` ở ngay dòng đầu tiên bên trong Component. Không được đặt nó trong vòng lặp (`for`), hay câu điều kiện (`if/else`).
    
- **Quy tắc 2: KHÔNG BAO GIỜ sửa trực tiếp state.**
    
    - ❌ Sai: `count = count + 1`
        
    - ✅ Đúng: `setCount(count + 1)`
        
- **Quy tắc 3: Nếu giá trị mới phụ thuộc vào giá trị cũ (cực kỳ quan trọng).** Nếu bạn nhấn nút rất nhanh, đôi khi `count + 1` bị sai do React gom các lệnh lại. Cách chuẩn nhất khi cập nhật dựa trên giá trị cũ là truyền vào một hàm (callback):
    
    JavaScript
    
    ```
    // Thay vì: setCount(count + 1)
    // Hãy viết:
    setCount(giaTriCu => giaTriCu + 1); 
    ```

## 🔗 Liên kết kiến thức
- [[knowledge/w1/06-react-learning/04-react-hooks/01-basics/00-index|Mục lục thư mục]]

## ?? Li?n k?t ki?n th?c
- [[knowledge/w1/06-react-learning/04-react-hooks/01-basics/00-index|M?c l?c th? m?c]]
