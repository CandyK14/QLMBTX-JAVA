package com.example.doan_muabantuixach.controller;

import com.example.doan_muabantuixach.entity.BienTheSanPham;
import com.example.doan_muabantuixach.entity.DanhMuc;
import com.example.doan_muabantuixach.entity.DonHang;
import com.example.doan_muabantuixach.entity.HinhAnhSanPham;
import com.example.doan_muabantuixach.entity.LichSuDonHang;
import com.example.doan_muabantuixach.entity.MaKhuyenMai;
import com.example.doan_muabantuixach.entity.NguoiDung;
import com.example.doan_muabantuixach.entity.PhieuDoiTra;
import com.example.doan_muabantuixach.entity.SanPham;
import com.example.doan_muabantuixach.entity.ThuongHieu;
import com.example.doan_muabantuixach.repository.BienTheSanPhamRepository;
import com.example.doan_muabantuixach.repository.DanhMucRepository;
import com.example.doan_muabantuixach.repository.DonHangRepository;
import com.example.doan_muabantuixach.repository.HinhAnhSanPhamRepository;
import com.example.doan_muabantuixach.repository.LichSuDonHangRepository;
import com.example.doan_muabantuixach.repository.MaKhuyenMaiRepository;
import com.example.doan_muabantuixach.repository.NguoiDungRepository;
import com.example.doan_muabantuixach.repository.PhieuDoiTraRepository;
import com.example.doan_muabantuixach.repository.SanPhamRepository;
import com.example.doan_muabantuixach.repository.ThuongHieuRepository;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final SanPhamRepository sanPhamRepository;
    private final BienTheSanPhamRepository bienTheSanPhamRepository;
    private final DanhMucRepository danhMucRepository;
    private final ThuongHieuRepository thuongHieuRepository;
    private final DonHangRepository donHangRepository;
    private final LichSuDonHangRepository lichSuDonHangRepository;
    private final MaKhuyenMaiRepository maKhuyenMaiRepository;
    private final HinhAnhSanPhamRepository hinhAnhSanPhamRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final PhieuDoiTraRepository phieuDoiTraRepository;

    public AdminController(
            SanPhamRepository sanPhamRepository,
            BienTheSanPhamRepository bienTheSanPhamRepository,
            DanhMucRepository danhMucRepository,
            ThuongHieuRepository thuongHieuRepository,
            DonHangRepository donHangRepository,
            LichSuDonHangRepository lichSuDonHangRepository,
            MaKhuyenMaiRepository maKhuyenMaiRepository,
            HinhAnhSanPhamRepository hinhAnhSanPhamRepository,
            NguoiDungRepository nguoiDungRepository,
            PhieuDoiTraRepository phieuDoiTraRepository
    ) {
        this.sanPhamRepository = sanPhamRepository;
        this.bienTheSanPhamRepository = bienTheSanPhamRepository;
        this.danhMucRepository = danhMucRepository;
        this.thuongHieuRepository = thuongHieuRepository;
        this.donHangRepository = donHangRepository;
        this.lichSuDonHangRepository = lichSuDonHangRepository;
        this.maKhuyenMaiRepository = maKhuyenMaiRepository;
        this.hinhAnhSanPhamRepository = hinhAnhSanPhamRepository;
        this.nguoiDungRepository = nguoiDungRepository;
        this.phieuDoiTraRepository = phieuDoiTraRepository;
    }

    @GetMapping
    public String dashboard() {
        return "redirect:/admin/san-pham";
    }

    @GetMapping("/san-pham")
    public String products(Model model) {
        model.addAttribute("sanPhams", sanPhamRepository.findAllByOrderByMaSanPhamDesc());
        return "admin/products";
    }

    @GetMapping("/san-pham/them")
    public String createProductForm(Model model) {
        model.addAttribute("sanPham", new SanPham());
        addProductFormData(model);
        return "admin/product-form";
    }

    @GetMapping("/san-pham/{id}/sua")
    public String editProductForm(@PathVariable Integer id, Model model, RedirectAttributes redirectAttributes) {
        SanPham sanPham = sanPhamRepository.findById(id).orElse(null);
        if (sanPham == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy sản phẩm.");
            return "redirect:/admin/san-pham";
        }

        model.addAttribute("sanPham", sanPham);
        addProductFormData(model);
        return "admin/product-form";
    }

    @PostMapping("/san-pham/luu")
    @Transactional
    public String saveProduct(
            @RequestParam(required = false) Integer maSanPham,
            @RequestParam String tenSanPham,
            @RequestParam(required = false) String moTa,
            @RequestParam(required = false) Integer maDanhMuc,
            @RequestParam(required = false) Integer maThuongHieu,
            @RequestParam(required = false) String chatLieuChinh,
            @RequestParam(required = false) String dipSuDung,
            @RequestParam(required = false) String boSuuTap,
            @RequestParam(defaultValue = "Hoạt Động") String trangThai,
            @RequestParam(required = false) String sku,
            @RequestParam(required = false) String mauSac,
            @RequestParam(required = false) BigDecimal giaBan,
            @RequestParam(required = false) Integer soLuongTonKho,
            RedirectAttributes redirectAttributes
    ) {
        SanPham sanPham = maSanPham == null
                ? new SanPham()
                : sanPhamRepository.findById(maSanPham).orElse(new SanPham());

        sanPham.setTenSanPham(tenSanPham);
        sanPham.setMoTa(moTa);
        sanPham.setDanhMuc(findDanhMuc(maDanhMuc));
        sanPham.setThuongHieu(findThuongHieu(maThuongHieu));
        sanPham.setChatLieuChinh(chatLieuChinh);
        sanPham.setDipSuDung(dipSuDung);
        sanPham.setBoSuuTap(boSuuTap);
        sanPham.setTrangThai(trangThai);
        sanPham = sanPhamRepository.save(sanPham);

        if (maSanPham == null && sku != null && !sku.isBlank() && giaBan != null) {
            BienTheSanPham bienThe = new BienTheSanPham();
            bienThe.setSanPham(sanPham);
            bienThe.setSku(sku);
            bienThe.setMauSac(mauSac);
            bienThe.setGiaBan(giaBan);
            bienThe.setSoLuongTonKho(soLuongTonKho == null ? 0 : soLuongTonKho);
            bienTheSanPhamRepository.save(bienThe);
        }

        redirectAttributes.addFlashAttribute("success", "Đã lưu sản phẩm.");
        return "redirect:/admin/san-pham";
    }

    @PostMapping("/san-pham/{id}/xoa")
    @Transactional
    public String deleteProduct(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        sanPhamRepository.findById(id).ifPresent(sanPham -> {
            sanPham.setTrangThai("Đã Xóa");
            sanPhamRepository.save(sanPham);
        });
        redirectAttributes.addFlashAttribute("success", "Đã chuyển sản phẩm sang trạng thái Đã xóa.");
        return "redirect:/admin/san-pham";
    }

    @GetMapping("/bien-the")
    public String variants(@RequestParam(required = false) Integer maSanPham, Model model) {
        List<BienTheSanPham> bienThes = maSanPham == null
                ? bienTheSanPhamRepository.findAllByOrderByMaBienTheDesc()
                : bienTheSanPhamRepository.findBySanPham_MaSanPhamAndTrangThai(maSanPham, "Hoạt Động");
        model.addAttribute("bienThes", bienThes);
        model.addAttribute("sanPhams", sanPhamRepository.findAllByOrderByMaSanPhamDesc());
        model.addAttribute("maSanPham", maSanPham);
        return "admin/variants";
    }

    @PostMapping("/bien-the/luu")
    @Transactional
    public String saveVariant(
            @RequestParam(required = false) Integer maBienThe,
            @RequestParam Integer maSanPham,
            @RequestParam String sku,
            @RequestParam(required = false) String mauSac,
            @RequestParam(required = false) BigDecimal chieuDaiCm,
            @RequestParam(required = false) BigDecimal chieuRongCm,
            @RequestParam(required = false) BigDecimal chieuCaoCm,
            @RequestParam(required = false) Integer canNangGram,
            @RequestParam BigDecimal giaBan,
            @RequestParam(required = false) BigDecimal giaGoc,
            @RequestParam(defaultValue = "0") Integer soLuongTonKho,
            @RequestParam(defaultValue = "Hoạt Động") String trangThai,
            RedirectAttributes redirectAttributes
    ) {
        SanPham sanPham = sanPhamRepository.findById(maSanPham).orElse(null);
        if (sanPham == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy sản phẩm.");
            return "redirect:/admin/bien-the";
        }

        BienTheSanPham bienThe = maBienThe == null
                ? new BienTheSanPham()
                : bienTheSanPhamRepository.findById(maBienThe).orElse(new BienTheSanPham());
        bienThe.setSanPham(sanPham);
        bienThe.setSku(sku.trim());
        bienThe.setMauSac(mauSac);
        bienThe.setChieuDaiCm(chieuDaiCm);
        bienThe.setChieuRongCm(chieuRongCm);
        bienThe.setChieuCaoCm(chieuCaoCm);
        bienThe.setCanNangGram(canNangGram);
        bienThe.setGiaBan(giaBan);
        bienThe.setGiaGoc(giaGoc);
        bienThe.setSoLuongTonKho(Math.max(0, soLuongTonKho));
        bienThe.setTrangThai(trangThai);
        bienTheSanPhamRepository.save(bienThe);
        redirectAttributes.addFlashAttribute("success", "Đã lưu biến thể.");
        return "redirect:/admin/bien-the?maSanPham=" + maSanPham;
    }

    @PostMapping("/bien-the/{id}/xoa")
    @Transactional
    public String deleteVariant(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        bienTheSanPhamRepository.findById(id).ifPresent(bienThe -> {
            bienThe.setTrangThai("Đã Xóa");
            bienTheSanPhamRepository.save(bienThe);
        });
        redirectAttributes.addFlashAttribute("success", "Đã xóa mềm biến thể.");
        return "redirect:/admin/bien-the";
    }

    @PostMapping("/bien-the/{id}/hinh-anh")
    @Transactional
    public String addVariantImage(
            @PathVariable Integer id,
            @RequestParam String url,
            @RequestParam(defaultValue = "false") boolean laAnhChinh,
            RedirectAttributes redirectAttributes
    ) {
        BienTheSanPham bienThe = bienTheSanPhamRepository.findById(id).orElse(null);
        if (bienThe == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy biến thể.");
            return "redirect:/admin/bien-the";
        }

        if (laAnhChinh) {
            for (HinhAnhSanPham hinhAnh : hinhAnhSanPhamRepository.findByBienThe_MaBienThe(id)) {
                hinhAnh.setLaAnhChinh(false);
                hinhAnhSanPhamRepository.save(hinhAnh);
            }
        }

        HinhAnhSanPham hinhAnh = new HinhAnhSanPham();
        hinhAnh.setBienThe(bienThe);
        hinhAnh.setUrl(url.trim());
        hinhAnh.setLaAnhChinh(laAnhChinh);
        hinhAnhSanPhamRepository.save(hinhAnh);
        redirectAttributes.addFlashAttribute("success", "Đã thêm hình ảnh.");
        return "redirect:/admin/bien-the?maSanPham=" + bienThe.getSanPham().getMaSanPham();
    }

    @PostMapping("/hinh-anh/{id}/xoa")
    @Transactional
    public String deleteImage(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        HinhAnhSanPham hinhAnh = hinhAnhSanPhamRepository.findById(id).orElse(null);
        Integer maSanPham = hinhAnh != null ? hinhAnh.getBienThe().getSanPham().getMaSanPham() : null;
        if (hinhAnh != null) {
            hinhAnhSanPhamRepository.delete(hinhAnh);
        }
        redirectAttributes.addFlashAttribute("success", "Đã xóa hình ảnh.");
        return maSanPham == null ? "redirect:/admin/bien-the" : "redirect:/admin/bien-the?maSanPham=" + maSanPham;
    }

    @GetMapping("/danh-muc")
    public String categories(Model model) {
        model.addAttribute("danhMucs", danhMucRepository.findAllByOrderByTenDanhMucAsc());
        return "admin/categories";
    }

    @PostMapping("/danh-muc/luu")
    @Transactional
    public String saveCategory(
            @RequestParam(required = false) Integer maDanhMuc,
            @RequestParam String tenDanhMuc,
            @RequestParam(required = false) String moTa,
            @RequestParam(required = false) String anhDaiDien,
            @RequestParam(defaultValue = "Hoạt Động") String trangThai,
            RedirectAttributes redirectAttributes
    ) {
        DanhMuc danhMuc = maDanhMuc == null ? new DanhMuc() : danhMucRepository.findById(maDanhMuc).orElse(new DanhMuc());
        danhMuc.setTenDanhMuc(tenDanhMuc.trim());
        danhMuc.setMoTa(moTa);
        danhMuc.setAnhDaiDien(anhDaiDien);
        danhMuc.setTrangThai(trangThai);
        danhMucRepository.save(danhMuc);
        redirectAttributes.addFlashAttribute("success", "Đã lưu danh mục.");
        return "redirect:/admin/danh-muc";
    }

    @GetMapping("/thuong-hieu")
    public String brands(Model model) {
        model.addAttribute("thuongHieus", thuongHieuRepository.findAllByOrderByTenThuongHieuAsc());
        return "admin/brands";
    }

    @PostMapping("/thuong-hieu/luu")
    @Transactional
    public String saveBrand(
            @RequestParam(required = false) Integer maThuongHieu,
            @RequestParam String tenThuongHieu,
            @RequestParam(required = false) String logo,
            @RequestParam(required = false) String moTa,
            @RequestParam(defaultValue = "Hoạt Động") String trangThai,
            RedirectAttributes redirectAttributes
    ) {
        ThuongHieu thuongHieu = maThuongHieu == null ? new ThuongHieu() : thuongHieuRepository.findById(maThuongHieu).orElse(new ThuongHieu());
        thuongHieu.setTenThuongHieu(tenThuongHieu.trim());
        thuongHieu.setLogo(logo);
        thuongHieu.setMoTa(moTa);
        thuongHieu.setTrangThai(trangThai);
        thuongHieuRepository.save(thuongHieu);
        redirectAttributes.addFlashAttribute("success", "Đã lưu thương hiệu.");
        return "redirect:/admin/thuong-hieu";
    }

    @GetMapping("/khuyen-mai")
    public String coupons(Model model) {
        model.addAttribute("khuyenMais", maKhuyenMaiRepository.findAllByOrderByMaKmidDesc());
        return "admin/coupons";
    }

    @PostMapping("/khuyen-mai/luu")
    @Transactional
    public String saveCoupon(
            @RequestParam(required = false) Integer maKmid,
            @RequestParam String maCode,
            @RequestParam(defaultValue = "Số Tiền") String loaiGiamGia,
            @RequestParam BigDecimal giaTriGiam,
            @RequestParam(defaultValue = "0") BigDecimal donToiThieu,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ngayHetHan,
            @RequestParam(defaultValue = "100") Integer gioiHanSuDung,
            @RequestParam(defaultValue = "Hoạt Động") String trangThai,
            RedirectAttributes redirectAttributes
    ) {
        String normalizedCode = maCode.trim().toUpperCase();
        MaKhuyenMai existing = maKhuyenMaiRepository.findByMaCodeIgnoreCase(normalizedCode).orElse(null);
        if (existing != null && (maKmid == null || !existing.getMaKmid().equals(maKmid))) {
            redirectAttributes.addFlashAttribute("error", "Mã khuyến mãi đã tồn tại.");
            return "redirect:/admin/khuyen-mai";
        }

        MaKhuyenMai khuyenMai = maKmid == null ? new MaKhuyenMai() : maKhuyenMaiRepository.findById(maKmid).orElse(new MaKhuyenMai());
        khuyenMai.setMaCode(normalizedCode);
        khuyenMai.setLoaiGiamGia(loaiGiamGia);
        khuyenMai.setGiaTriGiam(giaTriGiam);
        khuyenMai.setDonToiThieu(donToiThieu);
        khuyenMai.setNgayHetHan(ngayHetHan);
        khuyenMai.setGioiHanSuDung(Math.max(0, gioiHanSuDung));
        khuyenMai.setTrangThai(trangThai);
        maKhuyenMaiRepository.save(khuyenMai);
        redirectAttributes.addFlashAttribute("success", "Đã lưu mã khuyến mãi.");
        return "redirect:/admin/khuyen-mai";
    }

    @GetMapping("/nguoi-dung")
    public String users(Model model) {
        model.addAttribute("nguoiDungs", nguoiDungRepository.findAllByOrderByMaNguoiDungDesc());
        return "admin/users";
    }

    @PostMapping("/nguoi-dung/{id}/cap-nhat")
    @Transactional
    public String updateUser(
            @PathVariable Integer id,
            @RequestParam String vaiTro,
            @RequestParam String trangThai,
            RedirectAttributes redirectAttributes
    ) {
        NguoiDung nguoiDung = nguoiDungRepository.findById(id).orElse(null);
        if (nguoiDung == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy người dùng.");
            return "redirect:/admin/nguoi-dung";
        }
        nguoiDung.setVaiTro("Admin".equalsIgnoreCase(vaiTro) ? "Admin" : "Người Dùng");
        nguoiDung.setTrangThai("Tạm Khóa".equalsIgnoreCase(trangThai) ? "Tạm Khóa" : "Hoạt Động");
        nguoiDungRepository.save(nguoiDung);
        redirectAttributes.addFlashAttribute("success", "Đã cập nhật người dùng.");
        return "redirect:/admin/nguoi-dung";
    }

    @GetMapping("/doi-tra")
    public String returns(Model model) {
        model.addAttribute("phieuDoiTras", phieuDoiTraRepository.findAllByOrderByMaPhieuDoiTraDesc());
        return "admin/returns";
    }

    @PostMapping("/doi-tra/{id}/cap-nhat")
    @Transactional
    public String updateReturn(
            @PathVariable Integer id,
            @RequestParam String trangThai,
            @RequestParam(required = false) String ghiChuAdmin,
            RedirectAttributes redirectAttributes
    ) {
        PhieuDoiTra phieu = phieuDoiTraRepository.findById(id).orElse(null);
        if (phieu == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy phiếu đổi/trả.");
            return "redirect:/admin/doi-tra";
        }
        phieu.setTrangThai(trangThai);
        phieu.setGhiChuAdmin(ghiChuAdmin);
        phieuDoiTraRepository.save(phieu);
        redirectAttributes.addFlashAttribute("success", "Đã cập nhật phiếu đổi/trả.");
        return "redirect:/admin/doi-tra";
    }

    @GetMapping("/don-hang")
    public String orders(Model model) {
        model.addAttribute("donHangs", donHangRepository.findAllByOrderByMaDonHangDesc());
        return "admin/orders";
    }

    @PostMapping("/don-hang/{id}/cap-nhat")
    @Transactional
    public String updateOrderStatus(
            @PathVariable Integer id,
            @RequestParam String trangThai,
            RedirectAttributes redirectAttributes
    ) {
        DonHang donHang = donHangRepository.findById(id).orElse(null);
        if (donHang == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy đơn hàng.");
            return "redirect:/admin/don-hang";
        }

        String trangThaiCu = donHang.getTrangThai();
        if (!"Đã Hủy".equalsIgnoreCase(trangThaiCu) && "Đã Hủy".equalsIgnoreCase(trangThai)) {
            restoreStock(donHang);
        }
        donHang.setTrangThai(trangThai);
        donHangRepository.save(donHang);

        LichSuDonHang lichSu = new LichSuDonHang();
        lichSu.setDonHang(donHang);
        lichSu.setTrangThaiCu(trangThaiCu);
        lichSu.setTrangThaiMoi(trangThai);
        lichSu.setGhiChu("Admin cập nhật trạng thái đơn hàng.");
        lichSuDonHangRepository.save(lichSu);

        redirectAttributes.addFlashAttribute("success", "Đã cập nhật trạng thái đơn hàng.");
        return "redirect:/admin/don-hang";
    }

    private void addProductFormData(Model model) {
        model.addAttribute("danhMucs", danhMucRepository.findByTrangThaiOrderByTenDanhMucAsc("Hoạt Động"));
        model.addAttribute("thuongHieus", thuongHieuRepository.findByTrangThaiOrderByTenThuongHieuAsc("Hoạt Động"));
    }

    private DanhMuc findDanhMuc(Integer maDanhMuc) {
        if (maDanhMuc == null) {
            return null;
        }
        return danhMucRepository.findById(maDanhMuc).orElse(null);
    }

    private ThuongHieu findThuongHieu(Integer maThuongHieu) {
        if (maThuongHieu == null) {
            return null;
        }
        return thuongHieuRepository.findById(maThuongHieu).orElse(null);
    }

    private void restoreStock(DonHang donHang) {
        donHang.getChiTietDonHangs().forEach(chiTiet -> {
            BienTheSanPham bienThe = chiTiet.getBienThe();
            int currentStock = bienThe.getSoLuongTonKho() == null ? 0 : bienThe.getSoLuongTonKho();
            bienThe.setSoLuongTonKho(currentStock + chiTiet.getSoLuong());
            bienTheSanPhamRepository.save(bienThe);
        });
    }
}
