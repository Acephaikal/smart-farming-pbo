package id.ac.unsil.smartkebun.domain.perangkat;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "pembacaan_sensor",
       indexes = @Index(name = "idx_pembacaan_sensor_waktu", columnList = "sensor_id, waktu"))
public class PembacaanSensor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sensor_id")
    private Sensor sensor;

    private double nilai;
    private LocalDateTime waktu;
    private boolean anomali;

    protected PembacaanSensor() {
    }

    public PembacaanSensor(Sensor sensor, double nilai, LocalDateTime waktu, boolean anomali) {
        this.sensor = sensor;
        this.nilai = nilai;
        this.waktu = waktu;
        this.anomali = anomali;
    }

    public Long getId() { return id; }
    public Sensor getSensor() { return sensor; }
    public double getNilai() { return nilai; }
    public LocalDateTime getWaktu() { return waktu; }
    public boolean isAnomali() { return anomali; }
}
