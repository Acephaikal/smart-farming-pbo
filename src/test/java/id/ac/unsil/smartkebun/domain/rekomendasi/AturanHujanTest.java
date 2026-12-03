package id.ac.unsil.smartkebun.domain.rekomendasi;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import id.ac.unsil.smartkebun.domain.Bedeng;
import id.ac.unsil.smartkebun.domain.KondisiLingkungan;
import id.ac.unsil.smartkebun.domain.enums.JenisTindakan;
import id.ac.unsil.smartkebun.domain.enums.Prioritas;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

/** BR-06: hujan menghasilkan TUNDA_SIRAM prioritas SEDANG. */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AturanHujanTest {

    @Mock Bedeng bedeng;
    @Mock KondisiLingkungan kondisi;

    private final AturanHujan aturan = new AturanHujan();

    @BeforeEach
    void siapkan() {
        when(bedeng.getNama()).thenReturn("Bedeng C");
        when(kondisi.getWaktu()).thenReturn(LocalDateTime.of(2026, 12, 1, 8, 0));
    }

    @Test
    void hujan_tundaSiramPrioritasSedang() {
        when(kondisi.isHujan()).thenReturn(true);

        List<Rekomendasi> hasil = aturan.evaluasi(bedeng, kondisi);

        assertEquals(1, hasil.size());
        assertEquals(JenisTindakan.TUNDA_SIRAM, hasil.get(0).getJenisTindakan());
        assertEquals(Prioritas.SEDANG, hasil.get(0).getPrioritas());
        assertTrue(hasil.get(0).getAlasan().contains("Hujan"));
    }

    @Test
    void tidakHujan_tidakAdaRekomendasi() {
        when(kondisi.isHujan()).thenReturn(false);

        assertTrue(aturan.evaluasi(bedeng, kondisi).isEmpty());
    }
}
