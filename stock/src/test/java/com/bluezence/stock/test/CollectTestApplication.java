package com.bluezence.stock.test;

import com.alibaba.fastjson.JSONObject;
import com.bluezence.stock.constant.NumberConstant;
import com.bluezence.stock.constant.RedisKeyConstant;
import com.bluezence.stock.constant.StockIndexEnum;
import com.bluezence.stock.entity.StockBlock;
import com.bluezence.stock.entity.StockIndexKline;
import com.bluezence.stock.mapper.StockIndexKlineMapper;
import com.bluezence.stock.service.CollectService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.List;

/**
 * 板块测试类
 */
@SpringBootTest
@RunWith(SpringRunner.class)
public class CollectTestApplication {

    @Autowired
    private RedisTemplate redisTemplate;

    @Autowired
    private CollectService collectService;

    @Autowired
    private StockIndexKlineMapper stockIndexKlineMapper;

    @Test
    public void getIndexSh() {
        List<StockIndexKline> total = collectService.collectIndex(StockIndexEnum.SH, NumberConstant.ONE);
        System.out.println(total);
        for (StockIndexKline stockIndexKline : total) {
            stockIndexKlineMapper.insertOrUpdateIndex(stockIndexKline);
        }
    }

    @Test
    public void getIndexSz() {
        List<StockIndexKline> total = collectService.collectIndex(StockIndexEnum.SZ, NumberConstant.ONE);
        System.out.println(total);
        for (StockIndexKline stockIndexKline : total) {
            stockIndexKlineMapper.insertOrUpdateIndex(stockIndexKline);
        }
    }

    @Test
    public void getIndexBz() {
        List<StockIndexKline> total = collectService.collectIndex(StockIndexEnum.BZ, NumberConstant.ONE);
        System.out.println(total);
        for (StockIndexKline stockIndexKline : total) {
            stockIndexKlineMapper.insertOrUpdateIndex(stockIndexKline);
        }
    }

    @Test
    public void getIndexCy() {
        List<StockIndexKline> total = collectService.collectIndex(StockIndexEnum.CY, NumberConstant.ONE);
        System.out.println(total);
        for (StockIndexKline stockIndexKline : total) {
            stockIndexKlineMapper.insertOrUpdateIndex(stockIndexKline);
        }
    }

    @Test
    public void getIndexKc() {
        List<StockIndexKline> total = collectService.collectIndex(StockIndexEnum.KC, NumberConstant.ONE);
        System.out.println(total);
        for (StockIndexKline stockIndexKline : total) {
            stockIndexKlineMapper.insertOrUpdateIndex(stockIndexKline);
        }
    }
}
