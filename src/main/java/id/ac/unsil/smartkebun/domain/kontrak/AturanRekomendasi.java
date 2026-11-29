package id.ac.unsil.smartkebun.domain.kontrak;

import id.ac.unsil.smartkebun.domain.Bedeng;
import id.ac.unsil.smartkebun.domain.KondisiLingkungan;
import id.ac.unsil.smartkebun.domain.rekomendasi.Rekomendasi;
import java.util.List;

/**
 * Strategy: satu aturan keputusan. Aturan baru cukup menambah kelas
 * ber-@Component yang mengimplementasikan interface ini (Open/Closed, NFR-04).
 */
public interface AturanRekomendasi {

    /** Kode aturan bisnis terkait, mis. "BR-03". */
    String kode();

    /** Daftar kosong bila aturan tidak terpicu. */
    List<Rekomendasi> evaluasi(Bedeng bedeng, KondisiLingkungan kondisi);
}
