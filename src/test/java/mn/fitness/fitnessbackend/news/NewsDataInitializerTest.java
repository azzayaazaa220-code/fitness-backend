package mn.fitness.fitnessbackend.news;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.ApplicationArguments;

import java.util.List;
import java.util.stream.StreamSupport;

import static org.mockito.Mockito.*;

class NewsDataInitializerTest {

    private NewsRepository newsRepository;
    private NewsDataInitializer initializer;

    @BeforeEach
    void setUp() {
        newsRepository = mock(NewsRepository.class);
        initializer = new NewsDataInitializer(newsRepository);
    }

    @Test
    void seedsArticlesOnlyWhenNewsCollectionIsEmpty() {
        when(newsRepository.count()).thenReturn(0L);

        initializer.run(mock(ApplicationArguments.class));

        verify(newsRepository).saveAll(argThat(articles -> {
            List<News> seededArticles = StreamSupport
                    .stream(articles.spliterator(), false)
                    .toList();
            return seededArticles.size() == 5
                    && seededArticles.stream().allMatch(News::isActive)
                    && seededArticles.stream().map(News::getId).distinct().count() == 5;
        }));
    }

    @Test
    void doesNotSeedWhenNewsAlreadyExists() {
        when(newsRepository.count()).thenReturn(1L);

        initializer.run(mock(ApplicationArguments.class));

        verify(newsRepository, never()).saveAll(anyList());
    }
}
