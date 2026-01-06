package com.bluezence.stock.test;

import com.bluezence.stock.service.SelfRemindService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

@SpringBootTest
@RunWith(SpringRunner.class)
public class StockRemindAlarmTestApplication {

    @Autowired
    private SelfRemindService selfRemindService;

    @Test
    public void testSelf() {
        selfRemindService.remind();
    }

    @Test
    public void testAlarm() {
        selfRemindService.alarm();
    }

    @Test
    public void testAlarmIndex() {
        selfRemindService.alarmIndex();
    }


}
