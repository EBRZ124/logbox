package com.logbox.logbox.controller;

import com.logbox.logbox.dto.review.ReviewEditRequest;
import com.logbox.logbox.dto.review.ReviewEditView;
import com.logbox.logbox.service.game.GameService;
import com.logbox.logbox.service.review.OwnReviewService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/** Edit and delete for the logged-in user's own reviews. The ownership check lives in OwnReviewService. */
@Controller
@RequiredArgsConstructor
public class OwnReviewController {

    private final OwnReviewService ownReviewService;
    private final GameService gameService;

    @GetMapping("/reviews/{id}/edit")
    public String editForm(@PathVariable Long id,
                           @RequestParam(value = "from", required = false) String from,
                           Authentication authentication, Model model) {
        ReviewEditView review = ownReviewService.getOwnReview(id, authentication.getName());
        fillForm(model, review,
                new ReviewEditRequest(review.dateFinished(), review.rating(), review.reviewText()), Map.of(), from);
        return "review-form";
    }

    @PostMapping("/reviews/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("form") ReviewEditRequest form,
                         BindingResult binding,
                         @RequestParam(value = "from", required = false) String from,
                         Authentication authentication,
                         Model model, RedirectAttributes redirect) {
        ReviewEditView review = ownReviewService.getOwnReview(id, authentication.getName());

        Map<String, String> errors = new HashMap<>();
        binding.getFieldErrors().forEach(e -> errors.putIfAbsent(e.getField(), e.getDefaultMessage()));

        if (!errors.isEmpty()) {
            fillForm(model, review, form, errors, from);
            return "review-form";
        }

        ownReviewService.updateOwnReview(id, authentication.getName(), form);
        redirect.addFlashAttribute("flashMessage", "Review updated.");
        return redirectAfter(from, review.gameId());
    }

    @PostMapping("/reviews/{id}/delete")
    public String delete(@PathVariable Long id,
                         @RequestParam(value = "from", required = false) String from,
                         Authentication authentication, RedirectAttributes redirect) {
        Long gameId = ownReviewService.deleteOwnReview(id, authentication.getName());
        redirect.addFlashAttribute("flashMessage", "Review deleted.");
        return redirectAfter(from, gameId);
    }

    /** Back to the profile if the user came from there, otherwise to the game page. Only "profile" is accepted. */
    private static String redirectAfter(String from, Long gameId) {
        return "profile".equals(from) ? "redirect:/profile" : "redirect:/games/" + gameId;
    }

    private void fillForm(Model model, ReviewEditView review, ReviewEditRequest form,
                          Map<String, String> errors, String from) {
        model.addAttribute("game", gameService.getGameById(review.gameId()));
        model.addAttribute("form", form);
        model.addAttribute("errors", errors);
        model.addAttribute("today", LocalDate.now());
        model.addAttribute("editing", true);
        model.addAttribute("reviewId", review.id());
        model.addAttribute("from", "profile".equals(from) ? "profile" : null);
    }
}
