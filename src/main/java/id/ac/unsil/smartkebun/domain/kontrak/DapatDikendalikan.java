package id.ac.unsil.smartkebun.domain.kontrak;

import id.ac.unsil.smartkebun.domain.perangkat.LogAktuator;

/** Kontrak: perangkat yang dapat dinyalakan/dimatikan (aktuator). */
public interface DapatDikendalikan {

    LogAktuator nyalakan(int menit);

    void matikan();

    boolean isMenyala();
}
