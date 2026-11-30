package com.profileServer.server.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class ProfileController {

    public record Favourite(int id, String title) {}
    public record Greeting(String name, List<Favourite> favourites) {}

    @GetMapping("/profile")
    public Greeting profile(@RequestParam String name) {

        List<Favourite> favouritesList = List.of(
                new Favourite(1, "Read"),
                new Favourite(2, "TV"),
                new Favourite(3, "Books")
        );

        return new Greeting(name, favouritesList);
    }
}
