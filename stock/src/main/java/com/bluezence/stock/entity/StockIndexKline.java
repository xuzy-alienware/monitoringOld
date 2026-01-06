package com.bluezence.stock.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@TableName("stock_index_kline")
@Data
public class StockIndexKline implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId
    private String code;
    private Integer tradeDay;
    private BigDecimal indexOpen;
    private BigDecimal indexClose;
    private BigDecimal indexMax;
    private BigDecimal indexMin;
    private Long tradeVolume;
    private BigDecimal tradeAmount;
    private BigDecimal indecreasePercent;
    private BigDecimal increasePercent;
    private BigDecimal increaseAmount;
    private BigDecimal turnoverRate;
}
