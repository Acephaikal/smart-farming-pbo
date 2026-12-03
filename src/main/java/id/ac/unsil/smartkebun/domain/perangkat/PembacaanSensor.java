package id.ac.unsil.smartkebun.domain.perangkat;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/** Satu catatan pembacaan sensor. Immutable setelah dibuat; hanya {@link Sensor} yang boleh membuatnya. */
@Entity
@Table(name = "pembacaan_sensor", indexes = @Index(name = "idx_pembacaan_sensor_waktu", columnList = "sensor_id, waktu_baca"))
public class PembacaanSensor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sensor_id", nullable = false)
    private Sensor sensor;

    @Column(name = "nilai", nullable = false)
    private double nilai;

    @Column(name = "satuan", length = 10)
    private String satuan;

    @Column(name = "waktu_baca", nullable = false)
    private LocalDateTime waktuBaca;

    @Column(name = "anomali", nullable = false)
    private boolean anomali;

    protected PembacaanSensor() { }

    /** package-private: pembacaan hanya lahir dari Sensor.buatPembacaan(). */
    PembacaanSensor(Sensor sensor, double nilai, String satuan, LocalDateTime waktuBaca, boolean anomali) {
        this.sensor = sensor;
        this.nilai = nilai;
        this.satuan = satuan;
        this.waktuBaca = waktuBaca;
        this.anomali = anomali;
    }

    public Long getId() { return id; }
    public Sensor getSensor() { return sensor; }
    public double getNilai() { return nilai; }
    public String getSatuan() { return satuan; }
    public LocalDateTime getWaktuBaca() { return waktuBaca; }
    public boolean isAnomali() { return anomali; }

    @Override
    public String toString() { return "Pembacaan[" + (sensor != null ? sensor.getKodePerangkat() : "-") + " " + nilai + satuan + (anomali ? " ANOMALI" : "") + "]"; }
}
