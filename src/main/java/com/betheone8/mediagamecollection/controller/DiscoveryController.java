package com.betheone8.mediagamecollection.controller;

import com.betheone8.mediagamecollection.service.DiscoveryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class DiscoveryController {

    private final DiscoveryService discoveryService;

    public DiscoveryController(DiscoveryService discoveryService) {
        this.discoveryService = discoveryService;
    }

    @GetMapping("/discover")
    public String discover(@RequestParam(required = false) Integer seed, Model model) {
        model.addAttribute("discovery", discoveryService.getDiscovery(seed));
        return "discover/index";
    }
}
