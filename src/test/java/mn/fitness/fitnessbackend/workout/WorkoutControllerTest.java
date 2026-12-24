package mn.fitness.fitnessbackend.workout;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class WorkoutControllerTest {

    private WorkoutRepository workoutRepository;
    private WorkoutController workoutController;

    @BeforeEach
    void setUp() {
        workoutRepository = mock(WorkoutRepository.class);
        workoutController = new WorkoutController(workoutRepository);
    }

    @Test
    void createWorkoutSavesScheduleToRepository() {
        Workout request = schedule("Strength training");
        when(workoutRepository.save(any(Workout.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Workout saved = workoutController.createWorkout(request);

        assertEquals("Strength training", saved.getTitle());
        assertEquals("Strength training", saved.getWorkoutName());
        assertEquals("507f1f77bcf86cd799439011", saved.getTrainerId());
        assertEquals("Main hall", saved.getLocation());
        assertEquals("SCHEDULED", saved.getStatus());
        verify(workoutRepository).save(request);
    }

    @Test
    void updateWorkoutPersistsChangedScheduleFields() {
        Workout existing = schedule("Old title");
        existing.setId("507f1f77bcf86cd799439012");
        Workout update = schedule("Updated title");
        update.setDescription("Updated description");
        update.setLocation("Studio 2");
        when(workoutRepository.findById(existing.getId()))
                .thenReturn(Optional.of(existing));
        when(workoutRepository.save(any(Workout.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Workout saved = workoutController.updateWorkout(existing.getId(), update);

        assertEquals("Updated title", saved.getTitle());
        assertEquals("Updated description", saved.getDescription());
        assertEquals("Studio 2", saved.getLocation());
        verify(workoutRepository).save(existing);
    }

    @Test
    void deleteWorkoutRemovesSchedule() {
        String id = "507f1f77bcf86cd799439012";
        when(workoutRepository.existsById(id)).thenReturn(true);

        workoutController.deleteWorkout(id);

        verify(workoutRepository).deleteById(id);
    }

    @Test
    void updatingMissingWorkoutReturnsNotFound() {
        when(workoutRepository.findById("missing")).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> workoutController.updateWorkout("missing", schedule("New"))
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(workoutRepository, never()).save(any(Workout.class));
    }

    private Workout schedule(String title) {
        Workout workout = new Workout();
        workout.setTitle(title);
        workout.setDescription("Workout description");
        workout.setTrainerId("507f1f77bcf86cd799439011");
        workout.setTrainerName("Trainer");
        workout.setWorkoutDate(LocalDate.of(2026, 11, 20));
        workout.setStartTime(LocalTime.of(9, 0));
        workout.setEndTime(LocalTime.of(10, 0));
        workout.setLocation("Main hall");
        return workout;
    }
}
