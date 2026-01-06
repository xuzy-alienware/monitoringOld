package com.bluezence.stock.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.bluezence.stock.constant.MacdStatusEnum;
import com.bluezence.stock.constant.MacdTrendStatusStatus;
import lombok.Data;

import java.math.BigDecimal;

@TableName("stock_choose")
@Data
public class StockChoose {

    private String code;
    private String name;
    private Integer tradeDay;

    private BigDecimal priceClose;
    private BigDecimal increasePercent;
    private BigDecimal linePercent;
    // 新增涨速
    private BigDecimal increaseSpeed;

    private String note;
    
    private Integer macdStatus;  // macd状态

    private Integer macdTrendStatus; // macd趋势状态

    private boolean upUp; // 是否上轨向上

    private boolean middleUp; // 是否中轨向上

    private boolean lowUp; // 是否下轨向上
    private BigDecimal upSpeed; // 上轨涨速

    private BigDecimal middleSpeed; // 中轨涨速

    private BigDecimal lowSpeed; // 下轨涨速

    private BigDecimal between; // 上下轨距离

    private BigDecimal distanceUp; // 最高价距离上轨

    private BigDecimal distanceMiddle; // 当前价距离中轨

    private BigDecimal distanceLow; // 最低价距离下轨

    private String trend;

    public StockChoose() {}

    public StockChoose(String code, String name, Integer tradeDay) {
        this.code = code;
        this.name = name;
        this.tradeDay = tradeDay;
    }

    public StockChoose(String code, String name, Integer tradeDay, BigDecimal priceClose, BigDecimal increasePercent,
                       BigDecimal linePercent) {
        this.code = code;
        this.name = name;
        this.tradeDay = tradeDay;
        this.priceClose = priceClose;
        this.increasePercent = increasePercent;
        this.linePercent = linePercent;
    }

    public StockChoose(String code, String name, Integer tradeDay, BigDecimal priceClose,
                       BigDecimal increasePercent, BigDecimal linePercent, BigDecimal increaseSpeed) {
        this.code = code;
        this.name = name;
        this.tradeDay = tradeDay;
        this.priceClose = priceClose;
        this.increasePercent = increasePercent;
        this.linePercent = linePercent;
        this.increaseSpeed = increaseSpeed;
    }

    public StockChoose(String code, String name, Integer tradeDay, BigDecimal priceClose,
                       BigDecimal increasePercent, BigDecimal linePercent, BigDecimal increaseSpeed, String note) {
        this.code = code;
        this.name = name;
        this.tradeDay = tradeDay;
        this.priceClose = priceClose;
        this.increasePercent = increasePercent;
        this.linePercent = linePercent;
        this.increaseSpeed = increaseSpeed;
        this.note = note;
    }

    @Override
    public String toString() {
//        if(priceClose==null ||increasePercent==null) {
//            System.out.println(code);
//
//        return "";
//        }
        return code + "_" + name + "_" + (priceClose==null?"null":
                priceClose.toString()) + "_(" + (increasePercent==null?"null":increasePercent.toString()) +
                "%)_(" + linePercent + "%)_(" + increaseSpeed + ")_(" + tradeDay + ")_" + trend;
    }



    /**
     * macdStatus;  // macd状态
     * macdTrendStatus; // macd趋势状态
     * isUpUp; // 是否上轨向上
     * isMiddleUp; // 是否中轨向上
     * isLowUp; // 是否下轨向上
     * upSpeed; // 上轨涨速
     * middleSpeed; // 中轨涨速
     * lowSpeed; // 下轨涨速
     * between; // 上下轨距离
     * distanceUp; // 最高价距离上轨
     * distanceMiddle; // 当前价距离中轨
     * distanceLow; // 最低价距离下轨
     * @return String
     */
    public String analyzeMacdResult() {
        return code + "_" + name + "_(" + (priceClose==null?"null": priceClose.toString()) + ")_("
                + MacdStatusEnum.getSymbolByStatus(this.macdStatus)
                + (macdStatus == MacdStatusEnum.RISE.getStatus() || macdStatus == MacdStatusEnum.FALL.getStatus() ?
                MacdTrendStatusStatus.getSymbolByStatus(this.macdTrendStatus) : "")  + ")_("
                + upUp + ")_("
                + middleUp + ")_("
                + lowUp + ")_("
                + (upSpeed==null?"null":upSpeed.toString()) + "%)_("
                + (middleSpeed==null?"null":middleSpeed.toString()) + "%)_("
                + (lowSpeed==null?"null":lowSpeed.toString()) + "%)_("
                + (distanceUp==null?"null":distanceUp.toString()) + ")_("
                + (distanceMiddle==null?"null":distanceMiddle.toString()) + ")_("
                + (distanceLow==null?"null":distanceLow.toString()) + ")_("
                + (between==null?"null":between.toString()) + ")";
    }

    public String appendResult() {
        return code + " " + name;
    }
}
