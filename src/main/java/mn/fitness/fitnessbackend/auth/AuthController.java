
package mn.fitness.fitnessbackend.auth;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // Бүртгүүлэх
    @PostMapping("/register")
    public AuthResponse register(
            @RequestBody Map<String, String> request
    ) {
        return authService.register(
                request.get("name"),
                request.get("email"),
                request.get("password")
        );
    }

    // Нэвтрэх
    @PostMapping("/login")
    public AuthResponse login(
            @RequestBody Map<String, String> request
    ) {
        return authService.login(
                request.get("email"),
                request.get("password")
        );
    }

    // Нууц үг сэргээх код авах
    @PostMapping("/forgot-password")
    public Map<String, String> forgotPassword(
            @RequestBody Map<String, String> request
    ) {
        String message = authService.forgotPassword(
                request.get("email")
        );

        return Map.of("message", message);
    }

    // Шинэ нууц үг тохируулах
    @PostMapping("/reset-password")
    public Map<String, String> resetPassword(
            @RequestBody Map<String, String> request
    ) {
        String message = authService.resetPassword(
                request.get("email"),
                request.get("code"),
                request.get("newPassword")
        );

        return Map.of("message", message);
    }
}
