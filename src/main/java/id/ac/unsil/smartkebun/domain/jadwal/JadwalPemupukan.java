package id.ac.unsil.smartkebun.domain.jadwal;

import id.ac.unsil.smartkebun.domain.Bedeng;
import id.ac.unsil.smartkebun.domain.KondisiLingkungan;
import id.ac.unsil.smartkebun.domain.enums.StatusJadwal;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.time.LocalDateTime;

/** Milik 120. Implementasi polimorfik dari JadwalPerawatan (pasangan JadwalPenyiraman milik 117). */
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

    /**
     * BR-12: tanah kering -> jadwal DILEWATI (AturanPemupukan menghasilkan TUNDA_PUPUK dan
     * anjuran siram dahulu). Selain itu pemupukan dianggap dilaksanakan: status SELESAI.
     */
    @Override
    public void eksekusi(KondisiLingkungan kondisi, LocalDateTime sekarang) {
        if (sekarang.isBefore(getWaktuRencana())) {
            return; // belum waktunya
        }
        if (tanahKering(kondisi)) {
            setStatus(StatusJadwal.DILEWATI);
            return;
        }
        setStatus(StatusJadwal.SELESAI);
    }

    @Override
    public boolean bolehDijalankan(KondisiLingkungan kondisi, LocalDateTime sekarang) {
        return !sekarang.isBefore(getWaktuRencana())
                && getBedeng().getTanamanAktif().isPresent()
                && !tanahKering(kondisi);
    }

    private boolean tanahKering(KondisiLingkungan kondisi) {
        return getBedeng().getTanamanAktif()
                .map(t -> kondisi.getKelembapanTanah() < t.getAmbangKelembapanMin())
                .orElse(false);
    }

    public String getJenisPupuk() { return jenisPupuk; }
    public Double getDosisGramPerM2() { return dosisGramPerM2; }
}
