package com.example.doan_muabantuixach.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "MaKhuyenMai")
public class MaKhuyenMai {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaKMID")
    private Integer maKmid;

    @Column(name = "MaCode", nullable = false, unique = true, length = 50)
    private String maCode;

    @Column(name = "LoaiGiamGia", nullable = false, length = 10)
    private String loaiGiamGia;

    @Column(name = "GiaTriGiam", nullable = false)
    private BigDecimal giaTriGiam;

    @Column(name = "DonToiThieu")
    private BigDecimal donToiThieu = BigDecimal.ZERO;

    @Column(name = "NgayHetHan", nullable = false)
    private LocalDate ngayHetHan;

    @Column(name = "GioiHanSuDung")
    private Integer gioiHanSuDung = 100;

    @Column(name = "SoLanDaDung")
    private Integer soLanDaDung = 0;

    @Column(name = "TrangThai", nullable = false, length = 20)
    private String trangThai = "Hoạt Động";

    public Integer getMaKmid() {
        return maKmid;
    }

    public void setMaKmid(Integer maKmid) {
        this.maKmid = maKmid;
    }

    public String getMaCode() {
        return maCode;
    }

    public void setMaCode(String maCode) {
        this.maCode = maCode;
    }

    public String getLoaiGiamGia() {
        return loaiGiamGia;
    }

    public void setLoaiGiamGia(String loaiGiamGia) {
        this.loaiGiamGia = loaiGiamGia;
    }

    public BigDecimal getGiaTriGiam() {
        return giaTriGiam;
    }

    public void setGiaTriGiam(BigDecimal giaTriGiam) {
        this.giaTriGiam = giaTriGiam;
    }

    public BigDecimal getDonToiThieu() {
        return donToiThieu;
    }

    public void setDonToiThieu(BigDecimal donToiThieu) {
        this.donToiThieu = donToiThieu;
    }

    public LocalDate getNgayHetHan() {
        return ngayHetHan;
    }

    public void setNgayHetHan(LocalDate ngayHetHan) {
        this.ngayHetHan = ngayHetHan;
    }

    public Integer getGioiHanSuDung() {
        return gioiHanSuDung;
    }

    public void setGioiHanSuDung(Integer gioiHanSuDung) {
        this.gioiHanSuDung = gioiHanSuDung;
    }

    public Integer getSoLanDaDung() {
        return soLanDaDung;
    }

    public void setSoLanDaDung(Integer soLanDaDung) {
        this.soLanDaDung = soLanDaDung;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }
}
