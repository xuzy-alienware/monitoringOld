package com.bluezence.stock.test.analyze;

import com.bluezence.stock.entity.StockChoose;
import com.bluezence.stock.service.analyze.PersistentService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.List;
import java.util.stream.Collectors;

@SpringBootTest
@RunWith(SpringRunner.class)
public class PersistentTest {

    @Autowired
    private PersistentService analyzeService;

    /**
     * 持续上涨
     */
    @Test
    public void testPersistent() {
        int days = 10;
        Integer tradeDay = null;
        List<StockChoose> result = analyzeService.analyzePersistent(null, days);
        result.sort((x, y) -> y.getTradeDay().compareTo(x.getTradeDay()));
        result =
                result.stream().filter(item -> (item.getCode().startsWith("00") || item.getCode().startsWith("60") || item.getCode().startsWith("30"))
                        && !item.getName().contains("退") && !item.getName().contains("ST")).collect(Collectors.toList());
        result.forEach(System.out::println);
//        stockChooseService.saveStockChoose(result);
    }
}
