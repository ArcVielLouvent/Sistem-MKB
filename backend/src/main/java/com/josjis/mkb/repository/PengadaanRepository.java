package com.josjis.mkb.repository;

import com.josjis.mkb.domain.Pengadaan;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PengadaanRepository extends JpaRepository<Pengadaan, Long> {

    List<Pengadaan> findAllByOrderByIdDesc();
}
