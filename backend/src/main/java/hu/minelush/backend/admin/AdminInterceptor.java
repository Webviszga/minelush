package hu.minelush.backend.admin;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerInterceptor;

import hu.minelush.backend.auth.AuthController;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

// Minden /api/admin/** kérés előtt lefut: csak bejelentkezett ADMIN mehet tovább
@Component
public class AdminInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        HttpSession session = request.getSession(false);
        if (session == null || !(session.getAttribute(AuthController.SESSION_USER) instanceof String)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Nincs bejelentkezve.");
        }
        if (!AuthController.ROLE_ADMIN.equals(session.getAttribute(AuthController.SESSION_ROLE))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Ehhez admin jogosultság kell.");
        }
        return true;
    }
}
