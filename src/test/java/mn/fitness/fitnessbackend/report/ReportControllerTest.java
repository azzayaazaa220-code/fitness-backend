package mn.fitness.fitnessbackend.report;

import mn.fitness.fitnessbackend.attendance.AttendanceRepository;
import mn.fitness.fitnessbackend.member.MemberRepository;
import mn.fitness.fitnessbackend.membership.MembershipRepository;
import mn.fitness.fitnessbackend.payment.Payment;
import mn.fitness.fitnessbackend.payment.PaymentRepository;
import mn.fitness.fitnessbackend.trainer.TrainerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class ReportControllerTest {

    private MemberRepository memberRepository;
    private TrainerRepository trainerRepository;
    private MembershipRepository membershipRepository;
    private PaymentRepository paymentRepository;
    private AttendanceRepository attendanceRepository;
    private ReportController reportController;

    @BeforeEach
    void setUp() {
        memberRepository = mock(MemberRepository.class);
        trainerRepository = mock(TrainerRepository.class);
        membershipRepository = mock(MembershipRepository.class);
        paymentRepository = mock(PaymentRepository.class);
        attendanceRepository = mock(AttendanceRepository.class);
        reportController = new ReportController(
                memberRepository,
                trainerRepository,
                membershipRepository,
                paymentRepository,
                attendanceRepository);
    }

    @Test
    void summaryUsesMongoCountsAndApprovedRevenueIncludingLegacyPaid() {
        when(memberRepository.count()).thenReturn(10L);
        when(trainerRepository.count()).thenReturn(2L);
        when(membershipRepository.count()).thenReturn(4L);
        when(paymentRepository.count()).thenReturn(7L);
        when(attendanceRepository.count()).thenReturn(21L);
        Payment approved = payment("APPROVED", 250.0);
        Payment legacyPaid = payment("paid", 75.0);
        Payment pending = payment("PENDING", 500.0);
        when(paymentRepository.findAll())
                .thenReturn(List.of(approved, legacyPaid, pending));

        Map<String, Object> summary = reportController.getSummary();

        assertEquals(10L, summary.get("totalMembers"));
        assertEquals(2L, summary.get("totalTrainers"));
        assertEquals(4L, summary.get("totalMemberships"));
        assertEquals(7L, summary.get("totalPayments"));
        assertEquals(21L, summary.get("totalAttendance"));
        assertEquals(325.0, summary.get("totalRevenue"));
        verify(paymentRepository).findAll();
    }

    private Payment payment(String status, double amount) {
        Payment payment = new Payment();
        payment.setStatus(status);
        payment.setAmount(amount);
        return payment;
    }
}
