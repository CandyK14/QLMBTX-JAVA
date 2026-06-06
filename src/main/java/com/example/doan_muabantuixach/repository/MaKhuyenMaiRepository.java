package com.example.doan_muabantuixach.repository;

import com.example.doan_muabantuixach.entity.MaKhuyenMai;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MaKhuyenMaiRepository extends JpaRepository<MaKhuyenMai, Integer> {
    Optional<MaKhuyenMai> findByMaCodeIgnoreCaseAndTrangThai(String maCode, String trangThai);

    Optional<MaKhuyenMai> findByMaCodeIgnoreCase(String maCode);

    List<MaKhuyenMai> findAllByOrderByMaKmidDesc();
}
