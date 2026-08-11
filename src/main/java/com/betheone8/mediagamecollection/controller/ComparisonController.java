package com.betheone8.mediagamecollection.controller;

import com.betheone8.mediagamecollection.service.ComparisonService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ComparisonController {

    private final ComparisonService comparisonService;

    public ComparisonController(ComparisonService comparisonService) {
        this.comparisonService = comparisonService;
    }

    @GetMapping("/compare")
    public String compare(
            @RequestParam(required = false) Long leftId,
            @RequestParam(required = false) Long rightId,
            Model model
    ) {
        model.addAttribute("comparison", comparisonService.compare(leftId, rightId));
        return "compare/index";
    }
}
