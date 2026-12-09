package hu.minelush.backend.media;

import java.time.Instant;

public record CreatorResponse(
    Long id,
    String handle,
    String displayName,
    Platform platform,
    CreatorTier tier,
    Long followers,
    String avatarUrl,
    String channelUrl,
    String channelId,
    boolean featured,
    boolean visible,
    Integer sortOrder,
    String description,
    Instant updatedAt
    ) {
    static CreatorResponse from(Creator creator) {
        return new CreatorResponse(
            creator.getId(),
            creator.getHandle(),
            creator.getDisplayName(),
            creator.getPlatform(),
            creator.getTier(),
            creator.getFollowers(),
            creator.getAvatarUrl(),
            creator.getChannelUrl(),
            creator.getChannelId(),
            creator.isFeatured(),
            creator.isVisible(),
            creator.getSortOrder(),
            creator.getDescription(),
            creator.getUpdatedAt()
        );
    }
}
