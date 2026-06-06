package com.example.doan_muabantuixach.repository;

import com.example.doan_muabantuixach.entity.DiaChi;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DiaChiRepository extends JpaRepository<DiaChi, Integer> {
    List<DiaChi> findByNguoiDung_MaNguoiDungAndTrangThaiOrderByLaMacDinhDesc(Integer maNguoiDung, String trangThai);

    Optional<DiaChi> findFirstByNguoiDung_MaNguoiDungAndTrangThaiOrderByLaMacDinhDesc(Integer maNguoiDung, String trangThai);

    Optional<DiaChi> findByMaDiaChiAndNguoiDung_MaNguoiDung(Integer maDiaChi, Integer maNguoiDung);
}
