package com.josjis.mkb.repository;

import com.josjis.mkb.domain.LogStok;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LogStokRepository extends JpaRepository<LogStok, Long> {

    List<LogStok> findAllByOrderByIdDesc();

    List<LogStok> findByItemIdOrderByIdDesc(Long idItem);
}
