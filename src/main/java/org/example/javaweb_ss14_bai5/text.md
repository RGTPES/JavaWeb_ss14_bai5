# Phần 1 - Thiết kế kiến trúc hệ thống "Rikkei Flash-Payment"

## 1. Mục tiêu hệ thống

Hệ thống "Rikkei Flash-Payment" cho phép khách hàng thanh toán một đơn hàng gồm nhiều sản phẩm đến từ nhiều Vendor khác nhau trong cùng một giao dịch.

Yêu cầu nghiệp vụ quan trọng:
- Nếu một Vendor xử lý thất bại thì toàn bộ đơn hàng phải rollback
- Không được trừ tiền ví của khách hàng nếu một phần đơn hàng lỗi
- Hệ thống phải có menu console để thao tác liên tục
- Code phải chia lớp rõ ràng: Model, DAO, Service, View/Menu
- Phải xử lý lỗi nhập liệu và dữ liệu bất thường

---

## 2. Các module chính

Hệ thống nên chia thành 4 tầng:

### 2.1. Model
Chứa các entity:
- Wallet
- Vendor
- Product
- Order
- OrderDetail

### 2.2. DAO
Chịu trách nhiệm thao tác với database:
- WalletDAO
- VendorDAO
- ProductDAO
- OrderDAO
- OrderDetailDAO

### 2.3. Service
Chứa logic nghiệp vụ và transaction:
- WalletService
- ProductService
- PaymentService
- ReportService

### 2.4. Console UI / Menu
Chứa giao diện dòng lệnh:
- Main
- ConsoleMenu
- InputHelper

---

## 3. Entity cần thiết và mối quan hệ

### 3.1. Wallet
Thông tin ví điện tử của khách hàng

Thuộc tính:
- id
- customerName
- balance

Vai trò:
- lưu số dư khách hàng
- bị trừ tiền khi thanh toán thành công
- được nạp tiền từ menu

---

### 3.2. Vendor
Thông tin nhà cung cấp

Thuộc tính:
- id
- vendorName
- revenue

Vai trò:
- đại diện cho nhà bán hàng
- nhận doanh thu khi đơn hàng thanh toán thành công

---

### 3.3. Product
Thông tin sản phẩm

Thuộc tính:
- id
- productName
- price
- stock
- status
- vendorId

Vai trò:
- lưu giá bán, tồn kho
- thuộc về một Vendor

Quan hệ:
- Một Vendor có nhiều Product
- Một Product thuộc một Vendor

---

### 3.4. Order
Thông tin đơn hàng tổng

Thuộc tính:
- id
- walletId
- totalAmount
- status
- createdAt

Vai trò:
- đại diện cho giao dịch mua hàng tổng
- chứa nhiều OrderDetail

Quan hệ:
- Một Wallet có nhiều Order
- Một Order có nhiều OrderDetail

---

### 3.5. OrderDetail
Chi tiết từng dòng sản phẩm trong đơn

Thuộc tính:
- id
- orderId
- productId
- vendorId
- quantity
- unitPrice
- amount

Vai trò:
- lưu sản phẩm nào được mua
- mỗi dòng gắn với một vendor cụ thể

Quan hệ:
- Một Order có nhiều OrderDetail
- Một Product có thể xuất hiện ở nhiều OrderDetail

---

## 4. Quan hệ tổng quát giữa các entity

- Wallet 1 - N Order
- Order 1 - N OrderDetail
- Vendor 1 - N Product
- Product 1 - N OrderDetail
- Vendor 1 - N OrderDetail

---

## 5. Data Flow của hệ thống

### 5.1. Luồng từ Menu đến Service

Người dùng thao tác tại Console Menu:
1. Chọn chức năng
2. Nhập dữ liệu
3. Menu gọi Service tương ứng
4. Service gọi DAO để thao tác database
5. Kết quả trả về cho Menu để hiển thị

Ví dụ:
- Người dùng chọn "Thanh toán đơn hàng đa bên"
- Menu nhận danh sách sản phẩm cần mua
- Menu gọi `PaymentService.processMultiVendorPayment(...)`
- PaymentService mở transaction tổng
- PaymentService gọi ProductDAO, WalletDAO, OrderDAO, OrderDetailDAO
- Nếu thành công: commit
- Nếu lỗi: rollback
- Menu in thông báo "Thanh toán thành công" hoặc "Rollback toàn bộ giao dịch"

---

## 6. Cách quản lý Transaction

### 6.1. Transaction tổng
`PaymentService` sẽ quản lý transaction chính cho cả đơn hàng.

Transaction tổng có nhiệm vụ:
- kiểm tra ví
- kiểm tra tồn kho tất cả sản phẩm
- tạo Order
- tạo OrderDetail
- trừ tiền ví
- trừ stock
- cộng doanh thu cho Vendor
- commit nếu tất cả đều thành công
- rollback nếu bất kỳ bước nào lỗi

### 6.2. Transaction Propagation

Có thể áp dụng tư duy:

- `REQUIRED`: dùng cho transaction tổng của toàn đơn hàng
- `REQUIRES_NEW`: dùng cho từng nghiệp vụ phụ độc lập như ghi log thanh toán, ghi lịch sử lỗi, audit

Giải thích:
- Phần thanh toán Vendor A, Vendor B không nên commit riêng nếu bài toán yêu cầu nguyên tử toàn cục
- Nếu Vendor A thành công nhưng Vendor B lỗi thì cả đơn phải rollback
- Vì vậy phần lõi thanh toán nên chạy trong cùng một transaction tổng
- Chỉ những phần phụ trợ như log, lịch sử lỗi, audit mới phù hợp `REQUIRES_NEW`

---

## 7. Kết luận phần kiến trúc

Kiến trúc phù hợp nhất:
- Menu Console gọi Service
- Service quản lý transaction và nghiệp vụ
- DAO truy cập database
- Model đại diện dữ liệu

Thanh toán đa bên phải dùng transaction tổng để đảm bảo:
- hoặc toàn bộ thành công
- hoặc toàn bộ rollback