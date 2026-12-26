package com.logbox.logbox.admin;

import com.logbox.logbox.storage.InvalidImageException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@Controller
@RequestMapping("/admin/games")
@RequiredArgsConstructor
public class AdminGameController {

    private final AdminGameService adminGameService;

    @GetMapping("/new")
    public String newGameForm(Model model) {
        fillForm(model, false, null, GameFormRequest.empty(), Map.of());
        return "admin/game-form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") GameFormRequest form,
                         BindingResult binding,
                         @RequestParam(value = "cover", required = false) MultipartFile cover,
                         @RequestParam(value = "banner", required = false) MultipartFile banner,
                         @RequestParam(value = "screenshots", required = false) List<MultipartFile> screenshots,
                         Model model, RedirectAttributes redirect) {
        Map<String, String> errors = fieldErrors(binding);
        if (errors.isEmpty()) {
            try {
                Long id = adminGameService.createGame(form, cover, banner, screenshots);
                redirect.addFlashAttribute("flashMessage", "Game added.");
                return "redirect:/games/" + id;
            } catch (InvalidImageException e) {
                errors.put("general", e.getMessage());
            }
        }
        fillForm(model, false, null, form, errors);
        return "admin/game-form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        try {
            fillForm(model, true, adminGameService.getForEdit(id), adminGameService.getFormFor(id), Map.of());
        } catch (NoSuchElementException e) {
            return "redirect:/browse";
        }
        return "admin/game-form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("form") GameFormRequest form,
                         BindingResult binding,
                         @RequestParam(value = "cover", required = false) MultipartFile cover,
                         @RequestParam(value = "banner", required = false) MultipartFile banner,
                         @RequestParam(value = "removeScreenshotIds", required = false) List<Long> removeScreenshotIds,
                         @RequestParam(value = "newScreenshots", required = false) List<MultipartFile> newScreenshots,
                         Model model, RedirectAttributes redirect) {
        Map<String, String> errors = fieldErrors(binding);
        if (errors.isEmpty()) {
            try {
                adminGameService.updateGame(id, form, cover, banner, removeScreenshotIds, newScreenshots);
                redirect.addFlashAttribute("flashMessage", "Game updated.");
                return "redirect:/games/" + id;
            } catch (InvalidImageException e) {
                errors.put("general", e.getMessage());
            } catch (NoSuchElementException e) {
                return "redirect:/browse";
            }
        }
        fillForm(model, true, adminGameService.getForEdit(id), form, errors);
        return "admin/game-form";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            adminGameService.deleteGame(id);
            redirect.addFlashAttribute("flashMessage", "Game deleted.");
        } catch (NoSuchElementException e) {
            // already gone, nothing to do
        }
        return "redirect:/browse";
    }

    private void fillForm(Model model, boolean editing, GameEditView game, GameFormRequest form, Map<String, String> errors) {
        model.addAttribute("editing", editing);
        model.addAttribute("game", game);
        model.addAttribute("form", form);
        model.addAttribute("errors", errors);
    }

    private Map<String, String> fieldErrors(BindingResult binding) {
        Map<String, String> errors = new HashMap<>();
        binding.getFieldErrors().forEach(e -> errors.putIfAbsent(e.getField(), e.getDefaultMessage()));
        return errors;
    }
}
