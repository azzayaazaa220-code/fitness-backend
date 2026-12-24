package mn.fitness.fitnessbackend.membership;

import mn.fitness.fitnessbackend.member.Member;
import mn.fitness.fitnessbackend.member.MemberService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class MembershipServiceTest {

    private MembershipRepository membershipRepository;
    private MemberService memberService;
    private MembershipService membershipService;

    @BeforeEach
    void setUp() {
        membershipRepository = mock(MembershipRepository.class);
        memberService = mock(MemberService.class);
        membershipService = new MembershipService(membershipRepository, memberService);
    }

    @Test
    void currentMembershipUsesAuthenticatedMemberAndReturnsPlanAndRemainingDays() {
        Member member = new Member();
        member.setId("authenticated-member-id");
        member.setEmail("user@example.com");
        member.setMembershipPlanId("plan-id");
        member.setPlan("Monthly");
        member.setMembershipStartedAt(LocalDate.now().minusDays(5));
        member.setMembershipExpiresAt(LocalDate.now().plusDays(25));
        Membership plan = new Membership();
        plan.setId("plan-id");
        plan.setName("Monthly");
        plan.setPrice(1500.0);
        plan.setDurationDays(30);
        when(memberService.getOrCreateMemberByEmail("user@example.com"))
                .thenReturn(member);
        when(membershipRepository.findById("plan-id"))
                .thenReturn(Optional.of(plan));

        CurrentMembershipResponse result =
                membershipService.getCurrentMembership("user@example.com");

        assertEquals("authenticated-member-id", result.memberId());
        assertEquals("plan-id", result.planId());
        assertEquals("Monthly", result.planName());
        assertEquals(1500.0, result.price());
        assertEquals(30, result.durationDays());
        assertEquals(25, result.remainingDays());
        assertEquals(true, result.active());
        verify(memberService).getOrCreateMemberByEmail("user@example.com");
        verify(memberService, never()).getOrCreateMemberByEmail("other@example.com");
    }

    @Test
    void expiredMembershipReportsZeroRemainingDaysAndInactive() {
        Member member = new Member();
        member.setId("member-id");
        member.setMembershipExpiresAt(LocalDate.now().minusDays(1));
        when(memberService.getOrCreateMemberByEmail("user@example.com"))
                .thenReturn(member);

        CurrentMembershipResponse result =
                membershipService.getCurrentMembership("user@example.com");

        assertEquals(0, result.remainingDays());
        assertEquals(false, result.active());
    }
}
