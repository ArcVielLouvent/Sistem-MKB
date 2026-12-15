package com.josjis.mkb.repository;

import com.josjis.mkb.domain.TukarShift;
import com.josjis.mkb.domain.enums.StatusTukarShift;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TukarShiftRepository extends JpaRepository<TukarShift, Long> {

    List<TukarShift> findByStatusOrderByIdAsc(StatusTukarShift status);

    List<TukarShift> findByPengajuIdOrderByIdDesc(Long idPengaju);

    boolean existsByJadwalIdAndStatus(Long idJadwal, StatusTukarShift status);
}
