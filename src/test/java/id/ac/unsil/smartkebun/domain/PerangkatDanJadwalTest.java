package id.ac.unsil.smartkebun.domain;

import id.ac.unsil.smartkebun.domain.enums.*;
import id.ac.unsil.smartkebun.domain.exception.*;
import id.ac.unsil.smartkebun.domain.jadwal.JadwalPenyiraman;
import id.ac.unsil.smartkebun.domain.jadwal.JadwalPerawatan;
import id.ac.unsil.smartkebun.domain.kontrak.DapatDikendalikan;
import id.ac.unsil.smartkebun.domain.perangkat.*;
import id.ac.unsil.smartkebun.domain.tanaman.Tanaman;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/** Unit test murni (tanpa Spring/DB) untuk aturan domain modul Perangkat IoT & Jadwal (T-05 s.d. T-08). */
class PerangkatDanJadwalTest {
    private static final LocalDateTime T0 = LocalDateTime.of(2026, 11, 30, 8, 0);

    private static class BedengUji extends Bedeng {
        private AktuatorPenyiram aktuatorTerpasang;

        BedengUji(String nama) {
            super(new KebunRumah("Kebun Uji", 100.0), nama, 10.0);
        }

        @Override
        public void pasangPerangkat(PerangkatIoT perangkat) {
            perangkat.pasangKe(this);
            if (perangkat instanceof AktuatorPenyiram a) {
                this.aktuatorTerpasang = a;
            }
        }

        @Override
        public Optional<AktuatorPenyiram> getAktuator() {
            return Optional.ofNullable(aktuatorTerpasang);
        }

        @Override
        public Optional<Tanaman> getTanamanAktif() {
            return Optional.empty();
        }
    }

    private static KondisiLingkungan kondisi(double tanah, double suhu) {
        return new KondisiLingkungan(tanah, suhu, false, T0);
    }

    private static Bedeng buatBedeng(String nama) {
        return new BedengUji(nama);
    }

    @Test
    void pewarisanTigaTingkat() {
        assertSame(Sensor.class, SensorTanah.class.getSuperclass());
        assertSame(PerangkatIoT.class, Sensor.class.getSuperclass());
        assertSame(Sensor.class, SensorSuhu.class.getSuperclass());
        assertTrue(DapatDikendalikan.class.isAssignableFrom(AktuatorPenyiram.class));
    }

    @Test
    void polimorfismeSensorMembacaBesaranBerbeda() {
        List<Sensor> sensors = List.of(new SensorTanah("TNH-1", "Tanah"), new SensorSuhu("SHU-1", "Suhu"));
        KondisiLingkungan k = kondisi(61.5, 29.0);
        assertEquals(61.5, sensors.get(0).baca(k));
        assertEquals(29.0, sensors.get(1).baca(k));
        assertEquals("SENSOR_TANAH", sensors.get(0).getTipe());
        assertEquals("SENSOR_SUHU", sensors.get(1).getTipe());
        assertEquals(JenisBesaran.KELEMBAPAN_TANAH, sensors.get(0).getJenisBesaran());
        assertEquals(JenisBesaran.SUHU_UDARA, sensors.get(1).getJenisBesaran());
    }

    @Test
    void pembacaanValidMemperbaruiTerakhirAktif() {
        SensorTanah s = new SensorTanah("TNH-1", "Tanah");
        PembacaanSensor p = s.buatPembacaan(kondisi(55, 27));
        assertFalse(p.isAnomali());
        assertEquals("%", p.getSatuan());
        assertEquals(T0, s.getTerakhirAktif());
        assertEquals(StatusPerangkat.AKTIF, s.getStatus());
    }

    @Test
    void t05_nilaiDiLuarRentangMenjadiErrorDanMelemparException() {
        SensorTanah s = new SensorTanah("TNH-1", "Tanah");
        NilaiSensorTidakValidException e = assertThrows(NilaiSensorTidakValidException.class,
                () -> s.buatPembacaan(kondisi(150, 27)));
        assertEquals(StatusPerangkat.ERROR, s.getStatus());
        assertEquals(150.0, e.getNilai());
        assertTrue(e.getPembacaanAnomali().isAnomali());
        assertTrue(e instanceof SmartFarmException);

        SensorSuhu t = new SensorSuhu("SHU-1", "Suhu");
        assertThrows(NilaiSensorTidakValidException.class, () -> t.buatPembacaan(kondisi(50, 75)));
        assertThrows(NilaiSensorTidakValidException.class, () -> t.buatPembacaan(kondisi(50, Double.NaN)));
    }

    @Test
    void sensorErrorPulihSetelahBacaanValid() {
        SensorTanah s = new SensorTanah("TNH-1", "Tanah");
        assertThrows(NilaiSensorTidakValidException.class, () -> s.buatPembacaan(kondisi(-5, 27)));
        s.buatPembacaan(kondisi(50, 27));
        assertEquals(StatusPerangkat.AKTIF, s.getStatus());
    }

    @Test
    void t08_aktuatorNyalaDanMati() {
        AktuatorPenyiram a = new AktuatorPenyiram("AKT-1", "Penyiram", 20);
        LogAktuator nyala = a.nyalakan(10, SumberPemicu.REKOMENDASI, T0);
        assertTrue(a.isMenyala());
        assertEquals(AksiAktuator.NYALA, nyala.getAksi());
        assertEquals(200.0, nyala.getEstimasiVolumeLiter());
        assertEquals(10, a.getTargetDurasiMenit());
        assertTrue(a.isDurasiTercapai(T0.plusMinutes(10)));
        assertFalse(a.isDurasiTercapai(T0.plusMinutes(9)));

        LogAktuator mati = a.matikan(SumberPemicu.REKOMENDASI, T0.plusMinutes(10));
        assertFalse(a.isMenyala());
        assertEquals(AksiAktuator.MATI, mati.getAksi());
        assertEquals(10, mati.getDurasiMenit());
        assertEquals(200.0, mati.getEstimasiVolumeLiter());
    }

    @Test
    void aktuatorTidakTersediaBilaErrorOfflineAtauSedangMenyala() {
        AktuatorPenyiram aError = new AktuatorPenyiram("AKT-1", "Penyiram", 20);
        aError.tandaiError();
        assertThrows(AktuatorTidakTersediaException.class, () -> aError.nyalakan(5, SumberPemicu.MANUAL, T0));

        AktuatorPenyiram aOffline = new AktuatorPenyiram("AKT-2", "Penyiram", 20);
        aOffline.tandaiAktif(T0);
        aOffline.periksaKonektivitas(T0.plusMinutes(31));
        assertEquals(StatusPerangkat.OFFLINE, aOffline.getStatus());
        assertThrows(AktuatorTidakTersediaException.class, () -> aOffline.nyalakan(5, SumberPemicu.MANUAL, T0.plusMinutes(31)));

        AktuatorPenyiram aNyala = new AktuatorPenyiram("AKT-3", "Penyiram", 20);
        aNyala.nyalakan(5, SumberPemicu.MANUAL, T0);
        assertThrows(AktuatorTidakTersediaException.class, () -> aNyala.nyalakan(5, SumberPemicu.MANUAL, T0));
        assertThrows(IllegalStateException.class, () -> {
            aNyala.matikan(SumberPemicu.MANUAL, T0);
            aNyala.matikan(SumberPemicu.MANUAL, T0);
        });
    }

    @Test
    void jadwalPenyiramanEksekusiPolimorfik() {
        Bedeng b = buatBedeng("Bedeng A");
        AktuatorPenyiram a = new AktuatorPenyiram("AKT-1", "Penyiram", 20);
        b.pasangPerangkat(a);

        KondisiLingkungan k = kondisi(45.0, 27.0);
        JadwalPerawatan j = new JadwalPenyiraman(b, T0, 65.0, 15);

        assertTrue(j.bolehDijalankan(k, T0));
        j.eksekusi(k, T0);
        assertEquals(StatusJadwal.BERJALAN, j.getStatus());
        assertTrue(a.isMenyala());

        a.matikan(SumberPemicu.OTOMATIS, T0.plusMinutes(15));
        j.tandaiSelesai();
        assertEquals(StatusJadwal.SELESAI, j.getStatus());
        assertFalse(a.isMenyala());
    }

    @Test
    void t07_jadwalSiangHariDitundaKeSoreBilaBukanKritis() {
        Bedeng b = buatBedeng("Bedeng Siang");
        AktuatorPenyiram a = new AktuatorPenyiram("AKT-1", "Penyiram", 20);
        b.pasangPerangkat(a);

        LocalDateTime jamSiang = LocalDateTime.of(2026, 11, 30, 12, 30);
        KondisiLingkungan k = new KondisiLingkungan(50.0, 31.0, false, jamSiang);
        JadwalPenyiraman j = new JadwalPenyiraman(b, jamSiang, 70.0, 15);

        j.eksekusi(k, jamSiang);
        assertEquals(LocalDateTime.of(2026, 11, 30, 16, 30), j.getWaktuRencana());
        assertEquals(StatusJadwal.TERJADWAL, j.getStatus());
        assertFalse(a.isMenyala());
    }

    @Test
    void jadwalDilewatiBilaHujanAtauKelembapanCukup() {
        Bedeng b = buatBedeng("Bedeng B");
        JadwalPenyiraman jHujan = new JadwalPenyiraman(b, T0, 65.0, 10);
        KondisiLingkungan kHujan = new KondisiLingkungan(50.0, 25.0, true, T0);
        jHujan.eksekusi(kHujan, T0);
        assertEquals(StatusJadwal.DILEWATI, jHujan.getStatus());

        JadwalPenyiraman jBasah = new JadwalPenyiraman(b, T0, 65.0, 10);
        jBasah.eksekusi(kondisi(70.0, 26.0), T0);
        assertEquals(StatusJadwal.DILEWATI, jBasah.getStatus());
    }

    @Test
    void t06_offlineDanPelepasanPerangkat() {
        SensorTanah s = new SensorTanah("TNH-1", "Tanah");
        s.buatPembacaan(kondisi(50, 27));
        assertTrue(s.periksaKonektivitas(T0.plusMinutes(30)));
        assertFalse(s.periksaKonektivitas(T0.plusMinutes(31)));
        assertEquals(StatusPerangkat.OFFLINE, s.getStatus());

        s.pasangKe(buatBedeng("B"));
        s.lepasDariBedeng();
        assertEquals(StatusPerangkat.NONAKTIF, s.getStatus());
        assertNull(s.getBedeng());
        s.tandaiAktif(T0);
        assertEquals(StatusPerangkat.NONAKTIF, s.getStatus());
    }

    @Test
    void eksekusiPenyiramanOtomatisMenghasilkanLogSumberOtomatisSekali() {
        Bedeng b = buatBedeng("Bedeng Log");
        AktuatorPenyiram a = new AktuatorPenyiram("AKT-1", "Penyiram", 20);
        b.pasangPerangkat(a);

        JadwalPenyiraman j = new JadwalPenyiraman(b, T0, 65.0, 15);
        j.eksekusi(kondisi(45.0, 27.0), T0);

        Optional<LogAktuator> log = j.ambilLogPenyalaan();
        assertTrue(log.isPresent());
        assertEquals(AksiAktuator.NYALA, log.get().getAksi());
        assertEquals(SumberPemicu.OTOMATIS, log.get().getSumberPemicu());
        assertEquals(T0, log.get().getWaktuEksekusi());
        assertTrue(j.ambilLogPenyalaan().isEmpty(), "log hanya diambil satu kali");
    }

    @Test
    void jamEmpatBelasTepatBukanLagiJamTerlarang() {
        Bedeng b = buatBedeng("Bedeng 14");
        AktuatorPenyiram a = new AktuatorPenyiram("AKT-1", "Penyiram", 20);
        b.pasangPerangkat(a);

        LocalDateTime jam14 = LocalDateTime.of(2026, 11, 30, 14, 0);
        JadwalPenyiraman j = new JadwalPenyiraman(b, jam14, 70.0, 15);
        j.eksekusi(new KondisiLingkungan(50.0, 31.0, false, jam14), jam14);

        assertEquals(StatusJadwal.BERJALAN, j.getStatus());
        assertTrue(a.isMenyala());
    }
}