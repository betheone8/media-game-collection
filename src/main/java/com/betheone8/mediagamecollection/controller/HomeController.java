package com.betheone8.mediagamecollection.controller;

import com.betheone8.mediagamecollection.service.StatsService;
import com.betheone8.mediagamecollection.service.RatingBucket;
import com.betheone8.mediagamecollection.service.YearlyCount;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final StatsService statsService;

    public HomeController(StatsService statsService) {
        this.statsService = statsService;
    }

    @GetMapping("/")
    public String home(Model model) {
        var stats = statsService.getDashboardStats();
        model.addAttribute("stats", stats);
        model.addAttribute(
                "maxRatingBucket",
                stats.ratingBuckets().stream().mapToLong(RatingBucket::count).max().orElse(0)
        );
        model.addAttribute(
                "maxYearly",
                stats.yearlyCompletions().stream().mapToLong(YearlyCount::count).max().orElse(0)
        );
        return "index";
    }
}
