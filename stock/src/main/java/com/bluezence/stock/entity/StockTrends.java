package com.bluezence.stock.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@TableName("stock_trends")
@Data
public class StockTrends implements Serializable {

    private static final long serialVersionUID = 1L;

    private String code;

    private Integer tradeDay;

    private Integer tradeTime;

    private BigDecimal priceFirst;

    private BigDecimal priceLast;

    private BigDecimal priceMax;

    private BigDecimal priceMin;

    private Long volume;

    private double amount;

    private BigDecimal average;

}
