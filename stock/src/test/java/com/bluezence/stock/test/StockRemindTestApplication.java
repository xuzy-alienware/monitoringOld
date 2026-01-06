package com.bluezence.stock.test;

import com.bluezence.stock.service.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

/**
 * 提示信息分析类
 */
@SpringBootTest
@RunWith(SpringRunner.class)
public class StockRemindTestApplication {

    @Autowired
    private RemindService remindService;

    @Autowired
    private CollectService collectService;

    @Autowired
    private RemindSendService remindSendService;

    @Test
    public void testRemind() {
        remindSendService.sendRemind(11);
    }

    @Test
    public void testCollectStockKlineRemind() {
        collectService.collectStockKlineRemind();
    }

    @Test
    public void remind() {
        remindService.remind();
    }

    @Test
    public void remindSend() {
        remindService.remindSend();
    }

    @Test
    public void remindSend2() {
        remindService.remindSend2();
    }

    @Test
    public void remindPersistent() {
        remindService.remindPersistent();
    }


}
