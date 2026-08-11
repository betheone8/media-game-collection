package com.betheone8.mediagamecollection.controller;

import com.betheone8.mediagamecollection.service.ChronicleService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ChronicleController {

    private final ChronicleService chronicleService;

    public ChronicleController(ChronicleService chronicleService) {
        this.chronicleService = chronicleService;
    }

    @GetMapping("/chronicle")
    public String chronicle(Model model) {
        model.addAttribute("chronicle", chronicleService.getChronicle());
        return "chronicle/index";
    }
}
