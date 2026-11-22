---
tags: [w7, communication, streaming, qos]
aliases: [Stream-oriented communication, Streams, QoS, Isochronous]
---
# 🎬 Stream-oriented Communication

> [!abstract] TL;DR
> Các mô hình trước (RPC, MOM) **không quan tâm thời gian**: message đến sớm hay muộn đều được. Với **video/audio (continuous media)**, **thời điểm** mỗi gói dữ liệu đến là **yếu tố sống còn**. Vì vậy cần thêm **chế độ truyền theo thời gian**, các chỉ số **QoS**, và cơ chế **đồng bộ nhiều luồng** (khớp tiếng với hình).

**Điều hướng:** [[w7/00-index|🏠 W7]] · ← [[w7/04-message-oriented-communication/00-index|Message-Oriented]] · Next → [[w7/06-multicast-and-gossip|Multicast & Gossip]]

> 📄 Slide nguồn: PreClass trang 27–32.

---

## 1. Vì sao cần stream? (slide 27)

```mermaid
flowchart LR
    subgraph DISC["📦 Discrete media (RPC, MOM)"]
        D1["msg 1"]
        D2["msg 2"]
        D3["msg 3"]
    end
    subgraph CONT["🎞️ Continuous media (stream)"]
        C1["frame 1<br/>t=0ms"] --> C2["frame 2<br/>t=33ms"] --> C3["frame 3<br/>t=66ms"]
    end
    style DISC fill:#eaf2f8,stroke:#3498db,color:#1a1a1a
    style CONT fill:#fdebd0,stroke:#e67e22,color:#1a1a1a
```
> Với **discrete media**, thứ tự/thời điểm không quan trọng. Với **continuous media**, **quan hệ thời gian giữa các phần tử dữ liệu là cốt lõi**: frame đến trễ = giật hình.

---

## 2. Ba chế độ truyền (slide 28)

| Chế độ | Ràng buộc thời gian | Ví dụ |
|---|---|---|
| **Asynchronous** | ❌ Không ràng buộc: truyền tuần tự, tới lúc nào cũng được | Truyền file |
| **Synchronous** | Có **độ trễ TỐI ĐA** end-to-end cho mỗi đơn vị | Cảm biến gửi nhiệt độ (đến sớm thì không sao) |
| **Isochronous** | Có **độ trễ TỐI ĐA và TỐI THIỂU** → **bounded jitter** | Audio / video |

```mermaid
flowchart TB
    subgraph ASY["Asynchronous"]
        a["đến lúc nào cũng được ✅"]
    end
    subgraph SY["Synchronous"]
        s1["sớm ✅"]
        s2["đúng hạn ✅"]
        s3["quá max ❌"]
    end
    subgraph ISO["Isochronous"]
        i1["quá sớm < min ❌"]
        i2["trong cửa sổ [min, max] ✅"]
        i3["quá max ❌"]
    end
    style a fill:#1E8449,stroke:#145A32,color:#ffffff
    style s1 fill:#1E8449,stroke:#145A32,color:#ffffff
    style s2 fill:#1E8449,stroke:#145A32,color:#ffffff
    style s3 fill:#922B21,stroke:#641E16,color:#ffffff
    style i1 fill:#922B21,stroke:#641E16,color:#ffffff
    style i2 fill:#1E8449,stroke:#145A32,color:#ffffff
    style i3 fill:#922B21,stroke:#641E16,color:#ffffff
```

> [!question] Vì sao video cần cả độ trễ TỐI THIỂU?
> Frame tới **quá sớm** thì player phải giữ lại trong buffer (tốn bộ nhớ), còn nếu phát luôn thì video chạy **nhanh bất thường**. Cần dữ liệu tới **đều đặn** — đó là **jitter thấp** (độ dao động độ trễ nhỏ).

### Jitter là gì? (minh họa)

```chart
type: line
labels: [f1, f2, f3, f4, f5, f6, f7, f8]
series:
  - title: Độ trễ mỗi frame — jitter THẤP (ms)
    data: [40, 42, 41, 40, 43, 41, 42, 40]
  - title: Độ trễ mỗi frame — jitter CAO (ms)
    data: [20, 80, 35, 95, 15, 70, 40, 90]
width: 75%
beginAtZero: true
```
> Số liệu minh họa. Hai đường có độ trễ **trung bình gần nhau**, nhưng đường đỏ dao động mạnh → video giật dù mạng "nhanh".

---

## 3. Các loại stream (slide 29)

```mermaid
flowchart LR
    SRC["🎥 Source"] -->|"một chiều<br/>(unidirectional)"| SINK["📺 Sink"]
    subgraph SIMPLE["Simple stream"]
        V["1 luồng: chỉ audio HOẶC video"]
    end
    subgraph COMPLEX["Complex stream (nhiều sub-stream liên quan)"]
        L["🔈 audio trái"]
        R["🔈 audio phải"]
        VID["🎞️ video"]
        SUB["💬 phụ đề"]
    end
    style SIMPLE fill:#eaf2f8,stroke:#3498db,color:#1a1a1a
    style COMPLEX fill:#f4ecf7,stroke:#8e44ad,color:#1a1a1a
```

| Loại | Ví dụ |
|---|---|
| **Simple** | Một luồng dữ liệu: audio *hoặc* video |
| **Complex** | Stereo audio (2 kênh), phim (video + audio + phụ đề) |

---

## 4. Kiến trúc client–server cho multimedia (slide 30)

```mermaid
flowchart LR
    DB[("💾 Compressed<br/>multimedia data")] --> QS["⚙️ QoS control<br/>(server)"]
    QS -- "🌐 Network" --> QC["⚙️ QoS control<br/>(client)"]
    QC --> D1["Stream decoder<br/>video"]
    QC --> D2["Stream decoder<br/>audio"]
    D1 <-->|"🔗 Stream synchronization"| D2
    style QS fill:#1F618D,stroke:#154360,color:#ffffff
    style QC fill:#1F618D,stroke:#154360,color:#ffffff
```

---

## 5. QoS — 5 chỉ số chất lượng (slide 31)

```mermaid
%%{init: {"theme": "base", "themeVariables": {"git0": "#2C3E50", "gitBranchLabel0": "#ffffff", "cScale0": "#1F618D", "cScaleLabel0": "#ffffff", "cScale1": "#1E8449", "cScaleLabel1": "#ffffff", "cScale2": "#935116", "cScaleLabel2": "#ffffff", "cScale3": "#922B21", "cScaleLabel3": "#ffffff", "cScale4": "#6C3483", "cScaleLabel4": "#ffffff", "cScale5": "#117A65", "cScaleLabel5": "#ffffff", "cScale6": "#A04000", "cScaleLabel6": "#ffffff", "cScale7": "#1A5276", "cScaleLabel7": "#ffffff", "cScale8": "#7D6608", "cScaleLabel8": "#ffffff", "cScale9": "#4A235A", "cScaleLabel9": "#ffffff", "cScale10": "#0E6655", "cScaleLabel10": "#ffffff", "cScale11": "#2C3E50", "cScaleLabel11": "#ffffff"}}}%%
mindmap
  root((QoS cho stream))
    Bit rate yêu cầu
      tùy ứng dụng, vd 5 Mbps cho HD
    Độ trễ tối đa để thiết lập session
      bao lâu thì bắt đầu gửi
    Độ trễ end-to-end tối đa
    Jitter tối đa
      độ biến thiên độ trễ
    Round-trip delay tối đa
      quan trọng cho video call
```

| Chỉ số | Câu hỏi nó trả lời | Ví dụ ảnh hưởng |
|---|---|---|
| **Bit rate** | Cần băng thông bao nhiêu? | Thiếu → giảm chất lượng / buffering |
| **Session setup delay** | Bấm Play bao lâu thì bắt đầu? | Chờ lâu → người dùng bỏ |
| **End-to-end delay** | Từ server tới mắt người xem mất bao lâu? | Livestream bị trễ so với thực tế |
| **Jitter** | Độ trễ có đều không? | Giật, méo tiếng |
| **Round-trip delay** | Hỏi–đáp mất bao lâu? | Video call nói chồng lên nhau |

---

## 6. Đồng bộ stream (slide 32)

- Với **complex stream**, các sub-stream (audio, video) phải **khớp nhau** — lip-sync.
- Đồng bộ diễn ra ở mức **đơn vị dữ liệu** (data unit): chỉ khớp 2 luồng **giữa các đơn vị dữ liệu**.
- Hai vấn đề cần cân nhắc: **cơ chế** để đồng bộ, và **phân bố** cơ chế đó (đặt ở client, server hay cả hai).

```mermaid
sequenceDiagram
    participant V as 🎞️ Video stream
    participant S as 🔗 Sync point
    participant A as 🔈 Audio stream
    V->>S: frame #30 (t = 1.00s)
    A->>S: audio block (t = 1.00s)
    Note over S: Khớp timestamp → phát cùng lúc
    V->>S: frame #31 (t = 1.033s)
    A->>S: audio block (t = 1.02s)
    Note over S: Audio đi trước → giữ lại chờ video
```

## 🔗 Liên kết kiến thức
- Event *stream* trong Kafka khác với media stream: Kafka quan tâm **thứ tự & bền vững**, không ràng buộc jitter → [[w7/07-kafka/03-events-topics-partitions|Events, Topics, Partitions]]
- Pipe-and-filter cũng là "dòng dữ liệu" → [[w3/01-architectural-styles/01-overview#3.2. Pipe-and-filter (Ống dẫn và Bộ lọc)|W3 – Pipe-and-filter]]
