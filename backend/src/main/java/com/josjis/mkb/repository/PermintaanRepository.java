package com.josjis.mkb.repository;

import com.josjis.mkb.domain.Permintaan;
import com.josjis.mkb.domain.enums.StatusPermintaan;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PermintaanRepository extends JpaRepository<Permintaan, Long> {

    List<Permintaan> findAllByOrderByIdDesc();

    List<Permintaan> findByStatusOrderByIdDesc(StatusPermintaan status);

    List<Permintaan> findByPemohonIdOrderByIdDesc(Long idPemohon);
}
