
package mn.fitness.fitnessbackend.workout;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;
import java.time.LocalTime;

@Document(collection = "workouts")
public class Workout {

    @Id
    private String id;

    @NotBlank(message = "Workout title is required")
    @Size(max = 150, message = "Workout title must be at most 150 characters")
    private String workoutName;

    private String title;

    @Size(max = 2000, message = "Description must be at most 2000 characters")
    private String description;

    private String trainerId;

    private String memberName;

    private String trainerName;

    private LocalDate workoutDate = LocalDate.now();

    private LocalTime startTime = LocalTime.of(9, 0);

    private LocalTime endTime;

    private String workoutType;

    private String room;

    private String location;

    private String status;

    public Workout() {
    }

    public void applyDefaults() {
        if (workoutDate == null) {
            workoutDate = LocalDate.now();
        }
        if (startTime == null) {
            startTime = LocalTime.of(9, 0);
        }
        if (status == null || status.isBlank()) {
            status = "SCHEDULED";
        }
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getWorkoutName() {
        return workoutName != null ? workoutName : title;
    }

    public void setWorkoutName(String workoutName) {
        this.workoutName = workoutName;
        this.title = workoutName;
    }

    public String getTitle() {
        return title != null ? title : workoutName;
    }

    public void setTitle(String title) {
        this.title = title;
        this.workoutName = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getTrainerId() {
        return trainerId;
    }

    public void setTrainerId(String trainerId) {
        this.trainerId = trainerId;
    }

    public String getMemberName() {
        return memberName;
    }

    public void setMemberName(String memberName) {
        this.memberName = memberName;
    }

    public String getTrainerName() {
        return trainerName;
    }

    public void setTrainerName(String trainerName) {
        this.trainerName = trainerName;
    }

    public LocalDate getWorkoutDate() {
        return workoutDate;
    }

    public void setWorkoutDate(LocalDate workoutDate) {
        this.workoutDate = workoutDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public String getWorkoutType() {
        return workoutType;
    }

    public void setWorkoutType(String workoutType) {
        this.workoutType = workoutType;
    }

    public String getRoom() {
        return room != null ? room : location;
    }

    public void setRoom(String room) {
        this.room = room;
        this.location = room;
    }

    public String getLocation() {
        return location != null ? location : room;
    }

    public void setLocation(String location) {
        this.location = location;
        this.room = location;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

}
