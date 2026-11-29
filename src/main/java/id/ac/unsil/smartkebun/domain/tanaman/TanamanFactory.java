package id.ac.unsil.smartkebun.domain.tanaman;

import id.ac.unsil.smartkebun.domain.enums.Komoditas;
import java.time.LocalDate;

/** Factory: memilih subclass Tanaman sesuai Komoditas dan mengisi ambang (Lampiran A). */
public final class TanamanFactory {

    private TanamanFactory() {
    }

    public static Tanaman buat(Komoditas komoditas, LocalDate tanggalTanam, boolean bermulsa) {
        throw new UnsupportedOperationException("Belum diimplementasikan");
    }
}
