package com.josjis.mkb.repository;

import com.josjis.mkb.domain.*;
import com.josjis.mkb.domain.enums.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TransaksiTiketRepository extends JpaRepository<TransaksiTiket, Long> {
    boolean existsByKodeQr(String kodeQr);

    @Query("select coalesce(sum(t.hargaSatuan), 0) from TransaksiTiket t "
            + "where t.statusTiket = :status and t.waktuScan >= :dari and t.waktuScan < :sampai")
    BigDecimal totalPendapatan(@Param("status") StatusTiket status, @Param("dari") LocalDateTime dari,
            @Param("sampai") LocalDateTime sampai);

    @Query("select count(t) from TransaksiTiket t "
            + "where t.statusTiket = :status and t.waktuScan >= :dari and t.waktuScan < :sampai")
    long jumlahPengunjung(@Param("status") StatusTiket status, @Param("dari") LocalDateTime dari,
            @Param("sampai") LocalDateTime sampai);

    @Query("select t.jenisTiket.namaKategori, count(t), sum(t.hargaSatuan) from TransaksiTiket t "
            + "where t.statusTiket = :status and t.waktuScan >= :dari and t.waktuScan < :sampai "
            + "group by t.jenisTiket.namaKategori order by t.jenisTiket.namaKategori")
    List<Object[]> rekapPerJenis(@Param("status") StatusTiket status, @Param("dari") LocalDateTime dari,
            @Param("sampai") LocalDateTime sampai);

    List<TransaksiTiket> findAllByOrderByIdDesc();
}
