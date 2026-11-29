package id.ac.unsil.smartkebun.domain.perangkat;

import id.ac.unsil.smartkebun.domain.Bedeng;
import id.ac.unsil.smartkebun.domain.KondisiLingkungan;
import java.time.LocalDateTime;
import org.springframework.stereotype.Component;

/** Pengganti hardware IoT: kurva suhu harian, penguapan, peluang hujan, kenaikan kelembapan saat aktuator nyala. */
@Component
public class SimulatorLingkungan {

    /** Kontrak 117 -> 120. */
    public KondisiLingkungan bangkitkan(Bedeng bedeng, LocalDateTime waktu) {
        throw new UnsupportedOperationException("Belum diimplementasikan");
    }

    /** Paksa kondisi tertentu (untuk demo dan pengujian T-05..T-08). */
    public void paksaKondisi(Bedeng bedeng, double kelembapanTanah, double suhuUdara, boolean hujan) {
        throw new UnsupportedOperationException("Belum diimplementasikan");
    }
}
