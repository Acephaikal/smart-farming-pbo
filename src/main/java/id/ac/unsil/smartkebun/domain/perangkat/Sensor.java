package id.ac.unsil.smartkebun.domain.perangkat;

import id.ac.unsil.smartkebun.domain.enums.JenisBesaran;
import id.ac.unsil.smartkebun.domain.exception.NilaiSensorTidakValidException;
import id.ac.unsil.smartkebun.domain.KondisiLingkungan;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * TINGKAT 2 hierarki perangkat. Kelas abstrak: menyimpan rentang valid dan menyediakan
 * TEMPLATE METHOD {@link #buatPembacaan}; subclass hanya menentukan besaran apa yang dibaca.
 * Mewarisi pemetaan SINGLE_TABLE dari {@link PerangkatIoT}.
 */
@Entity
public abstract class Sensor extends PerangkatIoT {

    @Column(name = "satuan", length = 10)
    private String satuan;

    @Column(name = "batas_min_valid")
    private double batasMinValid;

    @Column(name = "batas_max_valid")
    private double batasMaxValid;

    protected Sensor() { }

    protected Sensor(String kodePerangkat, String namaPerangkat, String satuan, double batasMinValid, double batasMaxValid) {
        super(kodePerangkat, namaPerangkat);
        if (batasMinValid >= batasMaxValid) {
            throw new IllegalArgumentException("Batas minimum valid harus lebih kecil dari batas maksimum valid.");
        }
        this.satuan = wajibIsi(satuan, "Satuan");
        this.batasMinValid = batasMinValid;
        this.batasMaxValid = batasMaxValid;
    }

    /** POLYMORPHISM: tiap sensor membaca besaran berbeda dari kondisi lingkungan. */
    public abstract double baca(KondisiLingkungan kondisi);

    public abstract JenisBesaran getJenisBesaran();

    /** BR-01: nilai valid bila berhingga dan berada di dalam [min, max]. */
    public boolean isNilaiValid(double nilai) {
        return !Double.isNaN(nilai) && !Double.isInfinite(nilai) && nilai >= batasMinValid && nilai <= batasMaxValid;
    }

    /**
     * Membaca kondisi lingkungan lalu membentuk {@link PembacaanSensor}.
     * <ul>
     *   <li>Nilai valid: sensor ditandai aktif (terakhirAktif diperbarui) dan pembacaan dikembalikan.</li>
     *   <li>Nilai tidak valid (BR-01): status sensor menjadi ERROR dan {@link NilaiSensorTidakValidException}
     *       dilempar; pembacaan anomali tersedia lewat {@code getPembacaanAnomali()} pada exception.</li>
     * </ul>
     * Catatan transaksi: exception unchecked memicu rollback; service pemanggil wajib memakai
     * {@code @Transactional(noRollbackFor = NilaiSensorTidakValidException.class)} agar status ERROR tersimpan.
     */
    public PembacaanSensor buatPembacaan(KondisiLingkungan kondisi) {
        Objects.requireNonNull(kondisi, "kondisi lingkungan tidak boleh null");
        double nilai = baca(kondisi);
        LocalDateTime waktu = kondisi.getWaktu() != null ? kondisi.getWaktu() : LocalDateTime.now();

        if (!isNilaiValid(nilai)) {
            tandaiError();
            PembacaanSensor anomali = new PembacaanSensor(this, nilai, satuan, waktu, true);
            throw new NilaiSensorTidakValidException(getKodePerangkat(), nilai, batasMinValid, batasMaxValid, satuan, anomali);
        }
        tandaiAktif(waktu);
        return new PembacaanSensor(this, nilai, satuan, waktu, false);
    }

    public String getSatuan() { return satuan; }
    public double getBatasMinValid() { return batasMinValid; }
    public double getBatasMaxValid() { return batasMaxValid; }
}
