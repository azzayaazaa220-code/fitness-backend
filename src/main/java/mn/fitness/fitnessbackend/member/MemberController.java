package mn.fitness.fitnessbackend.member;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/members")
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    @GetMapping("/me")
    public MemberProfileResponse getMyMemberProfile(Authentication authentication) {
        return memberService.getMyProfile(authentication.getName());
    }

    @PutMapping("/me")
    public MemberProfileResponse updateMyMemberProfile(
            @Valid @RequestBody MemberProfileRequest request,
            Authentication authentication) {
        return memberService.updateMyProfile(authentication.getName(), request);
    }

    // Бүх гишүүдийг авах
    @GetMapping
    public List<Member> getAllMembers() {
        return memberService.getAllMembers();
    }

    // ID-аар гишүүн авах
    @GetMapping("/{id}")
    public ResponseEntity<Member> getMemberById(@PathVariable String id) {

        return memberService.getMemberById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/search")
    public List<Member> searchMembers(@RequestParam(required = false) String query) {
        return memberService.searchMembers(query);
    }

    // Шинэ гишүүн нэмэх
    @PostMapping
    public ResponseEntity<Member> createMember(
            @Valid @RequestBody Member member,
            Authentication authentication
    ) {

        boolean administrator = authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
        Member savedMember = memberService.createMember(
                member, authentication.getName(), administrator);

        return ResponseEntity.status(HttpStatus.CREATED).body(savedMember);
    }

    // Гишүүн засварлах
    @PutMapping("/{id}")
    public ResponseEntity<Member> updateMember(
            @PathVariable String id,
            @Valid @RequestBody Member member
    ) {

        Member updatedMember = memberService.updateMember(id, member);
        return ResponseEntity.ok(updatedMember);
    }

    // Гишүүн устгах
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMember(
            @PathVariable String id
    ) {
        memberService.deleteMember(id);
        return ResponseEntity.noContent().build();
    }
}