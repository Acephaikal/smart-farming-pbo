package id.ac.unsil.smartkebun.domain.jadwal;

import id.ac.unsil.smartkebun.domain.Bedeng;
import id.ac.unsil.smartkebun.domain.KondisiLingkungan;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.time.LocalDateTime;

/** Milik 117. */
@Entity
@DiscriminatorValue("PENYIRAMAN")
public class JadwalPenyiraman extends JadwalPerawatan {

    private Double volumeLiter;

    protected JadwalPenyiraman() {
    }

    public JadwalPenyiraman(Bedeng bedeng, LocalDateTime waktuRencana, double volumeLiter) {
        super(bedeng, waktuRencana);
        this.volumeLiter = volumeLiter;
    }

    /** BR-08/BR-09: tunda ke 16.30 bila 11.00-14.00 dan kondisi bukan KRITIS. */
    public LocalDateTime tentukanWaktuEksekusi(KondisiLingkungan kondisi) {
        throw new UnsupportedOperationException("Belum diimplementasikan");
    }

    @Override
    public void eksekusi(KondisiLingkungan kondisi, LocalDateTime sekarang) {
        throw new UnsupportedOperationException("Belum diimplementasikan");
    }

    @Override
    public boolean bolehDijalankan(KondisiLingkungan kondisi, LocalDateTime sekarang) {
        throw new UnsupportedOperationException("Belum diimplementasikan");
    }

    public Double getVolumeLiter() { return volumeLiter; }
}
