package mn.fitness.fitnessbackend.membership;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping({"/api/memberships", "/api/membership-plans"})
public class MembershipController {

    private final MembershipService membershipService;

    public MembershipController(MembershipService membershipService) {
        this.membershipService = membershipService;
    }

    // Бүх багц
    @GetMapping
    public List<Membership> getAllMemberships(Authentication authentication) {
        return isAdministrator(authentication)
                ? membershipService.getAllMemberships()
                : membershipService.getActiveMemberships();
    }

    @GetMapping("/current")
    public CurrentMembershipResponse getCurrentMembership(
            Authentication authentication) {
        return membershipService.getCurrentMembership(authentication.getName());
    }

    // Нэг багц
    @GetMapping("/{id}")
    public Membership getMembershipById(
            @PathVariable String id,
            Authentication authentication) {
        return membershipService.getMembershipById(
                id, isAdministrator(authentication));
    }

    // Нэмэх
    @PostMapping
    public ResponseEntity<Membership> createMembership(
            @Valid @RequestBody MembershipPlanRequest request) {
        Membership membership = membershipFromRequest(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(membershipService.createMembership(membership));
    }

    // Засах
    @PutMapping("/{id}")
    public Membership updateMembership(
            @PathVariable String id,
            @Valid @RequestBody MembershipPlanRequest request) {
        Membership membership = membershipFromRequest(request);
        return membershipService.updateMembership(id, membership);
    }

    @PatchMapping("/{id}/active")
    public Membership setMembershipActive(
            @PathVariable String id,
            @RequestParam boolean active) {
        Membership membership = membershipService.getMembershipById(id);
        membership.setActive(active);
        membership.prepareForSave();
        return membershipService.updateMembership(id, membership);
    }

    // Устгах
    @DeleteMapping("/{id}")
    public void deleteMembership(@PathVariable String id) {
        membershipService.deleteMembership(id);
    }

    private boolean isAdministrator(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
    }

    private Membership membershipFromRequest(MembershipPlanRequest request) {
        Membership membership = new Membership();
        membership.setName(request.name());
        membership.setPrice(request.price());
        membership.setDurationDays(request.durationDays());
        membership.setDescription(request.description());
        membership.setActive(request.active() == null ? Boolean.TRUE : request.active());
        return membership;
    }
}