package com.example.doan_muabantuixach.repository;

import com.example.doan_muabantuixach.entity.LichSuDonHang;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LichSuDonHangRepository extends JpaRepository<LichSuDonHang, Integer> {
    List<LichSuDonHang> findByDonHang_MaDonHangOrderByMaLichSuDesc(Integer maDonHang);

    Optional<LichSuDonHang> findFirstByDonHang_MaDonHangAndTrangThaiMoiOrderByMaLichSuDesc(Integer maDonHang, String trangThaiMoi);
}
