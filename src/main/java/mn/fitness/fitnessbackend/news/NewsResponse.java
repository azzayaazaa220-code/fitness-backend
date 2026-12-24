package mn.fitness.fitnessbackend.news;

import java.time.LocalDateTime;

public record NewsResponse(
        String id,
        String title,
        String summary,
        String content,
        String category,
        String imageUrl,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        String author,
        boolean active) {

    public static NewsResponse from(News news) {
        return new NewsResponse(
                news.getId(),
                news.getTitle(),
                news.getSummary(),
                news.getContent(),
                news.getCategory(),
                news.getImageUrl(),
                news.getCreatedAt(),
                news.getUpdatedAt(),
                news.getAuthor(),
                news.isActive());
    }
}
