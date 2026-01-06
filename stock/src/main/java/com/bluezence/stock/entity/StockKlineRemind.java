package com.bluezence.stock.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * <p>
 * 
 * </p>
 *
 * @author xuzhenyu
 * @since 2022-11-27
 */
@TableName("stock_kline_remind")
@Data
public class StockKlineRemind implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer tradeDay;
    private String code;
    private BigDecimal priceOpen;
    private BigDecimal priceClose;
    private BigDecimal priceMax;
    private BigDecimal priceMin;
    private BigDecimal increasePercent;
    private BigDecimal increaseSpeed;
    private BigDecimal increaseAmount;
    private Long tradeVolume;
    private BigDecimal tradeAmount;
    private BigDecimal indecreasePercent;
    private BigDecimal turnoverRate;
    // 市值
    private BigDecimal marketValue;
    // 阳线
    private Boolean yangBig;
    private Boolean yangMiddle;
    private Boolean yangSmall;
    // 阴线
    private Boolean yinBig;
    private Boolean yinMiddle;
    private Boolean yinSmall;
    // 阶段变化
    private Boolean stageUp;
    private BigDecimal stageUpClose;
    private BigDecimal stageUpMax;
    private Boolean stageLow;
    private BigDecimal stageLowClose;
    private BigDecimal stageLowMax;
}
