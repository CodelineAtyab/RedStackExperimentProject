package com.redstack.team_server;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class TeamController {

    @GetMapping("/profile")
    public Map<String, Object> getProfile(
            @RequestParam String name) {

        List<Map<String, Object>> favourites = List.of(
                Map.of("id", 1, "title", "Coffee"),
                Map.of("id", 2, "title", "cooking"),
                Map.of("id", 3, "title", "watching movies")
        );

        return Map.of(
                "name", name,
                "favourites", favourites
        );
    }
}
