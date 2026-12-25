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
        String description,
        Double averageRating,
        Double starPercentage,
        Integer reviewCount,
        List<String> screenshotUrls,
        List<ReviewResponseDTO> reviews
) {}
