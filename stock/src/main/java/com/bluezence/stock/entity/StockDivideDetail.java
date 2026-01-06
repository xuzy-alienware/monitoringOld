package com.bluezence.stock.entity;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class StockDivideDetail {

    private String bkcode;
    private String symbol;
    private String code;
    private String name;
    private BigDecimal trade;
    private BigDecimal pricechange;
    private BigDecimal changepercent;
    private BigDecimal buy;
    private BigDecimal sell;
    private BigDecimal settlement;
    private BigDecimal open;
    private BigDecimal high;
    private BigDecimal low;
    private long volume;
    private long amount;
    private String ticktime;
    private BigDecimal per;
    private BigDecimal pb;
    private BigDecimal mktcap;
    private BigDecimal nmc;
    private BigDecimal turnoverratio;


}
