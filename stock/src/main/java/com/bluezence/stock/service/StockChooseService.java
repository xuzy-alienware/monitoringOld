package com.bluezence.stock.service;

import com.bluezence.stock.entity.StockChoose;
import com.bluezence.stock.mapper.StockChooseMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class StockChooseService {

    @Autowired
    private StockChooseMapper stockChooseMapper;

//    @Autowired
//    private AnalyzeRemindService analyzeService;

    public void saveStockChoose(List<StockChoose> list) {
        list.forEach(choice -> stockChooseMapper.insertOrUpdateStockChoose(choice));
    }

    public List<Map<String, Object>> getChooseByDays(int days) {
        return stockChooseMapper.queryChooseByDays(days);
    }

    public void saveChoose(int days) {
//        List<StockChoose> result1 = analyzeService.analyzeMorningStar(null, days, true);
//        result1 = result1.stream().filter(item -> (item.getCode().startsWith("00") || item.getCode().startsWith("60"))
//                        && !item.getName().contains("退")
//                        && !item.getName().contains("ST")
//                )
//                .collect(Collectors.toList());
//        saveStockChoose(result1);
//
//        List<StockChoose> result2 = analyzeService.analyzeGoodFriends(null, days);
//        result2 = result2.stream().filter(item -> (item.getCode().startsWith("00") || item.getCode().startsWith("60"))
//                        && !item.getName().contains("退")
//                        && !item.getName().contains("ST")
//                )
//                .collect(Collectors.toList());
//        saveStockChoose(result2);
//
//        List<StockChoose> result3 = analyzeService.analyzeDawn(null, days, true);
//        result3 = result3.stream().filter(item -> (item.getCode().startsWith("00") || item.getCode().startsWith("60"))
//                        && !item.getName().contains("退")
//                        && !item.getName().contains("ST")
//                )
//                .collect(Collectors.toList());
//        saveStockChoose(result3);
//
//        List<StockChoose> result4 = analyzeService.analyzeRisingSun(null, days, true);
//        result4 = result4.stream().filter(item -> (item.getCode().startsWith("00") || item.getCode().startsWith("60"))
//                        && !item.getName().contains("退")
//                        && !item.getName().contains("ST")
//                )
//                .collect(Collectors.toList());
//        saveStockChoose(result4);
//
//        List<StockChoose> result5 = analyzeService.analyzeCrossHeadAndFoot(null, days, true);
//        result5 = result5.stream().filter(item -> (item.getCode().startsWith("00") || item.getCode().startsWith("60"))
//                        && !item.getName().contains("退")
//                        && !item.getName().contains("ST")
//                )
//                .collect(Collectors.toList());
//        saveStockChoose(result5);
//
//        List<StockChoose> result6 = analyzeService.analyzeDeHammerLine(null, days);
//        result6 = result6.stream().filter(item -> (item.getCode().startsWith("00") || item.getCode().startsWith("60"))
//                && !item.getName().contains("退")
//                && !item.getName().contains("ST")
//        ).collect(Collectors.toList());
//        saveStockChoose(result6);
//
//        List<StockChoose> result7 = analyzeService.analyzeHammerLine(null, days);
//        result7=result7.stream().filter(item -> (item.getCode().startsWith("00") || item.getCode().startsWith("60"))
//                        && !item.getName().contains("退")
//                        && !item.getName().contains("ST")
//                )
//                .collect(Collectors.toList());
//        saveStockChoose(result7);
//
//        List<StockChoose> result8 = analyzeService.analyzeRiseTwoStar(null, days);
//        result8=result8.stream().filter(item -> (item.getCode().startsWith("00") || item.getCode().startsWith("60"))
//                        && !item.getName().contains("退")
//                        && !item.getName().contains("ST")
//                )
//                .collect(Collectors.toList());
//        saveStockChoose(result8);
//
//        List<StockChoose> result9 = analyzeService.analyzeRiseThreeStar(null, days);
//        result9=result9.stream().filter(item -> (item.getCode().startsWith("00") || item.getCode().startsWith("60"))
//                        && !item.getName().contains("退")
//                        && !item.getName().contains("ST")
//                )
//                .collect(Collectors.toList());
//        saveStockChoose(result9);
//
//        List<StockChoose> result10 = analyzeService.analyzeRedBlackRed(null, days);
//        result10 = result10.stream().filter(item -> (item.getCode().startsWith("00") || item.getCode().startsWith("60"))
//                        && !item.getName().contains("退")
//                        && !item.getName().contains("ST")
//                )
//                .collect(Collectors.toList());
//        saveStockChoose(result10);
//
//        List<StockChoose> result11 = analyzeService.analyzeThreeYinOverRed(null, days);
//        result11 = result11.stream().filter(item -> (item.getCode().startsWith("00") || item.getCode().startsWith("60"))
//                        && !item.getName().contains("退")
//                        && !item.getName().contains("ST")
//                )
//                .collect(Collectors.toList());
//        saveStockChoose(result11);


    }


}
