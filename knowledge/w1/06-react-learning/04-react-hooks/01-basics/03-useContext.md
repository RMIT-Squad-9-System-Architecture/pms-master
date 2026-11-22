---
tags: [knowledge]
aliases: [useContext]
---
# useContext

> [!abstract] Tóm tắt
> Ghi chú về **useContext**; nội dung này tổng hợp kiến thức và hướng dẫn liên quan.

**Điều hướng:** [[knowledge/w1/06-react-learning/04-react-hooks/01-basics/00-index|Mục lục thư mục]]

---

Để hiểu **`useContext`**, trước tiên bạn phải biết đến một "căn bệnh" rất phổ biến trong React mang tên: **Prop Drilling (Truyền tay)**.

Hãy tưởng tượng sơ đồ gia phả Component của bạn gồm 4 đời: 
**Ông -> Cha -> Con -> Cháu**. 
Người "Ông" có một số tiền (dữ liệu/state) và muốn cho người "Cháu".

___
Trong React cơ bản, dữ liệu chỉ có thể chảy từ trên xuống dưới. Nghĩa là Ông phải đưa tiền cho Cha, Cha đưa cho Con, rồi Con mới đưa cho Cháu. Cha và Con không hề cần số tiền này, nhưng vẫn phải làm "người vận chuyển" bất đắc dĩ. Nếu gia phả có 10 đời thì bạn sẽ phải truyền tay 10 lần cực kỳ mệt mỏi.
___
## 3 Bước thiết lập trạm phát sóng (Context)

Quá trình sử dụng Context luôn đi theo đúng 3 bước: **Tạo trạm -> Mở máy phát -> Bắt sóng**.
### Bước 1: Tạo trạm phát sóng (`createContext`)

Đầu tiên, bạn phải tạo ra một không gian lưu trữ chung. Thường người ta tạo nó ở một file riêng hoặc ở ngoài Component.

JavaScript

```
import { createContext } from 'react';

// 1. TẠO TRẠM PHÁT SÓNG
// Biến ThemeContext này chính là "mật khẩu" để các nơi khác bắt sóng
export const ThemeContext = createContext();
```

### Bước 2: Mở máy phát sóng (`Provider`)

Tại Component cấp cao nhất (Component "Ông"), bạn dùng thẻ `<Context.Provider>` bọc tất cả các Component con lại. Thuộc tính `value` chính là dữ liệu bạn muốn phát đi.

JavaScript

```
import { useState } from 'react';
import { ThemeContext } from './ThemeContext'; // Import trạm vừa tạo
import ConChau from './ConChau'; // Một component chắt chút chít nào đó

function ComponentOng() {
  const [mauSac, setMauSac] = useState("Đỏ"); // Dữ liệu cần phát đi

  return (
    // 2. MỞ MÁY PHÁT: Bất kỳ ai nằm trong thẻ này đều bắt được sóng
    // value={mauSac} là dữ liệu được phát vào không trung
    <ThemeContext.Provider value={mauSac}>
      
      {/* Component ConChau có thể nằm tuốt sâu bên trong */}
      <ConChau /> 
      
    </ThemeContext.Provider>
  );
}
```

### Bước 3: Bắt sóng lấy dữ liệu (`useContext`)

Ở bất kỳ Component nào bên trong vùng phủ sóng, bạn chỉ cần gọi `useContext` và đưa cái "mật khẩu" (ThemeContext) vào là lấy được dữ liệu.

JavaScript

```
import { useContext } from 'react';
import { ThemeContext } from './ThemeContext'; // Import trạm để biết đường bắt sóng

function ComponentChau() {
  // 3. BẮT SÓNG: Dùng hook useContext
  const mauSacHienTai = useContext(ThemeContext);

  return (
    <div style={{ color: mauSacHienTai }}>
      Màu sắc nhận được trực tiếp từ Ông là: {mauSacHienTai}
    </div>
  );
}
```

____
```mermaid
graph TD
  subgraph Cach1 [Cách cũ: Prop Drilling]
    A[👴 Ông <br/> Có số tiền: 100$] -->|props: 100$| B[👨 Cha <br/> Không xài tiền]
    B -->|props: 100$| C[👦 Con <br/> Không xài tiền]
    C -->|props: 100$| D[👶 Cháu <br/> Cần 100$ để mua kẹo]
  end

  subgraph Cach2 [Cách mới: useContext]
    A2[👴 Ông <br/> 📡 Phát Wifi: 100$] -.-x|Không cần truyền| B2[👨 Cha]
    A2 -.-x|Không cần truyền| C2[👦 Con]
    A2 ===>|📱 Dùng useContext <br/> Bắt thẳng sóng| D2[👶 Cháu <br/> Nhận luôn 100$]
  end
  
  style Cach1 fill:#f9f9f9,stroke:#333333,color:#1a1a1a
  style Cach2 fill:#e6f7ff,stroke:#0050b3,color:#1a1a1a
```



## 🔗 Liên kết kiến thức
- [[knowledge/w1/06-react-learning/04-react-hooks/01-basics/00-index|Mục lục thư mục]]

## ?? Li?n k?t ki?n th?c
- [[knowledge/w1/06-react-learning/04-react-hooks/01-basics/00-index|M?c l?c th? m?c]]
