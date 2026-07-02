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
