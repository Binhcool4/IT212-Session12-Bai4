# TÀI LIỆU THIẾT KẾ KỊCH BẢN KIỂM THỬ (TEST SPECIFICATION)
## API ĐĂNG KÝ MỞ TÀI KHOẢN TRỰC TUYẾN QUA eKYC (ABC BANK)

---

## 1. Tổng quan API & Ràng buộc Dữ liệu Đầu vào

API đăng ký tài khoản cơ bản (`Basic Account Registration`) tiếp nhận yêu cầu HTTP POST gửi lên từ Client và thực hiện kiểm tra tính hợp lệ của dữ liệu đầu vào thông qua cơ chế JSR-303 (Validation annotations) trước khi tiến hành kiểm tra nghiệp vụ và lưu vào Database.

### Chi tiết các Trường dữ liệu và Ràng buộc (Validation Rules):

| Tên Trường | Kiểu dữ liệu | Bắt buộc | Ràng buộc nghiệp vụ / Định dạng | Thông báo lỗi tương ứng (JSR-303 / Business Logic) |
| :--- | :--- | :--- | :--- | :--- |
| **fullName** | String | Có | Độ dài từ 2 đến 100 ký tự. Không được chứa ký tự rỗng (blank). | - `@NotBlank`: `"Họ và tên không được để trống"`<br>- `@Size`: `"Họ và tên phải từ 2 đến 100 ký tự"` |
| **phone** | String | Có | Định dạng số điện thoại di động Việt Nam.<br>Regex: `^(0\|\+84)[35789][0-9]{8}$` | - `@NotBlank`: `"Số điện thoại không được để trống"`<br>- `@Pattern`: `"Số điện thoại không đúng định dạng tại Việt Nam (VD: 0912345678 hoặc +84912345678)"` |
| **email** | String | Có | Định dạng email tiêu chuẩn (RFC 5322). | - `@NotBlank`: `"Email không được để trống"`<br>- `@Email`: `"Email không đúng định dạng hợp lệ"` |
| **citizenId** | String | Có | Số CCCD/CMND gồm đúng 12 chữ số.<br>Regex: `^[0-9]{12}$` | - `@NotBlank`: `"Số CCCD/CMND không được để trống"`<br>- `@Pattern`: `"Số CCCD/CMND phải bao gồm đúng 12 chữ số"` |

### Cơ chế Xử lý Ngoại lệ (Exception Handling):
1. **Lỗi định dạng đầu vào (Validation Failure):** Spring Boot ném ra ngoại lệ `MethodArgumentNotValidException`. `GlobalExceptionHandler` tiếp nhận và trả về HTTP Status `400 Bad Request` kèm theo cấu trúc JSON:
   ```json
   {
     "timestamp": "2026-07-02T08:34:18.000Z",
     "status": 400,
     "error": "Bad Request",
     "message": "Dữ liệu yêu cầu không hợp lệ. Vui lòng kiểm tra lại thông tin gửi lên.",
     "details": {
       "fieldName1": "message1",
       "fieldName2": "message2"
     }
   }
   ```
2. **Lỗi nghiệp vụ trùng lặp (Business Logic Duplication):** Tầng Service ném ra `IllegalArgumentException` khi phát hiện dữ liệu đã tồn tại. `GlobalExceptionHandler` tiếp nhận và trả về HTTP Status `400 Bad Request` kèm cấu trúc JSON:
   ```json
   {
     "timestamp": "2026-07-02T08:34:18.000Z",
     "status": 400,
     "error": "Bad Request",
     "message": "Số CCCD/CMND đã tồn tại trên hệ thống" // hoặc "Số điện thoại đã được đăng ký tài khoản khác"
     "details": null
   }
   ```

---

## 2. Luồng Kiểm thử & Xử lý (Sequence Flow)

Dưới đây là sơ đồ luồng kiểm thử khi một Request đi qua các lớp Validation và Business Logic:

```mermaid
sequenceDiagram
    autonumber
    actor Client as QC / Automation Client
    participant Controller as AccountController
    participant Handler as GlobalExceptionHandler
    participant Service as AccountServiceImpl
    participant Repo as AccountRepository

    Client->>Controller: POST /api/accounts/register (JSON Payload)
    
    rect rgb(230, 245, 255)
        Note over Controller: Giai đoạn 1: JSR-303 Validation Check
        alt Dữ liệu sai cú pháp (Trống, sai email/phone/CCCD)
            Controller-->>Handler: Ném MethodArgumentNotValidException
            Handler-->>Client: HTTP 400 Bad Request (JSON Error & details)
        end
    end

    rect rgb(235, 255, 235)
        Note over Controller, Service: Giai đoạn 2: Business Validation Check
        Controller->>Service: Gọi registerAccount(AccountRequestDTO)
        Service->>Repo: existsByCitizenId(citizenId)
        Repo-->>Service: Trả về true (Đã tồn tại)
        alt Trùng CCCD
            Service-->>Controller: Ném IllegalArgumentException
            Controller-->>Handler: Chuyển tiếp Exception
            Handler-->>Client: HTTP 400 Bad Request ("Số CCCD/CMND đã tồn tại trên hệ thống")
        end
        
        Service->>Repo: existsByPhone(phone)
        Repo-->>Service: Trả về true (Đã tồn tại)
        alt Trùng Số điện thoại
            Service-->>Controller: Ném IllegalArgumentException
            Controller-->>Handler: Chuyển tiếp Exception
            Handler-->>Client: HTTP 400 Bad Request ("Số điện thoại đã được đăng ký tài khoản khác")
        end
    end

    rect rgb(255, 255, 230)
        Note over Service: Giai đoạn 3: Sinh dữ liệu & Lưu trữ
        Service->>Service: Sinh số tài khoản ngẫu nhiên '99xxxxxxxx'
        Service->>Repo: save(Account Entity)
        Repo-->>Service: Trả về Entity đã lưu thành công
        Service-->>Controller: Trả về AccountResponseDTO
        Controller-->>Client: HTTP 201 Created (accountId, accountNumber, status="ACTIVE")
    end
```

---

## 3. Danh sách Test Cases Chi tiết (Test Cases Catalog)

Dưới đây là bảng danh sách Test Cases hoàn chỉnh phục vụ kiểm thử thủ công và tự động hóa API:

| Test Case ID | Phân loại | Trường kiểm thử | Mô tả kịch bản | Dữ liệu đầu vào (fullName, phone, email, citizenId) | Kết quả mong đợi (HTTP Status & Response Message / Exception) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **TC-POS-01** | Positive | Toàn bộ các trường | Đăng ký thành công với dữ liệu hợp lệ đầy đủ (định dạng số điện thoại di động Việt Nam `09...`). | `fullName`: `"Nguyễn Văn A"`<br>`phone`: `"0987654321"`<br>`email`: `"nguyenvana@gmail.com"`<br>`citizenId`: `"012345678901"` | - **HTTP 201 Created**<br>- Body chứa JSON:<br>`accountId`: `<ID_tự_tăng>`<br>`accountNumber`: `99xxxxxxxx` (10 số)<br>`status`: `"ACTIVE"` |
| **TC-POS-02** | Positive | Toàn bộ các trường | Đăng ký thành công với dữ liệu hợp lệ đầy đủ (định dạng số điện thoại bắt đầu bằng `+84...`). | `fullName`: `"Trần Thị B"`<br>`phone`: `"+84356789012"`<br>`email`: `"tranthib@gmail.com"`<br>`citizenId`: `"123456789012"` | - **HTTP 201 Created**<br>- Body tương tự TC-POS-01. |
| **TC-NEG-01** | Negative | fullName | Để trống Họ và tên (`fullName` rỗng). | `fullName`: `""`<br>`phone`: `"0987654321"`<br>`email`: `"nguyenvana@gmail.com"`<br>`citizenId`: `"012345678901"` | - **HTTP 400 Bad Request**<br>- JSON chứa error details:<br>`"fullName": "Họ và tên không được để trống"` |
| **TC-NEG-02** | Negative | phone | Để trống Số điện thoại (`phone` rỗng). | `fullName`: `"Nguyễn Văn A"`<br>`phone`: `""`<br>`email`: `"nguyenvana@gmail.com"`<br>`citizenId`: `"012345678901"` | - **HTTP 400 Bad Request**<br>- JSON chứa error details:<br>`"phone": "Số điện thoại không được để trống"` |
| **TC-NEG-03** | Negative | email | Để trống Email (`email` rỗng). | `fullName`: `"Nguyễn Văn A"`<br>`phone`: `"0987654321"`<br>`email`: `""`<br>`citizenId`: `"012345678901"` | - **HTTP 400 Bad Request**<br>- JSON chứa error details:<br>`"email": "Email không được để trống"` |
| **TC-NEG-04** | Negative | citizenId | Để trống Số CCCD/CMND (`citizenId` rỗng). | `fullName`: `"Nguyễn Văn A"`<br>`phone`: `"0987654321"`<br>`email`: `"nguyenvana@gmail.com"`<br>`citizenId`: `""` | - **HTTP 400 Bad Request**<br>- JSON chứa error details:<br>`"citizenId": "Số CCCD/CMND không được để trống"` |
| **TC-NEG-05** | Negative | email | Địa chỉ email không đúng định dạng (thiếu kí tự `@` và tên miền). | `fullName`: `"Nguyễn Văn A"`<br>`phone`: `"0987654321"`<br>`email`: `"nguyenvana.com"`<br>`citizenId`: `"012345678901"` | - **HTTP 400 Bad Request**<br>- JSON chứa error details:<br>`"email": "Email không đúng định dạng hợp lệ"` |
| **TC-NEG-06** | Negative | phone | Số điện thoại sai định dạng (số điện thoại cố định Hà Nội bắt đầu bằng `024`). | `fullName`: `"Nguyễn Văn A"`<br>`phone`: `"0243234567"`<br>`email`: `"nguyenvana@gmail.com"`<br>`citizenId`: `"012345678901"` | - **HTTP 400 Bad Request**<br>- JSON chứa error details:<br>`"phone": "Số điện thoại không đúng định dạng tại Việt Nam (VD: 0912345678 hoặc +84912345678)"` |
| **TC-NEG-07** | Negative | phone | Số điện thoại sai định dạng (chứa chữ cái không hợp lệ). | `fullName`: `"Nguyễn Văn A"`<br>`phone`: `"098765432a"`<br>`email`: `"nguyenvana@gmail.com"`<br>`citizenId`: `"012345678901"` | - **HTTP 400 Bad Request**<br>- JSON chứa error details:<br>`"phone": "Số điện thoại không đúng định dạng tại Việt Nam (VD: 0912345678 hoặc +84912345678)"` |
| **TC-NEG-08** | Negative | phone | Số điện thoại sai định dạng (chỉ có 9 chữ số). | `fullName`: `"Nguyễn Văn A"`<br>`phone`: `"098765432"`<br>`email`: `"nguyenvana@gmail.com"`<br>`citizenId`: `"012345678901"` | - **HTTP 400 Bad Request**<br>- JSON chứa error details:<br>`"phone": "Số điện thoại không đúng định dạng tại Việt Nam (VD: 0912345678 hoặc +84912345678)"` |
| **TC-NEG-09** | Negative | phone | Số điện thoại quá dài (11 chữ số dạng `09xxxxxxxxxx`). | `fullName`: `"Nguyễn Văn A"`<br>`phone`: `"09876543210"`<br>`email`: `"nguyenvana@gmail.com"`<br>`citizenId`: `"012345678901"` | - **HTTP 400 Bad Request**<br>- JSON chứa error details:<br>`"phone": "Số điện thoại không đúng định dạng tại Việt Nam (VD: 0912345678 hoặc +84912345678)"` |
| **TC-NEG-10** | Negative | citizenId | Số CCCD/CMND sai định dạng (chỉ có 11 chữ số). | `fullName`: `"Nguyễn Văn A"`<br>`phone`: `"0987654321"`<br>`email`: `"nguyenvana@gmail.com"`<br>`citizenId`: `"01234567890"` | - **HTTP 400 Bad Request**<br>- JSON chứa error details:<br>`"citizenId": "Số CCCD/CMND phải bao gồm đúng 12 chữ số"` |
| **TC-NEG-11** | Negative | citizenId | Số CCCD/CMND sai định dạng (có 13 chữ số). | `fullName`: `"Nguyễn Văn A"`<br>`phone`: `"0987654321"`<br>`email`: `"nguyenvana@gmail.com"`<br>`citizenId`: `"0123456789012"` | - **HTTP 400 Bad Request**<br>- JSON chứa error details:<br>`"citizenId": "Số CCCD/CMND phải bao gồm đúng 12 chữ số"` |
| **TC-NEG-12** | Negative | citizenId | Số CCCD/CMND chứa ký tự chữ cái không hợp lệ. | `fullName`: `"Nguyễn Văn A"`<br>`phone`: `"0987654321"`<br>`email`: `"nguyenvana@gmail.com"`<br>`citizenId`: `"01234567890X"` | - **HTTP 400 Bad Request**<br>- JSON chứa error details:<br>`"citizenId": "Số CCCD/CMND phải bao gồm đúng 12 chữ số"` |
| **TC-NEG-13** | Negative | citizenId | Trùng lặp dữ liệu - Số CCCD/CMND đã tồn tại trong Database. | `fullName`: `"Nguyễn Văn A"`<br>`phone`: `"0987654321"`<br>`email`: `"nguyenvana@gmail.com"`<br>`citizenId`: `"012345678901"` (Đã tồn tại trong DB) | - **HTTP 400 Bad Request**<br>- JSON Response message:<br>`"Số CCCD/CMND đã tồn tại trên hệ thống"` |
| **TC-NEG-14** | Negative | phone | Trùng lặp dữ liệu - Số điện thoại đã được đăng ký tài khoản khác trong Database. | `fullName`: `"Nguyễn Văn A"`<br>`phone`: `"0987654321"` (Đã tồn tại trong DB)<br>`email`: `"nguyenvana@gmail.com"`<br>`citizenId`: `"012345678901"` | - **HTTP 400 Bad Request**<br>- JSON Response message:<br>`"Số điện thoại đã được đăng ký tài khoản khác"` |
| **TC-BND-01** | Boundary | fullName | Kiểm tra giới hạn độ dài của `fullName` dưới biên (1 ký tự - Không hợp lệ). | `fullName`: `"A"`<br>`phone`: `"0987654321"`<br>`email`: `"nguyenvana@gmail.com"`<br>`citizenId`: `"012345678901"` | - **HTTP 400 Bad Request**<br>- JSON chứa error details:<br>`"fullName": "Họ và tên phải từ 2 đến 100 ký tự"` |
| **TC-BND-02** | Boundary | fullName | Kiểm tra giới hạn độ dài của `fullName` ngay tại biên dưới (2 ký tự - Hợp lệ). | `fullName`: `"An"`<br>`phone`: `"0987654321"`<br>`email`: `"nguyenvana@gmail.com"`<br>`citizenId`: `"012345678901"` | - **HTTP 201 Created**<br>- Body tương tự TC-POS-01. |
| **TC-BND-03** | Boundary | fullName | Kiểm tra giới hạn độ dài của `fullName` ngay tại biên trên (100 ký tự - Hợp lệ). | `fullName`: `"Nguyễn Trần Hoàng Anh Tuấn ... (độ dài 100 ký tự)"`<br>`phone`: `"0987654321"`<br>`email`: `"nguyenvana@gmail.com"`<br>`citizenId`: `"012345678901"` | - **HTTP 201 Created**<br>- Body tương tự TC-POS-01. |
| **TC-BND-04** | Boundary | fullName | Kiểm tra giới hạn độ dài của `fullName` vượt biên trên (101 ký tự - Không hợp lệ). | `fullName`: `"Nguyễn Trần Hoàng Anh Tuấn ... (độ dài 101 ký tự)"`<br>`phone`: `"0987654321"`<br>`email`: `"nguyenvana@gmail.com"`<br>`citizenId`: `"012345678901"` | - **HTTP 400 Bad Request**<br>- JSON chứa error details:<br>`"fullName": "Họ và tên phải từ 2 đến 100 ký tự"` |

---

## 4. Ghi chú & Best Practices dành cho Automation Testing

1. **JSR-303 Validation Handling:** Do các validation được xử lý tự động ở tầng Controller thông qua `@Valid`, khi viết WebMvcTest (Controller Unit Test), ta cần kiểm tra HTTP Status `400 Bad Request` và xác thực sự hiện diện của key-value lỗi tương ứng trong trường `details` của body trả về.
2. **Business Exception Handling:** Các lỗi nghiệp vụ (trùng lặp SĐT/CCCD) được ném ra từ tầng Service. Khi viết Service Unit Test, ta cần chế nhạo (mock) hành vi của `existsByCitizenId` và `existsByPhone` để trả về `true`, sau đó kiểm tra ngoại lệ `IllegalArgumentException` ném ra có đúng thông điệp lỗi quy định hay không.
3. **Database State Cleanup:** Khi viết integration tests (nếu có), phải đảm bảo dọn dẹp (clean/rollback) database sau mỗi case kiểm thử trùng lặp để tránh ảnh hưởng tới kết quả của các case khác.
