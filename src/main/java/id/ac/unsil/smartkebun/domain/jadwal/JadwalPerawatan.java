package id.ac.unsil.smartkebun.domain.jadwal;

import id.ac.unsil.smartkebun.domain.Bedeng;
import id.ac.unsil.smartkebun.domain.KondisiLingkungan;
import id.ac.unsil.smartkebun.domain.enums.StatusJadwal;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "jadwal_perawatan", indexes = @Index(name = "idx_jadwal_status", columnList = "status"))
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipe_jadwal")
public abstract class JadwalPerawatan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bedeng_id")
    private Bedeng bedeng;

    private LocalDateTime waktuRencana;

    @Enumerated(EnumType.STRING)
    private StatusJadwal status = StatusJadwal.TERJADWAL;

    private String catatan;

    protected JadwalPerawatan() {
    }

    protected JadwalPerawatan(Bedeng bedeng, LocalDateTime waktuRencana) {
        this.bedeng = bedeng;
        this.waktuRencana = waktuRencana;
    }

    /** Polimorfik: JadwalPenyiraman (117) dan JadwalPemupukan (120). */
    public abstract void eksekusi(KondisiLingkungan kondisi, LocalDateTime sekarang);

    public abstract boolean bolehDijalankan(KondisiLingkungan kondisi, LocalDateTime sekarang);

    public void tandaiSelesai() {
        this.status = StatusJadwal.SELESAI;
    }

    public void tandaiDilewati(String alasan) {
        this.status = StatusJadwal.DILEWATI;
        this.catatan = alasan;
    }

    public void tandaiGagal(String alasan) {
        this.status = StatusJadwal.GAGAL;
        this.catatan = alasan;
    }

    public Long getId() { return id; }
    public Bedeng getBedeng() { return bedeng; }
    public LocalDateTime getWaktuRencana() { return waktuRencana; }
    protected void setWaktuRencana(LocalDateTime waktuRencana) { this.waktuRencana = waktuRencana; }
    public StatusJadwal getStatus() { return status; }
    public void setStatus(StatusJadwal status) { this.status = status; }
    public String getCatatan() { return catatan; }
    public void setCatatan(String catatan) { this.catatan = catatan; }
}