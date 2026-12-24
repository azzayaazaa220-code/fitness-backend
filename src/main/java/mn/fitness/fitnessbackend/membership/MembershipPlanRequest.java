package mn.fitness.fitnessbackend.membership;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record MembershipPlanRequest(
        @NotBlank(message = "Name is required")
        @Size(max = 100, message = "Name must be at most 100 characters")
        String name,

        @NotNull(message = "Price is required")
        @Positive(message = "Price must be greater than zero")
        Double price,

        @NotNull(message = "Duration in days is required")
        @Positive(message = "Duration in days must be greater than zero")
        Integer durationDays,

        @Size(max = 2000, message = "Description must be at most 2000 characters")
        String description,

        Boolean active
) {
}
