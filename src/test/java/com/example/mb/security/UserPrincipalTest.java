package com.example.mb.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Collection;

import static org.junit.jupiter.api.Assertions.*;

class UserPrincipalTest {

    @Test
    void testUserPrincipalAdminAuthorities() {
        Long id = 1L;
        String username = "admin@example.com";
        String password = "secret";
        boolean isAdmin = true;

        UserPrincipal principal = new UserPrincipal(id, username, password, isAdmin);

        assertEquals(id, principal.getId());
        assertEquals(username, principal.getUsername());
        assertEquals(password, principal.getPassword());
        assertTrue(principal.isAdmin());

        Collection<? extends GrantedAuthority> authorities = principal.getAuthorities();
        assertNotNull(authorities);
        assertEquals(1, authorities.size());
        assertTrue(authorities.contains(new SimpleGrantedAuthority("ROLE_ADMIN")));

        assertTrue(principal.isAccountNonExpired());
        assertTrue(principal.isAccountNonLocked());
        assertTrue(principal.isCredentialsNonExpired());
        assertTrue(principal.isEnabled());
    }

    @Test
    void testUserPrincipalUserAuthorities() {
        Long id = 2L;
        String username = "user@example.com";
        String password = "secret";
        boolean isAdmin = false;

        UserPrincipal principal = new UserPrincipal(id, username, password, isAdmin);

        assertEquals(id, principal.getId());
        assertEquals(username, principal.getUsername());
        assertEquals(password, principal.getPassword());
        assertFalse(principal.isAdmin());

        Collection<? extends GrantedAuthority> authorities = principal.getAuthorities();
        assertNotNull(authorities);
        assertEquals(1, authorities.size());
        assertTrue(authorities.contains(new SimpleGrantedAuthority("ROLE_USER")));

        assertTrue(principal.isAccountNonExpired());
        assertTrue(principal.isAccountNonLocked());
        assertTrue(principal.isCredentialsNonExpired());
        assertTrue(principal.isEnabled());
    }
}
