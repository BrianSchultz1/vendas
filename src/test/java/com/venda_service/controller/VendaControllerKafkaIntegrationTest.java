package com.venda_service.controller;

import com.venda_service.domain.Purchase;
import com.venda_service.domain.StatusEnum;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@EmbeddedKafka(partitions = 1)
@TestPropertySource(properties = {
        "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}",
        "spring.kafka.producer.key-serializer=org.apache.kafka.common.serialization.StringSerializer",
        "spring.kafka.producer.value-serializer=org.springframework.kafka.support.serializer.JsonSerializer"
})
@DisplayName("VendaController Kafka Integration Tests")
class VendaControllerKafkaIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    private MockMvc mockMvc;
    private Purchase testPurchase;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        testPurchase = new Purchase(
                "TEST-001",
                "Test Product",
                "1500.00",
                "3",
                StatusEnum.CREATED
        );
    }

    @Test
    @DisplayName("Should return 200 OK when creating purchase")
    void testCreatePurchaseReturnsOk() throws Exception {
        // When & Then
        mockMvc.perform(post("/venda")
                .contentType("application/json")
                .param("id", testPurchase.getId())
                .param("name", testPurchase.getName())
                .param("price", testPurchase.getPrice())
                .param("quantity", testPurchase.getQuantity())
                .param("status", testPurchase.getStatus().toString()))
                .andExpect(status().isOk())
                .andExpect(content().string("Compra criada e evento enviado para o Kafka"));
    }

    @Test
    @DisplayName("Should handle POST request to /venda endpoint")
    void testVendaEndpointExists() throws Exception {
        // Given a valid purchase
        var result = mockMvc.perform(post("/venda")
                .param("id", testPurchase.getId())
                .param("name", testPurchase.getName())
                .param("price", testPurchase.getPrice())
                .param("quantity", testPurchase.getQuantity())
                .param("status", testPurchase.getStatus().toString()))
                .andExpect(status().isOk())
                .andReturn();

        assertNotNull(result.getResponse().getContentAsString());
        assertTrue(result.getResponse().getContentAsString()
                .contains("evento enviado para o Kafka"));
    }

    @Test
    @DisplayName("Should accept purchase data with all fields")
    void testCreatePurchaseWithCompleteData() throws Exception {
        // When & Then
        mockMvc.perform(post("/venda")
                .param("id", "PROD-123")
                .param("name", "Smartphone")
                .param("price", "3500.50")
                .param("quantity", "5")
                .param("status", "FINISHED"))
                .andExpect(status().isOk());
    }
}

