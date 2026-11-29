package id.ac.unsil.smartkebun.domain.perangkat;

import id.ac.unsil.smartkebun.domain.KondisiLingkungan;
import id.ac.unsil.smartkebun.domain.enums.JenisBesaran;
import jakarta.persistence.Entity;
import java.time.LocalDateTime;

@Entity
public abstract class Sensor extends PerangkatIoT {

    private Double batasMin;
    private Double batasMax;

    protected Sensor() {
    }

    protected Sensor(String kode, double batasMin, double batasMax) {
        super(kode);
        this.batasMin = batasMin;
        this.batasMax = batasMax;
    }

    public abstract JenisBesaran getJenisBesaran();

    /** Ambil nilai besaran milik sensor ini dari kondisi lingkungan. */
    public abstract double baca(KondisiLingkungan kondisi);

    /** BR-01: false bila di luar rentang valid. */
    public boolean nilaiValid(double nilai) {
        throw new UnsupportedOperationException("Belum diimplementasikan");
    }

    /** Buat PembacaanSensor; nilai tidak valid -> anomali, status ERROR (BR-01). */
    public PembacaanSensor buatPembacaan(double nilai, LocalDateTime waktu) {
        throw new UnsupportedOperationException("Belum diimplementasikan");
    }

    public Double getBatasMin() { return batasMin; }
    public Double getBatasMax() { return batasMax; }
}
