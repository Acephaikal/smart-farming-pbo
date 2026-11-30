package id.ac.unsil.smartkebun.domain.jadwal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import id.ac.unsil.smartkebun.domain.Bedeng;
import id.ac.unsil.smartkebun.domain.KondisiLingkungan;
import id.ac.unsil.smartkebun.domain.enums.StatusJadwal;
import id.ac.unsil.smartkebun.domain.tanaman.Tanaman;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

/** BR-12 pada jadwal pemupukan: tanah kering membuat jadwal DILEWATI, tanah lembap SELESAI. */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class JadwalPemupukanTest {

    private static final LocalDateTime RENCANA = LocalDateTime.of(2026, 12, 1, 8, 0);

    @Mock Bedeng bedeng;
    @Mock Tanaman tanaman;
    @Mock KondisiLingkungan kondisi;

    private JadwalPemupukan jadwal;

    @BeforeEach
    void siapkan() {
        when(bedeng.getTanamanAktif()).thenReturn(Optional.of(tanaman));
        when(tanaman.getAmbangKelembapanMin()).thenReturn(55.0);
        jadwal = new JadwalPemupukan(bedeng, RENCANA, "NPK", 30.0);
    }

    @Test
    void tanahKering_jadwalDilewati() {
        when(kondisi.getKelembapanTanah()).thenReturn(40.0);

        jadwal.eksekusi(kondisi, RENCANA);

        assertEquals(StatusJadwal.DILEWATI, jadwal.getStatus());
        assertFalse(jadwal.bolehDijalankan(kondisi, RENCANA));
    }

    @Test
    void tanahLembap_jadwalSelesai() {
        when(kondisi.getKelembapanTanah()).thenReturn(65.0);

        assertTrue(jadwal.bolehDijalankan(kondisi, RENCANA));
        jadwal.eksekusi(kondisi, RENCANA);

        assertEquals(StatusJadwal.SELESAI, jadwal.getStatus());
    }

    @Test
    void belumWaktunya_statusTidakBerubah() {
        when(kondisi.getKelembapanTanah()).thenReturn(65.0);

        jadwal.eksekusi(kondisi, RENCANA.minusHours(2));

        assertEquals(StatusJadwal.TERJADWAL, jadwal.getStatus());
    }
}
