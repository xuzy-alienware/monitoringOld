package com.bluezence.stock.test.analyze;

import com.bluezence.stock.entity.StockChoose;
import com.bluezence.stock.service.analyze.OneCrossThreeService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 提示信息分析类
 */
@SpringBootTest
@RunWith(SpringRunner.class)
public class OneCrossThreeTest {

    @Autowired
    private OneCrossThreeService analyzeService;

    /**
     * 一阳穿三线
     */
    @Test
    public void testOneCrossThree() {
        int days = 30;
        Integer tradeDay = 20241119;
        List<StockChoose> result;
        result = analyzeService.analyzeOneCrossThree(null, days, tradeDay);
        result.sort((x, y) -> y.getTradeDay().compareTo(x.getTradeDay()));
        result =
                result.stream().filter(item -> (item.getCode().startsWith("00") || item.getCode().startsWith("60")) && !item.getName().contains("退") && !item.getName().contains("ST")).collect(Collectors.toList());
        System.out.println("========================一阳穿三线====================================");
        result.forEach(System.out::println);
    }
}
