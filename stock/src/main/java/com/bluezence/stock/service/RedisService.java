package com.bluezence.stock.service;

import com.alibaba.fastjson.JSON;
import com.bluezence.stock.constant.RedisKeyConstant;
import com.bluezence.stock.entity.StockInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RedisService {

    @Autowired
    private RedisTemplate redisTemplate;

    public List<StockInfo> getStockInfoListFromRedis() {
        ValueOperations<String, String> redis = redisTemplate.opsForValue();
        String listStr = redis.get(RedisKeyConstant.KEY_STOCK_INFO);
        return JSON.parseArray(listStr, StockInfo.class);
    }

}
