package id.ac.unsil.smartkebun.domain.rekomendasi;

import id.ac.unsil.smartkebun.domain.Bedeng;
import id.ac.unsil.smartkebun.domain.KondisiLingkungan;
import id.ac.unsil.smartkebun.domain.enums.JenisTindakan;
import id.ac.unsil.smartkebun.domain.enums.Prioritas;
import id.ac.unsil.smartkebun.domain.kontrak.AturanRekomendasi;
import java.util.List;
import org.springframework.stereotype.Component;

/** BR-06: saat hujan, tunda penyiraman (jadwal siram otomatis dilewati oleh penjadwalan). */
@Component
public class AturanHujan implements AturanRekomendasi {

    @Override
    public String kode() {
        return "BR-06";
    }

    @Override
    public List<Rekomendasi> evaluasi(Bedeng bedeng, KondisiLingkungan kondisi) {
        if (!kondisi.isHujan()) {
            return List.of();
        }
        return List.of(new Rekomendasi(bedeng, JenisTindakan.TUNDA_SIRAM, Prioritas.SEDANG,
                "Hujan terdeteksi di " + bedeng.getNama() + ". Penyiraman tidak diperlukan, jadwal siram dilewati.",
                kondisi.getWaktu()));
    }
}
