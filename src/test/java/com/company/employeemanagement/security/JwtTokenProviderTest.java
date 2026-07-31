package com.company.employeemanagement.security;

import com.company.employeemanagement.config.JwtConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JwtTokenProviderTest {

    private JwtTokenProvider jwtTokenProvider;

    @BeforeEach
    void setUp() {
        JwtConfig jwtConfig = new JwtConfig();
        jwtConfig.setSecret("dGVzdC1vbmx5LWp3dC1zaWduaW5nLWtleS1mb3ItdW5pdC1hbmQtaW50ZWdyYXRpb24tdGVzdHMtMTIzNDU2Nzg5MA==");
        jwtConfig.setAccessTokenExpirationMs(3600000L);
        jwtConfig.setRefreshTokenExpirationMs(604800000L);

        jwtTokenProvider = new JwtTokenProvider(jwtConfig);
    }

    @Test
    void generateAccessToken_shouldProduceValidToken_withCorrectClaims() {
        String token = jwtTokenProvider.generateAccessToken("jdoe", "ADMIN");

        assertThat(jwtTokenProvider.validateToken(token)).isTrue();
        assertThat(jwtTokenProvider.getUsername(token)).isEqualTo("jdoe");
        assertThat(jwtTokenProvider.getRole(token)).isEqualTo("ADMIN");
        assertThat(jwtTokenProvider.isRefreshToken(token)).isFalse();
    }

    @Test
    void generateRefreshToken_shouldBeMarkedAsRefreshToken() {
        String token = jwtTokenProvider.generateRefreshToken("jdoe", "ADMIN");

        assertThat(jwtTokenProvider.isRefreshToken(token)).isTrue();
    }

    @Test
    void validateToken_shouldReturnFalse_forMalformedToken() {
        assertThat(jwtTokenProvider.validateToken("not-a-valid-jwt")).isFalse();
    }

    @Test
    void validateToken_shouldReturnFalse_forExpiredToken() throws InterruptedException {
        JwtConfig expiringConfig = new JwtConfig();
        expiringConfig.setSecret("dGVzdC1vbmx5LWp3dC1zaWduaW5nLWtleS1mb3ItdW5pdC1hbmQtaW50ZWdyYXRpb24tdGVzdHMtMTIzNDU2Nzg5MA==");
        expiringConfig.setAccessTokenExpirationMs(1L);
        expiringConfig.setRefreshTokenExpirationMs(1L);
        JwtTokenProvider shortLivedProvider = new JwtTokenProvider(expiringConfig);

        String token = shortLivedProvider.generateAccessToken("jdoe", "ADMIN");
        Thread.sleep(50);

        assertThat(shortLivedProvider.validateToken(token)).isFalse();
    }
}
