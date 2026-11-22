---
tags: [w9, cloud, virtualization]
aliases: [Virtualization, Ảo hóa, Virtual Machine, Hypervisor, VMM]
---
# 🖥️ Virtualization — Nền móng của Cloud

> [!abstract] TL;DR
> - Mọi hệ thống máy tính là các **tầng xếp chồng**, mỗi tầng cung cấp một **interface** cho tầng trên.
> - **Ảo hóa** = làm cho hệ thống B **giả làm interface** của hệ thống A. Chương trình viết cho A chạy được trên B mà không biết mình đang "bị lừa".
> - Có **4 mức interface** (lệnh máy thường, lệnh máy đặc quyền, system call, library/API). Ảo hóa ở mức nào sinh ra loại VM tương ứng: **Process VM** (ảo hóa runtime cho 1 tiến trình) và **VMM / Hypervisor** (ảo hóa cả phần cứng, chạy nhiều OS).

**Điều hướng:** [[w9/00-index|🏠 W9 Index]] · ← [[w9/01-overview|Overview]] · Next → [[w9/03-cloud-computing/00-index|Cloud Computing]]

> 📄 Slide nguồn: In-class trang 3–9 (Pre-class trang 3–8).

---

## 1. Vai trò của Virtualization (slide 3–4)

### 1.1 Chương trình – Interface – Hệ thống

```mermaid
flowchart TB
    subgraph A["(a) Bình thường"]
        direction TB
        P1["📄 Program"] --> I1["🔌 Interface A"] --> H1["⚙️ Hardware/Software system A"]
    end
    subgraph B["(b) Ảo hóa A trên B"]
        direction TB
        P2["📄 Program"] --> I2["🔌 Interface A"] --> IMP["🪄 Implementation<br/>mimicking A on B"] --> I3["🔌 Interface B"] --> H2["⚙️ Hardware/Software system B"]
    end
    style IMP fill:#935116,stroke:#7E5109,color:#ffffff
    style A fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
    style B fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
```

- **(a)** Chương trình gọi interface A, hệ thống A thực thi.
- **(b)** Chương trình **vẫn gọi interface A**, nhưng ở dưới là hệ thống B. Có một lớp "giả lập" (**mimicking**) đứng giữa để dịch lời gọi A thành lời gọi B.

> [!example] Ví dụ đời thường: ổ cắm du lịch
> Laptop Việt Nam có phích cắm 2 chấu tròn (interface A). Sang Anh, ổ điện là 3 chấu vuông (hệ thống B). Bạn cắm **adapter du lịch** (lớp mimicking) vào giữa: laptop vẫn "tưởng" mình đang cắm ổ quen thuộc. Ảo hóa là chiếc adapter đó, chỉ là ở mức phần mềm.

### 1.2 Slide in-class: ví dụ cụ thể với Docker

Slide in-class trang 4 vẽ lại hình (b) bằng ví dụ thật: **SpringBoot (Dockerized)** và **MongoDB (Dockerized)** chạy trên **Host OS Interface**, và hai bên nói chuyện qua **REST**. Ý muốn nói: ứng dụng trong container gọi interface của "hệ điều hành ảo", Docker dịch xuống host OS thật.

> Docker sẽ học kỹ ở → [[w11/03-docker/00-index|W11 – Docker]]

---

## 2. Bốn mức interface (slide 5–7)

Máy tính cung cấp interface ở **4 mức** khác nhau, xếp từ thấp lên cao:

| # | Interface | Ai được gọi? | Ví dụ |
|---|---|---|---|
| 1 | **Lệnh máy thường** (non-privileged instructions) | **Bất kỳ** chương trình nào | `ADD`, `MOV` |
| 2 | **Lệnh máy đặc quyền** (privileged instructions) | Chỉ chương trình **có đặc quyền**, như hệ điều hành | Bật/tắt ngắt, quản lý bộ nhớ |
| 3 | **System call** | Ứng dụng gọi **hệ điều hành** | `open()`, `read()`, `fork()` |
| 4 | **Library call / API** | Ứng dụng gọi **thư viện** | `printf()`, `fs.readFile()` |

> Slide nhấn mạnh: *"In many cases, system calls are hidden by an API"*. Lập trình viên hiếm khi gọi system call trực tiếp mà gọi qua thư viện, và thư viện mới gọi system call.

```mermaid
flowchart TB
    APP["📱 Application"]
    LIB["📚 Library functions"]
    OS["🐧 Operating System"]
    HW["🔩 Hardware"]
    APP -->|"④ Library call (API)"| LIB
    LIB -->|"③ System call"| OS
    OS -->|"② Privileged instructions"| HW
    APP -->|"① General instructions"| HW
    LIB -->|"① General instructions"| HW
    style APP fill:#1F618D,stroke:#154360,color:#ffffff
    style LIB fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
    style OS fill:#1E8449,stroke:#145A32,color:#ffffff
    style HW fill:#935116,stroke:#7E5109,color:#ffffff
```

> [!tip] Vì sao cần biết 4 mức này?
> Vì **ảo hóa ở mức nào thì giả lập interface ở mức đó**:
> - Giả lập **mức 3–4** (runtime/thư viện) → **Process VM**.
> - Giả lập **mức 1–2** (phần cứng) → **VMM / Hypervisor**.

---

## 3. Hai kiến trúc máy ảo (slide 8–9)

### 3.1 Process Virtual Machine

```mermaid
flowchart TB
    subgraph PVM["(a) Process VM"]
        direction TB
        A1["App 1"] --> R1["Runtime system 1"]
        A2["App 2"] --> R2["Runtime system 2"]
        R1 --> OS1["🐧 Operating system"]
        R2 --> OS1
        OS1 --> HW1["🔩 Hardware"]
    end
    style R1 fill:#935116,stroke:#7E5109,color:#ffffff
    style R2 fill:#935116,stroke:#7E5109,color:#ffffff
    style PVM fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
```

- Ảo hóa chỉ dành cho **một tiến trình**: runtime cung cấp một "bộ lệnh ảo" cho ứng dụng.
- Có **nhiều cặp (application, runtime)** chạy trên **cùng một OS**.
- Ví dụ *(ngoài slide)*: **JVM** chạy bytecode Java, **.NET CLR**, **Node.js/V8**. Nhờ vậy "write once, run anywhere".

### 3.2 Virtual Machine Monitor (VMM / Hypervisor)

```mermaid
flowchart TB
    subgraph VMMG["(b) Virtual Machine Monitor"]
        direction TB
        AP1["Apps"] --> GOS1["🐧 Guest OS 1 (Linux)"]
        AP2["Apps"] --> GOS2["🪟 Guest OS 2 (Windows)"]
        GOS1 --> VMM["🛡️ Virtual Machine Monitor"]
        GOS2 --> VMM
        VMM --> HW2["🔩 Hardware"]
    end
    style VMM fill:#1F618D,stroke:#154360,color:#ffffff
    style VMMG fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
```

- Ảo hóa **toàn bộ phần cứng**: mỗi máy ảo có **hệ điều hành riêng** (guest OS).
- Có **nhiều cặp (applications, operating system)** trên **một máy vật lý**.
- Ví dụ *(ngoài slide)*: VMware ESXi, Hyper-V, KVM, Xen. **AWS EC2** chính là máy ảo chạy trên hypervisor.

### 3.3 So sánh

| Tiêu chí | Process VM | VMM / Hypervisor |
|---|---|---|
| Ảo hóa cái gì | Runtime (mức 3–4) | Phần cứng (mức 1–2) |
| Đơn vị | Một tiến trình | Cả một hệ điều hành |
| Số OS | Dùng chung 1 OS | Mỗi VM một OS riêng |
| Độ nặng | Nhẹ | Nặng (mỗi VM boot cả OS) |
| Ví dụ | JVM, CLR | VMware, KVM, EC2 |

> [!question] Docker nằm ở đâu? *(ngoài slide)*
> Docker **không** phải VMM. Container **dùng chung kernel** của host OS, chỉ cô lập tiến trình, file system và network. Nó nằm **giữa** hai loại trên: cô lập mạnh hơn Process VM, nhưng nhẹ hơn VMM rất nhiều vì không phải boot cả OS.

> [!warning] Hiểu nhầm hay gặp
> "Virtualization = cloud." **Sai.** Ảo hóa là **công nghệ nền**; cloud là **mô hình kinh doanh/vận hành** xây trên ảo hóa (thêm self-service, đo đếm, tính tiền…). Có ảo hóa chưa chắc đã là cloud: một công ty tự chạy VMware trong phòng máy là ảo hóa nhưng chưa phải cloud.

## 🔗 Liên kết kiến thức
- Tiếp theo: Cloud dựa trên ảo hóa → [[w9/03-cloud-computing/00-index|Cloud Computing]]
- Container hóa ứng dụng → [[w11/03-docker/00-index|W11 – Docker]]
- Ý tưởng "lớp dịch interface" giống pattern [[w5/02-structural-patterns/01-adapter|Adapter]]
