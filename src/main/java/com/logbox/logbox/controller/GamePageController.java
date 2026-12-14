package com.logbox.logbox.controller;

import com.logbox.logbox.service.game.GameService;
import com.logbox.logbox.service.review.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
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
    public String gameDetail(@PathVariable Long id, Model model, Authentication auth) {
        model.addAttribute("game", gameService.getGameById(id));

        boolean loggedIn = auth != null && auth.isAuthenticated()
                && !(auth instanceof AnonymousAuthenticationToken);
        if (loggedIn) {
            model.addAttribute("userReviews", reviewService.getUserReviewsForGame(auth.getName(), id));
        }

        model.addAttribute("recentReviews", reviewService.getRecentReviewsForGame(id, null, 5));
        return "game-detail";
    }
}
