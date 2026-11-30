package id.ac.unsil.smartkebun.domain.rekomendasi;

import id.ac.unsil.smartkebun.domain.Bedeng;
import id.ac.unsil.smartkebun.domain.KondisiLingkungan;
import id.ac.unsil.smartkebun.domain.enums.JenisBesaran;
import id.ac.unsil.smartkebun.domain.enums.JenisTindakan;
import id.ac.unsil.smartkebun.domain.enums.Prioritas;
import id.ac.unsil.smartkebun.domain.enums.StatusPerangkat;
import id.ac.unsil.smartkebun.domain.kontrak.AturanRekomendasi;
import id.ac.unsil.smartkebun.domain.perangkat.Sensor;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** BR-01, BR-02, BR-14: sensor ERROR atau OFFLINE, minta pengguna mengecek perangkat. */
@Component
public class AturanSensor implements AturanRekomendasi {

    @Override
    public String kode() {
        return "BR-01/BR-02/BR-14";
    }

    @Override
    public List<Rekomendasi> evaluasi(Bedeng bedeng, KondisiLingkungan kondisi) {
        List<String> bermasalah = new ArrayList<>();
        for (JenisBesaran jenis : JenisBesaran.values()) {
            Optional<Sensor> sensor = bedeng.getSensor(jenis);
            if (sensor.isPresent()) {
                StatusPerangkat status = sensor.get().getStatus();
                if (status == StatusPerangkat.ERROR || status == StatusPerangkat.OFFLINE) {
                    bermasalah.add(sensor.get().getTipe() + " (" + status + ")");
                }
            }
        }
        if (bermasalah.isEmpty()) {
            return List.of();
        }
        return List.of(new Rekomendasi(bedeng, JenisTindakan.CEK_PERANGKAT, Prioritas.TINGGI,
                "Periksa perangkat pada " + bedeng.getNama() + ": " + String.join(", ", bermasalah)
                        + ". Rekomendasi lain ditahan karena data sensor tidak dapat dipercaya.",
                kondisi.getWaktu()));
    }
}
