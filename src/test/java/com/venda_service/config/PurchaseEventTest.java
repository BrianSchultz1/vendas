package com.venda_service.config;

import com.venda_service.domain.CategoryEnum;
import com.venda_service.domain.Purchase;
import com.venda_service.domain.StatusEnum;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("PurchaseEvent Model Tests")
class PurchaseEventTest {

    @Test
    @DisplayName("Should create PurchaseEvent with builder")
    void testPurchaseEventBuilder() {
        // Given
        Purchase purchase = new Purchase("1", "Product", "100.00", "1", StatusEnum.CREATED);
        LocalDateTime timestamp = LocalDateTime.now();

        // When
        PurchaseEvent event = PurchaseEvent.builder()
                .purchase(purchase)
                .acceptedAt(timestamp)
                .category(CategoryEnum.ELECTRONICS)
                .build();

        // Then
        assertNotNull(event);
        assertEquals(purchase, event.getPurchase());
        assertEquals(timestamp, event.getAcceptedAt());
        assertEquals(CategoryEnum.ELECTRONICS, event.getCategory());
    }

    @Test
    @DisplayName("Should have all required fields")
    void testPurchaseEventHasAllFields() {
        // Given
        Purchase purchase = new Purchase("2", "Item", "250.00", "2", StatusEnum.CREATED);
        LocalDateTime now = LocalDateTime.now();

        // When
        PurchaseEvent event = PurchaseEvent.builder()
                .purchase(purchase)
                .acceptedAt(now)
                .build();

        // Then
        assertNotNull(event.getPurchase());
        assertNotNull(event.getAcceptedAt());
    }

    @Test
    @DisplayName("Should support null category")
    void testPurchaseEventWithNullCategory() {
        // Given
        Purchase purchase = new Purchase("3", "Product", "50.00", "1", StatusEnum.CREATED);

        // When
        PurchaseEvent event = PurchaseEvent.builder()
                .purchase(purchase)
                .acceptedAt(LocalDateTime.now())
                .category(null)
                .build();

        // Then
        assertNull(event.getCategory());
    }
}

