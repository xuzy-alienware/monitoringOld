package com.bluezence.stock.controller;

import com.bluezence.stock.dto.CollectDivideDetailRequest;
import com.bluezence.stock.service.CollectService;
import com.bluezence.stock.utils.DateUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 采集controller
 */
@RestController
public class CollectController {

    @Autowired
    private CollectService collectService;

    /**
     * 采集沪深北信息到mysql
     * @return OK
     */
    @RequestMapping("/collect/hsb")
    public String collectHsb() {
        System.out.println("collect hsb time:" + DateUtil.getDateCN());
        collectService.collectStockInfo();
        return "OK";
    }

    /**
     * 采集沪深北信息到redis
     * @return OK
     */
    @RequestMapping("/collect/infoCache")
    public String collectStockInfo2Redis() {
        System.out.println("collect hsb to redis time:" + DateUtil.getDateCN());
        collectService.collectStockInfo2Redis();
        return "OK";
    }

    /**
     * 采集到stock_kline_remind
     * @return OK
     */
    @RequestMapping("/collect/remind")
    public String collectRemind() {
        collectService.collectStockKlineRemind();
        return "OK";
    }

    /**
     * 采集到stock_kline_remind到redis
     * @return OK
     */
    @RequestMapping("/collect/remindCache")
    public String collectRemindCache() {
        collectService.collectStockInfoRemind2Redis();
        return "OK";
    }

    /**
     * 采集所有K线
     * @return OK
     */
    @RequestMapping("/collect/kline")
    public String collectKline() {
        System.out.println("collect kline time:" + DateUtil.getDateCN());
        collectService.collectKlines();
        return "OK";
    }

    /**
     * 采集实盘
     * @return OK
     */
    @RequestMapping("/collect/current")
    public String collectCurrent() {
        collectService.collectCurrent();
        return "OK";
    }

//    updateStockDivideCounts
    /**
     * 更新板块概念的个股数
     * @return OK
     */
    @RequestMapping("/collect/business/update/counts")
    @ResponseBody
    public String collectBusiness(@RequestBody Map<String, Integer> map) {
        collectService.updateStockDivideCounts(map);
        return "OK";
    }

    /**
     * 行业采集
     * @return OK
     */
    @RequestMapping("/collect/business")
    @ResponseBody
    public String collectBusiness() {
        collectService.collectBusiness2Mysql();
        return "OK";
    }

    /**
     * 概念采集
     * @return OK
     */
    @RequestMapping("/collect/concept")
    @ResponseBody
    public String collectConcept() {
        collectService.collectConcept2Mysql();
        return "OK";
    }

    /**
     * 采集行业划分
     * @return string
     */
    @RequestMapping("/collect/divide")
    @ResponseBody
    public String collectBusinessDivide() {
        collectService.collectDivide();
        return "OK";
    }

    /**
     * 采集行业划分
     * @return string
     */
    @RequestMapping("/collect/divideDetail")
    @ResponseBody
    public String collectDivideDetail(@RequestBody CollectDivideDetailRequest request) {
//        System.out.println(request.getCode());
//        List<StockDivideDetail> divideDetail = request.getDivideDetail();
//        divideDetail.forEach(detail -> System.out.println(detail));
        collectService.collectDivideDetail(request.getCode(), request.getDivideDetail());
        return "OK";
    }
}
