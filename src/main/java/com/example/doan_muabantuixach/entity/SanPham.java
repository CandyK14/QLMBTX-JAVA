package com.example.doan_muabantuixach.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import org.hibernate.annotations.BatchSize;
import java.util.LinkedHashSet;
import java.util.Set;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;

@Entity
@Table(name = "SanPham")
public class SanPham {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaSanPham")
    private Integer maSanPham;

    @Column(name = "TenSanPham", nullable = false)
    private String tenSanPham;

    @Column(name = "MoTa", columnDefinition = "TEXT")
    private String moTa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaDanhMuc")
    private DanhMuc danhMuc;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaThuongHieu")
    private ThuongHieu thuongHieu;

    @Column(name = "ChatLieuChinh", length = 100)
    private String chatLieuChinh;

    @Column(name = "DipSuDung", length = 100)
    private String dipSuDung;

    @Column(name = "BoSuuTap", length = 100)
    private String boSuuTap;

    @Column(name = "TrangThai", nullable = false, length = 20)
    private String trangThai = "Hoạt Động";

    @Column(name = "NgayTao", insertable = false, updatable = false)
    private LocalDateTime ngayTao;

    @OneToMany(mappedBy = "sanPham", cascade = CascadeType.ALL)
    @BatchSize(size = 10)
    private Set<BienTheSanPham> bienTheSanPhams = new LinkedHashSet<>();

    @Transient
    public BigDecimal getGiaThapNhat() {
        return bienTheSanPhams.stream()
                .map(BienTheSanPham::getGiaBan)
                .filter(gia -> gia != null)
                .min(Comparator.naturalOrder())
                .orElse(BigDecimal.ZERO);
    }

    @Transient
    public String getAnhChinh() {
        return getBienTheChinh() == null ? "" : getBienTheChinh().getAnhChinh();
    }

    @Transient
    public BienTheSanPham getBienTheChinh() {
        return bienTheSanPhams.stream()
                .filter(bienThe -> bienThe.getAnhChinh() != null && !bienThe.getAnhChinh().isBlank())
                .min(Comparator.comparing(BienTheSanPham::getMaBienThe))
                .or(() -> bienTheSanPhams.stream().min(Comparator.comparing(BienTheSanPham::getMaBienThe)))
                .orElse(null);
    }

    @Transient
    public int getTongTonKho() {
        return bienTheSanPhams.stream()
                .filter(bienThe -> "Hoạt Động".equalsIgnoreCase(bienThe.getTrangThai()))
                .map(BienTheSanPham::getSoLuongTonKho)
                .filter(soLuong -> soLuong != null)
                .reduce(0, Integer::sum);
    }

    @Transient
    public boolean isConHang() {
        return getTongTonKho() > 0;
    }

    public Integer getMaSanPham() {
        return maSanPham;
    }

    public void setMaSanPham(Integer maSanPham) {
        this.maSanPham = maSanPham;
    }

    public String getTenSanPham() {
        return tenSanPham;
    }

    public void setTenSanPham(String tenSanPham) {
        this.tenSanPham = tenSanPham;
    }

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }

    public DanhMuc getDanhMuc() {
        return danhMuc;
    }

    public void setDanhMuc(DanhMuc danhMuc) {
        this.danhMuc = danhMuc;
    }

    public ThuongHieu getThuongHieu() {
        return thuongHieu;
    }

    public void setThuongHieu(ThuongHieu thuongHieu) {
        this.thuongHieu = thuongHieu;
    }

    public String getChatLieuChinh() {
        return chatLieuChinh;
    }

    public void setChatLieuChinh(String chatLieuChinh) {
        this.chatLieuChinh = chatLieuChinh;
    }

    public String getDipSuDung() {
        return dipSuDung;
    }

    public void setDipSuDung(String dipSuDung) {
        this.dipSuDung = dipSuDung;
    }

    public String getBoSuuTap() {
        return boSuuTap;
    }

    public void setBoSuuTap(String boSuuTap) {
        this.boSuuTap = boSuuTap;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public LocalDateTime getNgayTao() {
        return ngayTao;
    }

    public void setNgayTao(LocalDateTime ngayTao) {
        this.ngayTao = ngayTao;
    }

    public Set<BienTheSanPham> getBienTheSanPhams() {
        return bienTheSanPhams;
    }

    public void setBienTheSanPhams(Set<BienTheSanPham> bienTheSanPhams) {
        this.bienTheSanPhams = bienTheSanPhams;
    }
}
