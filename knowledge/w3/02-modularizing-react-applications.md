---
tags: [frontend, react, layered-architecture, refactoring, w3]
aliases: [Modularizing React Applications, Layered React, Frontend Layered Architecture]
---
# ⚛️ Modularizing React Applications with Established UI Patterns

> [!abstract] TL;DR
> React chỉ là **thư viện View**, không phải framework cho cả app. Đừng nhồi network + state + business logic vào component. Hãy **tách View khỏi Non-view**, rồi tách tiếp Non-view theo trách nhiệm: **View (component) → State (custom hook) → Domain (class, Strategy) → Network (gateway / Anti-Corruption Layer)**. Bài viết minh họa bằng tính năng **Payment** qua 9 bước refactor.

**Điều hướng:** [[w3/00-index|🏠 W3 Index]] · ← Prev [[w3/01-architectural-styles/01-overview|Architectural Styles]] · Next → [[w3/03-headless-component|Headless Component]]

**Nguồn:** `Preclass/02-Modularizing React Applications with Established UI Patterns.pdf` — Juntao Qiu, martinfowler.com, 16/02/2023.

## 📑 Mục lục

| # | Phần | Nội dung chính |
|---|---|---|
| 1 | [[#1. Thông điệp chính]] | React là thư viện View; vì sao không nhồi mọi thứ vào component |
| 2 | [[#2. Năm giai đoạn tiến hóa của một ứng dụng React]] | Single → Multiple → Hooks → Business models → Layered |
| 3 | [[#3. Case study Payment — 9 bước refactor]] | Code trước/sau từng bước |
| 4 | [[#4. Kiến trúc cuối cùng]] | Sơ đồ 4 tầng + cấu trúc thư mục |
| 5 | [[#5. Năm lợi ích của layering]] | Bảng lợi ích (hay hỏi thi) |
| 6 | [[#6. Thuật ngữ cần nhớ]] | Logic leak, shotgun surgery, ACL, gateway… |

---

## 1. Thông điệp chính

| Ý | Bài viết nói | Giải thích |
|---|---|---|
| Không có "React application" | Chỉ có *frontend app viết bằng JS/TS mà tình cờ dùng React làm view* — giống không ai gọi Java EE app là "JSP application". | React chỉ là **tầng View**; phần còn lại của app vẫn là phần mềm bình thường. |
| React là *humble library* | *"A JavaScript library for building user interfaces"* — chỉ lo UI, cho bạn tự do tổ chức phần còn lại. | Vì React không ép cấu trúc nên dev hay nhét fetch, map dữ liệu vào `useEffect` ngay trên phần render. |
| "Mặt tối" của UI | UI là *pure function map data → DOM* nghe đẹp, nhưng khi thêm **network request, navigation, global/local state** thì component hết "pure". | Side effect làm component phức tạp. |
| Ngoài UI còn nhiều thứ | Router, local storage, cache nhiều tầng, network, tích hợp bên thứ 3, 3rd-party login, security, logging, performance tuning… | Không thể nhồi tất cả vào component/hook. |
| Trộn khái niệm gây rối | Đọc code phải "reset logic flow" liên tục: đoạn gọi API, đoạn trim chuỗi, đoạn navigate… | **Tải nhận thức** cao → khó sửa, dễ bug. |
| Dùng lại pattern cũ | Martin Fowler: **view–model–data layering** cho phép nghĩ về 3 chủ đề **độc lập**. | Pattern GUI desktop (MVC, Presentation Model) vẫn đúng cho frontend. |

**Nguyên tắc vàng:** *"Separate view from non-view logic, split the non-view logic further by their responsibilities and place them in the right places."*

Ví dụ code "xấu" mở đầu bài — fetch + map dữ liệu ngay trong component:

```js
useEffect(() => {
  fetch("https://address.service/api")
    .then((res) => res.json())
    .then((data) => {
      const addresses = data.map((item) => ({
        street: item.streetName,
        address: item.streetAddress,
        postcode: item.postCode,
      }));
      setAddresses(addresses);
    });
}, []);
// the actual rendering...
```

---

## 2. Năm giai đoạn tiến hóa của một ứng dụng React

```mermaid
flowchart TB
    S1["① Single Component Application<br/>1 component làm tất cả"]
    S2["② Multiple Component Application<br/>chia component theo cấu trúc HTML"]
    S3["③ State management with hooks<br/>custom hook giữ state + side effect"]
    S4["④ Business models emerged<br/>domain object: map dữ liệu, null check, đa hình"]
    S5["⑤ Layered frontend application<br/>Presentation – Domain – Data"]
    S1 -- "đọc mãi không hiểu" --> S2
    S2 -- "network, convert data, quá nhiều state" --> S3
    S3 -- "hook chứa cả tính toán thuần" --> S4
    S4 -- "object không quan tâm UI hay nguồn dữ liệu" --> S5
    style S1 fill:#fdedec,stroke:#c0392b,color:#1a1a1a
    style S5 fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
```

| Giai đoạn | Dấu hiệu | Vấn đề dẫn tới bước sau |
|---|---|---|
| ① **Single Component** | Code giống HTML, vài biến state, fetch trong `useEffect`. Hợp Todo app / form đơn. | 1 component quá dài: logic lặp danh sách, cấu hình component bên thứ 3… đọc rất tốn thời gian. |
| ② **Multiple Component** | Tách component phản ánh cấu trúc HTML kết quả. | Trong component vẫn có gửi request, đổi dạng dữ liệu, gom dữ liệu gửi server — **không phải UI**; quá nhiều internal state. |
| ③ **State management with hooks** | Custom hook giữ state và logic khi state thay đổi; component thành **presentational**. | Trong hook có những đoạn **tính toán thuần** không liên quan state. |
| ④ **Business models emerged** | Tách **domain object** độc lập UI: map dữ liệu, check null, fallback; dần cần **kế thừa / đa hình** + design pattern. | Có nhiều object không thuộc UI, cũng không quan tâm dữ liệu đến từ remote, local storage hay cache. |
| ⑤ **Layered frontend** | Tách thành các tầng theo **Presentation Domain Data Layering**. | — (đích đến) |

---

## 3. Case study Payment — 9 bước refactor

**Bối cảnh:** app đặt món online. Khách chọn món rồi chọn **phương thức thanh toán**. Danh sách phương thức **do server cấu hình** (khách mỗi nước thấy khác, VD Apple Pay chỉ phổ biến ở vài nước) → radio button **data-driven**. Ngoại lệ: server **không trả gì** → không hiện gì, mặc định coi là **"pay in cash"**.

```mermaid
flowchart LR
    B0["0. Code ban đầu<br/>1 component làm hết"] --> B1["1. Extract hook<br/>usePaymentMethods"] --> B2["2. Extract component<br/>PaymentMethods"] --> B3["3. Domain class<br/>PaymentMethod"]
    B3 --> B4["4. Yêu cầu mới:<br/>donate"] --> B5["5. Extract hook<br/>useRoundUp + DonationCheckbox"] --> B6["6. Yêu cầu: JP, DK<br/>→ shotgun surgery"] --> B7["7. Strategy<br/>PaymentStrategy / CountryPayment"] --> B8["8. Extract network client<br/>fetchPaymentMethods = ACL"]
    style B0 fill:#fdedec,stroke:#c0392b,color:#1a1a1a
    style B6 fill:#fdedec,stroke:#c0392b,color:#1a1a1a
    style B8 fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
```

### 3.0 Code ban đầu — "busy component"

```tsx
export const Payment = ({ amount }: { amount: number }) => {
  const [paymentMethods, setPaymentMethods] = useState<LocalPaymentMethod[]>([]);

  useEffect(() => {
    const fetchPaymentMethods = async () => {
      const url = "https://online-ordering.com/api/payment-methods";
      const response = await fetch(url);                       // ① network
      const methods: RemotePaymentMethod[] = await response.json();
      if (methods.length > 0) {
        const extended: LocalPaymentMethod[] = methods.map((method) => ({
          provider: method.name,                               // ② map dữ liệu
          label: `Pay with ${method.name}`,
        }));
        extended.push({ provider: "cash", label: "Pay in cash" });
        setPaymentMethods(extended);
      } else {
        setPaymentMethods([]);
      }
    };
    fetchPaymentMethods();
  }, []);

  return (
    <div>
      <h3>Payment</h3>
      <div>
        {paymentMethods.map((method) => (                       // ③ render từng option
          <label key={method.provider}>
            <input type="radio" name="payment" value={method.provider}
                   defaultChecked={method.provider === "cash"} />
            <span>{method.label}</span>
          </label>
        ))}
      </div>
      <button>${amount}</button>                                 {/* ④ render chính */}
    </div>
  );
};
```

**Vấn đề:** muốn sửa gì cũng phải hiểu **4 việc cùng lúc**: khởi tạo network request, map dữ liệu remote → local, render từng phương thức, render Payment. Phải **chuyển ngữ cảnh trong đầu** liên tục.

**Lý do tách view/non-view:** *views thay đổi thường xuyên hơn non-view logic*, và chúng thuộc hai khía cạnh khác nhau → tách ra thì mỗi module tự chứa, dễ quản lý.

### 3.1 Bước 1 — Tách view/non-view: custom hook `usePaymentMethods`

Dùng refactoring **Extract Function** tạo hook (tiền tố `use` = quy ước React cho hook có state):

```tsx
const usePaymentMethods = () => {
  const [paymentMethods, setPaymentMethods] = useState<LocalPaymentMethod[]>([]);
  useEffect(() => { /* fetch + map như trên */ }, []);
  return { paymentMethods };
};

export const Payment = ({ amount }: { amount: number }) => {
  const { paymentMethods } = usePaymentMethods();
  return ( /* chỉ còn JSX */ );
};
```

### 3.2 Bước 2 — Tách view: sub-component `PaymentMethods`

Khối lặp `paymentMethods.map(...)` là một **khái niệm bị thiếu** → đáng có component riêng. *Mỗi component chỉ nên tập trung một việc*; component càng nhỏ và **pure** (cùng input → cùng output) càng dễ test, hiểu và tái dùng.

```tsx
const PaymentMethods = ({ paymentMethods }: { paymentMethods: LocalPaymentMethod[] }) => (
  <>
    {paymentMethods.map((method) => (
      <label key={method.provider}>
        <input type="radio" name="payment" value={method.provider}
               defaultChecked={method.provider === "cash"} />
        <span>{method.label}</span>
      </label>
    ))}
  </>
);

export const Payment = ({ amount }: { amount: number }) => {
  const { paymentMethods } = usePaymentMethods();
  return (
    <div>
      <h3>Payment</h3>
      <PaymentMethods paymentMethods={paymentMethods} />
      <button>${amount}</button>
    </div>
  );
};
```

`PaymentMethods` là **pure component không state** — *"basically a string formatting function"*.

### 3.3 Bước 3 — Data modelling: class `PaymentMethod`

Hai chỗ **logic leak** còn sót:
- `method.provider === "cash"` nằm trong view → các phép kiểm tra trong view sẽ **rải rác** khắp nơi.
- Hàm ẩn danh trong `methods.map` **âm thầm** chuyển đổi dữ liệu.

Gom dữ liệu + hành vi vào một **domain object**:

```ts
class PaymentMethod {
  private remotePaymentMethod: RemotePaymentMethod;
  constructor(remotePaymentMethod: RemotePaymentMethod) {
    this.remotePaymentMethod = remotePaymentMethod;
  }
  get provider() { return this.remotePaymentMethod.name; }
  get label() {
    if (this.provider === "cash") return `Pay in ${this.provider}`;
    return `Pay with ${this.provider}`;
  }
  get isDefaultMethod() { return this.provider === "cash"; }
}

const payInCash = new PaymentMethod({ name: "cash" });

const convertPaymentMethods = (methods: RemotePaymentMethod[]) => {
  if (methods.length === 0) return [];
  const extended: PaymentMethod[] = methods.map((m) => new PaymentMethod(m));
  extended.push(payInCash);
  return extended;
};

// View chỉ gọi getter
export const PaymentMethods = ({ options }: { options: PaymentMethod[] }) => (
  <>
    {options.map((method) => (
      <label key={method.provider}>
        <input type="radio" name="payment" value={method.provider}
               defaultChecked={method.isDefaultMethod} />
        <span>{method.label}</span>
      </label>
    ))}
  </>
);
```

**Lợi ích của cấu trúc mới** (bài viết liệt kê):

| Lợi ích | Vì sao |
|---|---|
| Class gói **toàn bộ logic** của một payment method | Domain object **không có thông tin UI** → test, sửa dễ hơn khi nhúng trong view. |
| `PaymentMethods` là **pure function**, chỉ phụ thuộc mảng domain object | Cực dễ test và tái dùng; kể cả thêm `onSelect` callback vẫn pure. |
| Mỗi phần của tính năng rõ ràng | Có yêu cầu mới → biết **ngay chỗ cần sửa**, không phải đọc hết code. |

Cấu trúc thư mục tại thời điểm này:

```text
src
├── App.tsx
├── components
│   ├── Payment.tsx
│   └── PaymentMethods.tsx
├── hooks
│   └── usePaymentMethods.ts
├── models
│   └── PaymentMethod.ts
└── types.ts
```

### 3.4 Bước 4 — Yêu cầu mới: donate cho từ thiện

Đơn $19.80 → hỏi khách có muốn **donate $0.20** (làm tròn lên đô chẵn) không; đồng ý thì nút hiện **tổng mới**. Viết thẳng vào `Payment`:

```tsx
const [agreeToDonate, setAgreeToDonate] = useState<boolean>(false);
const { total, tip } = useMemo(() => ({
  total: agreeToDonate ? Math.floor(amount + 1) : amount,
  tip: parseFloat((Math.floor(amount + 1) - amount).toPrecision(10)),
}), [amount, agreeToDonate]);
// JSX: checkbox + "Thanks for your donation." / `I would like to donate $${tip} to charity.`
```

→ Component **lại ôm nhiều việc**. Lưu ý của tác giả: đây *không phải luật cứng* — component nhỏ, gắn kết thì cứ để chung cho dễ đọc; chỉ cần **cảnh giác khi file phình to**.

### 3.5 Bước 5 — Extract hook `useRoundUp` + component `DonationCheckbox`

Cần một "object" nhận `amount`, trả `total` và `tip` mỗi khi `agreeToDonate` đổi → đúng chỗ cho custom hook:

```ts
export const useRoundUp = (amount: number) => {
  const [agreeToDonate, setAgreeToDonate] = useState<boolean>(false);
  const { total, tip } = useMemo(() => ({
    total: agreeToDonate ? Math.floor(amount + 1) : amount,
    tip: parseFloat((Math.floor(amount + 1) - amount).toPrecision(10)),
  }), [amount, agreeToDonate]);
  const updateAgreeToDonate = () => setAgreeToDonate((v) => !v);
  return { total, tip, agreeToDonate, updateAgreeToDonate };
};

const formatCheckboxLabel = (agreeToDonate: boolean, tip: number) =>
  agreeToDonate ? "Thanks for your donation." : `I would like to donate $${tip} to charity.`;

const DonationCheckbox = ({ onChange, checked, content }: DonationCheckboxProps) => (
  <div><label>
    <input type="checkbox" onChange={onChange} checked={checked} />
    <p>{content}</p>
  </label></div>
);

export const Payment = ({ amount }: { amount: number }) => {
  const { paymentMethods } = usePaymentMethods();
  const { total, tip, agreeToDonate, updateAgreeToDonate } = useRoundUp(amount);
  return (
    <div>
      <h3>Payment</h3>
      <PaymentMethods options={paymentMethods} />
      <DonationCheckbox onChange={updateAgreeToDonate} checked={agreeToDonate}
                        content={formatCheckboxLabel(agreeToDonate, tip)} />
      <button>${total}</button>
    </div>
  );
};
```

> **Hook = state machine đằng sau view.** UI có sự kiện (checkbox change) → gửi vào state machine → sinh state mới → re-render. Pattern: **đẩy state ra khỏi component**, để component thành **presentational function**. Hook vốn để chia sẻ logic giữa nhiều component, nhưng **dù chỉ dùng 1 lần** vẫn có lợi vì component chỉ lo render.

### 3.6 Bước 6 — Yêu cầu: Nhật, Đan Mạch → "Shotgun surgery"

Nhật: 0.1 Yên quá nhỏ → **làm tròn lên trăm**. Đan Mạch: **làm tròn lên chục**. Cách "dễ" là truyền `countryCode`:

```tsx
<Payment amount={3312} countryCode="JP" />

total: agreeToDonate
  ? countryCode === "JP" ? Math.floor(amount / 100 + 1) * 100 : Math.floor(amount + 1)
  : amount

const currencySign = countryCode === "JP" ? "¥" : "$";      // trong formatCheckboxLabel
<button>{countryCode === "JP" ? "¥" : "$"}{total}</button>  // trong view
```

```mermaid
flowchart LR
    NEW["➕ Thêm nước DK"]
    NEW --> F1["useRoundUp.ts<br/>if countryCode ..."]
    NEW --> F2["formatCheckboxLabel<br/>currency sign"]
    NEW --> F3["Payment.tsx button<br/>currency sign"]
    NEW --> F4["currencySignMap<br/>JP, DK, AU"]
    style NEW fill:#fdedec,stroke:#c0392b,color:#1a1a1a
```

**Shotgun surgery** = mỗi lần sửa bug/thêm tính năng phải **chạm vào nhiều module** → dễ sót, nhất là khi test thiếu. Ở đây nhánh `countryCode` **lan qua view và hook**; thêm một nước là sửa tất cả.

Giải pháp: **Extract Class** + **Replace Conditional with Polymorphism**.

### 3.7 Bước 7 — Polymorphism: `PaymentStrategy` → `CountryPayment`

Liệt kê các **điểm biến thiên** theo nước: `currencySign`, `getRoundUpAmount`, `getTip` → đưa vào interface:

```ts
export interface PaymentStrategy {
  getRoundUpAmount(amount: number): number;
  getTip(amount: number): number;
}

export class PaymentStrategyAU implements PaymentStrategy {
  get currencySign(): string { return "$"; }
  getRoundUpAmount(amount: number): number { return Math.floor(amount + 1); }
  getTip(amount: number): number {
    return parseFloat((this.getRoundUpAmount(amount) - amount).toPrecision(10));
  }
}
```

Interface và class **không dính UI** → dùng được ở chỗ khác, kể cả **chuyển sang backend Node**.

Thay vì mỗi nước một subclass, vì **function là first-class citizen** trong JS, truyền **thuật toán làm tròn** vào làm tham số; và vì chỉ còn **một** implementation, dùng **Inline Class** bỏ interface thừa:

```ts
export class CountryPayment {
  private readonly _currencySign: string;
  private readonly algorithm: RoundUpStrategy;
  public constructor(currencySign: string, roundUpAlgorithm: RoundUpStrategy) {
    this._currencySign = currencySign;
    this.algorithm = roundUpAlgorithm;
  }
  get currencySign(): string { return this._currencySign; }
  getRoundUpAmount(amount: number): number { return this.algorithm(amount); }
  getTip(amount: number): number {
    return calculateTipFor(this.getRoundUpAmount.bind(this))(amount);
  }
}

export const useRoundUp = (amount: number, strategy: PaymentStrategy) => {
  const [agreeToDonate, setAgreeToDonate] = useState<boolean>(false);
  const { total, tip } = useMemo(() => ({
    total: agreeToDonate ? strategy.getRoundUpAmount(amount) : amount,
    tip: strategy.getTip(amount),
  }), [agreeToDonate, amount, strategy]);
  const updateAgreeToDonate = () => setAgreeToDonate((v) => !v);
  return { total, tip, agreeToDonate, updateAgreeToDonate };
};

export const Payment = ({
  amount,
  strategy = new PaymentStrategy("$", roundUpToNearestInteger),
}: { amount: number; strategy?: PaymentStrategy }) => {
  const { paymentMethods } = usePaymentMethods();
  const { total, tip, agreeToDonate, updateAgreeToDonate } = useRoundUp(amount, strategy);
  return (
    <div>
      <h3>Payment</h3>
      <PaymentMethods options={paymentMethods} />
      <DonationCheckbox onChange={updateAgreeToDonate} checked={agreeToDonate}
                        content={formatCheckboxLabel(agreeToDonate, tip, strategy)} />
      <button>{formatButtonLabel(strategy, total)}</button>
    </div>
  );
};

// src/utils.ts
export const formatCheckboxLabel = (agreeToDonate: boolean, tip: number, strategy: CountryPayment) =>
  agreeToDonate ? "Thanks for your donation."
                : `I would like to donate ${strategy.currencySign}${tip} to charity.`;
```

Bây giờ component và hook **chỉ phụ thuộc một class**; lúc chạy có thể **thay instance này bằng instance khác** (AU, JP, DK). Thêm nước = tạo instance mới, **không sửa view** → Open/Closed.

> **Câu hỏi tự kiểm tra của tác giả:** *nếu phải làm giao diện mới bằng Vue hoặc command-line tool, bạn tái dùng được bao nhiêu code?* React view chỉ là **một trong những consumer** của non-view code.

### 3.8 Bước 8 — Extract network client = Anti-Corruption Layer

Hook `usePaymentMethods` vẫn trộn fetch + convert; thêm error handling/retry sẽ phình to; và **hook là khái niệm React**, Vue không dùng được. Tách hàm fetch ra để có thể dùng thư viện như **React Query**:

```ts
const fetchPaymentMethods = async () => {
  const response = await fetch("https://.../api/payment-methods?countryCode=AU");
  const methods: RemotePaymentMethod[] = await response.json();
  return convertPaymentMethods(methods);
};

export const usePaymentMethods = () => {
  const [paymentMethods, setPaymentMethods] = useState<PaymentMethod[]>([]);
  useEffect(() => {
    fetchPaymentMethods().then((methods) => setPaymentMethods(methods));
  }, []);
  return { paymentMethods };
};
```

`fetchPaymentMethods` làm **2 việc: fetch + convert** → đóng vai **Anti-Corruption Layer** (hay **gateway**¹): nếu cấu trúc dữ liệu remote đổi, **chỉ sửa 1 file**. Có thể dùng lại ở bất kỳ đâu, kể cả backend, giống Strategy.

> ¹ **Gateway** (footnote bài viết): object đóng gói việc truy cập một hệ thống/tài nguyên bên ngoài; tránh rải logic thích nghi khắp codebase, dễ sửa ở một chỗ khi hệ ngoài đổi.

---

## 4. Kiến trúc cuối cùng

```mermaid
flowchart TB
    subgraph VIEW["View layer (React)"]
        P["Payment"]
        PM["PaymentMethods<br/>pure"]
        DC["DonationCheckbox<br/>pure"]
        U["utils: formatCheckboxLabel,<br/>formatButtonLabel"]
    end
    subgraph STATE["State layer (hooks)"]
        H1["usePaymentMethods"]
        H2["useRoundUp"]
    end
    subgraph DOMAIN["Domain layer (TS thuần)"]
        D1["PaymentMethod"]
        D2["CountryPayment<br/>(strategy)"]
    end
    subgraph DATA["Data / Network layer"]
        N["fetchPaymentMethods<br/>+ convertPaymentMethods (ACL)"]
    end
    API[("Remote API")]
    P --> PM
    P --> DC
    P --> U
    P --> H1
    P --> H2
    H2 --> D2
    H1 --> N
    N --> D1
    N --> API
    style VIEW fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
    style STATE fill:#f4ecf7,stroke:#8e44ad,color:#1a1a1a
    style DOMAIN fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
    style DATA fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
```

| Tầng | Thành phần trong ví dụ | Trách nhiệm | Phụ thuộc React? |
|---|---|---|---|
| **View** | `Payment`, `PaymentMethods`, `DonationCheckbox`, helper format | Render JSX từ props, càng "mỏng" càng tốt | Có |
| **State** | `usePaymentMethods`, `useRoundUp` | Giữ state, side effect, nối view với domain | Có (hook) |
| **Domain** | `PaymentMethod`, `CountryPayment` / `PaymentStrategy` | Logic nghiệp vụ: label, default method, làm tròn, tip, ký hiệu tiền | **Không** → tái dùng ở Vue/Node |
| **Data/Network** | `fetchPaymentMethods`, `convertPaymentMethods` | Gọi API, chuyển dữ liệu remote → domain (ACL) | **Không** |

---

## 5. Năm lợi ích của layering

| # | Lợi ích | Ý nghĩa |
|---|---|---|
| 1 | **Enhanced maintainability** | Lỗi nằm ở phần nào thì sửa phần đó; giảm rủi ro sinh bug mới. |
| 2 | **Increased modularity** | Dễ tái dùng code, xây tính năng mới; ngay trong tầng View các component cũng dễ ghép (composable). |
| 3 | **Enhanced readability** | Dễ theo dõi logic — cốt lõi của việc sửa code. |
| 4 | **Improved scalability** | Mỗi module ít phức tạp → thêm tính năng không ảnh hưởng cả hệ thống. |
| 5 | **Migrate to other tech stack** | Thay view layer (React → Vue) mà **không đổi model và logic**, vì domain viết bằng JS/TS thuần, không biết view tồn tại. |

**Kết luận bài viết:** React app không phải loại phần mềm mới; pattern GUI truyền thống — kể cả pattern cho *headless service* phía backend — vẫn áp dụng. **UI càng mỏng càng tốt**, logic chìm xuống **model layer**, truy cập dữ liệu xuống **tầng khác**. Lợi ích: chỉ cần hiểu **một mảnh** mà không lo phần khác.

---

## 6. Thuật ngữ cần nhớ

| Thuật ngữ | Nghĩa |
|---|---|
| **View / Non-view code** | Code render UI vs mọi thứ khác (state, fetch, tính toán). |
| **Presentational (pure) component** | Component không state, chỉ nhận props và render; cùng input → cùng output. |
| **Custom hook** | Hàm `useXxx` gói state + side effect, trả dữ liệu/hàm cho component. |
| **Logic leak** | Logic nghiệp vụ (`provider === "cash"`) lọt vào view. |
| **Domain object / model** | Class/object thuần chứa dữ liệu + hành vi nghiệp vụ. |
| **Shotgun surgery** | Một thay đổi → sửa ở rất nhiều file. |
| **Extract Function / Extract Class / Inline Class / Replace Conditional with Polymorphism** | Các kỹ thuật refactoring (Martin Fowler) dùng trong bài. |
| **Strategy** | Đóng gói thuật toán thay thế được lúc runtime (`CountryPayment`). |
| **Anti-Corruption Layer / Gateway** | Lớp cô lập hệ thống ngoài: fetch + convert ở một chỗ. |
| **Presentation Domain Data Layering** | Mô hình 3 tầng của Fowler mà bài áp dụng. |

---

## 🔗 Liên kết kiến thức
- Layered style tổng quát → [[w3/01-architectural-styles/01-overview#5.1 Layered|Architectural Styles – Layered]] · backend tương ứng → [[w2/01-n-tier-architecture|W2 – N-tier]]
- Áp dụng vào cấu trúc thư mục React của môn (Layer-based / Modularized / Headless) → [[w3/04-frontend-architecture-styles|Frontend Architecture Styles]]
- `CountryPayment` chính là [[w5/03-behavioral-patterns/08-strategy|Strategy pattern]]; network client / ACL ≈ [[w5/02-structural-patterns/01-adapter|Adapter]] ở mức kiến trúc
- Tách logic khỏi UI ở mức component → [[w3/03-headless-component|Headless Component]]
- Code smell & anti-pattern → [[terms/01-anti-patterns|Anti-patterns]]
