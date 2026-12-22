package com.logbox.logbox.admin;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** The text fields of the add/edit game form. The image files arrive separately as MultipartFiles. */
public record GameFormRequest(
        @NotBlank(message = "Title is required.")
        @Size(max = 150, message = "Title can be at most 150 characters.")
        String title,

        @NotNull(message = "Release year is required.")
        @Min(value = 1950, message = "Release year must be 1950 or later.")
        @Max(value = 2100, message = "Release year must be 2100 or earlier.")
        Integer releaseYear,

        @Size(max = 150, message = "Publisher can be at most 150 characters.")
        String publisher,

        @Size(max = 3000, message = "Description can be at most 3000 characters.")
        String description) {

    public static GameFormRequest empty() {
        return new GameFormRequest("", null, "", "");
    }
}
