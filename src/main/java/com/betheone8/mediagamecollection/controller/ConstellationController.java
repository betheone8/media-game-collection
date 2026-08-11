package com.betheone8.mediagamecollection.controller;

import com.betheone8.mediagamecollection.service.ConstellationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ConstellationController {

    private final ConstellationService constellationService;

    public ConstellationController(ConstellationService constellationService) {
        this.constellationService = constellationService;
    }

    @GetMapping("/constellation")
    public String constellation(Model model) {
        model.addAttribute("constellation", constellationService.getConstellation());
        return "constellation/index";
    }
}
