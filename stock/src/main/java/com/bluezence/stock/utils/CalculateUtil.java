package com.bluezence.stock.utils;

import com.bluezence.stock.constant.NumberConstant;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class CalculateUtil {

    public static boolean isBigYang(BigDecimal nowPrice, BigDecimal increase, BigDecimal openPrice) {
        BigDecimal yesterdayClosePrice = nowPrice.subtract(increase);
        double percent =
                nowPrice.subtract(openPrice).multiply(BigDecimal.valueOf(100)).divide(yesterdayClosePrice
                        , 2, RoundingMode.FLOOR).doubleValue();
        return percent >= NumberConstant.DIVIDING_MIDDLE_BIG;
    }

    public static boolean isMiddleYang(BigDecimal nowPrice, BigDecimal increase, BigDecimal openPrice) {
        BigDecimal yesterdayClosePrice = nowPrice.subtract(increase);
        double percent =
                nowPrice.subtract(openPrice).multiply(BigDecimal.valueOf(100)).divide(yesterdayClosePrice
                        , 2, RoundingMode.FLOOR).doubleValue();
        return percent >= NumberConstant.DIVIDING_SMALL_MIDDLE && percent < NumberConstant.DIVIDING_MIDDLE_BIG;
    }

    public static boolean isSmallYang(BigDecimal nowPrice, BigDecimal increase, BigDecimal openPrice) {
        BigDecimal yesterdayClosePrice = nowPrice.subtract(increase);
        double percent =
                nowPrice.subtract(openPrice).multiply(BigDecimal.valueOf(100)).divide(yesterdayClosePrice
                        , 2, RoundingMode.FLOOR).doubleValue();
        return percent >= 0 && percent < NumberConstant.DIVIDING_SMALL_MIDDLE;
    }

    public static boolean isSmallYin(BigDecimal nowPrice, BigDecimal increase, BigDecimal openPrice) {
        BigDecimal yesterdayClosePrice = nowPrice.subtract(increase);
        double percent =
                nowPrice.subtract(openPrice).multiply(BigDecimal.valueOf(100)).divide(yesterdayClosePrice
                        , 2, RoundingMode.FLOOR).doubleValue();
        return percent < 0 && percent > -NumberConstant.DIVIDING_SMALL_MIDDLE;
    }

    public static boolean isMiddleYin(BigDecimal nowPrice, BigDecimal increase, BigDecimal openPrice) {
        BigDecimal yesterdayClosePrice = nowPrice.subtract(increase);
        double percent =
                nowPrice.subtract(openPrice).multiply(BigDecimal.valueOf(100)).divide(yesterdayClosePrice
                        , 2, RoundingMode.FLOOR).doubleValue();
        return percent <= -NumberConstant.DIVIDING_SMALL_MIDDLE && percent > -NumberConstant.DIVIDING_MIDDLE_BIG;
    }

    public static boolean isBigYin(BigDecimal nowPrice, BigDecimal increase, BigDecimal openPrice) {
        BigDecimal yesterdayClosePrice = nowPrice.subtract(increase);
        double percent =
                nowPrice.subtract(openPrice).multiply(BigDecimal.valueOf(100)).divide(yesterdayClosePrice
                        , 2, RoundingMode.FLOOR).doubleValue();
        return percent <= -NumberConstant.DIVIDING_MIDDLE_BIG;
    }

}
