package mn.fitness.fitnessbackend.member;

import mn.fitness.fitnessbackend.auth.AppUser;
import mn.fitness.fitnessbackend.auth.AppUserRepository;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class MemberService {

    private final MemberRepository memberRepository;
    private final AppUserRepository appUserRepository;

    public MemberService(
            MemberRepository memberRepository,
            AppUserRepository appUserRepository) {
        this.memberRepository = memberRepository;
        this.appUserRepository = appUserRepository;
    }

    // Бүх гишүүн авах
    public List<Member> getAllMembers() {
        return memberRepository.findAll();
    }

    // ID-аар гишүүн авах
    public Optional<Member> getMemberById(String id) {
        return memberRepository.findById(id);
    }

    // Шинэ гишүүн хадгалах
    public Member createMember(Member member) {
        return createMember(member, null, true);
    }

    public Member createMember(
            Member member,
            String authenticatedEmail,
            boolean administrator) {
        if (!administrator) {
            member.setEmail(authenticatedEmail);
            member.setPlan(null);
            member.setMembershipPlanId(null);
            member.setMembershipExpiresAt(null);
            member.setJoinDate(null);
            member.setStatus("Inactive");
        }
        if (member.getEmail() != null) {
            member.setEmail(member.getEmail().trim().toLowerCase(Locale.ROOT));
            if (memberRepository.existsByEmailIgnoreCase(member.getEmail())) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT, "Member profile already exists");
            }
        }
        member.setId(null);
        member.prepareForSave();
        return memberRepository.save(member);
    }

    public Member getMemberByEmail(String email) {
        return getOrCreateMemberByEmail(email);
    }

    public Member getOrCreateMemberByEmail(String email) {
        String normalizedEmail = normalizeEmail(email);
        return memberRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseGet(() -> createMemberProfile(normalizedEmail));
    }

    public MemberProfileResponse getMyProfile(String email) {
        Member member = getOrCreateMemberByEmail(email);
        AppUser user = getUserByEmail(normalizeEmail(email));
        return toProfile(member, user);
    }

    public MemberProfileResponse updateMyProfile(
            String email,
            MemberProfileRequest request) {
        String normalizedEmail = normalizeEmail(email);
        Member member = getOrCreateMemberByEmail(normalizedEmail);
        AppUser user = getUserByEmail(normalizedEmail);

        String name = request.name().trim();
        member.setName(name);
        member.setPhone(request.phone() == null || request.phone().isBlank()
                ? null
                : request.phone().trim());
        member.prepareForSave();
        Member savedMember = memberRepository.save(member);

        user.setName(name);
        appUserRepository.save(user);
        return toProfile(savedMember, user);
    }

    private Member createMemberProfile(String email) {
        AppUser user = getUserByEmail(email);
        Member member = new Member();
        member.setId(user.getId());
        member.setName(user.getName());
        member.setEmail(user.getEmail());
        member.setStatus("Inactive");
        member.prepareForSave();
        try {
            return memberRepository.save(member);
        } catch (DuplicateKeyException exception) {
            return memberRepository.findByEmailIgnoreCase(email)
                    .orElseThrow(() -> exception);
        }
    }

    private AppUser getUserByEmail(String email) {
        return appUserRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Authenticated user олдсонгүй"));
    }

    private MemberProfileResponse toProfile(Member member, AppUser user) {
        return new MemberProfileResponse(
                member.getId(),
                member.getName(),
                member.getPhone(),
                user.getEmail(),
                user.getRole(),
                member.getJoinDate());
    }

    private String normalizeEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Authenticated email олдсонгүй");
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }

    // Гишүүн засварлах
    public Member updateMember(String id, Member updatedMember) {

        Member existingMember = memberRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Member олдсонгүй"));

        existingMember.setName(updatedMember.getName());
        existingMember.setPhone(updatedMember.getPhone());
        existingMember.setEmail(updatedMember.getEmail());
        existingMember.setPlan(updatedMember.getPlan());
        existingMember.setJoinDate(updatedMember.getJoinDate());
        existingMember.setStatus(updatedMember.getStatus());
        existingMember.setAvatar(updatedMember.getAvatar());
        existingMember.prepareForSave();

        return memberRepository.save(existingMember);
    }

    // Гишүүн устгах
    public void deleteMember(String id) {

        if (!memberRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Member олдсонгүй");
        }

        memberRepository.deleteById(id);
    }

    public List<Member> searchMembers(String query) {
        String normalizedQuery = query == null ? "" : query.trim();
        if (normalizedQuery.isEmpty()) {
            return getAllMembers();
        }

        return memberRepository
                .findByNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrPhoneContainingIgnoreCase(
                        normalizedQuery, normalizedQuery, normalizedQuery);
    }
}