package id.ac.unsil.smartkebun.domain.exception;

public class BedengSudahTerisiException extends SmartFarmException {

    public BedengSudahTerisiException(String namaBedeng) {
        super("[BR-13] Bedeng '" + namaBedeng + "' sudah memiliki tanaman aktif");
    }
}
