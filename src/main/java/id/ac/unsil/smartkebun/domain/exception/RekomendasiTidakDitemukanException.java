package id.ac.unsil.smartkebun.domain.exception;

/** Dilempar bila id rekomendasi tidak ada. */
public class RekomendasiTidakDitemukanException extends SmartFarmException {

    public RekomendasiTidakDitemukanException(Long id) {
        super("Rekomendasi dengan id " + id + " tidak ditemukan.");
    }
}
