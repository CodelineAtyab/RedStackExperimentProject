package com.reddesk.desk_api;

import com.reddesk.desk_api.Controller.OAuthController;
import com.reddesk.desk_api.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oauth2Login;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OAuthController.class)
@Import(SecurityConfig.class)
@TestPropertySource(properties = {
        "spring.security.oauth2.client.registration.google.client-id=test-client-id",
        "spring.security.oauth2.client.registration.google.client-secret=test-client-secret"
})
class OAuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void meWithoutAuthRedirectsToGoogleOAuth2() throws Exception {
        mockMvc.perform(get("/me"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/oauth2/authorization/google"));
    }

    @Test
    void meWithOAuth2LoginReturnsNameAndEmail() throws Exception {
        mockMvc.perform(get("/me")
                        .with(oauth2Login().attributes(attrs -> {
                            attrs.put("name", "Aisha Al Said");
                            attrs.put("email", "aisha@example.com");
                        })))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Aisha Al Said"))
                .andExpect(jsonPath("$.email").value("aisha@example.com"));
    }
}
