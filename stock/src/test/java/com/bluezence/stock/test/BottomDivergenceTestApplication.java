package com.bluezence.stock.test;

import com.bluezence.stock.service.BottomDivergenceService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfigurationPackage;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.test.context.junit4.SpringRunner;

/**
 * redis测试类
 */
@SpringBootTest
@RunWith(SpringRunner.class)
public class BottomDivergenceTestApplication {

    @Autowired
    private BottomDivergenceService bottomDivergenceService;

    @Test
    public void testBottomDivergence() {
        String code = "002898";
        code = null;
        bottomDivergenceService.getBottomDivergence(code, 10);
    }

}
