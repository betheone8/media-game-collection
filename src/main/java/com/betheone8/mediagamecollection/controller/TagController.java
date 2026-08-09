package com.betheone8.mediagamecollection.controller;

import com.betheone8.mediagamecollection.service.TagService;
import com.betheone8.mediagamecollection.web.form.TagForm;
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
@RequestMapping("/tags")
public class TagController {

    private final TagService tagService;

    public TagController(TagService tagService) {
        this.tagService = tagService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("tags", tagService.findAll());
        return "tags/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        prepareForm(model, new TagForm(), "新建标签", "/tags");
        return "tags/form";
    }

    @PostMapping
    public String create(
            @Valid @ModelAttribute("tagForm") TagForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (tagService.nameExists(form.getName(), null)) {
            bindingResult.rejectValue("name", "duplicate", "标签名称已存在");
        }
        if (bindingResult.hasErrors()) {
            prepareForm(model, form, "新建标签", "/tags");
            return "tags/form";
        }
        tagService.create(form.getName());
        redirectAttributes.addFlashAttribute("successMessage", "标签已创建");
        return "redirect:/tags";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        TagForm form = new TagForm();
        form.setName(tagService.getById(id).getName());
        prepareForm(model, form, "编辑标签", "/tags/" + id);
        return "tags/form";
    }

    @PostMapping("/{id}")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute("tagForm") TagForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (tagService.nameExists(form.getName(), id)) {
            bindingResult.rejectValue("name", "duplicate", "标签名称已存在");
        }
        if (bindingResult.hasErrors()) {
            prepareForm(model, form, "编辑标签", "/tags/" + id);
            return "tags/form";
        }
        tagService.update(id, form.getName());
        redirectAttributes.addFlashAttribute("successMessage", "标签已更新");
        return "redirect:/tags";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        tagService.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", "标签已删除");
        return "redirect:/tags";
    }

    private static void prepareForm(Model model, TagForm form, String pageTitle, String formAction) {
        model.addAttribute("tagForm", form);
        model.addAttribute("pageTitle", pageTitle);
        model.addAttribute("formAction", formAction);
    }
}
