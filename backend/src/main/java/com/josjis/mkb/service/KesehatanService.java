package com.josjis.mkb.service;

import com.josjis.mkb.domain.DokterHewan;
import com.josjis.mkb.domain.Hewan;
import com.josjis.mkb.domain.ItemGudang;
import com.josjis.mkb.domain.JadwalPeriksa;
import com.josjis.mkb.domain.RekamMedis;
import com.josjis.mkb.domain.enums.JenisPemeriksaan;
import com.josjis.mkb.domain.enums.RoleStaff;
import com.josjis.mkb.domain.enums.StatusKesehatan;
import com.josjis.mkb.exception.ForbiddenException;
import com.josjis.mkb.exception.InvalidStateException;
import com.josjis.mkb.exception.ResourceNotFoundException;
import com.josjis.mkb.exception.ZooException;
import com.josjis.mkb.repository.ItemGudangRepository;
import com.josjis.mkb.repository.JadwalPeriksaRepository;
import com.josjis.mkb.repository.RekamMedisRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Jadwal pemeriksaan, rekam medis (validasi spesialisasi), pemakaian obat. */
@Service
@Transactional(rollbackFor = Exception.class)
public class KesehatanService {

    private final JadwalPeriksaRepository jadwalRepo;
    private final RekamMedisRepository rekamRepo;
    private final ItemGudangRepository itemRepo;
    private final HewanService hewanService;
    private final StaffService staffService;
    private final AuditService audit;

    public KesehatanService(JadwalPeriksaRepository jadwalRepo, RekamMedisRepository rekamRepo, ItemGudangRepository itemRepo,
            HewanService hewanService, StaffService staffService, AuditService audit) {
        this.jadwalRepo = jadwalRepo;
        this.rekamRepo = rekamRepo;
        this.itemRepo = itemRepo;
        this.hewanService = hewanService;
        this.staffService = staffService;
        this.audit = audit;
    }

    public JadwalPeriksa jadwalkan(Long idHewan, LocalDate tanggal, JenisPemeriksaan jenis, Long idDokter) throws ZooException {
        DokterHewan d = staffService.ambilSebagai(idDokter, DokterHewan.class);
        Hewan h = hewanService.ambil(idHewan);
        d.pastikanMenangani(h);
        JadwalPeriksa j = jadwalRepo.save(new JadwalPeriksa(h, d, tanggal, jenis));
        audit.catat(idDokter, "JADWALKAN_" + jenis + " " + h.getNamaHewan() + " " + tanggal, "JadwalPeriksa", j.getId());
        return j;
    }

    @Transactional(readOnly = true)
    public List<JadwalPeriksa> daftarJadwal(Long idStaff) {
        return staffService.ambil(idStaff).getRole() == RoleStaff.DOKTER_HEWAN
                ? jadwalRepo.findByDokterIdOrderByTanggalAsc(idStaff) : jadwalRepo.findAllByOrderByTanggalAsc();
    }

    public JadwalPeriksa batalkan(Long idJadwal, Long idDokter) throws ZooException {
        JadwalPeriksa j = jadwalRepo.findById(idJadwal).orElseThrow(() -> new ResourceNotFoundException("Jadwal periksa " + idJadwal + " tidak ditemukan"));
        if (!j.getDokter().getId().equals(idDokter)) {
            throw new ForbiddenException("Hanya dokter pemilik jadwal yang boleh membatalkan");
        }
        j.batalkan();
        audit.catat(idDokter, "BATAL_JADWAL_PERIKSA", "JadwalPeriksa", idJadwal);
        return j;
    }

    public record PemakaianReq(Long idItem, String dosis, BigDecimal jumlah) {
    }

    public record HasilRekam(RekamMedis rekam, boolean sarankanKarantina) {
    }

    /** Periksa/vaksin hewan: dokter harus berspesialisasi pada spesies hewan; status kesehatan diperbarui; obat dicatat. */
    public HasilRekam catatRekam(Long idHewan, Long idJadwal, JenisPemeriksaan jenis, String diagnosis, String tindakan,
            String namaVaksin, StatusKesehatan statusBaru, List<PemakaianReq> obat, Long idDokter) throws ZooException {
        DokterHewan d = staffService.ambilSebagai(idDokter, DokterHewan.class);
        Hewan h = hewanService.ambil(idHewan);
        JadwalPeriksa jadwal = null;
        if (idJadwal != null) {
            jadwal = jadwalRepo.findById(idJadwal).orElseThrow(() -> new ResourceNotFoundException("Jadwal periksa " + idJadwal + " tidak ditemukan"));
            if (!jadwal.getDokter().getId().equals(idDokter) || !jadwal.getHewan().getId().equals(idHewan)) {
                throw new InvalidStateException("Jadwal periksa bukan milik dokter/hewan ini");
            }
            jadwal.selesai();
        }
        RekamMedis r = jenis == JenisPemeriksaan.VAKSIN
                ? d.vaksin(h, namaVaksin, diagnosis, tindakan, jadwal)
                : d.periksa(h, diagnosis, tindakan, jadwal);
        if (obat != null) {
            for (PemakaianReq o : obat) {
                ItemGudang item = itemRepo.findById(o.idItem()).orElseThrow(() -> new ResourceNotFoundException("Item gudang " + o.idItem() + " tidak ditemukan"));
                r.catatObat(item, o.dosis(), o.jumlah());
            }
        }
        if (statusBaru != null) {
            h.updateStatus(statusBaru);
        }
        r = rekamRepo.save(r);
        audit.catat(idDokter, "REKAM_MEDIS_" + jenis + " " + h.getNamaHewan(), "RekamMedis", r.getId());
        return new HasilRekam(r, h.perluIsolasi());
    }

    @Transactional(readOnly = true)
    public List<RekamMedis> riwayat(Long idHewan) {
        return idHewan == null ? rekamRepo.findAllByOrderByIdDesc() : rekamRepo.findByHewanIdOrderByIdDesc(idHewan);
    }
}
