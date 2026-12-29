package com.abdullah.employees;

import com.abdullah.employees.service.GmailUrgencyService;
import com.abdullah.employees.service.GmailUrgencyService.CheckedEmail;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.annotation.RegisteredOAuth2AuthorizedClient;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@Profile("google")
public class GoogleAccountController {

    private final GmailUrgencyService gmail;

    public GoogleAccountController(GmailUrgencyService gmail) {
        this.gmail = gmail;
    }

    @GetMapping("/me")
    public GoogleProfile profile(@AuthenticationPrincipal OidcUser user) {
        return new GoogleProfile(user.getFullName(), user.getEmail());
    }

    @GetMapping("/gmail/urgent")
    public List<CheckedEmail> urgent(
            @RegisteredOAuth2AuthorizedClient("google") OAuth2AuthorizedClient client,
            @RequestHeader(name = "Sec-Fetch-Site", defaultValue = "none") String fetchSite) {
        if ("cross-site".equals(fetchSite)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Open Gmail alerts from this app.");
        }
        return gmail.checkInbox(client.getAccessToken().getTokenValue());
    }

    public record GoogleProfile(String name, String email) {}
}
