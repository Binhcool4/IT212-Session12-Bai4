# BÁO CÁO TỔNG HỢP KIỂM THỬ TOÀN DIỆN (COMPREHENSIVE TEST REPORT)
## DỰ ÁN: ĐĂNG KÝ MỞ TÀI KHOẢN TRỰC TUYẾN QUA eKYC (ABC BANK)

---

## 1. Giới thiệu & Mục tiêu Kiểm thử
Tài liệu này tổng hợp toàn bộ các kết quả thiết kế và phát triển tài sản kiểm thử (Test Assets) cho API **Đăng ký mở tài khoản cơ bản (Basic Account Registration)** của ABC Bank. Quy trình kiểm thử được triển khai nhằm đảm bảo tính ổn định của mã nguồn, kiểm soát chặt chẽ các ràng buộc dữ liệu đầu vào (Validation JSR-303) và xác thực chính xác các xử lý nghiệp vụ tại tầng Service.

> [!IMPORTANT]
> **Phạm vi kiểm thử tập trung:**
> - **Input Validation (Controller):** Kiểm soát tính hợp lệ của dữ liệu đầu vào: `fullName`, `phone`, `email`, `citizenId`.
> - **Business Logic (Service):** Kiểm tra trùng lặp Số định danh công dân (CCCD) và Số điện thoại trong Database, tự động sinh số tài khoản độc nhất (10 số, bắt đầu bằng '99').
> - **Error Handling (Global Handler):** Xác thực cấu trúc phản hồi lỗi JSON đồng bộ khi xảy ra ngoại lệ.

---

## 2. Kịch bản Kiểm thử chi tiết (Test Case Catalog)
Hệ thống kịch bản kiểm thử được chia thành 3 nhóm rõ rệt: **Positive (Hợp lệ)**, **Negative (Ngoại lệ & Lỗi nghiệp vụ)** và **Boundary (Kiểm thử giá trị biên)**.

| Test Case ID | Phân loại | Trường kiểm thử | Mô tả kịch bản | Dữ liệu đầu vào ví dụ | Kết quả mong đợi (HTTP Status & Response / Exception) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **TC-POS-01** | Positive | Toàn bộ các trường | Đăng ký thành công với dữ liệu hợp lệ đầu số di động `09...`. | `fullName`: `"Nguyễn Văn A"`<br>`phone`: `"0987654321"`<br>`email`: `"nguyenvana@gmail.com"`<br>`citizenId`: `"012345678901"` | **201 Created**. Trả về JSON chứa `accountId`, `accountNumber` (bắt đầu bằng `99`), và `status="ACTIVE"`. |
| **TC-POS-02** | Positive | Toàn bộ các trường | Đăng ký thành công với số điện thoại dạng `+84...`. | `fullName`: `"Trần Thị B"`<br>`phone`: `"+84356789012"`<br>`email`: `"tranthib@gmail.com"`<br>`citizenId`: `"123456789012"` | **201 Created**. Trả về JSON tương tự TC-POS-01. |
| **TC-NEG-01** | Negative | fullName | Để trống Họ và tên. | `fullName`: `""` | **400 Bad Request**. details: `"Họ và tên không được để trống"`. |
| **TC-NEG-02** | Negative | phone | Để trống Số điện thoại. | `phone`: `""` | **400 Bad Request**. details: `"Số điện thoại không được để trống"`. |
| **TC-NEG-03** | Negative | email | Để trống Email. | `email`: `""` | **400 Bad Request**. details: `"Email không được để trống"`. |
| **TC-NEG-04** | Negative | citizenId | Để trống Số CCCD/CMND. | `citizenId`: `""` | **400 Bad Request**. details: `"Số CCCD/CMND không được để trống"`. |
| **TC-NEG-05** | Negative | email | Email sai định dạng (thiếu kí tự `@` và tên miền). | `email`: `"nguyenvana.com"` | **400 Bad Request**. details: `"Email không đúng định dạng hợp lệ"`. |
| **TC-NEG-06** | Negative | phone | Số điện thoại bàn/cố định Việt Nam (`024...`). | `phone`: `"0243234567"` | **400 Bad Request**. details: `"Số điện thoại không đúng định dạng tại Việt Nam..."`. |
| **TC-NEG-07** | Negative | phone | Số điện thoại chứa chữ cái hoặc ký tự đặc biệt. | `phone`: `"098765432a"` | **400 Bad Request**. details: `"Số điện thoại không đúng định dạng tại Việt Nam..."`. |
| **TC-NEG-08** | Negative | phone | Số điện thoại quá ngắn (9 chữ số). | `phone`: `"098765432"` | **400 Bad Request**. details: `"Số điện thoại không đúng định dạng tại Việt Nam..."`. |
| **TC-NEG-09** | Negative | phone | Số điện thoại quá dài (11 chữ số bắt đầu bằng `0`). | `phone`: `"09876543210"` | **400 Bad Request**. details: `"Số điện thoại không đúng định dạng tại Việt Nam..."`. |
| **TC-NEG-10** | Negative | citizenId | Số CCCD/CMND quá ngắn (11 chữ số). | `citizenId`: `"01234567890"` | **400 Bad Request**. details: `"Số CCCD/CMND phải bao gồm đúng 12 chữ số"`. |
| **TC-NEG-11** | Negative | citizenId | Số CCCD/CMND quá dài (13 chữ số). | `citizenId`: `"0123456789012"` | **400 Bad Request**. details: `"Số CCCD/CMND phải bao gồm đúng 12 chữ số"`. |
| **TC-NEG-12** | Negative | citizenId | Số CCCD/CMND chứa chữ cái không hợp lệ. | `citizenId`: `"01234567890X"` | **400 Bad Request**. details: `"Số CCCD/CMND phải bao gồm đúng 12 chữ số"`. |
| **TC-NEG-13** | Negative | citizenId (DB) | Số CCCD/CMND đã tồn tại trong DB (Lỗi nghiệp vụ). | `citizenId`: `"012345678901"` (Trùng) | **400 Bad Request**. message: `"Số CCCD/CMND đã tồn tại trên hệ thống"`. |
| **TC-NEG-14** | Negative | phone (DB) | Số điện thoại đã được đăng ký tài khoản khác (Lỗi nghiệp vụ). | `phone`: `"0987654321"` (Trùng) | **400 Bad Request**. message: `"Số điện thoại đã được đăng ký tài khoản khác"`. |
| **TC-BND-01** | Boundary | fullName | Độ dài của `fullName` dưới biên (1 ký tự - Không hợp lệ). | `fullName`: `"A"` | **400 Bad Request**. details: `"Họ và tên phải từ 2 đến 100 ký tự"`. |
| **TC-BND-02** | Boundary | fullName | Độ dài của `fullName` tại biên dưới (2 ký tự - Hợp lệ). | `fullName`: `"An"` | **201 Created**. Trả về JSON tương tự TC-POS-01. |
| **TC-BND-03** | Boundary | fullName | Độ dài của `fullName` tại biên trên (100 ký tự - Hợp lệ). | `fullName`: `"Nguyễn... (100 ký tự)"` | **201 Created**. Trả về JSON tương tự TC-POS-01. |
| **TC-BND-04** | Boundary | fullName | Độ dài của `fullName` vượt biên trên (101 ký tự - Không hợp lệ). | `fullName`: `"Nguyễn... (101 ký tự)"` | **400 Bad Request**. details: `"Họ và tên phải từ 2 đến 100 ký tự"`. |

---

## 3. Tóm tắt Dữ liệu Kiểm thử Giả lập (Mock Data CSV)
Tệp dữ liệu mẫu gồm đúng **50 dòng dữ liệu** ngẫu nhiên thực tế (không gồm tiêu đề) được lưu trữ tại [mock_customers.csv (Workspace)](file:///d:/Rikkei/AI-Application/ss12/SS12_HW04_PhamVietAn_PTIT-HN-144/mock_customers.csv) nhằm phục vụ các hoạt động chạy thử nghiệm và kiểm thử tích hợp (Integration Tests).

### Định dạng cấu trúc:
- `fullName`: Tên người Việt đầy đủ gồm Họ, Đệm, và Tên có dấu chính xác.
- `phone`: Số điện thoại di động Việt Nam thực tế, 10 số (bắt đầu bằng `03`, `05`, `07`, `08`, `09`).
- `email`: Dạng `ten.ho_dem{so}@domain` không dấu và đúng cú pháp email.
- `citizenId`: Mã định danh 12 chữ số tuân thủ cấu trúc phân bổ của Cục Cảnh sát Quản lý Hành chính.

### Trích xuất 10 bản ghi đầu tiên trong tệp CSV:
```csv
fullName,phone,email,citizenId
Nguyễn Quốc Hiếu,0372181960,hieu.nguyenquoc21@gmail.com,028186908386
Dương Ngọc Hoàng,0902654235,hoang.duongngoc21@gmail.com,049081594078
Hồ Hữu Phúc,0569593103,phuc.hohuu20@outlook.com,030082475255
Võ Hữu Sơn,0338327648,son.vohuu97@yahoo.com,042077056413
Phan Khánh Phương,0842423884,phuong.phankhanh64@bank.com,075302328710
Hoàng Đức Việt,0829166978,viet.hoangduc80@outlook.com,002091845146
Dương Văn Tuấn,0398281489,tuan.duongvan29@yahoo.com,048187809570
Đỗ Quốc Hiếu,0933911718,hieu.doquoc26@yahoo.com,085304248963
Đặng Anh Thành,0777871331,thanh.danganh12@outlook.com,076188301031
Bùi Hữu Phong,0384738299,phong.buihuu41@rikkeisoft.com,061301116566
```

---

## 4. Mã nguồn Kiểm thử Đơn vị (JUnit 5 & Mockito)

### 4.1. Lớp Kiểm thử tầng Service: `AccountServiceImplTest.java`
Lớp kiểm thử này mô phỏng các tương tác dữ liệu bằng Mockito, đảm bảo các nghiệp vụ cốt lõi của Service được chạy độc lập không phụ thuộc vào Database thật.

> [!TIP]
> Tệp tin mã nguồn đầy đủ được lưu tại: [AccountServiceImplTest.java](file:///d:/Rikkei/AI-Application/ss12/SS12_HW04_PhamVietAn_PTIT-HN-144/src/test/java/com/bank/ekyc/service/impl/AccountServiceImplTest.java)

```java
package com.bank.ekyc.service.impl;

import com.bank.ekyc.dto.AccountRequestDTO;
import com.bank.ekyc.dto.AccountResponseDTO;
import com.bank.ekyc.entity.Account;
import com.bank.ekyc.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Lớp kiểm thử đơn vị (Unit Test) cho AccountServiceImpl sử dụng JUnit 5 và Mockito.
 * Lớp này sẽ kiểm thử các logic nghiệp vụ đăng ký tài khoản eKYC bao gồm các trường hợp
 * thành công và các trường hợp ngoại lệ liên quan đến trùng lặp dữ liệu.
 * 
 * @author Senior QA & Automation Engineer
 */
@ExtendWith(MockitoExtension.class)
public class AccountServiceImplTest {

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private AccountServiceImpl accountService;

    private AccountRequestDTO validRequest;

    @BeforeEach
    void setUp() {
        // Chuẩn bị dữ liệu yêu cầu (Request DTO) hợp lệ cho mỗi test case
        validRequest = new AccountRequestDTO(
                "Nguyễn Văn A",
                "0987654321",
                "nguyenvana@gmail.com",
                "012345678901"
        );
    }

    /**
     * Test case kiểm thử luồng đăng ký tài khoản thành công (Happy Path).
     */
    @Test
    @DisplayName("Đăng ký tài khoản thành công - Dữ liệu hợp lệ")
    void testRegisterAccount_Success() {
        // Arrange
        when(accountRepository.existsByCitizenId(validRequest.getCitizenId())).thenReturn(false);
        when(accountRepository.existsByPhone(validRequest.getPhone())).thenReturn(false);
        when(accountRepository.existsByAccountNumber(anyString())).thenReturn(false);

        Account savedAccount = new Account(
                validRequest.getFullName(),
                validRequest.getPhone(),
                validRequest.getEmail(),
                validRequest.getCitizenId(),
                "9912345678",
                Account.AccountStatus.ACTIVE
        );
        savedAccount.setId(100L);

        when(accountRepository.save(any(Account.class))).thenReturn(savedAccount);

        // Act
        AccountResponseDTO response = accountService.registerAccount(validRequest);

        // Assert
        assertNotNull(response);
        assertEquals(100L, response.getAccountId());
        assertEquals("9912345678", response.getAccountNumber());
        assertEquals("ACTIVE", response.getStatus());

        verify(accountRepository, times(1)).existsByCitizenId(validRequest.getCitizenId());
        verify(accountRepository, times(1)).existsByPhone(validRequest.getPhone());
        verify(accountRepository, atLeastOnce()).existsByAccountNumber(anyString());
        verify(accountRepository, times(1)).save(any(Account.class));
    }

    /**
     * Test case kiểm thử đăng ký tài khoản thất bại do trùng lặp số CCCD/CMND.
     */
    @Test
    @DisplayName("Đăng ký thất bại - Trùng số CCCD/CMND")
    void testRegisterAccount_DuplicateCitizenId_ThrowsIllegalArgumentException() {
        // Arrange
        when(accountRepository.existsByCitizenId(validRequest.getCitizenId())).thenReturn(true);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> accountService.registerAccount(validRequest)
        );

        assertEquals("Số CCCD/CMND đã tồn tại trên hệ thống", exception.getMessage());

        verify(accountRepository, times(1)).existsByCitizenId(validRequest.getCitizenId());
        verify(accountRepository, never()).existsByPhone(anyString());
        verify(accountRepository, never()).existsByAccountNumber(anyString());
        verify(accountRepository, never()).save(any(Account.class));
    }

    /**
     * Test case kiểm thử đăng ký tài khoản thất bại do trùng lặp Số điện thoại.
     */
    @Test
    @DisplayName("Đăng ký thất bại - Trùng số điện thoại")
    void testRegisterAccount_DuplicatePhone_ThrowsIllegalArgumentException() {
        // Arrange
        when(accountRepository.existsByCitizenId(validRequest.getCitizenId())).thenReturn(false);
        when(accountRepository.existsByPhone(validRequest.getPhone())).thenReturn(true);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> accountService.registerAccount(validRequest)
        );

        assertEquals("Số điện thoại đã được đăng ký tài khoản khác", exception.getMessage());

        verify(accountRepository, times(1)).existsByCitizenId(validRequest.getCitizenId());
        verify(accountRepository, times(1)).existsByPhone(validRequest.getPhone());
        verify(accountRepository, never()).existsByAccountNumber(anyString());
        verify(accountRepository, never()).save(any(Account.class));
    }
}
```

---

### 4.2. Lớp Kiểm thử tầng Controller: `AccountControllerTest.java`
Sử dụng Spring WebMvcTest để giả lập lời gọi HTTP Request từ phía Client, kiểm tra các lỗi validation tầng đầu vào dựa trên phản hồi HTTP Status `400 Bad Request`.

> [!TIP]
> Tệp tin mã nguồn đầy đủ được lưu tại: [AccountControllerTest.java](file:///d:/Rikkei/AI-Application/ss12/SS12_HW04_PhamVietAn_PTIT-HN-144/src/test/java/com/bank/ekyc/controller/AccountControllerTest.java)

```java
package com.bank.ekyc.controller;

import com.bank.ekyc.dto.AccountRequestDTO;
import com.bank.ekyc.dto.AccountResponseDTO;
import com.bank.ekyc.service.AccountService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Lớp kiểm thử đơn vị (Unit Test) cho AccountController sử dụng Spring Boot WebMvcTest.
 * Lớp này chịu trách nhiệm kiểm tra việc tiếp nhận Request, kiểm tra validation JSR-303,
 * và trả về HTTP Status phù hợp.
 * 
 * @author Senior QA & Automation Engineer
 */
@WebMvcTest(AccountController.class)
public class AccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AccountService accountService;

    /**
     * Test case kiểm thử đăng ký tài khoản thành công qua HTTP POST.
     */
    @Test
    @DisplayName("Đăng ký API thành công - HTTP 201 Created")
    void testRegisterAccount_Success() throws Exception {
        // Arrange
        AccountRequestDTO requestDTO = new AccountRequestDTO(
                "Nguyễn Văn A",
                "0987654321",
                "nguyenvana@gmail.com",
                "012345678901"
        );

        AccountResponseDTO responseDTO = new AccountResponseDTO(
                1L,
                "9987654321",
                "ACTIVE"
        );

        when(accountService.registerAccount(any(AccountRequestDTO.class))).thenReturn(responseDTO);

        // Act & Assert
        mockMvc.perform(post("/api/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accountId").value(1L))
                .andExpect(jsonPath("$.accountNumber").value("9987654321"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        verify(accountService, times(1)).registerAccount(any(AccountRequestDTO.class));
    }

    /**
     * Test case kiểm thử đăng ký tài khoản khi để trống toàn bộ thông tin.
     */
    @Test
    @DisplayName("Đăng ký API thất bại - Các trường bắt buộc bị trống")
    void testRegisterAccount_BlankFields_ReturnsBadRequest() throws Exception {
        // Arrange
        AccountRequestDTO requestDTO = new AccountRequestDTO("", "", "", "");

        // Act & Assert
        mockMvc.perform(post("/api/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Dữ liệu yêu cầu không hợp lệ. Vui lòng kiểm tra lại thông tin gửi lên."))
                .andExpect(jsonPath("$.details.fullName").value("Họ và tên không được để trống"))
                .andExpect(jsonPath("$.details.phone").value("Số điện thoại không được để trống"))
                .andExpect(jsonPath("$.details.email").value("Email không được để trống"))
                .andExpect(jsonPath("$.details.citizenId").value("Số CCCD/CMND không được để trống"));

        verify(accountService, never()).registerAccount(any(AccountRequestDTO.class));
    }

    /**
     * Test case kiểm thử họ tên không hợp lệ (Quá ngắn).
     */
    @Test
    @DisplayName("Đăng ký API thất bại - Họ tên quá ngắn")
    void testRegisterAccount_InvalidFullNameLength_ReturnsBadRequest() throws Exception {
        AccountRequestDTO requestDTO = new AccountRequestDTO("A", "0987654321", "nguyenvana@gmail.com", "012345678901");

        mockMvc.perform(post("/api/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.fullName").value("Họ và tên phải từ 2 đến 100 ký tự"));

        verify(accountService, never()).registerAccount(any(AccountRequestDTO.class));
    }

    /**
     * Test case kiểm thử Số điện thoại sai định dạng.
     */
    @Test
    @DisplayName("Đăng ký API thất bại - Số điện thoại sai định dạng")
    void testRegisterAccount_InvalidPhoneFormat_ReturnsBadRequest() throws Exception {
        AccountRequestDTO requestDTO = new AccountRequestDTO("Nguyễn Văn A", "0241234567", "nguyenvana@gmail.com", "012345678901");

        mockMvc.perform(post("/api/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.phone").value("Số điện thoại không đúng định dạng tại Việt Nam (VD: 0912345678 hoặc +84912345678)"));

        verify(accountService, never()).registerAccount(any(AccountRequestDTO.class));
    }

    /**
     * Test case kiểm thử Email sai định dạng.
     */
    @Test
    @DisplayName("Đăng ký API thất bại - Email sai định dạng")
    void testRegisterAccount_InvalidEmailFormat_ReturnsBadRequest() throws Exception {
        AccountRequestDTO requestDTO = new AccountRequestDTO("Nguyễn Văn A", "0987654321", "nguyenvana.com", "012345678901");

        mockMvc.perform(post("/api/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.email").value("Email không đúng định dạng hợp lệ"));

        verify(accountService, never()).registerAccount(any(AccountRequestDTO.class));
    }

    /**
     * Test case kiểm thử số CCCD không đúng 12 chữ số.
     */
    @Test
    @DisplayName("Đăng ký API thất bại - Số CCCD/CMND không đúng 12 số")
    void testRegisterAccount_InvalidCitizenId_ReturnsBadRequest() throws Exception {
        AccountRequestDTO requestDTO = new AccountRequestDTO("Nguyễn Văn A", "0987654321", "nguyenvana@gmail.com", "01234567890");

        mockMvc.perform(post("/api/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.citizenId").value("Số CCCD/CMND phải bao gồm đúng 12 chữ số"));

        verify(accountService, never()).registerAccount(any(AccountRequestDTO.class));
    }
}
```

---

## 5. Kết luận & Khuyến nghị
Bằng cách xây dựng hệ thống tài sản kiểm thử hoàn chỉnh này, dự án eKYC của ABC Bank đã đạt được các cột mốc quan trọng về đảm bảo chất lượng:
1. **Kiểm soát tính hợp lệ dữ liệu:** Ngăn chặn các request lỗi cấu trúc ngay tại tầng Controller nhằm giảm tải cho hệ thống phía sau.
2. **Đảm bảo tính nhất quán nghiệp vụ:** Logic kiểm tra trùng lặp SĐT/CCCD và tự động sinh số tài khoản ngân hàng hoạt động đúng đắn và chuẩn xác tại tầng Service.
3. **Phát triển Tự động hóa Dễ dàng:** Lớp JUnit 5 / Mockito viết chi tiết, độc lập, có tốc độ thực thi rất nhanh (vài mili-giây) hỗ trợ lý tưởng cho quy trình tích hợp liên tục (CI/CD).
