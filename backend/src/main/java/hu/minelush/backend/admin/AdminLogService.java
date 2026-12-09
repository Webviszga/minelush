package hu.minelush.backend.admin;

import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import hu.minelush.backend.auth.AuthController;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

// Az admin műveletek naplózása. A hívó tranzakciójában fut, így ha a módosítás
// visszagörgetődik, a naplóbejegyzés is.
@Service
public class AdminLogService {
    private final AdminLogRepository repository;

    public AdminLogService(AdminLogRepository repository) {
        this.repository = repository;
    }

    // pl. log("CREATE", "creator", 5, "grekkyofficial")
    public void log(String action, String entity, Object entityId, String detail) {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes())
            .getRequest();
        HttpSession session = request.getSession(false);
        String actor = session != null && session.getAttribute(AuthController.SESSION_USER) instanceof String u
            ? u : "?";
        repository.save(new AdminLog(
            cut(actor, 16),
            cut(action, 40),
            cut(entity, 40),
            entityId == null ? null : cut(entityId.toString(), 80),
            cut(detail, 300),
            cut(request.getRemoteAddr(), 45)));
    }

    private static String cut(String value, int max) {
        return value == null || value.length() <= max ? value : value.substring(0, max);
    }
}
