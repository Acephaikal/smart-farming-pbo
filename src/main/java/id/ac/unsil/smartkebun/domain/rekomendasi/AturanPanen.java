package id.ac.unsil.smartkebun.domain.rekomendasi;

import id.ac.unsil.smartkebun.domain.Bedeng;
import id.ac.unsil.smartkebun.domain.KondisiLingkungan;
import id.ac.unsil.smartkebun.domain.kontrak.AturanRekomendasi;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class AturanPanen implements AturanRekomendasi {

    @Override
    public String kode() {
        return "BR-16";
    }

    @Override
    public List<Rekomendasi> evaluasi(Bedeng bedeng, KondisiLingkungan kondisi) {
        throw new UnsupportedOperationException("Belum diimplementasikan");
    }
}
