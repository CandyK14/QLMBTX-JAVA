package com.example.doan_muabantuixach.repository;

import com.example.doan_muabantuixach.entity.ThuongHieu;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ThuongHieuRepository extends JpaRepository<ThuongHieu, Integer> {
    List<ThuongHieu> findByTrangThaiOrderByTenThuongHieuAsc(String trangThai);

    List<ThuongHieu> findAllByOrderByTenThuongHieuAsc();
}
