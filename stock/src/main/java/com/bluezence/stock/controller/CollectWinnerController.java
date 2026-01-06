package com.bluezence.stock.controller;

import com.bluezence.stock.service.CollectWinnerService;
import com.bluezence.stock.utils.DateUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 采集龙虎榜
 */
@RestController
public class CollectWinnerController {

    @Autowired
    private CollectWinnerService collectWinnerService;

    /**
     * 采集沪深北信息到mysql
     * @return OK
     */
    @RequestMapping("/collect/winnerList")
    public String collectWinnerList() {
        System.out.println("collect hsb time:" + DateUtil.getDateCN());
//        collectWinnerService.collectAllWinnerList(null, DateUtil.getCurrentDateStr());
        collectWinnerService.collectAllWinnerList(null, null);
        return "OK";
    }
}
