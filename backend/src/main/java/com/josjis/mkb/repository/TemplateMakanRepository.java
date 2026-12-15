package com.josjis.mkb.repository;

import com.josjis.mkb.domain.TemplateMakan;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TemplateMakanRepository extends JpaRepository<TemplateMakan, Long> {

    List<TemplateMakan> findAllByOrderByIdAsc();

    List<TemplateMakan> findBySpesiesId(Long idSpesies);
}
