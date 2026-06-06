package com.example.doan_muabantuixach.config;

import com.example.doan_muabantuixach.entity.NguoiDung;
import com.example.doan_muabantuixach.service.CurrentUserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AdminAuthorizationInterceptor implements HandlerInterceptor {
    private final CurrentUserService currentUserService;

    public AdminAuthorizationInterceptor(CurrentUserService currentUserService) {
        this.currentUserService = currentUserService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        NguoiDung currentUser = getCurrentUser(request);
        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/?authError=loginRequired");
            return false;
        }

        if (!currentUserService.isAdmin(currentUser)) {
            response.sendRedirect(request.getContextPath() + "/?authError=forbidden");
            return false;
        }

        return true;
    }

    private NguoiDung getCurrentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }

        return currentUserService.getCurrentUser(session);
    }
}
