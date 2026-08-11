package com.betheone8.mediagamecollection.controller;

import com.betheone8.mediagamecollection.service.AnnualReviewService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AnnualReviewController {

    private final AnnualReviewService annualReviewService;

    public AnnualReviewController(AnnualReviewService annualReviewService) {
        this.annualReviewService = annualReviewService;
    }

    @GetMapping("/review")
    public String review(@RequestParam(required = false) Integer year, Model model) {
        model.addAttribute("review", annualReviewService.getReview(year));
        return "review/index";
    }
}
