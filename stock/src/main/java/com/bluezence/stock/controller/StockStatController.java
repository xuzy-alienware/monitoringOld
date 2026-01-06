package com.bluezence.stock.controller;

import com.bluezence.stock.constant.NumberConstant;
import com.bluezence.stock.service.StatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping("/stat")
public class StockStatController {

    @Autowired
    private StatService statService;

    /**
     * 统计涨停股票以涨停价的交易的总成交量
     * @param trends trends
     * @return String
     */
    @RequestMapping("/one")
    @ResponseBody
    public String trendsOne(@RequestParam("trends") String trends) {
        statService.statUpLimit(trends);
        return "OK";
    }

    /**
     * 盘后统计当天的涨停股
     * 统计涨停股票以涨停价的交易的总成交量
     * @param trends trends
     * @return String
     */
    @RequestMapping("/limit")
    @ResponseBody
    public String limit(@RequestParam("trends") String trends) {
        statService.statUpLimit(trends);
        return "OK";
    }

    @RequestMapping("/limitCache")
    @ResponseBody
    public String limitCache() {
        statService.setLimitCache();
        return "OK";
    }

    @RequestMapping("/limitRemind")
    @ResponseBody
    public String limitRemind(@RequestParam("trends") String trends) {
        statService.statLimitRemind(trends, NumberConstant.ZERO);
        return "OK";
    }

    /**
     * 补全涨停信息
     * @param trends trends
     * @return String
     */
    @RequestMapping("/limitRepair")
    @ResponseBody
    public String limitRepair(@RequestParam("trends") String trends) {
        statService.statLimitRemind(trends, NumberConstant.ONE);
        return "OK";
    }
}
