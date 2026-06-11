package com.venda_service.domain;

import lombok.Getter;

@Getter
public enum CategoryEnum {

    ELECTRONICS(1), CLOTHING(2), FOOD(3), BOOKS(4), TOYS(5);

    private final int value;

    CategoryEnum(int value) {
        this.value = value;
    }
}
