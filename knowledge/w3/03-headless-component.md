---
tags: [frontend, react, headless-component, custom-hook, w3]
aliases: [Headless Component, Headless UI, Renderless Component]
---
# 🧠 Headless Component — a pattern for composing React UIs

> [!abstract] TL;DR
> **Headless Component** = component (thường là **custom hook**) **chỉ lo logic + state**, **không quy định UI**. Nó là "bộ não", còn "ngoại hình" (JSX + CSS) để người dùng tự làm. Một hook `useDropdown` → nhiều giao diện dropdown khác nhau. Bài viết dựng một **dropdown list** từ đơn giản → keyboard navigation → hook → test → context API → UI mới → fetch dữ liệu từ xa (`useService`).

**Điều hướng:** [[w3/00-index|🏠 W3 Index]] · ← Prev [[w3/02-modularizing-react-applications|Modularizing React]] · Next → [[w3/04-frontend-architecture-styles|Frontend Architecture Styles]]

**Nguồn:** `Preclass/03-Headless Component_ a pattern for composing React UIs.pdf` (= bản trong `Inclass/`) — Juntao Qiu, martinfowler.com, 07/11/2023.

## 📑 Mục lục

| # | Phần | Nội dung chính |
|---|---|---|
| 1 | [[#1. Vì sao cần Headless Component?]] | 5 yêu cầu làm dropdown phình to |
| 2 | [[#2. Định nghĩa]] | Brain vs looks |
| 3 | [[#3. Hành trình xây Dropdown]] | 6 bước, code trước/sau |
| 4 | [[#4. Testing Headless Component]] | renderHook, fake component |
| 5 | [[#5. Hai cách cài đặt: Hook vs Context API]] | So sánh |
| 6 | [[#6. Remote data — useService]] | loading / error / data |
| 7 | [[#7. Ưu, nhược điểm]] | Bảng |
| 8 | [[#8. Liên hệ pattern GUI gốc]] | MVVM, Presentation Model, unidirectional flow |
| 9 | [[#9. Thư viện trong cộng đồng]] | React ARIA, Headless UI, React Table, Downshift |

---

## 1. Vì sao cần Headless Component?

Một dropdown ban đầu chỉ có trạng thái **mở/đóng** và giao diện. Khi app lớn lên, yêu cầu tăng dần:

| Yêu cầu | Phải làm thêm | Hậu quả nếu nhét chung vào component |
|---|---|---|
| **Accessibility** | Quản lý focus, thuộc tính `aria-*`, đúng ngữ nghĩa cho screen reader | Code JSX dày đặc logic |
| **Keyboard navigation** | Mũi tên để duyệt, Enter chọn, Escape đóng → event listener + state | `switch` dài trong component |
| **Async data** | Option lấy từ API → state loading / error / empty | Thêm 3 state + `useEffect` |
| **UI variations & theming** | Mỗi nơi một style/theme | **Bùng nổ props** cấu hình |
| **Extending features** | Multi-select, filter, tích hợp form | Component đã phức tạp càng khó thêm |

→ Trộn **state + logic + UI** làm component khó bảo trì, khó tái dùng, sửa chỗ này vỡ chỗ kia.

---

## 2. Định nghĩa

> *"A Headless Component is a design pattern in React where a component — normally implemented as React hooks — is responsible solely for logic and state management without prescribing any specific UI. It provides the "brains" of the operation but leaves the "looks" to the developer implementing it."*

```mermaid
flowchart LR
    subgraph V["JSX views (looks)"]
        V1["Dropdown kiểu mặc định"]
        V2["DropdownTailwind<br/>button + avatar"]
        V3["SimpleDropdown<br/>dùng để test"]
    end
    H["🧠 Headless Component<br/>useDropdown<br/>isOpen, selectedIndex,<br/>handleKeyDown, aria"]
    M[("Data model / API<br/>(khi cần)")]
    V1 --> H
    V2 --> H
    V3 --> H
    H --> M
    style H fill:#1F618D,stroke:#154360,color:#ffffff
    style V fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
```

Hình dung: headless component là **lớp mỏng** — một phía nối với **JSX view**, phía kia nối **data model** khi cần. Headless dropdown lo: open/close, chọn item, keyboard navigation… và **đưa state + hàm** cho component con tự quyết định hình thức.

---

## 3. Hành trình xây Dropdown

```mermaid
flowchart LR
    A["① Dropdown cơ bản<br/>isOpen, selectedItem"] --> B["② Tách Trigger<br/>+ DropdownMenu"] --> C["③ Keyboard navigation<br/>handleKeyDown, selectedIndex"] --> D["④ Extract hook<br/>useDropdown = headless"] --> E["⑤ UI mới<br/>DropdownTailwind"] --> F["⑥ Remote data<br/>useService"]
    style D fill:#1F618D,stroke:#154360,color:#ffffff
```

### ① Dropdown cơ bản

Cần một **trigger** để click và state ẩn/hiện panel.

```tsx
interface Item { icon: string; text: string; description: string; }
type DropdownProps = { items: Item[] };

const Dropdown = ({ items }: DropdownProps) => {
  const [isOpen, setIsOpen] = useState(false);
  const [selectedItem, setSelectedItem] = useState<Item | null>(null);
  return (
    <div className="dropdown">
      <div className="trigger" tabIndex={0} onClick={() => setIsOpen(!isOpen)}>
        <span className="selection">{selectedItem ? selectedItem.text : "Select an item..."}</span>
      </div>
      {isOpen && (
        <div className="dropdown-menu">
          {items.map((item, index) => (
            <div key={index} onClick={() => setSelectedItem(item)} className="item-container">
              <img src={item.icon} alt={item.text} />
              <div className="details"><div>{item.text}</div><small>{item.description}</small></div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};
```

### ② Tách `Trigger` và `DropdownMenu`

*Bước này **không** thuộc Headless pattern*, nhưng chia nhỏ UI phức tạp luôn có giá trị. Hai component **state-agnostic**, chỉ phản ứng theo props.

```tsx
const Trigger = ({ label, onClick }: { label: string; onClick: () => void }) => (
  <div className="trigger" tabIndex={0} onClick={onClick}>
    <span className="selection">{label}</span>
  </div>
);

const DropdownMenu = ({ items, onItemClick }: { items: Item[]; onItemClick: (item: Item) => void }) => (
  <div className="dropdown-menu">
    {items.map((item, index) => (
      <div key={index} onClick={() => onItemClick(item)} className="item-container">…</div>
    ))}
  </div>
);

const Dropdown = ({ items }: DropdownProps) => {
  const [isOpen, setIsOpen] = useState(false);
  const [selectedItem, setSelectedItem] = useState<Item | null>(null);
  return (
    <div className="dropdown">
      <Trigger label={selectedItem ? selectedItem.text : "Select an item..."}
               onClick={() => setIsOpen(!isOpen)} />
      {isOpen && <DropdownMenu items={items} onItemClick={setSelectedItem} />}
    </div>
  );
};
```

### ③ Keyboard navigation

Gắn `handleKeyDown` vào `onKeyDown`: **Enter/Space** → toggle; **ArrowDown/ArrowUp** → duyệt item, **quay vòng** về đầu/cuối. `DropdownMenu` nhận thêm `selectedIndex` để tô sáng và gắn `aria-selected`, `role="listbox"`.

```tsx
const Dropdown = ({ items }: DropdownProps) => {
  // ... previous state variables ...
  const [selectedIndex, setSelectedIndex] = useState<number>(-1);
  const handleKeyDown = (e: React.KeyboardEvent) => {
    switch (e.key) { /* Enter, Space, ArrowDown, ArrowUp ... */ }
  };
  return <div className="dropdown" onKeyDown={handleKeyDown}>{/* ... */}</div>;
};
```

❌ Vấn đề: `Dropdown` giờ **vướng cả state management lẫn rendering** — một `switch` dài + `selectedItem`, `selectedIndex`, `setSelectedItem`…

### ④ Extract hook `useDropdown` — chính là Headless Component

```tsx
const useDropdown = (items: Item[]) => {
  // ... state variables: isOpen, selectedItem, selectedIndex ...
  const getAriaAttributes = () => ({        // helper trả aria attribute cho UI
    role: "combobox",
    "aria-expanded": isOpen,
    "aria-activedescendant": selectedItem ? selectedItem.text : undefined,
  });
  const handleKeyDown = (e: React.KeyboardEvent) => { /* switch statement */ };
  const toggleDropdown = () => setIsOpen((isOpen) => !isOpen);
  return { isOpen, toggleDropdown, handleKeyDown, selectedItem, setSelectedItem, selectedIndex };
};

const Dropdown = ({ items }: DropdownProps) => {
  const { isOpen, selectedItem, selectedIndex, toggleDropdown, handleKeyDown, setSelectedItem }
    = useDropdown(items);
  return (
    <div className="dropdown" onKeyDown={handleKeyDown}>
      <Trigger onClick={toggleDropdown} label={selectedItem ? selectedItem.text : "Select an item..."} />
      {isOpen && <DropdownMenu items={items} onItemClick={setSelectedItem} selectedIndex={selectedIndex} />}
    </div>
  );
};
```

"Logic" ở đây = **chức năng cốt lõi của một select**: open/close, item được chọn, item được highlight, phản ứng với phím (ArrowDown…). Component giữ nguyên hành vi mà **không bị trói vào hình thức** → vì vậy gọi là **"Headless"**.

```mermaid
stateDiagram-v2
    [*] --> Closed
    Closed --> Open : click trigger / Enter / Space
    Open --> Open : ArrowUp / ArrowDown đổi selectedIndex (quay vòng)
    Open --> Closed : Enter chọn item
    Open --> Closed : toggle lại
```

### ⑤ UI mới — `DropdownTailwind`

Thiết kế mới: **button** làm trigger, mỗi item có **avatar**, style bằng **Tailwind CSS** (utility-first). Logic **không phải viết lại**:

```tsx
const DropdownTailwind = ({ items }: DropdownProps) => {
  const { isOpen, selectedItem, selectedIndex, toggleDropdown, handleKeyDown, setSelectedItem }
    = useDropdown<Item>(items);
  return (
    <div className="relative" onClick={toggleDropdown} onKeyDown={handleKeyDown}>
      <button className="btn p-2 border ..." tabIndex={0}>
        {selectedItem ? selectedItem.text : "Select an item..."}
      </button>
      {isOpen && (
        <ul className="dropdown-menu ..." role="listbox">
          {items.map((item, index) => <li key={index} role="option">{/* ... */}</li>)}
        </ul>
      )}
    </div>
  );
};
```

Trong **React DevTools**, phần hooks liệt kê toàn bộ state → mọi dropdown, dù ngoài khác nhau, **chung một hành vi bên trong** = `useDropdown`.

### ⑥ Remote data → xem [[#6. Remote data — useService]]

---

## 4. Testing Headless Component

Logic tập trung một chỗ, được tái dùng nhiều nơi → **phải đáng tin** → test kỹ. Có 2 kiểu:

| Kiểu test | Cách làm | Ví dụ |
|---|---|---|
| **Unit test hook** | `renderHook` gọi hàm public, quan sát state đổi | `toggleDropdown` ↔ `isOpen` |
| **Integration test với fake component** | Viết `SimpleDropdown` chỉ để test, dùng `render` + `userEvent` | Click trigger, gõ `{arrowdown}{enter}` |

```tsx
const items = [{ text: "Apple" }, { text: "Orange" }, { text: "Banana" }];

it("should handle dropdown open/close state", () => {
  const { result } = renderHook(() => useDropdown(items));
  expect(result.current.isOpen).toBe(false);
  act(() => { result.current.toggleDropdown(); });
  expect(result.current.isOpen).toBe(true);
  act(() => { result.current.toggleDropdown(); });
  expect(result.current.isOpen).toBe(false);
});
```

Keyboard navigation khó test hơn vì **không có giao diện** → tạo **fake component** `SimpleDropdown`. Nó vừa để test vừa là **hướng dẫn sử dụng** hook:

```tsx
const SimpleDropdown = () => {
  const { isOpen, toggleDropdown, selectedIndex, selectedItem,
          updateSelectedItem, getAriaAttributes, dropdownRef } = useDropdown(items);
  return (
    <div tabIndex={0} ref={dropdownRef} {...getAriaAttributes()}>
      <button onClick={toggleDropdown}>Select</button>
      <p data-testid="selected-item">{selectedItem?.text}</p>
      {isOpen && (
        <ul role="listbox">
          {items.map((item, index) => (
            <li key={index} role="option" aria-selected={index === selectedIndex}
                onClick={() => updateSelectedItem(item)}>{item.text}</li>
          ))}
        </ul>
      )}
    </div>
  );
};

it("trigger to toggle", async () => {
  render(<SimpleDropdown />);
  const trigger = screen.getByRole("button");
  await userEvent.click(trigger);
  const list = screen.getByRole("listbox");
  expect(list).toBeInTheDocument();
  await userEvent.click(trigger);
  expect(list).not.toBeInTheDocument();
});

it("select item using keyboard navigation", async () => {
  render(<SimpleDropdown />);
  await userEvent.click(screen.getByRole("button"));
  const dropdown = screen.getByRole("combobox");
  dropdown.focus();
  await userEvent.type(dropdown, "{arrowdown}");
  await userEvent.type(dropdown, "{enter}");
  await expect(screen.getByTestId("selected-item")).toHaveTextContent(items[0].text);
});
```

---

## 5. Hai cách cài đặt: Hook vs Context API

Trước khi có hooks, người ta làm headless bằng **render props** hoặc **Higher-Order Components (HOC)**. Nay HOC ít phổ biến, còn **declarative API dùng React Context** vẫn được ưa chuộng.

**Cách dùng (declarative):**

```tsx
import { HeadlessDropdown as Dropdown } from "./HeadlessDropdown";

const HeadlessDropdownUsage = ({ items }: { items: Item[] }) => (
  <Dropdown items={items}>
    <Dropdown.Trigger as={Trigger}>Select an option</Dropdown.Trigger>
    <Dropdown.List as={CustomList}>
      {items.map((item, index) => (
        <Dropdown.Option index={index} key={index} item={item} as={CustomListItem} />
      ))}
    </Dropdown.List>
  </Dropdown>
);

const CustomTrigger = ({ onClick, ...props }) => <button className="trigger" onClick={onClick} {...props} />;
const CustomList = ({ ...props }) => <div {...props} className="dropdown-menu" />;
const CustomListItem = ({ ...props }) => <div {...props} className="item-container" />;
```

`Dropdown.Trigger`, `Dropdown.List`, `Dropdown.Option` mặc định render **`button`, `ul`, `li` không style**; prop **`as`** cho phép thay bằng component riêng.

**Cài đặt:** context ở gốc giữ toàn bộ state (lấy từ `useDropdown`), con đọc context:

```tsx
type DropdownContextType<T> = {
  isOpen: boolean; toggleDropdown: () => void;
  selectedIndex: number; selectedItem: T | null;
  updateSelectedItem: (item: T) => void;
  getAriaAttributes: () => any; dropdownRef: RefObject<HTMLElement>;
};
function createDropdownContext<T>() { return createContext<DropdownContextType<T> | null>(null); }
const DropdownContext = createDropdownContext();

export const useDropdownContext = () => {
  const context = useContext(DropdownContext);
  if (!context) throw new Error("Components must be used within a <Dropdown/>");
  return context;
};

const HeadlessDropdown = <T extends { text: string }>({ children, items }:
  { children: React.ReactNode; items: T[] }) => {
  const { /* all states and setters */ } = useDropdown(items);
  return (
    <DropdownContext.Provider value={{ isOpen, toggleDropdown, selectedIndex, selectedItem, updateSelectedItem }}>
      <div ref={dropdownRef as RefObject<HTMLDivElement>} {...getAriaAttributes()}>{children}</div>
    </DropdownContext.Provider>
  );
};

HeadlessDropdown.Trigger = function Trigger({ as: Component = "button", ...props }) {
  const { toggleDropdown } = useDropdownContext();
  return <Component tabIndex={0} onClick={toggleDropdown} {...props} />;
};
HeadlessDropdown.List = function List({ as: Component = "ul", ...props }) {
  const { isOpen } = useDropdownContext();
  return isOpen ? <Component {...props} role="listbox" tabIndex={0} /> : null;
};
HeadlessDropdown.Option = function Option({ as: Component = "li", index, item, ...props }) {
  const { updateSelectedItem, selectedIndex } = useDropdownContext();
  return (
    <Component role="option" aria-selected={index === selectedIndex} key={index}
               onClick={() => updateSelectedItem(item)} {...props}>{item.text}</Component>
  );
};
```

| Tiêu chí | Custom hook | Context API (declarative) |
|---|---|---|
| Cách dùng | Gọi `useDropdown()`, tự viết toàn bộ JSX | Ghép `<Dropdown.Trigger>`, `<Dropdown.List>`… như HTML |
| Đụng tới DOM | **Không** (cầu nối duy nhất là `ref`) | Có — các sub-component render phần tử |
| Mặc định | Không có UI mặc định | **Có UI mặc định** (`button/ul/li`) nếu không tùy biến |
| Tùy biến | Tự do 100% | Qua prop `as` |
| Ràng buộc | — | Con phải nằm trong `<Dropdown/>` (nếu không → throw Error) |
| Tác giả thích | ✅ Hook | |

---

## 6. Remote data — useService

Lấy dữ liệu từ xa cần thêm **3 state: `loading`, `error`, `data`**.

**Cách thường gặp** — viết `useEffect` ngay trong component:

```tsx
const [loading, setLoading] = useState<boolean>(false);
const [data, setData] = useState<Item[] | null>(null);
const [error, setError] = useState<Error | undefined>(undefined);
useEffect(() => {
  const fetchData = async () => {
    setLoading(true);
    try {
      const response = await fetch("/api/users");
      if (!response.ok) {
        const error = await response.json();
        throw new Error(`Error: ${error.error || response.status}`);
      }
      setData(await response.json());
    } catch (e) { setError(e as Error); }
    finally { setLoading(false); }
  };
  fetchData();
}, []);
```

**Refactor** theo tinh thần headless: tách hàm fetch, rồi tạo **hook generic nhận một hàm fetch**:

```tsx
const fetchUsers = async () => {
  const response = await fetch("/api/users");
  if (!response.ok) throw new Error("Something went wrong");
  return await response.json();
};

const useService = <T,>(fetch: () => Promise<T>) => {
  const [loading, setLoading] = useState<boolean>(false);
  const [data, setData] = useState<T | null>(null);
  const [error, setError] = useState<Error | undefined>(undefined);
  useEffect(() => {
    const fetchData = async () => {
      setLoading(true);
      try { setData(await fetch()); }
      catch (e) { setError(e as Error); }
      finally { setLoading(false); }
    };
    fetchData();
  }, [fetch]);
  return { loading, error, data };
};

// tái dùng cho mọi loại tài nguyên
const { loading, error, data } = useService(fetchProducts);
const { loading, error, data } = useService(fetchTickets);
```

**Dropdown cuối cùng** — vẫn đơn giản nhờ 2 hook:

```tsx
const Dropdown = () => {
  const { data, loading, error } = useService(fetchUsers);
  const { toggleDropdown, dropdownRef, isOpen, selectedItem, selectedIndex,
          updateSelectedItem, getAriaAttributes } = useDropdown<Item>(data || []);
  const renderContent = () => {
    if (loading) return <Loading />;
    if (error) return <Error />;
    if (data) return <DropdownMenu items={data} updateSelectedItem={updateSelectedItem} selectedIndex={selectedIndex} />;
    return null;
  };
  return (
    <div className="dropdown" ref={dropdownRef as RefObject<HTMLDivElement>} {...getAriaAttributes()}>
      <Trigger onClick={toggleDropdown} text={selectedItem ? selectedItem.text : "Select an item..."} />
      {isOpen && renderContent()}
    </div>
  );
};
```

```mermaid
flowchart LR
    F1["fetchUsers"] --> S["useService<br/>loading / error / data"]
    F2["fetchProducts"] -.-> S
    S --> D["useDropdown<br/>(headless)"]
    S --> R["renderContent<br/>Loading / Error / DropdownMenu"]
    D --> R
    R --> U1["UserDropdown<br/>JSX mặc định"]
    R --> U2["ProductDropdown<br/>Tailwind, API khác"]
    style S fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
    style D fill:#1F618D,stroke:#154360,color:#ffffff
```

**Loose coupling:** với `Loading` và `Error` dùng chung, dễ dàng tạo `UserDropdown` (JSX mặc định) hay `ProductDropdown` (Tailwind, endpoint khác) chỉ bằng cách **thay mảnh ghép**.

---

## 7. Ưu, nhược điểm

Bản chất rút gọn: *"a function or object that encapsulates logic, but doesn't render anything itself"*.

```tsx
function useDropdownLogic() { /* ... all the dropdown logic */ return { /* exposed logic */ }; }
function MyDropdown() {
  const dropdownLogic = useDropdownLogic();
  return ( /* render the UI using the logic from dropdownLogic */ );
}
```

| ✅ Benefits | ❌ Challenges |
|---|---|
| **Reusability** — logic dùng chung nhiều component, theo **DRY** | **Learning curve** ban đầu, có thể chậm phát triển lúc đầu |
| **Separation of concerns** — tách rõ logic và rendering | Áp dụng không khéo → **thêm một tầng indirection**, khó đọc hơn |
| **Flexibility** — cùng logic, nhiều UI; hợp khi yêu cầu thiết kế khác nhau hoặc nhiều framework | |

Ở framework khác: **Vue** gọi là **renderless component**; Angular tác giả không chắc.

---

## 8. Liên hệ pattern GUI gốc

Headless Component **không phát minh lại** gì cả — nó tương tự **View-Model (MVVM)**, **Presentation Model**, MVC/MVP.

> *"Presentation Model abstracts the state and behavior of the view into a model class within the presentation layer. This model coordinates with the domain layer and provides an interface to the view, minimizing decision-making in the view..."* — Martin Fowler

| Lý do cũ để tách UI/logic (thời desktop) | Còn đúng với React? |
|---|---|
| **Khó test** UI trên CI/CD headless → tách tối đa ra code không UI | **Ít còn đúng**: có **jsdom** test DOM trong bộ nhớ, **Cypress** chạy headless Chrome. |
| **Đồng bộ dữ liệu**: một model nhiều presentation (bảng, line chart, heatmap) → cần Presenter/Presentation Model + **tự đăng ký event listener** để refresh | **Không cần nữa**: React dùng **unidirectional data flow** — coi mỗi thay đổi là instance mới và re-render (bỏ qua chi tiết virtual DOM / reconciliation). |
| **Phân rõ trách nhiệm**, thay view này bằng view khác | ✅ **Vẫn quan trọng** — đây là lý do chính dùng Headless Component. |

→ Headless Component là **cách hiện thực** nguyên tắc cũ trong **kiến trúc UI dựa trên component**.

---

## 9. Thư viện trong cộng đồng

| Thư viện | Cung cấp |
|---|---|
| **React ARIA** (Adobe) | Hook cho accessibility: keyboard, focus management, ARIA annotation |
| **Headless UI** | Component **không style, fully accessible**, tích hợp đẹp với Tailwind CSS |
| **React Table** | Headless utility dựng table/datagrid; UI do bạn quyết định |
| **Downshift** | Dropdown, combobox… accessible và tùy biến; lo logic, bạn lo render |
| **React UseGesture** | (được nhắc trong Summary) |

Lời khuyên: ví dụ trong bài để **học**; dự án thật nên dùng các thư viện production-ready này.

---

## 🔗 Liên kết kiến thức
- Bước tách View / Non-view → [[w3/02-modularizing-react-applications|Modularizing React]]
- Headless UI trong kiến trúc thư mục React của môn + sơ đồ C4 → [[w3/04-frontend-architecture-styles|Frontend Architecture Styles]] · ví dụ code GridTable, Carousel → [[w3/05-demo-code-walkthrough|Demo code]]
- Design patterns liên quan:
  - [[w5/02-structural-patterns/02-bridge|Bridge]] — tách *abstraction* (logic) khỏi *implementation* (nhiều UI)
  - [[w5/03-behavioral-patterns/09-template-method|Template Method]] — headless table là "khuôn", UI card là phần điền vào
  - [[w5/03-behavioral-patterns/07-state|State]] · [[w5/03-behavioral-patterns/03-iterator|Iterator]] · [[w5/03-behavioral-patterns/06-observer|Observer]]
