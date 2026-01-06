package com.bluezence.stock.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * @author xuzy
 */
public class MathUtil {

    /**
     * 方差s^2=[(x1-x)^2 +...(xn-x)^2]/n 或者s^2=[(x1-x)^2 +...(xn-x)^2]/(n-1)
     */

    public static double variance(List<BigDecimal> x) {
        // 求平均值
        BigDecimal dAve = BigDecimal.valueOf(calculateAverage(x));
        BigDecimal dVar = BigDecimal.valueOf(0);
        // 求方差
        for (BigDecimal bigDecimal : x) {
            dVar = dVar.add(bigDecimal.subtract(dAve).multiply(bigDecimal.subtract(dAve)));
        }
        return dVar.divide(BigDecimal.valueOf(x.size()), 3, RoundingMode.HALF_UP).doubleValue();
    }

    /**
     * 标准差=方差的开平方
     */
    public static double standardDeviation(List<BigDecimal> x) {
        return Math.sqrt(variance(x));
    }

    /**
     * 平均数,保留32位小数
     * 
     * @param x
     *            number list
     * @return double
     */
    public static double calculateAverage(List<BigDecimal> x) {
        BigDecimal all = BigDecimal.valueOf(0);
        for (BigDecimal a : x) {
            all = all.add(a);
        }
        return all.divide(BigDecimal.valueOf(x.size()), 3, RoundingMode.HALF_UP).doubleValue();
    }
}
