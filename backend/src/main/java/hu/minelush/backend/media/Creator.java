package hu.minelush.backend.media;

import java.time.Instant;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;

@Entity
public class Creator {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String handle;
    private String displayName;

    @Enumerated(EnumType.STRING)
    private Platform platform;

    @Enumerated(EnumType.STRING)
    private CreatorTier tier;

    private Long followers;
    private String avatarUrl;
    private String channelUrl;
    private String channelId;
    private boolean featured;
    private boolean visible;
    private Integer sortOrder;
    private String description;
    private Instant updatedAt;

    @PrePersist
    @PreUpdate
    void touch() {
        updatedAt = Instant.now();
    }

    // az admin űrlapból jövő adatokkal felülírjuk az összes szerkeszthető mezőt
    void apply(CreatorRequest request) {
        this.handle = request.handle().trim();
        this.displayName = request.displayName().trim();
        this.platform = request.platform();
        this.tier = request.tier();
        this.followers = request.followers();
        this.avatarUrl = request.avatarUrl();
        this.channelUrl = request.channelUrl();
        this.channelId = request.channelId();
        this.featured = Boolean.TRUE.equals(request.featured());
        this.visible = !Boolean.FALSE.equals(request.visible());
        this.sortOrder = request.sortOrder() != null ? request.sortOrder() : 0;
        this.description = request.description();
    }

    public Long getId() {
        return id;
    }
    public String getHandle() {
        return handle;
    }
    public String getDisplayName() {
        return displayName;
    }
    public Platform getPlatform() {
        return platform;
    }
    public CreatorTier getTier() {
        return tier;
    }
    public Long getFollowers() {
        return followers;
    }
    public String getAvatarUrl() {
        return avatarUrl;
    }
    public String getChannelUrl() {
        return channelUrl;
    }
    public String getChannelId() {
        return channelId;
    }
    public boolean isFeatured() {
        return featured;
    }
    public boolean isVisible() {
        return visible;
    }
    public Integer getSortOrder() {
        return sortOrder;
    }
    public String getDescription() {
        return description;
    }
    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
