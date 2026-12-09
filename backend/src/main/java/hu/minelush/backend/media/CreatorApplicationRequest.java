package hu.minelush.backend.media;

import hu.minelush.backend.common.Patterns;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

// Media Hub: partner program jelentkezés (bárki beküldheti, belépés nélkül)
public record CreatorApplicationRequest(
    @NotBlank @Size(max = 80) String name,
    @NotNull Platform platform,
    @NotBlank @Size(max = 500) @Pattern(regexp = Patterns.HTTP_URL) String channelUrl,
    @NotNull @PositiveOrZero Long followers,
    @Size(max = 64) String discordTag,
    @NotBlank @Size(min = 20, max = 2000) String message
    ) {
}
