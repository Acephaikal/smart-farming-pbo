package id.ac.unsil.smartkebun.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import id.ac.unsil.smartkebun.domain.Bedeng;
import id.ac.unsil.smartkebun.domain.KondisiLingkungan;
import id.ac.unsil.smartkebun.domain.enums.SumberPemicu;
import id.ac.unsil.smartkebun.domain.enums.StatusJadwal;
import id.ac.unsil.smartkebun.domain.exception.SmartFarmException;
import id.ac.unsil.smartkebun.domain.jadwal.JadwalPenyiraman;
import id.ac.unsil.smartkebun.domain.jadwal.JadwalPerawatan;
import id.ac.unsil.smartkebun.domain.perangkat.AktuatorPenyiram;
import id.ac.unsil.smartkebun.domain.perangkat.LogAktuator;
import id.ac.unsil.smartkebun.domain.perangkat.SimulatorLingkungan;
import id.ac.unsil.smartkebun.dto.JadwalBarisDto;
import id.ac.unsil.smartkebun.repository.BedengRepository;
import id.ac.unsil.smartkebun.repository.JadwalPerawatanRepository;
import id.ac.unsil.smartkebun.repository.PerangkatIoTRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.LocalTime;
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
import org.springframework.transaction.support.TransactionOperations;

/** PenjadwalanService: eksekusi jadwal siram, aturan BR-07/08/09, dan ketahanan terhadap kegagalan satu jadwal. */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PenjadwalanServiceTest {
    private static final LocalDateTime T0 = LocalDateTime.of(2026, 12, 3, 8, 0);

    @Mock JadwalPerawatanRepository jadwalRepository;
    @Mock BedengRepository bedengRepository;
    @Mock PerangkatIoTRepository perangkatRepository;
    @Mock AktuatorService aktuatorService;
    @Mock SimulatorLingkungan simulator;
    @Mock Bedeng bedeng;
    @Mock Bedeng bedeng2;

    private AktuatorPenyiram aktuator;
    private AktuatorPenyiram aktuator2;
    private PenjadwalanService service;

    @BeforeEach
    void siapkan() {
        ZoneId zona = ZoneId.systemDefault();
        Clock clock = Clock.fixed(T0.atZone(zona).toInstant(), zona);
        service = new PenjadwalanService(jadwalRepository, bedengRepository, perangkatRepository,
                aktuatorService, simulator, TransactionOperations.withoutTransaction(), clock);

        aktuator = new AktuatorPenyiram("AKT-1", "Penyiram A", 20);
        aktuator.tandaiAktif(T0);
        aktuator2 = new AktuatorPenyiram("AKT-2", "Penyiram B", 20);
        aktuator2.tandaiAktif(T0);

        when(bedeng.getId()).thenReturn(1L);
        when(bedeng.getNama()).thenReturn("Bedeng A");
        when(bedeng.getAktuator()).thenReturn(Optional.of(aktuator));
        when(bedeng.getTanamanAktif()).thenReturn(Optional.empty());
        when(bedeng2.getId()).thenReturn(2L);
        when(bedeng2.getNama()).thenReturn("Bedeng B");
        when(bedeng2.getAktuator()).thenReturn(Optional.of(aktuator2));
        when(bedeng2.getTanamanAktif()).thenReturn(Optional.empty());

        when(bedengRepository.findById(1L)).thenReturn(Optional.of(bedeng));
        when(perangkatRepository.findByBedeng(bedeng)).thenReturn(List.of(aktuator));
        when(perangkatRepository.findByBedeng(bedeng2)).thenReturn(List.of(aktuator2));
        when(jadwalRepository.save(any(JadwalPerawatan.class))).thenAnswer(i -> i.getArgument(0));
    }

    private void kondisi(Long bedengId, double tanah, double suhu, boolean hujan, LocalDateTime waktu) {
        when(simulator.kondisiTerakhir(bedengId)).thenReturn(Optional.of(new KondisiLingkungan(tanah, suhu, hujan, waktu)));
    }

    // ---------------- tambah / batalkan / daftar ----------------

    @Test
    void tambahJadwal_menyimpanJadwalTerjadwal() {
        JadwalPenyiraman j = service.tambahJadwal(1L, T0.plusMinutes(5), 70, 15);

        assertEquals(StatusJadwal.TERJADWAL, j.getStatus());
        assertEquals(70.0, j.getTargetKelembapan());
        assertEquals(15, j.getDurasiMaksimalMenit());
        verify(jadwalRepository).save(j);
    }

    @Test
    void tambahJadwal_bedengTidakDitemukan_ditolak() {
        when(bedengRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(SmartFarmException.class, () -> service.tambahJadwal(99L, T0, 70, 15));
        verify(jadwalRepository, never()).save(any(JadwalPerawatan.class));
    }

    @Test
    void tambahJadwal_bedengTanpaAktuator_ditolak() {
        when(perangkatRepository.findByBedeng(bedeng)).thenReturn(List.of());

        SmartFarmException e = assertThrows(SmartFarmException.class, () -> service.tambahJadwal(1L, T0, 70, 15));
        assertTrue(e.getMessage().contains("belum memiliki aktuator"));
    }

    @Test
    void batalkan_jadwalTerjadwal_menjadiDibatalkanTanpaMenyentuhAktuator() {
        JadwalPenyiraman j = new JadwalPenyiraman(bedeng, T0, 70, 15);
        when(jadwalRepository.findById(5L)).thenReturn(Optional.of(j));

        service.batalkan(5L);

        assertEquals(StatusJadwal.DIBATALKAN, j.getStatus());
        verify(aktuatorService, never()).matikanOtomatis(any(AktuatorPenyiram.class), any(LocalDateTime.class));
    }

    @Test
    void batalkan_jadwalBerjalan_mematikanAktuator() {
        aktuator.nyalakan(15, SumberPemicu.OTOMATIS, T0);
        JadwalPenyiraman j = new JadwalPenyiraman(bedeng, T0, 70, 15);
        j.setStatus(StatusJadwal.BERJALAN);
        when(jadwalRepository.findById(5L)).thenReturn(Optional.of(j));

        service.batalkan(5L);

        assertEquals(StatusJadwal.DIBATALKAN, j.getStatus());
        verify(aktuatorService).matikanOtomatis(eq(aktuator), any(LocalDateTime.class));
    }

    @Test
    void batalkan_jadwalTidakDitemukan_ditolak() {
        when(jadwalRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(SmartFarmException.class, () -> service.batalkan(404L));
    }

    @Test
    void daftarJadwal_memetakanJadwalPenyiraman() {
        JadwalPenyiraman j = new JadwalPenyiraman(bedeng, T0, 70, 15);
        when(jadwalRepository.findAll()).thenReturn(List.of(j));

        List<JadwalBarisDto> hasil = service.daftarJadwal();

        assertEquals(1, hasil.size());
        assertEquals("Penyiraman", hasil.get(0).jenis());
        assertEquals("Bedeng A", hasil.get(0).namaBedeng());
        assertEquals("TERJADWAL", hasil.get(0).status());
        assertEquals(70.0, hasil.get(0).targetKelembapan());
        assertEquals(15, hasil.get(0).durasiMaksimalMenit());
    }

    // ---------------- periksaJadwal ----------------

    @Test
    void periksaJadwal_jatuhTempo_menyalakanAktuatorDanMencatatLogOtomatis() {
        JadwalPenyiraman j = new JadwalPenyiraman(bedeng, T0, 65, 15);
        when(jadwalRepository.findAll()).thenReturn(List.of(j));
        kondisi(1L, 45, 27, false, T0);

        service.periksaJadwal(T0);

        assertEquals(StatusJadwal.BERJALAN, j.getStatus());
        assertTrue(aktuator.isMenyala());
        ArgumentCaptor<LogAktuator> log = ArgumentCaptor.forClass(LogAktuator.class);
        verify(aktuatorService).simpanLog(log.capture());
        assertEquals(SumberPemicu.OTOMATIS, log.getValue().getSumberPemicu());
        verify(jadwalRepository).save(j);
    }

    @Test
    void periksaJadwal_belumWaktunya_tidakDiproses() {
        JadwalPenyiraman j = new JadwalPenyiraman(bedeng, T0.plusMinutes(30), 65, 15);
        when(jadwalRepository.findAll()).thenReturn(List.of(j));
        kondisi(1L, 45, 27, false, T0);

        service.periksaJadwal(T0);

        assertEquals(StatusJadwal.TERJADWAL, j.getStatus());
        assertFalse(aktuator.isMenyala());
        verify(aktuatorService, never()).simpanLog(any(LogAktuator.class));
    }

    @Test
    void periksaJadwal_belumAdaKondisiDariSimulator_ditundaTanpaUbahStatus() {
        JadwalPenyiraman j = new JadwalPenyiraman(bedeng, T0, 65, 15);
        when(jadwalRepository.findAll()).thenReturn(List.of(j));
        when(simulator.kondisiTerakhir(1L)).thenReturn(Optional.empty());

        service.periksaJadwal(T0);

        assertEquals(StatusJadwal.TERJADWAL, j.getStatus());
        assertFalse(aktuator.isMenyala());
    }

    @Test
    void periksaJadwal_hujan_dilewati_BR06() {
        JadwalPenyiraman j = new JadwalPenyiraman(bedeng, T0, 65, 15);
        when(jadwalRepository.findAll()).thenReturn(List.of(j));
        kondisi(1L, 45, 27, true, T0);

        service.periksaJadwal(T0);

        assertEquals(StatusJadwal.DILEWATI, j.getStatus());
        assertFalse(aktuator.isMenyala());
    }

    @Test
    void periksaJadwal_siangHariBukanKritis_ditundaKe1630_T07() {
        LocalDateTime siang = LocalDateTime.of(2026, 12, 3, 12, 30);
        JadwalPenyiraman j = new JadwalPenyiraman(bedeng, siang, 70, 15);
        when(jadwalRepository.findAll()).thenReturn(List.of(j));
        kondisi(1L, 50, 31, false, siang);

        service.periksaJadwal(siang);

        assertEquals(StatusJadwal.TERJADWAL, j.getStatus());
        assertEquals(LocalDateTime.of(2026, 12, 3, 16, 30), j.getWaktuRencana());
        assertFalse(aktuator.isMenyala());
    }

    @Test
    void periksaJadwal_satuJadwalGagal_jadwalLainTetapDiproses() {
        when(bedeng.getAktuator()).thenReturn(Optional.empty());   // memicu IllegalStateException pada jadwal pertama
        JadwalPenyiraman rusak = new JadwalPenyiraman(bedeng, T0, 65, 15);
        JadwalPenyiraman sehat = new JadwalPenyiraman(bedeng2, T0, 65, 15);
        when(jadwalRepository.findAll()).thenReturn(List.of(rusak, sehat));
        kondisi(1L, 45, 27, false, T0);
        kondisi(2L, 45, 27, false, T0);

        service.periksaJadwal(T0);

        assertEquals(StatusJadwal.TERJADWAL, rusak.getStatus());
        assertEquals(StatusJadwal.BERJALAN, sehat.getStatus());
        assertTrue(aktuator2.isMenyala());
    }

    // ---------------- periksaAktuator ----------------

    private JadwalPenyiraman jadwalBerjalan(double target, int durasi) {
        aktuator.nyalakan(durasi, SumberPemicu.OTOMATIS, T0);
        JadwalPenyiraman j = new JadwalPenyiraman(bedeng, T0, target, durasi);
        j.setStatus(StatusJadwal.BERJALAN);
        when(jadwalRepository.findAll()).thenReturn(List.of(j));
        return j;
    }

    @Test
    void periksaAktuator_targetKelembapanTercapai_aktuatorMatiDanJadwalSelesai_T08() {
        JadwalPenyiraman j = jadwalBerjalan(65, 15);
        kondisi(1L, 70, 27, false, T0.plusMinutes(5));

        service.periksaAktuator(T0.plusMinutes(5));

        assertEquals(StatusJadwal.SELESAI, j.getStatus());
        assertTrue(j.getCatatan().contains("target"));
        verify(aktuatorService).matikanOtomatis(aktuator, T0.plusMinutes(5));
    }

    @Test
    void periksaAktuator_durasiMaksimalHabis_jadwalSelesai() {
        JadwalPenyiraman j = jadwalBerjalan(65, 15);
        kondisi(1L, 50, 27, false, T0.plusMinutes(15));

        service.periksaAktuator(T0.plusMinutes(15));

        assertEquals(StatusJadwal.SELESAI, j.getStatus());
        assertTrue(j.getCatatan().contains("durasi"));
        verify(aktuatorService).matikanOtomatis(aktuator, T0.plusMinutes(15));
    }

    @Test
    void periksaAktuator_belumTercapaiDanDurasiBelumHabis_tetapBerjalan() {
        JadwalPenyiraman j = jadwalBerjalan(65, 15);
        kondisi(1L, 50, 27, false, T0.plusMinutes(5));

        service.periksaAktuator(T0.plusMinutes(5));

        assertEquals(StatusJadwal.BERJALAN, j.getStatus());
        verify(aktuatorService, never()).matikanOtomatis(any(AktuatorPenyiram.class), any(LocalDateTime.class));
    }

    @Test
    void periksaAktuator_aktuatorSudahMati_jadwalDitandaiSelesai() {
        JadwalPenyiraman j = new JadwalPenyiraman(bedeng, T0, 65, 15);
        j.setStatus(StatusJadwal.BERJALAN);                         // aktuator tidak menyala
        when(jadwalRepository.findAll()).thenReturn(List.of(j));

        service.periksaAktuator(T0.plusMinutes(5));

        assertEquals(StatusJadwal.SELESAI, j.getStatus());
        verify(aktuatorService, never()).matikanOtomatis(any(AktuatorPenyiram.class), any(LocalDateTime.class));
    }

    @Test
    void periksaAktuator_selaluMemanggilPemadamanAktuatorYangHabis() {
        when(jadwalRepository.findAll()).thenReturn(List.of());

        service.periksaAktuator(T0);

        verify(aktuatorService).matikanYangHabis(T0);
    }

    // ---------------- BR-08 ----------------

    @Test
    void isJamTerlarang_batasBawahInklusifBatasAtasEksklusif() {
        assertFalse(PenjadwalanService.isJamTerlarang(LocalTime.of(10, 59)));
        assertTrue(PenjadwalanService.isJamTerlarang(LocalTime.of(11, 0)));
        assertTrue(PenjadwalanService.isJamTerlarang(LocalTime.of(13, 59)));
        assertFalse(PenjadwalanService.isJamTerlarang(LocalTime.of(14, 0)));
    }
}
