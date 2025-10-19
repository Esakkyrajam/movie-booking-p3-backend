package com.example.mb.controller;

import com.example.mb.dto.JwtResponse;
import com.example.mb.dto.LoginRequest;
import com.example.mb.dto.RegisterRequest;
import com.example.mb.entity.UserEntity;
import com.example.mb.security.JwtUtils;
import com.example.mb.security.UserPrincipal;
import com.example.mb.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthControllerTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UserService userService;

    @Mock
    private JwtUtils jwtUtils;

    @Mock
    private SecurityContext securityContext;

    @InjectMocks
    private AuthController authController;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
        SecurityContextHolder.setContext(securityContext);
    }

    @Test
    void testRegister_success() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("test@example.com");
        request.setPassword("password");

        UserEntity user = new UserEntity();
        user.setEmail("test@example.com");

        when(userService.register(request)).thenReturn(user);

        ResponseEntity<?> response = authController.register(request);

        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals("User registered successfully", response.getBody());

        verify(userService).register(request);
    }

    @Test
    void testLogin_success() {
        LoginRequest request = new LoginRequest();
        request.setEmail("user@example.com");
        request.setPassword("pass");

        Authentication authentication = mock(Authentication.class);
        UserPrincipal userPrincipal = mock(UserPrincipal.class);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(userPrincipal);
        when(userPrincipal.getId()).thenReturn(42L);
        when(userPrincipal.getUsername()).thenReturn("user@example.com");
        when(userPrincipal.isAdmin()).thenReturn(true);
        when(jwtUtils.generateJwtToken(authentication)).thenReturn("jwt-token");

        doNothing().when(securityContext).setAuthentication(authentication);

        ResponseEntity<?> response = authController.login(request);

        assertEquals(200, response.getStatusCodeValue());
        assertTrue(response.getBody() instanceof JwtResponse);

        JwtResponse jwtResponse = (JwtResponse) response.getBody();
        assertEquals("jwt-token", jwtResponse.getToken());
        assertEquals(42L, jwtResponse.getId());
        assertEquals("user@example.com", jwtResponse.getEmail());
        assertTrue(jwtResponse.isAdmin());

        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(securityContext).setAuthentication(authentication);
        verify(jwtUtils).generateJwtToken(authentication);
        verify(authentication).getPrincipal();
    }
}
