package com.example.doan_muabantuixach.repository;

import com.example.doan_muabantuixach.entity.GioHang;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GioHangRepository extends JpaRepository<GioHang, Integer> {
    @EntityGraph(attributePaths = {"nguoiDung", "bienThe", "bienThe.sanPham", "bienThe.hinhAnhSanPhams"})
    List<GioHang> findByNguoiDung_MaNguoiDungOrderByNgayThemDesc(Integer maNguoiDung);

    Optional<GioHang> findByNguoiDung_MaNguoiDungAndBienThe_MaBienThe(Integer maNguoiDung, Integer maBienThe);

    long countByNguoiDung_MaNguoiDung(Integer maNguoiDung);

    void deleteByNguoiDung_MaNguoiDungAndMaMucGioHang(Integer maNguoiDung, Integer maMucGioHang);

    void deleteByNguoiDung_MaNguoiDung(Integer maNguoiDung);
}
