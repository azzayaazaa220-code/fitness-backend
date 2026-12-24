package mn.fitness.fitnessbackend.news;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

class NewsServiceTest {

    private NewsRepository newsRepository;
    private NewsService newsService;

    @BeforeEach
    void setUp() {
        newsRepository = mock(NewsRepository.class);
        newsService = new NewsService(newsRepository);
    }

    @Test
    void activeNewsIsFilteredByCategory() {
        News news = new News();
        news.setId("news-id");
        news.setCategory("NUTRITION");
        news.setActive(true);
        news.setCreatedAt(LocalDateTime.now());
        when(newsRepository.findByActiveTrueAndCategoryIgnoreCaseOrderByCreatedAtDesc(
                "Хооллолт"))
                .thenReturn(List.of(news));

        List<News> result = newsService.getActiveNews("Хооллолт");

        assertEquals(1, result.size());
        assertEquals("news-id", result.getFirst().getId());
    }

    @Test
    void createAndDeactivateNewsArePersisted() {
        NewsRequest request = new NewsRequest(
                "Club update",
                "A short club update",
                "Full news content",
                "CLUB_NEWS",
                null,
                true);
        when(newsRepository.save(any(News.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        News created = newsService.createNews(request, "admin@example.com");

        assertEquals("Club update", created.getTitle());
        assertEquals("A short club update", created.getSummary());
        assertEquals("admin@example.com", created.getAuthor());
        assertEquals(true, created.isActive());
        assertNotNull(created.getCreatedAt());
        assertNotNull(created.getUpdatedAt());

        created.setId("news-id");
        when(newsRepository.findById("news-id")).thenReturn(Optional.of(created));
        News inactive = newsService.setActive("news-id", false);
        assertEquals(false, inactive.isActive());
    }
}
