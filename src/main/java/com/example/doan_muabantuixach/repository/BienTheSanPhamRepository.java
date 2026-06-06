package com.example.doan_muabantuixach.repository;

import com.example.doan_muabantuixach.entity.BienTheSanPham;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BienTheSanPhamRepository extends JpaRepository<BienTheSanPham, Integer> {
    @EntityGraph(attributePaths = {"sanPham", "hinhAnhSanPhams"})
    Optional<BienTheSanPham> findByMaBienTheAndTrangThai(Integer maBienThe, String trangThai);

    @EntityGraph(attributePaths = {"sanPham", "hinhAnhSanPhams"})
    List<BienTheSanPham> findAllByOrderByMaBienTheDesc();

    @EntityGraph(attributePaths = {"sanPham", "hinhAnhSanPhams"})
    List<BienTheSanPham> findBySanPham_MaSanPhamAndTrangThai(Integer maSanPham, String trangThai);
}
