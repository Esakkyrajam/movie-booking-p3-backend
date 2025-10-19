package com.example.mb.security;

import com.example.mb.entity.UserEntity;
import com.example.mb.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserDetailsServiceImplTest {

    @Mock
    private UserRepository userRepository;

    private UserDetailsServiceImpl userDetailsService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
        userDetailsService = new UserDetailsServiceImpl();
        userDetailsService.userRepository = userRepository; // direct injection
    }

    @Test
    void testLoadUserByUsername_found() {
        String email = "test@example.com";
        UserEntity userEntity = new UserEntity();
        userEntity.setId(42L);
        userEntity.setEmail(email);
        userEntity.setPassword("encodedPass");
        userEntity.setIsAdmin(true);

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(userEntity));

        UserDetails userDetails = userDetailsService.loadUserByUsername(email);

        assertNotNull(userDetails);
        assertEquals(email, userDetails.getUsername());
        assertEquals("encodedPass", userDetails.getPassword());
        assertTrue(userDetails instanceof UserPrincipal);

        UserPrincipal principal = (UserPrincipal) userDetails;
        assertEquals(42L, principal.getId());
        assertTrue(principal.isAdmin());

        verify(userRepository).findByEmail(email);
    }

    @Test
    void testLoadUserByUsername_notFound() {
        String email = "missing@example.com";

        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());

        UsernameNotFoundException exception = assertThrows(UsernameNotFoundException.class, () ->
                userDetailsService.loadUserByUsername(email)
        );

        assertTrue(exception.getMessage().contains("User not found with email"));
        verify(userRepository).findByEmail(email);
    }
}
