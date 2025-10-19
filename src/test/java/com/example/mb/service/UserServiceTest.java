package com.example.mb.service;

import com.example.mb.dto.RegisterRequest;
import com.example.mb.entity.UserEntity;
import com.example.mb.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testRegister_success_regularUser() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("user@example.com");
        request.setPassword("password");

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("password")).thenReturn("encodedPassword");
        when(userRepository.save(any(UserEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserEntity user = userService.register(request);

        assertEquals("user@example.com", user.getEmail());
        assertEquals("encodedPassword", user.getPassword());
        assertFalse(user.getIsAdmin());

        verify(userRepository).findByEmail("user@example.com");
        verify(passwordEncoder).encode("password");
        verify(userRepository).save(any(UserEntity.class));
    }

    @Test
    void testRegister_success_cinemaAdmin() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("admin@cinema.com");
        request.setPassword("adminpass");

        when(userRepository.findByEmail("admin@cinema.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("adminpass")).thenReturn("encodedAdminPass");
        when(userRepository.save(any(UserEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserEntity user = userService.register(request);

        assertEquals("admin@cinema.com", user.getEmail());
        assertEquals("encodedAdminPass", user.getPassword());
        assertTrue(user.getIsAdmin());

        verify(userRepository).findByEmail("admin@cinema.com");
        verify(passwordEncoder).encode("adminpass");
        verify(userRepository).save(any(UserEntity.class));
    }

    @Test
    void testRegister_emailAlreadyExists_throwsException() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("existing@example.com");
        request.setPassword("pass");

        when(userRepository.findByEmail("existing@example.com")).thenReturn(Optional.of(new UserEntity()));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            userService.register(request);
        });

        assertTrue(ex.getMessage().contains("Email already exists"));
        verify(userRepository).findByEmail("existing@example.com");
        verify(passwordEncoder, never()).encode(anyString());
        verify(userRepository, never()).save(any());
    }

    @Test
    void testFindByEmail_success() {
        UserEntity user = new UserEntity();
        user.setEmail("found@example.com");

        when(userRepository.findByEmail("found@example.com")).thenReturn(Optional.of(user));

        UserEntity result = userService.findByEmail("found@example.com");

        assertNotNull(result);
        assertEquals("found@example.com", result.getEmail());
        verify(userRepository).findByEmail("found@example.com");
    }

    @Test
    void testFindByEmail_userNotFound_throwsException() {
        when(userRepository.findByEmail("missing@example.com")).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            userService.findByEmail("missing@example.com");
        });

        assertTrue(ex.getMessage().contains("User not found"));
        verify(userRepository).findByEmail("missing@example.com");
    }
}
