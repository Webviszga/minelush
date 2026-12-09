package hu.minelush.backend.media;

import java.time.Instant;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;

@Entity
public class MediaVideo {
    public static final String SOURCE_MANUAL = "MANUAL";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // null = hivatalos MineLush videó
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creator_id")
    private Creator creator;

    @Enumerated(EnumType.STRING)
    private Platform platform;

    private String externalId;
    private String url;
    private String title;
    private String authorName;
    private String thumbnailUrl;
    private Integer durationSeconds;
    private Instant publishedAt;
    private boolean featured;
    private boolean hidden;
    private String source;
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
        if (source == null) {
            source = SOURCE_MANUAL;
        }
    }

    void apply(MediaVideoRequest request, Creator creator) {
        this.creator = creator;
        this.platform = request.platform();
        this.externalId = request.externalId().trim();
        this.url = request.url();
        this.title = request.title().trim();
        this.authorName = request.authorName();
        this.thumbnailUrl = request.thumbnailUrl();
        this.durationSeconds = request.durationSeconds();
        this.publishedAt = request.publishedAt();
        this.featured = Boolean.TRUE.equals(request.featured());
        this.hidden = Boolean.TRUE.equals(request.hidden());
    }

    public Long getId() {
        return id;
    }
    public Creator getCreator() {
        return creator;
    }
    public Platform getPlatform() {
        return platform;
    }
    public String getExternalId() {
        return externalId;
    }
    public String getUrl() {
        return url;
    }
    public String getTitle() {
        return title;
    }
    public String getAuthorName() {
        return authorName;
    }
    public String getThumbnailUrl() {
        return thumbnailUrl;
    }
    public Integer getDurationSeconds() {
        return durationSeconds;
    }
    public Instant getPublishedAt() {
        return publishedAt;
    }
    public boolean isFeatured() {
        return featured;
    }
    public boolean isHidden() {
        return hidden;
    }
    public String getSource() {
        return source;
    }
    public Instant getCreatedAt() {
        return createdAt;
    }
}
