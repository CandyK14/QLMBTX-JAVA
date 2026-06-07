package com.example.doan_muabantuixach.controller;

import com.example.doan_muabantuixach.entity.BienTheSanPham;
import com.example.doan_muabantuixach.entity.ChiTietDonHang;
import com.example.doan_muabantuixach.entity.DanhGia;
import com.example.doan_muabantuixach.entity.DiaChi;
import com.example.doan_muabantuixach.entity.DonHang;
import com.example.doan_muabantuixach.entity.GioHang;
import com.example.doan_muabantuixach.entity.LichSuDonHang;
import com.example.doan_muabantuixach.entity.MaKhuyenMai;
import com.example.doan_muabantuixach.entity.NguoiDung;
import com.example.doan_muabantuixach.entity.PhieuDoiTra;
import com.example.doan_muabantuixach.entity.SanPham;
import com.example.doan_muabantuixach.repository.BienTheSanPhamRepository;
import com.example.doan_muabantuixach.repository.ChiTietDonHangRepository;
import com.example.doan_muabantuixach.repository.DanhGiaRepository;
import com.example.doan_muabantuixach.repository.DanhMucRepository;
import com.example.doan_muabantuixach.repository.DiaChiRepository;
import com.example.doan_muabantuixach.repository.DonHangRepository;
import com.example.doan_muabantuixach.repository.GioHangRepository;
import com.example.doan_muabantuixach.repository.LichSuDonHangRepository;
import com.example.doan_muabantuixach.repository.MaKhuyenMaiRepository;
import com.example.doan_muabantuixach.repository.NguoiDungRepository;
import com.example.doan_muabantuixach.repository.PhieuDoiTraRepository;
import com.example.doan_muabantuixach.repository.SanPhamRepository;
import com.example.doan_muabantuixach.repository.ThuongHieuRepository;
import com.example.doan_muabantuixach.service.CurrentUserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Controller
public class ShopController {
    private static final BigDecimal DEFAULT_SHIPPING_FEE = BigDecimal.valueOf(30000);
    private static final int RETURN_REQUEST_DAYS = 7;

    private final SanPhamRepository sanPhamRepository;
    private final BienTheSanPhamRepository bienTheSanPhamRepository;
    private final GioHangRepository gioHangRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final DiaChiRepository diaChiRepository;
    private final DonHangRepository donHangRepository;
    private final ChiTietDonHangRepository chiTietDonHangRepository;
    private final MaKhuyenMaiRepository maKhuyenMaiRepository;
    private final LichSuDonHangRepository lichSuDonHangRepository;
    private final DanhGiaRepository danhGiaRepository;
    private final DanhMucRepository danhMucRepository;
    private final ThuongHieuRepository thuongHieuRepository;
    private final PhieuDoiTraRepository phieuDoiTraRepository;
    private final CurrentUserService currentUserService;

    public ShopController(
            SanPhamRepository sanPhamRepository,
            BienTheSanPhamRepository bienTheSanPhamRepository,
            GioHangRepository gioHangRepository,
            NguoiDungRepository nguoiDungRepository,
            DiaChiRepository diaChiRepository,
            DonHangRepository donHangRepository,
            ChiTietDonHangRepository chiTietDonHangRepository,
            MaKhuyenMaiRepository maKhuyenMaiRepository,
            LichSuDonHangRepository lichSuDonHangRepository,
            DanhGiaRepository danhGiaRepository,
            DanhMucRepository danhMucRepository,
            ThuongHieuRepository thuongHieuRepository,
            PhieuDoiTraRepository phieuDoiTraRepository,
            CurrentUserService currentUserService
    ) {
        this.sanPhamRepository = sanPhamRepository;
        this.bienTheSanPhamRepository = bienTheSanPhamRepository;
        this.gioHangRepository = gioHangRepository;
        this.nguoiDungRepository = nguoiDungRepository;
        this.diaChiRepository = diaChiRepository;
        this.donHangRepository = donHangRepository;
        this.chiTietDonHangRepository = chiTietDonHangRepository;
        this.maKhuyenMaiRepository = maKhuyenMaiRepository;
        this.lichSuDonHangRepository = lichSuDonHangRepository;
        this.danhGiaRepository = danhGiaRepository;
        this.danhMucRepository = danhMucRepository;
        this.thuongHieuRepository = thuongHieuRepository;
        this.phieuDoiTraRepository = phieuDoiTraRepository;
        this.currentUserService = currentUserService;
    }

    @ModelAttribute("cartCount")
    public long cartCount(HttpSession session) {
        NguoiDung currentUser = currentUserService.getCurrentUser(session);
        if (currentUser == null || currentUserService.isAdmin(currentUser)) {
            return 0;
        }
        return gioHangRepository.countByNguoiDung_MaNguoiDung(currentUser.getMaNguoiDung());
    }

    @ModelAttribute("currentUser")
    public NguoiDung currentUser(HttpSession session) {
        return currentUserService.getCurrentUser(session);
    }

    @GetMapping("/")
    public String home(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(required = false) Integer maDanhMuc,
            @RequestParam(required = false) Integer maThuongHieu,
            @RequestParam(required = false) BigDecimal giaTu,
            @RequestParam(required = false) BigDecimal giaDen,
            @RequestParam(required = false) String tinhTrang,
            @RequestParam(defaultValue = "newest") String sapXep,
            @RequestParam(required = false) String authError,
            Model model
    ) {
        List<SanPham> sanPhams = keyword.isBlank()
                ? sanPhamRepository.findByTrangThaiOrderByMaSanPhamDesc("Hoạt Động")
                : sanPhamRepository.findByTenSanPhamContainingIgnoreCaseAndTrangThaiOrderByMaSanPhamDesc(keyword, "Hoạt Động");
        sanPhams = filterAndSortProducts(sanPhams, maDanhMuc, maThuongHieu, giaTu, giaDen, tinhTrang, sapXep);

        if ("loginRequired".equals(authError)) {
            model.addAttribute("error", "Vui lòng đăng nhập bằng tài khoản Admin để vào trang quản trị.");
        } else if ("forbidden".equals(authError)) {
            model.addAttribute("error", "Tài khoản của bạn không có quyền vào trang quản trị.");
        }

        model.addAttribute("keyword", keyword);
        model.addAttribute("maDanhMuc", maDanhMuc);
        model.addAttribute("maThuongHieu", maThuongHieu);
        model.addAttribute("giaTu", giaTu);
        model.addAttribute("giaDen", giaDen);
        model.addAttribute("tinhTrang", tinhTrang);
        model.addAttribute("sapXep", sapXep);
        model.addAttribute("sanPhams", sanPhams);
        model.addAttribute("danhMucs", danhMucRepository.findByTrangThaiOrderByTenDanhMucAsc("Hoạt Động"));
        model.addAttribute("thuongHieus", thuongHieuRepository.findByTrangThaiOrderByTenThuongHieuAsc("Hoạt Động"));
        return "shop/index";
    }

    @GetMapping("/san-pham/{id}")
    public String detail(
            @PathVariable Integer id,
            @RequestParam(required = false) Integer maBienThe,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        SanPham sanPham = sanPhamRepository.findByMaSanPhamAndTrangThai(id, "Hoạt Động").orElse(null);
        if (sanPham == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy sản phẩm.");
            return "redirect:/";
        }

        BienTheSanPham selectedBienThe = sanPham.getBienTheSanPhams().stream()
                .filter(bienThe -> Objects.equals(bienThe.getMaBienThe(), maBienThe))
                .findFirst()
                .orElse(sanPham.getBienTheChinh());
        List<DanhGia> danhGias = danhGiaRepository.findBySanPham_MaSanPhamOrderByMaDanhGiaDesc(id);
        model.addAttribute("sanPham", sanPham);
        model.addAttribute("selectedBienThe", selectedBienThe);
        model.addAttribute("danhGias", danhGias);
        return "shop/detail";
    }

    @PostMapping("/gio-hang/them")
    @Transactional
    public String addToCart(
            @RequestParam Integer maBienThe,
            @RequestParam(defaultValue = "1") Integer soLuong,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        NguoiDung currentUser = currentUserService.getCurrentUser(session);
        if (currentUser == null) {
            BienTheSanPham bienThe = bienTheSanPhamRepository.findById(maBienThe).orElse(null);
            String returnTo = bienThe == null ? "/" : "/san-pham/" + bienThe.getSanPham().getMaSanPham();
            currentUserService.rememberReturnTo(session, returnTo);
            redirectAttributes.addFlashAttribute("error", "Vui lòng đăng nhập để thêm sản phẩm vào giỏ hàng.");
            return "redirect:" + returnTo + "#dang-nhap";
        }
        if (currentUserService.isAdmin(currentUser)) {
            redirectAttributes.addFlashAttribute("error", "Tài khoản Admin chỉ dùng để quản trị, không được mua hàng.");
            return "redirect:/admin/san-pham";
        }

        BienTheSanPham bienThe = bienTheSanPhamRepository
                .findByMaBienTheAndTrangThai(maBienThe, "Hoạt Động")
                .orElse(null);

        if (bienThe == null || !hasStock(bienThe)) {
            redirectAttributes.addFlashAttribute("error", "Biến thể sản phẩm không khả dụng.");
            return "redirect:/";
        }

        int quantity = Math.max(1, soLuong);
        GioHang gioHang = gioHangRepository
                .findByNguoiDung_MaNguoiDungAndBienThe_MaBienThe(currentUser.getMaNguoiDung(), maBienThe)
                .orElseGet(GioHang::new);
        int currentCartQuantity = gioHang.getMaMucGioHang() == null ? 0 : gioHang.getSoLuong();
        int newCartQuantity = currentCartQuantity + quantity;
        if (newCartQuantity > availableStock(bienThe)) {
            redirectAttributes.addFlashAttribute("error", "Số lượng trong giỏ hàng vượt quá tồn kho. Tồn hiện tại: " + availableStock(bienThe));
            return "redirect:/san-pham/" + bienThe.getSanPham().getMaSanPham();
        }

        if (gioHang.getMaMucGioHang() == null) {
            gioHang.setNguoiDung(currentUser);
            gioHang.setBienThe(bienThe);
        }
        gioHang.setSoLuong(newCartQuantity);

        gioHangRepository.save(gioHang);
        redirectAttributes.addFlashAttribute("success", "Đã thêm sản phẩm vào giỏ hàng.");
        return "redirect:/gio-hang";
    }

    @GetMapping("/gio-hang")
    public String cart(Model model, HttpSession session, RedirectAttributes redirectAttributes) {
        Integer currentUserId = requireLogin(session, redirectAttributes, "/gio-hang");
        if (currentUserId == null) {
            return "redirect:/#dang-nhap";
        }

        List<GioHang> gioHangs = gioHangRepository.findByNguoiDung_MaNguoiDungOrderByNgayThemDesc(currentUserId);
        model.addAttribute("gioHangs", gioHangs);
        model.addAttribute("tongTien", calculateCartTotal(gioHangs));
        model.addAttribute("diaChis", diaChiRepository.findByNguoiDung_MaNguoiDungAndTrangThaiOrderByLaMacDinhDesc(currentUserId, "Hoạt Động"));
        return "shop/cart";
    }

    @PostMapping("/gio-hang/cap-nhat")
    @Transactional
    public String updateCart(@RequestParam Integer maMucGioHang, @RequestParam Integer soLuong, HttpSession session, RedirectAttributes redirectAttributes) {
        Integer currentUserId = requireLogin(session, redirectAttributes, "/gio-hang");
        if (currentUserId == null) {
            return "redirect:/#dang-nhap";
        }

        GioHang gioHang = gioHangRepository.findById(maMucGioHang).orElse(null);
        if (gioHang == null || !gioHang.getNguoiDung().getMaNguoiDung().equals(currentUserId)) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy sản phẩm trong giỏ hàng.");
            return "redirect:/gio-hang";
        }

        int stock = availableStock(gioHang.getBienThe());
        if (stock <= 0) {
            redirectAttributes.addFlashAttribute("error", "Sản phẩm này đã hết hàng. Vui lòng xóa khỏi giỏ hàng.");
            return "redirect:/gio-hang";
        }

        int safeQuantity = Math.max(1, soLuong);
        gioHang.setSoLuong(Math.min(safeQuantity, stock));
        gioHangRepository.save(gioHang);
        redirectAttributes.addFlashAttribute("success", "Đã cập nhật giỏ hàng theo tồn kho hiện tại.");
        return "redirect:/gio-hang";
    }

    @PostMapping("/gio-hang/xoa")
    @Transactional
    public String removeCartItem(@RequestParam Integer maMucGioHang, HttpSession session, RedirectAttributes redirectAttributes) {
        Integer currentUserId = requireLogin(session, redirectAttributes, "/gio-hang");
        if (currentUserId == null) {
            return "redirect:/#dang-nhap";
        }

        gioHangRepository.deleteByNguoiDung_MaNguoiDungAndMaMucGioHang(currentUserId, maMucGioHang);
        return "redirect:/gio-hang";
    }

    @PostMapping("/dat-hang")
    @Transactional
    public String checkout(
            @RequestParam(required = false) Integer maDiaChi,
            @RequestParam(defaultValue = "") String maCode,
            @RequestParam(defaultValue = "") String ghiChu,
            @RequestParam(required = false) List<Integer> selectedCartItemIds, // Nhận danh sách checkbox
            @RequestParam(defaultValue = "all") String checkoutType, // Phân biệt nút bấm
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        NguoiDung currentUser = currentUserService.getCurrentUser(session);
        if (currentUser == null) {
            currentUserService.rememberReturnTo(session, "/gio-hang");
            redirectAttributes.addFlashAttribute("error", "Vui lòng đăng nhập để đặt hàng.");
            return "redirect:/#dang-nhap";
        }
        if (currentUserService.isAdmin(currentUser)) {
            redirectAttributes.addFlashAttribute("error", "Tài khoản Admin chỉ dùng để quản trị, không được đặt hàng.");
            return "redirect:/admin/san-pham";
        }

        Integer currentUserId = currentUser.getMaNguoiDung();
        List<GioHang> allGioHangs = gioHangRepository.findByNguoiDung_MaNguoiDungOrderByNgayThemDesc(currentUserId);
        if (allGioHangs.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Giỏ hàng đang trống.");
            return "redirect:/gio-hang";
        }

        // Lọc ra các sản phẩm sẽ được đưa vào đơn hàng
        List<GioHang> gioHangsToCheckout;
        if ("selected".equals(checkoutType)) {
            if (selectedCartItemIds == null || selectedCartItemIds.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Vui lòng chọn ít nhất một sản phẩm để thanh toán.");
                return "redirect:/gio-hang";
            }
            gioHangsToCheckout = allGioHangs.stream()
                    .filter(item -> selectedCartItemIds.contains(item.getMaMucGioHang()))
                    .toList();
            if (gioHangsToCheckout.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Sản phẩm đã chọn không hợp lệ.");
                return "redirect:/gio-hang";
            }
        } else {
            gioHangsToCheckout = allGioHangs; // Thanh toán tất cả
        }

        if (!isCartStockValid(gioHangsToCheckout, redirectAttributes)) {
            return "redirect:/gio-hang";
        }

        boolean hasAddress = !diaChiRepository
                .findByNguoiDung_MaNguoiDungAndTrangThaiOrderByLaMacDinhDesc(currentUserId, "Hoạt Động")
                .isEmpty();
        if (!hasAddress) {
            redirectAttributes.addFlashAttribute("error", "Vui lòng thêm địa chỉ giao hàng trước khi đặt hàng.");
            return "redirect:/tai-khoan?addressRequired=true";
        }

        if (maDiaChi == null) {
            redirectAttributes.addFlashAttribute("error", "Vui lòng chọn địa chỉ giao hàng.");
            return "redirect:/gio-hang";
        }

        DiaChi diaChi = diaChiRepository.findById(maDiaChi).orElse(null);
        if (diaChi == null || !diaChi.getNguoiDung().getMaNguoiDung().equals(currentUserId)) {
            redirectAttributes.addFlashAttribute("error", "Địa chỉ giao hàng không hợp lệ.");
            return "redirect:/gio-hang";
        }

        // Tính tiền dựa trên danh sách các mục đã lọc
        BigDecimal tongTienHang = calculateCartTotal(gioHangsToCheckout);
        MaKhuyenMai khuyenMai = findValidCoupon(maCode, tongTienHang);
        BigDecimal giamGia = calculateDiscount(khuyenMai, tongTienHang);
        BigDecimal tongThanhToan = tongTienHang.add(DEFAULT_SHIPPING_FEE).subtract(giamGia);

        DonHang donHang = new DonHang();
        donHang.setNguoiDung(currentUser);
        donHang.setDiaChiGiao(diaChi);
        donHang.setTongTienHang(tongTienHang);
        donHang.setPhiVanChuyen(DEFAULT_SHIPPING_FEE);
        donHang.setSoTienGiamGia(giamGia);
        donHang.setTongThanhToan(tongThanhToan);
        donHang.setMaKhuyenMai(khuyenMai);
        donHang.setGhiChu(ghiChu);
        donHang = donHangRepository.save(donHang);

        for (GioHang gioHang : gioHangsToCheckout) {
            BienTheSanPham bienThe = gioHang.getBienThe();
            ChiTietDonHang chiTiet = new ChiTietDonHang();
            chiTiet.setDonHang(donHang);
            chiTiet.setBienThe(bienThe);
            chiTiet.setSoLuong(gioHang.getSoLuong());
            chiTiet.setGiaLucMua(bienThe.getGiaBan());
            chiTietDonHangRepository.save(chiTiet);

            bienThe.setSoLuongTonKho(availableStock(bienThe) - gioHang.getSoLuong());
            bienTheSanPhamRepository.save(bienThe);
        }

        if (khuyenMai != null) {
            khuyenMai.setSoLanDaDung(khuyenMai.getSoLanDaDung() + 1);
            maKhuyenMaiRepository.save(khuyenMai);
        }

        LichSuDonHang lichSu = new LichSuDonHang();
        lichSu.setDonHang(donHang);
        lichSu.setTrangThaiMoi("Chờ Xử Lý");
        lichSu.setGhiChu("Đơn hàng mới được tạo bởi " + currentUser.getHoTen());

        lichSuDonHangRepository.save(lichSu);

        // Chỉ xóa những mục giỏ hàng đã tiến hành thanh toán
        gioHangRepository.deleteAll(gioHangsToCheckout);

        redirectAttributes.addFlashAttribute("success", "Đặt hàng thành công.");
        return "redirect:/don-hang/" + donHang.getMaDonHang();
    }

    @GetMapping("/don-hang")
    public String orders(Model model, HttpSession session, RedirectAttributes redirectAttributes) {
        Integer currentUserId = requireLogin(session, redirectAttributes, "/don-hang");
        if (currentUserId == null) {
            return "redirect:/#dang-nhap";
        }

        model.addAttribute("donHangs", donHangRepository.findByNguoiDung_MaNguoiDungOrderByMaDonHangDesc(currentUserId));
        return "shop/orders";
    }

    @GetMapping("/don-hang/{id}")
    public String orderDetail(@PathVariable Integer id, Model model, HttpSession session, RedirectAttributes redirectAttributes) {
        Integer currentUserId = requireLogin(session, redirectAttributes, "/don-hang/" + id);
        if (currentUserId == null) {
            return "redirect:/#dang-nhap";
        }

        DonHang donHang = donHangRepository.findByMaDonHangAndNguoiDung_MaNguoiDung(id, currentUserId).orElse(null);
        if (donHang == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy đơn hàng.");
            return "redirect:/don-hang";
        }

        model.addAttribute("donHang", donHang);
        model.addAttribute("lichSus", lichSuDonHangRepository.findByDonHang_MaDonHangOrderByMaLichSuDesc(id));
        model.addAttribute("phieuDoiTras", phieuDoiTraRepository.findByNguoiDung_MaNguoiDungAndChiTietDonHang_DonHang_MaDonHangOrderByMaPhieuDoiTraDesc(currentUserId, id));
        model.addAttribute("canRequestReturn", "Đã Giao".equalsIgnoreCase(donHang.getTrangThai()) && isWithinReturnWindow(donHang));
        return "shop/order-detail";
    }

    @PostMapping("/don-hang/{id}/huy")
    @Transactional
    public String cancelOrder(@PathVariable Integer id, HttpSession session, RedirectAttributes redirectAttributes) {
        Integer currentUserId = requireLogin(session, redirectAttributes, "/don-hang/" + id);
        if (currentUserId == null) {
            return "redirect:/#dang-nhap";
        }

        DonHang donHang = donHangRepository.findByMaDonHangAndNguoiDung_MaNguoiDung(id, currentUserId).orElse(null);
        if (donHang == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy đơn hàng.");
            return "redirect:/don-hang";
        }

        if (!"Chờ Xử Lý".equalsIgnoreCase(donHang.getTrangThai())) {
            redirectAttributes.addFlashAttribute("error", "Chỉ có thể hủy đơn khi đơn còn ở trạng thái Chờ xử lý.");
            return "redirect:/don-hang/" + id;
        }

        restoreStock(donHang);
        String oldStatus = donHang.getTrangThai();
        donHang.setTrangThai("Đã Hủy");
        donHangRepository.save(donHang);
        saveOrderHistory(donHang, oldStatus, "Đã Hủy", "Khách hàng hủy đơn.");
        redirectAttributes.addFlashAttribute("success", "Đã hủy đơn hàng và hoàn lại tồn kho.");
        return "redirect:/don-hang/" + id;
    }

    @PostMapping("/danh-gia")
    @Transactional
    public String reviewProduct(
            @RequestParam Integer maSanPham,
            @RequestParam Integer diem,
            @RequestParam(defaultValue = "") String binhLuan,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        NguoiDung currentUser = currentUserService.getCurrentUser(session);
        if (currentUser == null) {
            currentUserService.rememberReturnTo(session, "/san-pham/" + maSanPham);
            redirectAttributes.addFlashAttribute("error", "Vui lòng đăng nhập để đánh giá.");
            return "redirect:/#dang-nhap";
        }
        if (currentUserService.isAdmin(currentUser)) {
            redirectAttributes.addFlashAttribute("error", "Tài khoản Admin không được đánh giá/mua hàng phía khách.");
            return "redirect:/admin/san-pham";
        }

        if (!hasDeliveredProduct(currentUser.getMaNguoiDung(), maSanPham)) {
            redirectAttributes.addFlashAttribute("error", "Chỉ khách đã nhận hàng mới được đánh giá sản phẩm.");
            return "redirect:/san-pham/" + maSanPham;
        }

        SanPham sanPham = sanPhamRepository.findById(maSanPham).orElse(null);
        if (sanPham == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy sản phẩm.");
            return "redirect:/";
        }

        DanhGia danhGia = danhGiaRepository
                .findBySanPham_MaSanPhamAndNguoiDung_MaNguoiDung(maSanPham, currentUser.getMaNguoiDung())
                .orElseGet(DanhGia::new);
        danhGia.setSanPham(sanPham);
        danhGia.setNguoiDung(currentUser);
        danhGia.setDiem(Math.max(1, Math.min(5, diem)));
        danhGia.setBinhLuan(binhLuan == null ? "" : binhLuan.trim());
        danhGiaRepository.save(danhGia);
        redirectAttributes.addFlashAttribute("success", "Đã lưu đánh giá sản phẩm.");
        return "redirect:/san-pham/" + maSanPham;
    }

    @PostMapping("/doi-tra")
    @Transactional
    public String requestReturn(
            @RequestParam Integer maChiTietDonHang,
            @RequestParam String loaiYeuCau,
            @RequestParam String lyDo,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        NguoiDung currentUser = currentUserService.getCurrentUser(session);
        if (currentUser == null) {
            currentUserService.rememberReturnTo(session, "/don-hang");
            redirectAttributes.addFlashAttribute("error", "Vui lòng đăng nhập để tạo yêu cầu đổi/trả.");
            return "redirect:/#dang-nhap";
        }
        if (currentUserService.isAdmin(currentUser)) {
            redirectAttributes.addFlashAttribute("error", "Tài khoản Admin không được tạo yêu cầu đổi/trả phía khách.");
            return "redirect:/admin/san-pham";
        }

        ChiTietDonHang chiTiet = chiTietDonHangRepository
                .findByMaChiTietDonHangAndDonHang_NguoiDung_MaNguoiDung(maChiTietDonHang, currentUser.getMaNguoiDung())
                .orElse(null);
        if (chiTiet == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy sản phẩm trong đơn hàng.");
            return "redirect:/don-hang";
        }

        if (!"Đã Giao".equalsIgnoreCase(chiTiet.getDonHang().getTrangThai())) {
            redirectAttributes.addFlashAttribute("error", "Chỉ tạo đổi/trả cho đơn hàng đã giao.");
            return "redirect:/don-hang/" + chiTiet.getDonHang().getMaDonHang();
        }

        if (!isValidReturnType(loaiYeuCau)) {
            redirectAttributes.addFlashAttribute("error", "Loại yêu cầu đổi/trả không hợp lệ.");
            return "redirect:/don-hang/" + chiTiet.getDonHang().getMaDonHang();
        }

        if (!isWithinReturnWindow(chiTiet.getDonHang())) {
            redirectAttributes.addFlashAttribute("error", "Chỉ tạo yêu cầu đổi/trả trong vòng " + RETURN_REQUEST_DAYS + " ngày sau khi giao hàng.");
            return "redirect:/don-hang/" + chiTiet.getDonHang().getMaDonHang();
        }

        if (lyDo == null || lyDo.isBlank()) {
            redirectAttributes.addFlashAttribute("error", "Vui lòng nhập lý do đổi/trả.");
            return "redirect:/don-hang/" + chiTiet.getDonHang().getMaDonHang();
        }

        if (phieuDoiTraRepository
                .findByChiTietDonHang_MaChiTietDonHangAndNguoiDung_MaNguoiDung(maChiTietDonHang, currentUser.getMaNguoiDung())
                .isPresent()) {
            redirectAttributes.addFlashAttribute("error", "Sản phẩm này đã có yêu cầu đổi/trả.");
            return "redirect:/don-hang/" + chiTiet.getDonHang().getMaDonHang();
        }

        PhieuDoiTra phieu = new PhieuDoiTra();
        phieu.setChiTietDonHang(chiTiet);
        phieu.setNguoiDung(currentUser);
        phieu.setLoaiYeuCau(normalizeReturnType(loaiYeuCau));
        phieu.setLyDo(lyDo.trim());
        phieu.setTrangThai("Chờ Xử Lý");
        phieuDoiTraRepository.save(phieu);
        redirectAttributes.addFlashAttribute("success", "Đã tạo yêu cầu đổi/trả.");
        return "redirect:/don-hang/" + chiTiet.getDonHang().getMaDonHang();
    }

    private List<SanPham> filterAndSortProducts(
            List<SanPham> sanPhams,
            Integer maDanhMuc,
            Integer maThuongHieu,
            BigDecimal giaTu,
            BigDecimal giaDen,
            String tinhTrang,
            String sapXep
    ) {
        List<SanPham> filtered = sanPhams.stream()
                .filter(sanPham -> maDanhMuc == null
                        || (sanPham.getDanhMuc() != null && Objects.equals(sanPham.getDanhMuc().getMaDanhMuc(), maDanhMuc)))
                .filter(sanPham -> maThuongHieu == null
                        || (sanPham.getThuongHieu() != null && Objects.equals(sanPham.getThuongHieu().getMaThuongHieu(), maThuongHieu)))
                .filter(sanPham -> giaTu == null || sanPham.getGiaThapNhat().compareTo(giaTu) >= 0)
                .filter(sanPham -> giaDen == null || sanPham.getGiaThapNhat().compareTo(giaDen) <= 0)
                .filter(sanPham -> !"conHang".equalsIgnoreCase(tinhTrang) || sanPham.isConHang())
                .filter(sanPham -> !"hetHang".equalsIgnoreCase(tinhTrang) || !sanPham.isConHang())
                .toList();

        Comparator<SanPham> comparator = Comparator.comparing(SanPham::getMaSanPham).reversed();
        if ("priceAsc".equalsIgnoreCase(sapXep)) {
            comparator = Comparator.comparing(SanPham::getGiaThapNhat);
        } else if ("priceDesc".equalsIgnoreCase(sapXep)) {
            comparator = Comparator.comparing(SanPham::getGiaThapNhat).reversed();
        } else if ("stockDesc".equalsIgnoreCase(sapXep)) {
            comparator = Comparator.comparing(SanPham::getTongTonKho).reversed();
        }

        return filtered.stream().sorted(comparator).toList();
    }

    private boolean hasDeliveredProduct(Integer maNguoiDung, Integer maSanPham) {
        return donHangRepository.findByNguoiDung_MaNguoiDungOrderByMaDonHangDesc(maNguoiDung).stream()
                .filter(donHang -> "Đã Giao".equalsIgnoreCase(donHang.getTrangThai()))
                .flatMap(donHang -> donHang.getChiTietDonHangs().stream())
                .anyMatch(chiTiet -> Objects.equals(chiTiet.getBienThe().getSanPham().getMaSanPham(), maSanPham));
    }

    private void restoreStock(DonHang donHang) {
        for (ChiTietDonHang chiTiet : donHang.getChiTietDonHangs()) {
            BienTheSanPham bienThe = chiTiet.getBienThe();
            bienThe.setSoLuongTonKho(availableStock(bienThe) + chiTiet.getSoLuong());
            bienTheSanPhamRepository.save(bienThe);
        }
    }

    private void saveOrderHistory(DonHang donHang, String oldStatus, String newStatus, String note) {
        LichSuDonHang lichSu = new LichSuDonHang();
        lichSu.setDonHang(donHang);
        lichSu.setTrangThaiCu(oldStatus);
        lichSu.setTrangThaiMoi(newStatus);
        lichSu.setGhiChu(note);
        lichSuDonHangRepository.save(lichSu);
    }

    private boolean isValidReturnType(String loaiYeuCau) {
        return "Đổi".equalsIgnoreCase(loaiYeuCau) || "Trả".equalsIgnoreCase(loaiYeuCau);
    }

    private String normalizeReturnType(String loaiYeuCau) {
        return "Trả".equalsIgnoreCase(loaiYeuCau) ? "Trả" : "Đổi";
    }

    private boolean isWithinReturnWindow(DonHang donHang) {
        if (donHang == null || donHang.getMaDonHang() == null) {
            return false;
        }

        LocalDateTime deliveredAt = lichSuDonHangRepository
                .findFirstByDonHang_MaDonHangAndTrangThaiMoiOrderByMaLichSuDesc(donHang.getMaDonHang(), "Đã Giao")
                .map(LichSuDonHang::getThoiGianCapNhat)
                .orElse(donHang.getNgayDat());

        return deliveredAt != null && !deliveredAt.plusDays(RETURN_REQUEST_DAYS).isBefore(LocalDateTime.now());
    }

    private Integer requireLogin(HttpSession session, RedirectAttributes redirectAttributes, String returnTo) {
        Integer currentUserId = currentUserService.getCurrentUserId(session);
        if (currentUserId == null || !nguoiDungRepository.existsById(currentUserId)) {
            currentUserService.logout(session);
            currentUserService.rememberReturnTo(session, returnTo);
            redirectAttributes.addFlashAttribute("error", "Vui lòng đăng nhập để tiếp tục.");
            return null;
        }
        NguoiDung currentUser = nguoiDungRepository.findById(currentUserId).orElse(null);
        if (currentUserService.isAdmin(currentUser)) {
            redirectAttributes.addFlashAttribute("error", "Tài khoản Admin chỉ dùng để quản trị, không được mua hàng.");
            return null;
        }

        return currentUserId;
    }

    private boolean isCartStockValid(List<GioHang> gioHangs, RedirectAttributes redirectAttributes) {
        for (GioHang gioHang : gioHangs) {
            BienTheSanPham bienThe = gioHang.getBienThe();
            if (!hasStock(bienThe)) {
                redirectAttributes.addFlashAttribute("error", "Sản phẩm " + bienThe.getSanPham().getTenSanPham() + " đã hết hàng.");
                return false;
            }

            if (gioHang.getSoLuong() > availableStock(bienThe)) {
                redirectAttributes.addFlashAttribute(
                        "error",
                        "Sản phẩm " + bienThe.getSanPham().getTenSanPham() + " chỉ còn " + availableStock(bienThe) + " sản phẩm."
                );
                return false;
            }
        }

        return true;
    }

    private boolean hasStock(BienTheSanPham bienThe) {
        return bienThe != null && availableStock(bienThe) > 0;
    }

    private int availableStock(BienTheSanPham bienThe) {
        return bienThe == null || bienThe.getSoLuongTonKho() == null ? 0 : bienThe.getSoLuongTonKho();
    }

    private BigDecimal calculateCartTotal(List<GioHang> gioHangs) {
        return gioHangs.stream()
                .map(GioHang::getThanhTien)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private MaKhuyenMai findValidCoupon(String maCode, BigDecimal tongTienHang) {
        if (maCode == null || maCode.isBlank()) {
            return null;
        }

        return maKhuyenMaiRepository.findByMaCodeIgnoreCaseAndTrangThai(maCode.trim(), "Hoạt Động")
                .filter(km -> !km.getNgayHetHan().isBefore(LocalDate.now()))
                .filter(km -> km.getSoLanDaDung() < km.getGioiHanSuDung())
                .filter(km -> tongTienHang.compareTo(km.getDonToiThieu()) >= 0)
                .orElse(null);
    }

    private BigDecimal calculateDiscount(MaKhuyenMai khuyenMai, BigDecimal tongTienHang) {
        if (khuyenMai == null) {
            return BigDecimal.ZERO;
        }

        if ("Phần Trăm".equalsIgnoreCase(khuyenMai.getLoaiGiamGia())) {
            return tongTienHang.multiply(khuyenMai.getGiaTriGiam()).divide(BigDecimal.valueOf(100));
        }

        return khuyenMai.getGiaTriGiam().min(tongTienHang);
    }
}
