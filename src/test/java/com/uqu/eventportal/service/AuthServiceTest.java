package com.uqu.eventportal.service;

import com.uqu.eventportal.dto.RegisterRequest;
import com.uqu.eventportal.dto.UserResponse;
import com.uqu.eventportal.entity.Role;
import com.uqu.eventportal.entity.User;
import com.uqu.eventportal.exception.BusinessRuleException;
import com.uqu.eventportal.exception.NotFoundException;
import com.uqu.eventportal.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private CurrentUserService currentUserService;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(userRepository, passwordEncoder, currentUserService);
    }

    @Test
    void register_success_createsStudentWithEncodedPassword() {
        RegisterRequest req = new RegisterRequest("Lana Asim", "Lana@UQU.EDU.SA", "Password123");

        when(userRepository.existsByEmail("lana@uqu.edu.sa")).thenReturn(false);
        when(passwordEncoder.encode("Password123")).thenReturn("ENCODED_PASS");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserResponse res = authService.register(req);

        assertNotNull(res);
        assertEquals("Lana Asim", res.fullName());
        assertEquals("lana@uqu.edu.sa", res.email());
        assertEquals("STUDENT", res.role());
        verify(passwordEncoder).encode("Password123");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void register_duplicateEmail_throwsBusinessRuleException() {
        RegisterRequest req = new RegisterRequest("Lana Asim", "student@uqu.edu.sa", "Password123");
        when(userRepository.existsByEmail("student@uqu.edu.sa")).thenReturn(true);

        assertThrows(BusinessRuleException.class, () -> authService.register(req));
        verify(userRepository, never()).save(any());
    }

    @Test
    void register_shortPassword_throwsBusinessRuleException() {
        RegisterRequest req = new RegisterRequest("Lana Asim", "lana@uqu.edu.sa", "123");

        assertThrows(BusinessRuleException.class, () -> authService.register(req));
        verify(userRepository, never()).save(any());
    }

    @Test
    void getCurrentUser_authenticated_returnsUserResponse() {
        User user = new User("Lana Asim", "student@uqu.edu.sa", "ENCODED", Role.STUDENT);
        when(currentUserService.get()).thenReturn(user);

        UserResponse res = authService.getCurrentUser();

        assertEquals("student@uqu.edu.sa", res.email());
        assertEquals("STUDENT", res.role());
    }

    @Test
    void getCurrentUser_unauthenticated_throwsNotFoundException() {
        when(currentUserService.get()).thenThrow(new NotFoundException("Authenticated user not found"));

        assertThrows(NotFoundException.class, () -> authService.getCurrentUser());
    }
}