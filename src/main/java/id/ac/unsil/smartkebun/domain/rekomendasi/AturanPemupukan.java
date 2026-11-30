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

/** BR-12: pupuk jatuh tempo (H-1 sampai H+3 dari jadwal HST); tanah kering menunda pupuk dan menganjurkan siram dulu. */
@Component
public class AturanPemupukan implements AturanRekomendasi {

    private static final int HARI_SEBELUM = 1;
    private static final int HARI_SESUDAH = 3;

    @Override
    public String kode() {
        return "BR-12";
    }

    @Override
    public List<Rekomendasi> evaluasi(Bedeng bedeng, KondisiLingkungan kondisi) {
        Optional<Tanaman> aktif = bedeng.getTanamanAktif();
        if (aktif.isEmpty()) {
            return List.of();
        }
        Tanaman tanaman = aktif.get();
        int hst = tanaman.hitungHst(kondisi.getWaktu().toLocalDate());

        for (int jadwalHst : tanaman.getJadwalPemupukanHst()) {
            int selisih = hst - jadwalHst; // negatif = belum jatuh tempo
            if (selisih >= -HARI_SEBELUM && selisih <= HARI_SESUDAH) {
                boolean kering = kondisi.getKelembapanTanah() < tanaman.getAmbangKelembapanMin();
                if (kering) {
                    return List.of(new Rekomendasi(bedeng, JenisTindakan.TUNDA_PUPUK, Prioritas.SEDANG,
                            "Pupuk HST " + jadwalHst + " jatuh tempo, tetapi tanah masih kering. "
                                    + "Siram terlebih dahulu, pupuk setelah tanah cukup lembap.",
                            kondisi.getWaktu()));
                }
                return List.of(new Rekomendasi(bedeng, JenisTindakan.PUPUK, Prioritas.SEDANG,
                        "Waktunya memupuk " + bedeng.getNama() + " (jadwal HST " + jadwalHst
                                + ", saat ini HST " + hst + ").",
                        kondisi.getWaktu()));
            }
        }
        return List.of();
    }
}
