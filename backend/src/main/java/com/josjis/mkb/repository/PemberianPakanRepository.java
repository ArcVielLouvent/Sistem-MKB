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

public interface PemberianPakanRepository extends JpaRepository<PemberianPakan, Long> {
    List<PemberianPakan> findByStatusOrderByWaktuPakanAsc(StatusPakan status);

    List<PemberianPakan> findByHewanIdOrderByWaktuPakanDesc(Long hewanId);
}
