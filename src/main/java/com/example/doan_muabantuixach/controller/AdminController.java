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
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.Locale;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private static final Path IMAGE_UPLOAD_DIR = Paths.get("src/main/resources/static/img");
    private static final Path RUNTIME_IMAGE_DIR = Paths.get("target/classes/static/img");
    private static final Set<String> ALLOWED_IMAGE_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp", "gif");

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
        SanPham sanPham = sanPhamRepository.findById(id).orElse(null);
        if (sanPham == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy sản phẩm.");
            return "redirect:/admin/san-pham";
        }

        try {
            sanPhamRepository.delete(sanPham);
            sanPhamRepository.flush();
            redirectAttributes.addFlashAttribute("success", "Đã xóa sản phẩm.");
        } catch (DataIntegrityViolationException ex) {
            redirectAttributes.addFlashAttribute("error", "Không thể xóa sản phẩm còn biến thể hoặc dữ liệu liên quan. Hãy xóa biến thể trước hoặc chuyển trạng thái Ngừng Kinh Doanh nếu cần ẩn.");
        }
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
        BienTheSanPham bienThe = bienTheSanPhamRepository.findById(id).orElse(null);
        if (bienThe == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy biến thể.");
            return "redirect:/admin/bien-the";
        }

        try {
            bienTheSanPhamRepository.delete(bienThe);
            bienTheSanPhamRepository.flush();
            redirectAttributes.addFlashAttribute("success", "Đã xóa biến thể.");
        } catch (DataIntegrityViolationException ex) {
            redirectAttributes.addFlashAttribute("error", "Không thể xóa biến thể đã phát sinh giỏ hàng hoặc đơn hàng. Hãy chuyển trạng thái Ngừng Kinh Doanh nếu cần ẩn.");
        }
        return "redirect:/admin/bien-the";
    }

    @PostMapping("/bien-the/{id}/hinh-anh")
    @Transactional
    public String addVariantImage(
            @PathVariable Integer id,
            @RequestParam MultipartFile imageFile,
            @RequestParam(defaultValue = "false") boolean laAnhChinh,
            RedirectAttributes redirectAttributes
    ) {
        BienTheSanPham bienThe = bienTheSanPhamRepository.findById(id).orElse(null);
        if (bienThe == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy biến thể.");
            return "redirect:/admin/bien-the";
        }

        String imageUrl;
        try {
            imageUrl = saveUploadedImage(imageFile);
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/admin/bien-the?maSanPham=" + bienThe.getSanPham().getMaSanPham();
        } catch (IOException ex) {
            redirectAttributes.addFlashAttribute("error", "Không thể lưu ảnh. Vui lòng thử lại.");
            return "redirect:/admin/bien-the?maSanPham=" + bienThe.getSanPham().getMaSanPham();
        }

        if (laAnhChinh) {
            for (HinhAnhSanPham hinhAnh : hinhAnhSanPhamRepository.findByBienThe_MaBienThe(id)) {
                hinhAnh.setLaAnhChinh(false);
                hinhAnhSanPhamRepository.save(hinhAnh);
            }
        }

        HinhAnhSanPham hinhAnh = new HinhAnhSanPham();
        hinhAnh.setBienThe(bienThe);
        hinhAnh.setUrl(imageUrl);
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

    private String saveUploadedImage(MultipartFile imageFile) throws IOException {
        if (imageFile == null || imageFile.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng chọn ảnh cần tải lên.");
        }

        String originalFilename = imageFile.getOriginalFilename();
        String extension = getFileExtension(originalFilename);
        if (!ALLOWED_IMAGE_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException("Chỉ hỗ trợ ảnh JPG, PNG, WEBP hoặc GIF.");
        }

        String contentType = imageFile.getContentType();
        if (contentType == null || !contentType.toLowerCase(Locale.ROOT).startsWith("image/")) {
            throw new IllegalArgumentException("File tải lên không phải là ảnh hợp lệ.");
        }

        Path uploadDir = IMAGE_UPLOAD_DIR.toAbsolutePath().normalize();
        Files.createDirectories(uploadDir);
        String fileName = "variant-" + UUID.randomUUID() + "." + extension;
        Path destination = uploadDir.resolve(fileName).normalize();
        if (!destination.startsWith(uploadDir)) {
            throw new IllegalArgumentException("Tên file ảnh không hợp lệ.");
        }

        imageFile.transferTo(destination);
        copyToRuntimeStaticDirectory(destination, fileName);
        return "/img/" + fileName;
    }

    private String getFileExtension(String originalFilename) {
        if (originalFilename == null || originalFilename.isBlank() || !originalFilename.contains(".")) {
            return "";
        }
        return originalFilename.substring(originalFilename.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
    }

    private void copyToRuntimeStaticDirectory(Path source, String fileName) throws IOException {
        if (!Files.exists(RUNTIME_IMAGE_DIR)) {
            return;
        }

        Files.createDirectories(RUNTIME_IMAGE_DIR);
        Files.copy(source, RUNTIME_IMAGE_DIR.resolve(fileName));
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
            @RequestParam String ngayHetHan,
            @RequestParam(defaultValue = "100") Integer gioiHanSuDung,
            @RequestParam(defaultValue = "Hoạt Động") String trangThai,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        LocalDate parsedNgayHetHan = null;
        boolean isInvalidDateFormat = false;
        try {
            parsedNgayHetHan = LocalDate.parse(ngayHetHan);
        } catch (Exception e) {
            isInvalidDateFormat = true;
        }

        String normalizedCode = maCode.trim().toUpperCase();
        MaKhuyenMai existing = maKhuyenMaiRepository.findByMaCodeIgnoreCase(normalizedCode).orElse(null);

        // 2. Kiểm tra các điều kiện lỗi
        boolean isDuplicate = existing != null && (maKmid == null || !existing.getMaKmid().equals(maKmid));
        boolean isPastDate = !isInvalidDateFormat && parsedNgayHetHan != null && parsedNgayHetHan.isBefore(LocalDate.now());

        // KIỂM TRA MỚI: Trị giá phần trăm không được > 100
        boolean isInvalidPercentage = "Phần Trăm".equalsIgnoreCase(loaiGiamGia) && giaTriGiam != null && giaTriGiam.compareTo(BigDecimal.valueOf(100)) > 0;

        // Cập nhật câu lệnh if để chặn thêm lỗi phần trăm
        if (isInvalidDateFormat || isDuplicate || isPastDate || isInvalidPercentage) {
            if (isInvalidDateFormat) {
                model.addAttribute("error", "Định dạng ngày không hợp lệ. Vui lòng nhập năm chính xác.");
            } else if (isPastDate) {
                model.addAttribute("error", "Ngày hết hạn không được là ngày trong quá khứ.");
            } else if (isInvalidPercentage) {
                model.addAttribute("error", "Giảm giá theo phần trăm không được vượt quá 100%.");
            } else {
                model.addAttribute("error", "Mã khuyến mãi đã tồn tại.");
            }

            model.addAttribute("khuyenMais", maKhuyenMaiRepository.findAllByOrderByMaKmidDesc());

            model.addAttribute("maKmid", maKmid);
            model.addAttribute("maCode", maCode);
            model.addAttribute("loaiGiamGia", loaiGiamGia);
            model.addAttribute("giaTriGiam", giaTriGiam);
            model.addAttribute("donToiThieu", donToiThieu);
            model.addAttribute("ngayHetHan", ngayHetHan); // Vẫn trả về chuỗi cũ để user thấy mình đã nhập sai gì
            model.addAttribute("gioiHanSuDung", gioiHanSuDung);
            model.addAttribute("trangThai", trangThai);

            return "admin/coupons";
        }

        MaKhuyenMai khuyenMai = maKmid == null ? new MaKhuyenMai() : maKhuyenMaiRepository.findById(maKmid).orElse(new MaKhuyenMai());
        khuyenMai.setMaCode(normalizedCode);
        khuyenMai.setLoaiGiamGia(loaiGiamGia);
        khuyenMai.setGiaTriGiam(giaTriGiam);
        khuyenMai.setDonToiThieu(donToiThieu);
        khuyenMai.setNgayHetHan(parsedNgayHetHan); // <<< Dùng biến ngày tháng đã được parse thành công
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
        if (!isValidOrderStatusTransition(trangThaiCu, trangThai)) {
            redirectAttributes.addFlashAttribute("error", "Không thể chuyển trạng thái đơn hàng từ " + trangThaiCu + " sang " + trangThai + ".");
            return "redirect:/admin/don-hang";
        }

        if (!"Đã Hủy".equalsIgnoreCase(trangThaiCu) && "Đã Hủy".equalsIgnoreCase(trangThai)) {
            restoreStock(donHang);
        }
        donHang.setTrangThai(trangThai);
        if ("Đã Giao".equalsIgnoreCase(trangThai)) {
            donHang.setTrangThaiThanhToan("Đã Thanh Toán");
        }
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

    private boolean isValidOrderStatusTransition(String currentStatus, String nextStatus) {
        if (currentStatus == null || nextStatus == null || currentStatus.equalsIgnoreCase(nextStatus)) {
            return true;
        }

        if ("Đã Hủy".equalsIgnoreCase(currentStatus) || "Đã Giao".equalsIgnoreCase(currentStatus)) {
            return false;
        }

        if ("Chờ Xử Lý".equalsIgnoreCase(currentStatus)) {
            return "Đang Giao".equalsIgnoreCase(nextStatus) || "Đã Hủy".equalsIgnoreCase(nextStatus);
        }

        if ("Đang Giao".equalsIgnoreCase(currentStatus)) {
            return "Đã Giao".equalsIgnoreCase(nextStatus) || "Đã Hủy".equalsIgnoreCase(nextStatus);
        }

        return false;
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
