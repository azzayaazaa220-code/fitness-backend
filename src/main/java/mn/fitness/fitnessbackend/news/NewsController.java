package mn.fitness.fitnessbackend.news;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/api/news", "/api/admin/news"})
public class NewsController {

    private final NewsService newsService;

    public NewsController(NewsService newsService) {
        this.newsService = newsService;
    }

    @GetMapping
    public List<NewsResponse> getNews(
            @RequestParam(required = false) String category,
            Authentication authentication) {
        List<News> result = isAdministrator(authentication)
                ? newsService.getAllNews()
                : newsService.getActiveNews(category);
        return result.stream()
                .map(NewsResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    public NewsResponse getNewsById(
            @PathVariable String id,
            Authentication authentication) {
        News news = isAdministrator(authentication)
                ? newsService.getNewsById(id)
                : newsService.getActiveNewsById(id);
        return NewsResponse.from(news);
    }

    @PostMapping
    public ResponseEntity<NewsResponse> createNews(
            @Valid @RequestBody NewsRequest request,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(NewsResponse.from(
                        newsService.createNews(request, authentication.getName())));
    }

    @PutMapping("/{id}")
    public NewsResponse updateNews(
            @PathVariable String id,
            @Valid @RequestBody NewsRequest request) {
        return NewsResponse.from(newsService.updateNews(id, request));
    }

    @PatchMapping("/{id}/active")
    public NewsResponse setNewsActive(
            @PathVariable String id,
            @RequestParam boolean active) {
        return NewsResponse.from(newsService.setActive(id, active));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNews(@PathVariable String id) {
        newsService.deleteNews(id);
        return ResponseEntity.noContent().build();
    }

    private boolean isAdministrator(Authentication authentication) {
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
    }
}
