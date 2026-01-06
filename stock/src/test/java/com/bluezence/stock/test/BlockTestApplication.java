package com.bluezence.stock.test;

import com.alibaba.fastjson.JSONObject;
import com.bluezence.stock.constant.RedisKeyConstant;
import com.bluezence.stock.entity.StockBlock;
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
public class BlockTestApplication {

    @Autowired
    private RedisTemplate redisTemplate;

    @Test
    public void getBusinessFromRedis() {
        ValueOperations<String, String> value = redisTemplate.opsForValue();
        List<StockBlock> businessList = JSONObject.parseArray(value.get(RedisKeyConstant.KEY_STOCK_BUSINESS),
                StockBlock.class);
        businessList.subList(0, 5).forEach(System.out::println);

    }

    @Test
    public void getConceptFromRedis() {
        ValueOperations<String, String> value = redisTemplate.opsForValue();
        List<StockBlock> blockList = JSONObject.parseArray(value.get(RedisKeyConstant.KEY_STOCK_CONCEPT),
                StockBlock.class);
        blockList.forEach(System.out::println);

    }
}
