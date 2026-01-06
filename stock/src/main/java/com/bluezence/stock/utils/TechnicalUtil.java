package com.bluezence.stock.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * 技术指标工具类
 */
public class TechnicalUtil {

    /**
     * boll线上轨
     * @param list list
     * @return BigDecimal
     */
    public static BigDecimal upBoll(List<BigDecimal> list) {
        return BigDecimal.valueOf(MathUtil.calculateAverage(list)+2*MathUtil.standardDeviation(list));
    }

    /**
     * boll下轨
     * @param list list
     * @return BigDecimal
     */
    public static BigDecimal lowBoll(List<BigDecimal> list) {
        return BigDecimal.valueOf(MathUtil.calculateAverage(list)-2*MathUtil.standardDeviation(list));
    }

    /**
     * 移动平均线
     * @param num 天
     * @param xn 当天收盘价
     * @param ema_1 昨日ema
     * @return BigDecimal
     */
    public static BigDecimal ema(int num, BigDecimal xn, BigDecimal ema_1) {
        return ema_1.multiply(BigDecimal.valueOf(num-1)).divide(BigDecimal.valueOf(num+1), 3, RoundingMode.HALF_UP)
                .add(xn.multiply(BigDecimal.valueOf(2)).divide(BigDecimal.valueOf(num+1), 3, RoundingMode.HALF_UP));
    }

    /**
     * macd的dif
     * 今日EMA12-今日EMA26
     * @param n1 默认12日均线
     * @param n2 默认26日均线
     * @param xn 当天收盘价
     * @param ema_1_12 前一日ema
     * @param ema_1_26 前一日ema
     * @return dif
     */
    public static BigDecimal dif(int n1, int n2, BigDecimal xn, BigDecimal ema_1_12, BigDecimal ema_1_26) {
        return ema(n1, xn, ema_1_12).subtract(ema(n2, xn, ema_1_26));
    }

    /**
     * macd的dea
     * @param n1 默认12日均线
     * @param n2 默认26日均线
     * @param n3 默认9日均线
     * @param xn 当天收盘价
     * @param ema_1_12 昨日ema
     * @param ema_1_26 昨日ema
     * @param dea_1 昨日dea
     * @return dea
     */
    public static BigDecimal dea(int n1, int n2, int n3, BigDecimal xn, BigDecimal ema_1_12, BigDecimal ema_1_26,
                                 BigDecimal dea_1) {
        return ema(n3, dif(n1, n2, xn, ema_1_12, ema_1_26), dea_1);
    }

    /**
     * 计算macd
     * @param dif dif
     * @param dea dea
     * @return macd
     */
    public static BigDecimal macd(BigDecimal dif, BigDecimal dea) {
        return dif.subtract(dea).multiply(BigDecimal.valueOf(2));
    }

}
