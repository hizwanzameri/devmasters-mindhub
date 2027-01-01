package com.example.mindhub.controller;

import com.example.mindhub.model.LearningModule;
import com.example.mindhub.model.Page;
import com.example.mindhub.service.ModuleService;

import jakarta.validation.Valid;

import java.io.IOException;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// UC012: Manage Learning Modules (admin)
@Controller
public class ManageModuleController {
    private static final int PAGE_SIZE = 4;
    private static final long MAX_IMAGE_SIZE = 5 * 1024 * 1024;
    private static final List<String> IMAGE_TYPES = List.of("image/png", "image/jpeg");

    private final ModuleService moduleService;

    public ManageModuleController(ModuleService moduleService) {
        this.moduleService = moduleService;
    }

    @GetMapping("/admin/modules")
    public String showModules(
            @RequestParam(name = "category", defaultValue = "") String category,
            @RequestParam(name = "status", defaultValue = "") String status,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "deleteId", required = false) Integer deleteId,
            Model model) {

        model.addAttribute("category", category);
        model.addAttribute("status", status);
        model.addAttribute("page", Page.of(moduleService.getModules(category, status), page, PAGE_SIZE));

        // Shows the delete confirmation on top of the list
        if (deleteId != null) {
            model.addAttribute("moduleToDelete", moduleService.getModule(deleteId));
        }

        return "admin-module-list";
    }

    @GetMapping("/admin/modules/form")
    public String showModuleForm(
            @RequestParam(name = "id", required = false) Integer id,
            Model model) {

        LearningModule module = id == null ? new LearningModule() : moduleService.getModule(id);

        if (module == null) {
            return "redirect:/admin/modules";
        }

        model.addAttribute("module", module);
        return "admin-module-form";
    }

    @PostMapping("/admin/modules/form")
    public String processModuleForm(
            @Valid @ModelAttribute("module") LearningModule module,
            BindingResult bindingResult,
            @RequestParam("imageFile") MultipartFile imageFile,
            RedirectAttributes redirectAttributes) throws IOException {

        if (!imageFile.isEmpty()) {
            if (!IMAGE_TYPES.contains(imageFile.getContentType())
                    || imageFile.getSize() > MAX_IMAGE_SIZE) {
                bindingResult.rejectValue(
                        "image",
                        "image.invalid",
                        "Upload a PNG or JPG image of up to 5 MB.");
            } else {
                module.setImage(imageFile.getBytes());
                module.setImageType(imageFile.getContentType());
            }
        }

        if (bindingResult.hasErrors()) {
            return "admin-module-form";
        }

        if (module.getId() == 0) {
            moduleService.add(module);
            redirectAttributes.addFlashAttribute("message", "Module added.");
            return "redirect:/admin/modules";
        }

        LearningModule existing = moduleService.getModule(module.getId());

        if (existing == null) {
            redirectAttributes.addFlashAttribute("message", "This module no longer exists.");
            return "redirect:/admin/modules";
        }

        moduleService.update(existing, module);
        redirectAttributes.addFlashAttribute("message", "Module updated.");
        return "redirect:/admin/modules";
    }

    @PostMapping("/admin/modules/delete")
    public String deleteModule(
            @RequestParam("id") int id,
            RedirectAttributes redirectAttributes) {

        redirectAttributes.addFlashAttribute("message",
                moduleService.delete(id) ? "Module deleted." : "This module no longer exists.");
        return "redirect:/admin/modules";
    }
}
