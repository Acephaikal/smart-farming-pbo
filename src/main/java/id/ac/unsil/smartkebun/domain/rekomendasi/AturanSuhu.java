package id.ac.unsil.smartkebun.domain.rekomendasi;

import id.ac.unsil.smartkebun.domain.Bedeng;
import id.ac.unsil.smartkebun.domain.KondisiLingkungan;
import id.ac.unsil.smartkebun.domain.enums.JenisTindakan;
import id.ac.unsil.smartkebun.domain.enums.Prioritas;
import id.ac.unsil.smartkebun.domain.kontrak.AturanRekomendasi;
import id.ac.unsil.smartkebun.domain.tanaman.Tanaman;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** BR-10: suhu ekstrem, sarankan naungan (TINGGI bila bersamaan dengan kelembapan rendah). */
@Component
public class AturanSuhu implements AturanRekomendasi {

    @Override
    public String kode() {
        return "BR-10";
    }

    @Override
    public List<Rekomendasi> evaluasi(Bedeng bedeng, KondisiLingkungan kondisi) {
        if (!kondisi.isSuhuEkstrem()) {
            return List.of();
        }
        Prioritas prioritas = Prioritas.SEDANG;
        Optional<Tanaman> aktif = bedeng.getTanamanAktif();
        if (aktif.isPresent() && kondisi.getKelembapanTanah() < aktif.get().getAmbangKelembapanMin()) {
            prioritas = Prioritas.TINGGI;
        }
        return List.of(new Rekomendasi(bedeng, JenisTindakan.NAUNGI, prioritas,
                String.format("Suhu udara %.1f°C terlalu tinggi. Pasang naungan pada %s.",
                        kondisi.getSuhuUdara(), bedeng.getNama()),
                kondisi.getWaktu()));
    }
}
