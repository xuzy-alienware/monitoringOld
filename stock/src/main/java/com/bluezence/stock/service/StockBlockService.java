package com.bluezence.stock.service;

import com.alibaba.fastjson.JSONObject;
import com.bluezence.stock.constant.RedisKeyConstant;
import com.bluezence.stock.entity.StockBlock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StockBlockService {

    @Autowired
    private RedisTemplate redisTemplate;

    public List<StockBlock> getStockBusinessFromRedis() {
        ValueOperations<String, String> value = redisTemplate.opsForValue();
        return JSONObject.parseArray(value.get(RedisKeyConstant.KEY_STOCK_BUSINESS), StockBlock.class);
    }

}
