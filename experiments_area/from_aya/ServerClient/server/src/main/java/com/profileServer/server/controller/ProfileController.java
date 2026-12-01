package com.profileServer.server.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.ArrayList;

@RestController
public class ProfileController {

    public record Favourite(int id, String title) {}
    public record Greeting(String name, List<Favourite> favourites) {}

    @GetMapping("/profile")
    public Greeting profile(@RequestParam String name) {

        List<Favourite> favouritesList = new ArrayList<>();

        favouritesList.add(new Favourite(1, "Read"));
        favouritesList.add(new Favourite(2, "TV"));
        favouritesList.add(new Favourite(3, "Books"));

        return new Greeting(name, favouritesList);
    }
}
