package mn.fitness.fitnessbackend.auth;

import mn.fitness.fitnessbackend.security.JwtService;
import mn.fitness.fitnessbackend.email.EmailService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class AuthServiceTest {

    private AppUserRepository appUserRepository;
    private PasswordEncoder passwordEncoder;
    private JwtService jwtService;
    private EmailService emailService;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        appUserRepository = mock(AppUserRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        jwtService = mock(JwtService.class);
        emailService = mock(EmailService.class);
        authService = new AuthService(
                appUserRepository,
                passwordEncoder,
                jwtService,
                emailService);
    }

    @Test
    void registerNormalizesEmailHashesPasswordAndForcesUserRole() {
        when(appUserRepository.existsByEmail("member@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("bcrypt-hash");
        when(appUserRepository.save(any(AppUser.class))).thenAnswer(invocation -> {
            AppUser user = invocation.getArgument(0);
            user.setId("507f1f77bcf86cd799439011");
            return user;
        });
        when(jwtService.generateToken(
                eq("507f1f77bcf86cd799439011"),
                eq("member@example.com"),
                eq("USER"))).thenReturn("signed-token");

        AuthResponse response = authService.register(
                " Member ", " MEMBER@Example.com ", "password123");

        assertEquals("507f1f77bcf86cd799439011", response.getId());
        assertEquals("member@example.com", response.getEmail());
        assertEquals("USER", response.getRole());
        assertEquals("signed-token", response.getToken());
        verify(passwordEncoder).encode("password123");
        verify(appUserRepository).save(argThat(user ->
                "bcrypt-hash".equals(user.getPassword())
                        && "USER".equals(user.getRole())));
    }

    @Test
    void registerReturnsConflictWhenUniqueIndexRejectsDuplicateEmail() {
        when(appUserRepository.existsByEmail("member@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("bcrypt-hash");
        when(appUserRepository.save(any(AppUser.class)))
                .thenThrow(new DuplicateKeyException("duplicate"));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> authService.register(
                        "Member", "member@example.com", "password123"));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
    }

    @Test
    void loginRejectsIncorrectPassword() {
        AppUser user = new AppUser(
                "Member", "member@example.com", "bcrypt-hash", "USER");
        user.setId("507f1f77bcf86cd799439011");
        when(appUserRepository.findByEmail("member@example.com"))
                .thenReturn(java.util.Optional.of(user));
        when(passwordEncoder.matches("wrong-password", "bcrypt-hash"))
                .thenReturn(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> authService.login(" MEMBER@example.com ", "wrong-password"));

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
        verifyNoInteractions(jwtService);
    }
}
