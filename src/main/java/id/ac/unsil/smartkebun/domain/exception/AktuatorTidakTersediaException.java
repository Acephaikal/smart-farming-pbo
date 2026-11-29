package id.ac.unsil.smartkebun.domain.exception;

public class AktuatorTidakTersediaException extends SmartFarmException {

    public AktuatorTidakTersediaException(String keterangan) {
        super("Aktuator tidak tersedia: " + keterangan);
    }
}
