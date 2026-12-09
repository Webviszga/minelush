package hu.minelush.backend.media;

import java.time.Instant;

public record MediaVideoResponse(
    Long id,
    Platform platform,
    String externalId,
    String url,
    String title,
    // ha nincs külön megadva, a tartalomgyártó neve
    String authorName,
    String thumbnailUrl,
    Integer durationSeconds,
    Instant publishedAt,
    boolean featured,
    boolean hidden,
    String source,
    CreatorSummary creator
    ) {
    public record CreatorSummary(Long id, String handle, String displayName, String avatarUrl) {
    }

    static MediaVideoResponse from(MediaVideo video) {
        Creator c = video.getCreator();
        CreatorSummary creator = c == null ? null
            : new CreatorSummary(c.getId(), c.getHandle(), c.getDisplayName(), c.getAvatarUrl());
        String author = video.getAuthorName() != null ? video.getAuthorName()
            : c != null ? c.getDisplayName() : null;
        return new MediaVideoResponse(
            video.getId(),
            video.getPlatform(),
            video.getExternalId(),
            video.getUrl(),
            video.getTitle(),
            author,
            video.getThumbnailUrl(),
            video.getDurationSeconds(),
            video.getPublishedAt(),
            video.isFeatured(),
            video.isHidden(),
            video.getSource(),
            creator
        );
    }
}
