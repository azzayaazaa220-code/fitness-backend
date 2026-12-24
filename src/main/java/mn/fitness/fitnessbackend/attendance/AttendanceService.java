
package mn.fitness.fitnessbackend.attendance;

import mn.fitness.fitnessbackend.member.Member;
import mn.fitness.fitnessbackend.member.MemberRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final MemberRepository memberRepository;

    public AttendanceService(
            AttendanceRepository attendanceRepository,
            MemberRepository memberRepository
    ) {
        this.attendanceRepository = attendanceRepository;
        this.memberRepository = memberRepository;
    }

    // Бүх ирц
    public List<Attendance> getAllAttendances() {
        return attendanceRepository.findAll();
    }

    // Сонгосон өдрийн ирц
    public List<Attendance> getAttendancesByDate(LocalDate date) {
        return attendanceRepository.findByAttendanceDate(date);
    }

    // ID-аар ирц авах
    public Attendance getAttendanceById(String id) {
        return attendanceRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Attendance олдсонгүй"
                ));
    }

    // Ирсэн / Ирээгүй бүртгэх эсвэл шинэчлэх
    public Attendance markAttendance(
            String memberId,
            LocalDate date,
            String status
    ) {
        if (!"PRESENT".equals(status) && !"ABSENT".equals(status)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Төлөв PRESENT эсвэл ABSENT байх ёстой"
            );
        }

        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Гишүүн олдсонгүй"
                ));

        Attendance attendance = attendanceRepository
                .findByMemberIdAndAttendanceDate(memberId, date)
                .orElseGet(Attendance::new);

        attendance.setMemberId(member.getId());
        attendance.setMemberName(member.getName());
        attendance.setAttendanceDate(date);
        attendance.setStatus(status);

        if ("PRESENT".equals(status)) {
            attendance.setCheckInTime(LocalTime.now().withNano(0));
        } else {
            attendance.setCheckInTime(null);
        }

        attendance.prepareForSave();

        return attendanceRepository.save(attendance);
    }

    // Хуучин POST endpoint-той нийцтэй
    public Attendance createAttendance(Attendance attendance) {
        if (attendance.getMemberId() == null ||
                attendance.getMemberId().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "memberId шаардлагатай"
            );
        }

        LocalDate date = attendance.getAttendanceDate() != null
                ? attendance.getAttendanceDate()
                : LocalDate.now();

        return markAttendance(
                attendance.getMemberId(),
                date,
                attendance.getStatus()
        );
    }

    // Ирц засах
    public Attendance updateAttendance(
            String id,
            Attendance updatedAttendance
    ) {
        Attendance existing = getAttendanceById(id);

        return markAttendance(
                existing.getMemberId(),
                updatedAttendance.getAttendanceDate() != null
                        ? updatedAttendance.getAttendanceDate()
                        : existing.getAttendanceDate(),
                updatedAttendance.getStatus()
        );
    }

    // Ирц устгах
    public void deleteAttendance(String id) {
        Attendance attendance = getAttendanceById(id);
        attendanceRepository.delete(attendance);
    }

    // Тухайн өдрийн ирцийн жагсаалт
    public List<Attendance> getAttendancesForToday() {
        return getAttendancesByDate(LocalDate.now());
    }
}
