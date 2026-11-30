package id.ac.unsil.smartkebun.controller;

import id.ac.unsil.smartkebun.dto.StatusBedengDto;
import id.ac.unsil.smartkebun.service.DashboardService;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

/** Milik 120. Halaman dashboard dan riwayat (Thymeleaf) serta data status bedeng (JSON). */
@Controller
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/")
    public String dashboard() {
        return "dashboard";
    }

    @GetMapping("/riwayat")
    public String riwayat() {
        return "riwayat";
    }

    @GetMapping("/api/dashboard")
    @ResponseBody
    public List<StatusBedengDto> statusBedeng() {
        return dashboardService.statusSemuaBedeng();
    }
}
