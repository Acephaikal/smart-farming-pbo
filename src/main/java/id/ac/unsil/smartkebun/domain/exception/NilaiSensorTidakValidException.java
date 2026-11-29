package id.ac.unsil.smartkebun.domain.exception;

public class NilaiSensorTidakValidException extends SmartFarmException {

    public NilaiSensorTidakValidException(double nilai) {
        super("[BR-01] Nilai sensor " + nilai + " di luar rentang valid");
    }
}
