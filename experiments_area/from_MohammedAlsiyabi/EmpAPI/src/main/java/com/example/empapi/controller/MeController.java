package com.example.empapi.controller;

import com.example.empapi.dto.MeResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MeController {
    private static final Logger log = LoggerFactory.getLogger(MeController.class);

    @GetMapping("/me")
    public ResponseEntity<MeResponse> getMe(@AuthenticationPrincipal OidcUser user) {
        if (user == null) {
            log.warn("GET /me - the user is not signed in with Google");
            MeResponse forbidden = new MeResponse(null, null)
                    .setMessage("GET /me only works after signing in with Google");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(forbidden);
        }
        log.info("GET /me - returned the signed-in Google user");
        return ResponseEntity.ok(new MeResponse(user.getFullName(), user.getEmail()));
    }
}
