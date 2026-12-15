package com.josjis.mkb.repository;

import com.josjis.mkb.domain.TugasMakan;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TugasMakanRepository extends JpaRepository<TugasMakan, Long> {

    List<TugasMakan> findByTanggalOrderByIdAsc(LocalDate tanggal);

    boolean existsByHewanIdAndTemplateIdAndTanggal(Long idHewan, Long idTemplate, LocalDate tanggal);
}
