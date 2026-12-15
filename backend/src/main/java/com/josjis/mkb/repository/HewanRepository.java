package com.josjis.mkb.repository;

import com.josjis.mkb.domain.Hewan;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HewanRepository extends JpaRepository<Hewan, Long> {

    List<Hewan> findAllByOrderByNamaHewanAsc();

    List<Hewan> findByAktifTrue();

    List<Hewan> findByKandangIdAndAktifTrue(Long idKandang);

    List<Hewan> findBySpesiesIdAndAktifTrue(Long idSpesies);
}
