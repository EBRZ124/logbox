package com.logbox.logbox.service.game;

import com.logbox.logbox.dto.game.GameRequestDTO;
import com.logbox.logbox.dto.game.GameResponseDTO;
import com.logbox.logbox.dto.game.GameSummaryDTO;
import com.logbox.logbox.entity.Game;

import java.util.List;
import java.util.Optional;

public interface GameService {
    List<GameResponseDTO> getAllGames();
    GameResponseDTO getGameById(Long id);
    GameResponseDTO findByGameTitle(String gameTitle);
    List<GameResponseDTO> findGamesByPublisher(String publisher);
    List<GameResponseDTO> findGamesByReleaseYear(int year);
    GameResponseDTO createGame(GameRequestDTO request);
    GameResponseDTO updateGame(Long id, GameRequestDTO request);
    void deleteGame(Long id);
    List<GameResponseDTO> getPopularGames(int limit);
    List<GameResponseDTO> getRecommendedGames(int limit);
    List<GameSummaryDTO> getAllGameSummaries();
    List<GameSummaryDTO> searchGames(String query);
}
