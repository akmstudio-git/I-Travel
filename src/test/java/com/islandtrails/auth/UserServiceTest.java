package com.islandtrails.auth;

import com.islandtrails.auth.entity.User;
import com.islandtrails.auth.entity.UserRole;
import com.islandtrails.auth.entity.UserStatus;
import com.islandtrails.auth.repository.UserRepository;
import com.islandtrails.auth.service.AuthService;
import com.islandtrails.auth.service.AuditService;
import com.islandtrails.auth.service.UserService;
import com.islandtrails.common.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Spy
    private AuthService authService = new AuthService();
    @Mock
    private AuditService auditService;

    @InjectMocks
    private UserService userService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User("user@example.com", "Test User", "hashedPassword", UserRole.CUSTOMER, UserStatus.ACTIVE);
        user.setId(1L);
    }

    @Test
    @DisplayName("Password strength validation rejects weak passwords")
    void testPasswordStrengthValidation() {
        assertFalse(authService.isPasswordValid("simple"));
        assertFalse(authService.isPasswordValid("alllowercase123!")); // Missing uppercase
        assertFalse(authService.isPasswordValid("NoNumbersHere!")); // Missing number
        assertFalse(authService.isPasswordValid("NoSpecialChar123")); // Missing special character
        assertFalse(authService.isPasswordValid("Sh1!")); // Too short (< 8 chars)
        assertTrue(authService.isPasswordValid("ValidPass123!"));
    }

    @Test
    @DisplayName("Failed login increments counter and locks account after 5 attempts")
    void testFailedLogin_LockoutPolicy() {
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        user.setFailedLoginAttempts(4);
        userService.recordFailedLogin("user@example.com");

        assertEquals(5, user.getFailedLoginAttempts());
        assertNotNull(user.getLockedUntil());
        assertTrue(user.isAccountLocked(), "Account must be locked after 5 failed login attempts");
    }

    @Test
    @DisplayName("Successful login resets failed login attempts counter and clears lock")
    void testSuccessfulLogin_ResetsCounter() {
        user.setFailedLoginAttempts(4);
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));

        userService.recordSuccessfulLogin("user@example.com", "127.0.0.1");

        assertEquals(0, user.getFailedLoginAttempts());
        assertNull(user.getLockedUntil());
        assertNotNull(user.getLastLoginAt());
        verify(userRepository, times(1)).save(user);
    }

    @Test
    @DisplayName("Soft-deactivating account sets status to DEACTIVATED and records deactivation timestamp")
    void testDeactivateUser_SoftDelete() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User deactivated = userService.deactivateUser(1L, 99L, "admin@islandtrails.lk", "127.0.0.1");

        assertEquals(UserStatus.DEACTIVATED, deactivated.getStatus());
        assertNotNull(deactivated.getDeactivatedAt());
    }
}
