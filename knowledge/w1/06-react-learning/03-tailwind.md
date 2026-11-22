---
tags: [knowledge]
aliases: [Tailwind]
---
# Tailwind

> [!abstract] Tóm tắt
> Ghi chú về **Tailwind**; nội dung này tổng hợp kiến thức và hướng dẫn liên quan.

**Điều hướng:** [[knowledge/w1/06-react-learning/00-index|Mục lục thư mục]]

---

Setup và khởi tạo dùng TailwindCSS
```
npm install -D tailwindcss@3 postcss autoprefixer
```

sau đó:
```
npx tailwindcss@3 init -p
```

___
Sau đó ta có bộ 2 file config tailwind:
1. postcss.config.js
```
module.exports = {

  plugins: {

    tailwindcss: {},

    autoprefixer: {},

  },

}
```

Đây là file cấu hình cho PostCSS, một công cụ xử lý CSS thông qua JavaScript.

- **`tailwindcss: {}`**: Khai báo Tailwind hoạt động như một plugin của PostCSS. Công cụ này sẽ đọc các class bạn viết và biên dịch chúng thành CSS thực tế.
    
- **`autoprefixer: {}`**: Tự động thêm các tiền tố (vendor prefixes như `-webkit-`, `-moz-`) vào các thuộc tính CSS. Điều này giúp giao diện web hiển thị đồng nhất trên nhiều trình duyệt khác nhau (Chrome, Safari, Firefox) mà bạn không cần tự tay tinh chỉnh.
2. tailwind.config.js
```
/** @type {import('tailwindcss').Config} */

module.exports = {

  content: [
	  "./src/**/*.{js,jsx,ts,tsx}", // thêm dòng này
  ],

  theme: {

    extend: {},

  },

  plugins: [],

}
```
- **`content: []`**: Mảng này khai báo đường dẫn đến các file chứa mã nguồn giao diện. Tailwind sẽ quét các file này để tìm ra những class nào đang được sử dụng (ví dụ: `text-red-500`, `flex`) và chỉ tạo ra mã CSS cho những class đó, giúp tối ưu dung lượng file cuối. **Đặc biệt lưu ý:** Mảng này của bạn đang trống, bạn phải sửa thành `content: ["./src/**/*.{js,jsx,ts,tsx}"]` để Tailwind nhận diện được code React trong thư mục `src`.
    
- **`theme: { extend: {} }`**: Nơi bạn định nghĩa lại hoặc mở rộng hệ thống thiết kế (Design System). Nếu bạn cần dùng mã màu riêng, kích thước font chữ mới, hay điểm breakpoint tùy chỉnh mà không muốn ghi đè hệ thống mặc định, bạn sẽ khai báo chúng bên trong `extend`.
    
- **`plugins: []`**: Nơi để chèn các plugin bên thứ ba nhằm mở rộng sức mạnh cho Tailwind (như @tailwindcss/forms hay @tailwindcss/typography).

___
Ở index.css
thêm dòng
```
@import "tailwind.css";
```


## 🔗 Liên kết kiến thức
- [[knowledge/w1/06-react-learning/00-index|Mục lục thư mục]]

## ?? Li?n k?t ki?n th?c
- [[knowledge/w1/06-react-learning/00-index|M?c l?c th? m?c]]
