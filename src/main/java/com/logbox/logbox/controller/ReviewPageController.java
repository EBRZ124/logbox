package com.logbox.logbox.controller;

import com.logbox.logbox.dto.review.ReviewRequestDTO;
import com.logbox.logbox.service.game.GameService;
import com.logbox.logbox.service.review.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/reviews")
@RequiredArgsConstructor
public class ReviewPageController {
    private final GameService gameService;
    private final ReviewService reviewService;

    @GetMapping("/new")
    public String newReviewForm(@RequestParam Long gameId, Model model) {
        return showForm(gameId, null, Map.of(), model);
    }

    @PostMapping
    public String createReview(@Valid @ModelAttribute ReviewRequestDTO request,
                               BindingResult result,
                               Authentication auth,
                               Model model) {
        if (request == null || request.gameId() == null) {
            return "redirect:/";
        }

        if (result.hasErrors()) {
            Map<String, String> errors = new HashMap<>();
            result.getFieldErrors().forEach(e -> errors.putIfAbsent(
                    e.getField(), e.isBindingFailure() ? "Invalid value." : e.getDefaultMessage()));
            return showForm(request.gameId(), request, errors, model);
        }

        reviewService.createReview(auth.getName(), request);
        return "redirect:/games/" + request.gameId();
    }

    private String showForm(Long gameId, ReviewRequestDTO form, Map<String, String> errors, Model model) {
        model.addAttribute("game", gameService.getGameById(gameId));
        model.addAttribute("today", LocalDate.now());
        model.addAttribute("form", form);
        model.addAttribute("errors", errors);
        return "review-form";
    }
}