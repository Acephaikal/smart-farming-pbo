package id.ac.unsil.smartkebun.domain.kontrak;

import id.ac.unsil.smartkebun.domain.KondisiLingkungan;
import id.ac.unsil.smartkebun.domain.enums.StatusKondisi;

/** Kontrak: dapat menilai StatusKondisi terhadap kondisi lingkungan. */
public interface DapatDievaluasi {

    StatusKondisi evaluasiKondisi(KondisiLingkungan kondisi);
}
