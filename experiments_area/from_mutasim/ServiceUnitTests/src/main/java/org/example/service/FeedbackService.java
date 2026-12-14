package org.example.service;

import org.example.*;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class FeedbackService {
    private final InMemoryStore store;

    public FeedbackService(InMemoryStore store) {
        this.store = store;
    }

    public Feedback create(String customerId, String message) {
        requireCustomer(customerId);
        Feedback item = new Feedback(UUID.randomUUID().toString(), message, customerId);
        store.feedback.add(item);
        return item;
    }

    public List<Feedback> getAll() {
        return store.feedback;
    }

    public Feedback getOne(String id) {
        return store.feedback.stream().filter(item -> id.equals(item.id))
                .findFirst().orElseThrow(() -> new NoSuchElementException("Feedback with id " + id + " not found"));
    }

    public Feedback update(String id, Feedback replacement) {
        Feedback existing = getOne(id);
        requireCustomer(replacement.customerId);
        replacement.id = id;
        store.feedback.set(store.feedback.indexOf(existing), replacement);
        return replacement;
    }

    public void delete(String id) {
        if (!store.feedback.removeIf(item -> id.equals(item.id))) {
            throw new NoSuchElementException("Feedback with id " + id + " not found");
        }

    }

    private void requireCustomer(String id) {
        if (store.customers.stream().noneMatch(c -> id != null && id.equals(c.id))) {
            throw new IllegalArgumentException("Customer with id " + id + " does not exist");
        }
    }
}
