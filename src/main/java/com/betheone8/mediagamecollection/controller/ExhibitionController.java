package com.betheone8.mediagamecollection.controller;

import com.betheone8.mediagamecollection.service.ExhibitionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class ExhibitionController {

    private final ExhibitionService exhibitionService;

    public ExhibitionController(ExhibitionService exhibitionService) {
        this.exhibitionService = exhibitionService;
    }

    @GetMapping("/exhibitions")
    public String hall(Model model) {
        model.addAttribute("hall", exhibitionService.getHall());
        return "exhibitions/index";
    }

    @GetMapping("/exhibitions/{tagId}")
    public String exhibition(@PathVariable Long tagId, Model model) {
        model.addAttribute("exhibition", exhibitionService.getExhibition(tagId));
        return "exhibitions/detail";
    }
}
