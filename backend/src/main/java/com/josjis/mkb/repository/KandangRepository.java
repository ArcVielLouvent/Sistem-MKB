package com.josjis.mkb.repository;

import com.josjis.mkb.domain.Kandang;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KandangRepository extends JpaRepository<Kandang, Long> {

    boolean existsByKode(String kode);

    List<Kandang> findAllByOrderByKodeAsc();

    List<Kandang> findBySpesiesId(Long idSpesies);
}
