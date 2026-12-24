package mn.fitness.fitnessbackend.membership;

import java.time.LocalDate;

public record CurrentMembershipResponse(
        String memberId,
        String planId,
        String planName,
        Double price,
        Integer durationDays,
        LocalDate startsAt,
        LocalDate expiresAt,
        long remainingDays,
        boolean active) {
}
