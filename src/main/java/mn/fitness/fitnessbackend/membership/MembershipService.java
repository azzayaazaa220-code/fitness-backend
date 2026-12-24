package mn.fitness.fitnessbackend.membership;

import mn.fitness.fitnessbackend.member.Member;
import mn.fitness.fitnessbackend.member.MemberService;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class MembershipService {

    private final MembershipRepository membershipRepository;
    private final MemberService memberService;

    public MembershipService(
            MembershipRepository membershipRepository,
            MemberService memberService) {
        this.membershipRepository = membershipRepository;
        this.memberService = memberService;
    }

    public CurrentMembershipResponse getCurrentMembership(String email) {
        Member member = memberService.getOrCreateMemberByEmail(email);
        LocalDate expiresAt = member.getMembershipExpiresAt();
        LocalDate startsAt = member.getMembershipStartedAt();
        if (startsAt == null && member.getMembershipPlanId() != null) {
            startsAt = member.getJoinDate();
        }
        Membership plan = findCurrentPlan(member);
        long remainingDays = expiresAt == null
                ? 0
                : Math.max(0, ChronoUnit.DAYS.between(LocalDate.now(), expiresAt));
        return new CurrentMembershipResponse(
                member.getId(),
                plan == null ? member.getMembershipPlanId() : plan.getId(),
                plan == null ? member.getPlan() : plan.getName(),
                plan == null ? null : plan.getPrice(),
                plan == null ? null : plan.getDurationDays(),
                startsAt,
                expiresAt,
                remainingDays,
                member.getMembershipPlanId() != null
                        && expiresAt != null
                        && !expiresAt.isBefore(LocalDate.now()));
    }

    private Membership findCurrentPlan(Member member) {
        if (member.getMembershipPlanId() != null) {
            Membership byId = membershipRepository
                    .findById(member.getMembershipPlanId())
                    .orElse(null);
            if (byId != null) {
                return byId;
            }
        }
        if (member.getPlan() == null || member.getPlan().isBlank()) {
            return null;
        }
        return membershipRepository.findByNameIgnoreCase(member.getPlan())
                .orElse(null);
    }

    // Бүх багц харах
    public List<Membership> getAllMemberships() {
        return membershipRepository.findAll();
    }

    public List<Membership> getActiveMemberships() {
        return membershipRepository.findByStatusIgnoreCase("Active");
    }

    public Membership getMembershipById(String id, boolean administrator) {
        Membership membership = getMembershipById(id);
        if (!administrator && !membership.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Membership олдсонгүй");
        }
        return membership;
    }

    // ID-аар хайх
    public Membership getMembershipById(String id) {
        return membershipRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Membership олдсонгүй"));
    }

    // Шинэ багц нэмэх
    public Membership createMembership(Membership membership) {
        membership.setId(null);
        membership.prepareForSave();
        return membershipRepository.save(membership);
    }

    // Багц засах
    public Membership updateMembership(String id, Membership updatedMembership) {
        Membership membership = getMembershipById(id);

        membership.setName(updatedMembership.getName());
        membership.setPrice(updatedMembership.getPrice());
        if (updatedMembership.getDurationDays() != null) {
            membership.setDurationDays(updatedMembership.getDurationDays());
        } else {
            membership.setDuration(updatedMembership.getDuration());
        }
        membership.setDescription(updatedMembership.getDescription());
        if (updatedMembership.getStatus() != null
                && !updatedMembership.getStatus().isBlank()) {
            membership.setStatus(updatedMembership.getStatus());
        }
        membership.prepareForSave();

        return membershipRepository.save(membership);
    }

    // Багц устгах
    public void deleteMembership(String id) {
        Membership membership = getMembershipById(id);
        membershipRepository.delete(membership);
    }
}