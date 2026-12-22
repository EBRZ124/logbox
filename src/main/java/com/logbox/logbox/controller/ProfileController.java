package com.logbox.logbox.controller;

import com.logbox.logbox.dto.profile.ProfileEditRequest;
import com.logbox.logbox.dto.profile.ProfileEditView;
import com.logbox.logbox.service.profile.ProfileException;
import com.logbox.logbox.service.profile.ProfileService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.UriUtils;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;
    private final UserDetailsService userDetailsService;
    private final SecurityContextRepository securityContextRepository = new HttpSessionSecurityContextRepository();

    /** The navbar button points here; it just forwards to the logged-in user's own page. */
    @GetMapping("/profile")
    public String ownProfile(Authentication authentication) {
        return "redirect:" + profileUrl(authentication.getName());
    }

    @GetMapping("/users/{username}")
    public String profile(@PathVariable String username, Model model) {
        model.addAttribute("profile", profileService.getProfile(username));
        return "profile";
    }

    // ---- edit (always the logged-in user's own account) ----

    @GetMapping("/profile/edit")
    public String editForm(Authentication authentication, Model model) {
        ProfileEditView view = profileService.getForEdit(authentication.getName());
        fillForm(model, view, new ProfileEditRequest(view.username(), view.bio()), Map.of());
        return "profile-edit";
    }

    @PostMapping("/profile/edit")
    public String save(@Valid @ModelAttribute("form") ProfileEditRequest form,
                       BindingResult binding,
                       @RequestParam(value = "picture", required = false) MultipartFile picture,
                       @RequestParam(value = "removePicture", defaultValue = "false") boolean removePicture,
                       Authentication authentication,
                       HttpServletRequest request, HttpServletResponse response,
                       Model model, RedirectAttributes redirect) {
        String currentUsername = authentication.getName();
        Map<String, String> errors = fieldErrors(binding);

        if (errors.isEmpty()) {
            try {
                String newUsername = profileService.updateProfile(currentUsername, form, picture, removePicture);
                if (!newUsername.equals(currentUsername)) {
                    refreshLogin(newUsername, request, response);
                }
                redirect.addFlashAttribute("flashMessage", "Profile updated.");
                return "redirect:" + profileUrl(newUsername);
            } catch (ProfileException e) {
                errors.put(e.getField(), e.getMessage());
            }
        }

        fillForm(model, profileService.getForEdit(currentUsername), form, errors);
        return "profile-edit";
    }

    // ---- helpers ----

    /**
     * The login session remembers the OLD username. After a rename, replace it with one for the new
     * name, otherwise the next request would look up a user that no longer exists.
     */
    private void refreshLogin(String newUsername, HttpServletRequest request, HttpServletResponse response) {
        UserDetails details = userDetailsService.loadUserByUsername(newUsername);
        UsernamePasswordAuthenticationToken token =
                UsernamePasswordAuthenticationToken.authenticated(details, null, details.getAuthorities());
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(token);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);
    }

    private static String profileUrl(String username) {
        return "/users/" + UriUtils.encodePathSegment(username, StandardCharsets.UTF_8);
    }

    private void fillForm(Model model, ProfileEditView view, ProfileEditRequest form, Map<String, String> errors) {
        model.addAttribute("view", view);
        model.addAttribute("form", form);
        model.addAttribute("errors", errors);
    }

    private Map<String, String> fieldErrors(BindingResult binding) {
        Map<String, String> errors = new HashMap<>();
        binding.getFieldErrors().forEach(e -> errors.putIfAbsent(e.getField(), e.getDefaultMessage()));
        return errors;
    }
}
