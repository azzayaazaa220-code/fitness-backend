
package mn.fitness.fitnessbackend.auth;

import mn.fitness.fitnessbackend.email.EmailService;
import mn.fitness.fitnessbackend.security.JwtService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Locale;

@Service
public class AuthService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final EmailService emailService;

    @Value("${app.password-reset.expiration-minutes:10}")
    private long resetExpirationMinutes;

    private final SecureRandom secureRandom = new SecureRandom();

    public AuthService(
            AppUserRepository appUserRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            EmailService emailService
    ) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.emailService = emailService;
    }

    // =========================
    // REGISTER
    // =========================

    public AuthResponse register(
            String name,
            String email,
            String password
    ) {
        name = name == null ? "" : name.trim();

        email = email == null
                ? ""
                : email.trim().toLowerCase(Locale.ROOT);

        if (name.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Нэрээ оруулна уу"
            );
        }

        if (email.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Имэйлээ оруулна уу"
            );
        }

        if (!email.matches(
                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"
        )) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Имэйл хаяг буруу байна"
            );
        }

        if (password == null || password.length() < 6) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Нууц үг хамгийн багадаа 6 тэмдэгт байна"
            );
        }

        if (appUserRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Энэ имэйл бүртгэлтэй байна"
            );
        }

        AppUser user = new AppUser();

        user.setName(name);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole("USER");
        user.prepareForSave();

        AppUser savedUser;

        try {
            savedUser = appUserRepository.save(user);
        } catch (DuplicateKeyException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Энэ имэйл бүртгэлтэй байна"
            );
        }

        String token = jwtService.generateToken(
                savedUser.getId(),
                savedUser.getEmail(),
                savedUser.getRole()
        );

        return new AuthResponse(
                "Бүртгэл амжилттай үүслээ",
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                savedUser.getRole(),
                token
        );
    }

    // =========================
    // LOGIN
    // =========================

    public AuthResponse login(
            String email,
            String password
    ) {
        email = email == null
                ? ""
                : email.trim().toLowerCase(Locale.ROOT);

        if (email.isBlank()
                || password == null
                || password.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Имэйл болон нууц үгээ оруулна уу"
            );
        }

        AppUser user = appUserRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "Имэйл эсвэл нууц үг буруу байна"
                        )
                );

        boolean passwordMatches = passwordEncoder.matches(
                password,
                user.getPassword()
        );

        if (!passwordMatches) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Имэйл эсвэл нууц үг буруу байна"
            );
        }

        String token = jwtService.generateToken(
                user.getId(),
                user.getEmail(),
                user.getRole()
        );

        return new AuthResponse(
                "Нэвтрэх амжилттай",
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                token
        );
    }

    // =========================
    // FORGOT PASSWORD
    // =========================

    public String forgotPassword(String email) {

        email = email == null
                ? ""
                : email.trim().toLowerCase(Locale.ROOT);

        if (email.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Имэйлээ оруулна уу"
            );
        }

        AppUser user = appUserRepository
                .findByEmail(email)
                .orElse(null);

        // Имэйл бүртгэлтэй эсэхийг гаднаас мэдэх боломжгүй.
        if (user == null) {
            return "Хэрэв бүртгэлтэй бол сэргээх код имэйлээр илгээгдэнэ.";
        }

        // 6 оронтой санамсаргүй код үүсгэнэ.
        String code = String.format(
                "%06d",
                secureRandom.nextInt(1_000_000)
        );

        // Кодыг hash хэлбэрээр хадгална.
        user.setPasswordResetCodeHash(
                passwordEncoder.encode(code)
        );

        // 10 минутын хугацаа тохируулна.
        user.setPasswordResetExpiresAt(
                LocalDateTime.now().plusMinutes(resetExpirationMinutes)
        );

        appUserRepository.save(user);

        // Gmail рүү код илгээнэ.
        emailService.sendPasswordResetCode(
                user.getEmail(),
                code
        );

        return "Хэрэв бүртгэлтэй бол сэргээх код имэйлээр илгээгдэнэ.";
    }

    // =========================
    // RESET PASSWORD
    // =========================

    public String resetPassword(
            String email,
            String code,
            String newPassword
    ) {
        email = email == null
                ? ""
                : email.trim().toLowerCase(Locale.ROOT);

        if (email.isBlank()
                || code == null
                || newPassword == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Мэдээллээ бүрэн оруулна уу"
            );
        }

        if (!code.matches("\\d{6}")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Баталгаажуулах код буруу байна"
            );
        }

        if (newPassword.length() < 6) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Нууц үг хамгийн багадаа 6 тэмдэгт байна"
            );
        }

        AppUser user = appUserRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.BAD_REQUEST,
                                "Код буруу эсвэл хугацаа дууссан байна"
                        )
                );

        if (user.getPasswordResetCodeHash() == null
                || user.getPasswordResetExpiresAt() == null
                || user.getPasswordResetExpiresAt().isBefore(LocalDateTime.now())
                || !passwordEncoder.matches(
                code,
                user.getPasswordResetCodeHash()
        )) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Код буруу эсвэл хугацаа дууссан байна"
            );
        }

        // Шинэ нууц үгийг BCrypt-ээр hash хийнэ.
        user.setPassword(passwordEncoder.encode(newPassword));

        // Ашигласан кодыг хүчингүй болгоно.
        user.setPasswordResetCodeHash(null);
        user.setPasswordResetExpiresAt(null);

        appUserRepository.save(user);

        return "Нууц үг амжилттай шинэчлэгдлээ.";
    }
}
