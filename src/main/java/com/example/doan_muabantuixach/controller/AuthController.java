package com.example.doan_muabantuixach.controller;

import com.example.doan_muabantuixach.entity.NguoiDung;
import com.example.doan_muabantuixach.repository.NguoiDungRepository;
import com.example.doan_muabantuixach.service.CurrentUserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {
    private final NguoiDungRepository nguoiDungRepository;
    private final CurrentUserService currentUserService;

    public AuthController(NguoiDungRepository nguoiDungRepository, CurrentUserService currentUserService) {
        this.nguoiDungRepository = nguoiDungRepository;
        this.currentUserService = currentUserService;
    }

    @PostMapping("/dang-nhap")
    public String login(
            @RequestParam String email,
            @RequestParam String matKhau,
            @RequestParam(required = false) String returnTo,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        currentUserService.rememberReturnTo(session, returnTo);
        NguoiDung nguoiDung = nguoiDungRepository.findByEmailIgnoreCase(email.trim()).orElse(null);
        if (nguoiDung == null || !nguoiDung.getMatKhauHash().equals(matKhau)) {
            // Đổi thành loginError
            redirectAttributes.addFlashAttribute("loginError", "Email hoặc mật khẩu không đúng.");
            return "redirect:/#dang-nhap";
        }

        if (!"Hoạt Động".equalsIgnoreCase(nguoiDung.getTrangThai())) {
            // Đổi thành loginError
            redirectAttributes.addFlashAttribute("loginError", "Tài khoản đang bị tạm khóa.");
            return "redirect:/#dang-nhap";
        }

        currentUserService.login(session, nguoiDung);
        redirectAttributes.addFlashAttribute("success", "Đăng nhập thành công.");
        if ("Admin".equalsIgnoreCase(nguoiDung.getVaiTro())) {
            return "redirect:/admin/san-pham";
        }

        return "redirect:" + currentUserService.consumeReturnTo(session);
    }

    @PostMapping("/dang-ky")
    @Transactional
    public String register(
            @RequestParam String hoTen,
            @RequestParam String email,
            @RequestParam String matKhau,
            @RequestParam(required = false) String soDienThoai,
            @RequestParam(required = false) String returnTo,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        currentUserService.rememberReturnTo(session, returnTo);
        String normalizedEmail = email.trim().toLowerCase();
        if (normalizedEmail.isBlank() || hoTen.trim().isBlank() || matKhau.isBlank()) {

            redirectAttributes.addFlashAttribute("registerError", "Vui lòng nhập đủ họ tên, email và mật khẩu.");
            return "redirect:/#dang-ky";
        }

        if (nguoiDungRepository.existsByEmailIgnoreCase(normalizedEmail)) {

            redirectAttributes.addFlashAttribute("registerError", "Email đã được sử dụng.");
            return "redirect:/#dang-ky";
        }

        String normalizedPhone = soDienThoai == null || soDienThoai.isBlank() ? null : soDienThoai.trim();
        if (normalizedPhone != null) {
            if (!normalizedPhone.matches("^\\d{10}$")) {

                redirectAttributes.addFlashAttribute("registerError", "Số điện thoại không hợp lệ. Vui lòng nhập đúng 10 số.");
                return "redirect:/#dang-ky";
            }

            if (nguoiDungRepository.existsBySoDienThoai(normalizedPhone)) {
                // Đổi thành registerError
                redirectAttributes.addFlashAttribute("registerError", "Số điện thoại đã được sử dụng.");
                return "redirect:/#dang-ky";
            }
        }

        NguoiDung nguoiDung = new NguoiDung();
        nguoiDung.setHoTen(hoTen.trim());
        nguoiDung.setEmail(normalizedEmail);
        nguoiDung.setMatKhauHash(matKhau);
        nguoiDung.setSoDienThoai(normalizedPhone);
        nguoiDung.setVaiTro("Người Dùng");
        nguoiDung.setTrangThai("Hoạt Động");
        nguoiDung = nguoiDungRepository.save(nguoiDung);

        currentUserService.login(session, nguoiDung);
        redirectAttributes.addFlashAttribute("success", "Đăng ký thành công.");
        return "redirect:" + currentUserService.consumeReturnTo(session);
    }

    @PostMapping("/dang-xuat")
    public String logout(HttpSession session, RedirectAttributes redirectAttributes) {
        currentUserService.logout(session);
        redirectAttributes.addFlashAttribute("success", "Đã đăng xuất.");
        return "redirect:/";
    }
}