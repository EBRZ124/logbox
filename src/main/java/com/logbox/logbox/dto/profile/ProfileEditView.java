package com.logbox.logbox.dto.profile;

/** What the edit form needs to show about the account as it is now. */
public record ProfileEditView(String username, String bio, String profilePictureUrl) {
}
