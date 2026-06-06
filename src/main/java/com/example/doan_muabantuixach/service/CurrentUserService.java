package com.example.doan_muabantuixach.service;

import com.example.doan_muabantuixach.entity.NguoiDung;
import com.example.doan_muabantuixach.repository.NguoiDungRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {
    private static final String SESSION_USER_ID = "currentUserId";
    private static final String SESSION_RETURN_TO = "returnTo";

    private final NguoiDungRepository nguoiDungRepository;

    public CurrentUserService(NguoiDungRepository nguoiDungRepository) {
        this.nguoiDungRepository = nguoiDungRepository;
    }

    public void login(HttpSession session, NguoiDung nguoiDung) {
        session.setAttribute(SESSION_USER_ID, nguoiDung.getMaNguoiDung());
    }

    public void logout(HttpSession session) {
        session.removeAttribute(SESSION_USER_ID);
        session.removeAttribute(SESSION_RETURN_TO);
    }

    public Integer getCurrentUserId(HttpSession session) {
        if (session == null) {
            return null;
        }

        Object value = session.getAttribute(SESSION_USER_ID);
        return value instanceof Integer ? (Integer) value : null;
    }

    public NguoiDung getCurrentUser(HttpSession session) {
        Integer currentUserId = getCurrentUserId(session);
        return currentUserId == null ? null : nguoiDungRepository.findById(currentUserId).orElse(null);
    }

    public boolean isActive(NguoiDung nguoiDung) {
        return nguoiDung != null && "Hoạt Động".equalsIgnoreCase(nguoiDung.getTrangThai());
    }

    public boolean isAdmin(NguoiDung nguoiDung) {
        return isActive(nguoiDung) && "Admin".equalsIgnoreCase(nguoiDung.getVaiTro());
    }

    public void rememberReturnTo(HttpSession session, String returnTo) {
        if (session != null && isSafeReturnTo(returnTo)) {
            session.setAttribute(SESSION_RETURN_TO, returnTo);
        }
    }

    public String consumeReturnTo(HttpSession session) {
        if (session == null) {
            return "/";
        }

        Object value = session.getAttribute(SESSION_RETURN_TO);
        session.removeAttribute(SESSION_RETURN_TO);
        return value instanceof String returnTo && isSafeReturnTo(returnTo) ? returnTo : "/";
    }

    private boolean isSafeReturnTo(String returnTo) {
        return returnTo != null && returnTo.startsWith("/") && !returnTo.startsWith("//");
    }
}
