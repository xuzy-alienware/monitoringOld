package com.bluezence.stock.test.analyze;

import com.bluezence.stock.entity.StockChoose;
import com.bluezence.stock.service.analyze.StrongService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@SpringBootTest
@RunWith(SpringRunner.class)
public class StrongTest {

    @Autowired
    private StrongService analyzeService;

    /**
     * 强势股筛选
     */
    @Test
    public void testStrong() {
        int days = 20;
//        Integer tradeDay = 20231122;
        Integer tradeDay = null;
        List<StockChoose> result = analyzeService.analyzeStrong(null, days, tradeDay);
        result.sort((x, y) -> y.getTradeDay().compareTo(x.getTradeDay()));
        result =
                result.stream().filter(item -> (item.getCode().startsWith("00") || item.getCode().startsWith("60") || item.getCode().startsWith("30"))
                        && !item.getName().contains("退") && !item.getName().contains("ST")).collect(Collectors.toList());
        result.sort(Comparator.comparingInt(StockChoose::getTradeDay));
        result.forEach(System.out::println);
//        stockChooseService.saveStockChoose(result);
    }
}
