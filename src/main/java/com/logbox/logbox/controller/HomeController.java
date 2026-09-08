package com.logbox.logbox.controller;

import com.logbox.logbox.service.game.GameService;
import com.logbox.logbox.service.review.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/")
@RequiredArgsConstructor
public class HomeController {
    private final GameService gameService;
    private final ReviewService reviewService;

    @GetMapping
    public String home(Model model) {
        model.addAttribute("recommendedGames", gameService.getRecommendedGames(3));
        model.addAttribute("popularGames", gameService.getPopularGames(3));

        // Recent reviews section only makes sense for a logged-in user
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isLoggedIn = auth != null && auth.isAuthenticated()
                && !"anonymousUser".equals(auth.getPrincipal());

        model.addAttribute("isLoggedIn", isLoggedIn);
        if (isLoggedIn) {
            model.addAttribute("recentReviews", reviewService.getRecentReviewsForCurrentUser(5));
        }

        return "home";
    }
}
