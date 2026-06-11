package com.venda_service.service;

import com.venda_service.config.PurchaseEvent;
import com.venda_service.domain.Purchase;
import lombok.AllArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class VendaService {

    private final KafkaTemplate<String, PurchaseEvent> kafkaTemplate;

    public void send(String topic, Purchase data){
        PurchaseEvent event = PurchaseEvent.builder()
                .purchase(data)
                .acceptedAt(java.time.LocalDateTime.now())
                .build();
        System.out.println("Enviando evento de compra para o tópico: " + topic);
        kafkaTemplate.send(topic, event);
    }

}
