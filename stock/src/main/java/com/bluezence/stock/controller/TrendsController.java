package com.bluezence.stock.controller;

import com.bluezence.stock.service.TrendsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

/**
 * 分时走势
 */
@Controller
@RequestMapping("/trends")
public class TrendsController {

    @Autowired
    private TrendsService trendsService;

    @RequestMapping("/one")
    @ResponseBody
    public String trendsOne(@RequestParam("trends") String trends) {
//        System.out.println(trends);
        trendsService.analyzeTrends(trends);
        return "OK";
    }

}
