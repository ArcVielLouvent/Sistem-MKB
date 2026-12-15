package com.josjis.mkb.repository;

import com.josjis.mkb.domain.PenugasanArea;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PenugasanAreaRepository extends JpaRepository<PenugasanArea, Long> {

    List<PenugasanArea> findByStaffId(Long idStaff);

    List<PenugasanArea> findAllByOrderByIdAsc();
}
