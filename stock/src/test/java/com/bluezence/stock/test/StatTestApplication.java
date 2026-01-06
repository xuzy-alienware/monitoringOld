package com.bluezence.stock.test;

import com.bluezence.stock.service.StatService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

@SpringBootTest
@RunWith(SpringRunner.class)
public class StatTestApplication {

    @Autowired
    private StatService statService;

    @Test
    public void get() {
        statService.setLimitCache(20230130);
    }

}
