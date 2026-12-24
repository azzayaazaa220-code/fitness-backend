
package mn.fitness.fitnessbackend.attendance;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRepository
        extends MongoRepository<Attendance, String> {

    List<Attendance> findByAttendanceDate(LocalDate attendanceDate);

    Optional<Attendance> findByMemberIdAndAttendanceDate(
            String memberId,
            LocalDate attendanceDate
    );
}
