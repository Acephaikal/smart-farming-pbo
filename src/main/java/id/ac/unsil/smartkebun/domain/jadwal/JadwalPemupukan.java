package id.ac.unsil.smartkebun.domain.jadwal;

import id.ac.unsil.smartkebun.domain.Bedeng;
import id.ac.unsil.smartkebun.domain.KondisiLingkungan;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.time.LocalDateTime;

/** Milik 120. */
@Entity
@DiscriminatorValue("PEMUPUKAN")
public class JadwalPemupukan extends JadwalPerawatan {

    private String jenisPupuk;
    private Double dosisGramPerM2;

    protected JadwalPemupukan() {
    }

    public JadwalPemupukan(Bedeng bedeng, LocalDateTime waktuRencana, String jenisPupuk, double dosisGramPerM2) {
        super(bedeng, waktuRencana);
        this.jenisPupuk = jenisPupuk;
        this.dosisGramPerM2 = dosisGramPerM2;
    }

    /** BR-12: tanah kering -> TUNDA_PUPUK, anjurkan siram dahulu. */
    @Override
    public void eksekusi(KondisiLingkungan kondisi, LocalDateTime sekarang) {
        throw new UnsupportedOperationException("Belum diimplementasikan");
    }

    @Override
    public boolean bolehDijalankan(KondisiLingkungan kondisi, LocalDateTime sekarang) {
        throw new UnsupportedOperationException("Belum diimplementasikan");
    }

    public String getJenisPupuk() { return jenisPupuk; }
    public Double getDosisGramPerM2() { return dosisGramPerM2; }
}
