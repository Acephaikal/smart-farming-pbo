package id.ac.unsil.smartkebun.domain;

import java.time.LocalDateTime;

public class KondisiLingkungan {

    private static final double BATAS_SUHU_EKSTREM = 35.0;
    private static final double ET0_MINIMUM = 2.0;
    private static final double ET0_KOEFISIEN_SUHU = 0.25;
    private static final double ET0_KONSTANTA = 3.0;

    private final double kelembapanTanah;
    private final double suhuUdara;
    private final boolean hujan;
    private final LocalDateTime waktu;

    public KondisiLingkungan(double kelembapanTanah, double suhuUdara, boolean hujan, LocalDateTime waktu) {
        this.kelembapanTanah = kelembapanTanah;
        this.suhuUdara = suhuUdara;
        this.hujan = hujan;
        this.waktu = waktu;
    }

    public boolean isSuhuEkstrem() {
        return suhuUdara > BATAS_SUHU_EKSTREM;
    }

    public double getEt0() {
        return Math.max(ET0_MINIMUM, ET0_KOEFISIEN_SUHU * suhuUdara - ET0_KONSTANTA);
    }

    public double getKelembapanTanah() {
        return kelembapanTanah;
    }

    public double getSuhuUdara() {
        return suhuUdara;
    }

    public boolean isHujan() {
        return hujan;
    }

    public LocalDateTime getWaktu() {
        return waktu;
    }

    @Override
    public String toString() {
        return "KondisiLingkungan{kelembapanTanah=" + kelembapanTanah
                + ", suhuUdara=" + suhuUdara
                + ", hujan=" + hujan
                + ", waktu=" + waktu + '}';
    }
}