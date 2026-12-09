package hu.minelush.backend.admin;

import java.time.Instant;

import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import hu.minelush.backend.common.PageResponse;

@RestController
@RequestMapping("/api/admin/logs")
public class AdminLogController {
    private final AdminLogRepository repository;

    public AdminLogController(AdminLogRepository repository) {
        this.repository = repository;
    }

    public record AdminLogResponse(
        Long id, String actor, String action, String entity, String entityId,
        String detail, String ip, Instant createdAt) {
        static AdminLogResponse from(AdminLog log) {
            return new AdminLogResponse(log.getId(), log.getActor(), log.getAction(), log.getEntity(),
                log.getEntityId(), log.getDetail(), log.getIp(), log.getCreatedAt());
        }
    }

    // /api/admin/logs?entity=creator&page=0&size=50
    @GetMapping
    public PageResponse<AdminLogResponse> list(
        @RequestParam(required = false) String entity,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "50") int size) {
        Pageable pageable = PageResponse.pageable(page, size);
        var result = entity == null
            ? repository.findAllByOrderByCreatedAtDescIdDesc(pageable)
            : repository.findByEntityOrderByCreatedAtDescIdDesc(entity, pageable);
        return PageResponse.from(result, AdminLogResponse::from);
    }
}
