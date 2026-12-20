package com.reddesk.desk_api.Controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Exposes OAuth2 authenticated user information.
 */
@RestController
public class OAuthController {

    /**
     * Returns the signed-in Google user's name and email from the OAuth2 principal.
     */
    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> me(@AuthenticationPrincipal OAuth2User principal) {
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        Map<String, Object> profile = new LinkedHashMap<>();
        profile.put("name", principal.getAttribute("name"));
        profile.put("email", principal.getAttribute("email"));
        return ResponseEntity.ok(profile);
    }
}
