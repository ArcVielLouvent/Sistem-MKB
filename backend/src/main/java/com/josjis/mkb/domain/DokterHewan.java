package com.josjis.mkb.domain;

import com.josjis.mkb.domain.enums.RoleStaff;
import com.josjis.mkb.exception.OutsideSpecializationException;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import java.util.HashSet;
import java.util.Set;

/** Memeriksa, memvaksin, mencatat rekam medis; hanya untuk spesies dalam spesialisasinya. */
@Entity
@DiscriminatorValue("DOKTER_HEWAN")
public class DokterHewan extends Staff {

    @ManyToMany
    @JoinTable(name = "dokter_spesies", joinColumns = @JoinColumn(name = "id_staff"),
            inverseJoinColumns = @JoinColumn(name = "id_spesies"))
    private Set<Spesies> spesialisasi = new HashSet<>();

    protected DokterHewan() {
    }

    DokterHewan(String nama, String username, String passwordHash) {
        super(nama, username, passwordHash);
    }

    @Override
    public RoleStaff getRole() {
        return RoleStaff.DOKTER_HEWAN;
    }

    @Override
    public Set<String> getHakAkses() {
        return Set.of("jadwalkanPemeriksaan", "periksaHewan", "catatVaksinasi", "catatPemakaianObat",
                "perbaruiStatusKesehatan", "pindahKarantina", "ajukanPermintaanObat", "lihatJadwalSaya", "lihatStok");
    }

    public boolean menanganiSpesies(Spesies spesies) {
        return spesialisasi.stream().anyMatch(s -> s.getId().equals(spesies.getId()));
    }

    public void pastikanMenangani(Hewan hewan) throws OutsideSpecializationException {
        if (!menanganiSpesies(hewan.getSpesies())) {
            throw new OutsideSpecializationException("Hewan " + hewan.getNamaHewan() + " (" + hewan.getSpesies().getNamaSpesies()
                    + ") di luar spesialisasi dokter " + getNama());
        }
    }

    /** Memeriksa hewan -> Pemeriksaan (subclass RekamMedis). */
    public Pemeriksaan periksa(Hewan hewan, String diagnosis, String tindakan, JadwalPeriksa jadwal)
            throws OutsideSpecializationException {
        pastikanMenangani(hewan);
        return new Pemeriksaan(hewan, this, jadwal, diagnosis, tindakan);
    }

    /** Memvaksin hewan -> Vaksinasi (subclass RekamMedis). */
    public Vaksinasi vaksin(Hewan hewan, String namaVaksin, String diagnosis, String tindakan, JadwalPeriksa jadwal)
            throws OutsideSpecializationException {
        pastikanMenangani(hewan);
        return new Vaksinasi(hewan, this, jadwal, diagnosis, tindakan, namaVaksin);
    }

    public void setSpesialisasi(Set<Spesies> baru) {
        spesialisasi.clear();
        spesialisasi.addAll(baru);
    }

    public Set<Spesies> getSpesialisasi() { return spesialisasi; }
}
