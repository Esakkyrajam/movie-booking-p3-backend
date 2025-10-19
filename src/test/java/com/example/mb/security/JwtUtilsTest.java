package com.example.mb.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.security.core.Authentication;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JwtUtilsTest {

    @InjectMocks
    private JwtUtils jwtUtils;

    @Mock
    private Authentication authentication;

    @Mock
    private UserPrincipal userPrincipal;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
        // Set a default expiration time (e.g., 1 hour)
        jwtUtils.jwtExpirationMs = 86400000;
    }

    @Test
    void testGenerateJwtToken_andParseUsername() {
        when(authentication.getPrincipal()).thenReturn(userPrincipal);
        when(userPrincipal.getUsername()).thenReturn("user@example.com");

        String token = jwtUtils.generateJwtToken(authentication);
        assertNotNull(token);

        String username = jwtUtils.getUserNameFromJwtToken(token);
        assertEquals("user@example.com", username);
    }

    @Test
    void testValidateJwtToken_validToken() {
        when(authentication.getPrincipal()).thenReturn(userPrincipal);
        when(userPrincipal.getUsername()).thenReturn("user@example.com");

        String token = jwtUtils.generateJwtToken(authentication);
        boolean isValid = jwtUtils.validateJwtToken(token);

        assertTrue(isValid);
    }

    @Test
    void testValidateJwtToken_invalidToken() {
        // A random invalid token string
        String invalidToken = "invalid.token.value";

        boolean isValid = jwtUtils.validateJwtToken(invalidToken);

        assertFalse(isValid);
    }

    @Test
    void testValidateJwtToken_nullOrEmptyToken() {
        assertFalse(jwtUtils.validateJwtToken(null));
        assertFalse(jwtUtils.validateJwtToken(""));
    }
}
