package com.reddesk.desk_api;

import com.reddesk.desk_api.Controller.GmailController;
import com.reddesk.desk_api.config.SecurityConfig;
import com.reddesk.desk_api.service.GmailUrgentService;
import com.reddesk.desk_api.service.GmailUrgentService.UrgentEmailResult;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oauth2Client;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oauth2Login;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(GmailController.class)
@Import(SecurityConfig.class)
@TestPropertySource(properties = {
        "spring.security.oauth2.client.registration.google.client-id=test-client-id",
        "spring.security.oauth2.client.registration.google.client-secret=test-client-secret"
})
class GmailControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GmailUrgentService gmailUrgentService;

    @Test
    void gmailUrgentWithoutAuthRedirectsToGoogleOAuth2() throws Exception {
        mockMvc.perform(get("/gmail/urgent"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/oauth2/authorization/google"));
    }

    @Test
    void gmailUrgentWithOAuth2ReturnsCheckedEmails() throws Exception {
        when(gmailUrgentService.checkInboxAndAlert(anyString())).thenReturn(List.of(
                new UrgentEmailResult("boss@example.com", "Server down", true, "ASAP"),
                new UrgentEmailResult("news@example.com", "Weekly digest", false, null)
        ));

        mockMvc.perform(get("/gmail/urgent")
                        .with(oauth2Login())
                        .with(oauth2Client("google")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].from").value("boss@example.com"))
                .andExpect(jsonPath("$[0].urgent").value(true))
                .andExpect(jsonPath("$[0].matched").value("ASAP"))
                .andExpect(jsonPath("$[1].urgent").value(false));
    }
}
