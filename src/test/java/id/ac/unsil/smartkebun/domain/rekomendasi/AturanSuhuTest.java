package id.ac.unsil.smartkebun.domain.rekomendasi;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import id.ac.unsil.smartkebun.domain.Bedeng;
import id.ac.unsil.smartkebun.domain.KondisiLingkungan;
import id.ac.unsil.smartkebun.domain.enums.JenisTindakan;
import id.ac.unsil.smartkebun.domain.enums.Prioritas;
import id.ac.unsil.smartkebun.domain.tanaman.Tanaman;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

/** BR-10: suhu ekstrem menghasilkan NAUNGI; TINGGI bila kelembapan juga rendah. */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AturanSuhuTest {

    @Mock Bedeng bedeng;
    @Mock Tanaman tanaman;
    @Mock KondisiLingkungan kondisi;

    private final AturanSuhu aturan = new AturanSuhu();

    @BeforeEach
    void siapkan() {
        when(bedeng.getNama()).thenReturn("Bedeng D");
        when(bedeng.getTanamanAktif()).thenReturn(Optional.of(tanaman));
        when(tanaman.getAmbangKelembapanMin()).thenReturn(55.0);
        when(kondisi.getWaktu()).thenReturn(LocalDateTime.of(2026, 12, 1, 12, 0));
        when(kondisi.getSuhuUdara()).thenReturn(36.2);
    }

    @Test
    void suhuEkstrem_kelembapanCukup_naungiPrioritasSedang() {
        when(kondisi.isSuhuEkstrem()).thenReturn(true);
        when(kondisi.getKelembapanTanah()).thenReturn(70.0);

        List<Rekomendasi> hasil = aturan.evaluasi(bedeng, kondisi);

        assertEquals(1, hasil.size());
        assertEquals(JenisTindakan.NAUNGI, hasil.get(0).getJenisTindakan());
        assertEquals(Prioritas.SEDANG, hasil.get(0).getPrioritas());
    }

    @Test
    void suhuEkstrem_kelembapanRendah_naungiPrioritasTinggi() {
        when(kondisi.isSuhuEkstrem()).thenReturn(true);
        when(kondisi.getKelembapanTanah()).thenReturn(40.0);

        assertEquals(Prioritas.TINGGI, aturan.evaluasi(bedeng, kondisi).get(0).getPrioritas());
    }

    @Test
    void suhuNormal_tidakAdaRekomendasi() {
        when(kondisi.isSuhuEkstrem()).thenReturn(false);

        assertTrue(aturan.evaluasi(bedeng, kondisi).isEmpty());
    }
}
