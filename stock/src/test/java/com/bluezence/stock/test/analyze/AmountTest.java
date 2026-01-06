package com.bluezence.stock.test.analyze;

import com.bluezence.stock.entity.StockChoose;
import com.bluezence.stock.service.analyze.AmountService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.List;
import java.util.stream.Collectors;

@SpringBootTest
@RunWith(SpringRunner.class)
public class AmountTest {

    @Autowired
    private AmountService analyzeService;

    /**
     * 成交量放量
     */
    @Test
    public void testAmount() {
//        String code = "603536";
        String code = null;
        Integer tradeDy = null;
        int counts = 30;
        int lines = 100;
        List<StockChoose> result = analyzeService.analyzeAmount(code, tradeDy, counts, lines);
        result.sort((x, y) -> y.getTradeDay().compareTo(x.getTradeDay()));
        result =
                result.stream().filter(item -> (item.getCode().startsWith("00") || item.getCode().startsWith("60")) && !item.getName().contains("退") && !item.getName().contains("ST")).collect(Collectors.toList());
        result.forEach(System.out::println);
//        stockChooseService.saveStockChoose(result);
    }
}
