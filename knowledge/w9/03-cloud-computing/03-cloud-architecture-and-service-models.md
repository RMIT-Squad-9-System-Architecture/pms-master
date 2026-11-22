---
tags: [w9, cloud, saas, paas, iaas]
aliases: [Cloud Architecture, Cloud Service Models, SaaS, PaaS, IaaS, Cloud Vendors]
---
# 🏗️ Cloud Architecture, Vendors & Service Models (SaaS / PaaS / IaaS)

> [!abstract] TL;DR
> - Kiến trúc cloud gồm **Front-end** (client mỏng/dày), **Internet/Network**, và **Back-end** (server, storage, quản lý, bảo mật) trên một **nền tảng cloud** (AWS, Google Cloud…).
> - Ba mô hình dịch vụ, xếp theo mức nhà cung cấp lo giúp:
>   - **IaaS** (thuê máy ảo, vd EC2): bạn tự lo OS trở lên.
>   - **PaaS** (thuê môi trường chạy, vd App Engine): bạn chỉ lo code và dữ liệu.
>   - **SaaS** (thuê phần mềm, vd Google Docs): bạn chỉ việc dùng.
> - Càng lên cao: **càng tiện** nhưng **càng ít kiểm soát**.

**Điều hướng:** [[w9/03-cloud-computing/00-index|📂 Cloud Computing]] · ← [[w9/03-cloud-computing/02-cloud-definition-and-characteristics|Definition & Characteristics]] · Next → [[w9/04-rest-architecture|REST Architecture]]

> 📄 Slide nguồn: In-class trang 18–20 (Pre-class trang 14–16).

---

## 1. Kiến trúc Cloud Computing (slide 18)

```mermaid
flowchart TB
    subgraph FE["💻 Front-end — Client-side Infrastructure"]
        FAT["Fat client<br/>(app desktop)"]
        THIN["Thin client<br/>(trình duyệt, mobile)"]
    end
    NET["🌐 Internet / Network<br/>3G/4G, Wi-Fi..."]
    subgraph BE["🏭 Back-end — Cloud delivery platform (AWS, Google Cloud)"]
        APPL["Application"]
        SVC["Service"]
        MGMT["Management"]
        SEC["Security"]
        STO[("Storage")]
    end
    FE --> NET --> BE
    style FE fill:#d6eaf8,stroke:#2980b9,color:#1a1a1a
    style NET fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
    style BE fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
```

| Thành phần | Gồm gì |
|---|---|
| **Front-end** | Fat/thin client: trạm làm việc trên desktop, thiết bị di động |
| **Network** | Internet, 3G/4G, Wi-Fi… |
| **Back-end** | Server, storage, application, service, management, security |
| **Cloud-based delivery platform** | Nền tảng cung cấp, vd AWS, Google Cloud |

> [!tip] Fat client vs Thin client
> - **Fat (thick) client**: xử lý nhiều ở máy người dùng (vd app desktop nặng).
> - **Thin client**: gần như chỉ hiển thị, mọi xử lý ở cloud (vd web app trong trình duyệt). Cloud càng mạnh thì client càng có thể "mỏng".

## 2. Các nhà cung cấp Cloud (slide 19)

Amazon Web Services (AWS) · Google Cloud · Microsoft Azure · IBM Cloud · Oracle · SAP · VMware.

---

## 3. Ba mô hình dịch vụ (slide 20)

| Mô hình | Ví dụ (slide) | Slide mô tả | Mối lo (concerns) |
|---|---|---|---|
| **SaaS** — Software as a Service | Google Docs | **Vendor-controlled remote applications**. Multi-tenancy, **một bản phát hành cho mọi người dùng** | Kiểm soát, hiệu năng, bảo mật, quyền riêng tư |
| **PaaS** — Platform as a Service | Google App Engine | **Vendor-controlled environment** | Như SaaS, **thêm**: bị giới hạn lựa chọn công nghệ |
| **IaaS** — Infrastructure as a Service | Amazon EC2 | **Vendor-provided resources; consumer provisions VM** | Cần **nhiều chuyên môn** hơn để tận dụng sự linh hoạt |

### 3.1 Ai quản lý cái gì? *(bảng trách nhiệm, ngoài slide nhưng là cách giải thích chuẩn)*

```mermaid
flowchart TB
    subgraph ONP["🏠 On-premise"]
        direction TB
        o1["Application"]:::you
        o2["Data"]:::you
        o3["Runtime / Middleware"]:::you
        o4["Operating System"]:::you
        o5["Virtualization"]:::you
        o6["Servers · Storage · Network"]:::you
    end
    subgraph IAAS["🧱 IaaS (EC2)"]
        direction TB
        i1["Application"]:::you
        i2["Data"]:::you
        i3["Runtime / Middleware"]:::you
        i4["Operating System"]:::you
        i5["Virtualization"]:::vendor
        i6["Servers · Storage · Network"]:::vendor
    end
    subgraph PAAS["🛠️ PaaS (App Engine)"]
        direction TB
        p1["Application"]:::you
        p2["Data"]:::you
        p3["Runtime / Middleware"]:::vendor
        p4["Operating System"]:::vendor
        p5["Virtualization"]:::vendor
        p6["Servers · Storage · Network"]:::vendor
    end
    subgraph SAAS["📦 SaaS (Google Docs)"]
        direction TB
        s1["Application"]:::vendor
        s2["Data (bạn chỉ nhập)"]:::vendor
        s3["Runtime / Middleware"]:::vendor
        s4["Operating System"]:::vendor
        s5["Virtualization"]:::vendor
        s6["Servers · Storage · Network"]:::vendor
    end
    classDef you fill:#1F618D,stroke:#154360,color:#ffffff
    classDef vendor fill:#e9f7ef,stroke:#27ae60,color:#1a1a1a
```

> 🟦 **Xanh đậm** = **bạn** tự quản lý · 🟩 **Xanh nhạt** = **nhà cung cấp** quản lý.

### 3.2 Ví dụ đời thường: Pizza as a Service *(ngoài slide)*

| Mô hình | Pizza | Bạn làm gì |
|---|---|---|
| On-premise | **Tự làm ở nhà** | Mua bột, lò, ga, tự nướng, tự dọn |
| IaaS | **Thuê bếp** | Có sẵn bếp và lò; bạn tự mua nguyên liệu và nấu |
| PaaS | **Đặt pizza giao tận nhà** | Pizza có sẵn; bạn chỉ lo bàn ăn, đồ uống |
| SaaS | **Ăn ở nhà hàng** | Chỉ việc ngồi ăn |

### 3.3 So sánh nhanh

```chart
type: bar
labels: [Kiểm soát, Linh hoạt công nghệ, Dễ dùng, Chuyên môn cần có]
series:
  - title: IaaS
    data: [5, 5, 2, 5]
  - title: PaaS
    data: [3, 3, 4, 3]
  - title: SaaS
    data: [1, 1, 5, 1]
width: 70%
beginAtZero: true
```

> Thang 1–5, minh họa định tính *(ngoài slide)*. Đúng như "concerns" trong slide: **IaaS** cần nhiều chuyên môn nhất; **PaaS** giới hạn công nghệ; **SaaS** ít kiểm soát nhất.

> [!warning] Bẫy hay gặp
> - "**SaaS** là cho dev." → **Sai.** SaaS là phần mềm cho **người dùng cuối** (Gmail, Google Docs, Salesforce). Dev thường dùng **PaaS** (Heroku, App Engine) hoặc **IaaS** (EC2).
> - "Multi-tenancy chỉ có ở SaaS." → Slide ghi multi-tenancy ở SaaS (*một bản phát hành cho mọi người*), nhưng **resource pooling** (multi-tenant ở tầng hạ tầng) là đặc tính của **mọi** cloud.

> [!example] Áp vào môn học: microservices của bạn chạy ở đâu?
> - Thuê **EC2**, tự cài Docker, tự chạy Kafka → **IaaS**.
> - Đẩy Spring Boot lên **Elastic Beanstalk / App Engine**, nền tảng tự lo JDK và scale → **PaaS**.
> - Nhóm dùng **Google Docs** viết báo cáo → **SaaS**.

## 🔗 Liên kết kiến thức
- Back-end thường giao tiếp với front-end qua REST → [[w9/04-rest-architecture|REST Architecture]]
- Tự quản lý container trên nhiều VM (giữa IaaS và PaaS) → [[w11/00-index|W11 – Kubernetes]]
- C4 Deployment: vẽ rõ service chạy trên node/VM nào → [[w1/00-index|W1 – C4 Model]]
