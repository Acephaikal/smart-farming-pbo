package id.ac.unsil.smartkebun.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import id.ac.unsil.smartkebun.domain.Bedeng;
import id.ac.unsil.smartkebun.domain.KondisiLingkungan;
import id.ac.unsil.smartkebun.domain.enums.StatusPerangkat;
import id.ac.unsil.smartkebun.domain.perangkat.PembacaanSensor;
import id.ac.unsil.smartkebun.domain.perangkat.Sensor;
import id.ac.unsil.smartkebun.domain.perangkat.SensorSuhu;
import id.ac.unsil.smartkebun.domain.perangkat.SensorTanah;
import id.ac.unsil.smartkebun.domain.perangkat.SimulatorLingkungan;
import id.ac.unsil.smartkebun.domain.rekomendasi.RekomendasiEngine;
import id.ac.unsil.smartkebun.repository.BedengRepository;
import id.ac.unsil.smartkebun.repository.PembacaanSensorRepository;
import id.ac.unsil.smartkebun.repository.PerangkatIoTRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.transaction.support.TransactionOperations;

/** SimulasiSensorService: siklus simulasi, validasi nilai (BR-01), sensor offline (BR-02), dan NFR-03. */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class SimulasiSensorServiceTest {
    private static final LocalDateTime T0 = LocalDateTime.of(2026, 12, 3, 8, 0);

    @Mock SimulatorLingkungan simulator;
    @Mock BedengRepository bedengRepository;
    @Mock PerangkatIoTRepository perangkatRepository;
    @Mock PembacaanSensorRepository pembacaanRepository;
    @Mock RekomendasiEngine rekomendasiEngine;
    @Mock Bedeng bedeng;
    @Mock Bedeng bedeng2;

    private SimulasiSensorService service;

    @BeforeEach
    void siapkan() {
        ZoneId zona = ZoneId.systemDefault();
        Clock clock = Clock.fixed(T0.atZone(zona).toInstant(), zona);
        service = new SimulasiSensorService(simulator, bedengRepository, perangkatRepository,
                pembacaanRepository, rekomendasiEngine, TransactionOperations.withoutTransaction(), clock);
        when(bedeng.getNama()).thenReturn("Bedeng A");
        when(bedeng2.getNama()).thenReturn("Bedeng B");
    }

    private KondisiLingkungan kondisi(double tanah, double suhu) {
        return new KondisiLingkungan(tanah, suhu, false, T0);
    }

    @Test
    void prosesBedeng_semuaNilaiValid_menyimpanPembacaanDanMengevaluasiRekomendasi() {
        KondisiLingkungan k = kondisi(60, 27);
        SensorTanah tanah = new SensorTanah("TNH-1");
        SensorSuhu suhu = new SensorSuhu("SHU-1");
        when(simulator.bangkitkan(bedeng, T0)).thenReturn(k);
        when(perangkatRepository.findByBedeng(bedeng)).thenReturn(List.of(tanah, suhu));

        boolean valid = service.prosesBedeng(bedeng, T0);

        assertTrue(valid);
        verify(pembacaanRepository, times(2)).save(any(PembacaanSensor.class));
        verify(rekomendasiEngine).evaluasiBedeng(bedeng, k);
        assertEquals(StatusPerangkat.AKTIF, tanah.getStatus());
    }

    @Test
    void prosesBedeng_nilaiDiLuarRentang_sensorErrorAnomaliTersimpanDanRekomendasiDilewati_T05() {
        KondisiLingkungan k = kondisi(150, 27);                     // kelembapan 150 % tidak mungkin
        SensorTanah tanah = new SensorTanah("TNH-1");
        SensorSuhu suhu = new SensorSuhu("SHU-1");
        when(simulator.bangkitkan(bedeng, T0)).thenReturn(k);
        when(perangkatRepository.findByBedeng(bedeng)).thenReturn(List.of(tanah, suhu));

        boolean valid = service.prosesBedeng(bedeng, T0);

        assertFalse(valid);
        assertEquals(StatusPerangkat.ERROR, tanah.getStatus());
        assertEquals(StatusPerangkat.AKTIF, suhu.getStatus());
        verify(pembacaanRepository, times(2)).save(any(PembacaanSensor.class)); // 1 anomali + 1 suhu valid
        verify(rekomendasiEngine, never()).evaluasiBedeng(any(Bedeng.class), any(KondisiLingkungan.class));
    }

    @Test
    void prosesBedeng_satuSensorGagalMembaca_sensorLainTetapDibaca_NFR03() {
        KondisiLingkungan k = kondisi(60, 27);
        Sensor rusak = mock(Sensor.class);
        when(rusak.buatPembacaan(any(KondisiLingkungan.class))).thenThrow(new IllegalStateException("perangkat rusak"));
        SensorSuhu suhu = new SensorSuhu("SHU-1");
        when(simulator.bangkitkan(bedeng, T0)).thenReturn(k);
        when(perangkatRepository.findByBedeng(bedeng)).thenReturn(List.of(rusak, suhu));

        boolean valid = assertDoesNotThrow(() -> service.prosesBedeng(bedeng, T0));

        assertFalse(valid);
        verify(pembacaanRepository, times(1)).save(any(PembacaanSensor.class)); // hanya sensor suhu yang tersimpan
        verify(rekomendasiEngine, never()).evaluasiBedeng(any(Bedeng.class), any(KondisiLingkungan.class));
    }

    @Test
    void prosesBedeng_evaluasiRekomendasiGagal_tidakMelemparKeScheduler() {
        KondisiLingkungan k = kondisi(60, 27);
        when(simulator.bangkitkan(bedeng, T0)).thenReturn(k);
        when(perangkatRepository.findByBedeng(bedeng)).thenReturn(List.of(new SensorTanah("TNH-1")));
        when(rekomendasiEngine.evaluasiBedeng(bedeng, k)).thenThrow(new RuntimeException("engine error"));

        assertTrue(assertDoesNotThrow(() -> service.prosesBedeng(bedeng, T0)));
        verify(pembacaanRepository).save(any(PembacaanSensor.class));
    }

    @Test
    void jalankanSiklus_satuBedengGagal_bedengLainTetapDiproses_NFR03() {
        KondisiLingkungan k = kondisi(60, 27);
        when(bedengRepository.findAll()).thenReturn(List.of(bedeng, bedeng2));
        when(simulator.bangkitkan(eq(bedeng), any(LocalDateTime.class))).thenThrow(new RuntimeException("simulator error"));
        when(simulator.bangkitkan(eq(bedeng2), any(LocalDateTime.class))).thenReturn(k);

        assertDoesNotThrow(() -> service.jalankanSiklus(T0));

        verify(simulator).bangkitkan(bedeng2, T0);
        verify(rekomendasiEngine).evaluasiBedeng(bedeng2, k);
        verify(rekomendasiEngine, never()).evaluasiBedeng(eq(bedeng), any(KondisiLingkungan.class));
    }

    @Test
    void jalankanSiklus_gagalMemuatDaftarBedeng_tidakMelemparException() {
        when(bedengRepository.findAll()).thenThrow(new RuntimeException("database mati"));

        assertDoesNotThrow(() -> service.jalankanSiklus(T0));
        verify(simulator, never()).bangkitkan(any(Bedeng.class), any(LocalDateTime.class));
    }

    @Test
    void tandaiSensorOffline_tanpaDataLebihDari30Menit_menjadiOffline_T06() {
        SensorTanah lama = new SensorTanah("TNH-1");
        SensorSuhu baru = new SensorSuhu("SHU-1");
        lama.tandaiAktif(T0);
        baru.tandaiAktif(T0.plusMinutes(20));

        int jumlah = service.tandaiSensorOffline(List.of(lama, baru), T0.plusMinutes(31));

        assertEquals(1, jumlah);
        assertEquals(StatusPerangkat.OFFLINE, lama.getStatus());
        assertEquals(StatusPerangkat.AKTIF, baru.getStatus());
    }

    @Test
    void tandaiSensorOffline_tepat30Menit_belumOffline() {
        SensorTanah s = new SensorTanah("TNH-1");
        s.tandaiAktif(T0);

        assertEquals(0, service.tandaiSensorOffline(List.of(s), T0.plusMinutes(30)));
        assertEquals(StatusPerangkat.AKTIF, s.getStatus());
    }

    @Test
    void bersihkanPembacaanLama_menghapusDataLebihTuaDari24Jam() {
        service.bersihkanPembacaanLama();

        verify(pembacaanRepository).deleteByWaktuBacaBefore(T0.minusHours(24));
    }
}
