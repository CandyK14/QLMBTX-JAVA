package com.example.doan_muabantuixach.repository;

import com.example.doan_muabantuixach.entity.DonHang;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DonHangRepository extends JpaRepository<DonHang, Integer> {
    @EntityGraph(attributePaths = {"nguoiDung", "diaChiGiao", "chiTietDonHangs", "chiTietDonHangs.bienThe", "chiTietDonHangs.bienThe.sanPham", "chiTietDonHangs.bienThe.hinhAnhSanPhams"})
    List<DonHang> findByNguoiDung_MaNguoiDungOrderByMaDonHangDesc(Integer maNguoiDung);

    @EntityGraph(attributePaths = {"nguoiDung", "diaChiGiao", "chiTietDonHangs", "chiTietDonHangs.bienThe", "chiTietDonHangs.bienThe.sanPham", "chiTietDonHangs.bienThe.hinhAnhSanPhams"})
    Optional<DonHang> findByMaDonHangAndNguoiDung_MaNguoiDung(Integer maDonHang, Integer maNguoiDung);

    @EntityGraph(attributePaths = {"nguoiDung", "diaChiGiao"})
    List<DonHang> findAllByOrderByMaDonHangDesc();
}
