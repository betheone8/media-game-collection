package com.betheone8.mediagamecollection.controller;

import com.betheone8.mediagamecollection.service.JourneyService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class JourneyController {

    private final JourneyService journeyService;

    public JourneyController(JourneyService journeyService) {
        this.journeyService = journeyService;
    }

    @GetMapping("/journeys")
    public String journeys(Model model) {
        model.addAttribute("journeys", journeyService.getDashboard());
        return "journeys/index";
    }
}
