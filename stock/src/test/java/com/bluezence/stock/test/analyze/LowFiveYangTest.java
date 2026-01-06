package com.bluezence.stock.test.analyze;

import com.bluezence.stock.entity.StockChoose;
import com.bluezence.stock.service.analyze.LowFiveYangService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.List;
import java.util.stream.Collectors;

@SpringBootTest
@RunWith(SpringRunner.class)
public class LowFiveYangTest {

    @Autowired
    private LowFiveYangService analyzeService;

    /**
     * 低位五阳线√
     * 长线
     */
    @Test
    public void testLowFiveYang() {
        int days = 30;
        List<StockChoose> result = analyzeService.analyzeLowFiveYang(null, days);
        result.sort((x, y) -> y.getTradeDay().compareTo(x.getTradeDay()));
        result.stream().filter(item -> (item.getCode().startsWith("00") || item.getCode().startsWith("60")) && !item.getName().contains("退") && !item.getName().contains("ST")).collect(Collectors.toList()).forEach(System.out::println);
//        stockChooseService.saveStockChoose(result);
    }
}
