package com.josjis.mkb.repository;

import com.josjis.mkb.domain.JenisTiket;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JenisTiketRepository extends JpaRepository<JenisTiket, Long> {

    List<JenisTiket> findAllByOrderByNamaKategoriAsc();
}
