package com.bluezence.stock.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("stock_technical_index")
public class StockTechnicalIndex {

    private String code;

    private Integer tradeDay;

    private BigDecimal average5;

    private BigDecimal average10;

    private BigDecimal average20;

    private BigDecimal average60;

    private BigDecimal upBoll;

    private BigDecimal lowBoll;

    private BigDecimal dif;

    private BigDecimal dea;

    private BigDecimal macd;
}
