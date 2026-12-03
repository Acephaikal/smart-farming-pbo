package id.ac.unsil.smartkebun.domain.tanaman;

import id.ac.unsil.smartkebun.domain.Bedeng;
import id.ac.unsil.smartkebun.domain.KondisiLingkungan;
import id.ac.unsil.smartkebun.domain.enums.JenisTindakan;
import id.ac.unsil.smartkebun.domain.enums.Komoditas;
import id.ac.unsil.smartkebun.domain.enums.Prioritas;
import id.ac.unsil.smartkebun.domain.enums.StatusKondisi;
import id.ac.unsil.smartkebun.domain.rekomendasi.Rekomendasi;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@DiscriminatorValue("BUAH")
public class TanamanBuah extends Tanaman {

    private static final String PERINGATAN_JAMUR =
            "Tanah terlalu basah dan berisiko memicu jamur pada tanaman buah. "
                    + "Tunda penyiraman dan periksa drainase.";

    protected TanamanBuah() {
    }

    public TanamanBuah(Komoditas komoditas, LocalDate tanggalTanam, boolean bermulsa) {
        super(komoditas, tanggalTanam, bermulsa);
    }

    public String peringatanJamur(KondisiLingkungan kondisi) {
        return terlaluBasah(kondisi) ? PERINGATAN_JAMUR : "";
    }

    @Override
    public double hitungKebutuhanAir(KondisiLingkungan kondisi, double luasM2) {
        return hitungKebutuhanAirDasar(kondisi, luasM2, faktorMulsa());
    }

    @Override
    public List<Rekomendasi> rekomendasiTindakan(KondisiLingkungan kondisi, Bedeng bedeng) {
        List<Rekomendasi> hasil = new ArrayList<>();
        if (terlaluBasah(kondisi)) {
            Prioritas prioritas = evaluasiKondisi(kondisi) == StatusKondisi.KRITIS
                    ? Prioritas.TINGGI
                    : Prioritas.SEDANG;
            hasil.add(new Rekomendasi(bedeng, JenisTindakan.TUNDA_SIRAM, prioritas,
                    PERINGATAN_JAMUR, kondisi.getWaktu()));
        }
        return hasil;
    }

    private boolean terlaluBasah(KondisiLingkungan kondisi) {
        return kondisi.getKelembapanTanah() > getAmbangKelembapanMaks();
    }
}