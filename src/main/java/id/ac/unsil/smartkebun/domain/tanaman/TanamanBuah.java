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

/** Tomat, Cabai: faktor mulsa, peringatan jamur, saran naungan. */
@Entity
@DiscriminatorValue("BUAH")
public class TanamanBuah extends Tanaman {

    protected TanamanBuah() {
    }

    public TanamanBuah(Komoditas komoditas, LocalDate tanggalTanam, boolean bermulsa) {
        super(komoditas, tanggalTanam, bermulsa);
    }

    /** Peringatan jamur saat terlalu basah. */
    public String peringatanJamur(KondisiLingkungan kondisi) {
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
