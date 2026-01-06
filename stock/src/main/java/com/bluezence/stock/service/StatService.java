package com.bluezence.stock.service;

import com.alibaba.fastjson2.JSON;
import com.bluezence.stock.constant.NumberConstant;
import com.bluezence.stock.constant.RedisKeyConstant;
import com.bluezence.stock.dto.CollectTrendsResponse;
import com.bluezence.stock.dto.CollectTrendsResults;
import com.bluezence.stock.entity.StockDivide;
import com.bluezence.stock.entity.StockUpLimit;
import com.bluezence.stock.mail.MailRequest;
import com.bluezence.stock.mapper.StockDivideMapper;
import com.bluezence.stock.mapper.StockUpLimitMapper;
import com.bluezence.stock.utils.DateUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class StatService {

    @Autowired
    private StockUpLimitMapper stockUpLimitMapper;
    @Autowired
    private StockDivideMapper stockDivideMapper;

    @Autowired
    private StockOpenService stockOpenService;

    @Autowired
    private RedisTemplate redisTemplate;
    @Autowired
    private SendMailService sendMailService;
    @Value("${spring.mail.to}")
    private String email_to;

    /**
     * 盘后统计当天的涨停股票
     * 统计涨停股票的涨停价的总成交量
     * @param response response
     */
    public void statUpLimit(String response) {
        String result = response;
        try {
            result = response.substring(response.indexOf("(") + 1, response.indexOf(")"));
            CollectTrendsResponse collectKlineResponse = JSON.parseObject(result, CollectTrendsResponse.class);
            CollectTrendsResults results = collectKlineResponse.getData();
            // 昨日收盘价
            BigDecimal preClose = results.getPreClose();
            int upPercent = 110;
            String code = results.getCode();
            if (code.startsWith("30") || code.startsWith("688")) {
                upPercent = 120;
            }
            // 涨停价
            BigDecimal upLimitPrice = preClose.multiply(BigDecimal.valueOf(upPercent)).divide(BigDecimal.valueOf(100), 2,
                    RoundingMode.HALF_UP);
//            if (!code.startsWith("00") && !code.startsWith("60")) {
//                return;
//            }
            List<String> trends = results.getTrends();
            if (trends.size() < 241) {
                return;
            }
            String closeInfo = trends.get(240);
            // 如果最后不是涨停价，跳过
            if (!BigDecimal.valueOf(Double.valueOf(closeInfo.split(",")[2])).setScale(2).equals(upLimitPrice)) {
                return;
            }
            int topVolume = 0;
            for (String trend : trends) {
                String[] columns = trend.split(",");

                BigDecimal priceLast = BigDecimal.valueOf(Double.parseDouble(columns[2])).setScale(2);
                long volume = Integer.parseInt(columns[5]);
                if (priceLast.equals(upLimitPrice)) {
                    topVolume += volume;
                }
            }
            StockUpLimit limit = new StockUpLimit();
            limit.setCode(code);
            limit.setTradeDay(stockOpenService.getCurrentTradeDay());
            limit.setVolume(topVolume);
            stockUpLimitMapper.insertOrUpdateUpLimit(limit);
            System.out.println("code[" + code + "]:" + topVolume);
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println(result);
        }
    }

    /**
     * 将涨停股从mysql查询出来保存倒redis
     */
    public void setLimitCache() {
        List<StockUpLimit> limits = stockUpLimitMapper.queryStockUpLimits(stockOpenService.getCurrentTradeDay());
        String limitString = JSON.toJSONString(limits);
        ValueOperations<String, String> value = redisTemplate.opsForValue();
        value.set(RedisKeyConstant.KEY_STOCK_UP_LIMIT, limitString);
    }

    /**
     * 将细分行业保存倒redis
     */
    public void setDivideCache() {
        List<StockDivide> divides = stockDivideMapper.queryAll();
        String divideString = JSON.toJSONString(divides);
        ValueOperations<String, String> value = redisTemplate.opsForValue();
        value.set(RedisKeyConstant.KEY_STOCK_DIVIDE, divideString);
    }

    /**
     * 将指定交易日的涨停股票信息加到Redis
     * @param tradeDay tradeDay
     */
    public void setLimitCache(int tradeDay) {
        List<StockUpLimit> limits = stockUpLimitMapper.queryStockUpLimits(tradeDay);
        String limitString = JSON.toJSONString(limits);
        ValueOperations<String, String> value = redisTemplate.opsForValue();
        value.set(RedisKeyConstant.KEY_STOCK_UP_LIMIT, limitString);
    }

    /**
     * 涨停股票在盘前议价和第一分钟的成交量
     * @param response response
     */
    public void statLimitRemind(String response, int flag) {
        ValueOperations<String, String> value = redisTemplate.opsForValue();
        String limitString = value.get(RedisKeyConstant.KEY_STOCK_UP_LIMIT);
        List<StockUpLimit> limits = JSON.parseArray(limitString, StockUpLimit.class);
        String result;
        try {
            result = response.substring(response.indexOf("(") + 1, response.indexOf(")"));
            CollectTrendsResponse collectKlineResponse = JSON.parseObject(result, CollectTrendsResponse.class);
            CollectTrendsResults results = collectKlineResponse.getData();
            String code = results.getCode();
            BigDecimal preClose = results.getPreClose();
            limits = limits.stream().filter(limit -> limit.getCode().equals(code)).collect(Collectors.toList());
            if (limits.size() == 0) {
                return;
            }
            if (!code.startsWith("00") && !code.startsWith("60")) {
                return;
            }
            List<String> trends = results.getTrends();
            if (trends.size() < 2) {
                return;
            }

            // 930的成交量+931的成交量
            int volume30 = Integer.parseInt(trends.get(0).split(",")[5]);
            int volume31 = Integer.parseInt(trends.get(1).split(",")[5]);
            BigDecimal priceLast = BigDecimal.valueOf(Double.parseDouble(trends.get(1).split(",")[2]));
            int volume = volume30 + volume31;

            // 上个交易日的成交量
            int volumeLast = limits.get(0).getVolume();
            BigDecimal volumeDecimal = BigDecimal.valueOf(volume);
            BigDecimal volumeLastDecimal = BigDecimal.valueOf(volumeLast);
            BigDecimal percent = volumeDecimal.divide(volumeLastDecimal, 2, RoundingMode.HALF_UP);

            StockUpLimit stockUpLimit = new StockUpLimit();
            stockUpLimit.setCode(code);
            stockUpLimit.setTradeDay(stockOpenService.getPreviousTradeDay());
            stockUpLimit.setVolumeOpen(volume);
            stockUpLimit.setVolumePercent(percent);
            stockUpLimit.setIncreaseOpenPercent(BigDecimal.valueOf(Double.parseDouble(trends.get(0).split(",")[1]))
                    .subtract(preClose).multiply(BigDecimal.valueOf(100)).divide(preClose, 2, RoundingMode.HALF_UP));
            if (flag == NumberConstant.ZERO) {
//                if (percent.doubleValue() <= 80) {
//                    String mailInfo = code + "_" + volume + "_" + volumeLast + "_" + percent.doubleValue() +
//                            "%" + "_" + priceLast.subtract(preClose).multiply(BigDecimal.valueOf(100)).divide(preClose, 2
//                            , RoundingMode.HALF_UP) + "%";
//                    MailRequest mailRequest = new MailRequest();
//                    mailRequest.setSendTo(email_to);
//                    mailRequest.setSubject(mailInfo);
//                    mailRequest.setText(mailInfo);
//                    System.out.println(mailInfo);
//                    boolean is_send = false;
//                    while(!is_send) {
//                        try {
//                            sendMailService.sendSimpleMail(mailRequest);
//                            is_send = true;
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                            System.out.println("send fail, then resend.");
//                        }
//                    }
//                }
            } else if (flag == NumberConstant.ONE) {
                stockUpLimit.setIncreaseClosePercent(BigDecimal.valueOf(Double.parseDouble(trends.get(240).split(",")[2]))
                        .subtract(preClose).multiply(BigDecimal.valueOf(100)).divide(preClose, 2, RoundingMode.HALF_UP));
                stockUpLimitMapper.updateLimitRepair(stockUpLimit);
            }
            stockUpLimitMapper.updateLimitRepair(stockUpLimit);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
