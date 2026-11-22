---
tags: [knowledge]
aliases: [Overview]
---
# Overview

> [!abstract] Tóm tắt
> Ghi chú về **Overview**; nội dung này tổng hợp kiến thức và hướng dẫn liên quan.

**Điều hướng:** [[knowledge/w1/06-react-learning/04-react-hooks/05-custom-hook/00-index|Mục lục thư mục]]

---

## 1. Bản chất Custom Hook là gì?

Thực chất, Custom Hook **không có phép thuật gì của React cả**. Nó chỉ là một **hàm JavaScript bình thường** (như bao hàm khác). Điểm đặc biệt duy nhất là:

- Bên trong hàm này, bạn có gọi và sử dụng các Hooks có sẵn của React (như `useState`, `useEffect`).
    
- Hàm này trả về dữ liệu (biến, hàm) để Component khác lấy ra dùng.
___
## 2. Nó sinh ra để giải quyết vấn đề gì?

Vấn đề cốt lõi nó giải quyết là **Tránh lặp code (Reusability) và Tách biệt logic**.

| Tránh lặp code         | Giả sử bạn có 5 cái màn hình đều cần tính năng "Bật/Tắt một cái Popup". Thay vì màn hình nào bạn cũng phải viết lại `useState` (để lưu trạng thái bật/tắt) và các hàm `openPopup`, `closePopup`, bạn gom hết chúng vào một Custom Hook (ví dụ `useToggle`). 5 màn hình kia chỉ cần gọi `useToggle` ra xài. |
| ---------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Làm sạch Component** | Component chỉ nên tập trung vào việc hiển thị HTML. Những logic lằng nhằng (ví dụ: gọi API, xử lý data, bắt sự kiện chuột) nên được đẩy ra một file Custom Hook riêng cho gọn mắt.                                                                                                                         |
___
## 3. Hai (02) Quy tắc "sống còn" (Bắt buộc phải nhớ)

- **Quy tắc 1: Tên phải bắt đầu bằng chữ `use`**. Ví dụ: `useFetch`, `useWindowSize`, `useAuth`. Nếu bạn đặt tên là `fetchData` hay `getAuth`, React sẽ báo lỗi ngay lập tức khi bạn gọi `useState` bên trong nó. Chữ `use` là dấu hiệu để React biết đây là một Hook.
    
- **Quy tắc 2: Phải tuân thủ Luật của Hooks**. Vì Custom Hook chứa các Hook cơ bản bên trong, nên nó cũng không được gọi trong vòng lặp (`for`), câu điều kiện (`if/else`) hay function lồng nhau.

____
## 4. Sự hiểu lầm tai hại nhất: Chia sẻ "Logic" hay chia sẻ "Dữ liệu"?

Nhiều người mới lầm tưởng rằng gọi chung một Custom Hook thì dữ liệu (state) sẽ giống nhau. **Sai hoàn toàn!** Custom Hook chỉ chia sẻ **cách hoạt động (logic)**, mỗi lần bạn gọi nó ở một Component khác nhau, nó sẽ tạo ra một bộ nhớ hoàn toàn độc lập._(Ví dụ: 2 người cùng mua 1 công thức pha trà sữa (Custom Hook), nhưng ly trà sữa của người nào thì người nấy uống, không liên quan đến nhau)._ Để chia sẻ dữ liệu thực sự, bạn phải dùng `useContext` hoặc Redux.
___

## 5. Quy chuẩn trả về dữ liệu (Return)

Khác với Component luôn phải return ra HTML (JSX), Custom Hook có thể return ra bất cứ thứ gì bạn muốn (một số, một chuỗi, mảng, hoặc object).

- Thường trả về **Mảng (Array)** `[giaTri, hamXuLy]` nếu hook đó giống kiểu `useState`.
    
- Thường trả về **Object** `{ data, isLoading, error }` nếu hook đó trả về nhiều thông tin (như khi gọi API).

## 🔗 Liên kết kiến thức
- [[knowledge/w1/06-react-learning/04-react-hooks/05-custom-hook/00-index|Mục lục thư mục]]

## ?? Li?n k?t ki?n th?c
- [[knowledge/w1/06-react-learning/04-react-hooks/05-custom-hook/00-index|M?c l?c th? m?c]]
