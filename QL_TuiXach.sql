CREATE DATABASE IF NOT EXISTS QL_TuiXach CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE QL_TuiXach;

-- 1. NguoiDung
CREATE TABLE NguoiDung (
    MaNguoiDung INT AUTO_INCREMENT PRIMARY KEY,
    HoTen VARCHAR(100) NOT NULL,
    Email VARCHAR(100) NOT NULL UNIQUE,
    MatKhauHash VARCHAR(255) NOT NULL,
    SoDienThoai VARCHAR(15) UNIQUE,
    VaiTro VARCHAR(20) NOT NULL DEFAULT 'Người Dùng' CHECK (VaiTro IN ('Người Dùng', 'Admin')),
    TrangThai VARCHAR(20) NOT NULL DEFAULT 'Hoạt Động' CHECK (TrangThai IN ('Hoạt Động', 'Tạm Khóa')),
    NgayTao DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 2. ThuongHieu
CREATE TABLE ThuongHieu (
    MaThuongHieu INT AUTO_INCREMENT PRIMARY KEY,
    TenThuongHieu VARCHAR(100) NOT NULL,
    Logo VARCHAR(255),
    MoTa TEXT,
    TrangThai VARCHAR(20) NOT NULL DEFAULT 'Hoạt Động' CHECK (TrangThai IN ('Hoạt Động', 'Ngừng Kinh Doanh'))
);

-- 3. DanhMuc
CREATE TABLE DanhMuc (
    MaDanhMuc INT AUTO_INCREMENT PRIMARY KEY,
    TenDanhMuc VARCHAR(100) NOT NULL,
    MoTa TEXT,
    MaDanhMucCha INT,
    AnhDaiDien VARCHAR(255),
    TrangThai VARCHAR(20) NOT NULL DEFAULT 'Hoạt Động' CHECK (TrangThai IN ('Hoạt Động', 'Ngừng Kinh Doanh')),
    FOREIGN KEY (MaDanhMucCha) REFERENCES DanhMuc(MaDanhMuc)
);

-- 4. SanPham
CREATE TABLE SanPham (
    MaSanPham INT AUTO_INCREMENT PRIMARY KEY,
    TenSanPham VARCHAR(255) NOT NULL,
    MoTa TEXT,
    MaDanhMuc INT,
    MaThuongHieu INT,
    ChatLieuChinh VARCHAR(100) NULL,
    DipSuDung VARCHAR(100) NULL,
    BoSuuTap VARCHAR(100) NULL,
    TrangThai VARCHAR(30) NOT NULL DEFAULT 'Hoạt Động' CHECK (TrangThai IN ('Hoạt Động', 'Ngừng Kinh Doanh', 'Đã Xóa')),
    NgayTao DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (MaDanhMuc) REFERENCES DanhMuc(MaDanhMuc),
    FOREIGN KEY (MaThuongHieu) REFERENCES ThuongHieu(MaThuongHieu)
);

-- 5. BienTheSanPham
CREATE TABLE BienTheSanPham (
    MaBienThe INT AUTO_INCREMENT PRIMARY KEY,
    MaSanPham INT NOT NULL,
    SKU VARCHAR(100) NOT NULL UNIQUE,
    MauSac VARCHAR(50),
    ChieuDaiCM DECIMAL(5, 1) NULL,
    ChieuRongCM DECIMAL(5, 1) NULL,
    ChieuCaoCM DECIMAL(5, 1) NULL,
    CanNangGram INT NULL,
    GiaBan DECIMAL(12, 2) NOT NULL,
    GiaGoc DECIMAL(12, 2),
    SoLuongTonKho INT NOT NULL DEFAULT 0,
    TrangThai VARCHAR(30) NOT NULL DEFAULT 'Hoạt Động' CHECK (TrangThai IN ('Hoạt Động', 'Ngừng Kinh Doanh', 'Đã Xóa')),
    FOREIGN KEY (MaSanPham) REFERENCES SanPham(MaSanPham)
);

-- 6. HinhAnhSanPham
CREATE TABLE HinhAnhSanPham (
    MaHinhAnh INT AUTO_INCREMENT PRIMARY KEY,
    MaBienThe INT NOT NULL,
    URL VARCHAR(255) NOT NULL,
    LaAnhChinh TINYINT(1) DEFAULT 0,
    FOREIGN KEY (MaBienThe) REFERENCES BienTheSanPham(MaBienThe)
);

-- 7. DiaChi (Thêm TrangThai, bỏ ON DELETE CASCADE để giữ lại địa chỉ cho đơn hàng cũ)
CREATE TABLE DiaChi (
    MaDiaChi INT AUTO_INCREMENT PRIMARY KEY,
    MaNguoiDung INT NOT NULL,
    TenNguoiNhan VARCHAR(100) NOT NULL,
    SoDienThoai VARCHAR(15) NOT NULL,
    SoNhaDuong VARCHAR(255) NOT NULL,
    PhuongXa VARCHAR(100) NOT NULL,
    QuanHuyen VARCHAR(100) NOT NULL,
    TinhThanhPho VARCHAR(100) NOT NULL,
    LaMacDinh TINYINT(1) DEFAULT 0,
    TrangThai VARCHAR(20) NOT NULL DEFAULT 'Hoạt Động' CHECK (TrangThai IN ('Hoạt Động', 'Đã Xóa')),
    FOREIGN KEY (MaNguoiDung) REFERENCES NguoiDung(MaNguoiDung)
);

-- 8. MaKhuyenMai (Thêm TrangThai)
CREATE TABLE MaKhuyenMai (
    MaKMID INT AUTO_INCREMENT PRIMARY KEY,
    MaCode VARCHAR(50) NOT NULL UNIQUE,
    LoaiGiamGia VARCHAR(20) NOT NULL,
    GiaTriGiam DECIMAL(10, 2) NOT NULL,
    DonToiThieu DECIMAL(10, 2) DEFAULT 0.00,
    NgayHetHan DATE NOT NULL,
    GioiHanSuDung INT DEFAULT 100,
    SoLanDaDung INT DEFAULT 0,
    TrangThai VARCHAR(20) NOT NULL DEFAULT 'Hoạt Động' CHECK (TrangThai IN ('Hoạt Động', 'Tạm Dừng', 'Đã Xóa'))
);

-- 9. DonHang
CREATE TABLE DonHang (
    MaDonHang INT AUTO_INCREMENT PRIMARY KEY,
    MaNguoiDung INT NOT NULL,
    NgayDat DATETIME DEFAULT CURRENT_TIMESTAMP,
    MaDiaChiGiao INT NOT NULL,
    TrangThai VARCHAR(30) NOT NULL DEFAULT 'Chờ Xử Lý',
    PhuongThucThanhToan VARCHAR(50) DEFAULT 'COD',
    TrangThaiThanhToan VARCHAR(30) DEFAULT 'Chưa Thanh Toán',
    TongTienHang DECIMAL(14, 2) NOT NULL,
    PhiVanChuyen DECIMAL(10, 2) DEFAULT 0.00,
    SoTienGiamGia DECIMAL(14, 2) DEFAULT 0.00,
    TongThanhToan DECIMAL(14, 2) NOT NULL,
    MaKMID INT,
    GhiChu TEXT,
    FOREIGN KEY (MaNguoiDung) REFERENCES NguoiDung(MaNguoiDung),
    FOREIGN KEY (MaDiaChiGiao) REFERENCES DiaChi(MaDiaChi),
    FOREIGN KEY (MaKMID) REFERENCES MaKhuyenMai(MaKMID)
);

-- 10. LichSuDonHang (Bảng mới: Theo dõi tiến trình vận chuyển/xử lý)
CREATE TABLE LichSuDonHang (
    MaLichSu INT AUTO_INCREMENT PRIMARY KEY,
    MaDonHang INT NOT NULL,
    TrangThaiCu VARCHAR(30),
    TrangThaiMoi VARCHAR(30) NOT NULL,
    ThoiGianCapNhat DATETIME DEFAULT CURRENT_TIMESTAMP,
    GhiChu TEXT,
    FOREIGN KEY (MaDonHang) REFERENCES DonHang(MaDonHang)
);

-- 11. ChiTietDonHang
CREATE TABLE ChiTietDonHang (
    MaChiTietDonHang INT AUTO_INCREMENT PRIMARY KEY,
    MaDonHang INT NOT NULL,
    MaBienThe INT NOT NULL,
    SoLuong INT NOT NULL,
    GiaLucMua DECIMAL(12, 2) NOT NULL,
    FOREIGN KEY (MaDonHang) REFERENCES DonHang(MaDonHang),
    FOREIGN KEY (MaBienThe) REFERENCES BienTheSanPham(MaBienThe)
);

-- 12. GioHang (Giữ ON DELETE CASCADE vì giỏ hàng là dữ liệu tạm, xóa user/biến thể thì xóa giỏ hàng)
CREATE TABLE GioHang (
    MaMucGioHang INT AUTO_INCREMENT PRIMARY KEY,
    MaNguoiDung INT NOT NULL,
    MaBienThe INT NOT NULL,
    SoLuong INT NOT NULL DEFAULT 1,
    NgayThem DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (MaNguoiDung) REFERENCES NguoiDung(MaNguoiDung) ON DELETE CASCADE,
    FOREIGN KEY (MaBienThe) REFERENCES BienTheSanPham(MaBienThe) ON DELETE CASCADE,
    CONSTRAINT UQ_GioHang_NguoiDung_BienThe UNIQUE (MaNguoiDung, MaBienThe)
);

-- 13. DanhGia
CREATE TABLE DanhGia (
    MaDanhGia INT AUTO_INCREMENT PRIMARY KEY,
    MaSanPham INT NOT NULL,
    MaNguoiDung INT NOT NULL,
    Diem TINYINT NOT NULL,
    BinhLuan TEXT,
    NgayDanhGia DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (MaSanPham) REFERENCES SanPham(MaSanPham),
    FOREIGN KEY (MaNguoiDung) REFERENCES NguoiDung(MaNguoiDung)
);

-- 14. PhieuDoiTra
CREATE TABLE PhieuDoiTra (
    MaPhieuDoiTra INT AUTO_INCREMENT PRIMARY KEY,
    MaChiTietDonHang INT NOT NULL,
    MaNguoiDung INT NOT NULL,
    LoaiYeuCau VARCHAR(10) NOT NULL,
    LyDo TEXT NOT NULL,
    TrangThai VARCHAR(20) NOT NULL DEFAULT 'Chờ Xử Lý',
    NgayYeuCau DATETIME DEFAULT CURRENT_TIMESTAMP,
    GhiChuAdmin TEXT NULL,
    FOREIGN KEY (MaChiTietDonHang) REFERENCES ChiTietDonHang(MaChiTietDonHang),
    FOREIGN KEY (MaNguoiDung) REFERENCES NguoiDung(MaNguoiDung)
);

--- DỮ LIỆU MẪU ĐÃ CẬP NHẬT ---

-- 1. Thêm NguoiDung
INSERT INTO NguoiDung (HoTen, Email, MatKhauHash, SoDienThoai, VaiTro) VALUES
('Nguyễn Văn A', 'nguyenvana@gmail.com', '123', '0901234567', 'Người Dùng'),
('Trần Thị B', 'tranthib@gmail.com', '123', '0907654321', 'Người Dùng'),
('Admin Quản Trị', 'admin@shop.com', '123', '0808080808', 'Admin'),
('Lê Minh Cường', 'leminhcuong@gmail.com', '123', '0912345678', 'Người Dùng'),
('Phạm Hồng Duyên', 'phamhongduyen@gmail.com', '123', '0987654321', 'Người Dùng');

-- 2. Thêm ThuongHieu
INSERT INTO ThuongHieu (TenThuongHieu, MoTa) VALUES
('Gucci', 'Thương hiệu thời trang cao cấp của Ý'),
('Chanel', 'Thương hiệu thời trang cao cấp của Pháp'),
('Juno', 'Thương hiệu túi xách tầm trung Việt Nam'),
('Vascara', 'Thương hiệu giày và túi xách Việt Nam'),
('Charles & Keith', 'Thương hiệu thời trang Singapore'),
('Coach', 'Thương hiệu thời trang cao cấp của Mỹ');

-- 3. Thêm DanhMuc
INSERT INTO DanhMuc (TenDanhMuc, MoTa, MaDanhMucCha) VALUES
('Túi Đeo Chéo', 'Túi đeo chéo thời trang', NULL),
('Túi Tote', 'Túi xách bản lớn, phù hợp đi làm, dạo phố', NULL),
('Túi Cầm Tay (Clutch)', 'Túi nhỏ cầm tay, chuyên dự tiệc', NULL),
('Túi Đeo Vai', 'Túi đeo vai (Shoulder bag)', NULL),
('Túi Đeo Bụng', 'Túi đeo hông, đeo bụng (Belt bag)', NULL);

-- 4. Thêm SanPham
INSERT INTO SanPham (TenSanPham, MoTa, MaDanhMuc, MaThuongHieu, ChatLieuChinh, DipSuDung, BoSuuTap) VALUES
('Túi Đeo Chéo Vascara Basic Khóa Tròn', 'Thiết kế basic, điểm nhấn khóa kim loại tròn.', 1, 4, 'Da tổng hợp (PU)', 'Dạo phố', 'Basic Collection'),
('Túi Đeo Chéo Juno Phối Nắp Gập', 'Thiết kế nắp gập thanh lịch, phối màu tương phản.', 1, 3, 'Da tổng hợp (PU)', 'Đi làm, Dạo phố', 'Urban'),
('Túi Tote Da Thật Gucci Marmont', 'Dòng túi cao cấp Gucci Marmont, da thật 100%.', 2, 1, 'Da thật (Calfskin)', 'Dự tiệc, Đi làm', 'GG Marmont');

-- 5. Thêm BienTheSanPham
INSERT INTO BienTheSanPham (MaSanPham, SKU, MauSac, ChieuDaiCM, ChieuRongCM, ChieuCaoCM, CanNangGram, GiaBan, GiaGoc, SoLuongTonKho) VALUES
(1, 'VAS-DC-BLK', 'Đen', 22.0, 8.0, 15.0, 450, 550000.00, 650000.00, 50),
(1, 'VAS-DC-WHT', 'Trắng', 22.0, 8.0, 15.0, 450, 550000.00, 650000.00, 30),
(2, 'JUN-DC-GRY', 'Xám Phối Trắng', 24.0, 9.0, 16.0, 500, 690000.00, NULL, 25),
(3, 'GUC-TOTE-BLK', 'Đen', 38.0, 12.0, 28.0, 950, 45000000.00, NULL, 5);

-- 6. Thêm HinhAnhSanPham
INSERT INTO HinhAnhSanPham (MaBienThe, URL, LaAnhChinh) VALUES
(1, '/img/1_den_main.jpg', 1),
(1, '/img/1_den_mat_sau.jpg', 0),
(1, '/img/1_den_ben_trong.jpg', 0),
(2, '/img/1_trang_main.jpg', 1),
(3, '/img/2_xam_main.jpg', 1),
(4, '/img/3_den_main.jpg', 1);

-- 7. Thêm DiaChi
INSERT INTO DiaChi (MaNguoiDung, TenNguoiNhan, SoDienThoai, SoNhaDuong, PhuongXa, QuanHuyen, TinhThanhPho, LaMacDinh) VALUES
(1, 'Nguyễn Văn A', '0901234567', '123 Đường ABC', 'Phường 10', 'Quận 3', 'TP. Hồ Chí Minh', 1),
(2, 'Trần Thị B', '0907654321', '789 Đường LMN', 'Phường Hàng Bột', 'Quận Đống Đa', 'Hà Nội', 1);

-- 8. Thêm MaKhuyenMai
INSERT INTO MaKhuyenMai (MaCode, LoaiGiamGia, GiaTriGiam, DonToiThieu, NgayHetHan, GioiHanSuDung) VALUES
('CHAOBANMOI', 'Số Tiền', 50000.00, 300000.00, '2026-12-31', 1000),
('FREESHIP', 'Số Tiền', 30000.00, 200000.00, '2026-11-30', 500);

-- 9. Thêm DonHang
INSERT INTO DonHang (MaNguoiDung, MaDiaChiGiao, TrangThai, PhuongThucThanhToan, TrangThaiThanhToan, TongTienHang, PhiVanChuyen, SoTienGiamGia, TongThanhToan, MaKMID, GhiChu) VALUES
(2, 2, 'Đã Giao', 'COD', 'Đã Thanh Toán', 690000.00, 30000.00, 50000.00, 670000.00, 1, ''),
(1, 1, 'Đang Giao', 'COD', 'Chưa Thanh Toán', 550000.00, 0.00, 0.00, 550000.00, NULL, 'Giao nhanh giúp');

-- 10. Thêm LichSuDonHang
INSERT INTO LichSuDonHang (MaDonHang, TrangThaiCu, TrangThaiMoi, GhiChu) VALUES
(1, NULL, 'Chờ Xử Lý', 'Đơn hàng mới được tạo'),
(1, 'Chờ Xử Lý', 'Đang Giao', 'Đã bàn giao cho đơn vị vận chuyển'),
(1, 'Đang Giao', 'Đã Giao', 'Giao hàng thành công'),
(2, NULL, 'Chờ Xử Lý', 'Đơn hàng mới được tạo'),
(2, 'Chờ Xử Lý', 'Đang Giao', 'Đang trên đường giao');

-- 11. Thêm ChiTietDonHang
INSERT INTO ChiTietDonHang (MaDonHang, MaBienThe, SoLuong, GiaLucMua) VALUES
(1, 3, 1, 690000.00),
(2, 1, 1, 550000.00);

-- 12. Thêm GioHang
INSERT INTO GioHang (MaNguoiDung, MaBienThe, SoLuong) VALUES
(4, 1, 1);

-- 13. Thêm DanhGia
INSERT INTO DanhGia (MaSanPham, MaNguoiDung, Diem, BinhLuan) VALUES
(2, 2, 5, 'Túi đẹp, y hình, màu xám phối trắng rất sang.'),
(1, 1, 4, 'Túi Vascara xinh, nhưng quai đeo hơi mảnh.');

-- 14. Thêm PhieuDoiTra
INSERT INTO PhieuDoiTra (MaChiTietDonHang, MaNguoiDung, LoaiYeuCau, LyDo, TrangThai) VALUES
(1, 2, 'Đổi', 'Túi bị sứt chỉ ở nắp gập, yêu cầu đổi mẫu mới cùng màu.', 'Chờ Xử Lý');