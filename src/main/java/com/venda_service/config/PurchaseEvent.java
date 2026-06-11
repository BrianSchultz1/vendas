package com.venda_service.config;

import com.venda_service.domain.Purchase;
import com.venda_service.domain.CategoryEnum;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class PurchaseEvent {

    private Purchase purchase;
    private LocalDateTime acceptedAt;
    private CategoryEnum category;

}
