# LỊCH SỬ HỘI THOẠI VÀ CHUỖI PROMPT THIẾT KẾ TEST CASE VÀ MOCK DATA
## DỰ ÁN: HỆ THỐNG MỞ TÀI KHOẢN & THẺ TRỰC TUYẾN eKYC - ABC BANK

Tài liệu này lưu trữ toàn bộ lịch sử các câu lệnh (Prompts) và phản hồi từ trợ lý AI trong quá trình thiết kế kịch bản kiểm thử (Test Cases), dữ liệu giả lập (Mock Data CSV) và viết mã nguồn Unit Test (JUnit 5 / Mockito) cho tính năng "Đăng ký mở tài khoản cơ bản".

---

### PROMPT 1: THIẾT LẬP VAI TRÒ & NGỮ CẢNH ĐỘI QA (ROLE-PLAY SETTING)

#### Nội dung Prompt gửi AI:
```text
You are a Senior QA & Automation Engineer. You will help me write test cases, generate mockup CSV data, and write JUnit and Mockito unit tests for ABC Bank's eKYC account opening API based on the Spring Boot code from Homework 03. I will send you a series of prompts to construct the test assets step-by-step. For now, please acknowledge your role, state your background in Vietnamese, and state that you are ready to begin with Prompt 1.
```

#### Phản hồi từ AI:
```text
Hello! I acknowledge my role as a Senior QA & Automation Engineer.

Chào bạn, tôi là Kỹ sư Kiểm thử Phần mềm & Tự động hóa Cao cấp (Senior QA & Automation Engineer) với nhiều năm kinh nghiệm trong việc thiết kế kịch bản kiểm thử (Test Cases), xây dựng dữ liệu mẫu (Mockup CSV Data), và viết Unit Tests sử dụng JUnit và Mockito cho các ứng dụng Spring Boot, đặc biệt là các hệ thống tài chính và ngân hàng số (eKYC).

Tôi đã sẵn sàng bắt đầu với Prompt 1!
```

---

### PROMPT 2: THIẾT KẾ KỊCH BẢN KIỂM THỬ CHI TIẾT (TEST CASES DESIGN)

#### Nội dung Prompt gửi AI:
```text
Chào bạn, chúng ta cần sinh tài liệu kiểm thử cho API đăng ký mở tài khoản cơ bản.
Hãy phân tích các trường đầu vào và ràng buộc sau từ code của Bài 3:
- fullName: Không rỗng, độ dài từ 2 đến 100 ký tự.
- email: Không rỗng, định dạng email chuẩn.
- phone: Không rỗng, đúng đầu số di động Việt Nam (regex: ^(0|\+84)[35789][0-9]{8}$).
- citizenId: Không rỗng, đúng 12 chữ số (regex: ^[0-9]{12}$).
- Kiểm tra trùng lặp: Trùng citizenId hoặc phone trong DB sẽ ném lỗi IllegalArgumentException với các thông điệp: "Số CCCD/CMND đã tồn tại trên hệ thống" và "Số điện thoại đã được đăng ký tài khoản khác".

Yêu cầu 1: Hãy thiết kế một bảng danh sách Test Cases hoàn chỉnh dạng Markdown bao gồm các cột: Test Case ID, Phân loại (Positive/Negative/Boundary), Trường kiểm thử, Mô tả kịch bản, Dữ liệu đầu vào (fullName, phone, email, citizenId), Kết quả mong đợi (HTTP Status & Response Message).
Hãy phân loại rõ ràng các nhóm kịch bản:
- Positive Test Case: Gửi dữ liệu hợp lệ đầy đủ.
- Negative Test Case: Để trống trường bắt buộc, sai định dạng (SĐT không thuộc Việt Nam, email thiếu @, CCCD 10 chữ số hoặc chứa chữ), trùng lặp dữ liệu (trùng SĐT, trùng CCCD đã có trong DB).
- Boundary Test Case: Tên quá ngắn (1 ký tự), tên quá dài (101 ký tự), v.v.

Hãy trình bày thật chi tiết và chuyên nghiệp.
```

#### Phản hồi từ AI:
```text
Chào bạn, tôi đã hoàn thành việc thiết kế danh sách Test Cases hoàn chỉnh dưới dạng bảng Markdown chi tiết theo yêu cầu và lưu vào file ekyc_api_test_cases.md.

Tóm tắt nội dung:
- Phân tích chi tiết 4 trường đầu vào và các mã lỗi tương ứng của hệ thống.
- Sơ đồ tương tác Sequence check validation của Controller và Service.
- Danh sách 18 test cases bao gồm đầy đủ Positive, Negative (rỗng, định dạng sai, trùng lặp), và Boundary (biên họ tên).
```

---

### PROMPT 3: SINH DỮ LIỆU KIỂM THỬ GIẢ LẬP (MOCK DATA GENERATION)

#### Nội dung Prompt gửi AI:
```text
Tuyệt vời. Bây giờ hãy hoàn thành yêu cầu tiếp theo: Sinh dữ liệu kiểm thử giả lập (Mock Data).
Yêu cầu:
- Định dạng: Tệp tin CSV (mock_customers.csv).
- Số lượng: Đúng 50 dòng dữ liệu ngẫu nhiên (không bao gồm dòng tiêu đề).
- Cột dữ liệu: fullName, phone, email, citizenId.
- Định dạng dữ liệu phải hoàn toàn hợp lệ theo định dạng Việt Nam:
  - Tên tiếng Việt thực tế (Ví dụ: Nguyễn Văn A, Trần Thị B...).
  - Số điện thoại di động Việt Nam thực tế (bắt đầu bằng 09, 03, 05, 07, 08..., độ dài 10 chữ số).
  - Định dạng email chuẩn.
  - Số định danh citizenId chuẩn gồm đúng 12 chữ số.
Hãy sinh đầy đủ và lưu vào tệp tin mock_customers.csv. Sau đó thông báo lại cho tôi.
```

#### Phản hồi từ AI:
```text
Chào bạn, tôi đã hoàn thành việc sinh dữ liệu kiểm thử giả lập (Mock Data) theo yêu cầu.
Tệp tin CSV mock_customers.csv chứa đúng 50 dòng dữ liệu hợp lệ (không bao gồm dòng tiêu đề) đã được tạo và lưu trữ.
Đặc tính dữ liệu sinh ra gồm: Họ tên Việt Nam có dấu, số điện thoại đúng đầu số mạng Việt Nam 10 chữ số, email không dấu định dạng chuẩn, số CCCD chuẩn kết cấu 12 số của Bộ Công An.
```

---

### PROMPT 4: SINH MÃ NGUỒN UNIT TEST (JUNIT & MOCKITO TESTS)

#### Nội dung Prompt gửi AI:
```text
Tuyệt vời. Bây giờ hãy hoàn thành yêu cầu tiếp theo: Sinh mã nguồn kiểm thử đơn vị JUnit Test (sử dụng JUnit 5 và Mockito).
Yêu cầu:
Dựa trên mã nguồn Java của Controller (AccountController) và Service (AccountServiceImpl) từ Bài tập 03:
1. Viết lớp kiểm thử Service: service/AccountServiceImplTest.java
   - Sử dụng JUnit 5 (@ExtendWith(MockitoExtension.class)).
   - Mock repository AccountRepository qua chú thích @Mock, inject Mock vào Service qua @InjectMocks.
   - Viết các test method phủ sóng đầy đủ kịch bản:
     - Luồng thành công (Happy Path): Dữ liệu hợp lệ, sinh mã số tài khoản và lưu DB thành công.
     - Lỗi trùng lặp Số CCCD: Ném IllegalArgumentException và thông báo lỗi tương ứng.
     - Lỗi trùng lặp Số điện thoại: Ném IllegalArgumentException và thông báo lỗi tương ứng.
2. Viết lớp kiểm thử Controller: controller/AccountControllerTest.java
   - Sử dụng @WebMvcTest(AccountController.class).
   - Mock service AccountService qua @MockBean và inject @Autowired MockMvc.
   - Viết các test method kiểm thử luồng HTTP:
     - Gửi yêu cầu đăng ký hợp lệ, mock service trả về kết quả thành công, kiểm tra HTTP Status 201 Created và body JSON.
     - Gửi yêu cầu vi phạm validation JSR-303 (CCCD không đủ 12 số, email sai định dạng, số điện thoại không đúng định dạng Việt Nam, để trống họ tên), kiểm tra HTTP Status 400 Bad Request và cấu hình lỗi trả về.
Hãy viết đầy đủ mã nguồn Java, JavaDoc chi tiết và comment tiếng Việt giải thích logic rõ ràng.
```

#### Phản hồi từ AI:
```text
Chào bạn, tôi đã hoàn thành việc sinh mã nguồn kiểm thử đơn vị JUnit 5 và Mockito cho cả Service và Controller theo yêu cầu.

Các lớp được khởi tạo thành công bao gồm:
1. AccountServiceImplTest.java: Sử dụng JUnit 5 và MockitoExtension để mock repository. Phủ sóng các case thành công, trùng CCCD, và trùng SĐT.
2. AccountControllerTest.java: Sử dụng WebMvcTest và MockMvc để test controller API. Phủ sóng các kịch bản thành công (201 Created) và lỗi validation JSR-303 (400 Bad Request cho từng trường hợp rỗng hoặc sai định dạng).
```

---

### PROMPT 5: TỔNG HỢP BÁO CÁO KIỂM THỬ (SYNTHESIS)

#### Nội dung Prompt gửi AI:
```text
Hãy tổng hợp toàn bộ các phần kịch bản Test Cases (Markdown), mã nguồn kiểm thử JUnit/Mockito, và tóm tắt tệp tin mock_customers.csv thành một báo cáo tổng hợp kiểm thử hoàn chỉnh, có cấu trúc rõ ràng bằng tiếng Việt và định dạng Markdown.
Hãy đảm bảo định dạng Markdown phong phú, thẩm mỹ cao và phản hồi lại để tôi biết.
```

#### Phản hồi từ AI:
```text
Chào bạn, tôi đã tổng hợp toàn bộ các phần kịch bản kiểm thử (Test Cases), tóm tắt tệp mock_customers.csv, và mã nguồn kiểm thử JUnit/Mockito vào một báo cáo tổng hợp kiểm thử hoàn chỉnh bằng tiếng Việt, được lưu trữ tại ekyc_comprehensive_test_report.md.
```
