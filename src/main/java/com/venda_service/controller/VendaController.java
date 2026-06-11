package com.venda_service.controller;


import com.venda_service.config.PurchaseEvent;
import com.venda_service.domain.Purchase;
import com.venda_service.service.VendaService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
public class VendaController {

    private final VendaService vendaService;

    private KafkaTemplate<String, PurchaseEvent> kafkaTemplate;

    @PostMapping("/venda")
    public ResponseEntity<String> createPurchase(Purchase  purchase) {
        // Salvando no banco de dados
        // Criando Vendas
        // Disparando ms para processar pagamento
        vendaService.send( "purchase", purchase);
        return ResponseEntity.ok("Compra criada e evento enviado para o Kafka");
    }
}
