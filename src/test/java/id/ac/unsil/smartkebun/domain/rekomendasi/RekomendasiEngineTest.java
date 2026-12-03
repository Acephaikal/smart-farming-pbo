package id.ac.unsil.smartkebun.domain.rekomendasi;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import id.ac.unsil.smartkebun.domain.Bedeng;
import id.ac.unsil.smartkebun.domain.KondisiLingkungan;
import id.ac.unsil.smartkebun.domain.enums.JenisTindakan;
import id.ac.unsil.smartkebun.domain.enums.Prioritas;
import id.ac.unsil.smartkebun.domain.kontrak.AturanRekomendasi;
import id.ac.unsil.smartkebun.domain.tanaman.Tanaman;
import id.ac.unsil.smartkebun.repository.RekomendasiRepository;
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

/** T-10 (penggabungan hasil aturan), T-12 (tanpa duplikat, BR-11), dan BR-14 (sensor bermasalah). */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class RekomendasiEngineTest {

    private static final LocalDateTime SEKARANG = LocalDateTime.of(2026, 12, 1, 8, 0);

    @Mock AturanRekomendasi aturan;
    @Mock RekomendasiRepository repository;
    @Mock Bedeng bedeng;
    @Mock Tanaman tanaman;
    @Mock KondisiLingkungan kondisi;

    private RekomendasiEngine engine;

    @BeforeEach
    void siapkan() {
        engine = new RekomendasiEngine(List.of(aturan), repository);
        when(bedeng.getId()).thenReturn(1L);
        when(bedeng.getNama()).thenReturn("Bedeng C");
        when(bedeng.getTanamanAktif()).thenReturn(Optional.of(tanaman));
        when(kondisi.getWaktu()).thenReturn(SEKARANG);
        when(repository.existsByBedengIdAndJenisTindakanAndDibuatPadaAfter(
                any(), any(), any())).thenReturn(false);
        when(repository.saveAll(anyList())).thenAnswer(i -> i.getArgument(0));
    }

    private Rekomendasi rek(JenisTindakan jenis, Prioritas prioritas, String alasan) {
        return new Rekomendasi(bedeng, jenis, prioritas, alasan, SEKARANG);
    }

    @Test
    void t10_aturanKhususTanamanMenangSaatPrioritasSama() {
        when(aturan.evaluasi(bedeng, kondisi))
                .thenReturn(List.of(rek(JenisTindakan.TUNDA_SIRAM, Prioritas.SEDANG, "Tanah terlalu basah.")));
        when(tanaman.rekomendasiTindakan(kondisi, bedeng))
                .thenReturn(List.of(rek(JenisTindakan.TUNDA_SIRAM, Prioritas.SEDANG, "Risiko busuk umbi.")));

        List<Rekomendasi> hasil = engine.evaluasiBedeng(bedeng, kondisi);

        assertEquals(1, hasil.size());
        assertEquals("Risiko busuk umbi.", hasil.get(0).getAlasan());
    }

    @Test
    void prioritasLebihTinggiMenang_danHasilTerurutDariTertinggi() {
        when(aturan.evaluasi(bedeng, kondisi)).thenReturn(List.of(
                rek(JenisTindakan.SIRAM, Prioritas.TINGGI, "siram biasa"),
                rek(JenisTindakan.SIRAM, Prioritas.KRITIS, "siram segera"),
                rek(JenisTindakan.PUPUK, Prioritas.SEDANG, "pupuk")));

        List<Rekomendasi> hasil = engine.evaluasiBedeng(bedeng, kondisi);

        assertEquals(2, hasil.size());
        assertEquals("siram segera", hasil.get(0).getAlasan());
        assertEquals(JenisTindakan.PUPUK, hasil.get(1).getJenisTindakan());
    }

    @Test
    void t12_rekomendasiSejenisDalamSatuJam_tidakDibuatLagi() {
        when(aturan.evaluasi(bedeng, kondisi))
                .thenReturn(List.of(rek(JenisTindakan.SIRAM, Prioritas.TINGGI, "siram")));
        when(repository.existsByBedengIdAndJenisTindakanAndDibuatPadaAfter(
                eq(1L), eq(JenisTindakan.SIRAM), eq(SEKARANG.minusHours(1)))).thenReturn(true);

        List<Rekomendasi> hasil = engine.evaluasiBedeng(bedeng, kondisi);

        assertTrue(hasil.isEmpty());
        verify(repository, never()).saveAll(anyList());
    }

    @Test
    void br14_sensorBermasalah_hanyaCekPerangkat() {
        when(aturan.evaluasi(bedeng, kondisi)).thenReturn(List.of(
                rek(JenisTindakan.CEK_PERANGKAT, Prioritas.TINGGI, "sensor error"),
                rek(JenisTindakan.SIRAM, Prioritas.TINGGI, "siram")));

        List<Rekomendasi> hasil = engine.evaluasiBedeng(bedeng, kondisi);

        assertEquals(1, hasil.size());
        assertEquals(JenisTindakan.CEK_PERANGKAT, hasil.get(0).getJenisTindakan());
    }

    @Test
    void satuAturanGagal_aturanLainTetapBerjalan() {
        AturanRekomendasi rusak = org.mockito.Mockito.mock(AturanRekomendasi.class);
        when(rusak.kode()).thenReturn("BR-XX");
        when(rusak.evaluasi(bedeng, kondisi)).thenThrow(new UnsupportedOperationException("belum ada"));
        when(aturan.evaluasi(bedeng, kondisi))
                .thenReturn(List.of(rek(JenisTindakan.PUPUK, Prioritas.SEDANG, "pupuk")));
        RekomendasiEngine mesin = new RekomendasiEngine(List.of(rusak, aturan), repository);

        List<Rekomendasi> hasil = mesin.evaluasiBedeng(bedeng, kondisi);

        assertEquals(1, hasil.size());
    }

    @Test
    void bedengTanpaTanamanAktif_tidakAdaRekomendasi() {
        when(bedeng.getTanamanAktif()).thenReturn(Optional.empty());

        assertTrue(engine.evaluasiBedeng(bedeng, kondisi).isEmpty());
    }

    @Test
    void kondisiTerakhirTersimpanUntukDashboard() {
        when(aturan.evaluasi(bedeng, kondisi)).thenReturn(List.of());

        engine.evaluasiBedeng(bedeng, kondisi);

        assertEquals(kondisi, engine.getKondisiTerakhir(1L).orElseThrow());
    }
}
