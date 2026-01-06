package com.bluezence.stock.test.analyze;

import com.bluezence.stock.entity.StockChoose;
import com.bluezence.stock.service.analyze.ThreeRedSoldiersService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.List;
import java.util.stream.Collectors;

@SpringBootTest
@RunWith(SpringRunner.class)
public class ThreeRedSoldiersTest {

    @Autowired
    private ThreeRedSoldiersService analyzeService;

    /**
     * 红三兵
     */
    @Test
    public void testThreeRedSoldiers() {
        int days = 10;
        List<StockChoose> result = analyzeService.analyzeThreeRedSoldiers(null, days);
        result.sort((x, y) -> y.getTradeDay().compareTo(x.getTradeDay()));
        result.stream().filter(item -> (item.getCode().startsWith("00") || item.getCode().startsWith("60") || item.getCode().startsWith("30"))
                && !item.getName().contains("退") && !item.getName().contains("ST")).collect(Collectors.toList()).forEach(System.out::println);
    }
}
