package com.bluezence.stock.test;

import com.bluezence.stock.service.CollectWinnerService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

/**
 * 板块测试类
 */
@SpringBootTest
@RunWith(SpringRunner.class)
public class StockWinnerListApplication {

    @Autowired
    private CollectWinnerService collectWinnerService;

    @Test
    public void getWinnerList() {
//        String code = "600119";
        String code = null;
        collectWinnerService.collectAllWinnerList(code, "2023-11-22");

    }
}
