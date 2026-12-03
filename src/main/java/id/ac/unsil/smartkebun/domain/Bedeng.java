package id.ac.unsil.smartkebun.domain;

import id.ac.unsil.smartkebun.domain.enums.JenisBesaran;
import id.ac.unsil.smartkebun.domain.exception.BedengSudahTerisiException;
import id.ac.unsil.smartkebun.domain.perangkat.AktuatorPenyiram;
import id.ac.unsil.smartkebun.domain.perangkat.PerangkatIoT;
import id.ac.unsil.smartkebun.domain.perangkat.Sensor;
import id.ac.unsil.smartkebun.domain.tanaman.Tanaman;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Bedeng tanam. Agregasi dengan PerangkatIoT (perangkat tetap ada bila bedeng dihapus). */
@Entity
public class Bedeng {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nama;
    private double luasM2;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "kebun_id")
    private KebunRumah kebun;

    @OneToMany(mappedBy = "bedeng")
    private List<PerangkatIoT> daftarPerangkat = new ArrayList<>();

    @OneToMany(mappedBy = "bedeng", cascade = CascadeType.ALL)
    private List<Tanaman> riwayatTanaman = new ArrayList<>();

    protected Bedeng() {
    }

    Bedeng(KebunRumah kebun, String nama, double luasM2) {
        this.kebun = kebun;
        this.nama = nama;
        this.luasM2 = luasM2;
    }

    /** BR-13: lempar BedengSudahTerisiException bila sudah ada tanaman aktif. */
    public void tanam(Tanaman tanaman) {
        Objects.requireNonNull(tanaman, "tanaman tidak boleh null");
        if (!bolehDitanami()) {
            throw new BedengSudahTerisiException(nama);
        }
        tanaman.setBedeng(this);
        riwayatTanaman.add(tanaman);
    }

    public boolean bolehDitanami() {
        return getTanamanAktif().isEmpty();
    }

    // ---- kontrak antar-modul (102 -> 117, 120) ----
    public Optional<Tanaman> getTanamanAktif() {
        return riwayatTanaman.stream().filter(Tanaman::isAktif).findFirst();
    }

    /** Sensor dikembalikan apa pun statusnya: AturanSensor (BR-14) perlu melihat sensor ERROR/OFFLINE. */
    public Optional<Sensor> getSensor(JenisBesaran jenis) {
        return daftarPerangkat.stream()
                .filter(Sensor.class::isInstance)
                .map(Sensor.class::cast)
                .filter(s -> s.getJenisBesaran() == jenis)
                .findFirst();
    }

    /** Aktuator dikembalikan apa pun statusnya; nyalakan() sendiri yang menolak bila tidak tersedia. */
    public Optional<AktuatorPenyiram> getAktuator() {
        return daftarPerangkat.stream()
                .filter(AktuatorPenyiram.class::isInstance)
                .map(AktuatorPenyiram.class::cast)
                .findFirst();
    }

    /** Agregasi (milik 117): perangkat tetap hidup bila bedeng dihapus. Idempotent. */
    public void pasangPerangkat(PerangkatIoT perangkat) {
        Objects.requireNonNull(perangkat, "perangkat tidak boleh null");
        if (!daftarPerangkat.contains(perangkat)) {
            daftarPerangkat.add(perangkat);
        }
        perangkat.pasangKe(this);
    }

    public Long getId() { return id; }
    public String getNama() { return nama; }
    public double getLuasM2() { return luasM2; }
    public KebunRumah getKebun() { return kebun; }
    public List<PerangkatIoT> getDaftarPerangkat() { return Collections.unmodifiableList(daftarPerangkat); }
    public List<Tanaman> getRiwayatTanaman() { return Collections.unmodifiableList(riwayatTanaman); }
}