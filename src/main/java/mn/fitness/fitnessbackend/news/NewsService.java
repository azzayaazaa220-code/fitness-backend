package mn.fitness.fitnessbackend.news;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class NewsService {

    private final NewsRepository newsRepository;

    public NewsService(NewsRepository newsRepository) {
        this.newsRepository = newsRepository;
    }

    public List<News> getActiveNews(String category) {
        if (category == null || category.isBlank()) {
            return newsRepository.findByActiveTrueOrderByCreatedAtDesc();
        }
        return newsRepository.findByActiveTrueAndCategoryIgnoreCaseOrderByCreatedAtDesc(
                category.trim());
    }

    public List<News> getAllNews() {
        return newsRepository.findAllByOrderByCreatedAtDesc();
    }

    public News getActiveNewsById(String id) {
        News news = getNewsById(id);
        if (!news.isActive()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "News олдсонгүй");
        }
        return news;
    }

    public News getNewsById(String id) {
        return newsRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "News олдсонгүй"));
    }

    public News createNews(NewsRequest request, String author) {
        News news = newsFromRequest(request);
        news.setAuthor(author);
        news.prepareForSave();
        return newsRepository.save(news);
    }

    public News updateNews(String id, NewsRequest request) {
        News existing = getNewsById(id);
        existing.setTitle(request.title());
        existing.setSummary(request.summary());
        existing.setContent(request.content());
        existing.setCategory(request.category());
        existing.setImageUrl(request.imageUrl());
        existing.setActive(request.active() == null ? existing.isActive() : request.active());
        existing.prepareForSave();
        return newsRepository.save(existing);
    }

    public News setActive(String id, boolean active) {
        News existing = getNewsById(id);
        existing.setActive(active);
        existing.prepareForSave();
        return newsRepository.save(existing);
    }

    public void deleteNews(String id) {
        News existing = getNewsById(id);
        newsRepository.delete(existing);
    }

    private News newsFromRequest(NewsRequest request) {
        News news = new News();
        news.setTitle(request.title());
        news.setSummary(request.summary());
        news.setContent(request.content());
        news.setCategory(request.category());
        news.setImageUrl(request.imageUrl());
        news.setActive(request.active() == null ? true : request.active());
        return news;
    }
}
