package id.ac.unsil.smartkebun.domain.perangkat;

import id.ac.unsil.smartkebun.domain.enums.StatusPerangkat;
import id.ac.unsil.smartkebun.domain.Bedeng;
import jakarta.persistence.*;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * TINGKAT 1 hierarki perangkat. Seluruh subclass (Sensor, SensorTanah, SensorSuhu, AktuatorPenyiram)
 * disimpan di SATU tabel {@code perangkat_iot}; kolom {@code tipe_perangkat} adalah pembeda (discriminator).
 *
 * <p>Encapsulation: semua field private; perubahan status hanya lewat method bermakna bisnis
 * (tandaiAktif/tandaiError/tandaiOffline/nonaktifkan/lepasDariBedeng), bukan setter bebas.
 * Relasi ke {@link Bedeng} adalah AGREGASI: perangkat dapat dilepas dan tetap hidup (BR-14).
 */
@Entity
@Table(name = "perangkat_iot")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipe_perangkat", discriminatorType = DiscriminatorType.STRING, length = 30)
public abstract class PerangkatIoT {

    /** BR-02: tanpa data lebih dari batas ini, perangkat dianggap OFFLINE. */
    public static final int BATAS_OFFLINE_MENIT = 30;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "kode_perangkat", nullable = false, unique = true, length = 50)
    private String kodePerangkat;

    @Column(name = "nama_perangkat", nullable = false, length = 100)
    private String namaPerangkat;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StatusPerangkat status = StatusPerangkat.AKTIF;

    @Column(name = "terakhir_aktif")
    private LocalDateTime terakhirAktif;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bedeng_id")
    private Bedeng bedeng;

    /** Dibutuhkan JPA. */
    protected PerangkatIoT() { }

    protected PerangkatIoT(String kodePerangkat, String namaPerangkat) {
        this.kodePerangkat = wajibIsi(kodePerangkat, "Kode perangkat");
        this.namaPerangkat = wajibIsi(namaPerangkat, "Nama perangkat");
    }

    /** POLYMORPHISM: tiap jenis perangkat menyebut tipenya sendiri. */
    public abstract String getTipe();

    // ---------------- perilaku status ----------------
    /** Perangkat dapat dipakai hanya bila berstatus AKTIF. */
    public boolean isTersedia() { return status == StatusPerangkat.AKTIF; }

    /** Mencatat aktivitas terbaru. Memulihkan ERROR/OFFLINE menjadi AKTIF, tetapi tidak menghidupkan perangkat NONAKTIF. */
    public void tandaiAktif(LocalDateTime waktu) {
        Objects.requireNonNull(waktu, "waktu tidak boleh null");
        this.terakhirAktif = waktu;
        if (status != StatusPerangkat.NONAKTIF) status = StatusPerangkat.AKTIF;
    }

    public void tandaiError() { if (status != StatusPerangkat.NONAKTIF) status = StatusPerangkat.ERROR; }

    public void tandaiOffline() { if (status == StatusPerangkat.AKTIF) status = StatusPerangkat.OFFLINE; }

    public void nonaktifkan() { status = StatusPerangkat.NONAKTIF; }

    /** Mengaktifkan kembali perangkat yang NONAKTIF; menunggu data berikutnya sebelum dianggap online. */
    public void aktifkanKembali() { if (status == StatusPerangkat.NONAKTIF) status = StatusPerangkat.OFFLINE; }

    /** BR-02: menandai OFFLINE bila tak ada aktivitas melebihi batas. Mengembalikan true bila masih online. */
    public boolean periksaKonektivitas(LocalDateTime sekarang) {
        boolean online = terakhirAktif != null
                && Duration.between(terakhirAktif, sekarang).toMinutes() <= BATAS_OFFLINE_MENIT;
        if (!online) tandaiOffline();
        return online;
    }

    // ---------------- agregasi dengan Bedeng ----------------
    public void pasangKe(Bedeng bedengBaru) {
        this.bedeng = Objects.requireNonNull(bedengBaru, "bedeng tidak boleh null");
        if (status == StatusPerangkat.NONAKTIF) status = StatusPerangkat.OFFLINE;
    }

    /** BR-14: perangkat dilepas (bukan dihapus) dan menjadi NONAKTIF. */
    public void lepasDariBedeng() {
        this.bedeng = null;
        this.status = StatusPerangkat.NONAKTIF;
    }

    // ---------------- getter ----------------
    public Long getId() { return id; }
    public String getKodePerangkat() { return kodePerangkat; }
    public String getNamaPerangkat() { return namaPerangkat; }
    public StatusPerangkat getStatus() { return status; }
    public LocalDateTime getTerakhirAktif() { return terakhirAktif; }
    public Bedeng getBedeng() { return bedeng; }

    public void setNamaPerangkat(String namaPerangkat) { this.namaPerangkat = wajibIsi(namaPerangkat, "Nama perangkat"); }

    protected static String wajibIsi(String nilai, String label) {
        if (nilai == null || nilai.isBlank()) throw new IllegalArgumentException(label + " wajib diisi.");
        return nilai.trim();
    }

    // Identitas bisnis = kode perangkat (unik); aman terhadap proxy Hibernate karena memakai getter.
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PerangkatIoT lain)) return false;
        return Objects.equals(getKodePerangkat(), lain.getKodePerangkat());
    }

    @Override
    public int hashCode() { return Objects.hashCode(kodePerangkat); }

    @Override
    public String toString() { return getTipe() + "[" + kodePerangkat + ", " + status + "]"; }
}
