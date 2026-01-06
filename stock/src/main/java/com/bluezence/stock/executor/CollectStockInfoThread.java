package com.bluezence.stock.executor;

import com.bluezence.stock.constant.RequestConstant;
import com.bluezence.stock.dto.CollectInfoResult;
import com.bluezence.stock.entity.StockInfo;
import com.bluezence.stock.enums.ReferenceEnum;
import com.bluezence.stock.mapper.StockInfoMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public class CollectStockInfoThread implements Runnable{

    StockInfoMapper stockInfoMapper;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final String urlTemplate;
    private final int pageNum;
    private final int pageSize;

    public CollectStockInfoThread(StockInfoMapper stockInfoMapper,
                                  ObjectMapper objectMapper,
                                  RestTemplate restTemplate,
                                  String urlTemplate, int pageNum,
                                  int pageSize) {
        this.stockInfoMapper = stockInfoMapper;
        this.objectMapper = objectMapper;
        this.restTemplate = restTemplate;
        this.urlTemplate = urlTemplate;
        this.pageNum = pageNum;
        this.pageSize = pageSize;
    }

    @Override
    public void run() {
        String url = String.format(urlTemplate, pageNum, pageSize);
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        if (response.getStatusCodeValue() == RequestConstant.REQUEST_SUCCESS) {
            String body = response.getBody();
            String result = body.substring(body.indexOf("(") + 1, body.indexOf(")"));
            try {
                CollectInfoResult resultObj = objectMapper.readValue(result, CollectInfoResult.class);
                List<Map<String, Object>> companies = (List<Map<String, Object>>) resultObj.getData().get("diff");
                companies.forEach(info -> {
                    StockInfo stockInfo = new StockInfo();
                    stockInfo.setCode((String) info.get(ReferenceEnum.COMPANY_CODE.getAlias()));
                    stockInfo.setName((String) info.get(ReferenceEnum.COMPANY_NAME.getAlias()));
                    stockInfo.setMarket((int) info.get(ReferenceEnum.COMPANY_MARKET.getAlias()));
                    Boolean off = info.get("f17").getClass().getName().equals(String.class.getName()) && info.get(
                            "f17").equals("-");
                    stockInfo.setOff(off);
                    if (stockInfoMapper.selectById(stockInfo.getCode()) != null) {
                        stockInfoMapper.updateByCode(stockInfo);
                    } else {
                        stockInfoMapper.insert(stockInfo);
                    }
                });
            } catch (IOException e) {
                e.printStackTrace();
                throw new RuntimeException(e);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

    }
}
