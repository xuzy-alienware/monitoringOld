package com.bluezence.stock.controller;

import com.bluezence.stock.entity.StockKline;
import com.bluezence.stock.service.StockKlineService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.math.BigDecimal;
import java.util.*;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author xuzhenyu
 * @since 2022-11-27
 */
@Controller
@RequestMapping("/stockKline")
public class StockKlineController {

    @Autowired
    private StockKlineService stockKlineService;

    @Autowired
    private ObjectMapper mapper;

    @ResponseBody
    @RequestMapping("/getKline")
    public String getKline(@RequestParam("code") String code) {
        List<StockKline> list =  stockKlineService.getStockKline(code);
        Map<String, String> result = new HashMap<>();
        List<Integer> trade_days = new ArrayList<>();
        List<List<BigDecimal>> klines = new ArrayList<>();
        list.forEach(kline -> {
            trade_days.add(kline.getTradeDay());
            klines.add(Arrays.asList(kline.getPriceOpen(), kline.getPriceClose(), kline.getPriceMin(),
                    kline.getPriceMax()));

        });
        try {
            result.put("trade_days", mapper.writeValueAsString(trade_days));
            result.put("prices", mapper.writeValueAsString(klines));
            return mapper.writeValueAsString(result);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

}
