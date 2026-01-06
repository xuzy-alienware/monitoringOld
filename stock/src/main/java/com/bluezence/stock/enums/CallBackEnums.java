package com.bluezence.stock.enums;

public enum CallBackEnums {

    PERCENT_238("0.236"),
    PERCENT_382("0.382"),
    PERCENT_50("0.50"),
    PERCENT_618("0.618"),
    PERCENT_809("0.809");

    private String percent;

    CallBackEnums(String percent) {
        this.percent = percent;
    }

    public String getPercent() {
        return percent;
    }
}
