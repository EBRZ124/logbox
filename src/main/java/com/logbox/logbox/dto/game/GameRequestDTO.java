package com.logbox.logbox.dto.game;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record GameRequestDTO(
        @NotBlank String title,
        @NotNull @Positive Integer releaseYear,
        @NotBlank String publisher,
        String coverArtUrl,
        String bannerUrl,
        @Size(max = 3000) String description
) {}
