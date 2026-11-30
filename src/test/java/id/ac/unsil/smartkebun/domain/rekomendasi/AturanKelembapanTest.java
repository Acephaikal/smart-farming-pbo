package id.ac.unsil.smartkebun.domain.rekomendasi;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import id.ac.unsil.smartkebun.domain.Bedeng;
import id.ac.unsil.smartkebun.domain.KondisiLingkungan;
import id.ac.unsil.smartkebun.domain.enums.JenisTindakan;
import id.ac.unsil.smartkebun.domain.enums.Prioritas;
import id.ac.unsil.smartkebun.domain.enums.StatusKondisi;
import id.ac.unsil.smartkebun.domain.tanaman.Tanaman;
import id.ac.unsil.smartkebun.domain.tanaman.TanamanUmbi;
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

/** T-09: kelembapan di bawah minimum menghasilkan SIRAM prioritas TINGGI beserta volume air (BR-03). */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AturanKelembapanTest {

    @Mock Bedeng bedeng;
    @Mock Tanaman tanaman;
    @Mock TanamanUmbi umbi;
    @Mock KondisiLingkungan kondisi;

    private final AturanKelembapan aturan = new AturanKelembapan();

    @BeforeEach
    void siapkan() {
        when(bedeng.getNama()).thenReturn("Bedeng B");
        when(bedeng.getLuasM2()).thenReturn(10.0);
        when(kondisi.getWaktu()).thenReturn(LocalDateTime.of(2026, 12, 1, 8, 0));
        for (Tanaman t : List.of(tanaman, umbi)) {
            when(t.getAmbangKelembapanMin()).thenReturn(55.0);
            when(t.getAmbangKelembapanMaks()).thenReturn(75.0);
        }
        when(bedeng.getTanamanAktif()).thenReturn(Optional.of(tanaman));
    }

    @Test
    void t09_kelembapanDiBawahMinimum_siramPrioritasTinggiDenganVolume() {
        when(kondisi.getKelembapanTanah()).thenReturn(50.0);
        when(tanaman.evaluasiKondisi(kondisi)).thenReturn(StatusKondisi.WASPADA);

        List<Rekomendasi> hasil = aturan.evaluasi(bedeng, kondisi);

        assertEquals(1, hasil.size());
        Rekomendasi r = hasil.get(0);
        assertEquals(JenisTindakan.SIRAM, r.getJenisTindakan());
        assertEquals(Prioritas.TINGGI, r.getPrioritas());
        // (75 - 50) / 100 x 10 m2 x 0,2 m x 10 = 5,0 liter
        assertEquals(5.0, r.getVolumeAirLiter(), 0.001);
    }

    @Test
    void statusKritis_prioritasKritis() {
        when(kondisi.getKelembapanTanah()).thenReturn(40.0);
        when(tanaman.evaluasiKondisi(kondisi)).thenReturn(StatusKondisi.KRITIS);

        assertEquals(Prioritas.KRITIS, aturan.evaluasi(bedeng, kondisi).get(0).getPrioritas());
    }

    @Test
    void kelembapanDiAtasBatas_tundaSiramTanpaVolume() {
        when(kondisi.getKelembapanTanah()).thenReturn(85.0);

        Rekomendasi r = aturan.evaluasi(bedeng, kondisi).get(0);

        assertEquals(JenisTindakan.TUNDA_SIRAM, r.getJenisTindakan());
        assertNull(r.getVolumeAirLiter());
    }

    @Test
    void kelembapanIdeal_tidakAdaRekomendasi() {
        when(kondisi.getKelembapanTanah()).thenReturn(65.0);

        assertTrue(aturan.evaluasi(bedeng, kondisi).isEmpty());
    }

    @Test
    void br15_umbiMenjelangPanenTidakDisiramKecualiKritis() {
        when(bedeng.getTanamanAktif()).thenReturn(Optional.of(umbi));
        when(kondisi.getKelembapanTanah()).thenReturn(50.0);
        when(umbi.evaluasiKondisi(kondisi)).thenReturn(StatusKondisi.WASPADA);
        when(umbi.bolehDisiram(StatusKondisi.WASPADA)).thenReturn(false);

        assertTrue(aturan.evaluasi(bedeng, kondisi).isEmpty());
    }
}
