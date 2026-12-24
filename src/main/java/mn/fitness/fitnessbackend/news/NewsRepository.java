package mn.fitness.fitnessbackend.news;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface NewsRepository extends MongoRepository<News, String> {
    List<News> findByActiveTrueOrderByCreatedAtDesc();

    List<News> findByActiveTrueAndCategoryIgnoreCaseOrderByCreatedAtDesc(String category);

    List<News> findAllByOrderByCreatedAtDesc();
}
