package hu.minelush.backend.media;

import java.time.Instant;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class CreatorApplication {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Enumerated(EnumType.STRING)
    private Platform platform;

    private String channelUrl;
    private Long followers;
    private String discordTag;
    private String message;

    @Enumerated(EnumType.STRING)
    private ApplicationStatus status;

    private String ipHash;
    private Instant createdAt;

    protected CreatorApplication() {
    }

    CreatorApplication(CreatorApplicationRequest request, String ipHash) {
        this.name = request.name().trim();
        this.platform = request.platform();
        this.channelUrl = request.channelUrl().trim();
        this.followers = request.followers();
        this.discordTag = request.discordTag();
        this.message = request.message().trim();
        this.status = ApplicationStatus.PENDING;
        this.ipHash = ipHash;
        this.createdAt = Instant.now();
    }

    void setStatus(ApplicationStatus status) {
        this.status = status;
    }

    public Long getId() {
        return id;
    }
    public String getName() {
        return name;
    }
    public Platform getPlatform() {
        return platform;
    }
    public String getChannelUrl() {
        return channelUrl;
    }
    public Long getFollowers() {
        return followers;
    }
    public String getDiscordTag() {
        return discordTag;
    }
    public String getMessage() {
        return message;
    }
    public ApplicationStatus getStatus() {
        return status;
    }
    public Instant getCreatedAt() {
        return createdAt;
    }
}
