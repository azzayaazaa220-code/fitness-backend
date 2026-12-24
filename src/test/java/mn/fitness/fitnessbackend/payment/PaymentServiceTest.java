package mn.fitness.fitnessbackend.payment;

import com.mongodb.client.result.UpdateResult;
import org.bson.Document;
import mn.fitness.fitnessbackend.member.Member;
import mn.fitness.fitnessbackend.member.MemberRepository;
import mn.fitness.fitnessbackend.member.MemberService;
import mn.fitness.fitnessbackend.membership.Membership;
import mn.fitness.fitnessbackend.membership.MembershipRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class PaymentServiceTest {

    private PaymentRepository paymentRepository;
    private MembershipRepository membershipRepository;
    private MemberRepository memberRepository;
    private MemberService memberService;
    private MongoTemplate mongoTemplate;
    private PaymentService paymentService;

    @BeforeEach
    void setUp() {
        paymentRepository = mock(PaymentRepository.class);
        membershipRepository = mock(MembershipRepository.class);
        memberRepository = mock(MemberRepository.class);
        memberService = mock(MemberService.class);
        mongoTemplate = mock(MongoTemplate.class);
        ReceiptStorageService receiptStorageService =
                mock(ReceiptStorageService.class);
        paymentService = new PaymentService(
                paymentRepository,
                membershipRepository,
                memberRepository,
                memberService,
                mongoTemplate,
                receiptStorageService);
    }

    @Test
    void requestUsesServerPlanPriceAndMemberIdentity() {
        Member member = new Member();
        member.setId("member-id");
        member.setName("Member");
        member.setEmail("user@example.com");
        Membership plan = new Membership();
        plan.setId("plan-id");
        plan.setName("Monthly");
        plan.setPrice(1500.0);
        plan.setDuration(1);
        when(memberService.getOrCreateMemberByEmail("user@example.com"))
                .thenReturn(member);
        when(membershipRepository.findById("plan-id"))
                .thenReturn(Optional.of(plan));
        when(paymentRepository.save(any(Payment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Payment payment = paymentService.createRequest(
                "user@example.com", "plan-id", "qpay");

        assertEquals("member-id", payment.getMemberId());
        assertEquals("plan-id", payment.getMembershipPlanId());
        assertEquals("Monthly", payment.getPlanName());
        assertEquals(1500.0, payment.getAmount());
        assertEquals("QPAY", payment.getPaymentMethod());
        assertEquals("PENDING", payment.getStatus());
        verify(paymentRepository).save(payment);
        verify(mongoTemplate, never()).updateFirst(
                any(Query.class), any(Update.class), eq(Member.class));
    }

    @Test
    void userCannotReadAnotherMembersPayment() {
        Payment payment = new Payment();
        payment.setId("payment-id");
        payment.setMemberId("somebody-else");
        Member currentMember = new Member();
        currentMember.setId("my-member");
        when(paymentRepository.findById("payment-id"))
                .thenReturn(Optional.of(payment));
        when(memberService.getOrCreateMemberByEmail("user@example.com"))
                .thenReturn(currentMember);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> paymentService.getPayment(
                        "payment-id", authentication("ROLE_USER")));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void userPaymentHistoryQueriesOnlyAuthenticatedMembersRecords() {
        Member currentMember = new Member();
        currentMember.setId("my-member");
        Payment payment = new Payment();
        payment.setId("my-payment");
        payment.setMemberId("my-member");
        when(memberService.getOrCreateMemberByEmail("user@example.com"))
                .thenReturn(currentMember);
        when(paymentRepository.findByMemberIdOrderByRequestedAtDesc("my-member"))
                .thenReturn(List.of(payment));

        List<Payment> result = paymentService.getMyPayments(
                authentication("ROLE_USER"));

        assertEquals(List.of(payment), result);
        verify(paymentRepository).findByMemberIdOrderByRequestedAtDesc("my-member");
        verify(paymentRepository, never()).findAll();
    }

    @Test
    void approvalChangesPaymentAndMemberMembership() {
        Payment approved = new Payment();
        approved.setId("payment-id");
        approved.setMemberId("member-id");
        approved.setMembershipPlanId("plan-id");
        approved.setPlanName("Monthly");
        approved.setMembershipDurationMonths(1);
        approved.setStatus("APPROVED");
        Member member = new Member();
        member.setId("member-id");
        member.setJoinDate(LocalDate.of(2026, 1, 1));
        member.setMembershipExpiresAt(LocalDate.now().plusMonths(2));
        when(memberRepository.findById("member-id"))
                .thenReturn(Optional.of(member));
        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Payment.class)))
                .thenReturn(approved);
        UpdateResult updateResult = mock(UpdateResult.class);
        when(updateResult.getMatchedCount()).thenReturn(1L);
        when(mongoTemplate.updateFirst(
                any(Query.class), any(Update.class), eq(Member.class)))
                .thenReturn(updateResult);

        Payment result = paymentService.approve("payment-id", "Verified");

        assertEquals("APPROVED", result.getStatus());
        var updateCaptor = org.mockito.ArgumentCaptor.forClass(Update.class);
        verify(mongoTemplate).updateFirst(
                any(Query.class), updateCaptor.capture(), eq(Member.class));
        Document setValues = (Document) updateCaptor.getValue()
                .getUpdateObject().get("$set");
        assertEquals(
                member.getMembershipExpiresAt().plusDays(30),
                setValues.get("membershipExpiresAt"));
        assertEquals(
                member.getJoinDate(),
                setValues.get("membershipStartedAt"));
    }

    @Test
    void paymentRequestCannotBeApprovedTwice() {
        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Payment.class)))
                .thenReturn(null);
        when(paymentRepository.existsById("payment-id")).thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> paymentService.approve("payment-id", null));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(mongoTemplate, never()).updateFirst(
                any(Query.class), any(Update.class), eq(Member.class));
    }

    @Test
    void rejectedRequestDoesNotChangeMemberMembership() {
        Payment rejected = new Payment();
        rejected.setId("payment-id");
        rejected.setStatus("REJECTED");
        when(mongoTemplate.findAndModify(
                any(Query.class),
                any(Update.class),
                any(FindAndModifyOptions.class),
                eq(Payment.class)))
                .thenReturn(rejected);

        Payment result = paymentService.reject("payment-id", "Payment not received");

        assertEquals("REJECTED", result.getStatus());
        verify(mongoTemplate, never()).updateFirst(
                any(Query.class), any(Update.class), eq(Member.class));
    }

    private UsernamePasswordAuthenticationToken authentication(String role) {
        return new UsernamePasswordAuthenticationToken(
                "user@example.com",
                null,
                List.of(new SimpleGrantedAuthority(role)));
    }
}
