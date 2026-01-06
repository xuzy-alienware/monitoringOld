package com.bluezence.stock.test.analyze;

import com.bluezence.stock.entity.StockChoose;
import com.bluezence.stock.enums.CallBackEnums;
import com.bluezence.stock.service.analyze.StrongCallBackService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@SpringBootTest
@RunWith(SpringRunner.class)
public class StrongCallBackTest {

    @Autowired
    private StrongCallBackService analyzeService;

    /**
     * 强势股筛选
     */
    @Test
    public void testStrongCallBack() {
        Integer tradeDayMin = 20231201;
        Integer tradeDayMax = 20231201;
//        Integer tradeDay = null;
        List<StockChoose> result = new ArrayList<>();
        for (int tradeDay = tradeDayMin; tradeDay <= tradeDayMax; tradeDay++) {
            result.addAll(analyzeService.analyzeStrongCallBack(null, tradeDay, CallBackEnums.PERCENT_382.getPercent()));
        }
        result =
                result.stream().filter(item -> (item.getCode().startsWith("00") || item.getCode().startsWith("60") || item.getCode().startsWith("30"))
                        && !item.getName().contains("退") && !item.getName().contains("ST")).collect(Collectors.toList());
        result.sort(Comparator.comparingInt(StockChoose::getTradeDay));
        result.forEach(System.out::println);

        System.out.println("----------------------------------");

        result.clear();
        for (int tradeDay = tradeDayMin; tradeDay <= tradeDayMax; tradeDay++) {
            result.addAll(analyzeService.analyzeStrongCallBack(null, tradeDay, CallBackEnums.PERCENT_618.getPercent()));
        }
        result =
                result.stream().filter(item -> (item.getCode().startsWith("00") || item.getCode().startsWith("60") || item.getCode().startsWith("30")) && !item.getName().contains("退") && !item.getName().contains("ST")).collect(Collectors.toList());
        result.sort(Comparator.comparingInt(StockChoose::getTradeDay));
        result.forEach(System.out::println);
//        stockChooseService.saveStockChoose(result);
    }
}
