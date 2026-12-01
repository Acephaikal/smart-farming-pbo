package id.ac.unsil.smartkebun.controller;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import id.ac.unsil.smartkebun.domain.exception.SmartFarmException;
import id.ac.unsil.smartkebun.dto.RekomendasiDto;
import id.ac.unsil.smartkebun.dto.RiwayatDto;
import id.ac.unsil.smartkebun.service.RekomendasiService;
import id.ac.unsil.smartkebun.service.RiwayatService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/** Endpoint JSON rekomendasi diuji dengan MockMvc tanpa menyalakan seluruh aplikasi. */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class RekomendasiControllerTest {

    @Mock RekomendasiService rekomendasiService;
    @Mock RiwayatService riwayatService;

    private MockMvc mvc;

    @BeforeEach
    void siapkan() {
        mvc = MockMvcBuilders
                .standaloneSetup(new RekomendasiController(rekomendasiService, riwayatService))
                .build();
    }

    @Test
    void daftarBaru_mengembalikanJson() throws Exception {
        when(rekomendasiService.daftarBaru()).thenReturn(List.of(new RekomendasiDto(
                1L, 1L, "Bedeng D", "SIRAM", "KRITIS", "BARU", "Siram segera", 6.8, "2026-12-01T08:00")));

        mvc.perform(get("/api/rekomendasi"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].jenis").value("SIRAM"))
                .andExpect(jsonPath("$[0].prioritas").value("KRITIS"))
                .andExpect(jsonPath("$[0].volumeLiter").value(6.8));
    }

    @Test
    void riwayat_mengembalikanJson() throws Exception {
        when(riwayatService.daftar()).thenReturn(List.of(new RiwayatDto(
                1L, "2026-12-01T08:00", "Bedeng D", "SIRAM", "KRITIS", "DITERAPKAN",
                "Siram segera", "Aktuator dinyalakan 2 menit.")));

        mvc.perform(get("/api/rekomendasi/riwayat"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("DITERAPKAN"))
                .andExpect(jsonPath("$[0].keterangan").value("Aktuator dinyalakan 2 menit."));
    }

    @Test
    void terapkan_memanggilServiceDanMengembalikanStatus() throws Exception {
        mvc.perform(post("/api/rekomendasi/5/terapkan"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DITERAPKAN"));

        verify(rekomendasiService).terapkan(5L);
    }

    @Test
    void abaikan_memanggilServiceDanMengembalikanStatus() throws Exception {
        mvc.perform(post("/api/rekomendasi/5/abaikan"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DIABAIKAN"));

        verify(rekomendasiService).abaikan(5L);
    }

    @Test
    void buatUntukBedeng_mengembalikanJumlahRekomendasi() throws Exception {
        when(rekomendasiService.buatUntukBedeng(1L)).thenReturn(List.of());

        mvc.perform(post("/api/rekomendasi/bedeng/1/buat"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dibuat").value(0));
    }

    @Test
    void kesalahanDomain_dikembalikanSebagaiPesanBadRequest() throws Exception {
        doThrow(new SmartFarmException("Aktuator tidak tersedia")).when(rekomendasiService).terapkan(5L);

        mvc.perform(post("/api/rekomendasi/5/terapkan"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.pesan").value("Aktuator tidak tersedia"));
    }
}
