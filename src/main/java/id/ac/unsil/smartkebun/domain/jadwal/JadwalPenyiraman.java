package id.ac.unsil.smartkebun.domain.jadwal;

import id.ac.unsil.smartkebun.domain.Bedeng;
import id.ac.unsil.smartkebun.domain.KondisiLingkungan;
import id.ac.unsil.smartkebun.domain.enums.StatusJadwal;
import id.ac.unsil.smartkebun.domain.enums.StatusKondisi;
import id.ac.unsil.smartkebun.domain.enums.SumberPemicu;
import id.ac.unsil.smartkebun.domain.perangkat.AktuatorPenyiram;
import id.ac.unsil.smartkebun.domain.perangkat.LogAktuator;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Transient;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Optional;

@Entity
@DiscriminatorValue("PENYIRAMAN")
public class JadwalPenyiraman extends JadwalPerawatan {

    private double targetKelembapan;
    private int durasiMaksimalMenit;

    /** Log penyalaan terakhir hasil eksekusi(); tidak disimpan di tabel, diambil service untuk dipersist. */
    @Transient
    private LogAktuator logPenyalaan;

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
        boolean jamTerik = !jam.isBefore(LocalTime.of(11, 0)) && jam.isBefore(LocalTime.of(14, 0));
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
        boolean jamTerik = !jam.isBefore(LocalTime.of(11, 0)) && jam.isBefore(LocalTime.of(14, 0));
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
        this.logPenyalaan = aktuator.nyalakan(durasiMaksimalMenit, SumberPemicu.OTOMATIS, sekarang);
        setStatus(StatusJadwal.BERJALAN);
    }

    /** Mengambil (sekali) log penyalaan otomatis dari eksekusi() terakhir agar service dapat menyimpannya. */
    public Optional<LogAktuator> ambilLogPenyalaan() {
        LogAktuator log = this.logPenyalaan;
        this.logPenyalaan = null;
        return Optional.ofNullable(log);
    }

    public double getTargetKelembapan() { return targetKelembapan; }
    public int getDurasiMaksimalMenit() { return durasiMaksimalMenit; }
}