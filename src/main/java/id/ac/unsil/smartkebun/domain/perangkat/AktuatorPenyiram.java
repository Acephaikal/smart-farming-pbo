package id.ac.unsil.smartkebun.domain.perangkat;

import id.ac.unsil.smartkebun.domain.enums.AksiAktuator;
import id.ac.unsil.smartkebun.domain.enums.SumberPemicu;
import id.ac.unsil.smartkebun.domain.exception.AktuatorTidakTersediaException;
import id.ac.unsil.smartkebun.domain.kontrak.DapatDikendalikan;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Locale;

@Entity
@DiscriminatorValue(AktuatorPenyiram.TIPE)
public class AktuatorPenyiram extends PerangkatIoT implements DapatDikendalikan {
    public static final String TIPE = "AKTUATOR_PENYIRAM";
    public static final int MAKS_DURASI_MENIT = 60;

    @Column(name = "menyala")
    private boolean menyala;

    @Column(name = "debit_liter_per_menit")
    private double debitLiterPerMenit;

    @Column(name = "waktu_mulai_nyala")
    private LocalDateTime waktuMulaiNyala;

    @Column(name = "target_durasi_menit")
    private int targetDurasiMenit;

    public AktuatorPenyiram(String kodePerangkat, double    debitLiterPerMenit) {
        this(kodePerangkat, "Aktuator Penyiram " + kodePerangkat, debitLiterPerMenit);
    }

    public int hitungDurasiMenit(double volumeLiter) {
        if (debitLiterPerMenit <= 0) return 1;
        return (int) Math.ceil(volumeLiter / debitLiterPerMenit);
    }

    protected AktuatorPenyiram() { }

    public AktuatorPenyiram(String kodePerangkat, String namaPerangkat, double debitLiterPerMenit) {
        super(kodePerangkat, namaPerangkat);
        setDebitLiterPerMenit(debitLiterPerMenit);
    }

    // ---------------- DapatDikendalikan ----------------
    @Override
    public LogAktuator nyalakan(int durasiMenit) {
        return nyalakan(durasiMenit, SumberPemicu.MANUAL, LocalDateTime.now());
    }

    /** Varian dengan sumber pemicu dan jam eksplisit (mendukung jam simulasi). */
    public LogAktuator nyalakan(int durasiMenit, SumberPemicu sumber, LocalDateTime waktu) {
        if (!isTersedia()) {                                   // ERROR / OFFLINE / NONAKTIF
            throw new AktuatorTidakTersediaException(getKodePerangkat(), "status perangkat " + getStatus() + ".");
        }
        if (menyala) {
            throw new AktuatorTidakTersediaException(getKodePerangkat(), "sedang menyala sejak " + waktuMulaiNyala + ".");
        }
        if (durasiMenit < 1 || durasiMenit > MAKS_DURASI_MENIT) {
            throw new IllegalArgumentException("Durasi harus 1–" + MAKS_DURASI_MENIT + " menit.");
        }
        this.menyala = true;
        this.waktuMulaiNyala = waktu;
        this.targetDurasiMenit = durasiMenit;
        tandaiAktif(waktu);
        double volume = hitungEstimasiVolume(durasiMenit);
        return new LogAktuator(this, AksiAktuator.NYALA, sumber, durasiMenit, volume, waktu,
                String.format(Locale.forLanguageTag("id-ID"), "Dinyalakan %d menit, estimasi %.0f liter.", durasiMenit, volume));
    }

    @Override
    public LogAktuator matikan() {
        return matikan(SumberPemicu.MANUAL, LocalDateTime.now());
    }

    /** Dapat dipanggil pada status apa pun (keselamatan: perangkat yang rusak harus tetap bisa dimatikan). */
    public LogAktuator matikan(SumberPemicu sumber, LocalDateTime waktu) {
        if (!menyala) {
            throw new IllegalStateException("Aktuator " + getKodePerangkat() + " tidak sedang menyala.");
        }
        long aktual = Duration.between(waktuMulaiNyala, waktu).toMinutes();
        int durasi = (int) Math.max(0, Math.min(aktual, targetDurasiMenit));
        double volume = hitungEstimasiVolume(durasi);
        this.menyala = false;
        this.waktuMulaiNyala = null;
        this.targetDurasiMenit = 0;
        tandaiAktif(waktu);
        return new LogAktuator(this, AksiAktuator.MATI, sumber, durasi, volume, waktu,
                String.format(Locale.forLanguageTag("id-ID"), "Dimatikan setelah %d menit, estimasi %.0f liter.", durasi, volume));
    }

    @Override
    public boolean isMenyala() { return menyala; }

    // ---------------- perilaku tambahan ----------------
    public double hitungEstimasiVolume(int menit) { return menit * debitLiterPerMenit; }

    /** True bila sedang menyala dan target durasi sudah terlewati pada waktu {@code sekarang}. */
    public boolean isDurasiTercapai(LocalDateTime sekarang) {
        return menyala && !sekarang.isBefore(waktuMulaiNyala.plusMinutes(targetDurasiMenit));
    }

    @Override
    public String getTipe() { return TIPE; }

    public double getDebitLiterPerMenit() { return debitLiterPerMenit; }
    public LocalDateTime getWaktuMulaiNyala() { return waktuMulaiNyala; }
    public int getTargetDurasiMenit() { return targetDurasiMenit; }

    public void setDebitLiterPerMenit(double debit) {
        if (debit <= 0) throw new IllegalArgumentException("Debit harus lebih dari 0 liter/menit.");
        this.debitLiterPerMenit = debit;
    }
}
