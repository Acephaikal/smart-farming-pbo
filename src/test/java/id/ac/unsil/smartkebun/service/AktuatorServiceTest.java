package id.ac.unsil.smartkebun.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import id.ac.unsil.smartkebun.domain.Bedeng;
import id.ac.unsil.smartkebun.domain.enums.AksiAktuator;
import id.ac.unsil.smartkebun.domain.enums.SumberPemicu;
import id.ac.unsil.smartkebun.domain.exception.AktuatorTidakTersediaException;
import id.ac.unsil.smartkebun.domain.exception.SmartFarmException;
import id.ac.unsil.smartkebun.domain.perangkat.AktuatorPenyiram;
import id.ac.unsil.smartkebun.domain.perangkat.LogAktuator;
import id.ac.unsil.smartkebun.domain.perangkat.SimulatorLingkungan;
import id.ac.unsil.smartkebun.dto.LogBarisDto;
import id.ac.unsil.smartkebun.repository.BedengRepository;
import id.ac.unsil.smartkebun.repository.LogAktuatorRepository;
import id.ac.unsil.smartkebun.repository.PembacaanSensorRepository;
import id.ac.unsil.smartkebun.repository.PerangkatIoTRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

/** AktuatorService: kontrol manual, pemadaman otomatis, dan pencatatan log (FR-07, BR-07). */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AktuatorServiceTest {
    private static final LocalDateTime T0 = LocalDateTime.of(2026, 12, 3, 8, 0);

    @Mock PerangkatIoTRepository perangkatRepository;
    @Mock BedengRepository bedengRepository;
    @Mock LogAktuatorRepository logAktuatorRepository;
    @Mock PembacaanSensorRepository pembacaanRepository;
    @Mock SimulatorLingkungan simulator;
    @Mock Bedeng bedeng;

    private AktuatorPenyiram aktuator;
    private AktuatorService service;

    @BeforeEach
    void siapkan() {
        ZoneId zona = ZoneId.systemDefault();
        Clock clock = Clock.fixed(T0.atZone(zona).toInstant(), zona);
        service = new AktuatorService(perangkatRepository, bedengRepository, logAktuatorRepository,
                pembacaanRepository, simulator, clock);

        aktuator = new AktuatorPenyiram("AKT-1", "Penyiram A", 20);
        aktuator.pasangKe(bedeng);
        aktuator.tandaiAktif(T0);

        when(bedeng.getId()).thenReturn(1L);
        when(bedeng.getNama()).thenReturn("Bedeng A");
        when(bedengRepository.findById(1L)).thenReturn(Optional.of(bedeng));
        when(perangkatRepository.findByBedeng(bedeng)).thenReturn(List.of(aktuator));
        when(logAktuatorRepository.save(any(LogAktuator.class))).thenAnswer(i -> i.getArgument(0));
    }

    @Test
    void nyalakanManual_menyalakanAktuatorDanMenyimpanLogManual() {
        LogAktuator log = service.nyalakanManual(1L, 10);

        assertTrue(aktuator.isMenyala());
        assertEquals(AksiAktuator.NYALA, log.getAksi());
        assertEquals(SumberPemicu.MANUAL, log.getSumberPemicu());
        assertEquals(10, log.getDurasiMenit());
        verify(logAktuatorRepository).save(log);
    }

    @Test
    void nyalakanManual_bedengTidakDitemukan_melemparSmartFarmException() {
        when(bedengRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(SmartFarmException.class, () -> service.nyalakanManual(99L, 10));
        verify(logAktuatorRepository, never()).save(any(LogAktuator.class));
    }

    @Test
    void nyalakanManual_bedengTanpaAktuator_melemparSmartFarmException() {
        when(perangkatRepository.findByBedeng(bedeng)).thenReturn(List.of());

        SmartFarmException e = assertThrows(SmartFarmException.class, () -> service.nyalakanManual(1L, 10));
        assertTrue(e.getMessage().contains("belum memiliki aktuator"));
    }

    @Test
    void nyalakanManual_aktuatorError_melemparAktuatorTidakTersedia() {
        aktuator.tandaiError();

        assertThrows(AktuatorTidakTersediaException.class, () -> service.nyalakanManual(1L, 10));
        assertFalse(aktuator.isMenyala());
        verify(logAktuatorRepository, never()).save(any(LogAktuator.class));
    }

    @Test
    void nyalakanManual_saatSudahMenyala_ditolak() {
        service.nyalakanManual(1L, 10);

        assertThrows(AktuatorTidakTersediaException.class, () -> service.nyalakanManual(1L, 5));
    }

    @Test
    void matikanManual_mematikanAktuatorDanMenyimpanLogMati() {
        service.nyalakanManual(1L, 10);

        LogAktuator log = service.matikanManual(1L);

        assertFalse(aktuator.isMenyala());
        assertEquals(AksiAktuator.MATI, log.getAksi());
        assertEquals(SumberPemicu.MANUAL, log.getSumberPemicu());
    }

    @Test
    void matikanYangHabis_hanyaMematikanAktuatorYangDurasinyaTercapai_dengansumberOtomatis() {
        AktuatorPenyiram belumHabis = new AktuatorPenyiram("AKT-2", "Penyiram B", 20);
        belumHabis.tandaiAktif(T0);
        aktuator.nyalakan(10, SumberPemicu.MANUAL, T0);            // habis pada T0 + 10 menit
        belumHabis.nyalakan(30, SumberPemicu.MANUAL, T0);          // habis pada T0 + 30 menit
        when(perangkatRepository.findAll()).thenReturn(List.of(aktuator, belumHabis));

        int jumlah = service.matikanYangHabis(T0.plusMinutes(10));

        assertEquals(1, jumlah);
        assertFalse(aktuator.isMenyala());
        assertTrue(belumHabis.isMenyala());
        ArgumentCaptor<LogAktuator> tertangkap = ArgumentCaptor.forClass(LogAktuator.class);
        verify(logAktuatorRepository).save(tertangkap.capture());
        assertEquals(SumberPemicu.OTOMATIS, tertangkap.getValue().getSumberPemicu());
        assertEquals(AksiAktuator.MATI, tertangkap.getValue().getAksi());
    }

    @Test
    void matikanYangHabis_tanpaAktuatorMenyala_mengembalikanNol() {
        when(perangkatRepository.findAll()).thenReturn(List.of(aktuator));

        assertEquals(0, service.matikanYangHabis(T0.plusHours(1)));
        verify(logAktuatorRepository, never()).save(any(LogAktuator.class));
    }

    @Test
    void logTerbaru_memetakanLogKeBarisDanMenghormatiBatas() {
        LogAktuator nyala = aktuator.nyalakan(10, SumberPemicu.OTOMATIS, T0);
        LogAktuator mati = aktuator.matikan(SumberPemicu.OTOMATIS, T0.plusMinutes(10));
        when(logAktuatorRepository.findTop20ByOrderByWaktuEksekusiDesc()).thenReturn(List.of(mati, nyala));

        List<LogBarisDto> semua = service.logTerbaru(20);
        List<LogBarisDto> satu = service.logTerbaru(1);

        assertEquals(2, semua.size());
        assertEquals("Bedeng A", semua.get(0).namaBedeng());
        assertEquals("AKT-1", semua.get(0).kodeAktuator());
        assertEquals("MATI", semua.get(0).aksi());
        assertEquals("OTOMATIS", semua.get(0).sumber());
        assertEquals(1, satu.size());
    }
}
