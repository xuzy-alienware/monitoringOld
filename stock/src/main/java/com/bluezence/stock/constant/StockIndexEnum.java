package com.bluezence.stock.constant;

import lombok.Getter;

@Getter
public enum StockIndexEnum {
    SH("000001", 1, "上证指数"),
    SZ("399001", 0, "深证指数"),
    CY("399006", 0, "创业板指"),
    BZ("899050", 0, "北证50"),
    KC("000688", 1, "科创50");

    final String code;

    final int market;

    final String name;

    StockIndexEnum(String code, int market, String name) {
        this.code = code;
        this.market = market;
        this.name = name;
    }
}
