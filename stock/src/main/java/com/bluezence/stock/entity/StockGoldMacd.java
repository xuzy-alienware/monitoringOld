package com.bluezence.stock.entity;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class StockGoldMacd {

    private String code;

    private Integer tradeDay;

    private BigDecimal dif;
}
