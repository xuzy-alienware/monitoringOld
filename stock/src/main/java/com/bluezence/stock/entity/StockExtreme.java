package com.bluezence.stock.entity;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class StockExtreme {
    private String code;
    private Integer tradeDay;
    private char type;
    private BigDecimal price;
}
