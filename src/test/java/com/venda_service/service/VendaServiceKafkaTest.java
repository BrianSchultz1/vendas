package com.venda_service.service;

import com.venda_service.config.PurchaseEvent;
import com.venda_service.domain.Purchase;
import com.venda_service.domain.StatusEnum;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.kafka.core.KafkaTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("VendaService Kafka Producer Tests")
class VendaServiceKafkaTest {

    @Mock
    private KafkaTemplate<String, PurchaseEvent> kafkaTemplate;

    @InjectMocks
    private VendaService vendaService;

    private Purchase testPurchase;
    private String testTopic;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        testTopic = "purchase";
        testPurchase = new Purchase(
                "123",
                "Laptop",
                "2500.00",
                "1",
                StatusEnum.CREATED
        );
    }

    @Test
    @DisplayName("Should send purchase event to Kafka topic")
    void testSendPurchaseEvent() {
        // When
        vendaService.send(testTopic, testPurchase);

        // Then
        ArgumentCaptor<String> topicCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<PurchaseEvent> eventCaptor = ArgumentCaptor.forClass(PurchaseEvent.class);

        verify(kafkaTemplate, times(1)).send(topicCaptor.capture(), eventCaptor.capture());

        assertEquals(testTopic, topicCaptor.getValue());
        PurchaseEvent capturedEvent = eventCaptor.getValue();
        assertNotNull(capturedEvent);
        assertEquals(testPurchase, capturedEvent.getPurchase());
        assertNotNull(capturedEvent.getAcceptedAt());
    }

    @Test
    @DisplayName("Should create PurchaseEvent with current timestamp")
    void testPurchaseEventHasCurrentTimestamp() {
        // Given
        long beforeTime = System.currentTimeMillis();

        // When
        vendaService.send(testTopic, testPurchase);

        // Then
        long afterTime = System.currentTimeMillis();
        ArgumentCaptor<PurchaseEvent> eventCaptor = ArgumentCaptor.forClass(PurchaseEvent.class);
        verify(kafkaTemplate).send(anyString(), eventCaptor.capture());

        PurchaseEvent event = eventCaptor.getValue();
        assertNotNull(event.getAcceptedAt());
        assertTrue(event.getAcceptedAt().isBefore(
                java.time.LocalDateTime.now().plusSeconds(1)
        ));
    }

    @Test
    @DisplayName("Should handle different purchase statuses")
    void testSendPurchaseWithDifferentStatuses() {
        // Test each status
        for (StatusEnum status : StatusEnum.values()) {
            // Given
            Purchase purchase = new Purchase("456", "Item", "100.00", "2", status);

            // When
            vendaService.send(testTopic, purchase);

            // Then
            ArgumentCaptor<PurchaseEvent> eventCaptor = ArgumentCaptor.forClass(PurchaseEvent.class);
            verify(kafkaTemplate, atLeastOnce()).send(anyString(), eventCaptor.capture());

            PurchaseEvent event = eventCaptor.getValue();
            assertEquals(status, event.getPurchase().getStatus());
        }
    }

    @Test
    @DisplayName("Should send to correct topic name")
    void testSendToCorrectTopic() {
        // Given
        String customTopic = "custom-purchase-topic";

        // When
        vendaService.send(customTopic, testPurchase);

        // Then
        ArgumentCaptor<String> topicCaptor = ArgumentCaptor.forClass(String.class);
        verify(kafkaTemplate).send(topicCaptor.capture(), any(PurchaseEvent.class));

        assertEquals(customTopic, topicCaptor.getValue());
    }

    @Test
    @DisplayName("Should include purchase data in event")
    void testEventIncludesPurchaseData() {
        // When
        vendaService.send(testTopic, testPurchase);

        // Then
        ArgumentCaptor<PurchaseEvent> eventCaptor = ArgumentCaptor.forClass(PurchaseEvent.class);
        verify(kafkaTemplate).send(anyString(), eventCaptor.capture());

        PurchaseEvent event = eventCaptor.getValue();
        Purchase purchaseInEvent = event.getPurchase();

        assertEquals(testPurchase.getId(), purchaseInEvent.getId());
        assertEquals(testPurchase.getName(), purchaseInEvent.getName());
        assertEquals(testPurchase.getPrice(), purchaseInEvent.getPrice());
        assertEquals(testPurchase.getQuantity(), purchaseInEvent.getQuantity());
        assertEquals(testPurchase.getStatus(), purchaseInEvent.getStatus());
    }
}

