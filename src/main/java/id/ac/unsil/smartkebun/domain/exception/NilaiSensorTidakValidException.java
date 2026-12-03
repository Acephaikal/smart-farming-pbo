package id.ac.unsil.smartkebun.domain.exception;

import id.ac.unsil.smartkebun.domain.perangkat.PembacaanSensor;
import java.util.Locale;

public class NilaiSensorTidakValidException extends SmartFarmException {
    public static final String KODE = "SENSOR_NILAI_TIDAK_VALID";

    private final String kodeSensor;
    private final double nilai;
    private final double batasMin;
    private final double batasMax;
    private final transient PembacaanSensor pembacaanAnomali;

    public NilaiSensorTidakValidException(String kodeSensor, double nilai, double batasMin, double batasMax,
                                          String satuan, PembacaanSensor pembacaanAnomali) {
        super(String.format(Locale.forLanguageTag("id-ID"),
                "[%s] Sensor %s melaporkan %.1f %s, di luar rentang valid %.0f–%.0f %s.",
                KODE, kodeSensor, nilai, satuan, batasMin, batasMax, satuan));
        this.kodeSensor = kodeSensor;
        this.nilai = nilai;
        this.batasMin = batasMin;
        this.batasMax = batasMax;
        this.pembacaanAnomali = pembacaanAnomali;
    }

    public String getKodeSensor() { return kodeSensor; }
    public double getNilai() { return nilai; }
    public double getBatasMin() { return batasMin; }
    public double getBatasMax() { return batasMax; }
    /** Pembacaan berflag anomali=true; null bila exception dibuat tanpa pembacaan. */
    public PembacaanSensor getPembacaanAnomali() { return pembacaanAnomali; }
}