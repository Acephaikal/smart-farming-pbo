package id.ac.unsil.smartkebun.domain.exception;

public class AmbangTidakValidException extends SmartFarmException {

    public AmbangTidakValidException(double min, double maks) {
        super("[BR-05] Ambang tidak valid: min " + min + " harus < maks " + maks);
    }
}
