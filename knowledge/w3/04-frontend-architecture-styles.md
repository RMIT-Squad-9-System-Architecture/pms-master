---
tags: [frontend, react, architecture-style, c4, w3]
aliases: [Frontend Architectural Styles, Layer-based React, Modularized Component, Headless UI Architecture]
---
# 🧱 Frontend Architectural Styles — Layer-based · Modularized · Headless UI

> [!abstract] TL;DR
> Bài in-class của thầy Tri Huynh áp dụng các style đã học vào **cấu trúc thư mục React** và **vẽ C4**. Có 3 kiến trúc, cái sau sửa nhược điểm cái trước:
> 1. **Layer-based** — chia theo tầng kỹ thuật (`component/`, `hook/`, `service/`). Đơn giản nhưng **phình thư mục, chuyển ngữ cảnh, khó tái dùng**.
> 2. **Modularized Component** — chia theo **tính năng**: mỗi component tự chứa **UI + Hook + Service**. Giảm chuyển ngữ cảnh, tái dùng dễ, nhưng **lặp code** khi nhiều component cùng một mẫu.
> 3. **Headless UI** — component nghiệp vụ **truyền hook/service và UI (card) vào** một component headless dùng chung (VD `HeadlessTable`) → hết lặp.

**Điều hướng:** [[w3/00-index|🏠 W3 Index]] · ← Prev [[w3/03-headless-component|Headless Component]] · Next → [[w3/05-demo-code-walkthrough|Demo code]]

**Nguồn:** `Preclass/W3 In-Class - Frontend Architecture Styles.pdf` (19 slide).

## 📑 Mục lục

| # | Phần | Nội dung chính |
|---|---|---|
| 1 | [[#1. Nền tảng N-Tier (Layer-based)]] | Presentation / Business / Data tier |
| 2 | [[#2. Kiến trúc 1 — Layer-based Components]] | Thư mục, C4 container, 3 sơ đồ tầng, pros/cons |
| 3 | [[#3. Kiến trúc 2 — Modularized Component]] | Thư mục, C4 container + component, pros/cons |
| 4 | [[#4. Kiến trúc 3 — Headless UI]] | Thư mục, C4 container, 2 component diagram |
| 5 | [[#5. So sánh 3 kiến trúc]] | Bảng + radar chart |
| 6 | [[#6. Cách vẽ C4 cho frontend React]] | Checklist vẽ diagram |

---

## 1. Nền tảng N-Tier (Layer-based)

Slide 2 nhắc lại Layered style (xem [[w3/01-architectural-styles/01-overview#5.1 Layered|§5.1]]): phân cấp, tầng dưới tổng quát hơn, strict layered chỉ gọi tầng kề.

| Tier | Trách nhiệm (slide) |
|---|---|
| **Presentation Tier** | Xử lý **giao diện** / trình bày dữ liệu cho client hoặc người dùng |
| **Business Tier** | Xử lý **business logic**, tính toán, điều phối quy trình để cung cấp dịch vụ |
| **Data Tier** | **Truy cập DB**, lấy dữ liệu, ghi dữ liệu vào DB |

Ở frontend React, ba tier này ánh xạ thành: **component** (presentation) → **hook** (business logic) → **service** (gọi API backend = "data access" của frontend).

---

## 2. Kiến trúc 1 — Layer-based Components

### 2.1 Cấu trúc thư mục (slide 3)

| Nhóm | Thư mục | Chứa gì |
|---|---|---|
| **Standard Layers** (có ở cả 3 kiến trúc) | `asset/` | File, ảnh, tài nguyên tĩnh |
| | `context/` | **Global state management** |
| | `util/` | Hàm tiện ích dùng khắp component |
| | `security/` | Công cụ bảo vệ hệ thống (VD giải mã/kiểm tra JWT) |
| | `config/` | Cấu hình **URL API backend** để dễ sửa |
| | `route/` | Cấu hình route tới các trang |
| | *(tùy chọn)* | Tầng cấu hình **axios / interceptors** cho request/response |
| **Layer-based Components** | `pages/` | Gom phần tử thành **trang** (Home, Profile…) |
| | `component/` | Phần tử **tái sử dụng dùng trong pages** (Search Bar, Product Table…) |
| | `ui/` hoặc `reusable/` | Phần tử UI **nguyên tử (atomic)** dùng khắp component |
| | `hook/` | **Business logic** |
| | `service/` | **Gọi API backend** |

```text
src/
├── asset/  context/  util/  security/  config/  route/     ← standard layers
├── pages/        UserPage.jsx
├── component/    user/UserTable.jsx, user/UserCard.jsx, product/...
├── reusable/     InputField.jsx, Button.jsx
├── hook/         user/useGetUserData.js, user/useRefNewUser.js, ...
└── service/      user/getUsers.js, user/addUser.js, user/deleteUser.js, ...
```

### 2.2 C4 Container diagram (slide 4)

![[assets/w3/fe-layer-based-container.png]]

Bên trong boundary **Frontend [Software System]**: Main (Root Component), Browser Router, Security, Layout (template, navbar, footer), State Management (Redux lưu Auth và Cart), Page, Assets, **Component**, Reusable, **Hook**, **Service**, URL Config, HttpUtil → Backend. Người dùng: Customer, Salesperson, Admin.

```mermaid
flowchart TB
    U["👤 Customer · Salesperson · Admin"] --> MAIN["Main<br/>Root Component"]
    MAIN --> RT["Browser Router"]
    RT --> SEC["Security"]
    RT --> LAY["Layout<br/>Templates, Navbar, Footer"]
    LAY --> SM["State Management<br/>Redux: Auth, Cart"]
    MAIN --> PG["Page"]
    PG --> AS["Assets"]
    PG --> CMP["Component layer<br/>TẤT CẢ UI của mọi trang"]
    CMP --> RE["Reusable<br/>atomic UI"]
    CMP --> HK["Hook layer<br/>TẤT CẢ business logic"]
    HK --> SM
    HK --> SV["Service layer<br/>TẤT CẢ API call"]
    SV --> URL["URL Config"]
    SV --> HTTP["HttpUtil"]
    HTTP --> BE[("Backend")]
    style CMP fill:#922B21,stroke:#641E16,color:#ffffff
    style HK fill:#922B21,stroke:#641E16,color:#ffffff
    style SV fill:#922B21,stroke:#641E16,color:#ffffff
```

| Tầng (đỏ trên slide) | Slide ghi |
|---|---|
| **Component layer** | chứa **All UI elements across different pages** |
| **Hook layer** | chứa **ALL business logic used by components** |
| **Service layer** | chứa **ALL backend API calls when a hook is triggered** |

### 2.3 Ba sơ đồ phóng to từng tầng (slide 5–7)

![[assets/w3/fe-layer-based-component-layer.png|600]]
![[assets/w3/fe-layer-based-hook-layer.png|600]]
![[assets/w3/fe-layer-based-service-layer.png|600]]

| Sơ đồ | Bên trong | Quan hệ |
|---|---|---|
| **Component Layer** | Nhóm *User Component* (User Table → User Card), nhóm *Login* (Login Form → OAuth Login Panel) | Page → các component group → Reusable; Component group → **Hook** |
| **Hook Layer** | Nhóm *User Hook* (**Get User Hook**: load user khi mở trang; **Delete User Hook**: sự kiện xóa trên User Card), nhóm *Login Hook* (gửi login request, báo sai credential khi fail) | Component → Hook groups → **Service** |
| **Service Layer** | Nhóm *User Service* (**Get User**: GET all users; **Delete User**: DELETE user theo ID), nhóm *Login Service* (POST login endpoint) | Hook → Service groups → URL Config, **HttpUtil** |

👉 Nhận xét: muốn hiểu tính năng "User" phải **mở cả 3 sơ đồ / 3 thư mục**.

### 2.4 Pros & Cons (slide 9)

| ✅ PROS | ❌ CONS |
|---|---|
| **Simple to set up, easy to learn** | **Bloating Folder Structures** — mỗi thư mục tầng chứa rất nhiều file, khó tìm |
| **Clear separation of concerns** | **Frequent Context Switching** — debug/code một tính năng phải nhảy giữa các tầng → tốn thời gian, giảm năng suất |
| **Ease of extension to new layers or sub-layers** (socket call, sub-components) | **Inconvenient Reuse** — muốn dùng lại 1 component ở app khác phải copy hook, component, service… từ nhiều tầng |

---

## 3. Kiến trúc 2 — Modularized Component

> *"Increase Reusability and Reduce Context Switching"* (slide 10)

### 3.1 Cấu trúc thư mục

| Thư mục | Chứa gì |
|---|---|
| *Standard Layers* | như trên |
| `pages/` | Gom thành trang |
| `components/` | Component dùng trong pages (Search Bar, Product Table…) — **mỗi component là một module**: |
| ├─ `hook/` | Business logic **riêng của component đó** |
| └─ `service/` (`api/`) | Gọi API backend **của component đó** |
| `ui/` / `reusable/` | Atomic UI dùng chung |

```text
src/component/user/
├── user_table/      ui/UserTable.jsx    hook/useGetUserData.js    api/UserTableService.js
├── user_card/       ui/UserCard.jsx, UserCardView.jsx, UserCardEdit.jsx
│                    hook/useRefEditUser.js, deleteUser.js   api/editUser.js, deleteUser.js
└── panel_new_user/  ui/UserPanel.jsx    hook/useRefNewUser.js     api/addUser.js
```

### 3.2 C4 Container diagram (slide 11)

![[assets/w3/fe-modularized-container.png]]

*"Instead of Layers, show the React component (groups) **by business capabilities**. Each component in the container contains its **UI, Hook, and Service**."*

```mermaid
flowchart TB
    U["👤 Customer · Salesperson · Admin"] --> MAIN["Main"]
    MAIN --> RT["Browser Router"] --> SEC["Security"]
    RT --> LAY["Layout"] --> SM["State Management"]
    MAIN --> PG["Page"]
    subgraph COMP["Components (Container Group)"]
        UC["User Components<br/>display, search, CRUD users"]
        LC["Login Components<br/>credentials, error, 3rd-party login"]
        OC["Other Components"]
    end
    PG --> COMP
    COMP --> RE["Reusable Components"]
    COMP --> URL["URL Config"]
    COMP --> HTTP["HttpUtil"] --> BE[("Backend")]
    style UC fill:#f4ecf7,stroke:#8e44ad,color:#1a1a1a
    style LC fill:#f4ecf7,stroke:#8e44ad,color:#1a1a1a
    style OC fill:#f4ecf7,stroke:#8e44ad,color:#1a1a1a
```

### 3.3 C4 Component diagram (slide 12)

![[assets/w3/fe-modularized-component.png]]

*"Show inner components and how the UI, hook, and service of different components interact with each other."*

```mermaid
flowchart LR
    PAGE["Page [React]"] --> UT
    subgraph UCONT["User Components [Container]"]
        subgraph UTG["User Table [Component Group]"]
            UT["User Table<br/>UI: hiển thị user"] --> GUH["Get User Hook<br/>load data khi mở trang"] --> GU["Get User<br/>GET all users"]
        end
        subgraph UCG["User Card [Component]"]
            UCARD["User Card<br/>UI: info mỗi user"] --> DUH["Delete User Hook<br/>sự kiện xóa"] --> DU["Delete User<br/>DELETE user theo ID"]
        end
        UT --> UCARD
    end
    UT -.-> RC["Reusable Components"]
    UCARD -.-> RC
    GU --> URL["URL Config"]
    DU --> URL
    GU --> HTTP["HttpUtil<br/>gửi REST, lưu response"]
    DU --> HTTP
    style UTG fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style UCG fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
```

### 3.4 Pros & Cons (slide 14)

> ⚠️ Tiêu đề slide 14 bị copy nhầm thành *"Pros and Cons of Layer-based…"* nhưng nội dung là của **Modularized Component**.

| ✅ PROS | ❌ CONS |
|---|---|
| **Reduce Context Switching** — UI, Hook, Service… nằm **chung một thư mục** | Phải **xác định ranh giới module tối ưu** để component có kích thước/phạm vi hợp lý |
| **Clear separation of concerns** | **Code Repetition** — nhiều component có **cùng mẫu UI, hook, service** nhưng **khác dữ liệu và service call** (VD UserTable vs ProductTable) → viết lặp |
| **Ease of extension** to add new components **AND** layers | → Lời giải: **Headless Components** |
| **Reuse components conveniently** — không phải gom code từ nhiều tầng | |

---

## 4. Kiến trúc 3 — Headless UI

> *"Pass Hooks and Services to a Headless UI Component. Decouple UI, Hook, and Service in a React Component"* (slide 15)

### 4.1 Cấu trúc thư mục

Giống Modularized, chỉ khác: `reusable/` giờ chứa **cả atomic UI lẫn headless elements** (VD `reusable/grid_table/GridTable.jsx` + `hook/useGetGridTableData.js`).

### 4.2 C4 Container diagram (slide 16)

![[assets/w3/fe-headless-container.png]]

*"Business-specific React Components pass its **hooks** and **services** to a Headless UI Component → Headless Components need the Hook and UI of [business components]."*

Mũi tên đỏ đứt: **Reusable Components → User Components / Product Components** (headless lấy hook + UI từ component nghiệp vụ).

### 4.3 Component diagram 1 — Business Feature UI Component (slide 17)

![[assets/w3/fe-headless-business-component.png]]

*"The **User Table** UI passes the **Get User Service** to the **Headless Table** in the Reusable Component Container."*

### 4.4 Component diagram 2 — Headless Table Component (slide 18)

![[assets/w3/fe-headless-table-component.png]]

```mermaid
flowchart LR
    PAGE["Page"] --> UT
    subgraph UC["User Components [Container]"]
        UT["User Table<br/>business UI"]
        UCARD["User Card<br/>UI 1 card"]
    end
    subgraph RC["Reusable Components [Container]"]
        HT["Headless Table<br/>template UI dùng chung<br/>User Table, Product Table…"]
        HTH["Headless Table Hook<br/>logic áp cho bảng"]
    end
    UT -- "① truyền Get User service + User Card" --> HT
    HT -- "② gọi hook với service" --> HTH
    HTH -- "③ Load hooks for the table" --> UT
    HT -- "④ Load UI for each User Card" --> UCARD
    UT --> URL["URL Config"]
    HTH --> HTTP["HttpUtil"]
    style HT fill:#1F618D,stroke:#154360,color:#ffffff
    style HTH fill:#1F618D,stroke:#154360,color:#ffffff
```

| Slide 18 nói | Nghĩa là |
|---|---|
| Headless Table **lấy UI rendering của Card** từ User Card | Hình thức mỗi ô do component nghiệp vụ quyết định (`CardComponent={UserCard}`) |
| Headless Table **Hook** **lấy service call** từ Business Feature UI (User Table) | Nguồn dữ liệu do nghiệp vụ truyền vào (`loadItemApi={loadUserData}`) |
| Headless Table gọi hook để **lấy dữ liệu từ service được chỉ định** | Logic load (state, `useEffect`) viết **một lần** |
| **Có thể lấy user, product hay dữ liệu bất kỳ và render lên card tương ứng** | Một bảng — vô số loại dữ liệu |

Code tương ứng trong demo (chi tiết ở [[w3/05-demo-code-walkthrough|Demo code]]):

```jsx
// component/user/user_table/UserTable.jsx
export default function UserTable() {
  return <GridTable CardComponent={UserCard} loadItemApi={loadUserData} NewItemPanel={UserPanel} />;
}
// component/product/product_table/ProductTable.jsx
export default function ProductTable() {
  return <GridTable CardComponent={ProductCard} loadItemApi={loadProductData} />;
}
```

---

## 5. So sánh 3 kiến trúc

| Tiêu chí | Layer-based | Modularized Component | Headless UI |
|---|---|---|---|
| Chia thư mục theo | **Tầng kỹ thuật** | **Tính năng nghiệp vụ** | Tính năng + **khuôn headless dùng chung** |
| Code một tính năng nằm ở | 3+ thư mục | 1 thư mục module | 1 module nghiệp vụ (mỏng) + template trong `reusable/` |
| C4 container vẽ | Các **layer** (Component, Hook, Service) | Các **component group theo business capability** | Như Modularized + mũi tên Reusable ↔ business component |
| Context switching | Cao | Thấp | Thấp |
| Tái dùng sang app khác | Khó (copy nhiều tầng) | Dễ (copy 1 thư mục) | Dễ nhất (template + cấu hình) |
| Lặp code giữa UserTable / ProductTable | Có | **Có** | **Không** |
| Độ khó | Dễ nhất | Trung bình (chọn ranh giới module) | Cao hơn (thiết kế props/hook generic) |
| Hợp với | App nhỏ, team mới | App vừa/lớn chia theo tính năng | Nhiều màn hình chung một mẫu UI |

```chart
type: radar
labels: [Dễ học, Ít context switching, Tái sử dụng, Ít lặp code, Dễ mở rộng]
series:
  - title: Layer-based
    data: [5, 2, 2, 2, 3]
  - title: Modularized
    data: [4, 4, 4, 2, 4]
  - title: Headless UI
    data: [3, 4, 5, 5, 4]
width: 60%
beginAtZero: true
```

*Thang 1–5 là đánh giá tương đối dựa trên pros/cons trong slide.*

---

## 6. Cách vẽ C4 cho frontend React

| Bước | Làm gì | Lưu ý từ slide / tutorial |
|---|---|---|
| 1 | Vẽ **Person** (Customer, Salesperson, Admin…) và boundary **Frontend** | Backend nằm ngoài boundary frontend |
| 2 | Vẽ các **standard containers**: Main, Browser Router, Security, Layout, State Management, Page, Assets, URL Config, HttpUtil | Ghi công nghệ: `[React]`, Redux, … |
| 3 | Vẽ phần component **theo kiến trúc đã chọn** | Layer-based: 3 hộp Component / Hook / Service. Modularized/Headless: hộp **theo business capability** |
| 4 | Component diagram: phóng to một container | Hiện **UI → Hook → Service** của từng component và cách chúng tương tác |
| 5 | Headless: thể hiện **truyền hook/service và UI** | Mũi tên "Load hooks for the table", "Load UI for each card" |
| 6 | Mọi mũi tên có nhãn | Ghi kiểu giao tiếp: props, function call, HTTP REST… |

---

## 🔗 Liên kết kiến thức
- Lý thuyết nền: [[w3/01-architectural-styles/01-overview|Architectural Styles]] · [[w3/02-modularizing-react-applications|Modularizing React]] · [[w3/03-headless-component|Headless Component]]
- Code 3 project demo + Carousel/GridTable → [[w3/05-demo-code-walkthrough|Demo code]]
- Lab tương tác C4 + game Reuse Towers → [[w3/06-interactive-c4-labs|Interactive labs]]
- Áp dụng vào bài VietRice → [[w3/07-tutorial-vietrice-frontend|Tutorial VietRice]]
- C4 cơ bản → [[w1/03-c4-model/c4-04-L2-container|C4 L2 Container]] · [[w1/03-c4-model/c4-05-L3-component|C4 L3 Component]]
- Backend tương ứng (Layered vs Modular Monolith) → [[w2/02-modular-monolith-architecture|W2 – Modular Monolith]]
