package com.example.doan_muabantuixach.repository;

import com.example.doan_muabantuixach.entity.ChiTietDonHang;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ChiTietDonHangRepository extends JpaRepository<ChiTietDonHang, Integer> {
    @EntityGraph(attributePaths = {"donHang", "bienThe", "bienThe.sanPham"})
    Optional<ChiTietDonHang> findByMaChiTietDonHangAndDonHang_NguoiDung_MaNguoiDung(Integer maChiTietDonHang, Integer maNguoiDung);
}
