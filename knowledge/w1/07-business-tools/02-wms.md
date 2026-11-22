---
tags: [knowledge]
aliases: [Wms]
---
# Wms

> [!abstract] Tóm tắt
> Ghi chú về **Wms**; nội dung này tổng hợp kiến thức và hướng dẫn liên quan.

**Điều hướng:** [[knowledge/w1/07-business-tools/00-index|Mục lục thư mục]]

---

**WMS (Warehouse Management System - Hệ thống Quản lý Kho hàng)** là một phần mềm chuyên sâu được thiết kế độc quyền để kiểm soát, tối ưu hóa và tự động hóa mọi hoạt động luân chuyển vật lý diễn ra **bên trong 4 bức tường của nhà kho** — từ giây phút chiếc xe tải đầu tiên hạ hàng xuống bãi, cho đến khi kiện hàng cuối cùng được đóng gói và xuất đi.

![[Pasted image 20261028005519.png]]

___
## 1. Các tính chất cốt lõi của WMS

Nếu ERP là bộ não tính toán tài chính, thì WMS chính là đôi mắt và đôi tay của kho hàng. Một hệ thống WMS tiêu chuẩn phải sở hữu 4 đặc tính sau:

| Tính chất cốt lõi của WMS                                  | Mô tả & Lợi ích thực tế                                                                                                                                                                                                                                                |
| ---------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Tối ưu hóa không gian**<br>_(Space Optimization)_        | WMS không chỉ biết hàng nằm ở đâu, mà còn biết **nên cất ở đâu thì tốt nhất**. Dựa vào kích thước, trọng lượng và tốc độ bán của sản phẩm, hệ thống tự động chỉ định kệ trống phù hợp nhất (ví dụ: hàng bán chạy cất ở kệ thấp gần cửa ra, hàng nặng cất ở tầng trệt). |
| **Hướng dẫn thời gian thực**<br>_(Real-time Directing)_    | Thay vì cầm một tờ giấy đi tìm hàng, nhân viên được WMS **"cầm tay chỉ việc"** thông qua các máy quét cầm tay (RF Scanner) hoặc máy tính bảng. Hệ thống báo chính xác: _Hãy đi đến Lối số 3, Kệ B, Tầng 2, Lấy 5 hộp mã XYZ_.                                          |
| **Tích hợp phần cứng sâu sắc**<br>_(Hardware Integration)_ | WMS sinh ra để **giao tiếp với các thiết bị vật lý** như: Máy quét mã vạch, hệ thống băng chuyền tự động, cân điện tử, robot tự hành (AGV), và công nghệ RFID.                                                                                                         |
| **Truy vết luồng hàng cực chuẩn**<br>_(Inventory Logic)_   | Đảm bảo tuân thủ nghiêm ngặt các **nguyên tắc xuất hàng** như FIFO (Nhập trước Xuất trước), FEFO (Hết hạn trước Xuất trước), giúp kho không bao giờ bị tồn đọng hàng cận date.                                                                                         |
___
## 2. Các Use Case & Quy trình vận hành (The A-Z Flow)

Vòng đời của một món hàng trong nhà kho được WMS kiểm soát chặt chẽ qua 5 bước tiêu chuẩn (Inbound to Outbound):

| **Quy trình trong Kho**           | **Hoạt động thực tế**                                                                                        | **Cách WMS tự động hóa & Tối ưu**                                                                                                                                           |
| --------------------------------- | ------------------------------------------------------------------------------------------------------------ | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **1. Nhận hàng**<br>_(Receiving)_ | Xe tải chở hàng của nhà cung cấp đến kho. Nhân viên dỡ hàng xuống bãi (Dock).                                | Quét mã vạch lô hàng ➔ WMS tự động đối chiếu với Đơn mua hàng (PO) trên hệ thống để phát hiện ngay hàng thừa, thiếu hoặc sai mã.                                            |
| **2. Cất hàng**<br>_(Putaway)_    | Đưa hàng từ bãi nhận vào các kệ chứa trong kho (Racks).                                                      | Thuật toán của WMS phân tích thể tích khối hàng và gợi ý **chính xác tọa độ kệ trống (Bin/Slot)** tối ưu nhất để xe nâng chạy tới, tránh việc chạy lòng vòng tìm chỗ trống. |
| **3. Nhặt hàng**<br>_(Picking)_   | Nhân viên đi gom các món hàng lẻ theo đơn đặt hàng của khách. _(Đây là khâu tốn nhiều chi phí nhân sự nhất)_ | Cung cấp thuật toán gom đơn (Batch, Wave, Zone picking). Vẽ ra **lộ trình đi lại ngắn nhất (Pathfinding)** để nhân viên lấy được nhiều đơn hàng nhất trong một vòng đi bộ.  |
| **4. Đóng gói**<br>_(Packing)_    | Đóng hàng vào thùng carton, dán băng keo.                                                                    | WMS tính toán tổng thể tích các món hàng và gợi ý **kích thước thùng carton phù hợp nhất** để tiết kiệm chi phí vận chuyển. Tự động in nhãn dán (Shipping label).           |
| **5. Xuất hàng**<br>_(Shipping)_  | Phân loại các kiện hàng đã đóng gói lên đúng xe tải vận chuyển.                                              | Phân nhóm hàng theo tuyến đường giao (Routing). Quét mã vạch lần cuối khi bốc lên xe để đảm bảo không giao nhầm hàng sang xe khác.                                          |
___
```mermaid
graph TD
    subgraph Hoạt động Thực tế tại Kho
        A1[1. Nhận hàng - Dỡ hàng xuống bãi] --> B1[2. Cất hàng - Đưa lên kệ chứa]
        B1 --> C1[3. Nhặt hàng - Gom các món hàng lẻ]
        C1 --> D1[4. Đóng gói - Đóng thùng, dán keo]
        D1 --> E1[5. Xuất hàng - Phân loại lên xe tải]
    end

    subgraph WMS Tự động hóa & Tối ưu
        A2[Quét mã vạch, tự động đối chiếu PO] 
        B2[Phân tích thể tích, chỉ định tọa độ kệ trống tối ưu]
        C2[Áp dụng Batch/Wave picking, vẽ lộ trình ngắn nhất]
        D2[Tính toán thể tích để gợi ý thùng, in nhãn vận chuyển]
        E2[Routing tuyến đường, quét đối chiếu lần cuối]
    end

    A1 -. Liên kết dữ liệu .-> A2
    B1 -. Liên kết dữ liệu .-> B2
    C1 -. Liên kết dữ liệu .-> C2
    D1 -. Liên kết dữ liệu .-> D2
    E1 -. Liên kết dữ liệu .-> E2

    %% Màu sắc phân biệt
    classDef physical fill:#fcf4cd,stroke:#333,stroke-width:1px,color:#1a1a1a;
    classDef wms fill:#d4edda,stroke:#28a745,stroke-width:1px,color:#1a1a1a;
    class A1,B1,C1,D1,E1 physical;
    class A2,B2,C2,D2,E2 wms;
```


## 🔗 Liên kết kiến thức
- [[knowledge/w1/07-business-tools/00-index|Mục lục thư mục]]

## ?? Li?n k?t ki?n th?c
- [[knowledge/w1/07-business-tools/00-index|M?c l?c th? m?c]]
