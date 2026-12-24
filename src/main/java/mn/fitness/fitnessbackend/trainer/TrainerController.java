package mn.fitness.fitnessbackend.trainer;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/trainers")
public class TrainerController {

    private final TrainerService trainerService;

    public TrainerController(TrainerService trainerService) {
        this.trainerService = trainerService;
    }

    // Бүх дасгалжуулагч харах
    @GetMapping
    public List<Trainer> getAllTrainers() {
        return trainerService.getAllTrainers();
    }

    // ID-аар хайх
    @GetMapping("/{id}")
    public Trainer getTrainerById(@PathVariable String id) {
        return trainerService.getTrainerById(id);
    }

    // Шинэ дасгалжуулагч нэмэх
    @PostMapping
    public ResponseEntity<Trainer> createTrainer(@Valid @RequestBody Trainer trainer) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(trainerService.createTrainer(trainer));
    }

    // Мэдээлэл засах
    @PutMapping("/{id}")
    public Trainer updateTrainer(
            @PathVariable String id,
            @Valid @RequestBody Trainer trainer) {
        return trainerService.updateTrainer(id, trainer);
    }

    // Устгах
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTrainer(@PathVariable String id) {
        trainerService.deleteTrainer(id);
        return ResponseEntity.noContent().build();
    }
}