package id.ac.unsil.smartkebun.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import id.ac.unsil.smartkebun.domain.exception.AktuatorTidakTersediaException;
import id.ac.unsil.smartkebun.domain.exception.SmartFarmException;
import id.ac.unsil.smartkebun.service.AktuatorService;
import java.time.Clock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/** Pemetaan galat REST kontrol aktuator oleh {@link ApiExceptionHandler}. */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AktuatorApiControllerTest {

    @Mock AktuatorService aktuatorService;

    private MockMvc mvc;

    @BeforeEach
    void siapkan() {
        mvc = MockMvcBuilders.standaloneSetup(new AktuatorApiController(aktuatorService))
                .setControllerAdvice(new ApiExceptionHandler(Clock.systemDefaultZone()))
                .build();
    }

    @Test
    void aktuatorTidakTersedia_menjadiKonflik409() throws Exception {
        when(aktuatorService.nyalakanManual(1L, 10))
                .thenThrow(new AktuatorTidakTersediaException("AKT-1", "status perangkat ERROR."));

        mvc.perform(post("/api/aktuator/1/nyalakan").contentType(MediaType.APPLICATION_JSON).content("{\"durasiMenit\":10}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.kode").value("AKTUATOR_TIDAK_TERSEDIA"));
    }

    @Test
    void bedengTidakDitemukan_menjadiBadRequest400() throws Exception {
        when(aktuatorService.matikanManual(9L))
                .thenThrow(new SmartFarmException("Bedeng dengan ID 9 tidak ditemukan."));

        mvc.perform(post("/api/aktuator/9/matikan"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.kode").value("ATURAN_BISNIS"))
                .andExpect(jsonPath("$.pesan").value("Bedeng dengan ID 9 tidak ditemukan."));
    }

    @Test
    void durasiDiLuarRentang_menjadiBadRequestValidasi() throws Exception {
        mvc.perform(post("/api/aktuator/1/nyalakan").contentType(MediaType.APPLICATION_JSON).content("{\"durasiMenit\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.kode").value("VALIDASI"));
    }

    @Test
    void aktuatorBelumMenyala_menjadiKonflik409() throws Exception {
        when(aktuatorService.matikanManual(1L)).thenThrow(new IllegalStateException("Aktuator AKT-1 tidak sedang menyala."));

        mvc.perform(post("/api/aktuator/1/matikan"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.kode").value("STATUS_TIDAK_VALID"));
    }
}
