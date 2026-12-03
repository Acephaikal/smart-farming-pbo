package id.ac.unsil.smartkebun.domain.tanaman;

import id.ac.unsil.smartkebun.domain.Bedeng;
import id.ac.unsil.smartkebun.domain.KondisiLingkungan;
import id.ac.unsil.smartkebun.domain.enums.FaseTumbuh;
import id.ac.unsil.smartkebun.domain.enums.Komoditas;
import id.ac.unsil.smartkebun.domain.enums.StatusKondisi;
import id.ac.unsil.smartkebun.domain.exception.AmbangTidakValidException;
import id.ac.unsil.smartkebun.domain.kontrak.DapatDievaluasi;
import id.ac.unsil.smartkebun.domain.rekomendasi.Rekomendasi;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;

@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipe_tanaman")
public abstract class Tanaman implements DapatDievaluasi {

    protected static final double SELISIH_KRITIS_KERING = 10.0;
    private static final double SELISIH_KRITIS_BASAH = 15.0;
    private static final double FAKTOR_MULSA = 0.75;
    private static final double KELEMBAPAN_MINIMUM_MUTLAK = 0.0;
    private static final double KELEMBAPAN_MAKSIMUM_MUTLAK = 100.0;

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
        this.komoditas = Objects.requireNonNull(komoditas, "komoditas");
        this.tanggalTanam = Objects.requireNonNull(tanggalTanam, "tanggalTanam");
        this.bermulsa = bermulsa;
        this.ambangKelembapanMin = komoditas.getKelembapanMin();
        this.ambangKelembapanMaks = komoditas.getKelembapanMaks();
    }

    public abstract double hitungKebutuhanAir(KondisiLingkungan kondisi, double luasM2);

    public abstract List<Rekomendasi> rekomendasiTindakan(KondisiLingkungan kondisi, Bedeng bedeng);

    public int hitungHst(LocalDate hariIni) {
        return (int) Math.max(0, ChronoUnit.DAYS.between(tanggalTanam, hariIni));
    }

    public FaseTumbuh perbaruiFase(LocalDate acuan) {
        fase = komoditas.faseUntuk(hitungHst(acuan));
        return fase;
    }

    @Override
    public StatusKondisi evaluasiKondisi(KondisiLingkungan kondisi) {
        perbaruiFase(kondisi.getWaktu().toLocalDate());
        double kelembapan = kondisi.getKelembapanTanah();

        if (kelembapan < ambangKelembapanMin - SELISIH_KRITIS_KERING
                || kelembapan > ambangKelembapanMaks + selisihKritisBasah()) {
            return StatusKondisi.KRITIS;
        }
        if (kelembapan < ambangKelembapanMin
                || kelembapan > ambangKelembapanMaks
                || suhuDiLuarRentang(kondisi.getSuhuUdara())) {
            return StatusKondisi.WASPADA;
        }
        return StatusKondisi.OPTIMAL;
    }

    public boolean bolehDisiram(StatusKondisi status) {
        return true;
    }

    public int[] getJadwalPemupukanHst() {
        return komoditas.getJadwalPupukHst();
    }

    public void setAmbangKelembapan(double min, double maks) {
        if (min < KELEMBAPAN_MINIMUM_MUTLAK || maks > KELEMBAPAN_MAKSIMUM_MUTLAK || min >= maks) {
            throw new AmbangTidakValidException(min, maks);
        }
        this.ambangKelembapanMin = min;
        this.ambangKelembapanMaks = maks;
    }

    protected double selisihKritisBasah() {
        return SELISIH_KRITIS_BASAH;
    }

    protected double faktorMulsa() {
        return bermulsa ? FAKTOR_MULSA : 1.0;
    }

    protected double hitungKebutuhanAirDasar(KondisiLingkungan kondisi, double luasM2, double faktorKoreksi) {
        if (luasM2 <= 0) {
            throw new IllegalArgumentException("Luas harus lebih besar dari 0: " + luasM2);
        }
        FaseTumbuh faseSaatIni = perbaruiFase(kondisi.getWaktu().toLocalDate());
        return komoditas.getKc(faseSaatIni) * kondisi.getEt0() * luasM2 * faktorKoreksi;
    }

    private boolean suhuDiLuarRentang(double suhu) {
        return suhu < komoditas.getSuhuMin() || suhu > komoditas.getSuhuMaks();
    }

    public Long getId() {
        return id;
    }

    public Komoditas getKomoditas() {
        return komoditas;
    }

    public FaseTumbuh getFase() {
        return fase;
    }

    public void setFase(FaseTumbuh fase) {
        this.fase = fase;
    }

    public LocalDate getTanggalTanam() {
        return tanggalTanam;
    }

    public boolean isBermulsa() {
        return bermulsa;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    public double getAmbangKelembapanMin() {
        return ambangKelembapanMin;
    }

    public double getAmbangKelembapanMaks() {
        return ambangKelembapanMaks;
    }

    public Bedeng getBedeng() {
        return bedeng;
    }

    public void setBedeng(Bedeng bedeng) {
        this.bedeng = bedeng;
    }
}