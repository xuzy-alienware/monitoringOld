package com.bluezence.stock.test;

import com.bluezence.stock.constant.MacdStatusEnum;
import com.bluezence.stock.dto.AnalyzeTechResult;
import com.bluezence.stock.entity.StockChoose;
import com.bluezence.stock.mapper.StockStatService;
import com.bluezence.stock.service.StockOpenService;
import com.bluezence.stock.service.StockTechnicalService;
import com.bluezence.stock.utils.TechnicalUtil;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@SpringBootTest
@RunWith(SpringRunner.class)
public class StockTechnicalTestApplication {

    @Autowired
    private StockTechnicalService stockTechnicalService;
    @Autowired
    private StockStatService statService;
    @Autowired
    private StockOpenService stockOpenService;

    @Test
    public void analyzeTechnicalIndex() {
//        stockTechnicalService.analyzeTechnical(null, stockOpenService.getCurrentTradeDay());
        stockTechnicalService.analyzeTechnical(null, 20260105);
    }

    @Test
    public void technicalIndex() {
        stockTechnicalService.technical(null, 20260106);
    }

    @Test
    public void dif() {
        System.out.println(TechnicalUtil.dif(12, 26, BigDecimal.valueOf(71.75), BigDecimal.valueOf(79.72),
                BigDecimal.valueOf(79.72)));
    }

    @Test
    public void dea() {
        System.out.println(TechnicalUtil.dea(12, 26, 9, BigDecimal.valueOf(71.75), BigDecimal.valueOf(79.72),
                BigDecimal.valueOf(79.72), BigDecimal.valueOf(0)));
    }

    @Test
    public void macd() {
//        System.out.println(TechnicalIndexUtil.macd(12, 26, 9, BigDecimal.valueOf(71.75), BigDecimal.valueOf(79.72),
//                BigDecimal.valueOf(79.72), BigDecimal.valueOf(0)));
    }

    @Test
    public void bollUp() {
        List<AnalyzeTechResult> result = stockTechnicalService.analyzeBoll(null, 1);
        result.stream().filter(item -> (item.getCode().startsWith("00") || item.getCode().startsWith("60"))
                        && !item.getName().contains("退")
                        && !item.getName().contains("ST")
                )
                .collect(Collectors.toList())
                .forEach(System.out::println);
    }

    @Test
    public void macdUp() {
        List<AnalyzeTechResult> result = stockTechnicalService.analyzeMacd(null, 1);
        result.stream().filter(item -> (item.getCode().startsWith("00") || item.getCode().startsWith("60"))
                        && !item.getName().contains("退")
                        && !item.getName().contains("ST")
                )
                .collect(Collectors.toList())
                .forEach(System.out::println);

    }

    @Test
    public void macdAndBollUp() {
        List<AnalyzeTechResult> macdResult = stockTechnicalService.analyzeMacd(null, 1);
        Map<String, AnalyzeTechResult> macdMap =
                macdResult.stream().filter(item -> (item.getCode().startsWith("00") || item.getCode().startsWith("60"))
                && !item.getName().contains("退")
                && !item.getName().contains("ST")
        ).collect(Collectors.toMap(AnalyzeTechResult::getCode, item->item));
        List<AnalyzeTechResult> bollResult = stockTechnicalService.analyzeBoll(null, 1);
//        Map<String, AnalyzeTechResult> bollMap =
//                bollResult.stream().filter(item -> (item.getCode().startsWith("00") || item.getCode().startsWith(
//                "60"))
//                && item.getName().indexOf("退") == -1
//                && item.getName().indexOf("ST") == -1
//        ).collect(Collectors.toMap(AnalyzeTechResult::getCode, item->item));
        bollResult.stream().filter(item -> (item.getCode().startsWith("00") || item.getCode().startsWith(
                        "60"))
                        && !item.getName().contains("退")
                        && !item.getName().contains("ST")
                        && macdMap.containsKey(item.getCode())
                ).collect(Collectors.toList()).forEach(System.out::println);



    }

    @Test
    public void macdGoldOne() {
        int days = 1;
        List<StockChoose> result = stockTechnicalService.analyzeGoldOne(null, days);
        result.stream().filter(item -> (item.getCode().startsWith("00") || item.getCode().startsWith("60"))
                        && !item.getName().contains("退")
                        && !item.getName().contains("ST")
                )
                .collect(Collectors.toList())
                .forEach(System.out::println);
    }

    /**
     * 确认水上MACD金叉
     */
    @Test
    public void macdGoldOneConfirm() {
        int days = 1;
        List<StockChoose> result = stockTechnicalService.analyzeGoldOneConfirm(null, days);
        result.stream().filter(item -> (item.getCode().startsWith("00") || item.getCode().startsWith("60"))
                        && !item.getName().contains("退")
                        && !item.getName().contains("ST")
                )
                .collect(Collectors.toList())
                .forEach(System.out::println);
    }

    @Test
    public void statMacdOne() {
        statService.statMacdOne();
    }

    @Test
    public void testGoldMacd() {
        String code = "601012";
        stockTechnicalService.analyzeGoldMacd(code);
    }

    @Test
    public void testAnalyzeMacdTrend () {
//        String code = "002966";
//        String code = null;
//        Integer tradeDay = 20240109;

//        // 上涨增强股
//        tradeDay = 20240109;
//        List<StockChoose> list1 = stockTechnicalService.analyzeMacdTrend(code,  tradeDay, true, true, true);
//        list1 = list1.stream().filter(item -> (item.getCode().startsWith("00")
//                        || item.getCode().startsWith("60") || item.getCode().startsWith("30")) && !item.getName().contains("退")
//                        && !item.getName().contains("ST")).collect(Collectors.toList());
//
//        System.out.println("========================上涨增强股====================================");
//        list1 = list1.stream().filter(item -> item.isUpUp() && item.isMiddleUp() && item.isLowUp())
//                        .collect(Collectors.toList());
//        list1.forEach(item -> System.out.println(item.analyzeMacdResult()));

//        // 上涨减弱，到顶信号股
//        List<StockTechnical> list2 = stockTechnicalService.analyzeMacdTrend(null,  tradeDay, true, true, false);
//
//        // 到顶反转信号
//        List<StockTechnical> list3 = stockTechnicalService.analyzeMacdTrend(null,  tradeDay, false, true, true);
//
        // 到底反转信号
//        List<Integer> days = stockOpenService.getOpenDays().subList(0, 100);
//        days.sort(Comparator.reverseOrder());
//        days.forEach(tradeDay -> {
//            System.out.println("=====================================" + tradeDay);
            Integer tradeDay = 20240122;
            List<StockChoose> list4 = stockTechnicalService.analyzeMacdTrend(null,  tradeDay, true, false, true);
//            System.out.println("========================到底反转信号====================================");
            list4 =
                    list4.stream().filter(item -> (item.getCode().startsWith("00")
                            || item.getCode().startsWith("60") || item.getCode().startsWith("30")) && !item.getName().contains("退")
                            && !item.getName().contains("ST")).collect(Collectors.toList());
            list4 =
                    list4.stream().filter(item -> item.getMacdStatus() == MacdStatusEnum.BOTTOM.getStatus() &&
                                    item.getDistanceLow().doubleValue() > 0 && item.getDistanceMiddle().doubleValue() < 0)
                            .collect(Collectors.toList());
            list4.forEach(item -> System.out.println(item.analyzeMacdResult()));
//        });
//
//        // 持续下跌信号
//        List<StockTechnical> list5 = stockTechnicalService.analyzeMacdTrend(null,  tradeDay, false, false, true);
//
//        // 下跌反转信号
//        tradeDay = 20240109;
//        List<StockChoose> list6 = stockTechnicalService.analyzeMacdTrend(null,  tradeDay, false, false, false);
//        System.out.println("========================到底缓和反转信号====================================");
//        list6 =
//                list6.stream().filter(item -> (item.getCode().startsWith("00")
//                        || item.getCode().startsWith("60") || item.getCode().startsWith("30")) && !item.getName().contains("退")
//                        && !item.getName().contains("ST")).collect(Collectors.toList());
//        list6 =
//                list6.stream().filter(item -> item.getMacdStatus() == MacdStatusEnum.FALL.getStatus() &&
//                                item.getDistanceLow().doubleValue() < 0 && item.getDistanceMiddle().doubleValue() > 0)
//                        .collect(Collectors.toList());
//        list6.forEach(item -> System.out.println(item.analyzeMacdResult()));
    }

}
