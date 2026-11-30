package id.ac.unsil.smartkebun.domain.rekomendasi;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import id.ac.unsil.smartkebun.domain.Bedeng;
import id.ac.unsil.smartkebun.domain.KondisiLingkungan;
import id.ac.unsil.smartkebun.domain.enums.JenisTindakan;
import id.ac.unsil.smartkebun.domain.tanaman.Tanaman;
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

/** T-11: pupuk jatuh tempo saat tanah kering menghasilkan TUNDA_PUPUK, bukan PUPUK (BR-12). */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AturanPemupukanTest {

    @Mock Bedeng bedeng;
    @Mock Tanaman tanaman;
    @Mock KondisiLingkungan kondisi;

    private final AturanPemupukan aturan = new AturanPemupukan();

    @BeforeEach
    void siapkan() {
        when(bedeng.getNama()).thenReturn("Bedeng A");
        when(bedeng.getTanamanAktif()).thenReturn(Optional.of(tanaman));
        when(kondisi.getWaktu()).thenReturn(LocalDateTime.of(2026, 12, 1, 8, 0));
        when(tanaman.getJadwalPemupukanHst()).thenReturn(new int[] {10, 24, 38, 52});
        when(tanaman.getAmbangKelembapanMin()).thenReturn(55.0);
    }

    @Test
    void t11_pupukJatuhTempoTanahKering_tundaPupuk() {
        when(tanaman.hitungHst(any(LocalDate.class))).thenReturn(24);
        when(kondisi.getKelembapanTanah()).thenReturn(40.0);

        List<Rekomendasi> hasil = aturan.evaluasi(bedeng, kondisi);

        assertEquals(1, hasil.size());
        assertEquals(JenisTindakan.TUNDA_PUPUK, hasil.get(0).getJenisTindakan());
        assertTrue(hasil.get(0).getAlasan().contains("Siram terlebih dahulu"));
    }

    @Test
    void pupukJatuhTempoTanahLembap_pupuk() {
        when(tanaman.hitungHst(any(LocalDate.class))).thenReturn(24);
        when(kondisi.getKelembapanTanah()).thenReturn(65.0);

        List<Rekomendasi> hasil = aturan.evaluasi(bedeng, kondisi);

        assertEquals(1, hasil.size());
        assertEquals(JenisTindakan.PUPUK, hasil.get(0).getJenisTindakan());
    }

    @Test
    void belumJatuhTempo_tidakAdaRekomendasi() {
        when(tanaman.hitungHst(any(LocalDate.class))).thenReturn(17); // 7 hari sebelum HST 24
        when(kondisi.getKelembapanTanah()).thenReturn(65.0);

        assertTrue(aturan.evaluasi(bedeng, kondisi).isEmpty());
    }
}
