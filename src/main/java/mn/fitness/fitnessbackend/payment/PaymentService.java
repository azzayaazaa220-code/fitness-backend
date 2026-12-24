package mn.fitness.fitnessbackend.payment;

import mn.fitness.fitnessbackend.member.Member;
import mn.fitness.fitnessbackend.member.MemberRepository;
import mn.fitness.fitnessbackend.member.MemberService;
import mn.fitness.fitnessbackend.membership.Membership;
import mn.fitness.fitnessbackend.membership.MembershipRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
public class PaymentService {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(PaymentService.class);

    private final PaymentRepository paymentRepository;
    private final MembershipRepository membershipRepository;
    private final MemberRepository memberRepository;
    private final MemberService memberService;
    private final MongoTemplate mongoTemplate;
    private final ReceiptStorageService receiptStorageService;

    public PaymentService(
            PaymentRepository paymentRepository,
            MembershipRepository membershipRepository,
            MemberRepository memberRepository,
            MemberService memberService,
            MongoTemplate mongoTemplate,
            ReceiptStorageService receiptStorageService) {
        this.paymentRepository = paymentRepository;
        this.membershipRepository = membershipRepository;
        this.memberRepository = memberRepository;
        this.memberService = memberService;
        this.mongoTemplate = mongoTemplate;
        this.receiptStorageService = receiptStorageService;
    }

    public List<Payment> getPayments(Authentication authentication) {
        if (isAdministrator(authentication)) {
            return getAllPayments();
        }
        Member member = memberService.getOrCreateMemberByEmail(authentication.getName());
        return paymentRepository.findByMemberIdOrderByRequestedAtDesc(member.getId());
    }

    public List<Payment> getAllPayments() {
        return paymentRepository.findAllByOrderByRequestedAtDesc();
    }

    public List<Payment> getMyPayments(Authentication authentication) {
        Member member = memberService.getOrCreateMemberByEmail(authentication.getName());
        return paymentRepository.findByMemberIdOrderByRequestedAtDesc(member.getId());
    }

    public Payment getPayment(String id, Authentication authentication) {
        Payment payment = findPayment(id);
        if (!isAdministrator(authentication)) {
            Member member = memberService.getOrCreateMemberByEmail(authentication.getName());
            if (!member.getId().equals(payment.getMemberId())) {
                throw notFound();
            }
        }
        return payment;
    }

    public Payment uploadReceipt(
            String paymentId,
            MultipartFile file,
            Authentication authentication) {

        Payment payment = getPayment(paymentId, authentication);

        if (!"PENDING".equals(payment.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Зөвхөн хүлээгдэж буй төлбөрт баримт хавсаргана"
            );
        }

        if (payment.getReceiptFileName() != null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Энэ төлбөрт баримт аль хэдийн хавсаргасан байна"
            );
        }

        String storedFileName = receiptStorageService.save(file);

        payment.setReceiptFileName(storedFileName);
        payment.setReceiptImageUrl(
                "/api/payments/" + paymentId + "/receipt"
        );
        payment.setReceiptUploadedAt(LocalDateTime.now());

        return paymentRepository.save(payment);
    }

    public Payment createRequest(
            String userEmail,
            String membershipPlanId,
            String paymentMethod) {
        if (membershipPlanId == null || membershipPlanId.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "planId is required");
        }
        Member member = memberService.getOrCreateMemberByEmail(userEmail);
        Membership plan = membershipRepository.findById(membershipPlanId)
                .filter(Membership::isActive)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Active membership plan олдсонгүй"));

        if (plan.getPrice() == null || plan.getDurationDays() == null) {
            LOGGER.error("Membership plan {} has no valid price or duration", plan.getId());
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Membership plan is not configured correctly");
        }

        Payment payment = new Payment();
        payment.setMemberId(member.getId());
        payment.setMemberName(member.getName());
        payment.setMembershipPlanId(plan.getId());
        payment.setPlanId(plan.getId());
        payment.setPlanName(plan.getName());
        payment.setDurationDays(plan.getDurationDays());
        payment.setMembershipDurationMonths(
                Math.max(1, (plan.getDurationDays() + 29) / 30));
        payment.setAmount(plan.getPrice());
        payment.setPaymentMethod(normalizePaymentMethod(paymentMethod));
        payment.setStatus("PENDING");
        payment.setRequestedAt(LocalDateTime.now());
        payment.prepareForSave();
        return paymentRepository.save(payment);
    }

    public Payment approve(String id, String adminNote) {
        LocalDateTime approvalTime = LocalDateTime.now();
        Query pendingPayment = Query.query(Criteria.where("_id").is(id)
                .and("status").is("PENDING"));
        Update approval = new Update()
                .set("status", "APPROVED")
                .set("approvedAt", approvalTime)
                .set("adminNote", adminNote);
        Payment payment = mongoTemplate.findAndModify(
                pendingPayment,
                approval,
                FindAndModifyOptions.options().returnNew(true),
                Payment.class);

        if (payment == null) {
            throw statusConflictOrNotFound(id);
        }

        if (payment.getDurationDays() == null
                && payment.getMembershipDurationMonths() != null
                && payment.getMembershipDurationMonths() > 0) {
            payment.setDurationDays(payment.getMembershipDurationMonths() * 30);
        }
        if (payment.getMemberId() == null
                || payment.getDurationDays() == null
                || payment.getDurationDays() <= 0) {
            rollbackApproval(payment, approvalTime);
            LOGGER.error("Pending payment {} is missing its member or plan duration snapshot",
                    id);
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Payment request has incomplete membership information");
        }

        try {
            if (!extendMemberMembership(payment)) {
                rollbackApproval(payment, approvalTime);
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Member олдсонгүй");
            }
        } catch (RuntimeException exception) {
            if (!(exception instanceof ResponseStatusException)) {
                rollbackApproval(payment, approvalTime);
                LOGGER.error("Failed to update member {} after approving payment {}",
                        payment.getMemberId(), id, exception);
            }
            throw exception;
        }
        return payment;
    }

    private boolean extendMemberMembership(Payment payment) {
        for (int attempt = 0; attempt < 5; attempt++) {
            Member member = memberRepository.findById(payment.getMemberId())
                    .orElse(null);
            if (member == null) {
                return false;
            }

            LocalDate today = LocalDate.now();
            LocalDate currentExpiry = member.getMembershipExpiresAt();
            boolean membershipStillActive = currentExpiry != null
                    && !currentExpiry.isBefore(today);
            LocalDate extensionStart = membershipStillActive ? currentExpiry : today;
            LocalDate newStart = membershipStillActive
                    ? (member.getMembershipStartedAt() != null
                            ? member.getMembershipStartedAt()
                            : member.getJoinDate())
                    : today;
            if (newStart == null) {
                newStart = today;
            }
            int durationDays = payment.getDurationDays();
            LocalDate newExpiry = extensionStart.plusDays(durationDays);

            Criteria memberVersion = Criteria.where("_id").is(member.getId());
            if (currentExpiry == null) {
                memberVersion.and("membershipExpiresAt").is(null);
            } else {
                memberVersion.and("membershipExpiresAt").is(currentExpiry);
            }

            Update membershipUpdate = new Update()
                    .set("plan", payment.getPlanName())
                    .set("membershipPlanId", payment.getMembershipPlanId())
                    .set("membershipStartedAt", newStart)
                    .set("membershipExpiresAt", newExpiry)
                    .set("status", "Active");
            if (member.getJoinDate() == null) {
                membershipUpdate.set("joinDate", extensionStart);
            }

            long matchedMembers = mongoTemplate.updateFirst(
                    Query.query(memberVersion),
                    membershipUpdate,
                    Member.class
            ).getMatchedCount();
            if (matchedMembers > 0) {
                return true;
            }
        }

        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Membership changed concurrently; retry payment approval");
    }

    public Payment reject(String id, String adminNote) {
        Payment payment = mongoTemplate.findAndModify(
                Query.query(Criteria.where("_id").is(id)
                        .and("status").is("PENDING")),
                new Update().set("status", "REJECTED")
                        .set("adminNote", adminNote),
                FindAndModifyOptions.options().returnNew(true),
                Payment.class);
        if (payment == null) {
            throw statusConflictOrNotFound(id);
        }
        return payment;
    }

    public Payment updatePendingRequest(
            String id,
            String paymentMethod,
            String adminNote) {
        Payment payment = mongoTemplate.findAndModify(
                Query.query(Criteria.where("_id").is(id)
                        .and("status").is("PENDING")),
                new Update()
                        .set("paymentMethod", normalizePaymentMethod(paymentMethod))
                        .set("adminNote", adminNote),
                FindAndModifyOptions.options().returnNew(true),
                Payment.class);
        if (payment == null) {
            throw statusConflictOrNotFound(id);
        }
        return payment;
    }

    public void deleteRequest(String id) {
        Payment deleted = mongoTemplate.findAndRemove(
                Query.query(Criteria.where("_id").is(id)
                        .and("status").nin(List.of("APPROVED", "PAID"))),
                Payment.class);
        if (deleted == null) {
            paymentRepository.findById(id).orElseThrow(PaymentService::notFound);
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Paid or approved payment records cannot be deleted");
        }
    }

    private void rollbackApproval(Payment payment, LocalDateTime approvalTime) {
        try {
            mongoTemplate.updateFirst(
                    Query.query(Criteria.where("_id").is(payment.getId())
                            .and("status").is("APPROVED")
                            .and("approvedAt").is(approvalTime)),
                    new Update().set("status", "PENDING")
                            .set("approvedAt", null)
                            .set("adminNote", null),
                    Payment.class
            );
        } catch (RuntimeException rollbackException) {
            LOGGER.error("Could not roll back payment {} after membership update failure",
                    payment.getId(), rollbackException);
        }
    }

    private Payment findPayment(String id) {
        return paymentRepository.findById(id).orElseThrow(PaymentService::notFound);
    }

    private ResponseStatusException statusConflictOrNotFound(String id) {
        if (!paymentRepository.existsById(id)) {
            return notFound();
        }
        return new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Only a PENDING payment request can be reviewed or edited");
    }

    private String normalizePaymentMethod(String method) {
        String normalized = method == null
                ? ""
                : method.trim().toUpperCase(Locale.ROOT);

        if (!List.of("CASH", "CARD", "QPAY", "BANK_TRANSFER")
                .contains(normalized)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "paymentMethod must be CASH, CARD, QPAY, or BANK_TRANSFER");
        }

        return normalized;
    }

    private boolean isAdministrator(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
    }

    private static ResponseStatusException notFound() {
        return new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Payment олдсонгүй");
    }
}
