package com.josjis.mkb.repository;

import com.josjis.mkb.domain.Staff;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StaffRepository extends JpaRepository<Staff, Long> {

    Optional<Staff> findByUsername(String username);

    boolean existsByUsername(String username);

    List<Staff> findAllByOrderByNamaAsc();

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = "update staff set role = :role, updated_at = now() where id_staff = :id", nativeQuery = true)
    int ubahRole(@Param("id") Long id, @Param("role") String role);

    @Query("select count(s) from Staff s where s.aktif = true")
    long jumlahAktif();
}
