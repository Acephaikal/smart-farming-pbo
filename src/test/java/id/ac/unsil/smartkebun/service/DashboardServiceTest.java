package id.ac.unsil.smartkebun.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import id.ac.unsil.smartkebun.domain.Bedeng;
import id.ac.unsil.smartkebun.domain.KondisiLingkungan;
import id.ac.unsil.smartkebun.domain.enums.Komoditas;
import id.ac.unsil.smartkebun.domain.enums.StatusKondisi;
import id.ac.unsil.smartkebun.domain.rekomendasi.RekomendasiEngine;
import id.ac.unsil.smartkebun.domain.tanaman.Tanaman;
import id.ac.unsil.smartkebun.dto.StatusBedengDto;
import id.ac.unsil.smartkebun.repository.BedengRepository;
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

/** DashboardService: menyusun kartu status bedeng. */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class DashboardServiceTest {

    @Mock BedengRepository bedengRepository;
    @Mock RekomendasiEngine engine;
    @Mock Bedeng bedeng;
    @Mock Tanaman tanaman;
    @Mock KondisiLingkungan kondisi;

    private DashboardService service;

    @BeforeEach
    void siapkan() {
        service = new DashboardService(bedengRepository, engine);
        when(bedengRepository.findAll()).thenReturn(List.of(bedeng));
        when(bedeng.getId()).thenReturn(1L);
        when(bedeng.getNama()).thenReturn("Bedeng A");
        when(bedeng.getLuasM2()).thenReturn(10.0);
        when(bedeng.getTanamanAktif()).thenReturn(Optional.of(tanaman));
        when(tanaman.getKomoditas()).thenReturn(Komoditas.TOMAT);
        when(tanaman.getAmbangKelembapanMin()).thenReturn(55.0);
        when(tanaman.getAmbangKelembapanMaks()).thenReturn(75.0);
    }

    @Test
    void adaKondisiTerakhir_kartuBerisiNilaiDanStatus() {
        when(engine.getKondisiTerakhir(1L)).thenReturn(Optional.of(kondisi));
        when(kondisi.getKelembapanTanah()).thenReturn(62.0);
        when(kondisi.getSuhuUdara()).thenReturn(27.5);
        when(kondisi.isHujan()).thenReturn(false);
        when(kondisi.getWaktu()).thenReturn(LocalDateTime.of(2026, 12, 1, 8, 0));
        when(tanaman.evaluasiKondisi(kondisi)).thenReturn(StatusKondisi.OPTIMAL);
        when(tanaman.hitungKebutuhanAir(kondisi, 10.0)).thenReturn(3.2);

        List<StatusBedengDto> hasil = service.statusSemuaBedeng();

        assertEquals(1, hasil.size());
        StatusBedengDto kartu = hasil.get(0);
        assertEquals("Bedeng A", kartu.nama());
        assertEquals("TOMAT", kartu.tanaman());
        assertEquals("OPTIMAL", kartu.status());
        assertEquals(62.0, kartu.kelembapan(), 0.001);
        assertEquals(3.2, kartu.kebutuhanAirLiter(), 0.001);
        assertEquals(55.0, kartu.kelembapanMin(), 0.001);
        assertEquals(75.0, kartu.kelembapanMaks(), 0.001);
        assertFalse(kartu.hujan());
    }

    @Test
    void belumAdaKondisi_statusBelumAdaData() {
        when(engine.getKondisiTerakhir(1L)).thenReturn(Optional.empty());

        StatusBedengDto kartu = service.statusSemuaBedeng().get(0);

        assertEquals("BELUM_ADA_DATA", kartu.status());
        assertNull(kartu.kelembapan());
        assertNull(kartu.kebutuhanAirLiter());
    }

    @Test
    void bedengTanpaTanamanAktif_dilewati() {
        when(bedeng.getTanamanAktif()).thenReturn(Optional.empty());

        assertTrue(service.statusSemuaBedeng().isEmpty());
    }
}
