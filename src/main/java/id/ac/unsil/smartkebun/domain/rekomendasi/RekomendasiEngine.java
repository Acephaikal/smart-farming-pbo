package id.ac.unsil.smartkebun.domain.rekomendasi;

import id.ac.unsil.smartkebun.domain.Bedeng;
import id.ac.unsil.smartkebun.domain.KondisiLingkungan;
import id.ac.unsil.smartkebun.domain.kontrak.AturanRekomendasi;
import java.util.List;
import org.springframework.stereotype.Component;

/** Context pada Strategy pattern. Spring menyuntikkan semua bean AturanRekomendasi. */
@Component
public class RekomendasiEngine {

    private final List<AturanRekomendasi> daftarAturan;

    public RekomendasiEngine(List<AturanRekomendasi> daftarAturan) {
        this.daftarAturan = List.copyOf(daftarAturan);
    }

    /** Kontrak 120 -> 117. Termasuk pencegahan duplikat 1 jam (BR-11). */
    public List<Rekomendasi> evaluasiBedeng(Bedeng bedeng, KondisiLingkungan kondisi) {
        throw new UnsupportedOperationException("Belum diimplementasikan");
    }

    public List<AturanRekomendasi> getDaftarAturan() {
        return daftarAturan;
    }
}
