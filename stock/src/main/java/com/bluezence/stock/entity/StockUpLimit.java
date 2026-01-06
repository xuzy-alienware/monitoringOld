package com.bluezence.stock.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

@TableName("stock_up_limit")
@Data
public class StockUpLimit {

    private static final long serialVersionUID = 1L;

    private String code;

    private Integer tradeDay;

    private Integer volume;

    private Integer volumeOpen;

    private BigDecimal volumePercent;

    private BigDecimal increaseOpenPercent;

    private BigDecimal increaseClosePercent;

}
