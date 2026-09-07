package com.logbox.logbox.dto.game;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record GameRequestDTO(
        @NotBlank String title,
        @NotNull @Positive Integer releaseYear,
        @NotBlank String publisher,
        @NotBlank String coverArtUrl,
        String bannerUrl
) {}
