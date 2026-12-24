package mn.fitness.fitnessbackend.member;

import java.time.LocalDate;

public record MemberProfileResponse(
        String id,
        String name,
        String phone,
        String email,
        String role,
        LocalDate createdAt) {
}
