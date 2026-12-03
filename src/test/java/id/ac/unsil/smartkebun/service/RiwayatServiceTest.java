package id.ac.unsil.smartkebun.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import id.ac.unsil.smartkebun.domain.Bedeng;
import id.ac.unsil.smartkebun.domain.enums.JenisTindakan;
import id.ac.unsil.smartkebun.domain.enums.Prioritas;
import id.ac.unsil.smartkebun.domain.rekomendasi.Rekomendasi;
import id.ac.unsil.smartkebun.domain.rekomendasi.RiwayatTindakan;
import id.ac.unsil.smartkebun.dto.RiwayatDto;
import id.ac.unsil.smartkebun.repository.RiwayatTindakanRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

/** RiwayatService: mencatat tindakan pengguna dan menampilkan riwayat (UC-12). */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class RiwayatServiceTest {

    private static final LocalDateTime WAKTU = LocalDateTime.of(2026, 12, 1, 8, 0);
    private static final ZoneId ZONA = ZoneId.of("Asia/Jakarta");

    @Mock RiwayatTindakanRepository repository;
    @Mock Bedeng bedeng;

    private RiwayatService service;

    @BeforeEach
    void siapkan() {
        Clock jam = Clock.fixed(WAKTU.atZone(ZONA).toInstant(), ZONA);
        service = new RiwayatService(repository, jam);
        when(bedeng.getNama()).thenReturn("Bedeng D");
        when(repository.save(any(RiwayatTindakan.class))).thenAnswer(i -> i.getArgument(0));
    }

    @Test
    void catat_menyimpanRiwayatDenganWaktuDariJam() {
        Rekomendasi r = new Rekomendasi(bedeng, JenisTindakan.SIRAM, Prioritas.KRITIS, "siram", WAKTU);

        service.catat(r, "Aktuator dinyalakan 2 menit.");

        ArgumentCaptor<RiwayatTindakan> tangkap = ArgumentCaptor.forClass(RiwayatTindakan.class);
        verify(repository).save(tangkap.capture());
        RiwayatTindakan disimpan = tangkap.getValue();
        assertSame(r, disimpan.getRekomendasi());
        assertEquals("Aktuator dinyalakan 2 menit.", disimpan.getKeterangan());
        assertEquals(WAKTU, disimpan.getWaktu());
    }

    @Test
    void daftar_memetakanKeDto() {
        Rekomendasi r = new Rekomendasi(bedeng, JenisTindakan.NAUNGI, Prioritas.TINGGI, "suhu tinggi", WAKTU);
        r.abaikan();
        when(repository.findAllByOrderByWaktuDesc())
                .thenReturn(List.of(new RiwayatTindakan(r, WAKTU, "diabaikan pengguna")));

        List<RiwayatDto> hasil = service.daftar();

        assertEquals(1, hasil.size());
        assertEquals("Bedeng D", hasil.get(0).bedeng());
        assertEquals("NAUNGI", hasil.get(0).jenis());
        assertEquals("DIABAIKAN", hasil.get(0).status());
        assertEquals("diabaikan pengguna", hasil.get(0).keterangan());
    }
}
