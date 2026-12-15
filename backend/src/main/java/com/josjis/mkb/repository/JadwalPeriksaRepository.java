package com.josjis.mkb.repository;

import com.josjis.mkb.domain.JadwalPeriksa;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JadwalPeriksaRepository extends JpaRepository<JadwalPeriksa, Long> {

    List<JadwalPeriksa> findAllByOrderByTanggalAsc();

    List<JadwalPeriksa> findByDokterIdOrderByTanggalAsc(Long idDokter);
}
