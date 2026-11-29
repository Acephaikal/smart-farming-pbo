package id.ac.unsil.smartkebun.domain.rekomendasi;

import id.ac.unsil.smartkebun.domain.Bedeng;
import id.ac.unsil.smartkebun.domain.KondisiLingkungan;
import id.ac.unsil.smartkebun.domain.kontrak.AturanRekomendasi;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class AturanSensor implements AturanRekomendasi {

    @Override
    public String kode() {
        return "BR-01/BR-02/BR-14";
    }

    @Override
    public List<Rekomendasi> evaluasi(Bedeng bedeng, KondisiLingkungan kondisi) {
        throw new UnsupportedOperationException("Belum diimplementasikan");
    }
}
