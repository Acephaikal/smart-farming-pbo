package id.ac.unsil.smartkebun.domain.rekomendasi;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import id.ac.unsil.smartkebun.domain.enums.JenisTindakan;
import id.ac.unsil.smartkebun.domain.enums.Prioritas;
import id.ac.unsil.smartkebun.domain.enums.StatusRekomendasi;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

/** Perilaku dasar entitas Rekomendasi: konstruktor overload, perubahan status, dan kenaikan prioritas. */
class RekomendasiTest {

    private static final LocalDateTime WAKTU = LocalDateTime.of(2026, 12, 1, 8, 0);

    @Test
    void konstruktorTanpaVolume_volumeNullDanStatusBaru() {
        Rekomendasi r = new Rekomendasi(null, JenisTindakan.PUPUK, Prioritas.SEDANG, "pupuk", WAKTU);

        assertNull(r.getVolumeAirLiter());
        assertEquals(StatusRekomendasi.BARU, r.getStatus());
    }

    @Test
    void konstruktorDenganVolume_volumeTersimpan() {
        Rekomendasi r = new Rekomendasi(null, JenisTindakan.SIRAM, Prioritas.TINGGI, "siram", WAKTU, 24.0);

        assertEquals(24.0, r.getVolumeAirLiter(), 0.001);
    }

    @Test
    void terapkanDanAbaikan_mengubahStatus() {
        Rekomendasi a = new Rekomendasi(null, JenisTindakan.SIRAM, Prioritas.TINGGI, "x", WAKTU);
        Rekomendasi b = new Rekomendasi(null, JenisTindakan.SIRAM, Prioritas.TINGGI, "x", WAKTU);

        a.terapkan();
        b.abaikan();

        assertEquals(StatusRekomendasi.DITERAPKAN, a.getStatus());
        assertEquals(StatusRekomendasi.DIABAIKAN, b.getStatus());
    }

    @Test
    void naikkanPrioritas_naikSatuTingkatDanBerhentiDiKritis() {
        Rekomendasi r = new Rekomendasi(null, JenisTindakan.SIRAM, Prioritas.SEDANG, "x", WAKTU);

        r.naikkanPrioritas();
        assertEquals(Prioritas.TINGGI, r.getPrioritas());
        r.naikkanPrioritas();
        r.naikkanPrioritas();
        assertEquals(Prioritas.KRITIS, r.getPrioritas());
    }
}
