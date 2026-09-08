package com.logbox.logbox.controller;

import com.logbox.logbox.service.game.GameService;
import com.logbox.logbox.service.review.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/games")
@RequiredArgsConstructor
public class GamePageController {
    private final GameService gameService;
    private final ReviewService reviewService;

    @GetMapping("/{id}")
    public String gameDetail(@PathVariable Long id, Model model) {
        model.addAttribute("game", gameService.getGameById(id));

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isLoggedIn = auth != null && auth.isAuthenticated()
                && !"anonymousUser".equals(auth.getPrincipal());
        model.addAttribute("isLoggedIn", isLoggedIn);

        String currentUsername = isLoggedIn ? auth.getName() : null;

        if (isLoggedIn) {
            reviewService.getUserReviewForGame(currentUsername, id)
                    .ifPresent(review -> model.addAttribute("userReview", review));
        }

        model.addAttribute("otherReviews", reviewService.getRecentReviewsForGame(id, currentUsername, 5));

        return "game-detail";
    }
}
