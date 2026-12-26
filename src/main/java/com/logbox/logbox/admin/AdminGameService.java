package com.logbox.logbox.admin;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface AdminGameService {

    GameEditView getForEdit(Long gameId);

    GameFormRequest getFormFor(Long gameId);

    /** @return the new game's id */
    Long createGame(GameFormRequest form, MultipartFile cover, MultipartFile banner, List<MultipartFile> screenshots);

    void updateGame(Long gameId, GameFormRequest form, MultipartFile cover, MultipartFile banner,
                    List<Long> removeScreenshotIds, List<MultipartFile> newScreenshots);

    /** Deletes the game with its reviews, screenshots and uploaded image files. */
    void deleteGame(Long gameId);
}
