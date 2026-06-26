package com.apitester.service;

import com.apitester.dto.request.LoginRequest;
import com.apitester.dto.request.RegisterRequest;
import com.apitester.dto.response.AuthResponse;
import com.apitester.entity.User;
import com.apitester.exception.ValidationException;
import com.apitester.repository.UserRepository;
import com.apitester.security.JwtService;
import com.apitester.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link AuthServiceImpl}.
 *
 * <p>Covers login (success, user-not-found, wrong-password) and
 * registration (success, duplicate username, duplicate email) scenarios.</p>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService Tests")
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthServiceImpl authService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setPasswordHash("$2a$10$encodedHash");
        testUser.setEmail("test@apitester.com");
        testUser.setAvatarUrl(null);
        testUser.setRole("USER");
        testUser.setCreatedAt(LocalDateTime.now());
    }

    // ──────────────────────────────────────────────────────────
    // LOGIN TESTS
    // ──────────────────────────────────────────────────────────

    @Nested
    @DisplayName("Login")
    class LoginTests {

        @Test
        @DisplayName("Should return AuthResponse with JWT when credentials are valid")
        void testLoginSuccess() {
            // Arrange
            LoginRequest request = new LoginRequest();
            request.setUsername("testuser");
            request.setPassword("correctPassword");

            when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
            when(passwordEncoder.matches("correctPassword", testUser.getPasswordHash())).thenReturn(true);
            when(jwtService.generateToken(anyString())).thenReturn("mocked-jwt-token");

            // Act
            AuthResponse response = authService.login(request);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.getToken()).isEqualTo("mocked-jwt-token");
            assertThat(response.getUsername()).isEqualTo("testuser");
            assertThat(response.getEmail()).isEqualTo("test@apitester.com");

            verify(userRepository).findByUsername("testuser");
            verify(passwordEncoder).matches("correctPassword", testUser.getPasswordHash());
            verify(jwtService).generateToken("testuser");
        }

        @Test
        @DisplayName("Should throw exception when user is not found")
        void testLoginFailure_UserNotFound() {
            // Arrange
            LoginRequest request = new LoginRequest();
            request.setUsername("nonexistent");
            request.setPassword("anyPassword");

            when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> authService.login(request))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("Invalid username or password");

            verify(userRepository).findByUsername("nonexistent");
            verify(passwordEncoder, never()).matches(anyString(), anyString());
            verify(jwtService, never()).generateToken(anyString());
        }

        @Test
        @DisplayName("Should throw exception when password does not match")
        void testLoginFailure_WrongPassword() {
            // Arrange
            LoginRequest request = new LoginRequest();
            request.setUsername("testuser");
            request.setPassword("wrongPassword");

            when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
            when(passwordEncoder.matches("wrongPassword", testUser.getPasswordHash())).thenReturn(false);

            // Act & Assert
            assertThatThrownBy(() -> authService.login(request))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("Invalid username or password");

            verify(userRepository).findByUsername("testuser");
            verify(passwordEncoder).matches("wrongPassword", testUser.getPasswordHash());
            verify(jwtService, never()).generateToken(anyString());
        }
    }

    // ──────────────────────────────────────────────────────────
    // REGISTRATION TESTS
    // ──────────────────────────────────────────────────────────

    @Nested
    @DisplayName("Registration")
    class RegistrationTests {

        @Test
        @DisplayName("Should create user and return AuthResponse on valid registration")
        void testRegisterSuccess() {
            // Arrange
            RegisterRequest request = new RegisterRequest();
            request.setUsername("newuser");
            request.setPassword("securePassword123");
            request.setEmail("newuser@apitester.com");

            when(userRepository.existsByUsername("newuser")).thenReturn(false);
            when(userRepository.existsByEmail("newuser@apitester.com")).thenReturn(false);
            when(passwordEncoder.encode("securePassword123")).thenReturn("$2a$10$encodedNewHash");
            when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
                User saved = invocation.getArgument(0);
                saved.setId(2L);
                return saved;
            });
            when(jwtService.generateToken("newuser")).thenReturn("new-user-jwt-token");

            // Act
            AuthResponse response = authService.register(request);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.getToken()).isEqualTo("new-user-jwt-token");
            assertThat(response.getUsername()).isEqualTo("newuser");
            assertThat(response.getEmail()).isEqualTo("newuser@apitester.com");

            // Verify the user entity was saved with correct fields
            ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
            verify(userRepository).save(userCaptor.capture());

            User capturedUser = userCaptor.getValue();
            assertThat(capturedUser.getUsername()).isEqualTo("newuser");
            assertThat(capturedUser.getPasswordHash()).isEqualTo("$2a$10$encodedNewHash");
            assertThat(capturedUser.getEmail()).isEqualTo("newuser@apitester.com");
            assertThat(capturedUser.getRole()).isEqualTo("USER");
            // Note: createdAt is set by @PrePersist, which doesn't run in unit tests

            verify(userRepository).existsByUsername("newuser");
            verify(userRepository).existsByEmail("newuser@apitester.com");
            verify(passwordEncoder).encode("securePassword123");
            verify(jwtService).generateToken("newuser");
        }

        @Test
        @DisplayName("Should throw ValidationException when username already exists")
        void testRegisterFailure_UsernameExists() {
            // Arrange
            RegisterRequest request = new RegisterRequest();
            request.setUsername("existinguser");
            request.setPassword("password123");
            request.setEmail("new@apitester.com");

            when(userRepository.existsByUsername("existinguser")).thenReturn(true);

            // Act & Assert
            assertThatThrownBy(() -> authService.register(request))
                    .isInstanceOf(ValidationException.class)
                    .hasMessageContaining("Username already exists");

            verify(userRepository).existsByUsername("existinguser");
            verify(userRepository, never()).save(any(User.class));
            verify(jwtService, never()).generateToken(anyString());
        }

        @Test
        @DisplayName("Should throw ValidationException when email already exists")
        void testRegisterFailure_EmailExists() {
            // Arrange
            RegisterRequest request = new RegisterRequest();
            request.setUsername("newuser");
            request.setPassword("password123");
            request.setEmail("existing@apitester.com");

            when(userRepository.existsByUsername("newuser")).thenReturn(false);
            when(userRepository.existsByEmail("existing@apitester.com")).thenReturn(true);

            // Act & Assert
            assertThatThrownBy(() -> authService.register(request))
                    .isInstanceOf(ValidationException.class)
                    .hasMessageContaining("Email already exists");

            verify(userRepository).existsByUsername("newuser");
            verify(userRepository).existsByEmail("existing@apitester.com");
            verify(userRepository, never()).save(any(User.class));
            verify(jwtService, never()).generateToken(anyString());
        }
    }
}
