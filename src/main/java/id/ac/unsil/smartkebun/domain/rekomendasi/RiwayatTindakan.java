package id.ac.unsil.smartkebun.domain.rekomendasi;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** Catatan tindakan yang diterapkan/diabaikan (UC-13). */
@Entity
public class RiwayatTindakan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rekomendasi_id")
    private Rekomendasi rekomendasi;

    private LocalDateTime waktu;
    private String keterangan;

    protected RiwayatTindakan() {
    }

    public RiwayatTindakan(Rekomendasi rekomendasi, LocalDateTime waktu, String keterangan) {
        this.rekomendasi = rekomendasi;
        this.waktu = waktu;
        this.keterangan = keterangan;
    }

    public Long getId() { return id; }
    public Rekomendasi getRekomendasi() { return rekomendasi; }
    public LocalDateTime getWaktu() { return waktu; }
    public String getKeterangan() { return keterangan; }
}
