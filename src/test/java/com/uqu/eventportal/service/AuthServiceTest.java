package com.uqu.eventportal.service;

import com.uqu.eventportal.dto.RegisterRequest;
import com.uqu.eventportal.dto.UserResponse;
import com.uqu.eventportal.entity.Role;
import com.uqu.eventportal.entity.User;
import com.uqu.eventportal.exception.BusinessRuleException;
import com.uqu.eventportal.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    @Test
    void registerSuccess_assignsStudentRoleAndHashesPassword() {
        RegisterRequest req = new RegisterRequest("Lana Asim", "lana@uqu.edu.sa", "Password123");

        when(userRepository.existsByEmail("lana@uqu.edu.sa")).thenReturn(false);
        when(passwordEncoder.encode("Password123")).thenReturn("$2a$10$hashedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserResponse res = authService.register(req);

        assertEquals("Lana Asim", res.fullName());
        assertEquals("lana@uqu.edu.sa", res.email());
        assertEquals(Role.STUDENT.name(), res.role());
        verify(passwordEncoder).encode("Password123");
        verify(userRepository).save(argThat(u ->
                u.getRole() == Role.STUDENT && "$2a$10$hashedPassword".equals(u.getPasswordHash())));
    }

    @Test
    void registerDuplicateEmail_throwsBusinessRuleException() {
        RegisterRequest req = new RegisterRequest("Lana Asim", "student@uqu.edu.sa", "Password123");

        when(userRepository.existsByEmail("student@uqu.edu.sa")).thenReturn(true);

        assertThrows(BusinessRuleException.class, () -> authService.register(req));
        verify(userRepository, never()).save(any());
    }
}
