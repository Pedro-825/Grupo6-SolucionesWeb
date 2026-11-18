package com.upn.mantenia.Controlador;

import com.upn.mantenia.DTO.DashboardResumenDTO;
import com.upn.mantenia.Servicio.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/resumen")
    public DashboardResumenDTO resumen() {
        return dashboardService.resumen();
    }
}
