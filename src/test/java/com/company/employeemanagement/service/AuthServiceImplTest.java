package com.company.employeemanagement.service;

import com.company.employeemanagement.dto.AuthResponseDTO;
import com.company.employeemanagement.dto.LoginRequestDTO;
import com.company.employeemanagement.dto.RefreshTokenRequestDTO;
import com.company.employeemanagement.dto.RegisterRequestDTO;
import com.company.employeemanagement.entity.Role;
import com.company.employeemanagement.entity.User;
import com.company.employeemanagement.exception.DuplicateResourceException;
import com.company.employeemanagement.exception.InvalidCredentialsException;
import com.company.employeemanagement.repository.UserRepository;
import com.company.employeemanagement.security.JwtTokenProvider;
import com.company.employeemanagement.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @InjectMocks
    private AuthServiceImpl authService;

    private User user;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L)
                .username("jdoe")
                .password("encoded-password")
                .email("jdoe@company.com")
                .role(Role.EMPLOYEE)
                .enabled(true)
                .build();
    }

    @Test
    void register_shouldCreateUserWithEmployeeRole_whenUsernameAndEmailAreUnique() {
        RegisterRequestDTO request = new RegisterRequestDTO("jdoe", "password123", "jdoe@company.com");

        when(userRepository.existsByUsername("jdoe")).thenReturn(false);
        when(userRepository.existsByEmail("jdoe@company.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encoded-password");
        when(jwtTokenProvider.generateAccessToken("jdoe", "EMPLOYEE")).thenReturn("access-token");
        when(jwtTokenProvider.generateRefreshToken("jdoe", "EMPLOYEE")).thenReturn("refresh-token");
        when(jwtTokenProvider.getAccessTokenExpirationMs()).thenReturn(3600000L);

        AuthResponseDTO response = authService.register(request);

        assertThat(response.getAccessToken()).isEqualTo("access-token");
        assertThat(response.getRole()).isEqualTo("EMPLOYEE");
        verify(userRepository).save(argThat(u -> u.getRole() == Role.EMPLOYEE));
    }

    @Test
    void register_shouldThrow_whenUsernameAlreadyTaken() {
        RegisterRequestDTO request = new RegisterRequestDTO("jdoe", "password123", "jdoe@company.com");
        when(userRepository.existsByUsername("jdoe")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(DuplicateResourceException.class);

        verify(userRepository, never()).save(any());
    }

    @Test
    void login_shouldReturnTokens_whenCredentialsAreValid() {
        LoginRequestDTO request = new LoginRequestDTO("jdoe", "password123");
        when(userRepository.findByUsername("jdoe")).thenReturn(Optional.of(user));
        when(jwtTokenProvider.generateAccessToken("jdoe", "EMPLOYEE")).thenReturn("access-token");
        when(jwtTokenProvider.generateRefreshToken("jdoe", "EMPLOYEE")).thenReturn("refresh-token");
        when(jwtTokenProvider.getAccessTokenExpirationMs()).thenReturn(3600000L);

        AuthResponseDTO response = authService.login(request);

        assertThat(response.getAccessToken()).isEqualTo("access-token");
        assertThat(response.getUsername()).isEqualTo("jdoe");
        verify(authenticationManager).authenticate(any());
    }

    @Test
    void refreshToken_shouldIssueNewTokens_whenRefreshTokenIsValid() {
        RefreshTokenRequestDTO request = new RefreshTokenRequestDTO("valid-refresh-token");
        when(jwtTokenProvider.validateToken("valid-refresh-token")).thenReturn(true);
        when(jwtTokenProvider.isRefreshToken("valid-refresh-token")).thenReturn(true);
        when(jwtTokenProvider.getUsername("valid-refresh-token")).thenReturn("jdoe");
        when(userRepository.findByUsername("jdoe")).thenReturn(Optional.of(user));
        when(jwtTokenProvider.generateAccessToken("jdoe", "EMPLOYEE")).thenReturn("new-access-token");
        when(jwtTokenProvider.generateRefreshToken("jdoe", "EMPLOYEE")).thenReturn("new-refresh-token");
        when(jwtTokenProvider.getAccessTokenExpirationMs()).thenReturn(3600000L);

        AuthResponseDTO response = authService.refreshToken(request);

        assertThat(response.getAccessToken()).isEqualTo("new-access-token");
    }

    @Test
    void refreshToken_shouldThrow_whenTokenIsInvalid() {
        RefreshTokenRequestDTO request = new RefreshTokenRequestDTO("bad-token");
        when(jwtTokenProvider.validateToken("bad-token")).thenReturn(false);

        assertThatThrownBy(() -> authService.refreshToken(request))
                .isInstanceOf(InvalidCredentialsException.class);
    }
}
