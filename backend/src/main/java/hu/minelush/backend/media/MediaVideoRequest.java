package hu.minelush.backend.media;

import java.time.Instant;

import hu.minelush.backend.common.Patterns;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

// admin: videó létrehozása / szerkesztése
public record MediaVideoRequest(
    // null = hivatalos MineLush videó
    Long creatorId,
    @NotNull Platform platform,
    @NotBlank @Size(max = 64) String externalId,
    @NotBlank @Size(max = 500) @Pattern(regexp = Patterns.HTTP_URL) String url,
    @NotBlank @Size(max = 200) String title,
    @Size(max = 80) String authorName,
    @Size(max = 500) @Pattern(regexp = Patterns.IMAGE_URL) String thumbnailUrl,
    @PositiveOrZero Integer durationSeconds,
    Instant publishedAt,
    Boolean featured,
    Boolean hidden
    ) {
}
