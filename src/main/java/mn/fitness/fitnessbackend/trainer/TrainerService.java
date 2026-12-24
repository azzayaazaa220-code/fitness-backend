package mn.fitness.fitnessbackend.trainer;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class TrainerService {

    private final TrainerRepository trainerRepository;

    public TrainerService(TrainerRepository trainerRepository) {
        this.trainerRepository = trainerRepository;
    }

    // Бүх дасгалжуулагч авах
    public List<Trainer> getAllTrainers() {
        return trainerRepository.findAll();
    }

    // ID-аар авах
    public Trainer getTrainerById(String id) {
        return trainerRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Trainer олдсонгүй"));
    }

    // Шинээр нэмэх
    public Trainer createTrainer(Trainer trainer) {
        trainer.setId(null);
        trainer.prepareForSave();
        return trainerRepository.save(trainer);
    }

    // Мэдээлэл шинэчлэх
    public Trainer updateTrainer(String id, Trainer updatedTrainer) {
        Trainer trainer = getTrainerById(id);

        trainer.setName(updatedTrainer.getName());
        trainer.setPhone(updatedTrainer.getPhone());
        trainer.setEmail(updatedTrainer.getEmail());
        trainer.setSpecialization(updatedTrainer.getSpecialization());
        trainer.setExperience(updatedTrainer.getExperience());
        trainer.setDescription(updatedTrainer.getDescription());
        trainer.setStatus(updatedTrainer.getStatus());
        trainer.setImage(updatedTrainer.getImage());
        trainer.prepareForSave();

        return trainerRepository.save(trainer);
    }

    // Устгах
    public void deleteTrainer(String id) {
        Trainer trainer = getTrainerById(id);
        trainerRepository.delete(trainer);
    }
}