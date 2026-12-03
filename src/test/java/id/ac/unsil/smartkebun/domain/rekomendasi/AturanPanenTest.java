package id.ac.unsil.smartkebun.domain.rekomendasi;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import id.ac.unsil.smartkebun.domain.Bedeng;
import id.ac.unsil.smartkebun.domain.KondisiLingkungan;
import id.ac.unsil.smartkebun.domain.enums.JenisTindakan;
import id.ac.unsil.smartkebun.domain.tanaman.Tanaman;
import id.ac.unsil.smartkebun.domain.tanaman.TanamanDaun;
import java.time.LocalDate;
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

/** BR-16: bawang daun melewati batas panen menghasilkan PANEN; tanaman lain tidak. */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AturanPanenTest {

    @Mock Bedeng bedeng;
    @Mock TanamanDaun daun;
    @Mock Tanaman bukanDaun;
    @Mock KondisiLingkungan kondisi;

    private final AturanPanen aturan = new AturanPanen();

    @BeforeEach
    void siapkan() {
        when(bedeng.getNama()).thenReturn("Bedeng D");
        when(kondisi.getWaktu()).thenReturn(LocalDateTime.of(2026, 12, 1, 8, 0));
    }

    @Test
    void daunMelewatiBatasPanen_panen() {
        when(bedeng.getTanamanAktif()).thenReturn(Optional.of(daun));
        when(daun.perluPanenBertahap(any(LocalDate.class))).thenReturn(true);

        List<Rekomendasi> hasil = aturan.evaluasi(bedeng, kondisi);

        assertEquals(1, hasil.size());
        assertEquals(JenisTindakan.PANEN, hasil.get(0).getJenisTindakan());
    }

    @Test
    void daunBelumWaktunya_tidakAdaRekomendasi() {
        when(bedeng.getTanamanAktif()).thenReturn(Optional.of(daun));
        when(daun.perluPanenBertahap(any(LocalDate.class))).thenReturn(false);

        assertTrue(aturan.evaluasi(bedeng, kondisi).isEmpty());
    }

    @Test
    void tanamanBukanDaun_tidakAdaRekomendasi() {
        when(bedeng.getTanamanAktif()).thenReturn(Optional.of(bukanDaun));

        assertTrue(aturan.evaluasi(bedeng, kondisi).isEmpty());
    }
}
