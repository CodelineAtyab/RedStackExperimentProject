package com.profileServer.server.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.ArrayList;

@RestController
public class ProfileController {
//create class Favourite
    public static class Favourite {
        private int id;//Favourite num 
        private String title;//read-tv-books

        public Favourite(int id, String title) {
            this.id = id;
            this.title = title;
        }

        public int getId() {
            return id;
        }

        public String getTitle() {
            return title;
        }
    }

    public static class Greeting {//return the name + store the Favourite in the list 
        private String name;
        private List<Favourite> favourites;

        public Greeting(String name, List<Favourite> favourites) {
            this.name = name;
            this.favourites = favourites;
        }

        public String getName() {
            return name;
        }

        public List<Favourite> getFavourites() {
            return favourites;
        }
    }

    @GetMapping("/profile")
    public Greeting profile(@RequestParam String name) {

        List<Favourite> favouritesList = new ArrayList<>();

        favouritesList.add(new Favourite(1, "Read"));
        favouritesList.add(new Favourite(2, "TV"));
        favouritesList.add(new Favourite(3, "Books"));

        return new Greeting(name, favouritesList);
    }
}
