package com.bluezence.stock.entity;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class StockRemind {

    private String code;

    private String name;

    private Integer tradeDay;

    private BigDecimal priceClose;

    private BigDecimal increasePercent;

    private BigDecimal increaseSpeed;

    private BigDecimal macd;

    private BigDecimal trend;

    private Integer type;

    private String typeName;
}
