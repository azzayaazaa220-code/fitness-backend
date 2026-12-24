
package mn.fitness.fitnessbackend.attendance;

import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    // Бүх ирц
    @GetMapping
    public List<Attendance> getAllAttendances() {
        return attendanceService.getAllAttendances();
    }

    // Сонгосон өдрийн ирц
    // GET /api/attendance/by-date?date=2026-11-18
    @GetMapping("/by-date")
    public List<Attendance> getAttendancesByDate(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date
    ) {
        return attendanceService.getAttendancesByDate(date);
    }

    // ID-аар ирц авах
    @GetMapping("/{id}")
    public Attendance getAttendanceById(@PathVariable String id) {
        return attendanceService.getAttendanceById(id);
    }

    // Ирсэн / Ирээгүй бүртгэх
    // POST /api/attendance/mark
    @PostMapping("/mark")
    public Attendance markAttendance(
            @RequestParam String memberId,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date,
            @RequestParam String status
    ) {
        return attendanceService.markAttendance(
                memberId,
                date,
                status
        );
    }

    // Хуучин бүртгэх endpoint
    @PostMapping
    public Attendance createAttendance(
            @Valid @RequestBody Attendance attendance
    ) {
        return attendanceService.createAttendance(attendance);
    }

    // Ирц засах
    @PutMapping("/{id}")
    public Attendance updateAttendance(
            @PathVariable String id,
            @Valid @RequestBody Attendance attendance
    ) {
        return attendanceService.updateAttendance(id, attendance);
    }

    // Ирц устгах
    @DeleteMapping("/{id}")
    public void deleteAttendance(@PathVariable String id) {
        attendanceService.deleteAttendance(id);
    }
}
