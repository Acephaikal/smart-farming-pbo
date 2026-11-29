package id.ac.unsil.smartkebun.domain.rekomendasi;

import id.ac.unsil.smartkebun.domain.Bedeng;
import id.ac.unsil.smartkebun.domain.enums.JenisTindakan;
import id.ac.unsil.smartkebun.domain.enums.Prioritas;
import id.ac.unsil.smartkebun.domain.enums.StatusRekomendasi;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Rekomendasi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bedeng_id")
    private Bedeng bedeng;

    @Enumerated(EnumType.STRING)
    private JenisTindakan jenisTindakan;

    @Enumerated(EnumType.STRING)
    private Prioritas prioritas;

    @Enumerated(EnumType.STRING)
    private StatusRekomendasi status = StatusRekomendasi.BARU;

    private String alasan;
    private Double volumeAirLiter;
    private LocalDateTime dibuatPada;

    protected Rekomendasi() {
    }

    /** Konstruktor tanpa volume air (overloading). */
    public Rekomendasi(Bedeng bedeng, JenisTindakan jenisTindakan, Prioritas prioritas,
                       String alasan, LocalDateTime dibuatPada) {
        this.bedeng = bedeng;
        this.jenisTindakan = jenisTindakan;
        this.prioritas = prioritas;
        this.alasan = alasan;
        this.dibuatPada = dibuatPada;
    }

    /** Konstruktor dengan volume air (mis. SIRAM, BR-03). */
    public Rekomendasi(Bedeng bedeng, JenisTindakan jenisTindakan, Prioritas prioritas,
                       String alasan, LocalDateTime dibuatPada, double volumeAirLiter) {
        this(bedeng, jenisTindakan, prioritas, alasan, dibuatPada);
        this.volumeAirLiter = volumeAirLiter;
    }

    public void terapkan() {
        throw new UnsupportedOperationException("Belum diimplementasikan");
    }

    public void abaikan() {
        throw new UnsupportedOperationException("Belum diimplementasikan");
    }

    public void naikkanPrioritas() {
        throw new UnsupportedOperationException("Belum diimplementasikan");
    }

    public Long getId() { return id; }
    public Bedeng getBedeng() { return bedeng; }
    public JenisTindakan getJenisTindakan() { return jenisTindakan; }
    public Prioritas getPrioritas() { return prioritas; }
    public StatusRekomendasi getStatus() { return status; }
    public String getAlasan() { return alasan; }
    public Double getVolumeAirLiter() { return volumeAirLiter; }
    public LocalDateTime getDibuatPada() { return dibuatPada; }
}
