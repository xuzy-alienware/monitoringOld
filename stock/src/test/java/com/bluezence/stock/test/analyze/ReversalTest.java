package com.bluezence.stock.test.analyze;

import com.bluezence.stock.entity.StockChoose;
import com.bluezence.stock.service.analyze.ReversalService;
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
public class ReversalTest {

    @Autowired
    private ReversalService analyzeService;

    /**
     * 趋势票调整完成开始反转
     */
    @Test
    public void testReversal() {
        int days = 10;
        Integer tradeDay = 20231201;
//        Integer tradeDay = null;
//        boolean isU = true;
        boolean isU = false;
        List<StockChoose> result = analyzeService.analyzeReversal(null, days, tradeDay, isU);
        result.sort((x, y) -> y.getTradeDay().compareTo(x.getTradeDay()));
        result =
                result.stream().filter(item -> (item.getCode().startsWith("00") || item.getCode().startsWith("60") || item.getCode().startsWith("30"))
                        && !item.getName().contains("退") && !item.getName().contains("ST")).collect(Collectors.toList());
        result.sort(Comparator.comparingInt(StockChoose::getTradeDay));
        result.forEach(System.out::println);
//        stockChooseService.saveStockChoose(result);
    }
}
