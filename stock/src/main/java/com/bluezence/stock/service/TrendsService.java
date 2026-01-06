package com.bluezence.stock.service;

import com.alibaba.fastjson2.JSON;
import com.bluezence.stock.constant.NumberConstant;
import com.bluezence.stock.dto.CollectTrendsResponse;
import com.bluezence.stock.dto.CollectTrendsResults;
import com.bluezence.stock.entity.StockTrends;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
public class TrendsService {

    public void analyzeTrends(String response) {
        String result = response.substring(response.indexOf("(") + 1, response.indexOf(")"));
        CollectTrendsResponse collectKlineResponse = JSON.parseObject(result, CollectTrendsResponse.class);
        CollectTrendsResults results = collectKlineResponse.getData();
        // 昨日收盘价
        BigDecimal preClose = results.getPreClose();
        String code = results.getCode();
        // 涨停价
        BigDecimal top = preClose.multiply(BigDecimal.valueOf(1.1)).setScale(2, RoundingMode.HALF_UP);
        List<String> trends = results.getTrends();
        List<StockTrends> stockTrends = new ArrayList<>();

        StringBuffer sb = new StringBuffer("code[" + code + "]:");

        // 初始化最低价和最低价时间
        // 初始化最高价和最高价时间
        // 初始化价格阈值
        BigDecimal min = null;
        BigDecimal max = null;
        BigDecimal backMin = null;
        int minMinute = 930;
        int maxMinute = 930;
        int backMinute = 930;
        // 最高价时的成交量
        long volumeAtMax = 0;
        double upPercentLimit = 0;

        for (String trend : trends) {
            String[] columns = trend.split(",");
            // 0: yyyy-MM-dd HH:mm
            // 1: price_first 第一笔交易
            // 2: price_last 最后一笔交易
            // 3: price_max 阶段最高价
            // 4: price_min 阶段最低价
            // 5: volume 成交量
            // 6: amount 成交额
            // 7: average 平均价
            String tradeDay = columns[0].split(" ")[0].replace("-", "");
            String tradeTime = columns[0].split(" ")[1].replace(":", "");
            BigDecimal priceFirst = BigDecimal.valueOf(Double.parseDouble(columns[1]));
            BigDecimal priceLast = BigDecimal.valueOf(Double.parseDouble(columns[2]));
            BigDecimal priceMax = BigDecimal.valueOf(Double.parseDouble(columns[3]));
            BigDecimal priceMin = BigDecimal.valueOf(Double.parseDouble(columns[4]));
            long volume = Long.parseLong(columns[5]);
            double amount = Double.parseDouble(columns[6]);
            BigDecimal average = BigDecimal.valueOf(Double.parseDouble(columns[7]));
            StockTrends stockTrend = new StockTrends();
            stockTrend.setCode(code);
            stockTrend.setTradeDay(Integer.parseInt(tradeDay));
            stockTrend.setTradeTime(Integer.parseInt(tradeTime));
            stockTrend.setPriceFirst(priceFirst);
            stockTrend.setPriceLast(priceLast);
            stockTrend.setPriceMax(priceMax);
            stockTrend.setPriceMin(priceMin);
            stockTrend.setVolume(volume);
            stockTrend.setAmount(amount);
            stockTrend.setAverage(average);
//            stockTrends.add(stockTrend);
//            System.out.println(stockTrend);
            // 开始分析
            // 如果是9：30 初始化最高价，最低价
            if (Integer.parseInt(tradeTime)==930) {
                max = priceFirst;
                min = priceFirst;
                backMin = priceLast;
                upPercentLimit = getPricePercentUpLimit(min, preClose);
            }
            // 调整回升
            if (Integer.parseInt(tradeTime) > backMinute
                    && backMinute != 930
                    && backMin.compareTo(max) < 0
                    && priceLast.compareTo(max) >= 0
                    && volume >= volumeAtMax*0.666
            ) {
//                System.out.println("调整后超越前高：code[" + code + "],time[" + tradeTime + "]");
                sb.append("--[调整后超越前高]").append(tradeTime);
            }
            if (priceLast.compareTo(min) < 0) {
                min = priceLast;
                minMinute = Integer.parseInt(tradeTime);
                // 最低价变化，涨幅也要变化
                upPercentLimit = getPricePercentUpLimit(min, preClose);
            }
            if (priceLast.compareTo(max) > 0) {
                max = priceLast;
                backMin = priceLast; // 调整价格
                maxMinute = Integer.parseInt(tradeTime);
                backMinute = Integer.parseInt(tradeTime);
                volumeAtMax = volume; // 最高价时的成交量

                if (getIncreasePercent(priceLast, preClose) > 9) {
                    break;
                }

                // 如果最高价已超出一个等级， 向上涨幅限制和调整涨幅限制都要上移
                if (upPercentLimit == NumberConstant.PRICE_PERCENT2_8) {
                    // 原本2.8 现在涨超4.3， 则上行改为4.3
                    if (getIncreasePercent(priceLast, preClose) > NumberConstant.PRICE_PERCENT7_1) {
                        upPercentLimit = NumberConstant.PRICE_PERCENT7_1;
                    } else if (getIncreasePercent(priceLast, preClose) > NumberConstant.PRICE_PERCENT5_7) {
                        upPercentLimit = NumberConstant.PRICE_PERCENT5_7;
                    } else if (getIncreasePercent(priceLast, preClose) > NumberConstant.PRICE_PERCENT4_3) {
                        upPercentLimit = NumberConstant.PRICE_PERCENT4_3;
                    }
                } else if (upPercentLimit == NumberConstant.PRICE_PERCENT4_3) {
                    if (getIncreasePercent(priceLast, preClose) > NumberConstant.PRICE_PERCENT7_1) {
                        upPercentLimit = NumberConstant.PRICE_PERCENT7_1;
                    } else if (getIncreasePercent(priceLast, preClose) > NumberConstant.PRICE_PERCENT5_7) {
                        upPercentLimit = NumberConstant.PRICE_PERCENT5_7;
                    }
                } else if (upPercentLimit == NumberConstant.PRICE_PERCENT5_7) {
                    if (getIncreasePercent(priceLast, preClose) > NumberConstant.PRICE_PERCENT7_1) {
                        upPercentLimit = NumberConstant.PRICE_PERCENT7_1;
                    }
                }
            }
            // 不是开盘即跌，当前价低于了最高价，回调，设置回调价格
            if (minMinute != maxMinute && priceLast.compareTo(max) < 0
                    && getIncreasePercent(max, preClose) > upPercentLimit
                    && priceLast.compareTo(backMin) < 0) {
                backMin = priceLast;
                backMinute = Integer.parseInt(tradeTime);
                if (getIncreasePercent(backMin, preClose) < getPricePercentDownLimit(upPercentLimit)) {
//                    System.out.println("跌破下方支撑：code[" + code + "],time[" + tradeTime + "]");
//                    sb.append("--[跌破下方支撑]" + tradeTime);
                    break;
                }
            }
        }
        if (!sb.toString().endsWith(":")) {
            System.out.println(sb);
        }

    }

    /**
     * 根据股价位置得到对应的上升阈值（此处为沪深比例，ST及创业板，科创板后续更新，需做嘴硬的/2.*2）
     * @param min 拉升的最低位置
     * @param preClose 昨日收盘价
     * @return double
     */
    private double getPricePercentUpLimit(BigDecimal min, BigDecimal preClose) {
        if (min.compareTo(preClose) < 0) {
            return NumberConstant.PRICE_PERCENT2_8;
        } else if (min.subtract(preClose).multiply(BigDecimal.valueOf(100)).divide(preClose, 2, RoundingMode.FLOOR).floatValue() < NumberConstant.PRICE_PERCENT2_8) {
            return NumberConstant.PRICE_PERCENT4_3;
        } else if (min.subtract(preClose).multiply(BigDecimal.valueOf(100)).divide(preClose, 2, RoundingMode.FLOOR).floatValue() < NumberConstant.PRICE_PERCENT4_3) {
            return NumberConstant.PRICE_PERCENT5_7;
        } else {
            return NumberConstant.PRICE_PERCENT7_1;
        }
    }

    /**
     *
     * @param upLimit upLimit
     * @return double
     */
    private double getPricePercentDownLimit(double upLimit) {
        if (upLimit == NumberConstant.PRICE_PERCENT2_8) {
            return NumberConstant.PRICE_PERCENT1_4;
        } else if (upLimit == NumberConstant.PRICE_PERCENT4_3) {
            return NumberConstant.PRICE_PERCENT2_8;
        } else if (upLimit == NumberConstant.PRICE_PERCENT5_7) {
            return NumberConstant.PRICE_PERCENT4_3;
        }  else if (upLimit == NumberConstant.PRICE_PERCENT7_1) {
            return NumberConstant.PRICE_PERCENT5_7;
        }
        return 0;
    }

    /**
     * 当前涨幅
     * @param priceNow priceNow
     * @param preClose preClose
     * @return double
     */
    private double getIncreasePercent(BigDecimal priceNow, BigDecimal preClose) {
        return priceNow.subtract(preClose).multiply(BigDecimal.valueOf(100)).divide(preClose, 2,
                RoundingMode.HALF_UP).doubleValue();
    }

//    /**
//     * 获取新的涨幅限制
//     * 如果最高价已经涨超下个限制，则限制为下下个限制
//     *
//     * @param currentLimit currentLimit
//     * @param newLimit newLimit
//     * @return double
//     */
//    private double getNewPricePercentLimit(BigDecimal currentLimit, BigDecimal newLimit, ) {
//        // 水下涨幅超越限制为2.8，但是直接涨超
//        if (currentLimit.equals(NumberConstant.PRICE_PERCENT2_8) && ) {
//        }
//    }
}
