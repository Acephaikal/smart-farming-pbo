package id.ac.unsil.smartkebun.domain.perangkat;

import id.ac.unsil.smartkebun.domain.KondisiLingkungan;
import id.ac.unsil.smartkebun.domain.enums.JenisBesaran;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("SENSOR_TANAH")
public class SensorTanah extends Sensor {

    protected SensorTanah() {
    }

    public SensorTanah(String kode) {
        super(kode, 0.0, 100.0);
    }

    @Override
    public String getTipe() {
        return "SENSOR_TANAH";
    }

    @Override
    public JenisBesaran getJenisBesaran() {
        return JenisBesaran.KELEMBAPAN_TANAH;
    }

    @Override
    public double baca(KondisiLingkungan kondisi) {
        return kondisi.getKelembapanTanah();
    }
}
