package com.bluezence.stock.service;

import com.bluezence.stock.entity.StockExtreme;
import com.bluezence.stock.entity.StockInfo;
import com.bluezence.stock.entity.StockTechnical;
import com.bluezence.stock.mapper.StockExtremeMapper;
import com.bluezence.stock.mapper.StockTechnicalMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 底背离分析service
 */
@Service
public class BottomDivergenceService {

    @Autowired
    private StockTechnicalMapper stockTechnicalMapper;

    @Autowired
    private StockExtremeMapper stockExtremeMapper;

    @Autowired
    private StockInfoService stockInfoService;

    /**
     *
     * 底背离
     * @param code code
     */
    public void getBottomDivergence(String code, int days) {

        List<StockInfo> all = stockInfoService.getStockInfos(code);

        all.forEach(info -> {
            List<StockTechnical> list = stockTechnicalMapper.queryListByCodeWithOrderDesc(info.getCode());
            for (int i = 0; i < list.size() - 1; i++) {
                if (list.get(i).getDif().compareTo(list.get(i).getDea()) >= 0 && list.get(i+1).getDif().compareTo(list.get(i+1).getDea()) < 0) {
                    for(int j = i+1; j < list.size() - 1; j++) {
                        if (list.get(j).getDif().compareTo(list.get(j).getDea()) >= 0 && list.get(j+1).getDif().compareTo(list.get(j+1).getDea()) < 0) {
                            if (list.get(i).getDif().compareTo(list.get(j).getDif()) >= 0) {
                                String tempCode = info.getCode();
                                if (i <= days && (tempCode.startsWith("00") || tempCode.startsWith("30") || tempCode.startsWith("60"))) {
                                    // 已经分析出第二个金叉比第一个高，再分析最低价
                                    StockExtreme recent =
                                            stockExtremeMapper.queryRecentBottom(tempCode, list.get(i).getTradeDay());
                                    StockExtreme last = stockExtremeMapper.queryRecentBottom(tempCode, list.get(j).getTradeDay());
                                    if (recent != null && last != null && recent.getPrice().compareTo(last.getPrice()) < 0) {
                                        System.out.println(tempCode + "----" + list.get(i).getTradeDay());
                                    }
                                }
                                return;

                            } else {
                                return;
                            }
                        }
                    }
                }
            }

        });
    }
}
