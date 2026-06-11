package com.venda_service.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.test.context.EmbeddedKafka;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@EmbeddedKafka(partitions = 1)
@DisplayName("Kafka Topic Configuration Tests")
class KafkaTopicConfigTest {

    @Autowired
    private KafkaTopicConfig kafkaTopicConfig;

    @Test
    @DisplayName("Should create purchase topic bean")
    void testPurchasesTopicBeanExists() {
        assertNotNull(kafkaTopicConfig);
        NewTopic topic = kafkaTopicConfig.purchasesTopic();
        assertNotNull(topic);
    }

    @Test
    @DisplayName("Should configure purchase topic with correct name")
    void testPurchasesTopicName() {
        NewTopic topic = kafkaTopicConfig.purchasesTopic();
        assertEquals("purchase", topic.name());
    }

    @Test
    @DisplayName("Should configure purchase topic with 3 partitions")
    void testPurchasesTopicPartitions() {
        NewTopic topic = kafkaTopicConfig.purchasesTopic();
        assertEquals(3, topic.numPartitions());
    }

    @Test
    @DisplayName("Should configure purchase topic with replication factor of 1")
    void testPurchasesTopicReplicationFactor() {
        NewTopic topic = kafkaTopicConfig.purchasesTopic();
        assertEquals((short) 1, topic.replicationFactor());
    }
}

