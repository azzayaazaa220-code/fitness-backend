
package mn.fitness.fitnessbackend.report;

import mn.fitness.fitnessbackend.attendance.AttendanceRepository;
import mn.fitness.fitnessbackend.membership.MembershipRepository;
import mn.fitness.fitnessbackend.member.MemberRepository;
import mn.fitness.fitnessbackend.payment.Payment;
import mn.fitness.fitnessbackend.payment.PaymentRepository;
import mn.fitness.fitnessbackend.trainer.TrainerRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(ReportController.class);

    private final MemberRepository memberRepository;
    private final TrainerRepository trainerRepository;
    private final MembershipRepository membershipRepository;
    private final PaymentRepository paymentRepository;
    private final AttendanceRepository attendanceRepository;

    public ReportController(
            MemberRepository memberRepository,
            TrainerRepository trainerRepository,
            MembershipRepository membershipRepository,
            PaymentRepository paymentRepository,
            AttendanceRepository attendanceRepository) {

        this.memberRepository = memberRepository;
        this.trainerRepository = trainerRepository;
        this.membershipRepository = membershipRepository;
        this.paymentRepository = paymentRepository;
        this.attendanceRepository = attendanceRepository;
    }

    @GetMapping("/summary")
    public Map<String, Object> getSummary() {
        try {
            Map<String, Object> report = new LinkedHashMap<>();
            double totalRevenue = paymentRepository.findAll()
                    .stream()
                    .filter(payment -> "APPROVED".equalsIgnoreCase(payment.getStatus())
                            || "PAID".equalsIgnoreCase(payment.getStatus()))
                    .filter(payment -> {
                        if (payment.getAmount() == null) {
                            LOGGER.warn("Approved payment {} has no amount; excluding it from revenue",
                                    payment.getId());
                            return false;
                        }
                        return true;
                    })
                    .mapToDouble(Payment::getAmount)
                    .sum();

            report.put("totalMembers", memberRepository.count());
            report.put("totalTrainers", trainerRepository.count());
            report.put("totalMemberships", membershipRepository.count());
            report.put("totalPayments", paymentRepository.count());
            report.put("totalAttendance", attendanceRepository.count());
            report.put("totalRevenue", totalRevenue);
            return report;
        } catch (DataAccessException exception) {
            LOGGER.error("Failed to calculate admin report summary from MongoDB",
                    exception);
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Report data could not be loaded",
                    exception);
        }
    }
}
