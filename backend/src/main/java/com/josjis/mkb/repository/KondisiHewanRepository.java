package com.josjis.mkb.repository;

import com.josjis.mkb.domain.KondisiHewan;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KondisiHewanRepository extends JpaRepository<KondisiHewan, Long> {

    List<KondisiHewan> findByHewanIdOrderByTanggalDesc(Long idHewan);

    List<KondisiHewan> findByTanggal(java.time.LocalDate tanggal);
}
