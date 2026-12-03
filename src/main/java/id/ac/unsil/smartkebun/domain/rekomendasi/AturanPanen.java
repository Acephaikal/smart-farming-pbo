package id.ac.unsil.smartkebun.domain.rekomendasi;

import id.ac.unsil.smartkebun.domain.Bedeng;
import id.ac.unsil.smartkebun.domain.KondisiLingkungan;
import id.ac.unsil.smartkebun.domain.enums.JenisTindakan;
import id.ac.unsil.smartkebun.domain.enums.Prioritas;
import id.ac.unsil.smartkebun.domain.kontrak.AturanRekomendasi;
import id.ac.unsil.smartkebun.domain.tanaman.Tanaman;
import id.ac.unsil.smartkebun.domain.tanaman.TanamanDaun;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** BR-16: bawang daun yang HST-nya melewati batas panen dipanen bertahap. */
@Component
public class AturanPanen implements AturanRekomendasi {

    @Override
    public String kode() {
        return "BR-16";
    }

    @Override
    public List<Rekomendasi> evaluasi(Bedeng bedeng, KondisiLingkungan kondisi) {
        Optional<Tanaman> aktif = bedeng.getTanamanAktif();
        if (aktif.isPresent() && aktif.get() instanceof TanamanDaun daun
                && daun.perluPanenBertahap(kondisi.getWaktu().toLocalDate())) {
            return List.of(new Rekomendasi(bedeng, JenisTindakan.PANEN, Prioritas.SEDANG,
                    "Tanaman di " + bedeng.getNama() + " sudah melewati batas panen. Panen bertahap mulai sekarang.",
                    kondisi.getWaktu()));
        }
        return List.of();
    }
}
