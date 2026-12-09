package hu.minelush.backend.media;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import hu.minelush.backend.common.PageResponse;
import jakarta.validation.Valid;

// Media Hub kezelése az admin panelből. A belépést és az ADMIN szerepkört
// az AdminInterceptor ellenőrzi minden /api/admin/** kérésnél.
@RestController
@RequestMapping("/api/admin")
public class MediaAdminController {
    private final MediaAdminService service;

    public MediaAdminController(MediaAdminService service) {
        this.service = service;
    }

    // ---- tartalomgyártók ----

    @GetMapping("/creators")
    public List<CreatorResponse> listCreators() {
        return service.listCreators();
    }

    @PostMapping("/creators")
    @ResponseStatus(HttpStatus.CREATED)
    public CreatorResponse createCreator(@Valid @RequestBody CreatorRequest request) {
        return service.createCreator(request);
    }

    @PutMapping("/creators/{id}")
    public CreatorResponse updateCreator(@PathVariable Long id, @Valid @RequestBody CreatorRequest request) {
        return service.updateCreator(id, request);
    }

    @DeleteMapping("/creators/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCreator(@PathVariable Long id) {
        service.deleteCreator(id);
    }

    // ---- videók ----

    // /api/admin/videos?creatorId=3&page=0&size=20
    @GetMapping("/videos")
    public PageResponse<MediaVideoResponse> listVideos(
        @RequestParam(required = false) Long creatorId,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size) {
        return service.listVideos(creatorId, PageResponse.pageable(page, size));
    }

    @PostMapping("/videos")
    @ResponseStatus(HttpStatus.CREATED)
    public MediaVideoResponse createVideo(@Valid @RequestBody MediaVideoRequest request) {
        return service.createVideo(request);
    }

    @PutMapping("/videos/{id}")
    public MediaVideoResponse updateVideo(@PathVariable Long id, @Valid @RequestBody MediaVideoRequest request) {
        return service.updateVideo(id, request);
    }

    @DeleteMapping("/videos/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteVideo(@PathVariable Long id) {
        service.deleteVideo(id);
    }

    // ---- partner jelentkezések ----

    // /api/admin/creator-applications?status=PENDING
    @GetMapping("/creator-applications")
    public PageResponse<CreatorApplicationResponse> listApplications(
        @RequestParam(required = false) ApplicationStatus status,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size) {
        return service.listApplications(status, PageResponse.pageable(page, size));
    }

    @PatchMapping("/creator-applications/{id}")
    public CreatorApplicationResponse setApplicationStatus(
        @PathVariable Long id,
        @Valid @RequestBody ApplicationStatusRequest request) {
        return service.setApplicationStatus(id, request.status());
    }
}
