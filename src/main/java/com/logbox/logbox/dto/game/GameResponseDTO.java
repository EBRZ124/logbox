package com.logbox.logbox.dto.game;

import com.logbox.logbox.dto.review.ReviewResponseDTO;

import java.util.List;

public record GameResponseDTO(
        Long id,
        String title,
        Integer releaseYear,
        String publisher,
        String coverArtUrl,
        String bannerUrl,
        Float averageRating,
        Integer reviewCount,
        List<ReviewResponseDTO> reviews
) {}
