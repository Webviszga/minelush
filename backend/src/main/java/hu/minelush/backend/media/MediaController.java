package hu.minelush.backend.media;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import hu.minelush.backend.common.PageResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

// Media Hub nyilvános végpontjai (belépés nélkül elérhetők)
@RestController
@RequestMapping("/api")
public class MediaController {
    private final CreatorRepository creatorRepository;
    private final MediaVideoRepository videoRepository;
    private final CreatorApplicationService applicationService;

    public MediaController(
        CreatorRepository creatorRepository,
        MediaVideoRepository videoRepository,
        CreatorApplicationService applicationService) {
        this.creatorRepository = creatorRepository;
        this.videoRepository = videoRepository;
        this.applicationService = applicationService;
    }

    // /api/creators                 -> minden látható tartalomgyártó
    // /api/creators?tier=PARTNER    -> csak a partnerek
    @GetMapping("/creators")
    public List<CreatorResponse> listCreators(@RequestParam(required = false) CreatorTier tier) {
        List<Creator> creators = tier == null
            ? creatorRepository.findByVisibleTrueOrderBySortOrderAscIdAsc()
            : creatorRepository.findByVisibleTrueAndTierOrderBySortOrderAscIdAsc(tier);
        return creators.stream().map(CreatorResponse::from).toList();
    }

    @GetMapping("/creators/{handle}")
    public CreatorResponse getCreator(@PathVariable String handle) {
        return creatorRepository.findByHandleIgnoreCaseAndVisibleTrue(handle)
            .map(CreatorResponse::from)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nincs ilyen tartalomgyártó."));
    }

    // /api/media/videos                          -> legfrissebb videók
    // /api/media/videos?creator=grekkyofficial   -> egy tartalomgyártó videói
    // /api/media/videos?featured=true            -> kiemelt videók
    @GetMapping("/media/videos")
    public PageResponse<MediaVideoResponse> listVideos(
        @RequestParam(required = false) String creator,
        @RequestParam(defaultValue = "false") boolean featured,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "12") int size) {
        return PageResponse.from(
            videoRepository.findPublic(creator, featured, PageResponse.pageable(page, size)),
            MediaVideoResponse::from);
    }

    public record ApplicationSubmitted(Long id, ApplicationStatus status) {
    }

    // partner program jelentkezés
    @PostMapping("/creators/applications")
    @ResponseStatus(HttpStatus.CREATED)
    public ApplicationSubmitted apply(
        @Valid @RequestBody CreatorApplicationRequest request,
        HttpServletRequest httpRequest) {
        CreatorApplication saved = applicationService.submit(request, httpRequest.getRemoteAddr());
        return new ApplicationSubmitted(saved.getId(), saved.getStatus());
    }
}
