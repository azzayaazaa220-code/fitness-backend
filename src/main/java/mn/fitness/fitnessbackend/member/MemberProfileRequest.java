package mn.fitness.fitnessbackend.member;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record MemberProfileRequest(
        @NotBlank(message = "Name is required")
        @Size(max = 100, message = "Name must be at most 100 characters")
        String name,

        @Size(max = 30, message = "Phone must be at most 30 characters")
        @Pattern(
                regexp = "^\\s*$|^[+()0-9 .-]{5,30}$",
                message = "Phone number format is invalid")
        String phone) {
}
