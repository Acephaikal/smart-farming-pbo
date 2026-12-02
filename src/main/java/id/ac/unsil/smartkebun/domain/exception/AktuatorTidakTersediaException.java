package id.ac.unsil.smartkebun.domain.exception;

public class AktuatorTidakTersediaException extends SmartFarmException {

    public AktuatorTidakTersediaException(String keterangan) {
        super("Aktuator tidak tersedia: " + keterangan);
    }

    public AktuatorTidakTersediaException(String kodePerangkat, String alasan) {
        super("Aktuator " + kodePerangkat + " tidak tersedia: " + alasan);
    }
}