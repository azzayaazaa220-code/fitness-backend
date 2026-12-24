package mn.fitness.fitnessbackend.trainer;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface TrainerRepository
        extends MongoRepository<Trainer, String> {
}