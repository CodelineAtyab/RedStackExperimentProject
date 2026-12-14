package org.example.service;

import org.example.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.NoSuchElementException;
import static org.junit.jupiter.api.Assertions.*;

class FeedbackServiceTest {
    private InMemoryStore store;
    private FeedbackService service;

    @BeforeEach
    void setUp() {
        store = new InMemoryStore();
        service = new FeedbackService(store);
        store.customers.add(new Customer("customer-1", "Ali"));
    }

    // ---------- CREATE ----------

    @Test
    void create_validInput_addsToList() {
        var item = service.create("customer-1", "old");
        assertTrue(service.getAll().contains(item));
    }

    @Test
    void create_validInput_generatesId() {
        var item = service.create("customer-1", "old");
        assertNotNull(item.id);
    }

    @Test
    void create_unknownCustomer_throws() {
        assertThrows(IllegalArgumentException.class, () -> service.create("missing", "old"));
    }

    // ---------- READ ----------

    @Test
    void getAll_emptyStore_returnsEmptyList() {
        assertTrue(service.getAll().isEmpty());
    }

    @Test
    void getAll_existingItem_returnsList() {
        var item = service.create("customer-1", "old");
        assertEquals(List.of(item), service.getAll());
    }

    @Test
    void getOne_existingId_returnsSameObject() {
        var item = service.create("customer-1", "old");
        assertSame(item, service.getOne(item.id));
    }

    @Test
    void getOne_unknownId_throws() {
        assertThrows(NoSuchElementException.class, () -> service.getOne("missing"));
    }

    // ---------- UPDATE ----------

    @Test
    void update_existingId_preservesIdAndChangesValue() {
        var item = service.create("customer-1", "old");
        var updated = service.update(item.id, new Feedback("wrong", "new", "customer-1"));
        assertEquals(item.id, updated.id);
        assertEquals("new", updated.message);
        assertSame(updated, service.getOne(item.id));
    }

    @Test
    void update_unknownId_throws() {
        assertThrows(NoSuchElementException.class, () -> service.update("missing", new Feedback("wrong", "new", "customer-1")));
    }

    @Test
    void update_unknownCustomer_throwsWithoutChangingFeedback() {
        var item = service.create("customer-1", "old");
        assertThrows(IllegalArgumentException.class, () -> service.update(item.id, new Feedback(null, "new", "missing")));
        assertSame(item, service.getOne(item.id));
    }

    // ---------- DELETE ----------

    @Test
    void delete_existingId_removesItem() {
        var item = service.create("customer-1", "old");
        service.delete(item.id);
        assertTrue(service.getAll().isEmpty());
    }

    @Test
    void delete_unknownId_throws() {
        assertThrows(NoSuchElementException.class, () -> service.delete("missing"));
    }
}
