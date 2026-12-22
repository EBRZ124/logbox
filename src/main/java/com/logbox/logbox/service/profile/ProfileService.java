package com.logbox.logbox.service.profile;

import com.logbox.logbox.dto.profile.ProfileDTO;
import com.logbox.logbox.dto.profile.ProfileEditRequest;
import com.logbox.logbox.dto.profile.ProfileEditView;
import org.springframework.web.multipart.MultipartFile;

public interface ProfileService {

    ProfileDTO getProfile(String username);

    ProfileEditView getForEdit(String username);

    /**
     * Updates the account called currentUsername (always the logged-in user, never an id from the form).
     *
     * @return the username after the change, which may differ from currentUsername
     * @throws ProfileException if the username is taken or the picture is not a valid image
     */
    String updateProfile(String currentUsername, ProfileEditRequest form,
                         MultipartFile picture, boolean removePicture);
}
