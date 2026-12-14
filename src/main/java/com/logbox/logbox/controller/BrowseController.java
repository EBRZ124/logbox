package com.logbox.logbox.controller;

import com.logbox.logbox.dto.game.GameSummaryDTO;
import com.logbox.logbox.service.game.GameService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ThreadLocalRandom;

@Controller
@RequestMapping("/browse")
@RequiredArgsConstructor
public class BrowseController {
    private final GameService gameService;

    @GetMapping
    public String browse(@RequestParam(required = false) String q, Model model) {
        String query = q == null ? "" : q.trim();
        model.addAttribute("q", query);

        if (!query.isEmpty()) {
            model.addAttribute("results", gameService.searchGames(query));
            return "browse";
        }

        List<GameSummaryDTO> games = gameService.getAllGameSummaries();
        model.addAttribute("spotlight",
                games.isEmpty() ? null : games.get(ThreadLocalRandom.current().nextInt(games.size())));

        Map<Integer, List<GameSummaryDTO>> byDecade = new TreeMap<>(Comparator.reverseOrder());
        for (GameSummaryDTO game : games) {
            byDecade.computeIfAbsent(decadeOf(game), decade -> new ArrayList<>()).add(game);
        }
        model.addAttribute("decades", byDecade);

        return "browse";
    }

    private int decadeOf(GameSummaryDTO game) {
        return game.releaseYear() == null ? 0 : game.releaseYear() / 10 * 10;
    }
}