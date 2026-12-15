package com.josjis.mkb.service;

import com.josjis.mkb.domain.Admin;
import com.josjis.mkb.domain.JenisTiket;
import com.josjis.mkb.domain.TransaksiTiket;
import com.josjis.mkb.domain.enums.StatusPermintaan;
import com.josjis.mkb.domain.enums.StatusTiket;
import com.josjis.mkb.exception.ResourceNotFoundException;
import com.josjis.mkb.exception.TicketAlreadyUsedException;
import com.josjis.mkb.exception.ZooException;
import com.josjis.mkb.repository.HewanRepository;
import com.josjis.mkb.repository.ItemGudangRepository;
import com.josjis.mkb.repository.JenisTiketRepository;
import com.josjis.mkb.repository.KandangRepository;
import com.josjis.mkb.repository.PermintaanRepository;
import com.josjis.mkb.repository.TransaksiTiketRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Tiket loket (scan QR unik), pembatalan, jenis tiket & tarif, dan laporan Admin. */
@Service
@Transactional(rollbackFor = Exception.class)
public class TiketService {

    public record BarisLaporan(String kategori, long jumlah, BigDecimal pendapatan) {
    }

    public record Laporan(LocalDate dari, LocalDate sampai, long totalPengunjung, BigDecimal totalPendapatan,
            List<BarisLaporan> perKategori, long hewanAktif, long jumlahKandang, long itemStokMenipis,
            long permintaanMenunggu) {
    }

    private static final ZoneId ZONA = ZoneId.of("Asia/Jakarta");

    private final JenisTiketRepository jenisRepo;
    private final TransaksiTiketRepository trxRepo;
    private final HewanRepository hewanRepo;
    private final KandangRepository kandangRepo;
    private final ItemGudangRepository itemRepo;
    private final PermintaanRepository permintaanRepo;
    private final StaffService staffService;
    private final AuditService audit;

    public TiketService(JenisTiketRepository jenisRepo, TransaksiTiketRepository trxRepo, HewanRepository hewanRepo,
            KandangRepository kandangRepo, ItemGudangRepository itemRepo, PermintaanRepository permintaanRepo,
            StaffService staffService, AuditService audit) {
        this.jenisRepo = jenisRepo;
        this.trxRepo = trxRepo;
        this.hewanRepo = hewanRepo;
        this.kandangRepo = kandangRepo;
        this.itemRepo = itemRepo;
        this.permintaanRepo = permintaanRepo;
        this.staffService = staffService;
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    public List<JenisTiket> daftarJenis() {
        return jenisRepo.findAllByOrderByNamaKategoriAsc();
    }

    @Transactional(readOnly = true)
    public JenisTiket ambilJenis(Long id) {
        return jenisRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Jenis tiket " + id + " tidak ditemukan"));
    }

    public JenisTiket buatJenis(String nama, BigDecimal harga, Long idAdmin) {
        JenisTiket j = jenisRepo.save(new JenisTiket(nama, harga));
        audit.catat(idAdmin, "BUAT_JENIS_TIKET " + nama, "JenisTiket", j.getId());
        return j;
    }

    public JenisTiket ubahJenis(Long id, String nama, BigDecimal harga, boolean aktif, Long idAdmin) {
        JenisTiket j = ambilJenis(id);
        j.ubah(nama, harga, aktif);
        audit.catat(idAdmin, "UBAH_JENIS_TIKET " + nama + " harga " + harga, "JenisTiket", id);
        return j;
    }

    /** Catat tiket loket: QR yang sudah pernah tercatat ditolak (409); tarif disalin ke transaksi. */
    public TransaksiTiket catat(Long idJenis, String kodeQr, Long idAdmin) throws ZooException {
        String kode = kodeQr == null ? "" : kodeQr.trim();
        if (trxRepo.existsByKodeQr(kode)) {
            throw new TicketAlreadyUsedException("Tiket dengan kode QR '" + kode + "' sudah dipakai");
        }
        Admin admin = staffService.ambilSebagai(idAdmin, Admin.class);
        TransaksiTiket t = trxRepo.save(admin.catatTiket(ambilJenis(idJenis), kode));
        audit.catat(t);
        return t;
    }

    public TransaksiTiket batalkan(Long id, Long idAdmin) throws ZooException {
        TransaksiTiket t = trxRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Transaksi tiket " + id + " tidak ditemukan"));
        t.batalkan();
        audit.catat(idAdmin, "BATALKAN_TIKET " + t.getKodeQr(), "TransaksiTiket", id);
        return t;
    }

    @Transactional(readOnly = true)
    public List<TransaksiTiket> daftar() {
        return trxRepo.findAllByOrderByIdDesc();
    }

    /** Laporan pengunjung, pendapatan (transaksi TERPAKAI, harga yang berlaku saat transaksi), dan ringkasan operasional. */
    @Transactional(readOnly = true)
    public Laporan laporan(LocalDate dari, LocalDate sampai) {
        LocalDate d = dari == null ? LocalDate.now(ZONA).minusDays(30) : dari;
        LocalDate s = sampai == null ? LocalDate.now(ZONA) : sampai;
        if (s.isBefore(d)) {
            throw new IllegalArgumentException("Tanggal sampai tidak boleh sebelum tanggal dari");
        }
        Instant awal = d.atStartOfDay(ZONA).toInstant();
        Instant akhir = s.plusDays(1).atStartOfDay(ZONA).toInstant();
        List<BarisLaporan> baris = new ArrayList<>();
        long total = 0;
        BigDecimal pendapatan = BigDecimal.ZERO;
        for (Object[] r : trxRepo.rekap(StatusTiket.TERPAKAI, awal, akhir)) {
            long jml = ((Number) r[1]).longValue();
            BigDecimal uang = new BigDecimal(r[2].toString());
            baris.add(new BarisLaporan((String) r[0], jml, uang));
            total += jml;
            pendapatan = pendapatan.add(uang);
        }
        return new Laporan(d, s, total, pendapatan, baris, hewanRepo.findByAktifTrue().size(), kandangRepo.count(),
                itemRepo.findMenipis().size(), permintaanRepo.findByStatusOrderByIdDesc(StatusPermintaan.DIAJUKAN).size());
    }
}
