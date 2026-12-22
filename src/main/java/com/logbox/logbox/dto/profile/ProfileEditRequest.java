package com.logbox.logbox.dto.profile;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** The text fields of the edit-profile form. The picture arrives separately as a MultipartFile. */
public record ProfileEditRequest(
        @NotBlank(message = "Username is required.")
        @Pattern(regexp = "^[A-Za-z0-9_]{3,20}$",
                message = "Username must be 3 to 20 characters: letters, numbers and underscores.")
        String username,

        @Size(max = 500, message = "Description can be at most 500 characters.")
        String bio) {
}
