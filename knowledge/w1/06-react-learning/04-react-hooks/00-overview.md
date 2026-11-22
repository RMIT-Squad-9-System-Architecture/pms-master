---
tags: [knowledge]
aliases: [Overview]
---
# Overview

> [!abstract] Tóm tắt
> Ghi chú về **Overview**; nội dung này tổng hợp kiến thức và hướng dẫn liên quan.

**Điều hướng:** [[knowledge/w1/06-react-learning/04-react-hooks/00-index|Mục lục thư mục]]

---

| **Nhóm Hooks**                      | **Tên Hook**       | **Chức năng chính**                                                                               |
| ----------------------------------- | ------------------ | ------------------------------------------------------------------------------------------------- |
| **1. Cơ Bản**                       | `useState`         | Khai báo và quản lý trạng thái (state) trong component.                                           |
|                                     | `useEffect`        | Xử lý các side effects (gọi API, timer, event listener).                                          |
|                                     | `useContext`       | Đọc dữ liệu từ React Context, chia sẻ state toàn cục mà không cần truyền props.                   |
| **2. Tối Ưu Hóa Hiệu Suất**         | `useMemo`          | Ghi nhớ (cache) kết quả tính toán phức tạp, tránh tính toán lại không cần thiết.                  |
|                                     | `useCallback`      | Ghi nhớ định nghĩa hàm (function definition) để truyền cho component con, tránh re-render.        |
| **3. Quản Lý DOM & State Phức Tạp** | `useRef`           | Tham chiếu trực tiếp DOM hoặc lưu trữ giá trị thay đổi mà không gây re-render.                    |
|                                     | `useReducer`       | Thay thế `useState` cho các logic state phức tạp, phụ thuộc state cũ, hoặc object/array lớn.      |
|                                     | `useLayoutEffect`  | Chạy đồng bộ ngay sau khi DOM thay đổi và trước khi trình duyệt vẽ (paint), dùng để đo lường DOM. |
| **4. React 18+ (Xử lý đồng thời)**  | `useTransition`    | Đánh dấu các cập nhật state là không khẩn cấp, giữ cho UI tương tác mượt mà.                      |
|                                     | `useDeferredValue` | Trì hoãn việc render lại một phần UI bằng cách dùng phiên bản cũ của giá trị.                     |
|                                     | `useId`            | Tạo chuỗi ID duy nhất an toàn cho client/server (SSR), dùng cho các form element.                 |
| **5. Mở Rộng**                      | `Custom Hooks`     | Hàm tự tạo (bắt đầu bằng `use`) giúp đóng gói và tái sử dụng logic xử lý giữa nhiều component.    |

## 🔗 Liên kết kiến thức
- [[knowledge/w1/06-react-learning/04-react-hooks/00-index|Mục lục thư mục]]

## ?? Li?n k?t ki?n th?c
- [[knowledge/w1/06-react-learning/04-react-hooks/00-index|M?c l?c th? m?c]]
