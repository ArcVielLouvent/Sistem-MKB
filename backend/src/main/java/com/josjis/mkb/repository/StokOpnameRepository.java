package com.josjis.mkb.repository;

import com.josjis.mkb.domain.StokOpname;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StokOpnameRepository extends JpaRepository<StokOpname, Long> {

    List<StokOpname> findAllByOrderByIdDesc();
}
