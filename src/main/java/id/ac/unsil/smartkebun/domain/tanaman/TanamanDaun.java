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
@DiscriminatorValue("DAUN")
public class TanamanDaun extends Tanaman {

    private static final double TANPA_FAKTOR_KOREKSI = 1.0;

    private static final String PESAN_GENANGAN =
            "Tanah terlalu basah dan menggenang. "
                    + "Kurangi penyiraman agar akar tidak membusuk.";

    protected TanamanDaun() {
    }

    public TanamanDaun(Komoditas komoditas, LocalDate tanggalTanam, boolean bermulsa) {
        super(komoditas, tanggalTanam, bermulsa);
    }

    public boolean perluPanenBertahap(LocalDate hariIni) {
        return hitungHst(hariIni) > getKomoditas().getHstPanen();
    }

    @Override
    public double hitungKebutuhanAir(KondisiLingkungan kondisi, double luasM2) {
        return hitungKebutuhanAirDasar(kondisi, luasM2, TANPA_FAKTOR_KOREKSI);
    }

    @Override
    public List<Rekomendasi> rekomendasiTindakan(KondisiLingkungan kondisi, Bedeng bedeng) {
        List<Rekomendasi> hasil = new ArrayList<>();
        if (kondisi.getKelembapanTanah() > getAmbangKelembapanMaks()) {
            Prioritas prioritas = evaluasiKondisi(kondisi) == StatusKondisi.KRITIS
                    ? Prioritas.TINGGI
                    : Prioritas.SEDANG;
            hasil.add(new Rekomendasi(bedeng, JenisTindakan.TUNDA_SIRAM, prioritas,
                    PESAN_GENANGAN, kondisi.getWaktu()));
        }
        return hasil;
    }
}