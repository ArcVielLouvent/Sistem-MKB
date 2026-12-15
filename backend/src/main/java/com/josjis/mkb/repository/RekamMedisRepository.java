package com.josjis.mkb.repository;

import com.josjis.mkb.domain.RekamMedis;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RekamMedisRepository extends JpaRepository<RekamMedis, Long> {

    List<RekamMedis> findAllByOrderByIdDesc();

    List<RekamMedis> findByHewanIdOrderByIdDesc(Long idHewan);
}
