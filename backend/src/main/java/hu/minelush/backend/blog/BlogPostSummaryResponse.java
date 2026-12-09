package hu.minelush.backend.blog;

import java.time.Instant;

// főoldali blogkártya direkt a content nélkül
public record BlogPostSummaryResponse(
    Long id,
    String slug,
    String title,
    String excerpt,
    String category,
    String coverUrl,
    Instant publishedAt
    ) {
    static BlogPostSummaryResponse from(BlogPost post) {
        return new BlogPostSummaryResponse(
            post.getId(),
            post.getSlug(),
            post.getTitle(),
            post.getExcerpt(),
            post.getCategory(),
            post.getCoverUrl(),
            post.getPublishedAt()
        );
    }
}
