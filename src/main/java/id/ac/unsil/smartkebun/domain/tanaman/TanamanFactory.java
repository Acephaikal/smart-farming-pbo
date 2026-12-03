package id.ac.unsil.smartkebun.domain.tanaman;

import id.ac.unsil.smartkebun.domain.enums.Komoditas;

import java.time.LocalDate;
import java.util.Objects;

public final class TanamanFactory {

    private TanamanFactory() {
    }

    public static Tanaman buat(Komoditas komoditas, LocalDate tanggalTanam, boolean bermulsa) {
        Objects.requireNonNull(komoditas, "komoditas");
        return switch (komoditas) {
            case TOMAT, CABAI -> new TanamanBuah(komoditas, tanggalTanam, bermulsa);
            case BAWANG_MERAH -> new TanamanUmbi(komoditas, tanggalTanam, bermulsa);
            case BAWANG_DAUN -> new TanamanDaun(komoditas, tanggalTanam, bermulsa);
        };
    }
}