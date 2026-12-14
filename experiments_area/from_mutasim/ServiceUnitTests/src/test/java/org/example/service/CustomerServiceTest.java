package org.example.service;

import org.example.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.NoSuchElementException;
import static org.junit.jupiter.api.Assertions.*;

class CustomerServiceTest {
    private InMemoryStore store;
    private CustomerService service;

    @BeforeEach
    void setUp() {
        store = new InMemoryStore();
        service = new CustomerService(store);

    }

    // ---------- CREATE ----------

    @Test
    void create_validInput_addsToList() {
        var item = service.create("Ali");
        assertTrue(service.getAll().contains(item));
    }

    @Test
    void create_validInput_generatesId() {
        var item = service.create("Ali");
        assertNotNull(item.id);
    }

    // ---------- READ ----------

    @Test
    void getAll_emptyStore_returnsEmptyList() {
        assertTrue(service.getAll().isEmpty());
    }

    @Test
    void getAll_existingItem_returnsList() {
        var item = service.create("Ali");
        assertEquals(List.of(item), service.getAll());
    }

    @Test
    void getOne_existingId_returnsSameObject() {
        var item = service.create("Ali");
        assertSame(item, service.getOne(item.id));
    }

    @Test
    void getOne_unknownId_throws() {
        assertThrows(NoSuchElementException.class, () -> service.getOne("missing"));
    }

    @Test
    void getFeedbackForCustomer_existingId_returnsMatchingFeedback() {
        var item = service.create("Ali");
        var feedback = new Feedback("f1", "old", item.id);
        store.feedback.add(feedback);
        store.feedback.add(new Feedback("f2", "other", "other"));
        assertEquals(List.of(feedback), service.getFeedbackForCustomer(item.id));
    }

    @Test
    void getFeedbackForCustomer_unknownId_throws() {
        assertThrows(NoSuchElementException.class, () -> service.getFeedbackForCustomer("missing"));
    }

    // ---------- UPDATE ----------

    @Test
    void update_existingId_preservesIdAndChangesValue() {
        var item = service.create("Ali");
        var updated = service.update(item.id, new Customer("wrong", "new"));
        assertEquals(item.id, updated.id);
        assertEquals("new", updated.name);
        assertSame(updated, service.getOne(item.id));
    }

    @Test
    void update_unknownId_throws() {
        assertThrows(NoSuchElementException.class, () -> service.update("missing", new Customer("wrong", "new")));
    }

    // ---------- DELETE ----------

    @Test
    void delete_existingId_removesItem() {
        var item = service.create("Ali");
        service.delete(item.id);
        assertTrue(service.getAll().isEmpty());
    }

    @Test
    void delete_unknownId_throws() {
        assertThrows(NoSuchElementException.class, () -> service.delete("missing"));
    }

    @Test
    void delete_existingCustomer_removesOnlyTheirFeedback() {
        var item = service.create("Ali");
        store.feedback.add(new Feedback("f1", "old", item.id));
        var other = new Feedback("f2", "other", "other");
        store.feedback.add(other);
        service.delete(item.id);
        assertEquals(List.of(other), store.feedback);
    }
}
