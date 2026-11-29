package id.ac.unsil.smartkebun.domain.exception;

/** Base exception seluruh pelanggaran aturan bisnis SmartKebun. */
public class SmartFarmException extends RuntimeException {

    public SmartFarmException(String pesan) {
        super(pesan);
    }

    public SmartFarmException(String pesan, Throwable sebab) {
        super(pesan, sebab);
    }
}
