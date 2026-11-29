package id.ac.unsil.smartkebun.domain.perangkat;

import id.ac.unsil.smartkebun.domain.Bedeng;
import id.ac.unsil.smartkebun.domain.enums.StatusPerangkat;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "perangkat_iot")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipe_perangkat")
public abstract class PerangkatIoT {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String kode;

    @Enumerated(EnumType.STRING)
    private StatusPerangkat status = StatusPerangkat.AKTIF;

    private LocalDateTime terakhirAktif;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bedeng_id")
    private Bedeng bedeng;

    protected PerangkatIoT() {
    }

    protected PerangkatIoT(String kode) {
        this.kode = kode;
    }

    /** Tipe perangkat untuk tampilan, mis. "SENSOR_TANAH". */
    public abstract String getTipe();

    /** BR-02: OFFLINE bila > 30 menit tanpa data. */
    public void perbaruiStatus(LocalDateTime sekarang) {
        throw new UnsupportedOperationException("Belum diimplementasikan");
    }

    public Long getId() { return id; }
    public String getKode() { return kode; }
    public StatusPerangkat getStatus() { return status; }
    protected void setStatus(StatusPerangkat status) { this.status = status; }
    public LocalDateTime getTerakhirAktif() { return terakhirAktif; }
    protected void setTerakhirAktif(LocalDateTime terakhirAktif) { this.terakhirAktif = terakhirAktif; }
    public Bedeng getBedeng() { return bedeng; }
    public void setBedeng(Bedeng bedeng) { this.bedeng = bedeng; }
}
