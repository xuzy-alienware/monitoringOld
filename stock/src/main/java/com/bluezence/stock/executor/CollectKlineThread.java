package com.bluezence.stock.executor;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.bluezence.stock.constant.RequestConstant;
import com.bluezence.stock.dto.CollectKlineResponse;
import com.bluezence.stock.entity.StockKline;
import com.bluezence.stock.mapper.StockKlineMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CollectKlineThread implements Runnable{

    StockKlineMapper stockKlineMapper;
    private final ObjectMapper objectMapper;
    private final RestTemplate restTemplate;

    private final Map<String, Object> stockMap;

    public CollectKlineThread(StockKlineMapper stockKlineMapper,
                              ObjectMapper objectMapper,
                              RestTemplate restTemplate,
                              Map<String, Object> stockMap) {
        this.stockKlineMapper = stockKlineMapper;
        this.objectMapper = objectMapper;
        this.restTemplate = restTemplate;
        this.stockMap = stockMap;
    }

    @Override
    public void run() {
        List<StockKline> inserts = new ArrayList<>();
        String url = String.format(RequestConstant.STOCK_KLINE, stockMap.get("market"), stockMap.get("code"));
        ResponseEntity<String> response = null;
        while (response == null) {
            try {
                response = restTemplate.getForEntity(url, String.class);
            } catch (Exception e) {
                e.printStackTrace();
                System.out.println("request error, sleep 30 seconds");
                try {
                    Thread.sleep(30*1000);
                } catch (InterruptedException ex) {
                    System.out.println("sleep error");
                }
            }
        }
        try {
            if (response.getStatusCodeValue() == RequestConstant.REQUEST_SUCCESS) {
                  String body = response.getBody();
                String result = body.substring(body.indexOf("(") + 1, body.indexOf(")"));
                CollectKlineResponse collectKlineResponse = objectMapper.readValue(result, CollectKlineResponse.class);
                List<String> klines = collectKlineResponse.getData().getKlines();

                for (String kline : klines) {
                    int batchSize = 1000;
                    if (inserts.size() >= batchSize) {
                        stockKlineMapper.batchInsert(inserts);
                        inserts.clear();
                    }
                    String[] infos = kline.split(",");
                    if (Integer.parseInt(infos[0].replace("-", "")) < 20250528) {
                        continue;
                    }
                    if (stockMap.get("trade_day") != null && Integer.parseInt(infos[0].replace("-", "")) <= (Integer)stockMap.get("trade_day")) {
                        continue;
                    }
                    // 涨跌幅、振幅、换手率大于1000直接过滤
                    if (Math.abs(Double.parseDouble(infos[7])) > 1000 ||
                            Math.abs(Double.parseDouble(infos[8])) > 1000 ||
                            Math.abs(Double.parseDouble(infos[10])) > 1000) {
                        continue;
                    }
                    StockKline stockKline = new StockKline();
                    stockKline.setTradeDay(Integer.valueOf(infos[0].replace("-", "")));
                    stockKline.setCode((String) stockMap.get("code"));
                    stockKline.setPriceOpen(BigDecimal.valueOf(Double.parseDouble(infos[1])));
                    stockKline.setPriceClose(BigDecimal.valueOf(Double.parseDouble(infos[2])));
                    stockKline.setPriceMax(BigDecimal.valueOf(Double.parseDouble(infos[3])));
                    stockKline.setPriceMin(BigDecimal.valueOf(Double.parseDouble(infos[4])));
                    stockKline.setTradeVolume(Long.valueOf(infos[5]));
                    stockKline.setTradeAmount(BigDecimal.valueOf(Double.parseDouble(infos[6])));
                    stockKline.setIndecreasePercent(BigDecimal.valueOf(Double.parseDouble(infos[7])));
                    stockKline.setIncreasePercent(BigDecimal.valueOf(Double.parseDouble(infos[8])));
                    stockKline.setIncreaseAmount(BigDecimal.valueOf(Double.parseDouble(infos[9])));
                    stockKline.setTurnoverRate(BigDecimal.valueOf(Double.parseDouble(infos[10])));
                    inserts.add(stockKline);
                }
                if (CollectionUtils.isNotEmpty(inserts)) {
                    stockKlineMapper.batchInsert(inserts);
                    inserts.clear();
                }
            } else {
                System.out.println("Request Error: code is " + stockMap.get("code"));
            }
        } catch (NumberFormatException | IOException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        } catch (Exception e) {
            e.printStackTrace();
            inserts.forEach(item -> {
                if (item.getIndecreasePercent().doubleValue() > 1000){
                    System.out.println(item);
                }
                if (item.getIncreasePercent().doubleValue() > 1000){
                    System.out.println(item);
                }
                if (item.getTurnoverRate().doubleValue() > 1000){
                    System.out.println(item);
                }
            });
        }
    }
}
