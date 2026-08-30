package com.example.booking.security;

import com.example.booking.entity.*;
import com.example.booking.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SecurityContextTest {

    @Test
    void loadsUserWithRole() {

        UserRepository repo = mock(UserRepository.class);

        when(repo.findByUsername("admin"))
                .thenReturn(
                        Optional.of(
                                new AppUser(
                                        "admin",
                                        "hash",
                                        Role.ADMIN
                                )
                        )
                );

        var s = new CustomUserDetailsService(repo);

        var u = s.loadUserByUsername("admin");

        assertTrue(
                u.getAuthorities()
                        .stream()
                        .anyMatch(
                                a -> a.getAuthority()
                                        .equals("ROLE_ADMIN")
                        )
        );
    }

    @Test
    void unknownUserFails() {

        UserRepository repo = mock(UserRepository.class);

        when(repo.findByUsername("x"))
                .thenReturn(Optional.empty());

        assertThrows(
                UsernameNotFoundException.class,
                () -> new CustomUserDetailsService(repo)
                        .loadUserByUsername("x")
        );
    }
}