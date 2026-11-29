package id.ac.unsil.smartkebun.domain.tanaman;

import id.ac.unsil.smartkebun.domain.Bedeng;
import id.ac.unsil.smartkebun.domain.KondisiLingkungan;
import id.ac.unsil.smartkebun.domain.enums.FaseTumbuh;
import id.ac.unsil.smartkebun.domain.enums.Komoditas;
import id.ac.unsil.smartkebun.domain.kontrak.DapatDievaluasi;
import id.ac.unsil.smartkebun.domain.rekomendasi.Rekomendasi;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/** Abstraksi tanaman; perilaku khusus ditentukan subclass (polimorfisme). */
@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipe_tanaman")
public abstract class Tanaman implements DapatDievaluasi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private Komoditas komoditas;

    @Enumerated(EnumType.STRING)
    private FaseTumbuh fase = FaseTumbuh.SEMAI;

    private LocalDate tanggalTanam;
    private boolean bermulsa;
    private boolean aktif = true;
    private double ambangKelembapanMin;
    private double ambangKelembapanMaks;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bedeng_id")
    private Bedeng bedeng;

    protected Tanaman() {
    }

    protected Tanaman(Komoditas komoditas, LocalDate tanggalTanam, boolean bermulsa) {
        this.komoditas = komoditas;
        this.tanggalTanam = tanggalTanam;
        this.bermulsa = bermulsa;
    }

    /** Hari Setelah Tanam. */
    public int hitungHst(LocalDate hariIni) {
        return (int) ChronoUnit.DAYS.between(tanggalTanam, hariIni);
    }

    // ---- kontrak antar-modul (102 -> 117, 120) ----

    /** Liter per hari: V = Kc(fase) * ET0 * luas * f (Lampiran A). */
    public abstract double hitungKebutuhanAir(KondisiLingkungan kondisi, double luasM2);

    /** Aturan khusus kelompok tanaman (jamur, busuk umbi, panen bertahap, dst). */
    public abstract List<Rekomendasi> rekomendasiTindakan(KondisiLingkungan kondisi, Bedeng bedeng);

    /** HST jadwal pemupukan, mis. {10, 24, 38, 52}. */
    public abstract int[] getJadwalPemupukanHst();

    /** BR-05: lempar AmbangTidakValidException bila min >= maks. */
    public void setAmbangKelembapan(double min, double maks) {
        throw new UnsupportedOperationException("Belum diimplementasikan");
    }

    public Long getId() { return id; }
    public Komoditas getKomoditas() { return komoditas; }
    public FaseTumbuh getFase() { return fase; }
    public void setFase(FaseTumbuh fase) { this.fase = fase; }
    public LocalDate getTanggalTanam() { return tanggalTanam; }
    public boolean isBermulsa() { return bermulsa; }
    public boolean isAktif() { return aktif; }
    public void setAktif(boolean aktif) { this.aktif = aktif; }
    public double getAmbangKelembapanMin() { return ambangKelembapanMin; }
    public double getAmbangKelembapanMaks() { return ambangKelembapanMaks; }
    public Bedeng getBedeng() { return bedeng; }
    public void setBedeng(Bedeng bedeng) { this.bedeng = bedeng; }
}
