package id.ac.unsil.smartkebun.domain.rekomendasi;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import id.ac.unsil.smartkebun.domain.Bedeng;
import id.ac.unsil.smartkebun.domain.KondisiLingkungan;
import id.ac.unsil.smartkebun.domain.enums.JenisBesaran;
import id.ac.unsil.smartkebun.domain.enums.JenisTindakan;
import id.ac.unsil.smartkebun.domain.enums.Prioritas;
import id.ac.unsil.smartkebun.domain.enums.StatusPerangkat;
import id.ac.unsil.smartkebun.domain.perangkat.Sensor;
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

/** BR-01, BR-02, BR-14: sensor ERROR atau OFFLINE menghasilkan CEK_PERANGKAT. */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AturanSensorTest {

    @Mock Bedeng bedeng;
    @Mock Sensor sensor;
    @Mock KondisiLingkungan kondisi;

    private final AturanSensor aturan = new AturanSensor();

    @BeforeEach
    void siapkan() {
        when(bedeng.getNama()).thenReturn("Bedeng B");
        when(bedeng.getSensor(any(JenisBesaran.class))).thenReturn(Optional.of(sensor));
        when(sensor.getTipe()).thenReturn("SENSOR_TANAH");
        when(kondisi.getWaktu()).thenReturn(LocalDateTime.of(2026, 12, 1, 8, 0));
    }

    @Test
    void sensorError_cekPerangkatPrioritasTinggi() {
        when(sensor.getStatus()).thenReturn(StatusPerangkat.ERROR);

        List<Rekomendasi> hasil = aturan.evaluasi(bedeng, kondisi);

        assertEquals(1, hasil.size());
        assertEquals(JenisTindakan.CEK_PERANGKAT, hasil.get(0).getJenisTindakan());
        assertEquals(Prioritas.TINGGI, hasil.get(0).getPrioritas());
        assertTrue(hasil.get(0).getAlasan().contains("ERROR"));
    }

    @Test
    void sensorOffline_cekPerangkat() {
        when(sensor.getStatus()).thenReturn(StatusPerangkat.OFFLINE);

        List<Rekomendasi> hasil = aturan.evaluasi(bedeng, kondisi);

        assertEquals(1, hasil.size());
        assertTrue(hasil.get(0).getAlasan().contains("OFFLINE"));
    }

    @Test
    void sensorAktif_tidakAdaRekomendasi() {
        when(sensor.getStatus()).thenReturn(StatusPerangkat.AKTIF);

        assertTrue(aturan.evaluasi(bedeng, kondisi).isEmpty());
    }

    @Test
    void tidakAdaSensorTerpasang_tidakAdaRekomendasi() {
        when(bedeng.getSensor(any(JenisBesaran.class))).thenReturn(Optional.empty());

        assertTrue(aturan.evaluasi(bedeng, kondisi).isEmpty());
    }
}
