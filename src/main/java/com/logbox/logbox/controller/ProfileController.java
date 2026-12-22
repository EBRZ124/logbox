package com.logbox.logbox.controller;

import com.logbox.logbox.service.profile.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.util.UriUtils;

import java.nio.charset.StandardCharsets;

@Controller
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    /** The navbar button points here; it just forwards to the logged-in user's own page. */
    @GetMapping("/profile")
    public String ownProfile(Authentication authentication) {
        return "redirect:/users/" + UriUtils.encodePathSegment(authentication.getName(), StandardCharsets.UTF_8);
    }

    @GetMapping("/users/{username}")
    public String profile(@PathVariable String username, Model model) {
        model.addAttribute("profile", profileService.getProfile(username));
        return "profile";
    }
}
