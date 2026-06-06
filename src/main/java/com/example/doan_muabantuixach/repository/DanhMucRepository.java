package com.example.doan_muabantuixach.repository;

import com.example.doan_muabantuixach.entity.DanhMuc;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DanhMucRepository extends JpaRepository<DanhMuc, Integer> {
    List<DanhMuc> findByTrangThaiOrderByTenDanhMucAsc(String trangThai);

    List<DanhMuc> findAllByOrderByTenDanhMucAsc();
}
