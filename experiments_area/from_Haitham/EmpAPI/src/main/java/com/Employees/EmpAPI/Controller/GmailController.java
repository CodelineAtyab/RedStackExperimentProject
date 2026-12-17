package com.Employees.EmpAPI.Controller;

import com.Employees.EmpAPI.Service.GmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.annotation.RegisteredOAuth2AuthorizedClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/gmail")
public class GmailController {
    @Autowired
    private GmailService gmailService;

    @GetMapping("/urgent")
    public ResponseEntity<?> checkUrgent(@RegisteredOAuth2AuthorizedClient("google") OAuth2AuthorizedClient authorizedClient){
        String accessToken =authorizedClient.getAccessToken().getTokenValue();
        var result = gmailService.checkUrgentEmails(accessToken);
        return ResponseEntity.ok(result);
    }
}
