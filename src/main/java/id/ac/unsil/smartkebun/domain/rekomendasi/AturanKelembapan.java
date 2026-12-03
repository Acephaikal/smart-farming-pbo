package id.ac.unsil.smartkebun.domain.rekomendasi;

import id.ac.unsil.smartkebun.domain.Bedeng;
import id.ac.unsil.smartkebun.domain.KondisiLingkungan;
import id.ac.unsil.smartkebun.domain.enums.JenisTindakan;
import id.ac.unsil.smartkebun.domain.enums.Prioritas;
import id.ac.unsil.smartkebun.domain.enums.StatusKondisi;
import id.ac.unsil.smartkebun.domain.kontrak.AturanRekomendasi;
import id.ac.unsil.smartkebun.domain.tanaman.Tanaman;
import id.ac.unsil.smartkebun.domain.tanaman.TanamanUmbi;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** BR-03 (siram + volume), BR-05 (status KRITIS), BR-15 (umbi menjelang panen tidak disiram). */
@Component
public class AturanKelembapan implements AturanRekomendasi {

    /** Kedalaman akar efektif (m) pada rumus BR-03; sesuaikan bila KICKOFF menetapkan nilai lain. */
    static final double KEDALAMAN_AKAR_EFEKTIF_M = 0.2;
    private static final double FAKTOR_KONVERSI = 10.0;

    @Override
    public String kode() {
        return "BR-03";
    }

    @Override
    public List<Rekomendasi> evaluasi(Bedeng bedeng, KondisiLingkungan kondisi) {
        Optional<Tanaman> aktif = bedeng.getTanamanAktif();
        if (aktif.isEmpty()) {
            return List.of();
        }
        Tanaman tanaman = aktif.get();
        double kelembapan = kondisi.getKelembapanTanah();
        double min = tanaman.getAmbangKelembapanMin();
        double target = tanaman.getAmbangKelembapanMaks();

        if (kelembapan < min) {
            StatusKondisi status = tanaman.evaluasiKondisi(kondisi);
            if (tanaman instanceof TanamanUmbi umbi && !umbi.bolehDisiram(status)) {
                return List.of(); // BR-15: umbi menjelang panen, siram dihentikan kecuali KRITIS
            }
            double volume = hitungVolume(target, kelembapan, bedeng.getLuasM2());
            Prioritas prioritas = status == StatusKondisi.KRITIS ? Prioritas.KRITIS : Prioritas.TINGGI;
            return List.of(new Rekomendasi(bedeng, JenisTindakan.SIRAM, prioritas,
                    String.format("Kelembapan tanah %.0f%% di bawah batas minimum %.0f%%. Siram sekitar %.1f liter.",
                            kelembapan, min, volume),
                    kondisi.getWaktu(), volume));
        }
        if (kelembapan > target) {
            return List.of(new Rekomendasi(bedeng, JenisTindakan.TUNDA_SIRAM, Prioritas.SEDANG,
                    String.format("Tanah terlalu basah (%.0f%%, batas atas %.0f%%). Tunda penyiraman.",
                            kelembapan, target),
                    kondisi.getWaktu()));
        }
        return List.of();
    }

    /** BR-03: V (L) = (target - aktual) / 100 x luas (m2) x kedalaman akar efektif (m) x 10. */
    static double hitungVolume(double target, double aktual, double luasM2) {
        double mentah = (target - aktual) / 100.0 * luasM2 * KEDALAMAN_AKAR_EFEKTIF_M * FAKTOR_KONVERSI;
        return Math.round(mentah * 10.0) / 10.0;
    }
}
