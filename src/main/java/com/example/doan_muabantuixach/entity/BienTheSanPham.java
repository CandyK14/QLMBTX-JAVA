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

@Entity
@Table(name = "BienTheSanPham")
public class BienTheSanPham {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaBienThe")
    private Integer maBienThe;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaSanPham", nullable = false)
    private SanPham sanPham;

    @Column(name = "SKU", nullable = false, unique = true, length = 100)
    private String sku;

    @Column(name = "MauSac", length = 50)
    private String mauSac;

    @Column(name = "ChieuDaiCM")
    private BigDecimal chieuDaiCm;

    @Column(name = "ChieuRongCM")
    private BigDecimal chieuRongCm;

    @Column(name = "ChieuCaoCM")
    private BigDecimal chieuCaoCm;

    @Column(name = "CanNangGram")
    private Integer canNangGram;

    @Column(name = "GiaBan", nullable = false)
    private BigDecimal giaBan;

    @Column(name = "GiaGoc")
    private BigDecimal giaGoc;

    @Column(name = "SoLuongTonKho", nullable = false)
    private Integer soLuongTonKho = 0;

    @Column(name = "TrangThai", nullable = false, length = 20)
    private String trangThai = "Hoạt Động";

    @OneToMany(mappedBy = "bienThe", cascade = CascadeType.ALL)
    @BatchSize(size = 20)
    private Set<HinhAnhSanPham> hinhAnhSanPhams = new LinkedHashSet<>();

    @Transient
    public String getAnhChinh() {
        return hinhAnhSanPhams.stream()
                .filter(hinhAnh -> Boolean.TRUE.equals(hinhAnh.getLaAnhChinh()))
                .map(HinhAnhSanPham::getUrl)
                .findFirst()
                .or(() -> hinhAnhSanPhams.stream().map(HinhAnhSanPham::getUrl).findFirst())
                .orElse("");
    }

    public Integer getMaBienThe() {
        return maBienThe;
    }

    public void setMaBienThe(Integer maBienThe) {
        this.maBienThe = maBienThe;
    }

    public SanPham getSanPham() {
        return sanPham;
    }

    public void setSanPham(SanPham sanPham) {
        this.sanPham = sanPham;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getMauSac() {
        return mauSac;
    }

    public void setMauSac(String mauSac) {
        this.mauSac = mauSac;
    }

    public BigDecimal getChieuDaiCm() {
        return chieuDaiCm;
    }

    public void setChieuDaiCm(BigDecimal chieuDaiCm) {
        this.chieuDaiCm = chieuDaiCm;
    }

    public BigDecimal getChieuRongCm() {
        return chieuRongCm;
    }

    public void setChieuRongCm(BigDecimal chieuRongCm) {
        this.chieuRongCm = chieuRongCm;
    }

    public BigDecimal getChieuCaoCm() {
        return chieuCaoCm;
    }

    public void setChieuCaoCm(BigDecimal chieuCaoCm) {
        this.chieuCaoCm = chieuCaoCm;
    }

    public Integer getCanNangGram() {
        return canNangGram;
    }

    public void setCanNangGram(Integer canNangGram) {
        this.canNangGram = canNangGram;
    }

    public BigDecimal getGiaBan() {
        return giaBan;
    }

    public void setGiaBan(BigDecimal giaBan) {
        this.giaBan = giaBan;
    }

    public BigDecimal getGiaGoc() {
        return giaGoc;
    }

    public void setGiaGoc(BigDecimal giaGoc) {
        this.giaGoc = giaGoc;
    }

    public Integer getSoLuongTonKho() {
        return soLuongTonKho;
    }

    public int getSoLuongTonKhoAnToan() {
        return soLuongTonKho == null ? 0 : soLuongTonKho;
    }

    public void setSoLuongTonKho(Integer soLuongTonKho) {
        this.soLuongTonKho = soLuongTonKho;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public Set<HinhAnhSanPham> getHinhAnhSanPhams() {
        return hinhAnhSanPhams;
    }

    public void setHinhAnhSanPhams(Set<HinhAnhSanPham> hinhAnhSanPhams) {
        this.hinhAnhSanPhams = hinhAnhSanPhams;
    }
}
