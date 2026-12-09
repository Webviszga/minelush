package hu.minelush.backend.media;

import java.time.Instant;

// admin nézet: a jelentkezés minden adata (az IP hash kivételével)
public record CreatorApplicationResponse(
    Long id,
    String name,
    Platform platform,
    String channelUrl,
    Long followers,
    String discordTag,
    String message,
    ApplicationStatus status,
    Instant createdAt
    ) {
    static CreatorApplicationResponse from(CreatorApplication a) {
        return new CreatorApplicationResponse(
            a.getId(),
            a.getName(),
            a.getPlatform(),
            a.getChannelUrl(),
            a.getFollowers(),
            a.getDiscordTag(),
            a.getMessage(),
            a.getStatus(),
            a.getCreatedAt()
        );
    }
}
