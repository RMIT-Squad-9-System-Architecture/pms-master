---
tags: [frontend, c4, lab, headless-component, w3]
aliases: [W3 Interactive Labs, Modularized C4 Lab, Headless UI C4 Lab, Reuse Towers]
---
# 🧪 Lab tương tác W3 — 2 lab C4 + game Reuse Towers

> [!abstract] TL;DR
> Ba file HTML in-class giúp **thấy** kiến trúc chạy:
> 1. **Modularized Component C4 lab** (Customer Portal): C1 → C2 → C3, mỗi module = **UI → hook → service**, module **không import nhau**, gặp nhau qua **shared state**. Log in with Google là **page redirect**, không phải API call.
> 2. **Headless UI C4 lab** (Student portal): **business module import headless module, không bao giờ ngược lại**; headless có **UI + hook, không có service**; gọi ngược bằng **callback/template truyền qua props**.
> 3. **Reuse Towers**: game đếm số bước để tạo 2 tháp từ một template theo N-tier / Modularized / Headless.

**Điều hướng:** [[w3/00-index|🏠 W3 Index]] · ← Prev [[w3/05-demo-code-walkthrough|Demo code]] · Next → [[w3/07-tutorial-vietrice-frontend|Tutorial VietRice]]

**Nguồn:** `Inclass/modularized-component-c4-lab.html`, `Inclass/headless-ui-c4-lab.html`, `Inclass/reusability-minigame.html` (mở trực tiếp bằng trình duyệt, chạy offline).

## 📑 Mục lục

| # | Phần | Nội dung chính |
|---|---|---|
| 1 | [[#1. Lab Modularized Component — Customer Portal]] | C1/C2/C3, quy tắc module, 4 kịch bản, Google login |
| 2 | [[#2. Lab Headless UI — Student portal]] | Quy tắc phụ thuộc, 3 headless module, 2 biến thể provider |
| 3 | [[#3. Game Reuse Towers]] | Bài học từ 3 chế độ |
| 4 | [[#4. Câu hỏi thử thách trong lab — gợi ý trả lời]] | Trả lời các "Classroom challenge" |

---

## 1. Lab Modularized Component — Customer Portal

### 1.1 Ba góc nhìn

| View | Câu hỏi | Trong lab |
|---|---|---|
| **C1 · System context** | Bên trong và xung quanh Customer Portal có gì? | Customer, **Frontend**, **Backend** (cả hai nằm trong boundary Customer Portal — quy ước lớp học "mở" sẵn), hệ ngoài **Google, Stripe, Email server** (xám) |
| **C2 · Container** | Frontend được tổ chức thế nào? | **App shell** (main file, Main, Pages, Route config, Security config) + **3 feature module** (Login, Registration, Rating) + thư mục **shared** (Shared state, URL configs, HTTP library) |
| **C3 · Components** | Bên trong một module có gì? | **UI → hook → service** + phần shared mà nó dùng |

```mermaid
flowchart TB
    subgraph FE["Frontend · web application"]
        MAIN["main file"] --> MN["Main (root)"]
        MN --> RC["Route config"]
        MN --> SC["Security config"]
        MN --> PG["Pages"]
        subgraph MODS["modules/"]
            subgraph LG["login/"]
                LF["LoginForm"] --> UL["useLogin"] --> LS["loginService"]
            end
            subgraph RG["registration/"]
                RF["RegistrationForm"] --> UR["useRegistration"] --> RS["registrationService"]
            end
            subgraph RT["rating/"]
                TF["RatingForm"] --> URT["useRating"] --> TS["ratingService"]
            end
        end
        subgraph SH["shared/"]
            ST["Shared state"]
            URL["URL configs"]
            HTTP["HTTP library"]
        end
        PG --> LF
        PG --> RF
        PG --> TF
        UL --> ST
        UR --> ST
        URT --> ST
        LS --> URL
        LS --> HTTP
        RS --> HTTP
        TS --> HTTP
    end
    HTTP --> BE[("Backend API")]
    style SH fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
    style LG fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style RG fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style RT fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
```

### 1.2 Quy tắc của lab

| Quy tắc | Giải thích |
|---|---|
| **Pages chỉ dùng UI component của module** | Page không bao giờ gọi hook hay service của module. |
| **Mỗi module giữ UI, hook, service cùng nhau** | `LoginForm` / `useLogin` / `loginService` trong `modules/login/`. Ngoài module không ai gọi hook/service của nó. |
| **Modules never import each other** | Rating cần token đăng nhập → **đọc từ Shared state**, không import Login module. |
| **UI chỉ đọc shared state; hook đọc + cập nhật** | `RatingForm` đọc tên khách; `useRating` thêm rating đã lưu. |
| **Chỉ service biết URL** | Service đọc URL configs và gửi qua HTTP library; không component nào hard-code URL. |
| **Security config** | Chặn route phía frontend, nhưng **ẩn route không phải là authorization** — backend vẫn kiểm tra mọi request. |
| **Validation nằm ở hook** | `useLogin` lo validation, loading, errors (câu hỏi lab: *validation ở RegistrationForm hay useRegistration?* → **hook**, để UI chỉ render và logic test được độc lập). |

### 1.3 So sánh với N-tier lab (bảng trong lab)

| | N-tier lab · layers first | Lab này · modules first |
|---|---|---|
| Thư mục cấp cao | Mỗi **tầng** một thư mục: business components, hooks, service | Mỗi **tính năng** một thư mục (`modules/login/`, `modules/registration/`, `modules/rating/`) + `shared/` |
| Thêm tính năng | Thêm file vào **cả 3** thư mục tầng | Thêm **một** thư mục module |
| Shared state | Business components và hooks đọc/cập nhật | UI đọc; hook đọc + cập nhật |
| Backend URL | Service layer | Service của từng module, qua URL configs |

### 1.4 Các kịch bản (Play)

| Kịch bản | Luồng chính |
|---|---|
| **Submit a rating** | Security config chỉ cho khách đã đăng nhập vào trang rating → `RatingForm` → `useRating` **đọc token từ shared state** → `ratingService` lấy endpoint từ URL configs → HTTP library gửi rating **kèm token trong header** → backend kiểm token, lưu → `useRating` thêm vào shared state → "Thanks for your rating". |
| **Log in** | `LoginForm` → `useLogin` validate → `loginService` → backend kiểm mật khẩu, tạo session → `useLogin` lưu **session (customer + token)** vào shared state → mọi module thấy session. |
| **Register an account** | `RegistrationForm` → `useRegistration` validate → `registrationService` → backend lưu account và nhờ **email server** gửi welcome mail → shared state ghi "Account created, check your email". |
| **Log in with Google** | Xem 1.5. |

### 1.5 Log in with Google = page redirect (không phải API call, không phải webhook)

```mermaid
sequenceDiagram
    participant C as Customer (browser)
    participant FE as Frontend (loginService)
    participant BE as Backend (Spring Security)
    participant G as Google
    C->>FE: Click "Continue with Google"
    FE->>BE: Chuyển CẢ TRANG tới GET /oauth2/authorization/google
    BE->>G: Redirect tới trang đăng nhập Google
    C->>G: Nhập mật khẩu Google (không bao giờ nhập ở portal)
    G->>BE: Redirect về /login/oauth2/code/google kèm one-time code
    BE->>G: Đổi code lấy danh tính (server to server)
    BE->>FE: Tạo session (cookie), redirect về /login/callback
    FE->>BE: GET /api/accounts/me (cookie tự đi kèm)
    BE-->>FE: Customer đã đăng nhập
    FE->>FE: useLogin lưu customer vào shared state
```

| Câu hỏi lab | Trả lời |
|---|---|
| *Vì sao Google sign-in dùng page redirect, không dùng HTTP library?* | Một **API call (fetch) không thể hiển thị trang đăng nhập Google**; người dùng phải được đưa sang trang Google. Mật khẩu chỉ nhập ở Google. |
| *Hop nào browser làm, hop nào server-to-server?* | Browser: FE → BE → Google → BE → FE (`/login/callback`) và `GET /api/accounts/me`. **Server-to-server**: backend đổi one-time code với Google. |
| *Có webhook không?* | **Không**. Browser app **không có public URL** nên không nhận được webhook; nó chỉ đi theo redirect. |

Đường dẫn `/oauth2/authorization/google`, `/login/oauth2/code/google` là **mặc định của Spring Security**; `/login/callback` là route frontend do lab chọn.

---

## 2. Lab Headless UI — Student portal

> Định nghĩa trích trong lab: headless component *"responsible solely for logic and state management without prescribing any specific UI"* (Juntao Qiu). Ở lab này: **mỗi headless module = một hook (logic) + một UI mặc định có thể thay**.

### 2.1 Các khối

| Loại | Module | Gồm |
|---|---|---|
| **Business module** (có service) | **Profile** | `StudentProfile`, `useProfile`, `profileService`; dùng ActionButton "Edit profile"; hiển thị danh sách của FavoriteDestination |
| | **FavoriteDestination** | `FavoriteDestinationList`, `useFavoriteDestinations`, `favoriteService`; dùng SearchFilterPanel, HeadlessTable, ActionButton ("Remove" mỗi dòng) |
| | **GlobalTemperature** | `TemperatureResult`, `useGlobalTemperature`, `globalTemperatureService`, template `CityTemperatureCard`; dùng SearchFilterPanel, HeadlessTable |
| **Headless module** (UI + hook, **không service**) | **ActionButton** | `ActionButtonUI` + `useActionButton`; nhận `text`, `variant`, `action` |
| | **HeadlessTable** | `HeadlessTableUI` + `useHeadlessTable`; nhận `data`, layout variant, `RowTemplate` (tùy chọn), `rowActions` (tùy chọn) |
| | **SearchFilterPanel** | `SearchFilterPanelUI` + `useSearchFilterPanel`; nhận `filters`, `onSearch`, `onViewChange` |
| **Shared** | URL configs, HTTP library | **Chỉ service của business module** dùng |

```mermaid
flowchart LR
    subgraph BIZ["Business modules (có service)"]
        PR["Profile"]
        FD["FavoriteDestination"]
        GT["GlobalTemperature"]
    end
    subgraph HL["Headless modules (UI + hook, KHÔNG service)"]
        AB["ActionButton"]
        HT["HeadlessTable"]
        SF["SearchFilterPanel"]
    end
    PR -- "text, variant, action" --> AB
    PR -- "renders list với studentId" --> FD
    FD -- "data, rowActions" --> HT
    FD -- "filters, onSearch" --> SF
    FD -- "text, variant, action" --> AB
    GT -- "data, rowTemplate" --> HT
    GT -- "filters, callbacks" --> SF
    BIZ --> URL["URL configs"]
    BIZ --> HTTP["HTTP library"] --> BE[("Backend")]
    style HL fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
    style BIZ fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
```

### 2.2 Quy tắc phụ thuộc (dependency rule)

| Quy tắc | Ví dụ |
|---|---|
| **Business modules import headless modules; headless modules never import business modules** | `HeadlessTable` không biết gì về nhiệt độ hay favorites. |
| Headless **gọi ngược chỉ qua hàm/template được truyền vào props** (vẽ mũi tên chấm) | `action` của button, `onSearch`/`onViewChange` của panel, `RowTemplate`/`rowActions` của table. |
| Business → business chỉ **một chiều**, qua **component công khai** | `StudentProfile` render `FavoriteDestinationList` và truyền `studentId`; FavoriteDestination **không bao giờ** import Profile (nếu có → vòng phụ thuộc, không tách/tái dùng được). |
| **Criteria, not URLs** | Panel trao một **criteria object**; chỉ service của business module biến nó thành URL → cùng panel dùng cho **search ở backend** (GlobalTemperature) và **lọc local** (FavoriteDestination). |

### 2.3 Một nút, hai module

| | Profile | FavoriteDestination |
|---|---|---|
| Text | "Edit profile" | "Remove" (mỗi dòng, qua `rowActions`) |
| Variant (CSS) | `edit-btn` | `delete-btn` |
| Action | `updateProfile` (của `useProfile`) | `removeFavorite` (của `useFavoriteDestinations`) + **confirm message** |
| Giống nhau | Cùng `ActionButtonUI` + `useActionButton`: **chặn double click** (disabled khi pending), hỏi xác nhận khi được yêu cầu, hiện lỗi, gọi `onSuccess`. Mỗi nút một instance hook riêng. |

→ State **pending/confirm/error** thuộc `useActionButton`; state **dữ liệu nghiệp vụ** (profile, danh sách favorites) thuộc hook của business module.

### 2.4 HeadlessTable và SearchFilterPanel

| Module | Hành vi |
|---|---|
| **HeadlessTable** | `useHeadlessTable` suy ra **cột từ key của data** (hoặc prop `columns`), format, giữ thứ tự sort. `HeadlessTableUI` lặp data: có `RowTemplate` → render theo template (VD `CityTemperatureCard`, layout `card-table`); không có → **dòng mặc định một ô mỗi key** (`row-table`) + ô `rowActions` nếu có. |
| **SearchFilterPanel** | `useSearchFilterPanel` giữ **draft values**; bấm Search → dựng **criteria object** và gọi `onSearch`. Tùy chọn hiển thị (°C/°F) gọi `onViewChange` **ngay** và **không bao giờ tới backend**. UI: thanh search + mỗi filter một control (toggle, range slider, multi-select). |

### 2.5 GlobalTemperature — 2 biến thể

| | Variant 1 · No provider | Variant 2 · With provider |
|---|---|---|
| Ai đọc dữ liệu | Chỉ `TemperatureResult` | `TemperatureSearchFilterPanel` **và** `TemperatureTable` |
| Ai gọi hook | `TemperatureResult` gọi `useGlobalTemperature` trực tiếp | `TemperatureResultProvider` gọi **một lần** và chia sẻ `data, status, view, search, setView` qua context |
| Đáng dùng khi | **Một** component hiển thị kết quả search | **Nhiều** con chia sẻ một lần search |

Lưu ý: *một component không đọc được provider mà chính nó render* → vì vậy variant 2 phải có thêm `TemperatureTable` (con) thay vì để `TemperatureResult` tự đọc.

`useGlobalTemperature` giữ criteria, records và view °C/°F: `search(criteria)` gọi service; `setView` **chuyển đổi dữ liệu đang có, không gửi request** (→ câu hỏi "Show in Fahrenheit: vì sao không có request?").

---

## 3. Game Reuse Towers

Đề: **tạo 2 tháp từ một template** — Tháp 1: xanh dương, cổng vòm nâu, cờ vàng; Tháp 2: xanh lá, cổng vuông đỏ, không cờ. (Tháp 3 tùy chọn.)

| Chế độ | Cách chơi | Bài học (lab ghi) |
|---|---|---|
| **1 · N-tier** | Phần của template nằm ở **3 thư mục tầng**: kéo base từ `services/`, body từ `hooks/`, top từ `components/` cho từng tháp, rồi sơn từng phần. | Một tính năng nằm rải ở `components/`, `hooks/`, `services/` → tái dùng = **gom và sửa từng mảnh**. **Không gì đảm bảo tháp có cửa** — phải tự nhớ. Tháp 3 tốn quá nhiều bước nên **không được cung cấp**. |
| **2 · Modularized** | Template là **một module** (`modules/tower/`): kéo cả khối vào, rồi sơn từng phần. | Module **dễ tái dùng nguyên khối** (UI, hook, service đi cùng nhau) nhưng **không dễ tùy biến từ bên ngoài** — vẫn phải sửa bên trong. Cửa vẫn có thể quên. |
| **3 · Headless** | Template `headless/tower/` **cấu hình từ ngoài** bằng props: `variant` (màu), `gate` (mặc định cổng vòm nâu, override được), `flag?` (slot tùy chọn). Mở rộng template **một lần** cho mọi tháp. | Mỗi tháp **cấu hình từ bên ngoài**: variant cho màu, cổng mặc định từ template, override cho Tháp 2, slot cờ cho Tháp 1. **Mọi tháp có cửa từ template — không thể quên.** Thêm tháp gần như miễn phí. |

```mermaid
flowchart LR
    N["N-tier<br/>nhặt mảnh ở 3 thư mục<br/>nhiều bước nhất"] --> M["Modularized<br/>kéo nguyên module<br/>vẫn sửa bên trong"] --> H["Headless<br/>cấu hình qua props<br/>default + override + slot"]
    style N fill:#fdedec,stroke:#c0392b,color:#1a1a1a
    style M fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
    style H fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
```

---

## 4. Câu hỏi thử thách trong lab — gợi ý trả lời

| Câu hỏi | Gợi ý |
|---|---|
| *(Modular)* Trong N-tier lab thêm Booking chạm 3 thư mục; ở đây chạm mấy? | **1 thư mục** `modules/booking/` (+ 1 dòng URL config). |
| *(Modular)* Thiết kế module Booking | `BookingForm` (UI) → `useBooking` (hook: validate, loading, đọc session, ghi kết quả vào shared state) → `bookingService` (đọc URL config, gửi qua HTTP library). Dùng lại: shared state (token), URL configs (thêm `BOOKING_URL`), HTTP library. |
| *(Modular)* N-tier đặt BookingForm/useBooking/bookingService ở đâu? Bản nào dễ **xóa** tính năng hơn? | N-tier: `components/`, `hooks/`, `services/`. Modular dễ xóa hơn: **xóa một thư mục**. |
| *(Modular)* `useRating` cần token — vì sao đọc shared state thay vì gọi Login module? | Để **module không import nhau** → không coupling, tháo/thay Login không ảnh hưởng Rating. |
| *(Headless)* Module nào được gọi service? Làm sao biết? | Chỉ **business module**; headless không có service và không có mũi tên tới URL configs/HTTP library. |
| *(Headless)* Edit profile vs Remove favorite: gì đổi, gì giữ? Bước nào chặn double request? | Đổi: text, variant, action, confirm. Giữ: `ActionButtonUI` + `useActionButton`. `useActionButton` **disable nút khi pending** → chặn request đôi. |
| *(Headless)* Ai **tạo** nút Remove, ai **render**, ai **sở hữu** `removeFavorite`? | `FavoriteDestinationList` tạo qua `rowActions`; `HeadlessTableUI` render vào ô action mỗi dòng; `useFavoriteDestinations` sở hữu `removeFavorite`. |
| *(Headless)* Thiết kế "Visited countries" trên profile tái dùng HeadlessTableUI dạng card-table | Thuộc một business module (VD tạo module `VisitedCountry` hoặc trong Profile); truyền `data`, `variant="card-table"`, `RowTemplate={CountryCard}`. |
| *(Headless)* Trang nhiệt độ thêm biểu đồ cạnh bảng cùng một search → chọn variant nào? | **Variant 2 (provider)**; thêm `TemperatureChart` đọc records từ `TemperatureResultProvider`. |
| *(Headless)* Không có RowTemplate thì cột lấy từ đâu? Khi nào truyền `columns`? | Từ **key của data**; truyền `columns` khi muốn chọn/đổi thứ tự/đổi tên cột hoặc ẩn bớt key. |
| *(Headless)* Vì sao panel trao criteria thay vì URL? | Panel không biết backend → dùng được cho cả lọc local lẫn search server; **chỉ service biết URL**. |

---

## 🔗 Liên kết kiến thức
- Lý thuyết → [[w3/04-frontend-architecture-styles|Frontend Architecture Styles]] · [[w3/03-headless-component|Headless Component]] (context provider ≈ variant 2)
- Code tương ứng → [[w3/05-demo-code-walkthrough|Demo code]]
- OAuth2 / redirect → bảo mật backend ở các tuần sau; C4 → [[w1/03-c4-model/00-index|C4 Model]]
