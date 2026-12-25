package com.logbox.logbox.admin;

import java.util.List;

public record GameEditView(
        Long id,
        String title,
        String coverArtUrl,
        String bannerUrl,
        List<Screenshot> screenshots) {

    public record Screenshot(Long id, String imageUrl) {
    }
}
