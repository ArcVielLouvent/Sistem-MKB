package com.josjis.mkb.repository;

import com.josjis.mkb.domain.ItemGudang;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ItemGudangRepository extends JpaRepository<ItemGudang, Long> {

    List<ItemGudang> findAllByOrderByNamaItemAsc();

    @Query("select i from ItemGudang i where i.jumlahStok <= i.ambangMinimum order by i.namaItem")
    List<ItemGudang> findMenipis();
}
