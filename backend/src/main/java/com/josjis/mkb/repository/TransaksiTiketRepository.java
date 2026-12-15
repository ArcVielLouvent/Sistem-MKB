package com.josjis.mkb.repository;

import com.josjis.mkb.domain.TransaksiTiket;
import com.josjis.mkb.domain.enums.StatusTiket;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TransaksiTiketRepository extends JpaRepository<TransaksiTiket, Long> {

    boolean existsByKodeQr(String kodeQr);

    List<TransaksiTiket> findAllByOrderByIdDesc();

    @Query("select t.jenisTiket.namaKategori, count(t), coalesce(sum(t.hargaSatuan), 0) from TransaksiTiket t "
            + "where t.statusTiket = :status and t.waktuScan >= :dari and t.waktuScan < :sampai "
            + "group by t.jenisTiket.namaKategori order by t.jenisTiket.namaKategori")
    List<Object[]> rekap(@Param("status") StatusTiket status, @Param("dari") Instant dari, @Param("sampai") Instant sampai);
}
