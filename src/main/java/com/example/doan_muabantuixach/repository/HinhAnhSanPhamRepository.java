package com.example.doan_muabantuixach.repository;

import com.example.doan_muabantuixach.entity.HinhAnhSanPham;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HinhAnhSanPhamRepository extends JpaRepository<HinhAnhSanPham, Integer> {
    List<HinhAnhSanPham> findByBienThe_MaBienThe(Integer maBienThe);
}
