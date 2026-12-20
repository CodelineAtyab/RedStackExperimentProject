package com.server.desk_api.controllers;

import com.server.desk_api.model.Feedback;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/feedback")
public class FeedbackController {

    private List<Feedback> listOfFeedback = new ArrayList<>();
    private int nextId = 1;

    @PostMapping
    public ResponseEntity<Feedback> createFeedback(@RequestBody Feedback incomingFeedback) {

        incomingFeedback.setId(nextId);
        nextId++;

        listOfFeedback.add(incomingFeedback);
        return ResponseEntity.status(HttpStatus.CREATED).body(incomingFeedback);
    }

    @GetMapping
    public List<Feedback> getAllFeedback() {
        return listOfFeedback;
    }

    @PutMapping("/{id}")
    public ResponseEntity<Feedback> updateFeedback(@PathVariable int id, @RequestBody Feedback incomingFeedback) {

        for (Feedback existingFeedback : listOfFeedback) {

            if (existingFeedback.getId() == id) {
                existingFeedback.setMessage(incomingFeedback.getMessage());
                return ResponseEntity.ok(existingFeedback);
            }
        }

        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Feedback> deleteFeedback(@PathVariable int id) {

        for (int i = 0; i < listOfFeedback.size(); i++) {

            if (listOfFeedback.get(i).getId() == id) {

                Feedback deletedFeedback = listOfFeedback.remove(i);
                return ResponseEntity.ok(deletedFeedback);
            }
        }

        return ResponseEntity.notFound().build();
    }

}