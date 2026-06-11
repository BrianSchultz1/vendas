package com.venda_service.domain;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Purchase {
    private String id;
    private String name;
    private String price;
    private String quantity;
    private StatusEnum status;
}
