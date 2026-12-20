package com.example.rewang.controller;

import com.example.rewang.service.AdminDashboardService;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private static final Locale ID = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter PENDEK = DateTimeFormatter.ofPattern("d MMM yyyy", ID);
    private static final DateTimeFormatter PANJANG = DateTimeFormatter.ofPattern("d MMMM yyyy", ID);

    private final AdminDashboardService adminDashboardService;

    public DashboardController(AdminDashboardService adminDashboardService) {
        this.adminDashboardService = adminDashboardService;
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard(Model model) {
        LocalDate hariIni = LocalDate.now();
        model.addAttribute("tanggalPendek", hariIni.format(PENDEK));
        model.addAttribute("tanggalPanjang", hariIni.format(PANJANG));
        model.addAttribute("d", adminDashboardService.ringkasan());
        return "admin/dashboard";
    }

    @GetMapping("/petugas/dashboard")
    public String petugasDashboard() {
        return "petugas/dashboard";
    }

    @GetMapping("/petugas/assistant")
    public String petugasAssistant() {
        return "petugas/assistant";
    }
}
