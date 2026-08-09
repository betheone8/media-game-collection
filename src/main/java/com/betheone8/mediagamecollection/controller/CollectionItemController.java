package com.betheone8.mediagamecollection.controller;

import com.betheone8.mediagamecollection.domain.CollectionItem;
import com.betheone8.mediagamecollection.domain.CollectionStatus;
import com.betheone8.mediagamecollection.domain.MediaType;
import com.betheone8.mediagamecollection.service.CollectionItemService;
import com.betheone8.mediagamecollection.service.TagService;
import com.betheone8.mediagamecollection.web.form.CollectionItemForm;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.stream.IntStream;

@Controller
@RequestMapping("/items")
public class CollectionItemController {

    private final CollectionItemService service;
    private final TagService tagService;

    public CollectionItemController(CollectionItemService service, TagService tagService) {
        this.service = service;
        this.tagService = tagService;
    }

    @GetMapping
    public String list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) MediaType mediaType,
            @RequestParam(required = false) CollectionStatus collectionStatus,
            @RequestParam(required = false) Long tagId,
            @RequestParam(defaultValue = "updatedAtDesc") String sort,
            @RequestParam(defaultValue = "0") int page,
            Model model
    ) {
        Page<CollectionItem> result = service.search(keyword, mediaType, collectionStatus, tagId, sort, page);
        model.addAttribute("items", result.getContent());
        model.addAttribute("page", result);
        model.addAttribute("pageNumbers", pageNumbers(result.getTotalPages(), result.getNumber()));
        model.addAttribute("keyword", keyword);
        model.addAttribute("mediaType", mediaType);
        model.addAttribute("collectionStatus", collectionStatus);
        model.addAttribute("tagId", tagId);
        model.addAttribute("sort", sort);
        model.addAttribute("mediaTypes", MediaType.values());
        model.addAttribute("collectionStatuses", CollectionStatus.values());
        model.addAttribute("allTags", tagService.findAll());
        return "items/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        prepareForm(model, new CollectionItemForm(), "新增收藏", "/items");
        return "items/form";
    }

    @PostMapping
    public String create(
            @Valid @ModelAttribute("itemForm") CollectionItemForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            prepareForm(model, form, "新增收藏", "/items");
            return "items/form";
        }
        CollectionItem created = service.create(form);
        redirectAttributes.addFlashAttribute("successMessage", "收藏条目已新增");
        return "redirect:/items/" + created.getId();
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("item", service.getById(id));
        return "items/detail";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        prepareForm(model, service.getForm(id), "编辑收藏", "/items/" + id);
        return "items/form";
    }

    @PostMapping("/{id}")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute("itemForm") CollectionItemForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            prepareForm(model, form, "编辑收藏", "/items/" + id);
            return "items/form";
        }
        service.update(id, form);
        redirectAttributes.addFlashAttribute("successMessage", "收藏条目已更新");
        return "redirect:/items/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        service.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", "收藏条目已删除");
        return "redirect:/items";
    }

    @PostMapping("/{id}/logs")
    public String addExperienceLog(
            @PathVariable Long id,
            @RequestParam("content") String content,
            RedirectAttributes redirectAttributes
    ) {
        if (content == null || content.isBlank()) {
            redirectAttributes.addFlashAttribute("errorMessage", "请填写记录内容");
            return "redirect:/items/" + id;
        }
        service.addExperienceLog(id, content);
        redirectAttributes.addFlashAttribute("successMessage", "体验记录已添加");
        return "redirect:/items/" + id;
    }

    @PostMapping("/{id}/logs/{logId}/delete")
    public String deleteExperienceLog(
            @PathVariable Long id,
            @PathVariable Long logId,
            RedirectAttributes redirectAttributes
    ) {
        service.deleteExperienceLog(id, logId);
        redirectAttributes.addFlashAttribute("successMessage", "体验记录已删除");
        return "redirect:/items/" + id;
    }

    private void prepareForm(
            Model model,
            CollectionItemForm form,
            String pageTitle,
            String formAction
    ) {
        model.addAttribute("itemForm", form);
        model.addAttribute("mediaTypes", MediaType.values());
        model.addAttribute("collectionStatuses", CollectionStatus.values());
        model.addAttribute("pageTitle", pageTitle);
        model.addAttribute("formAction", formAction);
        model.addAttribute("allTags", tagService.findAll());
    }

    private static List<Integer> pageNumbers(int totalPages, int currentPage) {
        if (totalPages <= 0) {
            return List.of(0);
        }
        if (totalPages <= 9) {
            return IntStream.range(0, totalPages).boxed().toList();
        }
        int start = Math.max(0, currentPage - 4);
        int end = Math.min(totalPages, start + 9);
        start = Math.max(0, end - 9);
        return IntStream.range(start, end).boxed().toList();
    }
}
