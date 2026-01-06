package com.bluezence.stock.test;

import com.bluezence.stock.service.StatService;
import com.bluezence.stock.service.TransferService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

@SpringBootTest
@RunWith(SpringRunner.class)
public class TransferTestApplication {

    @Autowired
    private TransferService transferService;

    @Autowired
    private StatService statService;

    @Test
    public void testTransferUpLimit() {
        transferService.transferUpLimit();
    }
//    transferDivide
    @Test
    public void testTransferDivide() {
        transferService.transferDivide();
        // 发送完成后更新缓存
        statService.setDivideCache();
    }
}
