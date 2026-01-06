package com.bluezence.stock.test.analyze;

import com.bluezence.stock.entity.StockChoose;
import com.bluezence.stock.service.analyze.CycleBottomService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.List;
import java.util.stream.Collectors;

@SpringBootTest
@RunWith(SpringRunner.class)
public class CycleBottomTest {

    @Autowired
    private CycleBottomService analyzeService;

    /**
     * 圆底√
     */
    @Test
    public void testCycleBottom() {
        int days = 4;
        List<StockChoose> result = analyzeService.analyzeCycleBottom(null, days);
        result.sort((x, y) -> y.getTradeDay().compareTo(x.getTradeDay()));
        result.stream().filter(item -> (item.getCode().startsWith("00") || item.getCode().startsWith("60")) && !item.getName().contains("退") && !item.getName().contains("ST")).collect(Collectors.toList()).forEach(System.out::println);
//        stockChooseService.saveStockChoose(result);
    }
}
