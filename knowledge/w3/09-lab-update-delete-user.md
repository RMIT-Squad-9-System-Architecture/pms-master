---
tags: [lab, frontend, react, crud, w3]
aliases: [Week 3 Lab, Update and Delete Customer, React CRUD Update Delete]
---
# 🛠️ Week 3 Lab — Update & Delete một Customer trong React

> [!abstract] TL;DR
> Tuần 2 đã **đọc (GET)** và **tạo (POST)** user; Lab 3 làm **sửa (PUT)** và **xóa (DELETE)**. Quy trình Update có **6 bước**: trigger → handle event → cập nhật local state → hàm gọi API → xử lý response → cập nhật UI. Lời giải tách `UserCard` thành **`UserCardView`** và **`UserCardEdit`**, bật/tắt bằng state `isEditing`, logic nằm trong hook **`useRefEditUser`**, API ở **`editUser`**. Delete: **4 bước** + 5 lưu ý (error handling, UX, optimistic update, security, testing).

**Điều hướng:** [[w3/00-index|🏠 W3 Index]] · ← Prev [[w3/08-vietrice-frontend-worked-example|VietRice worked example]] · Next → [[w3/10-exam-cheat-sheet|Cheat sheet]]

**Nguồn:** `Tutorial/Week3LabDescription.pdf` (EEET2582). Code đầy đủ: `Inclass/W3-Frontend-ModularizedComponent/src/component/user/user_card/`.

## 📑 Mục lục

| # | Phần | Nội dung chính |
|---|---|---|
| 1 | [[#1. Quy trình Update chuẩn (6 bước)]] | Bảng 6 bước |
| 2 | [[#2. Lời giải Update từng bước]] | UserCard, View, Edit, hook, API |
| 3 | [[#3. Giải thích changeUserData]] | Spread + computed property |
| 4 | [[#4. Giải thích updateUser]] | preventDefault, await, status 200 |
| 5 | [[#5. Delete một Customer]] | 4 bước + lưu ý + code |
| 6 | [[#6. Lỗi và điểm cần cải thiện trong code mẫu]] | Để tránh mất điểm |

---

## 1. Quy trình Update chuẩn (6 bước)

| Bước | Tên | Làm gì |
|---|---|---|
| 1 | **Identify the Update Trigger** | Người dùng kích hoạt bằng gì: click nút, submit form, hay thay đổi input |
| 2 | **Handle the Update Event** | Viết event handler: `onClick` cho nút, `onChange` cho input |
| 3 | **Update Local State** | `useState` giữ dữ liệu customer, cập nhật khi người dùng sửa. *Hoặc* `useRef` trên form HTML, đặt `name` cho mỗi input, lúc submit dựng object từ form data |
| 4 | **Create an Update Function** | Hàm gọi API: dựng request body, dùng `fetch` hoặc **Axios** gửi **PUT/PATCH** |
| 5 | **Handle the API Response** | Thành công → cập nhật state / báo thành công. Lỗi → hiện lỗi hoặc xử lý phù hợp |
| 6 | **Update the UI** | Re-render để hiện dữ liệu mới: dùng state đã cập nhật hoặc **fetch lại** từ backend |

Lab khuyến khích tự dùng search engine và AI GPT để làm trước; chỉ xem lời giải khi đã cố gắng nhiều.

---

## 2. Lời giải Update từng bước

```mermaid
flowchart TB
    UT["UserTable<br/>truyền reloadTableFunction"] --> UC["UserCard<br/>state isEditing<br/>editHook = useRefEditUser(item)"]
    UC -- "isEditing = false" --> V["UserCardView<br/>nút ✏️ Edit · 🗑️ Delete"]
    UC -- "isEditing = true" --> E["UserCardEdit<br/>form Input + Save/Cancel"]
    E -- "onChange" --> CH["changeUserData"]
    E -- "submit" --> UP["updateUser(e, reload)"]
    CH --> H["useRefEditUser<br/>editedUser state"]
    UP --> H
    H -- "editUser(editedUser)" --> API["api/editUser.js<br/>PUT /customers"]
    API --> HTTP["sendHttpRequest"]
    H -- "status 200 → reload" --> UT
    V -- "Delete" --> DEL["sendDeleteRequest"]
    style H fill:#6C3483,stroke:#4A235A,color:#ffffff
```

### Bước 1 — Trigger: nút Edit + state `isEditing`

Ngoài `useRef` như tutorial, có thể dùng `useState`. Có một nút **Edit** để bật giao diện sửa → cần state `isEditing`. Hook riêng `useRefEditUser` quản lý dữ liệu user đang sửa.

Vì UserCard có **2 giao diện** (xem và sửa), để chung một component dễ rối, khó tìm bug → tách **`UserCardView`** và **`UserCardEdit`**:

```jsx
const UserCard = ({ index, item, reloadTableFunction }) => {
  const [isEditing, setIsEditing] = useState(false)
  const editHook = useRefEditUser(item);           // gọi hook ở ngoài điều kiện!
  return (
    <div>
      {!isEditing
        ? (UserCardView({ item, setIsEditing, reloadTableFunction }))
        : (UserCardEdit({ setIsEditing, editHook, reloadTableFunction }))}
    </div>
  )
}
```

`UserCardView` (Material UI icons `Edit`, `Delete`):

```jsx
const UserCardView = ({ item, setIsEditing, reloadTableFunction }) => (
  <div key={item.id} className="relative border p-4 m-1 rounded shadow hover:border-blue-500">
    <div className="relative flex justify-end h-4 w-full">
      <Button variant="primary" sx={{ minWidth: '10px' }} onClick={() => setIsEditing(true)}>
        <Edit className="h-4 w-2 text-blue-500" />
      </Button>
      <Button variant="primary" sx={{ minWidth: '10px' }} className="absolute w-2 right-0"
              onClick={() => sendDeleteRequest(item, reloadTableFunction)}>
        <Delete className="h-4 w-2 text-red-500" />
      </Button>
    </div>
    <h2 className="text-lg font-bold w-full">{item.firstName + " " + item.lastName}</h2>
    <p>Email: {item.email}</p>
  </div>
)
```

### Bước 2 — Handle event: form `UserCardEdit`

> **Quy tắc Hooks:** nếu dùng `useRef`, phải định nghĩa trong **UserCard** rồi truyền xuống UserCardEdit, vì **React Hooks không được gọi trong điều kiện hay vòng lặp** (UserCardEdit chỉ hiện khi `isEditing`).

Lời giải dùng `useState` cho `editedUser`. Bấm **Save** → form submit → `updateUser` của `editHook` chạy cùng event → lấy `editedUser` gửi tới endpoint **PUT**.

```jsx
const UserCardEdit = ({ setIsEditing, editHook, reloadTableFunction }) => {
  const { editedUser, changeUserData, updateUser } = editHook;
  return (
    <form className="space-y-3" onClick={(e) => updateUser(e, reloadTableFunction)}>
      <Input name="firstName" value={editedUser.firstName} onChange={changeUserData} placeholder="First Name" />
      <Input name="lastName"  value={editedUser.lastName}  onChange={changeUserData} placeholder="Last Name" />
      <Input name="email" type="email" value={editedUser.email} onChange={changeUserData} placeholder="Email" />
      <Input name="id" type="hidden" value={editedUser.id} className="dp-none" />
      <div className="flex justify-end space-x-2">
        <Button size="sm" variant="outline" onClick={() => setIsEditing(false)}><X /> Cancel</Button>
        <Button size="sm" type="submit" onClick={() => setIsEditing(false)}><Save /> Save</Button>
      </div>
    </form>
  )
}
```

### Bước 3 — Update local state: `useRefEditUser`

```js
const useRefEditUser = (uneditedUser) => {
  const [editedUser, setEditedUser] = useState(uneditedUser);

  const changeUserData = (e) => {
    const { name, value } = e.target;
    setEditedUser(prevUser => ({ ...prevUser, [name]: value }));
  };

  const updateUser = async (e, reloadUsersFunc) => {
    e.preventDefault();
    let response = await editUser(editedUser);
    if (response.status == 200) {
      reloadUsersFunc();
    }
    // handle error cases here
  }

  return { editedUser, setEditedUser, changeUserData, updateUser }
}
```

### Bước 4 — Update function: API `editUser`

```js
import sendHttpRequest from "../../../../../http_call/HttpRequest";
import CustomerUrlConfig from "../../../../../service_url/CustomerUrlConfig";

async function editUser(editedUser) {
  let response = await sendHttpRequest(
    CustomerUrlConfig.CUSTOMER_SERVICE_URL,
    "PUT",
    JSON.stringify(editedUser)
  )
  return response
}
export default editUser
```

### Bước 5 & 6 — Handle response + update UI

Nằm trong `updateUser` ở trên: status 200 → `reloadUsersFunc()` tải lại danh sách và re-render bảng.

---

## 3. Giải thích changeUserData

| Bước | Diễn giải |
|---|---|
| 1. Destructure `e.target` | `e.target` là `<Input>` gây ra sự kiện; lấy `name` (trường đang sửa: `firstName`, `lastName`, `email`) và `value` (giá trị vừa gõ) |
| 2. `setEditedUser(prev => …)` | Dùng **spread** `...prevUser` để **sao chép** state cũ (không sửa trực tiếp) |
| 3. `[name]: value` | **Computed property name**: đặt khóa động theo `name` → **một hàm xử lý mọi input** |

Khi người dùng gõ: `onChange` gọi `changeUserData` → lấy `name`, `value` → tạo object mới với trường đó đổi → cập nhật `editedUser` → form hiển thị giá trị mới.

```text
prevUser = { id: 1, firstName: "An", lastName: "Le", email: "a@x.com" }
gõ vào ô name="email" giá trị "b@x.com"
→ { ...prevUser, ["email"]: "b@x.com" } = { id: 1, firstName: "An", lastName: "Le", email: "b@x.com" }
```

---

## 4. Giải thích updateUser

| Phần | Ý nghĩa |
|---|---|
| `e.preventDefault()` | Chặn hành vi mặc định của form (**submit gây reload toàn trang**) |
| `await editUser(editedUser)` | Gọi bất đồng bộ; `await` **tạm dừng** `updateUser` tới khi có response |
| `if (response.status == 200)` | Thành công → `reloadUsersFunc()` fetch lại danh sách và re-render bảng |
| Error handling | Code mẫu **chưa** xử lý lỗi; nên thêm `else` hoặc `try/catch`: hiện thông báo, log, hoặc retry |

Mục đích chung: cập nhật dữ liệu ở backend rồi **kích hoạt refresh UI** — pattern phổ biến: tương tác người dùng → gửi server → cập nhật UI theo response.

---

## 5. Delete một Customer

| Bước | Nội dung |
|---|---|
| 1. **Identify the Delete Trigger** | Nút, menu item, context menu |
| 2. **Handle the Delete Event** | `onClick` handler; xác định card cần xóa bằng **ID duy nhất** |
| 3. **Send a Delete Request** | `fetch`/Axios gửi **DELETE** kèm ID. Thành công → cập nhật local state; lỗi → báo lỗi |
| 4. **Update the UI** | Bỏ card khỏi UI: **filter** mảng trong state, hoặc dùng thư viện như **React Query** |

| Key consideration | Ý nghĩa |
|---|---|
| **Error Handling** | Xử lý chắc chắn khi xóa thất bại |
| **User Experience** | Phản hồi trực quan: **confirmation dialog**, loading indicator |
| **Optimistic Updates** | Cập nhật UI **ngay** sau khi gửi request, nếu lỗi thì hoàn tác |
| **Security** | Endpoint phải được bảo vệ, chống xóa trái phép |
| **Testing** | Test kỹ chức năng xóa |

Code xóa trong demo (kiến thức giống phần Edit):

```js
// user_card/api/deleteUser.js
export default async function deleteUser(userId) {
  return await sendHttpRequest(`${CustomerUrlConfig.CUSTOMER_SERVICE_URL}/${userId}`, "DELETE")
}
// user_card/hook/deleteUser.js
export default async function sendDeleteRequest(user, reloadUsersFunc) {
  const response = await deleteUser(user.id);
  if (response.status === 200) reloadUsersFunc();
}
```

```mermaid
sequenceDiagram
    participant V as UserCardView
    participant H as sendDeleteRequest (hook)
    participant A as deleteUser (api)
    participant B as Backend
    V->>H: click 🗑️ (item, reloadTableFunction)
    H->>A: deleteUser(item.id)
    A->>B: DELETE /customers/{id}
    B-->>A: 200
    A-->>H: {status: 200}
    H->>V: reloadTableFunction() → bảng tải lại
```

Lab ghi: tự làm trước; hết tuần 3 vẫn chưa ra thì liên hệ giảng viên.

---

## 6. Lỗi và điểm cần cải thiện trong code mẫu

| Vấn đề | Vì sao | Sửa |
|---|---|---|
| `<form onClick={...updateUser}>` | Click **bất kỳ đâu** trong form (kể cả vào ô input, nút Cancel) sẽ gọi `updateUser` | Dùng `onSubmit` |
| Nút Save có `onClick={() => setIsEditing(false)}` | Đóng chế độ sửa **trước** khi biết request thành công | Chỉ tắt `isEditing` khi status 200 |
| `useRefEditUser(item)` khởi tạo state từ props | Nếu `item` đổi sau reload, `editedUser` vẫn giữ giá trị cũ | Reset state khi mở edit (`setEditedUser(item)`) hoặc `key` theo id |
| Không xử lý lỗi | Request fail → im lặng | `try/catch`, hiện thông báo |
| Gọi `UserCardView({...})` như hàm | Chạy được nhưng không phải cách render component chuẩn | `<UserCardView ... />` |
| Xóa không hỏi lại | Dễ xóa nhầm | Confirm dialog (giống `ActionButton` có confirm trong lab headless) |

---

## 🔗 Liên kết kiến thức
- Cấu trúc thư mục chứa code này → [[w3/05-demo-code-walkthrough|Demo code]] · [[w3/04-frontend-architecture-styles|Frontend Architecture Styles]]
- Nút có confirm + chặn double click (headless) → [[w3/06-interactive-c4-labs#2.3 Một nút, hai module|ActionButton]]
- React hooks cơ bản → [[w1/06-react-learning/00-index|W1 – React learning]]
