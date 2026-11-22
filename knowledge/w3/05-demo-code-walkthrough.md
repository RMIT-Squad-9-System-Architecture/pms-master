---
tags: [frontend, react, demo-code, w3]
aliases: [W3 Demo Code, Frontend Demo Walkthrough, GridTable Headless, Headless Carousel]
---
# 💻 Demo code W3 — 3 kiến trúc trên cùng một app User

> [!abstract] TL;DR
> Thầy đưa **cùng một app quản lý User** (bảng card + form thêm + sửa/xóa) viết theo 3 kiến trúc: `W3-Frontend-LayerBase` (Layer-based, kèm bản "all-in-one" để so sánh), `W3-Frontend-ModularizedComponent` (Modularized) và `W3-Frontend-Demo` (Headless `GridTable`). Tutorial kèm thêm 2 zip: **Headless Carousel** và **Headless GridTable**. Đọc code theo thứ tự: all-in-one ❌ → layer-based → modularized → headless.

**Điều hướng:** [[w3/00-index|🏠 W3 Index]] · ← Prev [[w3/04-frontend-architecture-styles|Frontend Architecture Styles]] · Next → [[w3/06-interactive-c4-labs|Interactive labs]]

**Nguồn:** `Inclass/W3-Frontend-*` (= `W3-Demo-Frontend.zip`), `Tutorial/Week1_HeadlessCarouselSolution.zip`, `Tutorial/Week1_Headless_Component_GridTable.zip`.

## 📑 Mục lục

| # | Phần | Nội dung chính |
|---|---|---|
| 1 | [[#1. Phần chung của cả 3 project]] | HttpRequest, URL config, InputField |
| 2 | [[#2. Bản all-in-one — "Full House"]] | Anti-pattern để so sánh |
| 3 | [[#3. Layer-based]] | Cây thư mục, luồng thêm/xóa user |
| 4 | [[#4. Modularized Component]] | Cây thư mục theo module |
| 5 | [[#5. Headless — GridTable]] | UserTable / ProductTable dùng chung một bảng |
| 6 | [[#6. Tutorial zip — Headless Carousel]] | Hook được truyền vào như prop |
| 7 | [[#7. Bảng so sánh "một tính năng nằm ở đâu?"]] | Ôn nhanh |

---

## 1. Phần chung của cả 3 project

Đây là **standard layers** (xem [[w3/04-frontend-architecture-styles#2.1 Cấu trúc thư mục (slide 3)|§2.1]]): `http_call/`, `service_url/`, input dùng chung. Tech: React (CRA), Tailwind CSS, Material UI (icons, Button).

```js
// service_url/AppUrlConfig.js — cấu hình host backend ở MỘT chỗ
const HOST_PORT = 8081
const HOST_URL = "http://localhost:" + HOST_PORT
export default HOST_URL

// service_url/CustomerUrlConfig.js
const CUSTOMER_SERVICE_URL = `${HOST_URL}/customers`
export default { CUSTOMER_SERVICE_URL }

// http_call/HttpRequest.js — "HttpUtil" trên sơ đồ C4: mọi service đều đi qua đây
export default async function sendHttpRequest(url, method = 'GET', body = null) {
  let response = await fetch(url, { method, body, headers: { "Content-Type": "application/json" } })
  let jsonData = ""
  try { jsonData = await response.json() } catch { jsonData = "{}" }
  return { json: jsonData, status: response.status, responseHeader: response.headers }
}
```

| File | Vai trò trên C4 | Vì sao tách |
|---|---|---|
| `AppUrlConfig.js`, `CustomerUrlConfig.js` | **URL Config** | Đổi port/host chỉ sửa 1 file; component không hard-code URL |
| `HttpRequest.js` | **HttpUtil** | Một adapter HTTP: header JSON, parse JSON an toàn, trả `{json, status}` thống nhất |
| `InputField.jsx`, `Button.jsx` | **Reusable** (atomic UI) | Dùng ở mọi form |

---

## 2. Bản all-in-one — "Full House"

`W3-Frontend-LayerBase/src/component/user_all_in_one/UserTableFullHouse.jsx` (+ `UserCardEditFullHouse`, `UserCardViewFullHouse`) gói **tất cả** vào một component: `useState` danh sách, `useRef` form, `constructUser` (FormData → object), `submitUser`, gọi thẳng `sendHttpRequest` + `CustomerUrlConfig`… Trong `page/UserPage.jsx` có dòng comment để bật thử:

```jsx
export default function UserPage() {
  return (
    <UserTable />
    // <UserTableFullHouse /> // Uncomment to use the all-in-one user table
  );
}
```

→ Đây là **Single Component Application** của bài [[w3/02-modularizing-react-applications#2. Năm giai đoạn tiến hóa của một ứng dụng React|Modularizing React]]: đọc một file phải hiểu cả UI, state, network.

---

## 3. Layer-based

```text
W3-Frontend-LayerBase/src/
├── page/UserPage.jsx
├── component/user/            UserTable, UserCard, UserCardView, UserCardEdit, UserPanel
├── component/product/         product_card/ui, product_table/{api,ui}
├── component_reusable/        input_field/InputField.jsx
├── hook/user/                 useGetUserData, useRefNewUser, useRefEditUser, deleteUser
├── api/user/                  getUsers, addUser, editUser, deleteUser      ← "service layer"
├── http_call/HttpRequest.js
└── service_url/               AppUrlConfig, CustomerUrlConfig
```

**Luồng "Thêm user"** đi qua 3 thư mục tầng:

```mermaid
sequenceDiagram
    participant UI as component/user/UserPanel.jsx
    participant H as hook/user/useRefNewUser.js
    participant S as api/user/addUser.js
    participant HTTP as http_call/HttpRequest.js
    participant BE as Backend :8081/customers
    UI->>H: onSubmit → submitUser(e, reloadFunction)
    H->>H: e.preventDefault(), FormData(userFormRef) → object, reset form
    H->>S: addNewUser(user)
    S->>HTTP: sendHttpRequest(URL, "POST", JSON)
    HTTP->>BE: POST /customers
    BE-->>HTTP: 200
    HTTP-->>H: {json, status}
    H->>UI: status 200 → reloadUsersFunc() (tải lại bảng)
```

```js
// hook/user/useRefNewUser.js
const useRefNewUser = () => {
  const userFormRef = useRef(null);
  const constructUser = () => {
    const formData = new FormData(userFormRef.current);
    const formValues = Object.fromEntries(formData.entries());   // {firstName, lastName, email, balance}
    userFormRef.current.reset();
    return formValues
  }
  const submitUser = async (e, reloadUsersFunc) => {
    e.preventDefault();
    let response = await addNewUser(constructUser());
    if (response.status == 200) reloadUsersFunc();
    // handle error cases here
  }
  return { userFormRef, submitUser }
}

// hook/user/deleteUser.js  →  api/user/deleteUser.js
export default async function sendDeleteRequest(user, reloadUsersFunc) {
  const response = await deleteUser(user.id);          // DELETE /customers/{id}
  if (response.status === 200) reloadUsersFunc();
}
```

`useRef` + `name` attribute: input **không cần state** cho từng ô; lúc submit đọc cả form bằng `FormData`. (Lab sửa user dùng `useState` thay thế — xem [[w3/09-lab-update-delete-user|Lab]].)

---

## 4. Modularized Component

```text
W3-Frontend-ModularizedComponent/src/component/
├── user/
│   ├── user_table/      ui/UserTable.jsx   hook/useGetUserData.js   api/UserTableService.js
│   ├── user_card/       ui/UserCard, UserCardView, UserCardEdit
│   │                    hook/useRefEditUser.js, deleteUser.js
│   │                    api/editUser.js, deleteUser.js
│   └── panel_new_user/  ui/UserPanel.jsx   hook/useRefNewUser.js    api/addUser.js
└── product/product_table/  ui/ProductTable.jsx  hook/useGetProductData.js  api/ProductApi.js
component_reusable/  button/Button.jsx  input_field/InputField.jsx
```

Code **giống hệt** bản layer-based — chỉ **chuyển file** về đúng module. Muốn mang "bảng user" sang dự án khác → copy thư mục `user/`.

Nhưng nhìn kỹ: `useGetUserData` và `useGetProductData` gần như **trùng nhau**, `UserTable.jsx` và `ProductTable.jsx` cùng một lưới card → **Code Repetition** (con của slide 14).

```js
// user_table/hook/useGetUserData.js
function useGetUserData () {
  const [items, setItems] = useState([])
  async function fetchItems () { setItems(await loadUserData()) }   // ← chỉ khác dòng này
  useEffect(() => { fetchItems() }, [])
  return { items, fetchItems }
}
```

---

## 5. Headless — GridTable

`W3-Frontend-Demo/src/reusable/grid_table/` gom phần trùng lặp thành **một template**:

```jsx
// reusable/grid_table/hook/useGetGridTableData.js — headless hook: nhận service làm tham số
function useGridTableLoadData (loadItemApi) {
  const [items, setItems] = useState([])
  async function fetchItems () { setItems(await loadItemApi()) }
  useEffect(() => { fetchItems() }, [])
  return { items, fetchItems }
}

// reusable/grid_table/GridTable.jsx — template UI: lưới responsive, không biết User hay Product
const GridTable = ({ CardComponent, loadItemApi, NewItemPanel }) => {
  const { items, fetchItems } = useGridTableLoadData(loadItemApi)
  return (
    <>
      {NewItemPanel ? <NewItemPanel reloadFunction={fetchItems}/> : null}
      <div className="grid sm:grid-cols-1 md:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 mx-auto p-4 gap-4">
        {items.map((item, index) => <CardComponent item={item} key={index} />)}
      </div>
    </>
  );
};

// component/user/user_table/UserTable.jsx — business component chỉ còn "cấu hình"
export default function UserTable() {
  return <GridTable CardComponent={UserCard} loadItemApi={loadUserData} NewItemPanel={UserPanel} />;
}
// component/product/product_table/ProductTable.jsx
export default function ProductTable() {
  return <GridTable CardComponent={ProductCard} loadItemApi={loadProductData} />;
}
```

```mermaid
flowchart LR
    UT["UserTable"] -- "CardComponent=UserCard<br/>loadItemApi=loadUserData<br/>NewItemPanel=UserPanel" --> GT["GridTable<br/>(template UI)"]
    PT["ProductTable"] -- "CardComponent=ProductCard<br/>loadItemApi=loadProductData" --> GT
    GT --> HK["useGridTableLoadData(loadItemApi)<br/>headless hook"]
    HK -- "gọi service được truyền vào" --> SV["loadUserData / loadProductData"]
    SV --> HTTP["sendHttpRequest"]
    GT -- "render từng item" --> CARD["UserCard / ProductCard"]
    style GT fill:#1F618D,stroke:#154360,color:#ffffff
    style HK fill:#1F618D,stroke:#154360,color:#ffffff
```

| Prop của GridTable | Ai cung cấp | Tương ứng slide 18 |
|---|---|---|
| `loadItemApi` (service) | Component nghiệp vụ | *Headless Table Hook gets the Service call from the Business Feature UI* |
| `CardComponent` (UI) | Component nghiệp vụ | *Headless Table gets the UI rendering of Cards from the User Card* |
| `NewItemPanel` (tùy chọn) | Component nghiệp vụ | Mở rộng template mà không sửa nó |

`UserTableService.loadUserData` còn xử lý status: `200` → trả `response.json`; `>=500` → `"Server Error"`; `>=400` → `"Client Error"`.

> ⚠️ Ở bản demo này, `GridTable` (headless) nằm ở `reusable/` và **không import gì từ `component/user`** — đúng quy tắc phụ thuộc: *business imports headless, headless never imports business* (xem [[w3/06-interactive-c4-labs#2. Lab Headless UI — Student portal|Lab Headless]]).

---

## 6. Tutorial zip — Headless Carousel

`Week1_HeadlessCarouselSolution.zip` có `AllInOneCarousel.jsx` mở đầu bằng comment:

> *"IF YOU WANT A PROMISING FUTURE AND YOUR TEAMMATES LOVE YOU, YOUR FINAL CODE SHOULD NOT LOOK LIKE BELOW"*

và bản đã tách:

```text
component/carousel/
├── Carousel.jsx                                   ← chỉ ghép UI
├── hook/CarouselEventHandler.js                   ← headless: currentIndex, auto-play, goToNext...
├── api/CarouselApiCall.js                         ← getImagePaths()
└── child_component/
    ├── carousel_body/CarouselBody.jsx
    ├── carousel_button/CarouselButton.jsx         ← BACK / NEXT
    └── carousel_navigation_dot/CarouselNavigationDots.jsx
```

```jsx
// App.js — hook được TRUYỀN VÀO như một prop
<Carousel images={getImagePaths()} carouselEventHandlers={useCarouselEventHandlers} />

// Carousel.jsx
const Carousel = ({ images, carouselEventHandlers }) => {
  const { currentIndex, goToPrevious, goToNext, goToSlide } = carouselEventHandlers(images);
  return (
    <div className="relative xs:w-full md:w-1/2 mx-auto h-[400px]">
      <CarouselBody imageUrl={images[currentIndex]} />
      <CarouselButton direction={BACK} onClickButtonAction={goToPrevious} />
      <CarouselButton direction={NEXT} onClickButtonAction={goToNext} />
      <CarouselNavigationDots images={images} currentIndex={currentIndex} onClickButtonAction={goToSlide} />
    </div>
  );
};
```

| Logic trong `useCarouselEventHandlers(images)` | Chi tiết |
|---|---|
| State | `currentIndex`, `isCarouselActive` |
| Auto-play | Khi không active: `setInterval` 2 giây chuyển slide (quay vòng), cleanup `clearInterval` |
| Người dùng tương tác | `goToSlide`, `goToPrevious`, `goToNext` (quay vòng đầu/cuối) đặt `isCarouselActive = true` → **dừng auto-play 5 giây** (`setTimeout`) rồi chạy lại |

Zip `Week1_Headless_Component_GridTable.zip` là phiên bản tiền thân: `grid_table/GridTable.jsx` + `user_table/`, `product_table/` mỗi cái có `api/` và `child_component/` card riêng — dùng để luyện tự refactor thành `GridTable` headless như mục 5.

---

## 7. Bảng so sánh "một tính năng nằm ở đâu?"

| Câu hỏi | Layer-based | Modularized | Headless (Demo) |
|---|---|---|---|
| UI bảng user | `component/user/UserTable.jsx` | `component/user/user_table/ui/` | `component/user/user_table/UserTable.jsx` (chỉ cấu hình) |
| Logic load dữ liệu | `hook/user/useGetUserData.js` | `user_table/hook/useGetUserData.js` | `reusable/grid_table/hook/useGetGridTableData.js` (dùng chung) |
| Gọi API | `api/user/getUsers.js` | `user_table/api/UserTableService.js` | `user_table/api/UserTableService.js` |
| Thêm "bảng product" phải viết | UI + hook + api ở 3 thư mục | 1 module mới nhưng lặp hook/lưới | Chỉ `ProductCard` + `loadProductData` |

---

## 🔗 Liên kết kiến thức
- Lý thuyết 3 kiến trúc → [[w3/04-frontend-architecture-styles|Frontend Architecture Styles]]
- Headless pattern gốc (useDropdown, useService) → [[w3/03-headless-component|Headless Component]]
- Lab sửa/xóa user dựa trên code này → [[w3/09-lab-update-delete-user|Lab Update & Delete]]
- React cơ bản (useState, useEffect, useRef) → [[w1/06-react-learning/00-index|W1 – React learning]]
