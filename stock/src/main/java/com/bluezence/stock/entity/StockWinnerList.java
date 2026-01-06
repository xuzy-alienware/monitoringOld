package com.bluezence.stock.entity;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class StockWinnerList {
    private String code;
    private Integer tradeDay;
    private Boolean isbuy;
    private String secucode;
    private String operatedeptCode;
    private String operatedeptName;
    private String explanation;
    private BigDecimal changeRate;
    private BigDecimal closePrice;
    private BigDecimal accumAmount;
    private BigDecimal accumVolume;
    private BigDecimal buy;
    private BigDecimal sell;
    private BigDecimal net;
    private BigDecimal riseProbability3day;
    private Integer totalBuyerSalestimes3day;
    private BigDecimal changeType;
    private BigDecimal operatedeptCodeOld;
    private BigDecimal totalBuyrio;
    private BigDecimal totalSellrio;
    private String tradeId;
}
