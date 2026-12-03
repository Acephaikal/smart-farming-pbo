package id.ac.unsil.smartkebun.domain.perangkat;

import id.ac.unsil.smartkebun.domain.enums.AksiAktuator;
import id.ac.unsil.smartkebun.domain.enums.SumberPemicu;
import jakarta.persistence.*;

import java.time.LocalDateTime;

/** Catatan setiap aksi NYALA/MATI aktuator. Immutable; hanya {@link AktuatorPenyiram} yang membuatnya. */
@Entity
@Table(name = "log_aktuator", indexes = @Index(name = "idx_log_aktuator_waktu", columnList = "aktuator_id, waktu_eksekusi"))
public class LogAktuator {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "aktuator_id", nullable = false)
    private AktuatorPenyiram aktuator;

    @Enumerated(EnumType.STRING)
    @Column(name = "aksi", nullable = false, length = 10)
    private AksiAktuator aksi;

    @Enumerated(EnumType.STRING)
    @Column(name = "sumber_pemicu", nullable = false, length = 20)
    private SumberPemicu sumberPemicu;

    @Column(name = "durasi_menit", nullable = false)
    private int durasiMenit;

    @Column(name = "estimasi_volume_liter", nullable = false)
    private double estimasiVolumeLiter;

    @Column(name = "waktu_eksekusi", nullable = false)
    private LocalDateTime waktuEksekusi;

    @Column(name = "keterangan", length = 255)
    private String keterangan;

    protected LogAktuator() { }

    LogAktuator(AktuatorPenyiram aktuator, AksiAktuator aksi, SumberPemicu sumberPemicu, int durasiMenit,
                double estimasiVolumeLiter, LocalDateTime waktuEksekusi, String keterangan) {
        this.aktuator = aktuator;
        this.aksi = aksi;
        this.sumberPemicu = sumberPemicu;
        this.durasiMenit = durasiMenit;
        this.estimasiVolumeLiter = estimasiVolumeLiter;
        this.waktuEksekusi = waktuEksekusi;
        this.keterangan = keterangan;
    }

    public Long getId() { return id; }
    public AktuatorPenyiram getAktuator() { return aktuator; }
    public AksiAktuator getAksi() { return aksi; }
    public SumberPemicu getSumberPemicu() { return sumberPemicu; }
    public int getDurasiMenit() { return durasiMenit; }
    public double getEstimasiVolumeLiter() { return estimasiVolumeLiter; }
    public LocalDateTime getWaktuEksekusi() { return waktuEksekusi; }
    public String getKeterangan() { return keterangan; }
}
