package id.ac.unsil.smartkebun.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import id.ac.unsil.smartkebun.dto.StatusBedengDto;
import id.ac.unsil.smartkebun.service.DashboardService;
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
import org.springframework.web.servlet.view.InternalResourceViewResolver;

/** Halaman dashboard, halaman riwayat, dan data status bedeng. */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class DashboardControllerTest {

    @Mock DashboardService dashboardService;

    private MockMvc mvc;

    @BeforeEach
    void siapkan() {
        mvc = MockMvcBuilders.standaloneSetup(new DashboardController(dashboardService))
                .setViewResolvers(new InternalResourceViewResolver("/WEB-INF/templates/", ".html"))
                .build();
    }

    @Test
    void halamanUtama_menampilkanDashboard() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("dashboard"));
    }

    @Test
    void halamanRiwayat_menampilkanRiwayat() throws Exception {
        mvc.perform(get("/riwayat"))
                .andExpect(status().isOk())
                .andExpect(view().name("riwayat"));
    }

    @Test
    void apiDashboard_mengembalikanKartuBedeng() throws Exception {
        when(dashboardService.statusSemuaBedeng()).thenReturn(List.of(new StatusBedengDto(
                1L, "Bedeng A", "TOMAT", 62.0, 27.5, false, "OPTIMAL", 3.2, 55.0, 75.0, "2026-12-01T08:00")));

        mvc.perform(get("/api/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nama").value("Bedeng A"))
                .andExpect(jsonPath("$[0].status").value("OPTIMAL"))
                .andExpect(jsonPath("$[0].kelembapanMaks").value(75.0));
    }
}
