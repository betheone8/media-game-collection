package com.betheone8.mediagamecollection.controller;

import com.betheone8.mediagamecollection.domain.CollectionItem;
import com.betheone8.mediagamecollection.domain.CollectionStatus;
import com.betheone8.mediagamecollection.domain.MediaType;
import com.betheone8.mediagamecollection.service.CollectionItemService;
import com.betheone8.mediagamecollection.web.form.CollectionItemForm;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/items")
public class CollectionItemController {

    private final CollectionItemService service;

    public CollectionItemController(CollectionItemService service) {
        this.service = service;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("items", service.findAll());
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

    private static void prepareForm(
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
    }
}
