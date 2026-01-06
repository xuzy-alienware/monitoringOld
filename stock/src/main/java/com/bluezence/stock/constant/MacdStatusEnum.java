package com.bluezence.stock.constant;

import lombok.Getter;

import java.util.Arrays;

@Getter
public enum MacdStatusEnum {

    RISE(1, "rise", "↑"),
    FALL(2, "fall", "↓"),
    TOP(3, "top", "^"),
    BOTTOM(4, "bottom", "√");
    
    private int status;
    private String mark;
    private String symbol;

    MacdStatusEnum(int status, String mark, String symbol) {
        this.status = status;
        this.mark = mark;
        this.symbol = symbol;
    }

    public static String getSymbolByStatus(int status) {
        return Arrays.stream(MacdStatusEnum.values()).filter(item -> item.getStatus() == status).findFirst().get().getSymbol();
    }

}
