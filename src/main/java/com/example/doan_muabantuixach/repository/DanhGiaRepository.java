package com.example.doan_muabantuixach.repository;

import com.example.doan_muabantuixach.entity.DanhGia;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DanhGiaRepository extends JpaRepository<DanhGia, Integer> {
    @EntityGraph(attributePaths = {"nguoiDung"})
    List<DanhGia> findBySanPham_MaSanPhamOrderByMaDanhGiaDesc(Integer maSanPham);

    Optional<DanhGia> findBySanPham_MaSanPhamAndNguoiDung_MaNguoiDung(Integer maSanPham, Integer maNguoiDung);
}
