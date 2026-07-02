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
