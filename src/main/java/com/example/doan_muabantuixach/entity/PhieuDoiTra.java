package com.example.doan_muabantuixach.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "PhieuDoiTra")
public class PhieuDoiTra {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaPhieuDoiTra")
    private Integer maPhieuDoiTra;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaChiTietDonHang", nullable = false)
    private ChiTietDonHang chiTietDonHang;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaNguoiDung", nullable = false)
    private NguoiDung nguoiDung;

    @Column(name = "LoaiYeuCau", nullable = false, length = 10)
    private String loaiYeuCau;

    @Column(name = "LyDo", nullable = false, columnDefinition = "TEXT")
    private String lyDo;

    @Column(name = "TrangThai", nullable = false, length = 20)
    private String trangThai = "Chờ Xử Lý";

    @Column(name = "NgayYeuCau", insertable = false, updatable = false)
    private LocalDateTime ngayYeuCau;

    @Column(name = "GhiChuAdmin", columnDefinition = "TEXT")
    private String ghiChuAdmin;

    public Integer getMaPhieuDoiTra() {
        return maPhieuDoiTra;
    }

    public void setMaPhieuDoiTra(Integer maPhieuDoiTra) {
        this.maPhieuDoiTra = maPhieuDoiTra;
    }

    public ChiTietDonHang getChiTietDonHang() {
        return chiTietDonHang;
    }

    public void setChiTietDonHang(ChiTietDonHang chiTietDonHang) {
        this.chiTietDonHang = chiTietDonHang;
    }

    public NguoiDung getNguoiDung() {
        return nguoiDung;
    }

    public void setNguoiDung(NguoiDung nguoiDung) {
        this.nguoiDung = nguoiDung;
    }

    public String getLoaiYeuCau() {
        return loaiYeuCau;
    }

    public void setLoaiYeuCau(String loaiYeuCau) {
        this.loaiYeuCau = loaiYeuCau;
    }

    public String getLyDo() {
        return lyDo;
    }

    public void setLyDo(String lyDo) {
        this.lyDo = lyDo;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public LocalDateTime getNgayYeuCau() {
        return ngayYeuCau;
    }

    public void setNgayYeuCau(LocalDateTime ngayYeuCau) {
        this.ngayYeuCau = ngayYeuCau;
    }

    public String getGhiChuAdmin() {
        return ghiChuAdmin;
    }

    public void setGhiChuAdmin(String ghiChuAdmin) {
        this.ghiChuAdmin = ghiChuAdmin;
    }
}
