package mn.fitness.fitnessbackend.news;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class NewsAuthorizationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private NewsService newsService;

    @Test
    void userCanReadActiveNews() throws Exception {
        when(newsService.getActiveNews(null)).thenReturn(List.of(news("news-id", true)));

        mockMvc.perform(get("/api/news")
                        .with(user("user@example.com").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("news-id"))
                .andExpect(jsonPath("$[0].summary").value("A short summary"))
                .andExpect(jsonPath("$[0].category").value("WORKOUT"))
                .andExpect(jsonPath("$[0].active").value(true));

        verify(newsService).getActiveNews(null);
    }

    @Test
    void adminCanReadActiveNews() throws Exception {
        when(newsService.getAllNews()).thenReturn(List.of(
                news("news-id", true),
                news("inactive-news-id", false)));

        mockMvc.perform(get("/api/news")
                        .with(user("admin@example.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[1].active").value(false));

        verify(newsService).getAllNews();
    }

    @Test
    void userCanReadActiveNewsDetails() throws Exception {
        when(newsService.getActiveNewsById("news-id")).thenReturn(news("news-id", true));

        mockMvc.perform(get("/api/news/news-id")
                        .with(user("user@example.com").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("news-id"))
                .andExpect(jsonPath("$.content").value("Full news content"));

        verify(newsService).getActiveNewsById("news-id");
    }

    @Test
    void adminCanDeactivateNews() throws Exception {
        News inactive = news("news-id", false);
        when(newsService.setActive("news-id", false)).thenReturn(inactive);

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .patch("/api/news/news-id/active")
                        .queryParam("active", "false")
                        .with(user("admin@example.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));

        verify(newsService).setActive("news-id", false);
    }

    @Test
    void userCannotReadInactiveNewsDetails() throws Exception {
        when(newsService.getActiveNewsById("inactive-news-id"))
                .thenThrow(new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.NOT_FOUND));

        mockMvc.perform(get("/api/news/inactive-news-id")
                        .with(user("user@example.com").roles("USER")))
                .andExpect(status().isNotFound());

        verify(newsService).getActiveNewsById("inactive-news-id");
    }

    @Test
    void userCannotCreateNews() throws Exception {
        mockMvc.perform(post("/api/news")
                        .with(user("user@example.com").roles("USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequest()))
                .andExpect(status().isForbidden());

        verifyNoInteractions(newsService);
    }

    @Test
    void invalidCategoryIsRejected() throws Exception {
        mockMvc.perform(post("/api/news")
                        .with(user("admin@example.com").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Workout update",
                                  "summary": "A short summary",
                                  "content": "Full news content",
                                  "category": "UNKNOWN",
                                  "active": true
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.category").exists());

        verifyNoInteractions(newsService);
    }

    @Test
    void adminCanCreateUpdateAndDeleteNews() throws Exception {
        NewsResponse updated = new NewsResponse(
                "news-id",
                "Updated title",
                "Updated summary",
                "Updated content",
                "HEALTH",
                null,
                LocalDateTime.now(),
                LocalDateTime.now(),
                "admin@example.com",
                true);
        when(newsService.createNews(any(NewsRequest.class), eq("admin@example.com")))
                .thenReturn(news("news-id", true));
        when(newsService.updateNews(eq("news-id"), any(NewsRequest.class)))
                .thenReturn(newsFromResponse(updated));

        mockMvc.perform(post("/api/news")
                        .with(user("admin@example.com").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequest()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("news-id"))
                .andExpect(jsonPath("$.author").value("admin@example.com"));

        mockMvc.perform(put("/api/news/news-id")
                        .with(user("admin@example.com").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Updated title",
                                  "summary": "Updated summary",
                                  "content": "Updated content",
                                  "category": "HEALTH",
                                  "active": true
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated title"))
                .andExpect(jsonPath("$.category").value("HEALTH"));

        mockMvc.perform(delete("/api/news/news-id")
                        .with(user("admin@example.com").roles("ADMIN")))
                .andExpect(status().isNoContent());

        verify(newsService).createNews(any(NewsRequest.class), eq("admin@example.com"));
        verify(newsService).updateNews(eq("news-id"), any(NewsRequest.class));
        verify(newsService).deleteNews("news-id");
    }

    private News news(String id, boolean active) {
        News news = new News();
        news.setId(id);
        news.setTitle("Workout update");
        news.setSummary("A short summary");
        news.setContent("Full news content");
        news.setCategory("WORKOUT");
        news.setCreatedAt(LocalDateTime.of(2026, 11, 23, 10, 0));
        news.setUpdatedAt(LocalDateTime.of(2026, 11, 23, 10, 0));
        news.setAuthor("admin@example.com");
        news.setActive(active);
        return news;
    }

    private News newsFromResponse(NewsResponse response) {
        News news = new News();
        news.setId(response.id());
        news.setTitle(response.title());
        news.setSummary(response.summary());
        news.setContent(response.content());
        news.setCategory(response.category());
        news.setImageUrl(response.imageUrl());
        news.setCreatedAt(response.createdAt());
        news.setUpdatedAt(response.updatedAt());
        news.setAuthor(response.author());
        news.setActive(response.active());
        return news;
    }

    private String validRequest() {
        return """
                {
                  "title": "Workout update",
                  "summary": "A short summary",
                  "content": "Full news content",
                  "category": "WORKOUT",
                  "imageUrl": "https://example.test/workout.jpg",
                  "active": true
                }
                """;
    }
}
