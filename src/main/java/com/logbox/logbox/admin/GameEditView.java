package com.logbox.logbox.admin;

import java.util.List;

/** What the edit form needs to show about the game's current images. */
public record GameEditView(
        Long id,
        String title,
        String coverArtUrl,
        String bannerUrl,
        List<Screenshot> screenshots) {

    public record Screenshot(Long id, String imageUrl) {
    }
}
