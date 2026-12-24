
package mn.fitness.fitnessbackend.workout;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/workouts")
public class WorkoutController {

    private final WorkoutRepository workoutRepository;

    public WorkoutController(WorkoutRepository workoutRepository) {
        this.workoutRepository = workoutRepository;
    }

    @GetMapping
    public List<Workout> getAllWorkouts() {
        return workoutRepository.findAll();
    }

    @GetMapping("/{id}")
    public Workout getWorkoutById(@PathVariable String id) {
        return workoutRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Workout олдсонгүй"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Workout createWorkout(@Valid @RequestBody Workout workout) {
        workout.setId(null);
        workout.applyDefaults();

        return workoutRepository.save(workout);
    }

    @PutMapping("/{id}")
    public Workout updateWorkout(
            @PathVariable String id,
            @Valid @RequestBody Workout updatedWorkout) {

        Workout workout = workoutRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Workout олдсонгүй"));

        workout.setTitle(updatedWorkout.getTitle());
        workout.setDescription(updatedWorkout.getDescription());
        workout.setTrainerId(updatedWorkout.getTrainerId());
        workout.setMemberName(updatedWorkout.getMemberName());
        workout.setTrainerName(updatedWorkout.getTrainerName());
        workout.setWorkoutDate(updatedWorkout.getWorkoutDate());
        workout.setStartTime(updatedWorkout.getStartTime());
        workout.setEndTime(updatedWorkout.getEndTime());
        workout.setWorkoutType(updatedWorkout.getWorkoutType());
        workout.setLocation(updatedWorkout.getLocation());
        workout.setStatus(updatedWorkout.getStatus());
        workout.applyDefaults();

        return workoutRepository.save(workout);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteWorkout(@PathVariable String id) {
        if (!workoutRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Workout олдсонгүй");
        }

        workoutRepository.deleteById(id);
    }
}
