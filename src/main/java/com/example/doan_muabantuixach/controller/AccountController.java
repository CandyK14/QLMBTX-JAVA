package com.example.doan_muabantuixach.controller;

import com.example.doan_muabantuixach.entity.DiaChi;
import com.example.doan_muabantuixach.entity.NguoiDung;
import com.example.doan_muabantuixach.repository.DiaChiRepository;
import com.example.doan_muabantuixach.repository.GioHangRepository;
import com.example.doan_muabantuixach.repository.NguoiDungRepository;
import com.example.doan_muabantuixach.service.CurrentUserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class AccountController {
    private final NguoiDungRepository nguoiDungRepository;
    private final DiaChiRepository diaChiRepository;
    private final GioHangRepository gioHangRepository;
    private final CurrentUserService currentUserService;

    public AccountController(
            NguoiDungRepository nguoiDungRepository,
            DiaChiRepository diaChiRepository,
            GioHangRepository gioHangRepository,
            CurrentUserService currentUserService
    ) {
        this.nguoiDungRepository = nguoiDungRepository;
        this.diaChiRepository = diaChiRepository;
        this.gioHangRepository = gioHangRepository;
        this.currentUserService = currentUserService;
    }

    @ModelAttribute("cartCount")
    public long cartCount(HttpSession session) {
        Integer currentUserId = currentUserService.getCurrentUserId(session);
        return currentUserId == null ? 0 : gioHangRepository.countByNguoiDung_MaNguoiDung(currentUserId);
    }

    @ModelAttribute("currentUser")
    public NguoiDung currentUser(HttpSession session) {
        return currentUserService.getCurrentUser(session);
    }

    @GetMapping("/tai-khoan")
    public String account(
            @RequestParam(required = false) Integer suaDiaChi,
            @RequestParam(required = false) String addressRequired,
            Model model,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        NguoiDung currentUser = requireLogin(session, redirectAttributes);
        if (currentUser == null) {
            return "redirect:/#dang-nhap";
        }

        if ("true".equals(addressRequired)) {
            model.addAttribute("error", "Vui lòng thêm địa chỉ giao hàng trước khi đặt hàng.");
        }

        List<DiaChi> diaChis = diaChiRepository.findByNguoiDung_MaNguoiDungAndTrangThaiOrderByLaMacDinhDesc(
                currentUser.getMaNguoiDung(),
                "Hoạt Động"
        );
        DiaChi diaChiForm = suaDiaChi == null
                ? createDefaultAddress(currentUser)
                : diaChiRepository.findByMaDiaChiAndNguoiDung_MaNguoiDung(suaDiaChi, currentUser.getMaNguoiDung())
                .filter(diaChi -> "Hoạt Động".equalsIgnoreCase(diaChi.getTrangThai()))
                .orElseGet(() -> createDefaultAddress(currentUser));

        model.addAttribute("diaChis", diaChis);
        model.addAttribute("diaChiForm", diaChiForm);
        return "shop/account";
    }

    @PostMapping("/tai-khoan/cap-nhat")
    @Transactional
    public String updateProfile(
            @RequestParam String hoTen,
            @RequestParam(required = false) String soDienThoai,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        NguoiDung currentUser = requireLogin(session, redirectAttributes);
        if (currentUser == null) {
            return "redirect:/#dang-nhap";
        }

        String normalizedName = hoTen.trim();
        String normalizedPhone = soDienThoai == null || soDienThoai.isBlank() ? null : soDienThoai.trim();
        if (normalizedName.isBlank()) {
            redirectAttributes.addFlashAttribute("error", "Họ tên không được để trống.");
            return "redirect:/tai-khoan";
        }

        if (normalizedPhone != null
                && !normalizedPhone.equals(currentUser.getSoDienThoai())
                && nguoiDungRepository.existsBySoDienThoai(normalizedPhone)) {
            redirectAttributes.addFlashAttribute("error", "Số điện thoại đã được sử dụng.");
            return "redirect:/tai-khoan";
        }

        currentUser.setHoTen(normalizedName);
        currentUser.setSoDienThoai(normalizedPhone);
        nguoiDungRepository.save(currentUser);
        redirectAttributes.addFlashAttribute("success", "Đã cập nhật thông tin cá nhân.");
        return "redirect:/tai-khoan";
    }

    @PostMapping("/tai-khoan/dia-chi/luu")
    @Transactional
    public String saveAddress(
            @RequestParam(required = false) Integer maDiaChi,
            @RequestParam String tenNguoiNhan,
            @RequestParam String soDienThoai,
            @RequestParam String soNhaDuong,
            @RequestParam String phuongXa,
            @RequestParam String quanHuyen,
            @RequestParam String tinhThanhPho,
            @RequestParam(defaultValue = "false") boolean laMacDinh,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        NguoiDung currentUser = requireLogin(session, redirectAttributes);
        if (currentUser == null) {
            return "redirect:/#dang-nhap";
        }

        if (isBlank(tenNguoiNhan, soDienThoai, soNhaDuong, phuongXa, quanHuyen, tinhThanhPho)) {
            redirectAttributes.addFlashAttribute("error", "Vui lòng nhập đầy đủ thông tin địa chỉ.");
            return "redirect:/tai-khoan";
        }

        List<DiaChi> activeAddresses = diaChiRepository.findByNguoiDung_MaNguoiDungAndTrangThaiOrderByLaMacDinhDesc(
                currentUser.getMaNguoiDung(),
                "Hoạt Động"
        );
        boolean shouldBeDefault = laMacDinh || activeAddresses.isEmpty();
        DiaChi diaChi = maDiaChi == null
                ? new DiaChi()
                : diaChiRepository.findByMaDiaChiAndNguoiDung_MaNguoiDung(maDiaChi, currentUser.getMaNguoiDung()).orElse(null);
        if (diaChi == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy địa chỉ cần sửa.");
            return "redirect:/tai-khoan";
        }

        diaChi.setNguoiDung(currentUser);
        diaChi.setTenNguoiNhan(tenNguoiNhan.trim());
        diaChi.setSoDienThoai(soDienThoai.trim());
        diaChi.setSoNhaDuong(soNhaDuong.trim());
        diaChi.setPhuongXa(phuongXa.trim());
        diaChi.setQuanHuyen(quanHuyen.trim());
        diaChi.setTinhThanhPho(tinhThanhPho.trim());
        diaChi.setTrangThai("Hoạt Động");
        diaChi.setLaMacDinh(shouldBeDefault);

        if (shouldBeDefault) {
            clearDefaultAddress(currentUser.getMaNguoiDung(), diaChi.getMaDiaChi());
        }

        diaChiRepository.save(diaChi);
        redirectAttributes.addFlashAttribute("success", "Đã lưu địa chỉ giao hàng.");
        return "redirect:/tai-khoan";
    }

    @PostMapping("/tai-khoan/dia-chi/mac-dinh")
    @Transactional
    public String setDefaultAddress(
            @RequestParam Integer maDiaChi,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        NguoiDung currentUser = requireLogin(session, redirectAttributes);
        if (currentUser == null) {
            return "redirect:/#dang-nhap";
        }

        DiaChi selectedAddress = diaChiRepository
                .findByMaDiaChiAndNguoiDung_MaNguoiDung(maDiaChi, currentUser.getMaNguoiDung())
                .filter(diaChi -> "Hoạt Động".equalsIgnoreCase(diaChi.getTrangThai()))
                .orElse(null);
        if (selectedAddress == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy địa chỉ.");
            return "redirect:/tai-khoan";
        }

        clearDefaultAddress(currentUser.getMaNguoiDung(), maDiaChi);
        selectedAddress.setLaMacDinh(true);
        diaChiRepository.save(selectedAddress);
        redirectAttributes.addFlashAttribute("success", "Đã đặt địa chỉ mặc định.");
        return "redirect:/tai-khoan";
    }

    @PostMapping("/tai-khoan/dia-chi/xoa")
    @Transactional
    public String deleteAddress(
            @RequestParam Integer maDiaChi,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        NguoiDung currentUser = requireLogin(session, redirectAttributes);
        if (currentUser == null) {
            return "redirect:/#dang-nhap";
        }

        DiaChi diaChi = diaChiRepository.findByMaDiaChiAndNguoiDung_MaNguoiDung(maDiaChi, currentUser.getMaNguoiDung()).orElse(null);
        if (diaChi == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy địa chỉ.");
            return "redirect:/tai-khoan";
        }

        diaChi.setTrangThai("Đã Xóa");
        diaChi.setLaMacDinh(false);
        diaChiRepository.save(diaChi);
        ensureDefaultAddress(currentUser.getMaNguoiDung());
        redirectAttributes.addFlashAttribute("success", "Đã xóa địa chỉ.");
        return "redirect:/tai-khoan";
    }

    private void clearDefaultAddress(Integer currentUserId, Integer exceptAddressId) {
        List<DiaChi> diaChis = diaChiRepository.findByNguoiDung_MaNguoiDungAndTrangThaiOrderByLaMacDinhDesc(currentUserId, "Hoạt Động");
        for (DiaChi diaChi : diaChis) {
            if (!diaChi.getMaDiaChi().equals(exceptAddressId)) {
                diaChi.setLaMacDinh(false);
                diaChiRepository.save(diaChi);
            }
        }
    }

    private void ensureDefaultAddress(Integer currentUserId) {
        List<DiaChi> diaChis = diaChiRepository.findByNguoiDung_MaNguoiDungAndTrangThaiOrderByLaMacDinhDesc(currentUserId, "Hoạt Động");
        if (diaChis.stream().noneMatch(diaChi -> Boolean.TRUE.equals(diaChi.getLaMacDinh())) && !diaChis.isEmpty()) {
            DiaChi firstAddress = diaChis.get(0);
            firstAddress.setLaMacDinh(true);
            diaChiRepository.save(firstAddress);
        }
    }

    private DiaChi createDefaultAddress(NguoiDung currentUser) {
        DiaChi diaChi = new DiaChi();
        diaChi.setTenNguoiNhan(currentUser.getHoTen());
        diaChi.setSoDienThoai(currentUser.getSoDienThoai());
        return diaChi;
    }

    private NguoiDung requireLogin(HttpSession session, RedirectAttributes redirectAttributes) {
        NguoiDung currentUser = currentUserService.getCurrentUser(session);
        if (currentUser == null) {
            currentUserService.logout(session);
            currentUserService.rememberReturnTo(session, "/tai-khoan");
            redirectAttributes.addFlashAttribute("error", "Vui lòng đăng nhập để tiếp tục.");
        }

        return currentUser;
    }

    private boolean isBlank(String... values) {
        for (String value : values) {
            if (value == null || value.isBlank()) {
                return true;
            }
        }

        return false;
    }
}
