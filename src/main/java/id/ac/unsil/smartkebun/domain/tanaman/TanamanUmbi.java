package id.ac.unsil.smartkebun.domain.tanaman;

import id.ac.unsil.smartkebun.domain.Bedeng;
import id.ac.unsil.smartkebun.domain.KondisiLingkungan;
import id.ac.unsil.smartkebun.domain.enums.Komoditas;
import id.ac.unsil.smartkebun.domain.enums.StatusKondisi;
import id.ac.unsil.smartkebun.domain.rekomendasi.Rekomendasi;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.time.LocalDate;
import java.util.List;

/** Bawang merah: peringatan busuk umbi; BR-15 stop siram saat MENJELANG_PANEN. */
@Entity
@DiscriminatorValue("UMBI")
public class TanamanUmbi extends Tanaman {

    protected TanamanUmbi() {
    }

    public TanamanUmbi(Komoditas komoditas, LocalDate tanggalTanam, boolean bermulsa) {
        super(komoditas, tanggalTanam, bermulsa);
    }

    /** BR-15: false bila fase MENJELANG_PANEN dan status bukan KRITIS. */
    public boolean bolehDisiram(StatusKondisi status) {
        throw new UnsupportedOperationException("Belum diimplementasikan");
    }

    @Override
    public StatusKondisi evaluasiKondisi(KondisiLingkungan kondisi) {
        throw new UnsupportedOperationException("Belum diimplementasikan");
    }

    @Override
    public double hitungKebutuhanAir(KondisiLingkungan kondisi, double luasM2) {
        throw new UnsupportedOperationException("Belum diimplementasikan");
    }

    @Override
    public List<Rekomendasi> rekomendasiTindakan(KondisiLingkungan kondisi, Bedeng bedeng) {
        throw new UnsupportedOperationException("Belum diimplementasikan");
    }

    @Override
    public int[] getJadwalPemupukanHst() {
        throw new UnsupportedOperationException("Belum diimplementasikan");
    }
}
