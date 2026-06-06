package com.example.doan_muabantuixach.repository;

import com.example.doan_muabantuixach.entity.PhieuDoiTra;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PhieuDoiTraRepository extends JpaRepository<PhieuDoiTra, Integer> {
    @EntityGraph(attributePaths = {"chiTietDonHang", "chiTietDonHang.donHang", "chiTietDonHang.bienThe", "chiTietDonHang.bienThe.sanPham", "nguoiDung"})
    List<PhieuDoiTra> findAllByOrderByMaPhieuDoiTraDesc();

    @EntityGraph(attributePaths = {"chiTietDonHang", "chiTietDonHang.bienThe", "chiTietDonHang.bienThe.sanPham"})
    List<PhieuDoiTra> findByNguoiDung_MaNguoiDungOrderByMaPhieuDoiTraDesc(Integer maNguoiDung);

    @EntityGraph(attributePaths = {"chiTietDonHang", "chiTietDonHang.bienThe", "chiTietDonHang.bienThe.sanPham"})
    List<PhieuDoiTra> findByNguoiDung_MaNguoiDungAndChiTietDonHang_DonHang_MaDonHangOrderByMaPhieuDoiTraDesc(Integer maNguoiDung, Integer maDonHang);

    Optional<PhieuDoiTra> findByChiTietDonHang_MaChiTietDonHangAndNguoiDung_MaNguoiDung(Integer maChiTietDonHang, Integer maNguoiDung);
}
