package com.logbox.logbox.service.profile;

import com.logbox.logbox.dto.profile.ProfileDTO;

public interface ProfileService {

    ProfileDTO getProfile(String username);
}
