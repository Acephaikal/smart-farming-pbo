package id.ac.unsil.smartkebun.domain.perangkat;

import id.ac.unsil.smartkebun.domain.KondisiLingkungan;
import id.ac.unsil.smartkebun.domain.enums.JenisBesaran;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("SENSOR_SUHU")
public class SensorSuhu extends Sensor {

    protected SensorSuhu() {
    }

    public SensorSuhu(String kode) {
        super(kode, -10.0, 60.0);
    }

    @Override
    public String getTipe() {
        return "SENSOR_SUHU";
    }

    @Override
    public JenisBesaran getJenisBesaran() {
        return JenisBesaran.SUHU_UDARA;
    }

    @Override
    public double baca(KondisiLingkungan kondisi) {
        return kondisi.getSuhuUdara();
    }
}
