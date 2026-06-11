package com.venda_service.domain;

import lombok.Getter;

@Getter
public enum StatusEnum {
    CREATED(1), FINISHED(2), ERROR(3);

    private final int value;

    StatusEnum(int value) {
        this.value = value;
    }

}
