package hu.minelush.backend.blog;

import java.time.Instant;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class BlogPost {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String slug;
    private String title;
    private String excerpt;
    private String content;
    private String category;
    private String coverUrl;
    private Instant publishedAt;

    public Long getId() {
        return id;
    }
    public String getSlug() {
        return slug;
    }
    public String getTitle() {
        return title;
    }
    public String getExcerpt() {
        return excerpt;
    }
    public String getContent() {
        return content;
    }
    public String getCategory() {
        return category;
    }
    public String getCoverUrl() {
        return coverUrl;
    }
    public Instant getPublishedAt() {
        return publishedAt;
    }
}