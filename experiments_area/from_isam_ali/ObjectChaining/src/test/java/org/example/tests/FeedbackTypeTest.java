package org.example.tests;

import static org.junit.jupiter.api.Assertions.*;

import org.example.enums.FeedbackType;
import org.junit.jupiter.api.Test;

class FeedbackTypeTest {

    @Test
    void values_hasExactlyThreeTypes() {
        assertEquals(3, FeedbackType.values().length);
    }

    @Test
    void valueOf_praiseText_returnsPraise() {
        assertSame(FeedbackType.PRAISE, FeedbackType.valueOf("PRAISE"));
    }

    @Test
    void valueOf_unknownText_throws() {
        assertThrows(IllegalArgumentException.class, () -> FeedbackType.valueOf("banana"));
    }
}