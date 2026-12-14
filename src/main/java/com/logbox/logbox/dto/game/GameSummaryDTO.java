package com.logbox.logbox.dto.game;

public record GameSummaryDTO(
        Long id,
        String title,
        Integer releaseYear,
        String publisher,
        String coverArtUrl,
        String bannerUrl
) {}