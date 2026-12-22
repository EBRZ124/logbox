package com.logbox.logbox.service.game;

import com.logbox.logbox.dto.game.GameMapper;
import com.logbox.logbox.dto.game.GameRequestDTO;
import com.logbox.logbox.dto.game.GameResponseDTO;
import com.logbox.logbox.dto.game.GameSummaryDTO;
import com.logbox.logbox.entity.Game;
import com.logbox.logbox.exception.ResourceNotFoundException;
import com.logbox.logbox.repository.GameRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GameServiceImpl implements GameService {
    private final GameRepository gameRepository;
    private final GameMapper gameMapper;

    @Override
    public List<GameResponseDTO> getAllGames() {
        return gameRepository.findAll()
                .stream()
                .map(gameMapper::toResponseDTO)
                .toList();
    }

    @Override
    public GameResponseDTO getGameById(Long id) {
        Game game = gameRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Game not found with id: " + id));
        return gameMapper.toResponseDTO(game);
    }

    @Override
    public GameResponseDTO findByGameTitle(String gameTitle) {
        Game game = gameRepository.findByTitle(gameTitle)
                .orElseThrow(() -> new ResourceNotFoundException("No such game found"));
        return gameMapper.toResponseDTO(game);
    }

    @Override
    public List<GameResponseDTO> findGamesByPublisher(String publisher) {
        return gameRepository.findGamesByPublisher(publisher)
                .stream()
                .map(gameMapper::toResponseDTO)
                .toList();
    }

    @Override
    public List<GameResponseDTO> findGamesByReleaseYear(int year) {
        return gameRepository.findGamesByReleaseYear(year)
                .stream()
                .map(gameMapper::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public GameResponseDTO createGame(GameRequestDTO request) {
        Game game = gameMapper.toEntity(request);
        Game savedGame = gameRepository.save(game);
        return gameMapper.toResponseDTO(savedGame);
    }

    @Override
    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public GameResponseDTO updateGame(Long id, GameRequestDTO request) {
        Game game = gameRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Game not found with id: " + id));

        game.setTitle(request.title());
        game.setReleaseYear(request.releaseYear());
        game.setPublisher(request.publisher());
        game.setDescription(request.description());
        game.setCoverArtUrl(request.coverArtUrl());
        game.setBannerUrl(request.bannerUrl());

        Game updatedGame = gameRepository.save(game);
        return gameMapper.toResponseDTO(updatedGame);
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteGame(Long id) {
        Game game = gameRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Game not found with id: " + id));
        gameRepository.delete(game);
    }

    @Override
    public List<GameResponseDTO> getPopularGames(int limit) {
        return gameRepository.findPopularGames(PageRequest.of(0, limit))
                .stream()
                .map(gameMapper::toResponseDTO)
                .toList();
    }

    @Override
    public List<GameResponseDTO> getRecommendedGames(int limit) {
        return gameRepository.findAll(PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "id")))
                .stream()
                .map(gameMapper::toResponseDTO)
                .toList();
    }

    @Override
    public List<GameSummaryDTO> getAllGameSummaries() {
        return gameRepository.findAll(Sort.by("title"))
                .stream()
                .map(gameMapper::toSummaryDTO)
                .toList();
    }

    @Override
    public List<GameSummaryDTO> searchGames(String query) {
        return gameRepository
                .findByTitleContainingIgnoreCaseOrPublisherContainingIgnoreCase(query, query, Sort.by("title"))
                .stream()
                .map(gameMapper::toSummaryDTO)
                .toList();
    }
}