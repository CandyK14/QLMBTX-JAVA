package com.example.doan_muabantuixach.repository;

import com.example.doan_muabantuixach.entity.SanPham;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SanPhamRepository extends JpaRepository<SanPham, Integer> {
    @EntityGraph(attributePaths = {"danhMuc", "thuongHieu", "bienTheSanPhams", "bienTheSanPhams.hinhAnhSanPhams"})
    List<SanPham> findAllByOrderByMaSanPhamDesc();

    @EntityGraph(attributePaths = {"danhMuc", "thuongHieu", "bienTheSanPhams", "bienTheSanPhams.hinhAnhSanPhams"})
    List<SanPham> findByTrangThaiOrderByMaSanPhamDesc(String trangThai);

    @EntityGraph(attributePaths = {"danhMuc", "thuongHieu", "bienTheSanPhams", "bienTheSanPhams.hinhAnhSanPhams"})
    List<SanPham> findByTenSanPhamContainingIgnoreCaseAndTrangThaiOrderByMaSanPhamDesc(String keyword, String trangThai);

    @EntityGraph(attributePaths = {"danhMuc", "thuongHieu", "bienTheSanPhams", "bienTheSanPhams.hinhAnhSanPhams"})
    Optional<SanPham> findByMaSanPhamAndTrangThai(Integer maSanPham, String trangThai);
}
