package com.bluezence.stock.service;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.bluezence.stock.constant.NumberConstant;
import com.bluezence.stock.constant.RedisKeyConstant;
import com.bluezence.stock.constant.RequestConstant;
import com.bluezence.stock.constant.StockIndexEnum;
import com.bluezence.stock.dto.CollectBlockResponse;
import com.bluezence.stock.dto.CollectIndexResult;
import com.bluezence.stock.dto.CollectInfoResult;
import com.bluezence.stock.entity.*;
import com.bluezence.stock.enums.ReferenceEnum;
import com.bluezence.stock.executor.CollectCurrentThread;
import com.bluezence.stock.executor.CollectKlineThread;
import com.bluezence.stock.mapper.*;
import com.bluezence.stock.utils.DateUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.ParseException;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class CollectServiceBack {

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private StockInfoMapper stockInfoMapper;

    @Autowired
    private StockKlineMapper stockKlineMapper;

    @Autowired
    private StockKlineRemindMapper stockKlineRemindMapper;

    @Autowired
    private StockCurrentMapper stockCurrentMapper;

    @Autowired
    private StockBlockMapper stockBlockMapper;

    @Autowired
    private StockBlockInfoMapper stockBlockInfoMapper;

    @Autowired
    private StockBlockDetailMapper stockBlockDetailMapper;

    @Autowired
    private StockDivideMapper stockDivideMapper;

    @Autowired
    private StockDivideDetailMapper stockDivideDetailMapper;

    @Autowired
    private StockIndexKlineMapper stockIndexMapper;

    @Autowired
    private RedisTemplate redisTemplate;

    @Autowired
    private StockOpenService stockOpenService;

    private final AtomicInteger counter = new AtomicInteger(0);
    private final AtomicInteger counterDetail = new AtomicInteger(0);

    /**
     * 获取总共上市企业数
     * @return int
     */
    private int getTotalCount() {
        String url = String.format(RequestConstant.STOCK_COLLECT_HU_SHEN_BEI,
                NumberConstant.ONE, NumberConstant.ONE);
        ResponseEntity<String> response = null;
        int count = 0;
        while(response == null) {
            try {
                response = restTemplate.getForEntity(url, String.class);
                if (response.getStatusCodeValue() != RequestConstant.REQUEST_SUCCESS) {
                    return 0;
                } else {
                    String body = response.getBody();
                    System.out.println(body);
                    String result = body.substring(body.indexOf("(") + 1, body.indexOf(")"));
                    try {
                        CollectInfoResult resultObj = objectMapper.readValue(result, CollectInfoResult.class);
                        count = (int)resultObj.getData().get("total");
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            } catch (Exception e) {
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException ex) {
                    throw new RuntimeException(ex);
                }
            }
        }
        return count;
    }

    /**
     * 上证指数总数
     * @return int
     */
    public int getIndexTotalCount(StockIndexEnum stockIndex) {
        String url = String.format(RequestConstant.STOCK_INDEX, stockIndex.getMarket(),
                stockIndex.getCode(), NumberConstant.ONE);
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        if (response.getStatusCodeValue() != RequestConstant.REQUEST_SUCCESS) {
            return 0;
        } else {
            String body = response.getBody();
            String result = body.substring(body.indexOf("(") + 1, body.indexOf(")"));
            try {
                CollectInfoResult resultObj = objectMapper.readValue(result, CollectInfoResult.class);
                return (int)resultObj.getData().get("dktotal");
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    /**
     * 获取总共的行业数
     * @return int
     */
    private int getBusinessTotalCount() {
        String url = String.format(RequestConstant.STOCK_COLLECT_BUSINESS, NumberConstant.ONE, NumberConstant.ONE, NumberConstant.ONE);
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        if (response.getStatusCodeValue() != RequestConstant.REQUEST_SUCCESS) {
            return 0;
        } else {
            String body = response.getBody();
            String result = body.substring(body.indexOf("(") + 1, body.indexOf(")"));
            result = result.replaceAll("\"-\"", "0");
            CollectBlockResponse responseObj = JSON.parseObject(result, CollectBlockResponse.class);
            return responseObj.getData().getTotal();
        }
    }

    /**
     * 获取总共的概念数
     * @return int
     */
    private int getConceptTotalCount() {
        String url = String.format(RequestConstant.STOCK_COLLECT_CONCEPT, NumberConstant.ONE, NumberConstant.ONE,
                NumberConstant.ONE);
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        if (response.getStatusCodeValue() != RequestConstant.REQUEST_SUCCESS) {
            return 0;
        } else {
            String body = response.getBody();
            String result = body.substring(body.indexOf("(") + 1, body.indexOf(")"));
            result = result.replaceAll("\"-\"", "0");
            CollectBlockResponse responseObj = JSON.parseObject(result, CollectBlockResponse.class);
            return responseObj.getData().getTotal();
        }
    }

    /**
     * 采集行业列表
     * @return List<StockBusiness>
     */
    public List<StockBlock> collectBusiness() {
        int totalCount =  getBusinessTotalCount();
        String url = String.format(RequestConstant.STOCK_COLLECT_BUSINESS, NumberConstant.ONE, totalCount, NumberConstant.ONE);
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        List<StockBlock> infos = new ArrayList<>();
        if (response.getStatusCodeValue() == RequestConstant.REQUEST_SUCCESS) {
            String body = response.getBody();
            String result = body.substring(body.indexOf("(") + 1, body.indexOf(")"));
            result = result.replaceAll("\"-\"", "0");
            CollectBlockResponse responseObj = JSON.parseObject(result, CollectBlockResponse.class);
            infos = responseObj.getData().getDiff();
        }
        return infos;
    }

    /**
     * 采集行业列表到redis
     */
    public void collectBusiness2Redis() {
        List<StockBlock> business = collectBusiness();
        String stockInfo = JSONObject.toJSONString(business);
        ValueOperations<String, String> redis = redisTemplate.opsForValue();
        redis.set(RedisKeyConstant.KEY_STOCK_BUSINESS, stockInfo);
    }

    /**
     * 采集行业列表到redis
     */
    public void collectBusiness2Mysql() {
        List<StockBlock> business = collectBusiness();
        int tradeDay = stockOpenService.getCurrentTradeDay();
        business.forEach(block -> {
            stockBlockMapper.insertOrUpdateBlock(block, tradeDay);
            stockBlockInfoMapper.insertOrUpdateBlockInfo(block, 0);
        });
    }

    /**
     * 采集概念列表
     * @return List<StockBlock>
     */
    public List<StockBlock> collectConcept() {
        int totalCount =  getConceptTotalCount();
        String url = String.format(RequestConstant.STOCK_COLLECT_CONCEPT, NumberConstant.ONE, totalCount, NumberConstant.ONE);
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        List<StockBlock> infos = new ArrayList<>();
        if (response.getStatusCodeValue() == RequestConstant.REQUEST_SUCCESS) {
            String body = response.getBody();
            String result = body.substring(body.indexOf("(") + 1, body.indexOf(")"));
            result = result.replaceAll("\"-\"", "0");
            CollectBlockResponse responseObj = JSON.parseObject(result, CollectBlockResponse.class);
            infos = responseObj.getData().getDiff();
        }
        return infos;
    }

    /**
     * 采集概念列表到redis
     */
    public void collectConcept2Mysql() {
        List<StockBlock> concept = collectConcept();
        int tradeDay = stockOpenService.getCurrentTradeDay();
        concept.forEach(block -> {
            stockBlockMapper.insertOrUpdateBlock(block, tradeDay);
            stockBlockInfoMapper.insertOrUpdateBlockInfo(block, 1);
        });
    }

    /**
     * 采集概念列表到redis
     */
    public void collectConcept2Redis() {
        List<StockBlock> concept = collectConcept();
        String stockInfo = JSONObject.toJSONString(concept);
        ValueOperations<String, String> redis = redisTemplate.opsForValue();
        redis.set(RedisKeyConstant.KEY_STOCK_CONCEPT, stockInfo);
    }

    /**
     * f12:code
     * f13:market
     * f14:name
     */
    private List<StockInfo> collectHsb() {
        int totalCount =  getTotalCount();
        // 分页采集股票信息
        NumberConstant.count.set(0);
        List<StockInfo> infos = new ArrayList<>();

        int pageSize = 100;
        int pages = totalCount%pageSize==0 ? totalCount/pageSize : totalCount/pageSize+1;
        for (int i = 1; i <= pages; i++) {
            String url = String.format(RequestConstant.STOCK_COLLECT_HU_SHEN_BEI, i, pageSize);
            ResponseEntity<String> response = null;

            while(response == null) {
                response = restTemplate.getForEntity(url, String.class);
                List<StockInfo> list = new ArrayList<>();
                if (response.getStatusCodeValue() == RequestConstant.REQUEST_SUCCESS) {
                    try {
                        String body = response.getBody();
                        String result = body.substring(body.indexOf("(") + 1, body.indexOf(")"));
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
                            list.add(stockInfo);
                        });
                    } catch (IOException e) {
                        e.printStackTrace();
                        throw new RuntimeException(e);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                infos.addAll(list);
            }
        }
        return infos;
    }

    public List<StockIndexKline> collectIndex(StockIndexEnum stockIndex, int number) {
        int totalCount =  number == 0 ? getIndexTotalCount(stockIndex) : number;
        // 分页采集股票信息
        NumberConstant.count.set(0);
        String url = String.format(RequestConstant.STOCK_INDEX, stockIndex.getMarket(), stockIndex.getCode(),
                totalCount);
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        List<StockIndexKline> indexes = new ArrayList<>();
        if (response.getStatusCodeValue() == RequestConstant.REQUEST_SUCCESS) {
            String body = response.getBody();
            String result = body.substring(body.indexOf("(") + 1, body.indexOf(")"));
            try {
                CollectIndexResult resultObj = objectMapper.readValue(result, CollectIndexResult.class);
                List<String> klines = (List<String>) resultObj.getData().get("klines");
                klines.forEach(kline -> {
                    try {
                        StockIndexKline indexKline = new StockIndexKline();
                        String[] infos = kline.split(",");
                        indexKline.setCode(stockIndex.getCode());
                        indexKline.setTradeDay(Integer.parseInt(DateUtil.getCurrentDateStr2(infos[0], DateUtil.DATE_YYYYMMDD2,
                                DateUtil.DATE_YYYYMMDD)));
                        indexKline.setIndexOpen(BigDecimal.valueOf(Double.parseDouble(infos[1])));
                        indexKline.setIndexClose(BigDecimal.valueOf(Double.parseDouble(infos[2])));
                        indexKline.setIndexMax(BigDecimal.valueOf(Double.parseDouble(infos[3])));
                        indexKline.setIndexMin(BigDecimal.valueOf(Double.parseDouble(infos[4])));
                        indexKline.setTradeVolume(Long.valueOf(infos[5]));
                        indexKline.setTradeAmount(BigDecimal.valueOf(Double.parseDouble(infos[6])));
                        indexKline.setIndecreasePercent(BigDecimal.valueOf(Double.parseDouble(infos[7])));
                        indexKline.setIncreasePercent(BigDecimal.valueOf(Double.parseDouble(infos[8])));
                        indexKline.setIncreaseAmount(BigDecimal.valueOf(Double.parseDouble(infos[9])));
                        indexKline.setTurnoverRate(BigDecimal.valueOf(Double.parseDouble(infos[10])));
                        indexes.add(indexKline);
                    } catch (ParseException e) {
                        throw new RuntimeException(e);
                    }
                });
            } catch (IOException e) {
                e.printStackTrace();
                throw new RuntimeException(e);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return indexes;
    }

    /**
     * 采集最新股价
     */
    public List<StockKlineRemind> collectRemind() {
        int totalCount =  getTotalCount();
        NumberConstant.count.set(0);
        int pageCount = 100;
        List<StockKlineRemind> stockKlineRemind = new ArrayList<>();

        int pages = totalCount%pageCount==0 ? totalCount/pageCount : totalCount/pageCount+1;
        for(int i = 1; i <= pages; i++) {
            ResponseEntity<String> response = null;
            String url = String.format(RequestConstant.STOCK_COLLECT_HU_SHEN_BEI, new Date().getTime(), i, pageCount,
                    new Date().getTime());
            while (response == null) {
                try {
                    response = restTemplate.getForEntity(url, String.class);
                } catch (Exception e) {
                    e.printStackTrace();
                    System.out.println("request error, sleep 10 seconds");
                    try {
                        Thread.sleep(10*1000);
                    } catch (InterruptedException ex) {
                        System.out.println("sleep error");
                    }
                }
            }

            List<StockKlineRemind> list = new ArrayList<>();
            if (response.getStatusCodeValue() == RequestConstant.REQUEST_SUCCESS) {
                String body = response.getBody();
                assert body != null;
                String result = body.substring(body.indexOf("(") + 1, body.indexOf(")"));
                try {
//                    System.out.println(i);
                    CollectInfoResult resultObj = objectMapper.readValue(result, CollectInfoResult.class);
                    List<Map<String, Object>> companies = (List<Map<String, Object>>) resultObj.getData().get("diff");
                    companies.forEach(info -> {
                        if (info.get("f17").getClass().getName().equals(String.class.getName()) && info.get("f17").equals("-")) {
//                        System.out.println((String)info.get("f12") + "----" + (String)info.get("f14"));
                        } else {
                            String code = (String) info.get("f12");
                            Integer tradeDay = stockOpenService.getCurrentTradeDay();
                            BigDecimal priceOpen = BigDecimal.valueOf((Double) info.get("f17"));
                            BigDecimal priceClose = BigDecimal.valueOf((Double) info.get("f2"));
                            BigDecimal priceMax = BigDecimal.valueOf((Double) info.get("f15"));
                            BigDecimal priceMin = BigDecimal.valueOf((Double) info.get("f16"));
                            BigDecimal increasePercent = BigDecimal.valueOf((Double) info.get("f3"));
                            BigDecimal increaseSpeed = BigDecimal.valueOf((Double) info.get("f22"));
                            BigDecimal increaseAmount = BigDecimal.valueOf((Double) info.get("f4"));
                            Long tradeVolume = Long.valueOf((Integer) info.get("f5"));
                            BigDecimal tradeAmount = BigDecimal.valueOf((Double) info.get("f6"));
                            BigDecimal indecreasePercent = BigDecimal.valueOf((Double) info.get("f7"));
                            BigDecimal turnoverRate = BigDecimal.valueOf((Double) info.get("f8"));

                            // 新增市值
                            // System.out.println(info);
                            BigDecimal marketValue = BigDecimal.valueOf(Long.parseLong(info.get("f21").toString()));

                            BigDecimal divide = priceClose.subtract(priceOpen).divide(priceClose.subtract(increaseAmount),
                                    3, RoundingMode.FLOOR);
                            Boolean yangBig = divide.doubleValue() >= getRatio(code, 0.06);
                            Boolean yangMiddle = divide.doubleValue() >= getRatio(code, 0.03) && divide.doubleValue() < getRatio(code, 0.06);
                            Boolean yangSmall = divide.doubleValue() > getRatio(code, 0.00) && divide.doubleValue() < getRatio(code, 0.03);
                            Boolean yinSmall = divide.doubleValue() > getRatio(code, -0.03) && divide.doubleValue() < getRatio(code, 0.00);
                            Boolean yinMiddle = divide.doubleValue() > getRatio(code, -0.06) && divide.doubleValue() <= getRatio(code, -0.03);
                            Boolean yinBig = divide.doubleValue() <= getRatio(code, -0.06);
                            StockKlineRemind kline = new StockKlineRemind();
                            kline.setCode(code);
                            kline.setTradeDay(tradeDay);
                            kline.setPriceOpen(priceOpen);
                            kline.setPriceClose(priceClose);
                            kline.setPriceMax(priceMax);
                            kline.setPriceMin(priceMin);
                            kline.setIncreasePercent(increasePercent);
                            kline.setIncreaseSpeed(increaseSpeed);
                            kline.setIncreaseAmount(increaseAmount);
                            kline.setTradeVolume(tradeVolume);
                            kline.setTradeAmount(tradeAmount);
                            kline.setIndecreasePercent(indecreasePercent);
                            kline.setTurnoverRate(turnoverRate);
                            kline.setMarketValue(marketValue);
                            kline.setYangBig(yangBig);
                            kline.setYangMiddle(yangMiddle);
                            kline.setYangSmall(yangSmall);
                            kline.setYinSmall(yinSmall);
                            kline.setYinMiddle(yinMiddle);
                            kline.setYinBig(yinBig);
                            try {
                                list.add(kline);
//                            stockKlineMapper.insertOrUpdateRemind(kline);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    });
                } catch (IOException e) {
                    e.printStackTrace();
                    throw new RuntimeException(e);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            stockKlineRemind.addAll(list);
        }
        return stockKlineRemind;
    }

    /**
     * 获取比例
     * @return double
     */
    private double getRatio(String code, double value) {
        value = code.startsWith("30") || code.startsWith("68") ? value*2.0 : value;
        return value;
    }

    /**
     * 采集stock_info到mysql
     */
    public void collectStockInfo() {
        List<StockInfo> infos = collectHsb();
        infos.forEach(stockInfo -> {
            if (stockInfoMapper.selectById(stockInfo.getCode()) != null) {
                stockInfoMapper.updateByCode(stockInfo);
            } else {
                stockInfoMapper.insert(stockInfo);
            }
        });
    }

    /**
     * 采集stock_info到redis
     */
    public void collectStockInfo2Redis() {
        List<StockInfo> infos = collectHsb();
        try {
            String stockInfo = objectMapper.writeValueAsString(infos);
            ValueOperations<String, String> redis = redisTemplate.opsForValue();
            redis.set(RedisKeyConstant.KEY_STOCK_INFO, stockInfo);
        } catch (JsonProcessingException e) {
            System.out.println("StockInfos transfer to String error.");
            e.printStackTrace();
        }
    }

    /**
     * 采集stock_kline_remind到mysql
     */
    public void collectStockKlineRemind() {
        List<StockKlineRemind> infos = collectRemind();
        infos.forEach(stockKline -> {
            stockKlineRemindMapper.insertOrUpdateRemind(stockKline);
        });
    }

    /**
     * 采集stock_kline_remind到redis
     */
    public void collectStockInfoRemind2Redis() {

        List<StockKlineRemind> infos = collectRemind();
        try {
            String stockInfoRemind = objectMapper.writeValueAsString(infos);
            ValueOperations<String, String> redis = redisTemplate.opsForValue();
            redis.set(RedisKeyConstant.KEY_STOCK_KLINE_REMIND, stockInfoRemind);
        } catch (JsonProcessingException e) {
            System.out.println("StockKlineRemind transfer to String error.");
            e.printStackTrace();
        }
    }

    /**
     * 采集所有K线
     */
    public void collectKlines() {
        List<Map<String, Object>> all = stockInfoMapper.latestStockCollect();
        ExecutorService threadPool = Executors.newCachedThreadPool();
        all.forEach(info ->
            threadPool.submit(new CollectKlineThread(stockKlineMapper, objectMapper, restTemplate, info))
        );
    }

    /**
     * 采集实盘数据
     * 每分钟股价，均价， 成交量， 成交额
     */
    public void collectCurrent() {
        List<Map<String, Object>> all = stockInfoMapper.latestStockCollect();
        ExecutorService threadPool = Executors.newCachedThreadPool();
        all.forEach(info ->
                threadPool.submit(new CollectCurrentThread(stockCurrentMapper, objectMapper, restTemplate, info))
        );
    }

    public void collectDivide() {
        String url = RequestConstant.STOCK_COLLECT_BUSINESS_NODES;
        ResponseEntity<List> response = null;
        try {
            response = restTemplate.getForEntity(url, List.class);
            List<Object> listBody = response.getBody();
            // listBody.get(1):行业列表
            List<Object> hyList = (List<Object>)listBody.get(1);
            List<Object> aList = (List<Object>)hyList.get(0);
            List<Object> aLists = (List<Object>)aList.get(1);

            List<StockDivide> divides = new ArrayList<>();
            // sw
            List<Object> swList = (List<Object>)aLists.get(1); // sw
            List<Object> swLists = (List<Object>)swList.get(1); // sw
            swLists.forEach(sw -> {
                List<String> tmp = (List<String>)sw;
                StockDivide divide = new StockDivide();
                divide.setName(tmp.get(0));
                divide.setOther(tmp.get(1));
                divide.setCode(tmp.get(2));
                divides.add(divide);
            });
            // sw1
            List<Object> sw1List = (List<Object>)aLists.get(2); // sw1
            List<Object> sw1Lists = (List<Object>)sw1List.get(1); // sw1
            sw1Lists.forEach(sw1 -> {
                List<String> tmp = (List<String>)sw1;
                StockDivide divide = new StockDivide();
                divide.setName(tmp.get(0));
                divide.setOther(tmp.get(1));
                divide.setCode(tmp.get(2));
                divides.add(divide);
            });
            // sw2
            List<Object> sw2List = (List<Object>)aLists.get(3); // sw2
            List<Object> sw2Lists = (List<Object>)sw2List.get(1); // sw2
            sw2Lists.forEach(sw2 -> {
                List<String> tmp = (List<String>)sw2;
                StockDivide divide = new StockDivide();
                divide.setName(tmp.get(0));
                divide.setOther(tmp.get(1));
                divide.setCode(tmp.get(2));
                divides.add(divide);
            });
            // sw3
            List<Object> sw3List = (List<Object>)aLists.get(4); // sw3
            List<Object> sw3Lists = (List<Object>)sw3List.get(1); // sw3
            sw3Lists.forEach(sw3 -> {
                List<String> tmp = (List<String>)sw3;
                StockDivide divide = new StockDivide();
                divide.setName(tmp.get(0));
                divide.setOther(tmp.get(1));
                divide.setCode(tmp.get(2));
                divides.add(divide);
            });
            // sw3
            List<Object> conceptList = (List<Object>)aLists.get(5); // sw3
            List<Object> conceptLists = (List<Object>)conceptList.get(1); // sw3
            conceptLists.forEach(concept -> {
                List<String> tmp = (List<String>)concept;
                StockDivide divide = new StockDivide();
                divide.setName(tmp.get(0));
                divide.setOther(tmp.get(1));
                divide.setCode(tmp.get(2));
                divides.add(divide);
            });
            divides.forEach(divide -> stockDivideMapper.insertOrUpdateStockDivide(divide));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void collectDivideDetail(String bkCode, List<StockDivideDetail> divides) {
        stockDivideDetailMapper.batchInsert(bkCode, divides);
    }



    /**
     * 新浪防爬虫不建议使用
     * 或者设置休眠时间，此处1秒1次
     */
    @Deprecated
    public List<StockDivide> getDivideDetailCount() {
        List<StockDivide> all = stockDivideMapper.queryAll();

        all.forEach(divide -> {
            if (divide.getCounts().intValue() == 0) {
                ResponseEntity<String> response = null;
                while (response == null) {
                    try {
                        response = restTemplate.getForEntity(String.format(RequestConstant.STOCK_DIVIDE_COUNT, divide.getCode()),
                                String.class);
                    } catch (Exception e) {
                        e.printStackTrace();
                        System.out.println("request error, sleep 2 seconds");
                        try {
                            Thread.sleep(2000);
                        } catch (InterruptedException ex) {
                            System.out.println("sleep error");
                        }
                    }
                }
                int count = Integer.parseInt(response.getBody().replace("\"", ""));
                System.out.println(divide.getCode() + "---" + count);
                divide.setCounts(count);
                stockDivideMapper.updateStockDivideCounts(divide.getCode(), count);

                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        });
        return all;
    }

    /**
     * 采集各个板块概念中的详细股票清单
     */
    public void collectStockDivideDetail() {
        List<StockDivide> all = stockDivideMapper.queryAll();
        List<StockDivideDetail> allDetail = stockDivideDetailMapper.queryAll();
        for (int index = 0; index < all.size(); index++) {
            StockDivide stockDivide = all.get(index);

            if (allDetail.stream().filter(detail -> stockDivide.getCode().equals(detail.getBkcode())).count() == stockDivide.getCounts().intValue()) {
                continue;
            }

            int pages = stockDivide.getCounts() % 100 == 0
                    ? stockDivide.getCounts()/100 : stockDivide.getCounts()/100 + 1;
            for (int i = 1; i <= pages; i++) {
                ResponseEntity<List> response = null;
                while (response == null) {
                    try {
                        response = restTemplate.getForEntity(String.format(RequestConstant.STOCK_DIVIDE_DETAIL, i,
                                        NumberConstant.HUNDRED, stockDivide.getCode()),
                                List.class);
                    } catch (Exception e) {
                        e.printStackTrace();
                        System.out.println("request error, sleep 2 seconds");
                        try {
                            Thread.sleep(2000);
                        } catch (InterruptedException ex) {
                            System.out.println("sleep error");
                        }
                    }
                    List details = response.getBody();
                    details.forEach(detail ->
                    {
                        StockDivideDetail detailObj = JSONObject.parseObject(JSONObject.toJSONString(detail),
                                StockDivideDetail.class);
                        System.out.println(detailObj);
                        stockDivideDetailMapper.insertOrUpdateStockDivideDetail(stockDivide.getCode(),detailObj);
                    });

                    try {
                        Thread.sleep(500);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    /**
     * 更新细分行业有多少只票
     * @param map map
     */
    public void updateStockDivideCounts(Map<String, Integer> map) {
        map.keySet().forEach(key -> stockDivideMapper.updateStockDivideCounts(key, map.get(key)));
    }

    public void collectStockBlockDetail() {
        List<StockBlock> all = stockBlockInfoMapper.queryAll();
        Map<String, String> divideMap = new HashMap<>();

        all.forEach(info -> {
            ResponseEntity<String> response = null;
            while (response == null) {
                try {
                    response = restTemplate.getForEntity(String.format(RequestConstant.STOCK_BLOCK_DETAIL, info.getCode()),
                            String.class);
                } catch (Exception e) {
                    e.printStackTrace();
                    System.out.println("request error, sleep 2 seconds");
                    try {
                        Thread.sleep(2000);
                    } catch (InterruptedException ex) {
                        System.out.println("sleep error");
                    }
                }
            }
            String body = response.getBody();
            String result = body.substring(body.indexOf("(") + 1, body.indexOf(")"));
            HashMap map = JSONObject.parseObject(result, HashMap.class);
            HashMap data = (HashMap)map.get("data");
            List<HashMap> lists = (List<HashMap>)data.get("diff");
            lists.forEach(list -> {
                stockBlockDetailMapper.insertOrUpdateBlockDetail(list, info.getCode());
            });
            if (counterDetail.addAndGet(1) % 10 == 0) {
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        });
    }
}
