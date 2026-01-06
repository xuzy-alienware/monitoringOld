package com.bluezence.stock.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class CollectTrendsResults {

    private String code;

    private int market;

    private int type;

    private int status;

    private String name;

    private int decimal;

    private int preSettlement;

    private BigDecimal preClose;

    private String beticks;

    private int trendsTotal;

    private long time;

    private int kind;

    private BigDecimal prePrice;

    private List<String> trends;

}
