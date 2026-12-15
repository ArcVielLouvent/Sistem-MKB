package com.josjis.mkb.repository;

import com.josjis.mkb.domain.RiwayatPindah;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RiwayatPindahRepository extends JpaRepository<RiwayatPindah, Long> {

    List<RiwayatPindah> findByHewanIdOrderByWaktuDesc(Long idHewan);
}
