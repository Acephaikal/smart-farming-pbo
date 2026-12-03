package id.ac.unsil.smartkebun.domain.kontrak;

import id.ac.unsil.smartkebun.domain.perangkat.LogAktuator;

/** Kontrak untuk perangkat yang dapat dinyalakan dan dimatikan (ABSTRACTION via interface). */
public interface DapatDikendalikan {

    /** Menyalakan perangkat selama {@code durasiMenit}; mengembalikan log aksi NYALA. */
    LogAktuator nyalakan(int durasiMenit);

    /** Mematikan perangkat; mengembalikan log aksi MATI. */
    LogAktuator matikan();

    boolean isMenyala();
}
