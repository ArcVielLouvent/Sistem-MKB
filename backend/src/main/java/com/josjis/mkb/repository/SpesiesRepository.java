package com.josjis.mkb.repository;

import com.josjis.mkb.domain.Spesies;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpesiesRepository extends JpaRepository<Spesies, Long> {

    boolean existsByNamaSpesies(String namaSpesies);

    List<Spesies> findAllByOrderByNamaSpesiesAsc();
}
