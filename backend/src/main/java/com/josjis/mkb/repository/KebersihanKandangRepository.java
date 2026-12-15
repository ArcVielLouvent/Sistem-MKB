package com.josjis.mkb.repository;

import com.josjis.mkb.domain.KebersihanKandang;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KebersihanKandangRepository extends JpaRepository<KebersihanKandang, Long> {

    List<KebersihanKandang> findByKandangIdOrderByWaktuDesc(Long idKandang);
}
