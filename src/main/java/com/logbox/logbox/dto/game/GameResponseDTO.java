package com.logbox.logbox.dto.game;

public record GameResponseDTO(
        Long id,
        String title,
        Integer releaseYear,
        String developer,
        String coverArtUrl,
        String bannerUrl,
        Double averageRating,
        Integer reviewCount,
        List<ReviewResponseDTO> reviews
) {}
