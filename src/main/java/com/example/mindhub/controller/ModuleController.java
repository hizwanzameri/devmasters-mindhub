package com.example.mindhub.controller;

import com.example.mindhub.model.LearningModule;
import com.example.mindhub.model.Page;
import com.example.mindhub.service.ModuleService;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

// UC003: Access Learning Modules (student)
@Controller
public class ModuleController {
    private static final int PAGE_SIZE = 4;

    private final ModuleService moduleService;

    public ModuleController(ModuleService moduleService) {
        this.moduleService = moduleService;
    }

    @GetMapping("/modules")
    public String showModules(
            @RequestParam(name = "page", defaultValue = "1") int page,
            Model model) {

        model.addAttribute("page", Page.of(moduleService.getActiveModules(), page, PAGE_SIZE));
        return "module-list";
    }

    @GetMapping("/modules/view")
    public String showModule(@RequestParam("id") int id, Model model) {
        LearningModule module = moduleService.getModule(id);

        if (module == null || !module.isActive()) {
            return "redirect:/modules";
        }

        model.addAttribute("module", module);
        return "module-view";
    }

    @GetMapping("/modules/quiz")
    public String showQuiz(@RequestParam("id") int id, Model model) {
        LearningModule module = moduleService.getModule(id);

        if (module == null || !module.isActive()) {
            return "redirect:/modules";
        }

        model.addAttribute("module", module);
        model.addAttribute("reflections", moduleService.getReflections());
        return "module-quiz";
    }

    @GetMapping("/modules/image")
    public ResponseEntity<byte[]> showImage(@RequestParam("id") int id) {
        LearningModule module = moduleService.getModule(id);

        if (module == null || !module.isImageUploaded()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(module.getImageType()))
                .body(module.getImage());
    }
}
