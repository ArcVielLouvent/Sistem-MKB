package com.josjis.mkb.repository;

import com.josjis.mkb.domain.*;
import com.josjis.mkb.domain.enums.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JadwalStaffRepository extends JpaRepository<JadwalStaff, Long> {
    List<JadwalStaff> findByTanggalOrderByShiftAscIdAsc(LocalDate tanggal);

    List<JadwalStaff> findByStaffIdOrderByTanggalDescIdDesc(Long staffId);

    boolean existsByStaffIdAndTanggalAndShift(Long staffId, LocalDate tanggal, Shift shift);
}
