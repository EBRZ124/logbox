package com.logbox.logbox.news;

import com.logbox.logbox.storage.InvalidImageException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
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
import java.util.Map;
import java.util.NoSuchElementException;

/** Writing, editing and deleting articles. /admin/** is ADMIN-only in SecurityConfiguration, and the service checks again. */
@Controller
@RequestMapping("/admin/news")
@RequiredArgsConstructor
public class AdminArticleController {

    private final ArticleService articleService;

    @GetMapping("/new")
    public String newArticleForm(Model model) {
        fillForm(model, null, ArticleFormRequest.empty(), Map.of());
        return "admin/article-form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") ArticleFormRequest form,
                         BindingResult binding,
                         @RequestParam(value = "image", required = false) MultipartFile image,
                         Authentication authentication,
                         Model model, RedirectAttributes redirect) {
        Map<String, String> errors = fieldErrors(binding);

        if (errors.isEmpty()) {
            try {
                Long id = articleService.createArticle(authentication.getName(), form, image);
                redirect.addFlashAttribute("flashMessage", "Article published.");
                return "redirect:/news/" + id;
            } catch (InvalidImageException e) {
                errors.put("image", e.getMessage());
            }
        }
        fillForm(model, null, form, errors);
        return "admin/article-form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        try {
            ArticleEditView article = articleService.getForEdit(id);
            fillForm(model, article, new ArticleFormRequest(article.title(), article.content()), Map.of());
        } catch (NoSuchElementException e) {
            return "redirect:/news";
        }
        return "admin/article-form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("form") ArticleFormRequest form,
                         BindingResult binding,
                         @RequestParam(value = "image", required = false) MultipartFile image,
                         Model model, RedirectAttributes redirect) {
        Map<String, String> errors = fieldErrors(binding);

        try {
            if (errors.isEmpty()) {
                try {
                    articleService.updateArticle(id, form, image);
                    redirect.addFlashAttribute("flashMessage", "Article updated.");
                    return "redirect:/news/" + id;
                } catch (InvalidImageException e) {
                    errors.put("image", e.getMessage());
                }
            }
            fillForm(model, articleService.getForEdit(id), form, errors);
            return "admin/article-form";
        } catch (NoSuchElementException e) {
            return "redirect:/news";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            articleService.deleteArticle(id);
            redirect.addFlashAttribute("flashMessage", "Article deleted.");
        } catch (NoSuchElementException e) {
            // already gone
        }
        return "redirect:/news";
    }

    /** article is null on the "new" form and set when editing. */
    private void fillForm(Model model, ArticleEditView article, ArticleFormRequest form, Map<String, String> errors) {
        model.addAttribute("editing", article != null);
        model.addAttribute("article", article);
        model.addAttribute("form", form);
        model.addAttribute("errors", errors);
    }

    private Map<String, String> fieldErrors(BindingResult binding) {
        Map<String, String> errors = new HashMap<>();
        binding.getFieldErrors().forEach(e -> errors.putIfAbsent(e.getField(), e.getDefaultMessage()));
        return errors;
    }
}
