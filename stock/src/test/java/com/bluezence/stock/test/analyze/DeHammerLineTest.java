package com.bluezence.stock.test.analyze;

import com.bluezence.stock.entity.StockChoose;
import com.bluezence.stock.service.analyze.DeHammerLineService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.List;
import java.util.stream.Collectors;

@SpringBootTest
@RunWith(SpringRunner.class)
public class DeHammerLineTest {

    @Autowired
    private DeHammerLineService analyzeService;

    /**
     * 倒锤头线
     */
    @Test
    public void testDeHammerLine() {
        int days = 10;
        List<StockChoose> result = analyzeService.analyzeDeHammerLine(null, days);
        result.sort((x, y) -> y.getTradeDay().compareTo(x.getTradeDay()));
        result =
                result.stream().filter(item -> (item.getCode().startsWith("00") || item.getCode().startsWith("60") || item.getCode().startsWith("30"))
                        && !item.getName().contains("退") && !item.getName().contains("ST")).collect(Collectors.toList());
        result.forEach(System.out::println);
//        stockChooseService.saveStockChoose(result);
    }
}
