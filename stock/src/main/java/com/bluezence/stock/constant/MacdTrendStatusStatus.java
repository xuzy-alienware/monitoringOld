package com.bluezence.stock.constant;

import lombok.Getter;

import java.util.Arrays;

@Getter
public enum MacdTrendStatusStatus {

    STRONG(1, "↑"),

    WEAK(2, "↓");

    private int status;

    private String symbol;

    MacdTrendStatusStatus(int status, String symbol) {
        this.status = status;
        this.symbol = symbol;
    }

    public static String getSymbolByStatus(int status) {
        return Arrays.stream(MacdTrendStatusStatus.values()).filter(item -> item.getStatus() == status).findFirst().get().getSymbol();
    }

}
