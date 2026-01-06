package com.bluezence.stock.enums;

import lombok.Getter;

@Getter
public enum TrendEnums {

    TOP("^"),
    UP_QUICK("↑↑"),
    UP_SLOW("↑↓"),

    BOTTOM("√"),
    DOWN_QUICK("↓↓"),
    DOWN_SLOW("↓↑");

    private final String trend;

    TrendEnums(String trend) {
        this.trend = trend;
    }
}
