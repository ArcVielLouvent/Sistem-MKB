package com.josjis.mkb.repository;

import com.josjis.mkb.domain.JadwalJaga;
import com.josjis.mkb.domain.enums.Shift;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JadwalJagaRepository extends JpaRepository<JadwalJaga, Long> {

    boolean existsByStaffIdAndTanggalAndShift(Long idStaff, LocalDate tanggal, Shift shift);

    List<JadwalJaga> findByStaffIdOrderByTanggalAscShiftAsc(Long idStaff);

    List<JadwalJaga> findByTanggalBetweenOrderByTanggalAscShiftAsc(LocalDate dari, LocalDate sampai);
}
