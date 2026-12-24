package mn.fitness.fitnessbackend.news;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record NewsRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 200, message = "Title must be at most 200 characters")
        String title,

        @NotBlank(message = "Summary is required")
        @Size(max = 500, message = "Summary must be at most 500 characters")
        String summary,

        @NotBlank(message = "Content is required")
        @Size(max = 10000, message = "Content must be at most 10000 characters")
        String content,

        @NotBlank(message = "Category is required")
        @Pattern(
                regexp = "^(WORKOUT|NUTRITION|HEALTH|FITNESS_TIPS|CLUB_NEWS)$",
                message = "Invalid news category")
        String category,

        @Size(max = 2048, message = "Image URL must be at most 2048 characters")
        String imageUrl,

        Boolean active
) {
}
