package com.bluezence.stock.test;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.test.context.junit4.SpringRunner;

/**
 * redis测试类
 */
@SpringBootTest
@RunWith(SpringRunner.class)
public class RedisTestApplication {

    @Autowired
    private RedisTemplate redisTemplate;

    @Test
    public void get() {
        ValueOperations<String, String> redis = redisTemplate.opsForValue();
        redis.set("name", "xuzy");
        System.out.println(redis.get("name"));
    }

}
