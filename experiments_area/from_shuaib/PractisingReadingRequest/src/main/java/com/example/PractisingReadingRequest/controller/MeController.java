package com.example.PractisingReadingRequest.controller;

import com.example.PractisingReadingRequest.dto.MeResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

// #930 Part 1: who is signed in with Google?
@RestController
public class MeController {

    // The user comes from the authenticated principal (built by Spring from Google's ID token / userinfo),
    // NOT from anything the client sends in the request.
    @GetMapping("/me")
    public ResponseEntity<?> me(@AuthenticationPrincipal OAuth2User user) {
        if (user == null) {
            // e.g. signed in with HTTP Basic (Postman) instead of Google
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", "/me needs a Google sign-in, not HTTP Basic"));
        }
        String name = user.getAttribute("name");
        String email = user.getAttribute("email");
        return ResponseEntity.ok(new MeResponse(name, email));
    }
}
