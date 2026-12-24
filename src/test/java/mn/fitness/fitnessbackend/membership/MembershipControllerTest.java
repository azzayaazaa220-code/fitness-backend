package mn.fitness.fitnessbackend.membership;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class MembershipControllerTest {

    private MembershipService membershipService;
    private MembershipController membershipController;

    @BeforeEach
    void setUp() {
        membershipService = mock(MembershipService.class);
        membershipController = new MembershipController(membershipService);
    }

    @Test
    void userSeesOnlyActiveMembershipPlans() {
        List<Membership> activePlans = List.of(new Membership());
        when(membershipService.getActiveMemberships()).thenReturn(activePlans);

        assertEquals(activePlans, membershipController.getAllMemberships(
                authentication("ROLE_USER")));

        verify(membershipService).getActiveMemberships();
        verify(membershipService, never()).getAllMemberships();
    }

    @Test
    void adminSeesAllMembershipPlans() {
        List<Membership> allPlans = List.of(new Membership(), new Membership());
        when(membershipService.getAllMemberships()).thenReturn(allPlans);

        assertEquals(allPlans, membershipController.getAllMemberships(
                authentication("ROLE_ADMIN")));

        verify(membershipService).getAllMemberships();
        verify(membershipService, never()).getActiveMemberships();
    }

    @Test
    void currentMembershipUsesAuthenticatedEmail() {
        CurrentMembershipResponse current = new CurrentMembershipResponse(
                "member-id",
                "plan-id",
                "Monthly",
                100.0,
                30,
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 2, 1),
                10,
                true);
        when(membershipService.getCurrentMembership("user@example.com"))
                .thenReturn(current);

        assertEquals(
                current,
                membershipController.getCurrentMembership(
                        authentication("ROLE_USER")));
        verify(membershipService).getCurrentMembership("user@example.com");
    }

    private UsernamePasswordAuthenticationToken authentication(String role) {
        return new UsernamePasswordAuthenticationToken(
                "user@example.com",
                null,
                List.of(new SimpleGrantedAuthority(role)));
    }
}
