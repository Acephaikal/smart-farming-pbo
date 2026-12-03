package id.ac.unsil.smartkebun.domain.perangkat;

import id.ac.unsil.smartkebun.domain.enums.JenisBesaran;
import id.ac.unsil.smartkebun.domain.KondisiLingkungan;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/** TINGKAT 3: sensor suhu udara (rentang valid -10–60 °C). */
@Entity
@DiscriminatorValue(SensorSuhu.TIPE)
public class SensorSuhu extends Sensor {
    public static final String TIPE = "SENSOR_SUHU";

    protected SensorSuhu() { }

    public SensorSuhu(String kodePerangkat) {
        this(kodePerangkat, "Sensor Suhu " + kodePerangkat);
    }

    public SensorSuhu(String kodePerangkat, String namaPerangkat) {
        super(kodePerangkat, namaPerangkat, "°C", -10, 60);
    }

    @Override
    public double baca(KondisiLingkungan kondisi) { return kondisi.getSuhuUdara(); }

    @Override
    public JenisBesaran getJenisBesaran() { return JenisBesaran.SUHU_UDARA; }

    @Override
    public String getTipe() { return TIPE; }
}
