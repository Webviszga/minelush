package hu.minelush.backend.media;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import hu.minelush.backend.admin.AdminLogService;
import hu.minelush.backend.common.PageResponse;

// Media Hub admin műveletek: minden módosítás naplózva, egy tranzakcióban
@Service
@Transactional
public class MediaAdminService {
    private final CreatorRepository creatorRepository;
    private final MediaVideoRepository videoRepository;
    private final CreatorApplicationRepository applicationRepository;
    private final AdminLogService adminLog;

    public MediaAdminService(
        CreatorRepository creatorRepository,
        MediaVideoRepository videoRepository,
        CreatorApplicationRepository applicationRepository,
        AdminLogService adminLog) {
        this.creatorRepository = creatorRepository;
        this.videoRepository = videoRepository;
        this.applicationRepository = applicationRepository;
        this.adminLog = adminLog;
    }

    // ---- tartalomgyártók ----

    @Transactional(readOnly = true)
    public List<CreatorResponse> listCreators() {
        return creatorRepository.findAllByOrderBySortOrderAscIdAsc().stream()
            .map(CreatorResponse::from)
            .toList();
    }

    public CreatorResponse createCreator(CreatorRequest request) {
        if (creatorRepository.existsByHandleIgnoreCase(request.handle().trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ilyen handle már létezik.");
        }
        Creator creator = new Creator();
        creator.apply(request);
        creatorRepository.save(creator);
        adminLog.log("CREATE", "creator", creator.getId(), creator.getHandle());
        return CreatorResponse.from(creator);
    }

    public CreatorResponse updateCreator(Long id, CreatorRequest request) {
        Creator creator = findCreator(id);
        if (creatorRepository.existsByHandleIgnoreCaseAndIdNot(request.handle().trim(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ilyen handle már létezik.");
        }
        creator.apply(request);
        // flush, hogy a @PreUpdate lefusson és a válaszban már az új updatedAt legyen
        creatorRepository.saveAndFlush(creator);
        adminLog.log("UPDATE", "creator", id, creator.getHandle());
        return CreatorResponse.from(creator);
    }

    // a videói is törlődnek (on delete cascade); elrejtéshez inkább visible=false
    public void deleteCreator(Long id) {
        Creator creator = findCreator(id);
        creatorRepository.delete(creator);
        adminLog.log("DELETE", "creator", id, creator.getHandle());
    }

    // ---- videók ----

    @Transactional(readOnly = true)
    public PageResponse<MediaVideoResponse> listVideos(Long creatorId, Pageable pageable) {
        return PageResponse.from(videoRepository.findForAdmin(creatorId, pageable), MediaVideoResponse::from);
    }

    public MediaVideoResponse createVideo(MediaVideoRequest request) {
        if (videoRepository.existsByPlatformAndExternalId(request.platform(), request.externalId().trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ez a videó már szerepel.");
        }
        MediaVideo video = new MediaVideo();
        video.apply(request, creatorFor(request));
        videoRepository.save(video);
        adminLog.log("CREATE", "media_video", video.getId(), video.getTitle());
        return MediaVideoResponse.from(video);
    }

    public MediaVideoResponse updateVideo(Long id, MediaVideoRequest request) {
        MediaVideo video = findVideo(id);
        if (videoRepository.existsByPlatformAndExternalIdAndIdNot(request.platform(), request.externalId().trim(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ez a videó már szerepel.");
        }
        video.apply(request, creatorFor(request));
        adminLog.log("UPDATE", "media_video", id, video.getTitle());
        return MediaVideoResponse.from(video);
    }

    public void deleteVideo(Long id) {
        MediaVideo video = findVideo(id);
        videoRepository.delete(video);
        adminLog.log("DELETE", "media_video", id, video.getTitle());
    }

    // ---- partner jelentkezések ----

    @Transactional(readOnly = true)
    public PageResponse<CreatorApplicationResponse> listApplications(ApplicationStatus status, Pageable pageable) {
        var page = status == null
            ? applicationRepository.findAllByOrderByCreatedAtDesc(pageable)
            : applicationRepository.findByStatusOrderByCreatedAtDesc(status, pageable);
        return PageResponse.from(page, CreatorApplicationResponse::from);
    }

    public CreatorApplicationResponse setApplicationStatus(Long id, ApplicationStatus status) {
        CreatorApplication application = applicationRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nincs ilyen jelentkezés."));
        ApplicationStatus old = application.getStatus();
        application.setStatus(status);
        adminLog.log("STATUS", "creator_application", id, old + " -> " + status + " (" + application.getName() + ")");
        return CreatorApplicationResponse.from(application);
    }

    // ---- segédek ----

    private Creator findCreator(Long id) {
        return creatorRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nincs ilyen tartalomgyártó."));
    }

    private MediaVideo findVideo(Long id) {
        return videoRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nincs ilyen videó."));
    }

    private Creator creatorFor(MediaVideoRequest request) {
        if (request.creatorId() == null) {
            return null;
        }
        return creatorRepository.findById(request.creatorId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nincs ilyen tartalomgyártó."));
    }
}
