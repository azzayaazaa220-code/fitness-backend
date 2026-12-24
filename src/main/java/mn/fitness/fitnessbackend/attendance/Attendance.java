
package mn.fitness.fitnessbackend.attendance;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.time.LocalTime;

@Document(collection = "attendances")
public class Attendance {

    @Id
    private String id;

    private String memberId;
    private String memberName;

    private LocalDate attendanceDate;
    private LocalTime checkInTime;

    // Зөвхөн PRESENT, ABSENT
    private String status;

    public Attendance() {
    }

    public void prepareForSave() {
        if (attendanceDate == null) {
            attendanceDate = LocalDate.now();
        }

        if (status == null || status.isBlank()) {
            status = "ABSENT";
        }

        if ("ABSENT".equals(status)) {
            checkInTime = null;
        } else if ("PRESENT".equals(status) && checkInTime == null) {
            checkInTime = LocalTime.now().withNano(0);
        }
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getMemberId() {
        return memberId;
    }

    public void setMemberId(String memberId) {
        this.memberId = memberId;
    }

    public String getMemberName() {
        return memberName;
    }

    public void setMemberName(String memberName) {
        this.memberName = memberName;
    }

    public LocalDate getAttendanceDate() {
        return attendanceDate;
    }

    public void setAttendanceDate(LocalDate attendanceDate) {
        this.attendanceDate = attendanceDate;
    }

    public LocalTime getCheckInTime() {
        return checkInTime;
    }

    public void setCheckInTime(LocalTime checkInTime) {
        this.checkInTime = checkInTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
