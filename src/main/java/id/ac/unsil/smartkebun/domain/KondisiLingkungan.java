package id.ac.unsil.smartkebun.domain;

import java.time.LocalDateTime;

/** Value object (bukan entitas): potret kondisi lingkungan satu bedeng pada satu waktu. */
public class KondisiLingkungan {

    private final double kelembapanTanah; // persen
    private final double suhuUdara;       // derajat Celsius
    private final boolean hujan;
    private final LocalDateTime waktu;

    public KondisiLingkungan(double kelembapanTanah, double suhuUdara, boolean hujan, LocalDateTime waktu) {
        this.kelembapanTanah = kelembapanTanah;
        this.suhuUdara = suhuUdara;
        this.hujan = hujan;
        this.waktu = waktu;
    }

    /** BR-10: suhu ekstrem. */
    public boolean isSuhuEkstrem() {
        throw new UnsupportedOperationException("Belum diimplementasikan");
    }

    public double getKelembapanTanah() { return kelembapanTanah; }
    public double getSuhuUdara() { return suhuUdara; }
    public boolean isHujan() { return hujan; }
    public LocalDateTime getWaktu() { return waktu; }
}
