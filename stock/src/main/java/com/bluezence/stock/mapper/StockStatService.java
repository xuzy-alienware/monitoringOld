package com.bluezence.stock.mapper;

import com.bluezence.stock.service.StockOpenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StockStatService {

    @Autowired
    private StockOpenService stockOpenService;
    @Autowired
    private StockStatMapper stockStatMapper;



    /**
     * 空头反转，水下均线
     */
    public void statMacdOne() {
        List<Integer> openDays = stockOpenService.getOpenDays();
        for(int i = 3; i < openDays.size(); i++) {

            int dayDayAgo = openDays.get(i-3);
            int dayAgo = openDays.get(i-2);
            int today = openDays.get(i-1);
            int next = openDays.get(i);
            if (today > stockOpenService.getCurrentTradeDay()) {
                return;
            }
            stockStatMapper.insertStockStat(dayDayAgo, dayAgo, today, next);
        }
    }

}
