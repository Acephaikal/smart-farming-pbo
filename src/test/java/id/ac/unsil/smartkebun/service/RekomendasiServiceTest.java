package id.ac.unsil.smartkebun.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import id.ac.unsil.smartkebun.domain.Bedeng;
import id.ac.unsil.smartkebun.domain.KondisiLingkungan;
import id.ac.unsil.smartkebun.domain.enums.JenisTindakan;
import id.ac.unsil.smartkebun.domain.enums.Prioritas;
import id.ac.unsil.smartkebun.domain.enums.StatusRekomendasi;
import id.ac.unsil.smartkebun.domain.exception.AktuatorTidakTersediaException;
import id.ac.unsil.smartkebun.domain.exception.RekomendasiTidakDitemukanException;
import id.ac.unsil.smartkebun.domain.exception.SmartFarmException;
import id.ac.unsil.smartkebun.domain.perangkat.AktuatorPenyiram;
import id.ac.unsil.smartkebun.domain.perangkat.SimulatorLingkungan;
import id.ac.unsil.smartkebun.domain.rekomendasi.Rekomendasi;
import id.ac.unsil.smartkebun.domain.rekomendasi.RekomendasiEngine;
import id.ac.unsil.smartkebun.dto.RekomendasiDto;
import id.ac.unsil.smartkebun.repository.BedengRepository;
import id.ac.unsil.smartkebun.repository.RekomendasiRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

/** Perilaku RekomendasiService: terapkan, abaikan, buat untuk bedeng, dan daftar baru. */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class RekomendasiServiceTest {

    private static final LocalDateTime WAKTU = LocalDateTime.of(2026, 12, 1, 8, 0);
    private static final ZoneId ZONA = ZoneId.of("Asia/Jakarta");

    @Mock RekomendasiEngine engine;
    @Mock RekomendasiRepository rekomendasiRepository;
    @Mock BedengRepository bedengRepository;
    @Mock RiwayatService riwayatService;
    @Mock SimulatorLingkungan simulator;
    @Mock Bedeng bedeng;
    @Mock AktuatorPenyiram aktuator;
    @Mock KondisiLingkungan kondisi;

    private RekomendasiService service;

    @BeforeEach
    void siapkan() {
        Clock jam = Clock.fixed(WAKTU.atZone(ZONA).toInstant(), ZONA);
        service = new RekomendasiService(engine, rekomendasiRepository, bedengRepository,
                riwayatService, simulator, jam);
        when(bedeng.getId()).thenReturn(1L);
        when(bedeng.getNama()).thenReturn("Bedeng B");
        when(rekomendasiRepository.save(any(Rekomendasi.class))).thenAnswer(i -> i.getArgument(0));
    }

    private Rekomendasi siram(double volume) {
        return new Rekomendasi(bedeng, JenisTindakan.SIRAM, Prioritas.TINGGI, "siram", WAKTU, volume);
    }

    @Test
    void terapkanSiram_menyalakanAktuatorDanMencatatRiwayat() {
        Rekomendasi r = siram(5.0);
        when(rekomendasiRepository.findById(10L)).thenReturn(Optional.of(r));
        when(bedeng.getAktuator()).thenReturn(Optional.of(aktuator));
        when(aktuator.hitungDurasiMenit(5.0)).thenReturn(2);

        service.terapkan(10L);

        verify(aktuator).nyalakan(2);
        assertEquals(StatusRekomendasi.DITERAPKAN, r.getStatus());
        verify(riwayatService).catat(eq(r), contains("2 menit"));
    }

    @Test
    void terapkanBukanSiram_tidakMenyalakanAktuator() {
        Rekomendasi r = new Rekomendasi(bedeng, JenisTindakan.PUPUK, Prioritas.SEDANG, "pupuk", WAKTU);
        when(rekomendasiRepository.findById(11L)).thenReturn(Optional.of(r));

        service.terapkan(11L);

        verify(aktuator, never()).nyalakan(anyInt());
        assertEquals(StatusRekomendasi.DITERAPKAN, r.getStatus());
    }

    @Test
    void terapkanSiramTanpaAktuator_melemparExceptionDanStatusTetapBaru() {
        Rekomendasi r = siram(5.0);
        when(rekomendasiRepository.findById(10L)).thenReturn(Optional.of(r));
        when(bedeng.getAktuator()).thenReturn(Optional.empty());

        assertThrows(AktuatorTidakTersediaException.class, () -> service.terapkan(10L));

        assertEquals(StatusRekomendasi.BARU, r.getStatus());
        verify(riwayatService, never()).catat(any(Rekomendasi.class), anyString());
    }

    @Test
    void terapkanYangSudahDiproses_tidakMelakukanApaApa() {
        Rekomendasi r = siram(5.0);
        r.terapkan();
        when(rekomendasiRepository.findById(10L)).thenReturn(Optional.of(r));

        service.terapkan(10L);

        verify(aktuator, never()).nyalakan(anyInt());
        verify(rekomendasiRepository, never()).save(any(Rekomendasi.class));
        verify(riwayatService, never()).catat(any(Rekomendasi.class), anyString());
    }

    @Test
    void terapkanIdTidakAda_melemparRekomendasiTidakDitemukan() {
        when(rekomendasiRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RekomendasiTidakDitemukanException.class, () -> service.terapkan(99L));
    }

    @Test
    void abaikan_mengubahStatusDanMencatatRiwayat() {
        Rekomendasi r = siram(5.0);
        when(rekomendasiRepository.findById(10L)).thenReturn(Optional.of(r));

        service.abaikan(10L);

        assertEquals(StatusRekomendasi.DIABAIKAN, r.getStatus());
        verify(riwayatService).catat(eq(r), contains("diabaikan"));
    }

    @Test
    void buatUntukBedeng_memakaiKondisiTerakhirBilaAda() {
        Rekomendasi r = siram(5.0);
        when(bedengRepository.findById(1L)).thenReturn(Optional.of(bedeng));
        when(engine.getKondisiTerakhir(1L)).thenReturn(Optional.of(kondisi));
        when(engine.evaluasiBedeng(bedeng, kondisi)).thenReturn(List.of(r));

        List<Rekomendasi> hasil = service.buatUntukBedeng(1L);

        assertEquals(1, hasil.size());
        verify(simulator, never()).bangkitkan(any(Bedeng.class), any(LocalDateTime.class));
    }

    @Test
    void buatUntukBedeng_tanpaKondisiTerakhirMemintaSimulator() {
        when(bedengRepository.findById(1L)).thenReturn(Optional.of(bedeng));
        when(engine.getKondisiTerakhir(1L)).thenReturn(Optional.empty());
        when(simulator.bangkitkan(eq(bedeng), any(LocalDateTime.class))).thenReturn(kondisi);
        when(engine.evaluasiBedeng(bedeng, kondisi)).thenReturn(List.of());

        service.buatUntukBedeng(1L);

        verify(engine).evaluasiBedeng(bedeng, kondisi);
    }

    @Test
    void buatUntukBedengTidakAda_melemparSmartFarmException() {
        when(bedengRepository.findById(5L)).thenReturn(Optional.empty());

        assertThrows(SmartFarmException.class, () -> service.buatUntukBedeng(5L));
    }

    @Test
    void daftarBaru_prioritasTertinggiDiAtas() {
        Rekomendasi rendah = new Rekomendasi(bedeng, JenisTindakan.PUPUK, Prioritas.RENDAH, "a", WAKTU);
        Rekomendasi kritis = new Rekomendasi(bedeng, JenisTindakan.SIRAM, Prioritas.KRITIS, "b", WAKTU);
        when(rekomendasiRepository.findByStatusOrderByDibuatPadaDesc(StatusRekomendasi.BARU))
                .thenReturn(List.of(rendah, kritis));

        List<RekomendasiDto> hasil = service.daftarBaru();

        assertEquals(2, hasil.size());
        assertEquals("KRITIS", hasil.get(0).prioritas());
        assertEquals("RENDAH", hasil.get(1).prioritas());
    }
}
