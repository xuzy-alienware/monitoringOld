package com.bluezence.stock.service;

import com.bluezence.stock.constant.RequestConstant;
import com.bluezence.stock.dto.CollectAllWinnerListResponse;
import com.bluezence.stock.dto.CollectWinnerListResponse;
import com.bluezence.stock.entity.StockInfo;
import com.bluezence.stock.entity.StockWinnerList;
import com.bluezence.stock.mapper.StockWinnerListMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
public class CollectWinnerService {

    @Autowired
    private StockInfoService stockInfoService;

    @Autowired
    private StockKlineService stockKlineService;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private StockWinnerListMapper stockWinnerListMapper;

    /**
     * 采集最新股价
     */
    public void collectAllWinnerList(String code, String tradeDay) {
        // 拿到所有上市公司的信息
        List<StockInfo> all = stockInfoService.getStockInfos(code);

        // 遍历列表，查询到各自所有的K线交易日
        all.forEach(info -> {
            try {
                String allUrl = String.format(RequestConstant.STOCK_WINNER_LIST_ALL, info.getCode());
                ResponseEntity<String> allResponse = null;
                while (allResponse == null) {
                    try {
                        allResponse = restTemplate.getForEntity(allUrl, String.class);
                        if (allResponse.getStatusCodeValue() == RequestConstant.REQUEST_SUCCESS) {
                            String allBody = allResponse.getBody();
                            if (allBody == null) {
                                System.out.println(info.getCode() + "--" + ":getAll body is null");
                                continue;
                            }
//                            System.out.println(info.getCode() + "--" + allBody);
                            String allResult = allBody.substring(allBody.indexOf("(") + 1, allBody.lastIndexOf(")"));
                            CollectAllWinnerListResponse allResultObj = objectMapper.readValue(allResult,
                                    CollectAllWinnerListResponse.class);
                            if (allResultObj == null || allResultObj.getResult() == null) {
                                continue;
                            }
                            List<Map<String, Object>> allRecords = allResultObj.getResult().getData();
                            allRecords.forEach(allRecord -> {
                                if (tradeDay == null || tradeDay.equals(((String) allRecord.get("TRADE_DATE")).substring(0, 10))) {
                                    String url = String.format(RequestConstant.STOCK_WINNER_LIST_BUYER,
                                            ((String) allRecord.get("TRADE_DATE")).substring(0, 10),
                                            info.getCode());
                                    ResponseEntity<String> response = null;
                                    while (response == null) {
                                        try {
                                            response = restTemplate.getForEntity(url, String.class);
                                            if (response.getStatusCodeValue() == RequestConstant.REQUEST_SUCCESS) {
                                                String body = response.getBody();
                                                if (body == null) {
                                                    System.out.println(info.getCode() + "--" + allRecord.get("TRADE_DATE") +
                                                            ":body is null");
                                                    continue;
                                                }
                                                String result = body.substring(body.indexOf("(") + 1, body.lastIndexOf(")"));
                                                try {
                                                    CollectWinnerListResponse resultObj = objectMapper.readValue(result, CollectWinnerListResponse.class);
//                                                    System.out.println(info.getCode() + "--" + allRecord.get("TRADE_DATE") + "--" + result);
                                                    if (resultObj == null || resultObj.getResult() == null) {
                                                        continue;
                                                    }
                                                    List<Map<String, Object>> records = resultObj.getResult().getData();
                                                    records.forEach(record -> {
                                                        StockWinnerList winner = new StockWinnerList();
                                                        winner.setCode(info.getCode());
                                                        winner.setTradeDay(Integer.parseInt(allRecord.get("TRADE_DATE").toString().substring(0, 10).replaceAll("-", "")));
                                                        winner.setIsbuy(true);
                                                        winner.setSecucode((String) record.get("SECUCODE"));
                                                        winner.setOperatedeptCode((String) record.get("OPERATEDEPT_CODE"));
                                                        winner.setOperatedeptName((String) record.get("OPERATEDEPT_NAME"));
                                                        winner.setExplanation((String) record.get("EXPLANATION"));
                                                        winner.setChangeRate(BigDecimal.valueOf(Double.parseDouble(record.get("CHANGE_RATE").toString())));
                                                        winner.setClosePrice(BigDecimal.valueOf(Double.parseDouble(record.get("CLOSE_PRICE").toString())));
                                                        winner.setAccumAmount(BigDecimal.valueOf(Double.parseDouble(record.get("ACCUM_AMOUNT").toString())));
                                                        winner.setAccumVolume(BigDecimal.valueOf(Double.parseDouble(record.get("ACCUM_VOLUME").toString())));
                                                        winner.setBuy(record.get("BUY") == null ? null : BigDecimal.valueOf(Double.parseDouble(record.get("BUY").toString())));
                                                        winner.setSell(record.get("SELL") == null ? null : BigDecimal.valueOf(Double.parseDouble(record.get("SELL").toString())));
                                                        winner.setNet(record.get("NET") == null ? null : BigDecimal.valueOf(Double.parseDouble(record.get("NET").toString())));
                                                        winner.setRiseProbability3day(record.get("RISE_PROBABILITY_3DAY") == null ? null : BigDecimal.valueOf(Double.parseDouble(record.get("RISE_PROBABILITY_3DAY").toString())));
                                                        winner.setTotalBuyerSalestimes3day((Integer) record.get("TOTAL_BUYER_SALESTIMES_3DAY"));
                                                        winner.setChangeType(BigDecimal.valueOf(Double.parseDouble(record.get("CHANGE_TYPE").toString())));
                                                        winner.setOperatedeptCodeOld(record.get("OPERATEDEPT_CODE_OLD") == null ? null : BigDecimal.valueOf(Double.parseDouble(record.get("OPERATEDEPT_CODE_OLD").toString())));
                                                        winner.setTotalBuyrio(BigDecimal.valueOf(Double.parseDouble(record.get("TOTAL_BUYRIO").toString())));
                                                        winner.setTotalSellrio(record.get("TOTAL_SELLRIO") == null ? null : BigDecimal.valueOf(Double.parseDouble(record.get("TOTAL_SELLRIO").toString())));
                                                        winner.setTradeId(record.get("TRADE_ID").toString());

                                                        stockWinnerListMapper.insertOrUpdateWinnerList(winner);
//                                        System.out.println(winner);
                                                    });
                                                } catch (IOException e) {
                                                    e.printStackTrace();
                                                    throw new RuntimeException(e);
                                                } catch (Exception e) {
                                                    e.printStackTrace();
                                                }
                                            }
                                        } catch (Exception e) {
                                            e.printStackTrace();
                                            System.out.println("request error, sleep 10 seconds");
                                            try {
                                                Thread.sleep(10 * 1000);
                                            } catch (InterruptedException ex) {
                                                System.out.println("sleep error");
                                            }
                                        }
                                    }
                                }
                            });
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        System.out.println("request error, sleep 10 seconds");
                        try {
                            Thread.sleep(10 * 1000);
                        } catch (InterruptedException ex) {
                            System.out.println("sleep error");
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                System.out.println("request error, sleep 10 seconds");
                try {
                    Thread.sleep(10 * 1000);
                } catch (InterruptedException ex) {
                    System.out.println("sleep error");
                }
            }
        });
    }
}
