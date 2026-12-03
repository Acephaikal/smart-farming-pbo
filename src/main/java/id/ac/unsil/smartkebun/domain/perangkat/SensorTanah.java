package id.ac.unsil.smartkebun.domain.perangkat;

import id.ac.unsil.smartkebun.domain.KondisiLingkungan;
import id.ac.unsil.smartkebun.domain.enums.JenisBesaran;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue(SensorTanah.TIPE)
public class SensorTanah extends Sensor {
    public static final String TIPE = "SENSOR_TANAH";

    protected SensorTanah() { }

    public SensorTanah(String kodePerangkat) {
        this(kodePerangkat, "Sensor Kelembapan " + kodePerangkat);
    }

    public SensorTanah(String kodePerangkat, String namaPerangkat) {
        super(kodePerangkat, namaPerangkat, "%", 0, 100);
    }

    @Override
    public double baca(KondisiLingkungan kondisi) { return kondisi.getKelembapanTanah(); }

    @Override
    public JenisBesaran getJenisBesaran() { return JenisBesaran.KELEMBAPAN_TANAH; }

    @Override
    public String getTipe() { return TIPE; }
}