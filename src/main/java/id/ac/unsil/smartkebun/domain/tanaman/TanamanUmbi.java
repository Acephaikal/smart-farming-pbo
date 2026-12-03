package id.ac.unsil.smartkebun.domain.tanaman;

import id.ac.unsil.smartkebun.domain.Bedeng;
import id.ac.unsil.smartkebun.domain.KondisiLingkungan;
import id.ac.unsil.smartkebun.domain.enums.FaseTumbuh;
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
@DiscriminatorValue("UMBI")
public class TanamanUmbi extends Tanaman {

    private static final double SELISIH_KRITIS_BASAH_UMBI = 8.0;

    private static final String PESAN_BUSUK_UMBI =
            "Tanah terlalu basah dan berisiko membusukkan umbi. "
                    + "Hentikan penyiraman dan perbaiki drainase.";

    private static final String PESAN_PENGERINGAN =
            "Fase menjelang panen: penyiraman dihentikan agar umbi mengering.";

    protected TanamanUmbi() {
    }

    public TanamanUmbi(Komoditas komoditas, LocalDate tanggalTanam, boolean bermulsa) {
        super(komoditas, tanggalTanam, bermulsa);
    }

    @Override
    public boolean bolehDisiram(StatusKondisi status) {
        return !isFaseAkhir() || status == StatusKondisi.KRITIS;
    }

    @Override
    public double hitungKebutuhanAir(KondisiLingkungan kondisi, double luasM2) {
        return hitungKebutuhanAirDasar(kondisi, luasM2, faktorMulsa());
    }

    @Override
    public List<Rekomendasi> rekomendasiTindakan(KondisiLingkungan kondisi, Bedeng bedeng) {
        List<Rekomendasi> hasil = new ArrayList<>();
        StatusKondisi status = evaluasiKondisi(kondisi);

        if (kondisi.getKelembapanTanah() > getAmbangKelembapanMaks()) {
            Prioritas prioritas = status == StatusKondisi.KRITIS ? Prioritas.TINGGI : Prioritas.SEDANG;
            hasil.add(new Rekomendasi(bedeng, JenisTindakan.TUNDA_SIRAM, prioritas,
                    PESAN_BUSUK_UMBI, kondisi.getWaktu()));
        } else if (!bolehDisiram(status)) {
            hasil.add(new Rekomendasi(bedeng, JenisTindakan.TUNDA_SIRAM, Prioritas.RENDAH,
                    PESAN_PENGERINGAN, kondisi.getWaktu()));
        }
        return hasil;
    }

    @Override
    protected double selisihKritisBasah() {
        return SELISIH_KRITIS_BASAH_UMBI;
    }

    private boolean isFaseAkhir() {
        FaseTumbuh fase = getFase();
        return fase == FaseTumbuh.MENJELANG_PANEN || fase == FaseTumbuh.PANEN;
    }
}