package com.bluezence.stock.test;

import com.bluezence.stock.service.CollectService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

/**
 * 概念明细
 */
@SpringBootTest
@RunWith(SpringRunner.class)
public class DivideTestApplication {

    @Autowired
    private CollectService collectService;

    @Test
    public void testCollectDivide() {
        collectService.collectDivide();
    }

    @Test
    public void testCollectDivideCount() {
        collectService.getDivideDetailCount();
    }

    @Test
    public void testCollectDivideDetail() {
        collectService.collectStockDivideDetail();
    }

    @Test
    public void testCollectBlock() {
        collectService.collectBusiness2Mysql();
        collectService.collectConcept2Mysql();
    }

    @Test
    public void testCollectBlockDetail() {
        collectService.collectStockBlockDetail();
    }
}
