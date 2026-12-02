package id.ac.unsil.smartkebun.domain.jadwal;

import id.ac.unsil.smartkebun.domain.Bedeng;
import id.ac.unsil.smartkebun.domain.KondisiLingkungan;
import id.ac.unsil.smartkebun.domain.enums.StatusJadwal;
import id.ac.unsil.smartkebun.domain.enums.StatusKondisi;
import id.ac.unsil.smartkebun.domain.perangkat.AktuatorPenyiram;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@DiscriminatorValue("PENYIRAMAN")
public class JadwalPenyiraman extends JadwalPerawatan {

    private double targetKelembapan;
    private int durasiMaksimalMenit;

    protected JadwalPenyiraman() {
    }

    public JadwalPenyiraman(Bedeng bedeng, LocalDateTime waktuRencana, double targetKelembapan, int durasiMaksimalMenit) {
        super(bedeng, waktuRencana);
        this.targetKelembapan = targetKelembapan;
        this.durasiMaksimalMenit = durasiMaksimalMenit;
    }

    @Override
    public boolean bolehDijalankan(KondisiLingkungan kondisi, LocalDateTime sekarang) {
        if (getStatus() != StatusJadwal.TERJADWAL) {
            return false;
        }
        if (sekarang.isBefore(getWaktuRencana())) {
            return false;
        }
        if (kondisi.isHujan() || kondisi.getKelembapanTanah() >= targetKelembapan) {
            return false;
        }
        LocalTime jam = sekarang.toLocalTime();
        boolean jamTerik = !jam.isBefore(LocalTime.of(11, 0)) && !jam.isAfter(LocalTime.of(14, 0));
        if (jamTerik) {
            boolean kritis = getBedeng().getTanamanAktif()
                    .map(t -> t.evaluasiKondisi(kondisi) == StatusKondisi.KRITIS)
                    .orElse(false);
            return kritis;
        }
        return true;
    }

    @Override
    public void eksekusi(KondisiLingkungan kondisi, LocalDateTime sekarang) {
        if (kondisi.isHujan()) {
            tandaiDilewati("Dilewati karena cuaca sedang hujan.");
            return;
        }
        if (kondisi.getKelembapanTanah() >= targetKelembapan) {
            tandaiDilewati("Kelembapan tanah sudah memenuhi target.");
            return;
        }

        LocalTime jam = sekarang.toLocalTime();
        boolean jamTerik = !jam.isBefore(LocalTime.of(11, 0)) && !jam.isAfter(LocalTime.of(14, 0));
        boolean kritis = getBedeng().getTanamanAktif()
                .map(t -> t.evaluasiKondisi(kondisi) == StatusKondisi.KRITIS)
                .orElse(false);

        if (jamTerik && !kritis) {
            setWaktuRencana(LocalDateTime.of(sekarang.toLocalDate(), LocalTime.of(16, 30)));
            setCatatan("Ditunda ke pukul 16.30 karena penyiraman siang hari (BR-09).");
            return;
        }

        AktuatorPenyiram aktuator = getBedeng().getAktuator()
                .orElseThrow(() -> new IllegalStateException("Aktuator tidak ditemukan pada " + getBedeng().getNama()));
        aktuator.nyalakan(durasiMaksimalMenit);
        setStatus(StatusJadwal.BERJALAN);
    }

    public double getTargetKelembapan() { return targetKelembapan; }
    public int getDurasiMaksimalMenit() { return durasiMaksimalMenit; }
}