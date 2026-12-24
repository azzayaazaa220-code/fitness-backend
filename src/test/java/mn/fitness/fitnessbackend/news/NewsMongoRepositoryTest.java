package mn.fitness.fitnessbackend.news;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class NewsMongoRepositoryTest {

    @Autowired
    private NewsRepository newsRepository;

    private String testNewsId;

    @AfterEach
    void cleanUp() {
        if (testNewsId != null) {
            newsRepository.deleteById(testNewsId);
        }
    }

    @Test
    void savesAndReadsNewsFromMongoDb() {
        testNewsId = "test-" + UUID.randomUUID();
        News news = new News();
        news.setId(testNewsId);
        news.setTitle("Mongo persistence check");
        news.setSummary("Repository integration test");
        news.setContent("This document is saved and read from MongoDB.");
        news.setCategory("CLUB_NEWS");
        news.setAuthor("test@example.com");
        news.prepareForSave();

        newsRepository.save(news);

        News persisted = newsRepository.findById(testNewsId).orElseThrow();
        assertEquals("Mongo persistence check", persisted.getTitle());
        assertEquals("Repository integration test", persisted.getSummary());
        assertEquals("CLUB_NEWS", persisted.getCategory());
        assertTrue(persisted.isActive());
    }
}
