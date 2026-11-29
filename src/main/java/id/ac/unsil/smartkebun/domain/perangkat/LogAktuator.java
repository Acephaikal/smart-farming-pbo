package id.ac.unsil.smartkebun.domain.perangkat;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** Catatan satu siklus nyala aktuator (UC-13). */
@Entity
@Table(name = "log_aktuator")
public class LogAktuator {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "aktuator_id")
    private AktuatorPenyiram aktuator;

    private LocalDateTime waktuNyala;
    private LocalDateTime waktuMati;
    private int durasiMenit;
    private Double volumeLiter;
    private String keterangan;

    protected LogAktuator() {
    }

    public LogAktuator(AktuatorPenyiram aktuator, LocalDateTime waktuNyala, int durasiMenit) {
        this.aktuator = aktuator;
        this.waktuNyala = waktuNyala;
        this.durasiMenit = durasiMenit;
    }

    /** Tutup log saat aktuator mati. */
    public void tutup(LocalDateTime waktuMati, double volumeLiter, String keterangan) {
        throw new UnsupportedOperationException("Belum diimplementasikan");
    }

    public Long getId() { return id; }
    public AktuatorPenyiram getAktuator() { return aktuator; }
    public LocalDateTime getWaktuNyala() { return waktuNyala; }
    public LocalDateTime getWaktuMati() { return waktuMati; }
    public int getDurasiMenit() { return durasiMenit; }
    public Double getVolumeLiter() { return volumeLiter; }
    public String getKeterangan() { return keterangan; }
}
