package com.healthtrack.controller;

import com.healthtrack.service.MedecinService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/")
public class HomeController {

    private final MedecinService medecinService;

    public HomeController(MedecinService medecinService) {
        this.medecinService = medecinService;
    }

    @GetMapping
    public String index(Model model) {
        var medecins = medecinService.getMedecinsValides();
        model.addAttribute("medecins", medecins.stream().limit(6).toList());
        return "home/index";
    }
}
