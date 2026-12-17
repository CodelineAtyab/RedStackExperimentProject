package com.Employees.EmpAPI;

import com.Employees.EmpAPI.Config.SecurityConfig;
import com.Employees.EmpAPI.Controller.GmailController;
import com.Employees.EmpAPI.Controller.GoogleAuthController;
import com.Employees.EmpAPI.Service.GmailService;
import com.Employees.EmpAPI.Service.SlackService;
import com.Employees.EmpAPI.Service.UrgencyService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.security.oauth2.client.autoconfigure.OAuth2ClientAutoConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = {GoogleAuthController.class, GmailController.class},
        properties = {"GOOGLE_CLIENT_ID=local-test", "GOOGLE_CLIENT_SECRET=local-test", "SLACK_WEBHOOK_URL="})
@Import({SecurityConfig.class, OAuth2ClientAutoConfiguration.class,
        GmailService.class, SlackService.class, UrgencyService.class})
class GoogleLoginTest {
    @Autowired
    private MockMvc mvc;

    @Test
    void browserStartsGoogleLogin() throws Exception {
        mvc.perform(get("/me").accept(MediaType.TEXT_HTML))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/oauth2/authorization/google"));
        mvc.perform(get("/oauth2/authorization/google"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", startsWith("https://accounts.google.com/")));
    }

    @Test
    void callbackWithoutLoginSessionReturnsToLogin() throws Exception {
        mvc.perform(get("/login/oauth2/code/google").param("code", "dummy").param("state", "missing"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error"));
    }

    @Test
    void feedbackStillChallengesApiClients() throws Exception {
        mvc.perform(get("/feedback").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("WWW-Authenticate", startsWith("Basic")));
    }
}
