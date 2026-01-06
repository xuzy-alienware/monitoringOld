package com.bluezence.stock.executor;

import com.bluezence.stock.constant.RequestConstant;
import com.bluezence.stock.dto.CollectTrendsResponse;
import com.bluezence.stock.entity.StockTrends;
import com.bluezence.stock.mapper.StockCurrentMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class CollectCurrentThread implements Runnable{

    private final StockCurrentMapper stockCurrentMapper;
    private final ObjectMapper objectMapper;
    private final RestTemplate restTemplate;
    private final Map<String, Object> stockMap;

    public CollectCurrentThread(StockCurrentMapper stockCurrentMapper,
                                ObjectMapper objectMapper,
                                RestTemplate restTemplate,
                                Map<String, Object> stockMap) {
        this.stockCurrentMapper = stockCurrentMapper;
        this.objectMapper = objectMapper;
        this.restTemplate = restTemplate;
        this.stockMap = stockMap;
    }

    @Override
    public void run() {
        String url = String.format(RequestConstant.STOCK_CURRENT, stockMap.get("market"), stockMap.get("code"));
        ResponseEntity<String> response = null;
        while (response == null) {
            try {
                response = restTemplate.getForEntity(url, String.class);
            } catch (Exception e) {
                System.out.println("request error, sleep 5 seconds");
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException ex) {
                    System.out.println("sleep error");
                }
            }
        }
        try {
            if (response.getStatusCodeValue() == RequestConstant.REQUEST_SUCCESS) {
                String body = response.getBody();
                String result = body.substring(body.indexOf("(") + 1, body.indexOf(")"));
                CollectTrendsResponse collectKlineResponse = objectMapper.readValue(result, CollectTrendsResponse.class);
                List<String> trends = collectKlineResponse.getData().getTrends();
                for (String trend : trends) {
                    String[] infos = trend.split(",");
                    int day = Integer.parseInt(infos[0].split(" ")[0].replace("-", ""));
                    int time = Integer.parseInt(infos[0].split(" ")[1].replace(":", ""));
                    StockTrends stockCurrent = new StockTrends();
                    stockCurrent.setCode((String) stockMap.get("code"));
                    stockCurrent.setTradeDay(day);
                    stockCurrent.setTradeTime(time);
                    stockCurrent.setPriceFirst(BigDecimal.valueOf(Double.parseDouble(infos[1])));
                    stockCurrent.setPriceLast(BigDecimal.valueOf(Double.parseDouble(infos[2])));
                    stockCurrent.setPriceMax(BigDecimal.valueOf(Double.parseDouble(infos[3])));
                    stockCurrent.setPriceMin(BigDecimal.valueOf(Double.parseDouble(infos[4])));
//                    stockCurrent.setVolume(Integer.valueOf(infos[5]));
//                    stockCurrent.setAmount(BigDecimal.valueOf(Double.valueOf(infos[6])));
                    stockCurrent.setAverage(BigDecimal.valueOf(Double.parseDouble(infos[7])));
                    stockCurrentMapper.insertOrUpdateCurrent(stockCurrent);
                }
            } else {
                System.out.println("Request Error: code is " + stockMap.get("code"));
            }
        } catch (NumberFormatException | IOException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
