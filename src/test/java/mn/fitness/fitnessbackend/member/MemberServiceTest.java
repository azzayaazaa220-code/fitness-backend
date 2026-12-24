package mn.fitness.fitnessbackend.member;

import mn.fitness.fitnessbackend.auth.AppUser;
import mn.fitness.fitnessbackend.auth.AppUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class MemberServiceTest {

    private MemberRepository memberRepository;
    private AppUserRepository appUserRepository;
    private MemberService memberService;

    @BeforeEach
    void setUp() {
        memberRepository = mock(MemberRepository.class);
        appUserRepository = mock(AppUserRepository.class);
        memberService = new MemberService(memberRepository, appUserRepository);
    }

    @Test
    void userCannotSetAnotherEmailOrGrantThemselvesMembership() {
        Member request = new Member();
        request.setEmail("victim@example.com");
        request.setPlan("Free plan");
        request.setMembershipPlanId("forged-plan-id");
        request.setMembershipExpiresAt(java.time.LocalDate.MAX);
        request.setStatus("Active");
        when(memberRepository.existsByEmailIgnoreCase("user@example.com"))
                .thenReturn(false);
        when(memberRepository.save(any(Member.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Member created = memberService.createMember(
                request, "user@example.com", false);

        assertEquals("user@example.com", created.getEmail());
        assertNull(created.getPlan());
        assertNull(created.getMembershipPlanId());
        assertNull(created.getMembershipExpiresAt());
        assertEquals("Inactive", created.getStatus());
        verify(memberRepository).save(request);
    }

    @Test
    void createsMissingMemberProfileFromAuthenticatedAccount() {
        AppUser user = new AppUser("Member Name", "user@example.com", "secret", "USER");
        user.setId("authenticated-user-id");
        when(memberRepository.findByEmailIgnoreCase("user@example.com"))
                .thenReturn(java.util.Optional.empty());
        when(appUserRepository.findByEmail("user@example.com"))
                .thenReturn(java.util.Optional.of(user));
        when(memberRepository.save(any(Member.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Member member = memberService.getOrCreateMemberByEmail("user@example.com");

        assertEquals("authenticated-user-id", member.getId());
        assertEquals("Member Name", member.getName());
        assertEquals("user@example.com", member.getEmail());
        assertEquals("Inactive", member.getStatus());
        verify(memberRepository).save(member);
    }

    @Test
    void selfProfileContainsNoPasswordOrTokenAndUpdateChangesOnlyProfileFields() {
        AppUser user = new AppUser("Original", "user@example.com", "secret", "USER");
        user.setId("user-id");
        Member member = new Member();
        member.setId("user-id");
        member.setName("Original");
        member.setEmail("user@example.com");
        when(memberRepository.findByEmailIgnoreCase("user@example.com"))
                .thenReturn(java.util.Optional.of(member));
        when(appUserRepository.findByEmail("user@example.com"))
                .thenReturn(java.util.Optional.of(user));
        when(memberRepository.save(any(Member.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(appUserRepository.save(any(AppUser.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        MemberProfileResponse result = memberService.updateMyProfile(
                "user@example.com",
                new MemberProfileRequest(" Updated Name ", "+976 9911-2233"));

        assertEquals("Updated Name", result.name());
        assertEquals("+976 9911-2233", result.phone());
        assertEquals("user@example.com", result.email());
        assertEquals("USER", result.role());
        assertNotNull(result.createdAt());
        verify(appUserRepository).save(argThat(saved ->
                "Updated Name".equals(saved.getName())
                        && "secret".equals(saved.getPassword())));
    }
}
