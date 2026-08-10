package com.betheone8.mediagamecollection.controller;

import com.betheone8.mediagamecollection.metadata.MetadataLookupException;
import com.betheone8.mediagamecollection.metadata.OpenLibraryMetadataService;
import com.betheone8.mediagamecollection.metadata.TvMazeMetadataService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/metadata")
public class MetadataController {

    private final OpenLibraryMetadataService metadataService;
    private final TvMazeMetadataService tvMazeMetadataService;

    public MetadataController(OpenLibraryMetadataService metadataService, TvMazeMetadataService tvMazeMetadataService) {
        this.metadataService = metadataService;
        this.tvMazeMetadataService = tvMazeMetadataService;
    }

    @GetMapping
    public String index() {
        return "metadata/index";
    }

    @GetMapping("/books")
    public String searchBooks(@RequestParam(required = false) String query, Model model) {
        model.addAttribute("query", query);
        if (query == null || query.isBlank()) {
            model.addAttribute("suggestions", java.util.List.of());
            return "metadata/books";
        }
        try {
            model.addAttribute("suggestions", metadataService.searchBooks(query));
        } catch (IllegalArgumentException | MetadataLookupException exception) {
            model.addAttribute("suggestions", java.util.List.of());
            model.addAttribute("lookupError", exception.getMessage());
        }
        return "metadata/books";
    }

    @GetMapping("/series")
    public String searchSeries(@RequestParam(required = false) String query, Model model) {
        model.addAttribute("query", query);
        if (query == null || query.isBlank()) {
            model.addAttribute("suggestions", java.util.List.of());
            return "metadata/series";
        }
        try {
            model.addAttribute("suggestions", tvMazeMetadataService.searchSeries(query));
        } catch (IllegalArgumentException | MetadataLookupException exception) {
            model.addAttribute("suggestions", java.util.List.of());
            model.addAttribute("lookupError", exception.getMessage());
        }
        return "metadata/series";
    }
}
