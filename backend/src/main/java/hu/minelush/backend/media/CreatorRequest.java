package hu.minelush.backend.media;

import hu.minelush.backend.common.Patterns;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

// admin: tartalomgyártó létrehozása / szerkesztése (PUT esetén a teljes adat kell)
public record CreatorRequest(
    @NotBlank @Size(max = 64) @Pattern(regexp = Patterns.HANDLE) String handle,
    @NotBlank @Size(max = 80) String displayName,
    @NotNull Platform platform,
    @NotNull CreatorTier tier,
    @NotNull @PositiveOrZero Long followers,
    @NotBlank @Size(max = 500) @Pattern(regexp = Patterns.IMAGE_URL) String avatarUrl,
    @NotBlank @Size(max = 500) @Pattern(regexp = Patterns.HTTP_URL) String channelUrl,
    @Size(max = 64) String channelId,
    // ha hiányzik: featured = false, visible = true, sortOrder = 0
    Boolean featured,
    Boolean visible,
    Integer sortOrder,
    @Size(max = 300) String description
    ) {
}
